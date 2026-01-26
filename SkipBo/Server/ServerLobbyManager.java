package SkipBo.Server;

import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.Enums.PlayerMoveType;
import SkipBo.Common.Enums.NetworkError;
import SkipBo.Common.Enums.GameEvent;
import SkipBo.Common.Exceptions.HandshakeFailed;
import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.ServerPayload;
import SkipBo.Common.Utils;
import SkipBo.Common.protocol.Command;
import SkipBo.Common.protocol.common.ErrorCode;
import SkipBo.Common.protocol.common.Feature;
import SkipBo.Common.protocol.server.Error;
import SkipBo.Server.Interfaces.NetworkController;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

public class ServerLobbyManager extends Thread implements NetworkController {

    private final Feature[] supportedFeatures = {Feature.CHAT, Feature.LOBBY};

    public static final Map<UUID, ServerGameController> gameControllers = new ConcurrentHashMap<>();

    private final ExecutorService gameControllerES = Executors.newVirtualThreadPerTaskExecutor();


    //name lists - all connected clients
    private final Map<Player, ServersClientHandler> playerInfoToClientMap = new ConcurrentHashMap<>();
    private final Map<String, ServersClientHandler> cleanPlayerNamesToClientMap = new ConcurrentHashMap<>();
    private final List<ServersClientHandler> lobbyClientList = new CopyOnWriteArrayList<>();


    //lobby tracker

    private final Lobbies lobbies = new Lobbies(this);

    private final int autoStartGamesMinPlayers;


    public ServerLobbyManager() {
        this.autoStartGamesMinPlayers = -1;
    }


    /**
     * @param autoStartGamesMinPlayers minimum number of players to start a game automatically
     * @requires  autoStartGamesMinPlayers >= -1
     */
    public ServerLobbyManager(int autoStartGamesMinPlayers) {
        this.autoStartGamesMinPlayers = autoStartGamesMinPlayers;
    }



    @Override
    public void run() {
        if (autoStartGamesMinPlayers >= Skipbo.MIN_PLAYERS && autoStartGamesMinPlayers <= Skipbo.MAX_PLAYERS) {
            startAutoGameStarter();
        }
    }

    private void startAutoGameStarter() {
        while (true) {
            if (lobbyClientList.size() >= autoStartGamesMinPlayers) {
                ArrayList<ServersClientHandler> randomPlayers = new ArrayList<>();
                for (int i = 0; i < autoStartGamesMinPlayers; i++) {
                    randomPlayers.add(lobbyClientList.removeFirst());
                }
                startGame(randomPlayers);
            }
        }
    }


    /**
     * Start a new game controller for the provided clients and register it.
     *
     * @param selectedClients clients selected to play the game
     * @requires selectedClients != null
     */
    public void startGame(List<ServersClientHandler> selectedClients) {
//        for (ServersClientHandler selectedClient : selectedClients) {
//            removeClientFromLobbyNameList(selectedClient); //is this really necessary?
//        }


        ServerGameController newGame = new ServerGameController(selectedClients);
        gameControllers.put(newGame.getGameID(), newGame);
        gameControllerES.submit(newGame::start);
    }



    @Override
    public void processClientPayload(ClientPayload clientPayload) {
        PlayerMove playerMove = clientPayload.playerMove();
        PlayerMoveType playerMoveType = playerMove.playerMoveType();
        List args = playerMove != null ? playerMove.arguments() : null;


        UUID requestingPlayerID = playerMove.PlayerID();
        Player requestingPlayer = Player.findPlayerFromID(playerInfoToClientMap.keySet(), requestingPlayerID);
        ServersClientHandler client = playerInfoToClientMap.get(requestingPlayer);

        switch (playerMoveType) {
            case CHAT -> {
                String formattedPlayerChatMessage = ServerView.formatPlayerChatMessage(playerMove, requestingPlayer);
                broadcastToOneClient(GameEvent.CHAT_FROM_YOU, formattedPlayerChatMessage, client);
                broadcastToAllExceptOneClients(GameEvent.CHAT_FROM_OTHERS, formattedPlayerChatMessage, client);
                ServerView.printLobbyMessage(formattedPlayerChatMessage);
            }

            case CREATE_LOBBY ->{
                if (lobbies.clientInALobby(client)) {
                    client.send(new Error(ErrorCode.COMMAND_NOT_ALLOWED));
                    return;
                }
                String newLobbyName = (String) args.getFirst();
                if (!lobbies.validNewLobbyName(newLobbyName)) {
                    client.send(new Error(ErrorCode.NAME_IN_USE));
                }
                else lobbies.create(client, newLobbyName);
            }

            case JOIN_LOBBY ->{
                if (lobbies.clientInALobby(client)) {
                    client.send(new Error(ErrorCode.COMMAND_NOT_ALLOWED));
                    return;
                }

                String lobbyName = (String) args.getFirst();
                if (!lobbies.lobbyExists(lobbyName)) {
                    client.send(new Error(ErrorCode.INVALID_ARGUMENT));
                    return;
                }
                lobbies.join(client, lobbyName);
            }

            case START_LOBBY ->{
                String lobbyName = (String) args.getFirst();
                if (!lobbies.lobbyExists(lobbyName)) {
                    client.send(new Error(ErrorCode.INVALID_ARGUMENT));
                    return;
                }

                if (!lobbies.clientInThisLobby(lobbyName, client)) {
                    client.send(new Error(ErrorCode.COMMAND_NOT_ALLOWED));
                    return;
                }

                lobbies.start(client, lobbyName);
            }
            case INFO -> {
                String lobbyInfo = lobbies.getInfo();
                client.send(lobbyInfo);
            }

            case HOST_GAME -> {
                List playerNames = playerMove.arguments(); //might cause issues
                int totalNumberOfPlayers = playerNames.size() + 1;
                if (totalNumberOfPlayers > Skipbo.MAX_PLAYERS | totalNumberOfPlayers < Skipbo.MIN_PLAYERS) {
                    broadcastToOneClient(GameEvent.LOBBY_COMMAND_ERROR, "%d is an invalid number of players".formatted(totalNumberOfPlayers), client);
                    return;
                }
                List<ServersClientHandler> selectedClients = new ArrayList<>();
                selectedClients.add(client);
                for (Object unsafePlayerName : playerNames) {
                    String playerName = String.valueOf(unsafePlayerName);
                    ServersClientHandler selectedClient  = cleanPlayerNamesToClientMap.get(playerName);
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

            default -> broadcastToOneClient(GameEvent.LOBBY_COMMAND_ERROR, "%s is not supported in the lobby".formatted(playerMoveType), client);

        }
    }

    private String getConnectedPlayers(Player playerInfo) {
        StringBuilder playersInfoBuilder = new StringBuilder("Waiting players:");
        int i = 1;
        for (String playerName : cleanPlayerNamesToClientMap.keySet()) {
            if (playerName.equals(playerInfo.getName())) continue;
            playersInfoBuilder.append("\n%d. %s".formatted(i, playerName));
            i++;
        }
        String waitingPlayers = playersInfoBuilder.toString();
        return waitingPlayers;
    }

    private void removeClientFromLobbyNameList(ServersClientHandler clientToRemove) {
        lobbyClientList.remove(clientToRemove);
        playerInfoToClientMap.remove(clientToRemove.getPlayer());
        cleanPlayerNamesToClientMap.remove(clientToRemove.getPlayer().getName());
    }

    /**
     * Create and initialize a new ServersClientHandler for an incoming client socket.
     *
     * @param client_conn socket connected to the client
     * @return initialized ServersClientHandler or null if handshake failed
     * @requires client_conn != null
     * @ensures (\result == null) || (\result.getPlayer() != null)
     */
    private ServersClientHandler returnNewClientIfValidated(Socket client_conn) {
        InetAddress clientIPAddress = client_conn.getInetAddress();
        try  {
            ServersClientHandler newClient = new ServersClientHandler(client_conn, this);
            ServerView.printLobbyMessage("%s: %s joined the lobby".formatted(clientIPAddress, newClient.getPlayer().getFormattedName()));
            return newClient;
        }
        catch (IOException | ClassNotFoundException | IllegalArgumentException | HandshakeFailed e) {
            ServerView.printLobbyMessage("Handshake failed (troubleCausingPlayer not received). Disconnecting "+ clientIPAddress);
            try {
                client_conn.close();
            }
            catch (IOException ignored) {}
            return null;
        }
    }


    /**
     * Add a newly connected client to the lobby lists and notify other players.
     *
     * @param client_conn connected client socket
     * @requires client_conn != null
     * @ensures if (\result != null) then client is added to lobby lists
     */
    public void addNewClientToLobby(Socket client_conn) {
        ServersClientHandler newClient =  returnNewClientIfValidated(client_conn);
        if (newClient == null) return; //null represents handshake failure/name validation issue
        lobbyClientList.add(newClient);
        playerInfoToClientMap.put(newClient.getPlayer(), newClient);
        cleanPlayerNamesToClientMap.put(newClient.getPlayer().getName(), newClient);
        broadcastToOneClient(GameEvent.LOBBY_JOINED, "Welcome to the lobby %s!".formatted(newClient.getPlayer()
                                                                                                   .getFormattedName()), newClient);
        broadcastToAllExceptOneClients(GameEvent.LOBBY_INFO, "Welcome to the lobby %s!".formatted(newClient.getPlayer()
                                                                                                           .getFormattedName()), newClient);
    }

    /**
     * Remove the problematic client from lobby lists, disconnect them and notify the lobby.
     *
     * @param playerInfo the player to remove
     * @param message message to broadcast
     * @requires troubleCausingPlayer != null
     */
    private void kickClientFromLobby(Player playerInfo, String message) {
        ServersClientHandler problemClient = playerInfoToClientMap.remove(playerInfo);
        cleanPlayerNamesToClientMap.remove(playerInfo.getName());
        lobbyClientList.remove(problemClient);
        problemClient.killClient();
        broadcastToAllClients(GameEvent.LOBBY_INFO,message);
        ServerView.printLobbyMessage(message);
    }


    /**
     * @implSpec <p><b>@Ensures</b> </p> everyone in the lobby is notified but only the problematic client is disconnected
     */

    @Override
    public void handleNetworkError(NetworkError networkError, ServersClientHandler serversClientHandler) {
        Player playerInfo = serversClientHandler.getPlayer();
        String playerName = playerInfo.getFormattedName();
        Utils.debugPrint("Lobby Manager: Network Error %s from %s".formatted(networkError, playerName));
        switch (networkError) {
            case CLIENT_DISCONNECTED -> kickClientFromLobby(playerInfo, "%s disconnected".formatted(playerName));
            case INVALID_PAYLOAD -> kickClientFromLobby(playerInfo, "%s has been kicked due to attempted hacking.".formatted(playerName));
            default -> throw new RuntimeException("This shouldn't happen");
        }

    }

    @Override
    public Feature[] getSupportedFeatures() {
        return supportedFeatures;
    }

    @Override
    public Command validateConnectingPlayer(Player player) {
        String name = player.getName();
        if (!Player.playerNameValid(name)) {
            ServerView.printLobbyMessage("Invalid player name from %s".formatted(name));
            return new Error(ErrorCode.INVALID_PLAYER_NAME);
        }

        if (cleanPlayerNamesToClientMap.containsKey(name)) {
            ServerView.printLobbyMessage("Name already exists for %s".formatted(name));
            return new Error(ErrorCode.NAME_IN_USE);
        }

        return null;
    }

    private void broadcastToOneClient(GameEvent gameEvent, String message, ServersClientHandler serversClientHandler) {
        serversClientHandler.send(new ServerPayload(gameEvent, message));
    }

    private void broadcastToAllExceptOneClients(GameEvent gameEvent, String message, ServersClientHandler exceptThisGuy) {
        for (ServersClientHandler serversClientHandler : lobbyClientList) {
            if (serversClientHandler == exceptThisGuy) {
                continue;
            }
            serversClientHandler.send(new ServerPayload(gameEvent, message));
        }
    }


    private void broadcastToAllClients(GameEvent gameEvent, String message) {
        for (ServersClientHandler serversClientHandler : lobbyClientList) {
            serversClientHandler.send(new ServerPayload(gameEvent, message));
        }
    }

}
