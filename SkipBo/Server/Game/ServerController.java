package SkipBo.Server.Game;

import SkipBo.Client.ClientPayload;
import SkipBo.Common.*;
import SkipBo.Common.InGame.GameEvent;
import SkipBo.Common.Protocol.NetworkError;
import SkipBo.Common.Protocol.PlayerTurnInfo;
import SkipBo.Server.GameEventWrapper;
import SkipBo.Server.ServerPayload;
import SkipBo.Server.ServerHandler;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ServerController implements SkipBoObserver {

    private static final Map<UUID, Map<Player, ServerHandler>> gameUUIDToClientsMap = new ConcurrentHashMap<>();

    private static final Map<UUID, SkipBo> gameIDToSkipBoMap = new ConcurrentHashMap<>();

    public void addNewGameAndStart(List<Player> playerList, List<ServerHandler> clientList) {
        SkipBo skipbo = new SkipBo(playerList);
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
        SkipBo skipBo = gameIDToSkipBoMap.get(clientPayload.gameID());
        if (skipBo == null) throw new RuntimeException("Game not found");

        skipBo.enqueuePlayerMove(clientPayload.playerMove());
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
    public void onEvent(SkipBo skipBo, GameEventWrapper gameEventWrapper) {
        GameEvent gameEvent = gameEventWrapper.gameEvent();
        Player targetedPlayer = gameEventWrapper.targetedPlayer();

        ServerPayload serverPayload;
        String messageForAll, messageForAllExceptPlayer, messageForPlayer;
        Player currentPlayer = skipBo.playerList.get(skipBo.currentPlayerIndex);
        GameEvent.Type gameEventType = gameEvent.getEventType();

        switch (gameEvent) {
            case GameEvent.GAME_STARTED -> {
                for (Player player : skipBo.playerList) {
                    PlayerTurnInfo playerInfo = new PlayerTurnInfo(skipBo, player);
                    serverPayload = new ServerPayload(GameEvent.GAME_STARTED, null, playerInfo);
                    sendPayloadToOne(skipBo.gameID, player, serverPayload);
                }
            }
            case GameEvent.GAME_OVER -> {
                Player winningPlayer = skipBo.playerList.get(skipBo.winningPlayerIndex);
                messageForAll = "GAME OVER\nCongratulations! Player %s has won with a winning score of %d!\n".formatted(winningPlayer.name, skipBo.winningScore);

                serverPayload = new ServerPayload(GameEvent.GAME_OVER, messageForAll, null);
                sendPayloadToAll(skipBo.gameID, serverPayload);
            }

            case GameEvent.TURN_ENDED -> {
                messageForAll = "Turn has ended for targetedPlayer %d".formatted(skipBo.currentPlayerIndex);

                serverPayload = new ServerPayload(GameEvent.TURN_ENDED, messageForAll, null);
                sendPayloadToAll(skipBo.gameID, serverPayload);
            }
            case GameEvent.TURN_STARTED -> {
                messageForPlayer = "It is now your turn!";
                serverPayload = new ServerPayload(GameEvent.YOUR_TURN, messageForPlayer, null);
                sendPayloadToOne(skipBo.gameID, currentPlayer, serverPayload);

                messageForAllExceptPlayer = "Turn has started for Player %s".formatted(currentPlayer.name);
                for (Player player : skipBo.playerList) {
                    if (player != currentPlayer) {
                        serverPayload = new ServerPayload(GameEvent.OPPONENT_TURN, messageForAllExceptPlayer, null);
                        sendPayloadToOne(skipBo.gameID, player, serverPayload);
                    }
                }
            }

            case GameEvent.MOVE_MADE -> {
                PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipBo, currentPlayer);
                serverPayload = new ServerPayload(GameEvent.YOU_MOVED, null, playerTurnInfo);
                sendPayloadToOne(skipBo.gameID, currentPlayer, serverPayload);


                for (Player nonPlayer : skipBo.playerList) {
                    if (nonPlayer != currentPlayer) {
                        PlayerTurnInfo nonPlayerTurnInfo = new PlayerTurnInfo(skipBo, nonPlayer);
                        serverPayload = new ServerPayload(GameEvent.OPPONENT_MOVED, null, nonPlayerTurnInfo);
                        sendPayloadToOne(skipBo.gameID, nonPlayer, serverPayload);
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
                        sendPayloadToOne(skipBo.gameID, targetedPlayer, serverPayload);
                    }
                    case SERVER_BROADCAST -> {
                        serverPayload = new ServerPayload(gameEvent, null, null);
                        sendPayloadToAll(skipBo.gameID, serverPayload);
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
