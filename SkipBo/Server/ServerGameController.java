package SkipBo.Server;

import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.ClientToServer.PlayerMoveType;
import SkipBo.Common.NetworkError;
import SkipBo.Common.GameEvent;
import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.GameEventWrapper;
import SkipBo.Common.ServerToClient.PlayerTurnInfo;
import SkipBo.Common.ServerToClient.ServerPayload;
import SkipBo.Common.Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

public class ServerGameController extends Thread implements SkipBoObserver, NetworkController {


    private final Map<Player, ServersClientHandler> playerToClientHandlers = new ConcurrentHashMap<>();
    private final SkipBo skipBo;
    private final ServerView serverView;
    private volatile boolean gameEndTriggered = false;



    public ServerGameController(List<ServersClientHandler> clientList) {
        List<Player> playerInfoList = new ArrayList<>();
        int numOfPlayers = clientList.size();
        for (int i = 0; i < numOfPlayers; i++) {
            Player playerInfo = clientList.get(i).getPlayer();
            playerInfoList.add(playerInfo);
            ServersClientHandler serversClientHandler = clientList.get(i);
            playerToClientHandlers.put(playerInfo, serversClientHandler);
            serversClientHandler.swapNetworkController(this);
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
        Player player_ = serversClientHandler.getPlayer();
        Utils.debugPrint("Game Controller %s: %s: %s".formatted(Utils.formatUUID(skipBo.gameID), player_.name, networkError));
        switch (networkError) {
            case CLIENT_DISCONNECTED -> {
                GameEvent clientDisconnected = GameEvent.CLIENT_DISCONNECTED;
                sendPayloadToAll(new ServerPayload(clientDisconnected, "%s disconnected. Terminating game".formatted(player_.name)));
            }
            case INVALID_PAYLOAD -> {
                sendPayloadToAll(new ServerPayload(GameEvent.INVALID_PAYLOAD, "%s sent an malformed payload. Terminating game.".formatted(player_.name)));
            }
        }
        serverView.printGameEndingEvent(networkError);
        closeAllPlayerConnections();
    }


    @Override
    public void run() {
        skipBo.startGame();
    }

    private void closeAllPlayerConnections() {
        for (ServersClientHandler serversClientHandler : playerToClientHandlers.values()) {
            serversClientHandler.killClient();
        }
    }


    @Override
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

        Player playerInfo = this.skipBo.playerList.stream()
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
        GameEvent.Type gameEventType = gameEvent.getEventType();

        Player currentPlayerInfo = skipBo.playerList.get(skipBo.currentPlayerIndex);
        PlayerMove playerMove = gameEventWrapper.playerMove();

        //set up commonly used variables in switch cases
        ServerPayload serverPayload;

        Utils.debugPrint("Game %s: %s".formatted(Utils.formatUUID(skipBo.gameID),gameEvent));

        switch (gameEvent) {
            case GameEvent.GAME_STARTED -> {
                for (Player player : skipBo.playerList) {
                    PlayerTurnInfo playerInfo = new PlayerTurnInfo(skipBo, player);
                    serverPayload = new ServerPayload(gameEvent, playerInfo);
                    sendPayloadToOne(player, serverPayload);
                }
            }
            case GameEvent.GAME_OVER -> {
                for (Player player : skipBo.playerList) {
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
                for (Player player : skipBo.playerList) {
                    if (!player.equals(currentPlayerInfo)) {
                        serverPayload = new ServerPayload(GameEvent.OPPONENT_TURN);
                        sendPayloadToOne(player, serverPayload);
                    }
                }
            }
            case GameEvent.MOVE_MADE -> {
                PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipBo, currentPlayerInfo);
                String moveMadeMessage = null;
                if (playerMove != null) {
                    UUID playerIDToFind = playerMove.PlayerID();
                    String targetedPlayerName = Player.findPlayerFromID(playerToClientHandlers.keySet(), playerIDToFind).name;
                    moveMadeMessage = "%s made a move: %s".formatted(targetedPlayerName, playerMove);
                }

                serverPayload = new ServerPayload(GameEvent.YOU_MOVED, moveMadeMessage, playerTurnInfo);
                sendPayloadToOne(currentPlayerInfo, serverPayload);
                for (Player nonPlayerInfo : skipBo.playerList) {
                    if (!nonPlayerInfo.equals(currentPlayerInfo)) {
                        PlayerTurnInfo nonPlayerTurnInfo = new PlayerTurnInfo(skipBo, nonPlayerInfo);
                        serverPayload = new ServerPayload(GameEvent.OPPONENT_MOVED, moveMadeMessage, nonPlayerTurnInfo);
                        sendPayloadToOne(nonPlayerInfo, serverPayload);
                    }
                }
            }

            default -> {
                switch (gameEventType) {
                    case INVALID_MOVE -> {
                        serverPayload = new ServerPayload(gameEvent);
                        sendPayloadToOne(currentPlayerInfo, serverPayload);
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
        for (Map.Entry<Player, ServersClientHandler> player_client : playerToClientHandlers.entrySet()) {
            ServersClientHandler serversClientHandler = player_client.getValue();
            serversClientHandler.sendPayload(serverPayload);
        }
    }

    private void sendPayloadToAllExcept(Player exceptThisPlayerInfo, ServerPayload serverPayload) {
        for (Map.Entry<Player, ServersClientHandler> player_client : playerToClientHandlers.entrySet()) {
            Player playerInfo = player_client.getKey();
            if (playerInfo.equals(exceptThisPlayerInfo)) {
                continue;
            }
            ServersClientHandler serversClientHandler = player_client.getValue();
            serversClientHandler.sendPayload(serverPayload);
        }
    }

    private void sendPayloadToOne(Player playerInfo, ServerPayload serverPayload) {
        ServersClientHandler serversClientHandler = playerToClientHandlers.get(playerInfo);
        serversClientHandler.sendPayload(serverPayload);
    }


    public UUID getGameID() {
        return skipBo.gameID;
    }
}
