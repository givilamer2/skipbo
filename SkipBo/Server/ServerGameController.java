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
import SkipBo.Common.protocol.Command;
import SkipBo.Common.protocol.common.Feature;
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
        Player problemPlayer = troubleCausingClient.getPlayer();
        Utils.debugPrint("Game Controller %s: %s: %s".formatted(Utils.formatUUID(skipBo.gameID), problemPlayer.getFormattedName(), networkError));
        switch (networkError) {
            case CLIENT_DISCONNECTED -> {
                sendPayloadToAll(new ServerPayload(GameEvent.CLIENT_DISCONNECTED));
                serverView.printGameMessage("Client %s disconnected".formatted(problemPlayer.getFormattedName()));
                skipBo.addPlayerMoveToQueue(new PlayerMove (problemPlayer.playerID, PlayerMoveType.PLAYER_DISCONNECTED, null));
                playerToClientHandlers.remove(problemPlayer);

            }
            case INVALID_PAYLOAD -> {
                sendPayloadToOne(problemPlayer, new ServerPayload(GameEvent.INVALID_PAYLOAD));
            }
        }

    }

    @Override
    public Feature[] getSupportedFeatures() {
        throw new RuntimeException("Handshake should not be done in-Game");
    }

    @Override
    public Command validateConnectingPlayer(Player player) {
        throw new RuntimeException("Handshake should not be done in-Game");
    }

    @Override
    public void broadcast(Command command) {
        throw new RuntimeException("Handshake should not be done in-Game");
    }


    /**
     * @implSpec <b>@Ensures</b> correct payloads are sent to the clients for them to react to
     */
    @Override
    public void processClientPayload(ClientPayload clientPayload) {
        if (!skipBo.gameID.equals(clientPayload.gameID())) throw new RuntimeException("Game not found");
        PlayerMove playerMove = clientPayload.playerMove();
        if (playerMove.playerMoveType() == PlayerMoveType.CHAT) {
            Player player = Player.findPlayerFromID(this.skipBo.playerList, playerMove.PlayerID());
            String formatted_chat_message = ServerView.formatPlayerChatMessage(playerMove, player);
            serverView.printGameMessage(formatted_chat_message);
            sendPayloadToOne(player, new ServerPayload(GameEvent.CHAT_FROM_YOU, formatted_chat_message, null));
            sendPayloadToAllExcept(player, new ServerPayload(GameEvent.CHAT_FROM_OTHERS, formatted_chat_message, null));
        }
        if (playerMove.playerMoveType() == PlayerMoveType.TABLE) {
            Player player = Player.findPlayerFromID(this.skipBo.playerList, playerMove.PlayerID());
            PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipBo, player, null, -1);
            sendPayloadToOne(player, new ServerPayload(GameEvent.TABLE,  playerTurnInfo));

        }
        else {
            skipBo.addPlayerMoveToQueue(playerMove);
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
        Player troubleCausingPlayer = gameEventWrapper.troubleCausingPlayer();
        PlayerMove playerMove = gameEventWrapper.playerMove();

        //set up commonly used variables in switch cases
        ServerPayload serverPayload;

        Utils.debugPrint("Game %s: %s".formatted(Utils.formatUUID(skipBo.gameID),gameEvent));

        switch (gameEvent) {
            //Send to all
            case GAME_STARTED,
                 TURN_STARTED,
                 HAND,
                 MOVE_MADE,
                 ROUND_OVER, 
                 GAME_OVER
                    -> {
                for (Player player : skipBo.playerList) {
                    PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipBo, player, playerMove, skipBo.playerList.indexOf(player));
                    serverPayload = new ServerPayload(gameEvent, playerTurnInfo);
                    sendPayloadToOne(player, serverPayload);
                }
            }
            
            case STOCK -> {
                for (Player player : skipBo.playerList) {
                    for (int topCardFilterIndex = 0; topCardFilterIndex < skipBo.playerList.size(); topCardFilterIndex++) {
                        PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipBo, player, playerMove, topCardFilterIndex);
                        serverPayload = new ServerPayload(gameEvent, playerTurnInfo);
                        sendPayloadToOne(player, serverPayload);
                    }
                }
            }
            default -> {
                switch (gameEvent.getEventType()) {
                    case INVALID_MOVE -> {
                        serverPayload = new ServerPayload(gameEvent);
                        sendPayloadToOne(troubleCausingPlayer, serverPayload);
                    }
//                    case GAME_NOTIFICATION, GAME_ENDING_ERROR -> {
//                        serverPayload = new ServerPayload(gameEvent);
//                        sendPayloadToAll(serverPayload);
//                    }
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
     * Sends the given payload to every connected client.
     *
     * @param serverPayload payload to broadcast
     */
    private void sendPayloadToAll(ServerPayload serverPayload) {
        for (Map.Entry<Player, ServersClientHandler> player_client : playerToClientHandlers.entrySet()) {
            sendPayloadToOne(player_client.getKey(), serverPayload);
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
            Player player = player_client.getKey();
            if (player.equals(exceptThisPlayerInfo)) {
                continue;
            }
            sendPayloadToOne(player, serverPayload);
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
        if (serversClientHandler != null) serversClientHandler.send(serverPayload);
    }

}
