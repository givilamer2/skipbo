package SkipBo.Client;

import SkipBo.Client.Computer.ComputerPlayer;
import SkipBo.Client.Interfaces.ClientController_Interface;
import SkipBo.Client.Interfaces.ClientModelObserver;
import SkipBo.Client.Interfaces.SkipBoPlayer;
import SkipBo.Client.Player.PlayerTUI;
import SkipBo.Common.Enums.PlayerMoveType;
import SkipBo.Common.Enums.GameEvent;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.ServerPayload;
import SkipBo.Common.protocol.Command;
import SkipBo.Common.protocol.ProtocolTranslationLayer;
import SkipBo.Common.protocol.server.Start;
import SkipBo.Common.protocol.server.Welcome;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


/**
 * Handles all incoming payloads from server and outgoing responses from Player
 *
 * <p><b>@Invariant</b></p>
 * <ul>
 *   <li> {@link ClientModel} is always updated with the latest state from server </li>
 *   <li> {@link PlayerMoveType.Scope} is always correct (in-game/lobby) </li>
 *   <li> {@code runningThreadList} contains the blocking threads of ServerListener and PlayerInput) </li>
 * </ul>
 *
 */


public class ClientController extends Thread implements ClientController_Interface {

    private final ClientModel clientModel;
    private final ClientsServerHandler clientsServerHandler;
    private final SkipBoPlayer skipBoPlayer;

    private volatile PlayerMoveType.Scope currentScope;

    private final List<Thread> runningThreadList = new ArrayList<>();


    /**
     * Creates Player_Info, creates Model and stores Player_Info in it, creates Skip-Bo Player and set it to observe Model
     * finally creates ClientServerHandler and initialises in/out streams (BUT NOT USED YET)
     *
     *
     * <h6>@Requires</h6>
     * <ul>
     *   <li>{@code serverConnection is valid}</li>
     *   <li>{@code params != null}</li>
     * </ul>
     *
     * <h6>@Ensures</h6>
     * <ul>
     *   <li>{@link SkipBoPlayer} is created </li>
     *   <li>{@link ClientModel} is created and updated with current player info, and observed by SkipBoPlayer </li>
     *   <li>{@link ClientsServerHandler} is created </li>
     * </ul>
     *
     *
     */

    public ClientController(ClientsServerHandler clientsServerHandler, boolean skipName, boolean isBot, boolean muteMoveMessages) throws IOException {
        if (isBot) {
            this.skipBoPlayer = new ComputerPlayer(this, muteMoveMessages);
        }
        else {
            this.skipBoPlayer = new PlayerTUI(this, skipName);
        }
        this.clientModel = new ClientModel(skipBoPlayer.getPlayer());
        clientModel.addObserver((ClientModelObserver) skipBoPlayer);
        this.clientsServerHandler = clientsServerHandler;
        clientsServerHandler.setClientController(this);
    }



    /**
     * Handles incoming {@link ServerPayload} from {@link ClientsServerHandler}
     *
     * <p><b>@Requires</b></p>
     * <ul>
     *   <li>{@code serverPayload != null}</li>
     * </ul>
     *
     * <p><b>@Ensures</b></p>
     * <ul>
     *   <li> serverPayload is processed and displayed properly </li>
     *   <li> Scope and game state are updated accordingly </li>
     *   <li> if serverPayload signals a game ending event, client is terminated </li>
     * </ul>
     *
     */

    public void handleServerPayload(ServerPayload serverPayload) {
        String message = serverPayload.message();
        if (message != null && !message.isBlank()) {
            if (serverPayload.gameEvent() == GameEvent.CHAT_FROM_OTHERS) {
                skipBoPlayer.handleChatFromOthers(message);
                return;
            }
            else if (serverPayload.gameEvent() == GameEvent.CHAT_FROM_YOU) {
                skipBoPlayer.handleChatFromYou(message);
                return;
            }
            else {
                skipBoPlayer.handleServerMessage(message);
            }

        }

        GameEvent gameEvent = serverPayload.gameEvent();
        if (gameEvent.getEventType() == GameEvent.Type.GAME_ENDING_ERROR) killEverything(gameEvent);


        //set scope
        switch (gameEvent) {
            case LOBBY_JOINED -> currentScope = PlayerMoveType.Scope.LOBBY;
            case GAME_STARTED -> currentScope = PlayerMoveType.Scope.IN_GAME;
        }

        if (gameEvent.getEventType() == GameEvent.Type.GAME_STATE_UPDATED && serverPayload.playerTurnInfo() != null) {
            clientModel.updateState(serverPayload.playerTurnInfo());
        }
        skipBoPlayer.handleNonEndingGameEvent(gameEvent);

    }

    @Override
    public void handleWelcome(Welcome welcome) {
        currentScope  = PlayerMoveType.Scope.LOBBY;
        clientModel.initialiseWelcome(welcome);

    }

    @Override
    public void handleServerCommand(Command serverCommand) {
        switch (serverCommand) {
            case Start start -> {currentScope  = PlayerMoveType.Scope.IN_GAME;}


            default -> {}
        }


        skipBoPlayer.handleServerCommand(serverCommand);

    }


    /**
     * Sends validated {@link ClientPayload} to {@link ClientsServerHandler}
     *
     * <p><b>@Requires</b></p>
     * <ul>
     *   <li>{@code playerMove != null}</li>
     * </ul>
     *
     * <p><b>@Ensures</b></p>
     * <ul>
     *   <li> {@link PlayerMove} is wrapped properly to {@link ClientPayload} and forwarded to {@link ClientsServerHandler} </li>
     * </ul>
     *
     */

    public void sendPlayerMove(PlayerMove playerMove) {
        ClientPayload clientPayload = new ClientPayload(clientModel.gameID, playerMove, null);
        clientsServerHandler.sendObject(clientPayload);
    }


    /**
     * Shuts down everything linked to the current Player-Client (server-conn, model, player)
     *
     * <p><b>@Requires</b></p>
     * <ul>
     *   <li>{@code networkError != null}</li>
     * </ul>
     *
     * <p><b>@Ensures</b></p>
     * <ul>
     *   <li> All running threads that power current {@link SkipBoPlayer} are killed </li>
     *   <li> Reason is processed properly by {@link SkipBoPlayer}</li>
     * </ul>
     *
     */

    public void killEverything(GameEvent networkError) {
        skipBoPlayer.handleShutDown(networkError);
        shutDownClient();
    }


    /**
     * Returns current scope (game state lobby/in-game) for display purposes
     *
     * <p><b>@Ensures</b></p>
     * <ul>
     *   <li> currentScope != null </li>
     * </ul>
     *
     */

    public PlayerMoveType.Scope getCurrentScope() {
        return currentScope;
    }


    /**
     * Returns current Player
     *
     * <p><b>@Ensures</b></p>
     * <ul>
     *   <li> Player != null </li>
     * </ul>
     *
     */

    public Player getPlayer() {
        return clientModel.playerYou;
    }

    /**
     * Officially joins game
     *
     * <p><b>@Ensures</b></p>
     * <ul>
     *   <li> Handshake with server is done </li>
     *   <li> Server Listening thread and Player thread are started and stored </li>
     * </ul>
     *
     */
    public void joinGame() {
        if (!clientsServerHandler.initialiseHandshake(clientModel.playerYou)) {
            killEverything(GameEvent.HANDSHAKE_FAILED);
            return;
        }
        Thread inThread = new Thread(clientsServerHandler::startListeningForServerPayloads);
        inThread.start();
        runningThreadList.add(inThread);

        Thread outThread = new Thread(skipBoPlayer::startPlayer);
        outThread.start();
        runningThreadList.add(outThread);
    }


    public void run() {
        joinGame();
    }


    private void shutDownClient() {
        for (Thread thread : runningThreadList) {
            thread.interrupt();
        }
    }

}
