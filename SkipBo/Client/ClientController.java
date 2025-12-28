package SkipBo.Client;

import SkipBo.Client.Player.PlayerTUI;
import SkipBo.Client.Player.PlayerView;
import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.GameEvent;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.ServerToClient.PlayerTurnInfo;
import SkipBo.Common.ServerToClient.ServerPayload;

import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ClientController {

    private final ClientModel clientModel;
    private final PlayerView playerView;
    private final ClientsServerHandler clientsServerHandler;
    private final PlayerTUI playerTUI;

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
        String message = serverPayload.message();
        if (message != null && !message.isBlank())  playerTUI.handleServerMessage(message);
        GameEvent gameEvent = serverPayload.gameEvent();
        GameEvent.Type eventType = gameEvent.getEventType();
        switch (eventType) {
            case GameEvent.Type.GAME_STATE_UPDATED -> {
                PlayerTurnInfo playerTurnInfo = serverPayload.playerTurnInfo();
                if (playerTurnInfo != null) {
                    clientModel.updateState(playerTurnInfo);
                }
                playerTUI.handleNewState(gameEvent);
            }
            case GameEvent.Type.INVALID_MOVE -> {
                playerTUI.handleInvalidMove(gameEvent);
            }

            case SERVER_BROADCAST -> {
                playerTUI.handleServerBroadcast(gameEvent);
            }

            case GAME_ENDING_ERROR -> {
                handleNetworkError(gameEvent);
            }
            default -> handleNetworkError(GameEvent.UNEXPECTED_PAYLOAD);
        }

    }

    public void handlePlayerMove(PlayerMove playerMove) {
        ClientPayload clientPayload = new ClientPayload(clientModel.playerTurnInfo.gameID, playerMove, null);

        System.out.println("Sending " + clientPayload);

        clientsServerHandler.sendObject(clientPayload);
    }

    public void handleNetworkError(GameEvent networkError){
        playerTUI.handleNetworkError(networkError);
        shutDownCLient();
    }

    private void shutDownCLient() {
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

        Thread outThread = new Thread(playerTUI::startPlayerInputLoop);
        outThread.start();
        runningThreadList.add(outThread);

    }


    private void initiateHandshake() {
        ServerPayload gameStart =  clientsServerHandler.sendPlayerAndWaitForGameStart(clientModel.playerYou);
        if (gameStart.gameEvent() != GameEvent.GAME_STARTED) handleNetworkError(GameEvent.HANDSHAKE_FAILED);
        handleServerPayload(gameStart);
    }

}
