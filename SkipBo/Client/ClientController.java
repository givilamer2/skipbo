package SkipBo.Client;

import SkipBo.Common.ServerToClient.GameEvent;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.ServerToClient.PlayerTurnInfo;
import SkipBo.Common.ServerToClient.ServerPayload;

import java.util.UUID;

public class ClientController {

    private final ClientModel clientModel;
    private final ClientView clientView;
    private ClientHandler clientHandler;
    private final ClientTUI clientTUI;

    public ClientController(ClientModel clientModel, ClientView clientView, ClientTUI clientTUI) {
        this.clientModel = clientModel;
        this.clientView = clientView;
        this.clientTUI = clientTUI;
    }


    public UUID getPlayerID () {return clientModel.playerYou.playerID;}



    public void handleServerPayload(ServerPayload serverPayload) {
        String message = serverPayload.message();
        if (message != null && !message.isBlank()) clientView.println("\nServer: "+message+"\n");

        GameEvent gameEvent = serverPayload.gameEvent();
        GameEvent.Type eventType = gameEvent.getEventType();
        switch (eventType) {
            case GameEvent.Type.GAME_STATE_UPDATED -> {
                PlayerTurnInfo playerTurnInfo = serverPayload.playerTurnInfo();
                if (playerTurnInfo != null) {
                    clientModel.updateState(playerTurnInfo);
                }
                clientView.handleNewState(gameEvent);
            }
            case GameEvent.Type.INVALID_MOVE -> {
                clientView.handleInvalidMove(gameEvent);
            }

            case SERVER_BROADCAST -> {
                clientView.handleServerNotification(gameEvent);
            }
            default -> throw new RuntimeException("Unexpected event");
        }

    }

    public void sendMoveToServer(PlayerMove playerMove) {
        ClientPayload clientPayload = new ClientPayload(clientModel.playerTurnInfo.gameID, playerMove,
                null
                );

        clientHandler.sendObject(clientPayload);

    }

    public void initiateHandshake() {
        ServerPayload serverPayload =  clientHandler.sendPlayerAndWaitForGameStart(clientModel.playerYou);

        if (serverPayload.gameEvent() != GameEvent.GAME_STARTED) throw new RuntimeException("Handshake failed. Server sent " + serverPayload);
        handleServerPayload(serverPayload);
    }

    public void startTUI(){
        clientTUI.start();
    }

    public void setClientHandler(ClientHandler clientHandler) {
        this.clientHandler = clientHandler;
    }
}
