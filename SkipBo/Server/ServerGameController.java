package SkipBo.Server;

import SkipBo.Common.Debug;
import SkipBo.Common.Player;
import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.ServerToClient.GameEvent;
import SkipBo.Common.ServerToClient.PlayerTurnInfo;
import SkipBo.Common.ServerToClient.GameEventWrapper;
import SkipBo.Common.ServerToClient.ServerPayload;

import java.util.*;
import java.util.concurrent.*;

public class ServerGameController extends Thread implements ServerModelObserver {



    private final ExecutorService gameES;
    private final ExecutorCompletionService <GameEvent> gameECS;
    private final Map<Player, ServersClientHandler> playerToClientHandlers = new ConcurrentHashMap<>();
    private final SkipBo skipBo;
    private final ServerView serverView;

    public UUID getGameID() {
        return skipBo.gameID;
    }



    public ServerGameController(List<ServersClientHandler> clientList) {
        List<Player> playerList = new ArrayList<>();
        int numOfPlayers = clientList.size();
        gameES = Executors.newFixedThreadPool(numOfPlayers+1);
        gameECS = new ExecutorCompletionService<>(gameES);
        for (int i = 0; i < numOfPlayers; i++) {
            Player player = clientList.get(i).getPlayer();
            playerList.add(player);
            ServersClientHandler serversClientHandler = clientList.get(i);
            playerToClientHandlers.put(player, serversClientHandler);
            gameECS.submit(serversClientHandler::startServerHandler); //opens game event tunnel with client
        }
        serverView = new ServerView(this);
        skipBo = new SkipBo(playerList);
        skipBo.addObserver(this);
        skipBo.addObserver(serverView);
    }

    @Override
    public void run() {
        startGame();
    }

    private void startGame(){
        gameECS.submit(skipBo::startGame);
        try {
            GameEvent firstGameEndingEvent = gameECS.take().get();
            if (firstGameEndingEvent.getEventType() == GameEvent.Type.GAME_ENDING_ERROR) {
                gameES.shutdownNow();
            }
            else if (firstGameEndingEvent == GameEvent.GAME_OVER){
                gameES.shutdownNow(); // todo maybe add an optional new game
            }
            else {
                throw new RuntimeException("Unexpected event passed internally: " + firstGameEndingEvent);
            }
            serverView.printGameEndingEvent(firstGameEndingEvent);
        }
        catch (InterruptedException e) {
            gameES.shutdownNow();
        }
        catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }


//    public static void addNewGameAndStart(List<ServersClientHandler> clientList) {
//
//        List<Player> playerList = new ArrayList<>();
//        Map<Player, ServersClientHandler> playerToClientMap = new ConcurrentHashMap<>();
//
//        int numOfPlayers = clientList.size();
//        ExecutorService clientsES = Executors.newFixedThreadPool(numOfPlayers);
//        ExecutorCompletionService <GameEvent> clientsECS = new ExecutorCompletionService<>(clientsES);
//        for (int i = 0; i < numOfPlayers; i++) {
//            Player player = clientList.get(i).getPlayer();
//            playerList.add(player);
//            ServersClientHandler serversClientHandler = clientList.get(i);
//            playerToClientMap.put(player, serversClientHandler);
//            clientsECS.submit(serversClientHandler::startServerHandler); //opens game event tunnel with client
//        }
//
//        ServerGameController newGameController = new ServerGameController(clientsES, clientsECS);
//
//        SkipBo skipbo = new SkipBo(playerList);
//        UUID gameID = skipbo.gameID;
//
//        playerToClientHandlerMaps.put(skipbo.gameID, playerToClientMap);
//        skipBos.put(gameID, skipbo);
//        skipbo.addObserver(newGameController);
//        skipbo.addObserver(new ServerView());
//
//        gameControllers.put(gameID, newGameController);
//
//
//        clientsECS.submit(skipbo::startGame);
//
//        newGameController.start();
//    }


    public static void handleIncomingClientPayload(ClientPayload clientPayload) {
        SkipBo skipBo = ServerLobbyManager.gameControllers.get(clientPayload.gameID()).skipBo;
        if (skipBo == null) throw new RuntimeException("Game not found");
        skipBo.enqueuePlayerMove(clientPayload.playerMove());
    }



//    public static void handleClientErrors(ServersClientHandler disconnectedClient, GameEvent networkError) {
//        if (networkError.getEventType() == GameEvent.Type.GAME_ENDING_ERROR) {
//            ServerView.printFatalError(networkError);
//            UUID gameToClose = getProblemGame(disconnectedClient);
//            if (gameToClose != null) {terminateGameAndDisconnectClients(gameToClose, networkError);}
//        }
//        else {
//            throw new RuntimeException();
//        }
//    }

//    private static void terminateGameAndDisconnectClients(UUID gameToClose, GameEvent networkError) {
//        ServerPayload disconnectPayload = new ServerPayload(networkError, "Unexpected event has occurred. Terminating game", null);
//        sendPayloadToAll(gameToClose, disconnectPayload);
//        playerToClientHandlerMaps.remove(gameToClose);
//        skipBos.remove(gameToClose);
//    }

//    private static UUID getProblemGame(ServersClientHandler disconnectedClient) {
//        for (Map.Entry<UUID, Map<Player, ServersClientHandler>> uuidMapEntry : playerToClientHandlerMaps.entrySet()) {
//            UUID gameID = uuidMapEntry.getKey();
//            Map<Player, ServersClientHandler> playerToServerHandlerMap = uuidMapEntry.getValue();
//            if (playerToServerHandlerMap.containsValue(disconnectedClient)) {
//                return gameID;
//            }
//        }
//        return null;
//    }


    @Override
    public void onEvent(SkipBo skipBo, GameEventWrapper gameEventWrapper) {
        //unwraps gameEventWrapper to find optional targetedPlayer
        GameEvent gameEvent = gameEventWrapper.gameEvent();
        Player targetedPlayer = gameEventWrapper.targetedPlayer();


        //set up commonly used variables in switch cases
        ServerPayload serverPayload;
        String messageForAll, messageForAllExceptPlayer, messageForPlayer;
        Player currentPlayer = skipBo.playerList.get(skipBo.currentPlayerIndex);
        GameEvent.Type gameEventType = gameEvent.getEventType();

        Debug.print("Game sent " + gameEvent);

        switch (gameEvent) {
            case GameEvent.GAME_STARTED -> {
                for (Player player : skipBo.playerList) {
                    PlayerTurnInfo playerInfo = new PlayerTurnInfo(skipBo, player);
                    serverPayload = new ServerPayload(GameEvent.GAME_STARTED, null, playerInfo);
                    sendPayloadToOne(player, serverPayload);
                }
            }
            case GameEvent.GAME_OVER -> {
                Player winningPlayer = skipBo.playerList.get(skipBo.winningPlayerIndex);
                messageForAll = "GAME OVER\nCongratulations! Player %s has won with a winning score of %d!\n".formatted(winningPlayer.name, skipBo.winningScore);

                serverPayload = new ServerPayload(GameEvent.GAME_OVER, messageForAll, null);
                sendPayloadToAll(serverPayload);
            }

            case GameEvent.TURN_ENDED -> {
                messageForAll = "Turn has ended for targetedPlayer %d".formatted(skipBo.currentPlayerIndex);

                serverPayload = new ServerPayload(GameEvent.TURN_ENDED, messageForAll, null);
                sendPayloadToAll(serverPayload);
            }
            case GameEvent.TURN_STARTED -> {
                messageForPlayer = "It is now your turn!";
                serverPayload = new ServerPayload(GameEvent.YOUR_TURN, messageForPlayer, null);
                sendPayloadToOne(currentPlayer, serverPayload);

                messageForAllExceptPlayer = "Turn has started for Player %s".formatted(currentPlayer.name);
                for (Player player : skipBo.playerList) {
                    if (player != currentPlayer) {
                        serverPayload = new ServerPayload(GameEvent.OPPONENT_TURN, messageForAllExceptPlayer, null);
                        sendPayloadToOne(player, serverPayload);
                    }
                }
            }


            case GameEvent.MOVE_MADE -> {
                PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipBo, currentPlayer);
                serverPayload = new ServerPayload(GameEvent.YOU_MOVED, null, playerTurnInfo);
                sendPayloadToOne(currentPlayer, serverPayload);


                for (Player nonPlayer : skipBo.playerList) {
                    if (nonPlayer != currentPlayer) {
                        PlayerTurnInfo nonPlayerTurnInfo = new PlayerTurnInfo(skipBo, nonPlayer);
                        serverPayload = new ServerPayload(GameEvent.OPPONENT_MOVED, null, nonPlayerTurnInfo);
                        sendPayloadToOne(nonPlayer, serverPayload);
                    }
                }
            }

            default -> {
                switch (gameEventType) {
                    case INVALID_MOVE -> {
                        serverPayload = new ServerPayload(gameEvent, null, null);
                        sendPayloadToOne(targetedPlayer, serverPayload);
                    }
                    case SERVER_BROADCAST -> {
                        serverPayload = new ServerPayload(gameEvent, null, null);
                        sendPayloadToAll(serverPayload);
                    }
                }


            }
        };

    }


    private void sendPayloadToAll(ServerPayload serverPayload) {
        for (Map.Entry<Player, ServersClientHandler> player_client : playerToClientHandlers.entrySet()) {
            ServersClientHandler serversClientHandler = player_client.getValue();
            serversClientHandler.addPayloadToOutQueue(serverPayload);
        }
    }

    private void sendPayloadToOne(Player player, ServerPayload serverPayload) {
        ServersClientHandler serversClientHandler = playerToClientHandlers.get(player);
        serversClientHandler.addPayloadToOutQueue(serverPayload);
    }
}
