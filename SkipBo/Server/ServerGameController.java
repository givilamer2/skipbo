package SkipBo.Server;

import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.ClientToServer.PlayerMoveType;
import SkipBo.Common.NetworkError;
import SkipBo.Common.ServerToClient.GameEvent;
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

public class ServerGameController extends Thread implements ServerModelObserver, NetworkController {


    private final Map<Player_Info, ServersClientHandler> playerToClientHandlers = new ConcurrentHashMap<>();
    private final ExecutorService gameES = Executors.newVirtualThreadPerTaskExecutor();
    private final ExecutorCompletionService<GameEventWrapper> gameECS = new ExecutorCompletionService<>(gameES);

    private final SkipBo skipBo;
    private final ServerView serverView;
    private volatile boolean gameEndTriggered = false;



    public ServerGameController(List<ServersClientHandler> clientList) {
        List<Player_Info> playerInfoList = new ArrayList<>();
        int numOfPlayers = clientList.size();
        for (int i = 0; i < numOfPlayers; i++) {
            Player_Info playerInfo = clientList.get(i).getPlayerInfo();
            playerInfoList.add(playerInfo);
            ServersClientHandler serversClientHandler = clientList.get(i);
            playerToClientHandlers.put(playerInfo, serversClientHandler);
            serversClientHandler.setClientPayloadHandler(this);
        }
        serverView = new ServerView(this);
        skipBo = new SkipBo(playerInfoList);
        skipBo.addObserver(this);
        skipBo.addObserver(serverView);
    }

    @Override
    public void handleNetworkError(NetworkError networkError, ServersClientHandler serversClientHandler) {
        if (gameEndTriggered) return;
        gameEndTriggered = true;
        Player_Info player_info = serversClientHandler.getPlayerInfo();
        Utils.debugPrint("Game Controller %s: %s: %s".formatted(Utils.formatUUID(skipBo.gameID), player_info.name, networkError));
        switch (networkError) {
            case CLIENT_DISCONNECTED -> {
                GameEvent clientDisconnected = GameEvent.CLIENT_DISCONNECTED;
                sendPayloadToAll(new ServerPayload(clientDisconnected, "%s disconnected. Terminating game".formatted(player_info.name)));
            }
            case INVALID_PAYLOAD -> {
                sendPayloadToAll(new ServerPayload(GameEvent.INVALID_PAYLOAD, "%s sent an malformed payload. Terminating game.".formatted(player_info.name)));
            }
        }
        serverView.printGameEndingEvent(networkError);
        closeAllPlayerConnections();
    }


    @Override
    public void run() {
        startGame();
    }

    private void startGame() {
        skipBo.startGame();
    }

    private void closeAllPlayerConnections() {
        for (ServersClientHandler serversClientHandler : playerToClientHandlers.values()) {
            serversClientHandler.killClient();
        }
    }


    public void processClientPayload(ClientPayload clientPayload) {
        SkipBo skipBo = ServerLobbyManager.gameControllers.get(clientPayload.gameID()).skipBo;
        if (skipBo == null) throw new RuntimeException("Game not found");
        PlayerMove playerMove = clientPayload.playerMove();

        if (playerMove.playerMoveType() == PlayerMoveType.CHAT) {
            handleChatMessage(playerMove);
        }
        else {
            skipBo.enqueuePlayerMove(playerMove);
        }

    }



    private void handleChatMessage(PlayerMove playerMove) {

        Player_Info playerInfo = this.skipBo.playerInfoList.stream()
                                                           .filter(p -> p.samePlayerID(playerMove.PlayerID()))
                                                           .findAny()
                                                           .get();
        String formatted_chat_message = ServerView.formatPlayerChatMessage(playerMove, playerInfo);
        serverView.printGameMessage(formatted_chat_message);
        sendPayloadToOne(playerInfo, new ServerPayload(GameEvent.CHAT_FROM_YOU, formatted_chat_message, null));
        sendPayloadToAllExcept(playerInfo, new ServerPayload(GameEvent.CHAT_FROM_OTHERS, formatted_chat_message, null));
    }


    @Override
    public void handleSkipBoEvent(SkipBo skipBo, GameEventWrapper gameEventWrapper) {
        //unwraps gameEventWrapper to find optional targetedPlayer
        GameEvent gameEvent = gameEventWrapper.gameEvent();
        Player_Info targetedPlayerInfo = gameEventWrapper.playerInfo();

        //set up commonly used variables in switch cases
        ServerPayload serverPayload;
        Player_Info currentPlayerInfo = skipBo.playerInfoList.get(skipBo.currentPlayerIndex);
        GameEvent.Type gameEventType = gameEvent.getEventType();

        Utils.debugPrint("Game %s: %s".formatted(Utils.formatUUID(skipBo.gameID),gameEvent));

        switch (gameEvent) {
            case GameEvent.GAME_STARTED -> {
                for (Player_Info player : skipBo.playerInfoList) {
                    PlayerTurnInfo playerInfo = new PlayerTurnInfo(skipBo, player);
                    serverPayload = new ServerPayload(gameEvent, playerInfo);
                    sendPayloadToOne(player, serverPayload);
                }
            }
            case GameEvent.GAME_OVER -> {
                for (Player_Info player : skipBo.playerInfoList) {
                    PlayerTurnInfo playerInfo = new PlayerTurnInfo(skipBo, player);
                    serverPayload = new ServerPayload(gameEvent, playerInfo);
                    sendPayloadToOne(player, serverPayload);
                    //todo maybe kill all
                }
            }

            case GameEvent.TURN_ENDED -> {
                serverPayload = new ServerPayload(GameEvent.TURN_ENDED);
                sendPayloadToAll(serverPayload);
            }
            case GameEvent.TURN_STARTED -> {
                PlayerTurnInfo playerInfo = new PlayerTurnInfo(skipBo, currentPlayerInfo);
                serverPayload = new ServerPayload(GameEvent.YOUR_TURN, playerInfo);
                sendPayloadToOne(currentPlayerInfo, serverPayload);
                for (Player_Info player : skipBo.playerInfoList) {
                    if (!player.equals(currentPlayerInfo)) {
                        serverPayload = new ServerPayload(GameEvent.OPPONENT_TURN);
                        sendPayloadToOne(player, serverPayload);
                    }
                }
            }
            case GameEvent.MOVE_MADE -> {
                PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipBo, currentPlayerInfo);
                serverPayload = new ServerPayload(GameEvent.YOU_MOVED, playerTurnInfo);
                sendPayloadToOne(currentPlayerInfo, serverPayload);
                for (Player_Info nonPlayerInfo : skipBo.playerInfoList) {
                    if (!nonPlayerInfo.equals(currentPlayerInfo)) {
                        PlayerTurnInfo nonPlayerTurnInfo = new PlayerTurnInfo(skipBo, nonPlayerInfo);
                        serverPayload = new ServerPayload(GameEvent.OPPONENT_MOVED, nonPlayerTurnInfo);
                        sendPayloadToOne(nonPlayerInfo, serverPayload);
                    }
                }
            }

            default -> {
                switch (gameEventType) {
                    case INVALID_MOVE -> {
                        serverPayload = new ServerPayload(gameEvent);
                        sendPayloadToOne(targetedPlayerInfo, serverPayload);
                    }
                    case GAME_NOTIFICATION, GAME_ENDING_ERROR -> {
                        serverPayload = new ServerPayload(gameEvent);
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


    public UUID getGameID() {
        return skipBo.gameID;
    }
}
