package SkipBo.Server;

import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.ClientToServer.PlayerMoveType;
import SkipBo.Common.GameEvent;
import SkipBo.Common.Player_Info;
import SkipBo.Common.ServerToClient.GameEventWrapper;
import SkipBo.Common.ServerToClient.ServerPayload;
import SkipBo.Common.Utils;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

public class ServerLobbyManager extends Thread implements ClientPayloadHandler {

    public static final Map<UUID, ServerGameController> gameControllers = new ConcurrentHashMap<>();

    private final int maxSupportedGames = 100;
    private final ExecutorService gamesES = Executors.newFixedThreadPool(maxSupportedGames);


    private final int maxSupportedClients = 500;
    private final ExecutorService clientES = Executors.newFixedThreadPool(maxSupportedClients);
    private final ExecutorCompletionService<GameEventWrapper> clientECS = new ExecutorCompletionService<>(clientES);


    //name lists
    private final Map<Player_Info, ServersClientHandler> playerInfoToClientMap = new ConcurrentHashMap<>();
    private final Map<String, ServersClientHandler> playerNamesToClientMap = new ConcurrentHashMap<>();
    private final List<ServersClientHandler> lobbyClientList = new CopyOnWriteArrayList<>();


    private final int minStart = 2;



    public ServerLobbyManager() {}

    public void startGame(List<ServersClientHandler> selectedClients) {
        for (ServersClientHandler selectedClient : selectedClients) {
            selectedClient.shutdownServerHandlerButLeaveConnectionOpen(); //to allow game controller to restart the connection to them
            removeClientFromLobbyNameList(selectedClient);
        }
        ServerGameController newGame = new ServerGameController(selectedClients);
        gameControllers.put(newGame.getGameID(), newGame);
        gamesES.submit(newGame::start);
    }


    @Override
    public void handleIncomingClientPayload(ClientPayload clientPayload) {
        PlayerMove playerMove = clientPayload.playerMove();
        PlayerMoveType playerMoveType = playerMove.playerMoveType();
        ServersClientHandler client = playerInfoToClientMap.get(new Player_Info(playerMove.PlayerID()));
        Player_Info playerInfo = client.getPlayerInfo();

        switch (playerMoveType) {
            case CHAT -> {
                String formatPlayerChatMessage = ServerView.formatPlayerChatMessage(playerMove, playerInfo);
                broadcastToOneClient(GameEvent.CHAT_FROM_YOU, formatPlayerChatMessage, client);
                broadcastToAllExceptOneClients(GameEvent.CHAT_FROM_OTHERS, formatPlayerChatMessage, client);
            }
            case HOST_GAME -> {
                List playerNames = playerMove.arguments(); //might cause issues
                int totalNumberOfPlayers = playerNames.size() + 1;
                if (totalNumberOfPlayers > SkipBoModel.MAX_PLAYERS | totalNumberOfPlayers < SkipBoModel.MIN_PLAYERS) {
                    broadcastToOneClient(GameEvent.LOBBY_COMMAND_ERROR, "%d is an invalid number of players".formatted(totalNumberOfPlayers), client);
                    return;
                }
                List<ServersClientHandler> selectedClients = new ArrayList<>();
                selectedClients.add(client);
                for (Object unsafePlayerName : playerNames) {
                    String playerName = String.valueOf(unsafePlayerName);
                    ServersClientHandler selectedClient  = playerNamesToClientMap.get(playerName);
                    if (selectedClient != null && selectedClient != client) {
                        selectedClients.add(selectedClient);
                    }
                    else {
                        broadcastToOneClient(GameEvent.LOBBY_COMMAND_ERROR, "%s does not exist in lobby".formatted(playerName), client);
                        return;
                    }

                }
                startGame(selectedClients);

            }
            case PLAYERS -> {
                StringBuilder lobbyInfoBuilder = new StringBuilder("Waiting players:");
                int i = 1;
                for (String playerName : playerNamesToClientMap.keySet()) {
                    if (playerName.equals(playerInfo.getCleanName())) continue;
                    lobbyInfoBuilder.append("\n%d. %s".formatted(i, playerName));
                    i++;
                }
                broadcastToOneClient(GameEvent.LOBBY_INFO, lobbyInfoBuilder.toString(), client);

            }
            default -> broadcastToOneClient(GameEvent.LOBBY_COMMAND_ERROR, "%s is not supported in the lobby".formatted(playerMoveType), client);

        }



    }

    private void broadcastToOneClient(GameEvent gameEvent, String message, ServersClientHandler serversClientHandler) {
        serversClientHandler.addPayloadToOutQueue(lobbyServerPayloadMaker(gameEvent, message));
    }

    private void broadcastToAllExceptOneClients(GameEvent gameEvent, String message, ServersClientHandler exceptThisGuy) {
        for (ServersClientHandler serversClientHandler : lobbyClientList) {
            if (serversClientHandler == exceptThisGuy) {
                continue;
            }
            serversClientHandler.addPayloadToOutQueue(lobbyServerPayloadMaker(gameEvent, message));
        }
    }


    private void broadcastToAllClients(GameEvent gameEvent, String message) {
        for (ServersClientHandler serversClientHandler : lobbyClientList) {
            serversClientHandler.addPayloadToOutQueue(lobbyServerPayloadMaker(gameEvent, message));
        }
    }


    private void removeClientFromLobbyNameList(ServersClientHandler clientToRemove) {
        lobbyClientList.remove(clientToRemove);
        playerInfoToClientMap.remove(clientToRemove.getPlayerInfo());
        playerNamesToClientMap.remove(clientToRemove.getPlayerInfo().name);

    }

    public ServersClientHandler performHandshake(Socket client_conn) {
        InetAddress clientIPAddress = client_conn.getInetAddress();
        try  {
            ServersClientHandler newClient = new ServersClientHandler(client_conn);
            newClient.performHandshake();
            String playerName = newClient.getPlayerInfo().name;
            if (playerNamesToClientMap.containsKey(playerName)) {
                ServerView.printLobbyMessage("Name already exists.");
                throw new IllegalArgumentException() ;
            }
            ServerView.printLobbyMessage("%s: %s joined the lobby".formatted(clientIPAddress, playerName));
            return newClient;
        }
        catch (IOException | ClassNotFoundException | IllegalArgumentException e) {
            ServerView.printLobbyMessage("Handshake failed (playerInfo not received). Disconnecting "+ clientIPAddress);
            try {
                client_conn.close();
            }
            catch (IOException ignored) {}
            return null;
        }
    }


    public void addNewClientToLobby(Socket client_conn) {
        ServersClientHandler newClient =  performHandshake(client_conn);
        if (newClient == null) return;

        clientECS.submit(()->newClient.startServerHandler(this));
        lobbyClientList.add(newClient);
        playerInfoToClientMap.put(newClient.getPlayerInfo(), newClient);
        playerNamesToClientMap.put(newClient.getPlayerInfo().getCleanName(), newClient);
        broadcastToOneClient(GameEvent.LOBBY_JOINED, "Welcome to the lobby %s!".formatted(newClient.getPlayerInfo().name), newClient);
        broadcastToAllExceptOneClients(GameEvent.LOBBY_INFO, "Welcome to the lobby %s!".formatted(newClient.getPlayerInfo().name), newClient);
    }

    private void kickClientFromLobby(Player_Info playerInfo, String message) {
        ServersClientHandler problemClient = playerInfoToClientMap.remove(playerInfo);
        playerNamesToClientMap.remove(playerInfo.name);
        lobbyClientList.remove(problemClient);
        problemClient.disconnectPermanently();
        broadcastToAllClients(GameEvent.LOBBY_INFO,message);
    }

    private ServerPayload lobbyServerPayloadMaker(GameEvent gameEvent, String message) {
        return new ServerPayload(gameEvent, message, null);
    }


    public void clientConnectionProblemHandlingEngine() {
        while (true) {
            try {
                GameEventWrapper problemEventWrapper = clientECS.take().get();
                GameEvent firstConnectionProblem = problemEventWrapper.gameEvent();
                Player_Info playerInfo = problemEventWrapper.playerInfo();
                String playerName = playerInfo.name;
                switch (firstConnectionProblem) {
                    case CLIENT_DISCONNECTED -> kickClientFromLobby(playerInfo, "%s disconnected".formatted(playerName));
                    case INVALID_PAYLOAD -> kickClientFromLobby(playerInfo, "%s has been kicked due to attempted hacking.".formatted(playerName));
                    case HANDED_OFF_TO_GAME_CONTROLLER-> Utils.debugPrint("%s %s".formatted(playerName, firstConnectionProblem.name()));
                    case CLIENT_TERMINATED_BY_OTHERS-> {} //ignore
                    default -> throw new RuntimeException("This shouldn't happen");
                }
            }
            catch (InterruptedException e) {
                clientES.shutdownNow();
                Thread.currentThread().interrupt();
            }
            catch (ExecutionException e) {
                throw new RuntimeException(e);
            }


        }

    }


    @Override
    public void run() {
        clientConnectionProblemHandlingEngine();
    }






}
