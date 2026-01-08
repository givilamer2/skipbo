package SkipBo.Server;

import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.Enums.PlayerMoveType;
import SkipBo.Common.Enums.NetworkError;
import SkipBo.Common.Enums.GameEvent;
import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.GameEventWrapper;
import SkipBo.Common.ServerToClient.PlayerTurnInfo;
import SkipBo.Common.ServerToClient.ServerPayload;
import SkipBo.Common.Utils;
import SkipBo.Server.Interfaces.NetworkController;
import SkipBo.Server.Interfaces.SkipBoObserver;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;


/**
 * Handles individual Skipbo game with multiple players
 * <p><b>@invariant</b><p/>
 * <ul>
 *   <li>{@code skipBo != null}</li>
 *   <li>{@code serverView != null}</li>
 *   <li>{@code gameEndTriggered != null}</li>
 * </ul>
 */

public class ServerGameController extends Thread implements SkipBoObserver, NetworkController {


    private final Map<Player, ServersClientHandler> playerToClientHandlers = new ConcurrentHashMap<>();
    private final Skipbo skipBo;
    private final ServerView serverView;
    private volatile boolean gameEndTriggered = false;



    /**
     * Initialises a new SkipBo game with the given clients, call {@link #start()} to start Game
     *
     * <p><b>@Requires</b></p>
     * <ul>
     *   <li>{@code clientList.size()} <= {@link Skipbo#MAX_PLAYERS} </li>
     *   <li>{@code clientList.size()} >= {@link Skipbo#MIN_PLAYERS} </li>
     * </ul>
     *
     * <p><b>@Ensures</b></p>
     * <ul>
     *   <li>For each {@link ServersClientHandler} in {@code clientList}:{@code getNetworkController() == this}</li>
     * </ul>
     *
     * @param clientList list of connected client handlers that will participate in this game
     */
    public ServerGameController(List<ServersClientHandler> clientList) {
        List<Player> playerList = new ArrayList<>();
        int numOfPlayers = clientList.size();
        for (int i = 0; i < numOfPlayers; i++) {
            Player playerInfo = clientList.get(i).getPlayer();
            playerList.add(playerInfo);
            ServersClientHandler serversClientHandler = clientList.get(i);
            playerToClientHandlers.put(playerInfo, serversClientHandler);
            serversClientHandler.swapNetworkController(this);
        }
        serverView = new ServerView(this);
        skipBo = new Skipbo(playerList);
        skipBo.addObserver(this);
        skipBo.addObserver(serverView);
    }


    /**
     * @implSpec <p><b>@Ensures</b> </p>  all affected clients are notified and disconnected
     */
    @Override
    public void handleNetworkError(NetworkError networkError, ServersClientHandler troubleCausingClient) {
        if (gameEndTriggered) return;
        gameEndTriggered = true;
        Player player = troubleCausingClient.getPlayer();
        Utils.debugPrint("Game Controller %s: %s: %s".formatted(Utils.formatUUID(skipBo.gameID), player.getFormattedName(), networkError));
        switch (networkError) {
            case CLIENT_DISCONNECTED -> {
                GameEvent clientDisconnected = GameEvent.CLIENT_DISCONNECTED;
                sendPayloadToAll(new ServerPayload(clientDisconnected, "%s disconnected. Terminating game".formatted(player.getFormattedName())));
            }
            case INVALID_PAYLOAD -> {
                sendPayloadToAll(new ServerPayload(GameEvent.INVALID_PAYLOAD, "%s sent an malformed payload. Terminating game.".formatted(player.getFormattedName())));
            }
        }
        serverView.printGameEndingEvent(networkError);
        closeAllPlayerConnections();
    }


    /**
     * @implSpec <b>@Ensures</b> correct payloads are sent to the clients for them to react to
     */
    @Override
    public void processClientPayload(ClientPayload clientPayload) {
        if (!skipBo.gameID.equals(clientPayload.gameID())) throw new RuntimeException("Game not found");
        PlayerMove playerMove = clientPayload.playerMove();
        if (playerMove.playerMoveType() == PlayerMoveType.CHAT) {
            handleChatMessage(playerMove);
        }
        else {
            skipBo.enqueuePlayerMove(playerMove);
        }

    }

    /**
     * @ensures gameID != null
     */
    public UUID getGameID() {
        return skipBo.gameID;
    }


    /**
     * @implSpec <b>@Ensures</b> correct payloads are sent to the clients for them to react to
     */
    @Override
    public void handleSkipBoEvent(Skipbo skipBo, GameEventWrapper gameEventWrapper) {
        //unwraps gameEventWrapper to find optional targetedPlayer
        GameEvent gameEvent = gameEventWrapper.gameEvent();
        GameEvent.Type gameEventType = gameEvent.getEventType();

        Player targetedPlayer = skipBo.playerList.get(skipBo.currentPlayerIndex);
        PlayerMove playerMove = gameEventWrapper.playerMove();

        //set up commonly used variables in switch cases
        ServerPayload serverPayload;

        Utils.debugPrint("Game %s: %s".formatted(Utils.formatUUID(skipBo.gameID),gameEvent));

        switch (gameEvent) {
            case GameEvent.GAME_STARTED -> {
                for (Player player : skipBo.playerList) {
                    PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipBo, player);
                    serverPayload = new ServerPayload(gameEvent, playerTurnInfo);
                    sendPayloadToOne(player, serverPayload);
                }
            }
            case GameEvent.GAME_OVER -> {
                for (Player player : skipBo.playerList) {
                    PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipBo, player);
                    serverPayload = new ServerPayload(gameEvent, playerTurnInfo);
                    sendPayloadToOne(player, serverPayload);
                    //todo maybe kill all
                }
            }

            case GameEvent.TURN_ENDED -> {
                serverPayload = new ServerPayload(GameEvent.TURN_ENDED);
                sendPayloadToAll(serverPayload);
            }
            case GameEvent.TURN_STARTED -> {
                PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipBo, targetedPlayer);
                serverPayload = new ServerPayload(GameEvent.YOUR_TURN, playerTurnInfo);
                sendPayloadToOne(targetedPlayer, serverPayload);
                for (Player player : skipBo.playerList) {
                    if (!player.equals(targetedPlayer)) {
                        serverPayload = new ServerPayload(GameEvent.OPPONENT_TURN);
                        sendPayloadToOne(player, serverPayload);
                    }
                }
            }
            case GameEvent.MOVE_MADE -> {
                PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipBo, targetedPlayer);
                String moveMadeMessage = null;
                if (playerMove != null) {
                    UUID playerIDToFind = playerMove.PlayerID();
                    String targetedPlayerName = Player.findPlayerFromID(playerToClientHandlers.keySet(), playerIDToFind)
                                                      .getFormattedName();
                    moveMadeMessage = "%s made a move: %s".formatted(targetedPlayerName, playerMove);
                }

                serverPayload = new ServerPayload(GameEvent.YOU_MOVED, moveMadeMessage, playerTurnInfo);
                sendPayloadToOne(targetedPlayer, serverPayload);
                for (Player nonPlayerInfo : skipBo.playerList) {
                    if (!nonPlayerInfo.equals(targetedPlayer)) {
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
                        sendPayloadToOne(targetedPlayer, serverPayload);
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



    /**
     * Entry point for the controller thread. Starts the SkipBo game loop.
     *
     * This method is invoked when the thread is started.
     */
    @Override
    public void run() {
        skipBo.startGame();
    }


    /**
     * Closes all connected player client handlers by invoking their kill method.
     *
     * This will disconnect every client associated with this game.
     */
    private void closeAllPlayerConnections() {
        for (ServersClientHandler serversClientHandler : playerToClientHandlers.values()) {
            serversClientHandler.killClient();
        }
    }

    /**
     * Handle a chat message PlayerMove by formatting and dispatching it to the relevant clients.
     *
     * @param playerMove the PlayerMove that represents a chat message
     */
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


    /**
     * Sends the given payload to every connected client.
     *
     * @param serverPayload payload to broadcast
     */
    private void sendPayloadToAll(ServerPayload serverPayload) {
        for (Map.Entry<Player, ServersClientHandler> player_client : playerToClientHandlers.entrySet()) {
            ServersClientHandler serversClientHandler = player_client.getValue();
            serversClientHandler.sendPayload(serverPayload);
        }
    }

    /**
     * Sends the given payload to every connected client except the specified player.
     *
     * @param exceptThisPlayerInfo player to exclude from the broadcast
     * @param serverPayload        payload to send
     */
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

    /**
     * Sends the given payload to a single player.
     *
     * @param playerInfo   recipient player
     * @param serverPayload payload to send
     */
    private void sendPayloadToOne(Player playerInfo, ServerPayload serverPayload) {
        ServersClientHandler serversClientHandler = playerToClientHandlers.get(playerInfo);
        serversClientHandler.sendPayload(serverPayload);
    }

}
