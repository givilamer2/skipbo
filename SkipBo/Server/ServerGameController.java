package SkipBo.Server;

import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.ClientToServer.PlayerMoveType;
import SkipBo.Common.GameEvent;
import SkipBo.Common.Player_Info;
import SkipBo.Common.ServerToClient.GameEventWrapper;
import SkipBo.Common.ServerToClient.PlayerTurnInfo;
import SkipBo.Common.ServerToClient.ServerPayload;
import SkipBo.Common.Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

public class ServerGameController extends Thread implements ServerModelObserver, ClientPayloadHandler {

    private final ExecutorService gameES;
    private final ExecutorCompletionService<GameEventWrapper> gameECS;
    private final Map<Player_Info, ServersClientHandler> playerToClientHandlers = new ConcurrentHashMap<>();
    private final SkipBoModel skipBoModel;
    private final ServerView serverView;

    public UUID getGameID() {
        return skipBoModel.gameID;
    }


    public ServerGameController(List<ServersClientHandler> clientList) {
        List<Player_Info> playerInfoList = new ArrayList<>();
        int numOfPlayers = clientList.size();
        gameES = Executors.newFixedThreadPool(numOfPlayers + 1);
        gameECS = new ExecutorCompletionService<>(gameES);
        for (int i = 0; i < numOfPlayers; i++) {
            Player_Info playerInfo = clientList.get(i).getPlayerInfo();
            playerInfoList.add(playerInfo);
            ServersClientHandler serversClientHandler = clientList.get(i);
            playerToClientHandlers.put(playerInfo, serversClientHandler);
            gameECS.submit(() -> serversClientHandler.startServerHandler(this)); //opens game event tunnel with client //
        }
        serverView = new ServerView(this);
        skipBoModel = new SkipBoModel(playerInfoList);
        skipBoModel.addObserver(this);
        skipBoModel.addObserver(serverView);
    }

    @Override
    public void run() {
        startGame();
    }

    private void startGame() {
        gameECS.submit(skipBoModel::startGame);
        while (true) {
            try {
                GameEventWrapper firstGameEndingEventWrapper = gameECS.take().get();
                GameEvent firstGameEndingEvent = firstGameEndingEventWrapper.gameEvent();
                Player_Info player_info = firstGameEndingEventWrapper.playerInfo();
                switch (firstGameEndingEvent) {
                    case GAME_OVER -> {
                        continue;
                    }
                    case CLIENT_DISCONNECTED -> {
                        sendPayloadToAll(new ServerPayload(firstGameEndingEvent, "%s disconnected".formatted(player_info.name), null));
                    }

                    case INVALID_PAYLOAD -> {
                        sendPayloadToAll(new ServerPayload(firstGameEndingEvent, "%s sent an malformed payload".formatted(player_info.name), null));
                    }
                    default -> {
                        if (firstGameEndingEvent.getEventType() == GameEvent.Type.GAME_ENDING_EVENT) {
                            sendPayloadToAll(new ServerPayload(firstGameEndingEvent, null, null));
                        }
                        else {
                            throw new RuntimeException("Unexpected event passed internally: " + firstGameEndingEvent);
                        }
                    }

                }
                gameES.shutdownNow();
                closeAllPlayerConnections();
                serverView.printGameEndingEvent(firstGameEndingEvent);
                break;
            }
            catch (InterruptedException e) {
                gameES.shutdownNow();
                closeAllPlayerConnections();
            }
            catch (ExecutionException e) {
                sendPayloadToAll(new ServerPayload(GameEvent.SERVER_INTERNAL_ERROR, e.getMessage(), null));
                gameES.shutdownNow();
                closeAllPlayerConnections();
                throw new RuntimeException(e);
            }
        }
    }

    private void closeAllPlayerConnections() {
        for (ServersClientHandler serversClientHandler : playerToClientHandlers.values()) {
            serversClientHandler.disconnectPermanently();
        }
    }


    public void handleIncomingClientPayload(ClientPayload clientPayload) {
        SkipBoModel skipBoModel = ServerLobbyManager.gameControllers.get(clientPayload.gameID()).skipBoModel;
        if (skipBoModel == null) throw new RuntimeException("Game not found");
        PlayerMove playerMove = clientPayload.playerMove();

        if (playerMove.playerMoveType() == PlayerMoveType.CHAT) {
            handleChatMessage(playerMove);
        }
        else {
            skipBoModel.enqueuePlayerMove(playerMove);
        }

    }

    private void handleChatMessage(PlayerMove playerMove) {

        Player_Info playerInfo = this.skipBoModel.playerInfoList.stream()
                                                            .filter(p -> p.samePlayerID(playerMove.PlayerID()))
                                                            .findAny()
                                                            .get();
        String formatted_chat_message = ServerView.formatPlayerChatMessage(playerMove, playerInfo);
        serverView.printGameMessage(formatted_chat_message);
        sendPayloadToOne(playerInfo, new ServerPayload(GameEvent.CHAT_FROM_YOU, formatted_chat_message, null));
        sendPayloadToAllExcept(playerInfo, new ServerPayload(GameEvent.CHAT_FROM_OTHERS, formatted_chat_message, null));
    }


    @Override
    public void onEvent(SkipBoModel skipBoModel, GameEventWrapper gameEventWrapper) {
        //unwraps gameEventWrapper to find optional targetedPlayer
        GameEvent gameEvent = gameEventWrapper.gameEvent();
        Player_Info targetedPlayerInfo = gameEventWrapper.playerInfo();


        //set up commonly used variables in switch cases
        ServerPayload serverPayload;
        String messageForAll, messageForAllExceptPlayer, messageForPlayer;
        Player_Info currentPlayerInfo = skipBoModel.playerInfoList.get(skipBoModel.currentPlayerIndex);
        GameEvent.Type gameEventType = gameEvent.getEventType();

        Utils.debugPrint("Game sent " + gameEvent);

        switch (gameEvent) {
            case GameEvent.GAME_STARTED -> {
                for (Player_Info player : skipBoModel.playerInfoList) {
                    PlayerTurnInfo playerInfo = new PlayerTurnInfo(skipBoModel, player);
                    serverPayload = new ServerPayload(GameEvent.GAME_STARTED, null, playerInfo);
                    sendPayloadToOne(player, serverPayload);
                }
            }
            case GameEvent.GAME_OVER -> {
                for (Player_Info player : skipBoModel.playerInfoList) {
                    PlayerTurnInfo playerInfo = new PlayerTurnInfo(skipBoModel, player);
                    serverPayload = new ServerPayload(GameEvent.GAME_OVER, null, playerInfo);
                    sendPayloadToOne(player, serverPayload);
                }
            }

            case GameEvent.TURN_ENDED -> {
                serverPayload = new ServerPayload(GameEvent.TURN_ENDED, null, null);
                sendPayloadToAll(serverPayload);
            }
            case GameEvent.TURN_STARTED -> {
                PlayerTurnInfo playerInfo = new PlayerTurnInfo(skipBoModel, currentPlayerInfo);
                serverPayload = new ServerPayload(GameEvent.YOUR_TURN, null, playerInfo);
                sendPayloadToOne(currentPlayerInfo, serverPayload);
                for (Player_Info player : skipBoModel.playerInfoList) {
                    if (!player.equals(currentPlayerInfo)) {
                        serverPayload = new ServerPayload(GameEvent.OPPONENT_TURN, null, null);
                        sendPayloadToOne(player, serverPayload);
                    }
                }
            }
            case GameEvent.MOVE_MADE -> {
                PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipBoModel, currentPlayerInfo);
                serverPayload = new ServerPayload(GameEvent.YOU_MOVED, null, playerTurnInfo);
                sendPayloadToOne(currentPlayerInfo, serverPayload);


                for (Player_Info nonPlayerInfo : skipBoModel.playerInfoList) {
                    if (!nonPlayerInfo.equals(currentPlayerInfo)) {
                        PlayerTurnInfo nonPlayerTurnInfo = new PlayerTurnInfo(skipBoModel, nonPlayerInfo);
                        serverPayload = new ServerPayload(GameEvent.OPPONENT_MOVED, null, nonPlayerTurnInfo);
                        sendPayloadToOne(nonPlayerInfo, serverPayload);
                    }
                }
            }

            default -> {
                switch (gameEventType) {
                    case INVALID_MOVE -> {
                        serverPayload = new ServerPayload(gameEvent, null, null);
                        sendPayloadToOne(targetedPlayerInfo, serverPayload);
                    }
                    case GAME_NOTIFICATION -> {
                        serverPayload = new ServerPayload(gameEvent, null, null);
                        sendPayloadToAll(serverPayload);
                    }
                }


            }
        }
        ;

    }


    private void sendPayloadToAll(ServerPayload serverPayload) {
        for (Map.Entry<Player_Info, ServersClientHandler> player_client : playerToClientHandlers.entrySet()) {
            ServersClientHandler serversClientHandler = player_client.getValue();
            serversClientHandler.addPayloadToOutQueue(serverPayload);
        }
    }

    private void sendPayloadToAllExcept(Player_Info exceptThisPlayerInfo, ServerPayload serverPayload) {
        for (Map.Entry<Player_Info, ServersClientHandler> player_client : playerToClientHandlers.entrySet()) {
            Player_Info playerInfo = player_client.getKey();
            if (playerInfo.equals(exceptThisPlayerInfo)) {
                continue;
            }
            ServersClientHandler serversClientHandler = player_client.getValue();
            serversClientHandler.addPayloadToOutQueue(serverPayload);
        }
    }

    private void sendPayloadToOne(Player_Info playerInfo, ServerPayload serverPayload) {
        ServersClientHandler serversClientHandler = playerToClientHandlers.get(playerInfo);
        serversClientHandler.addPayloadToOutQueue(serverPayload);
    }
}
