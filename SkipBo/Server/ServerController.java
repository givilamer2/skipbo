package SkipBo.Server;

import SkipBo.Common.Player;
import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.ServerToClient.GameEvent;
import SkipBo.Common.Unused.NetworkError;
import SkipBo.Common.ServerToClient.PlayerTurnInfo;
import SkipBo.Common.ServerToClient.GameEventWrapper;
import SkipBo.Common.ServerToClient.ServerPayload;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ServerController implements ServerModelObserver {

    private static final Map<UUID, Map<Player, ServerHandler>> gameUUIDToClientsMap = new ConcurrentHashMap<>();

    private static final Map<UUID, ServerModel> gameIDToSkipBoMap = new ConcurrentHashMap<>();

    public void addNewGameAndStart(List<Player> playerList, List<ServerHandler> clientList) {
        ServerModel skipbo = new ServerModel(playerList);
        gameIDToSkipBoMap.put(skipbo.gameID, skipbo);
        Map<Player, ServerHandler> playerAndClientMap = new ConcurrentHashMap<>();
        for (int i = 0; i < playerList.size(); i++) {
            Player player = playerList.get(i);
            ServerHandler client = clientList.get(i);
            playerAndClientMap.put(player, client);
            client.run();
        }
        gameUUIDToClientsMap.put(skipbo.gameID, playerAndClientMap);
        skipbo.addObserver(this);
        skipbo.addObserver(new ServerView());
        skipbo.startGame();
    }


    public void handleIncomingClientPayload(ClientPayload clientPayload) {
        ServerModel serverModel = gameIDToSkipBoMap.get(clientPayload.gameID());
        if (serverModel == null) throw new RuntimeException("Game not found");

        serverModel.enqueuePlayerMove(clientPayload.playerMove());
    }



    public static void handleClientErrors(ServerHandler serverHandler, NetworkError networkError) {
    }

    public static void addClient(UUID gameSerial, ServerHandler connectedClient, Player player) {
        if (!gameUUIDToClientsMap.containsKey(gameSerial)) {
            Map<Player, ServerHandler> newGameMap = new ConcurrentHashMap<>();
            newGameMap.put(player, connectedClient);
            gameUUIDToClientsMap.put(gameSerial, newGameMap);
        }
        else {
            gameUUIDToClientsMap.get(gameSerial).put(player, connectedClient);
        }
    }



    @Override
    public void onEvent(ServerModel serverModel, GameEventWrapper gameEventWrapper) {
        GameEvent gameEvent = gameEventWrapper.gameEvent();
        Player targetedPlayer = gameEventWrapper.targetedPlayer();

        ServerPayload serverPayload;
        String messageForAll, messageForAllExceptPlayer, messageForPlayer;
        Player currentPlayer = serverModel.playerList.get(serverModel.currentPlayerIndex);
        GameEvent.Type gameEventType = gameEvent.getEventType();

        switch (gameEvent) {
            case GameEvent.GAME_STARTED -> {
                for (Player player : serverModel.playerList) {
                    PlayerTurnInfo playerInfo = new PlayerTurnInfo(serverModel, player);
                    serverPayload = new ServerPayload(GameEvent.GAME_STARTED, null, playerInfo);
                    sendPayloadToOne(serverModel.gameID, player, serverPayload);
                }
            }
            case GameEvent.GAME_OVER -> {
                Player winningPlayer = serverModel.playerList.get(serverModel.winningPlayerIndex);
                messageForAll = "GAME OVER\nCongratulations! Player %s has won with a winning score of %d!\n".formatted(winningPlayer.name, serverModel.winningScore);

                serverPayload = new ServerPayload(GameEvent.GAME_OVER, messageForAll, null);
                sendPayloadToAll(serverModel.gameID, serverPayload);
            }

            case GameEvent.TURN_ENDED -> {
                messageForAll = "Turn has ended for targetedPlayer %d".formatted(serverModel.currentPlayerIndex);

                serverPayload = new ServerPayload(GameEvent.TURN_ENDED, messageForAll, null);
                sendPayloadToAll(serverModel.gameID, serverPayload);
            }
            case GameEvent.TURN_STARTED -> {
                messageForPlayer = "It is now your turn!";
                serverPayload = new ServerPayload(GameEvent.YOUR_TURN, messageForPlayer, null);
                sendPayloadToOne(serverModel.gameID, currentPlayer, serverPayload);

                messageForAllExceptPlayer = "Turn has started for Player %s".formatted(currentPlayer.name);
                for (Player player : serverModel.playerList) {
                    if (player != currentPlayer) {
                        serverPayload = new ServerPayload(GameEvent.OPPONENT_TURN, messageForAllExceptPlayer, null);
                        sendPayloadToOne(serverModel.gameID, player, serverPayload);
                    }
                }
            }

            case GameEvent.MOVE_MADE -> {
                PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(serverModel, currentPlayer);
                serverPayload = new ServerPayload(GameEvent.YOU_MOVED, null, playerTurnInfo);
                sendPayloadToOne(serverModel.gameID, currentPlayer, serverPayload);


                for (Player nonPlayer : serverModel.playerList) {
                    if (nonPlayer != currentPlayer) {
                        PlayerTurnInfo nonPlayerTurnInfo = new PlayerTurnInfo(serverModel, nonPlayer);
                        serverPayload = new ServerPayload(GameEvent.OPPONENT_MOVED, null, nonPlayerTurnInfo);
                        sendPayloadToOne(serverModel.gameID, nonPlayer, serverPayload);
                    }
                }
            }

//            case GameEvent.NOT_YOUR_TURN -> {
//                serverPayload = new ServerPayload(gameEvent, null, null);
//                sendPayloadToOne(skipBo.gameID, targetedPlayer, serverPayload);
//
//            }

            default -> {
                switch (gameEventType) {
                    case INVALID_MOVE -> {
                        serverPayload = new ServerPayload(gameEvent, null, null);
                        sendPayloadToOne(serverModel.gameID, targetedPlayer, serverPayload);
                    }
                    case SERVER_BROADCAST -> {
                        serverPayload = new ServerPayload(gameEvent, null, null);
                        sendPayloadToAll(serverModel.gameID, serverPayload);
                    }
                }


            }
        };

    }


    private static void sendPayloadToAll(UUID gameSerial, ServerPayload serverPayload) {
        for (Map.Entry<Player, ServerHandler> player_client : gameUUIDToClientsMap.get(gameSerial).entrySet()) {
            ServerHandler serverHandler = player_client.getValue();
            serverHandler.sendPayload(serverPayload);
        }
    }

    private static void sendPayloadToOne(UUID gameSerial, Player player, ServerPayload serverPayload) {
        ServerHandler serverHandler = gameUUIDToClientsMap.get(gameSerial).get(player);
        serverHandler.sendPayload(serverPayload);
    }
}
