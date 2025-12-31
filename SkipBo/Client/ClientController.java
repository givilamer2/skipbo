package SkipBo.Client;

import SkipBo.Client.Computer.ComputerPlayer;
import SkipBo.Client.Player.PlayerTUI;
import SkipBo.Common.ClientToServer.PlayerMoveType;
import SkipBo.Common.GameEvent;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.Player_Info;
import SkipBo.Common.ServerToClient.ServerPayload;

import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ClientController extends Thread {

    private final ClientModel clientModel;
    private final ClientsServerHandler clientsServerHandler;
    private final SkipBoPlayer skipBoPlayer;

    private volatile PlayerMoveType.Scope currentScope;


    public PlayerMoveType.Scope getCurrentScope() {
        return currentScope;
    }

    public void setCurrentScope(PlayerMoveType.Scope currentScope) {
        this.currentScope = currentScope;
    }


    public Player_Info getPlayer() {
        return clientModel.playerInfoYou;
    }

    private final List<Thread> runningThreadList = new ArrayList<>();


    /**
     * Creates Player_Info, creates Model and stores Player_Info in it, creates Skip-Bo Player and set it to observe Model
     * finally creates ClientServerHandler and initialises in/out streams (BUT NOT USED YET)
     */

    public ClientController(ClientListener clientListener, boolean skipName, boolean isBot) throws IOException {
        if (isBot) {
            this.skipBoPlayer = new ComputerPlayer(this);
        }
        else {
            this.skipBoPlayer = new PlayerTUI(this, skipName);
        }
        this.clientModel = new ClientModel(skipBoPlayer.getPlayer());
        clientModel.addObserver((ClientModelObserver) skipBoPlayer);
        this.clientsServerHandler = new ClientsServerHandler(clientListener.getServerConn(), this);
    }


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
        if (gameEvent.getEventType() == GameEvent.Type.GAME_ENDING_EVENT) killEverything(gameEvent);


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

    public void sendPlayerMove(PlayerMove playerMove) {
        ClientPayload clientPayload = new ClientPayload(clientModel.gameID, playerMove, null);
        clientsServerHandler.sendObject(clientPayload);
    }

    public void killEverything(GameEvent networkError) {
        skipBoPlayer.handleShutDown(networkError);
        shutDownClient();
    }

    private void shutDownClient() {
        for (Thread thread : runningThreadList) {
            thread.interrupt();
        }
    }

    /**
     *
     */
    public void joinGame() {
        if (!clientsServerHandler.initialiseHandshake(clientModel.playerInfoYou)) {
            killEverything(GameEvent.HANDSHAKE_FAILED);
            return;
        }

//        skipBoPlayer.handleHandShakeSuccess()
        Thread inThread = new Thread(clientsServerHandler::startListeningForServerPayloads);
        inThread.start();
        runningThreadList.add(inThread);

        Thread outThread = new Thread(skipBoPlayer::startPlayer);
        outThread.start();
        runningThreadList.add(outThread);

//        initialiseGame();

    }

    private void initialiseGame() {
        ServerPayload gameStart = clientsServerHandler.getGameStart();
        handleServerPayload(gameStart);
    }


    public void run() {
        joinGame();
    }

}
