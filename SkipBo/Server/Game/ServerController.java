package SkipBo.Server.Game;

import SkipBo.Common.*;
import SkipBo.Common.InGame.GameEvent;
import SkipBo.Common.Protocol.NetworkError;
import SkipBo.Common.Protocol.PlayerTurnInfo;
import SkipBo.Common.Protocol.ServerPayload;
import SkipBo.Server.ServerHandler;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class ServerController implements SkipBoObserver {


    public static final Map<UUID, Map<Player, ServerHandler>> clientMap = new ConcurrentHashMap<>();

    public static void handleClientErrors(ServerHandler serverHandler, NetworkError networkError) {
    }

    public static void addClient(UUID gameSerial, ServerHandler connectedClient, Player player) {
        if (!clientMap.containsKey(gameSerial)) {
            Map<Player, ServerHandler> newGameMap = new ConcurrentHashMap<>();
            newGameMap.put(player, connectedClient);
            clientMap.put(gameSerial, newGameMap);
        }
        else {
            clientMap.get(gameSerial).put(player, connectedClient);
        }
    }


    @Override
    public void onEvent(SkipBo skipBo, GameEvent gameEvent) {

        ServerPayload serverPayload;
        String messageForAll, messageForAllExceptPlayer, messageForPlayer;
        Player currentPlayer = skipBo.playerList.get(skipBo.currentPlayerIndex);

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
                messageForAll = "GAME OVER\nCongratulations! SkipBo.Common.Player %s has won with a winning score of %d!\n".formatted(winningPlayer.name, skipBo.winningScore);

                serverPayload = new ServerPayload(GameEvent.GAME_OVER, messageForAll, null);
                sendPayloadToAll(skipBo.gameID, serverPayload);
            }

            case GameEvent.TURN_ENDED -> {
                messageForAll = "Turn has ended for player %d".formatted(skipBo.currentPlayerIndex);

                serverPayload = new ServerPayload(GameEvent.TURN_ENDED, messageForAll, null);
                sendPayloadToAll(skipBo.gameID, serverPayload);
            }
            case GameEvent.TURN_STARTED -> {
                messageForPlayer = "It is now your turn!";
                serverPayload = new ServerPayload(GameEvent.YOUR_TURN, messageForPlayer, null);
                sendPayloadToOne(skipBo.gameID, currentPlayer, serverPayload);

                messageForAllExceptPlayer = "Turn has started for player %s".formatted(currentPlayer.name);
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

            case    CARD_NOT_FOUND_IN_HAND, DISCARD_PILE_IS_EMPTY, INVALID_STARTING_CARD_FOR_BUILDING_PILE,
                    INVALID_CARD_FOR_BUILDING_PILE -> {

                serverPayload = new ServerPayload(gameEvent, null, null);
                sendPayloadToOne(skipBo.gameID, currentPlayer, serverPayload);

            }

            case  BUILDING_PILE_COMPLETED,
                  REFILLING_HAND,
                  DRAW_PILE_EMPTY -> {

                serverPayload = new ServerPayload(gameEvent, null, null);
                sendPayloadToAll(skipBo.gameID, serverPayload);

            }


            default -> throw new IllegalStateException("Unexpected value: " + gameEvent);
        };

    }


    private static void sendPayloadToAll(UUID gameSerial, ServerPayload serverPayload) {
        for (Map.Entry<Player, ServerHandler> player_client : clientMap.get(gameSerial).entrySet()) {
            ServerHandler serverHandler = player_client.getValue();
            serverHandler.sendPayload(serverPayload);
        }
    }

    private static void sendPayloadToOne(UUID gameSerial, Player player, ServerPayload serverPayload) {
        ServerHandler serverHandler = clientMap.get(gameSerial).get(player);
        serverHandler.sendPayload(serverPayload);
    }

}
