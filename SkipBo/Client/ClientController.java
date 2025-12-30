package SkipBo.Client;

import SkipBo.Client.Computer.ComputerPlayer;
import SkipBo.Client.Player.PlayerTUI;
import SkipBo.Common.GameEvent;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.ServerPayload;

import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ClientController extends Thread{

    private final ClientModel clientModel;
    private final ClientsServerHandler clientsServerHandler;
    private final SkipBoPlayer skipBoPlayer;

    public Player getPlayer() {
        return clientModel.playerYou;
    }

    private final List<Thread> runningThreadList = new ArrayList<>();

    public ClientController(Socket server_conn, boolean skipName, boolean isBot) throws IOException {
        if (isBot) {
            this.skipBoPlayer = new ComputerPlayer(this);
        }
        else {
            this.skipBoPlayer = new PlayerTUI( this, skipName);
        }
        this.clientModel = new ClientModel(skipBoPlayer.getPlayer());
        clientModel.addObserver((ClientModelObserver) skipBoPlayer);
        this.clientsServerHandler = new ClientsServerHandler(server_conn, this);
    }


    public void handleServerPayload(ServerPayload serverPayload) {
        String message = serverPayload.message();
        if (message != null && !message.isBlank()) {
            if (serverPayload.gameEvent() == GameEvent.CHAT_FROM_OTHERS) {
                skipBoPlayer.handleChatFromOthers(message);
                return;
            }else if(serverPayload.gameEvent() == GameEvent.CHAT_FROM_YOU){
                skipBoPlayer.handleChatFromYou(message);
                return;
            }
            else {
                skipBoPlayer.handleServerMessage(message);
            }

        }

        GameEvent gameEvent = serverPayload.gameEvent();
        if (gameEvent.getEventType() == GameEvent.Type.GAME_ENDING_EVENT) handleGameEndingEvent(gameEvent);


        if (gameEvent.getEventType() == GameEvent.Type.GAME_STATE_UPDATED && serverPayload.playerTurnInfo() != null) {
            clientModel.updateState(serverPayload.playerTurnInfo());
        }
        skipBoPlayer.handleNonEndingGameEvent(gameEvent);

    }

    public void sendPlayerMove(PlayerMove playerMove) {
        ClientPayload clientPayload = new ClientPayload(clientModel.gameID, playerMove, null);
        clientsServerHandler.sendObject(clientPayload);
    }

    public void handleGameEndingEvent(GameEvent networkError){
        skipBoPlayer.shutDown(networkError);
        shutDownClient();
    }

    private void shutDownClient() {
        for (Thread thread : runningThreadList) {
            thread.interrupt();
        }
    }


    public void joinGame() {
        initiateHandshake();
        Thread inThread = new Thread(clientsServerHandler::startListeningForServerPayloads);
        inThread.start();
        runningThreadList.add(inThread);

        Thread outThread = new Thread(skipBoPlayer::startPlayer);
        outThread.start();
        runningThreadList.add(outThread);

    }


    private void initiateHandshake() {
        ServerPayload gameStart =  clientsServerHandler.sendPlayerAndWaitForGameStart(clientModel.playerYou);
        if (gameStart != null  && gameStart.gameEvent() == GameEvent.GAME_STARTED) handleServerPayload(gameStart);
        else handleGameEndingEvent(GameEvent.HANDSHAKE_FAILED);
    }


    public void run(){
        joinGame();
    }

}
