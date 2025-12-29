package SkipBo.Client;

import SkipBo.Client.Player.PlayerTUI;
import SkipBo.Client.Player.PlayerView;
import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.GameEvent;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.ServerToClient.ServerPayload;
import SkipBo.Common.Utils;

import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ClientController {

    private final ClientModel clientModel;
    private final PlayerView playerView;
    private final ClientsServerHandler clientsServerHandler;
    private final SkipBoPlayer playerTUI;

    private final List<Thread> runningThreadList = new ArrayList<>();

    public ClientController(Socket server_conn, boolean skipName) throws IOException {
        this.playerView = new PlayerView();
        this.playerTUI = new PlayerTUI(playerView, this, skipName);
        Player playerYou =  this.playerTUI.getPlayer();
        this.clientModel = new ClientModel(playerYou);
        clientModel.addObserver(playerView);
        this.clientsServerHandler = new ClientsServerHandler(server_conn, this);
    }


    public void handleServerPayload(ServerPayload serverPayload) {
        GameEvent gameEvent = serverPayload.gameEvent();
        if (gameEvent.getEventType() == GameEvent.Type.GAME_ENDING_ERROR)handleGameEndingError(gameEvent);

        String message = serverPayload.message();
        if (message != null && !message.isBlank())  playerTUI.handleMessage(message);
        if (gameEvent.getEventType() == GameEvent.Type.GAME_STATE_UPDATED && serverPayload.playerTurnInfo() != null) {
            clientModel.updateState(serverPayload.playerTurnInfo());
        }
        playerTUI.handleNewGameEvent(gameEvent);

    }

    public void handlePlayerMove(PlayerMove playerMove) {
        ClientPayload clientPayload = new ClientPayload(clientModel.playerTurnInfo.gameID, playerMove, null);

        Utils.debugPrint("Sending " + clientPayload);

        clientsServerHandler.sendObject(clientPayload);
    }

    public void handleGameEndingError(GameEvent networkError){
        playerTUI.handleNetworkError(networkError);
        shutDownClient();
    }

    private void shutDownClient() {
        for (Thread thread : runningThreadList) {
            thread.interrupt();
        }
        System.exit(0);
    }


    public void joinGameAsPlayer() {
        initiateHandshake();

        Thread inThread = new Thread(clientsServerHandler::startListeningForServerPayloads);
        inThread.start();
        runningThreadList.add(inThread);

        Thread outThread = new Thread(playerTUI::startPlayer);
        outThread.start();
        runningThreadList.add(outThread);

    }


    private void initiateHandshake() {
        ServerPayload gameStart =  clientsServerHandler.sendPlayerAndWaitForGameStart(clientModel.playerYou);
        if (gameStart.gameEvent() != GameEvent.GAME_STARTED) handleGameEndingError(GameEvent.HANDSHAKE_FAILED);
        handleServerPayload(gameStart);
    }

}
