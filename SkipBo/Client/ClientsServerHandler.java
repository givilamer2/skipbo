package SkipBo.Client;

import SkipBo.Common.Utils;
import SkipBo.Common.Player_Info;
import SkipBo.Common.ServerToClient.GameEvent;
import SkipBo.Common.ServerToClient.ServerPayload;

import java.io.*;
import java.net.Socket;

public class ClientsServerHandler {

    public final ObjectInputStream objectIn;
    public final ObjectOutputStream objectOut;
    public final Socket serverConn;
    public final ClientController clientController;


    public ClientsServerHandler(Socket serverConn, ClientController clientController) throws IOException {
        this.serverConn = serverConn;
        this.objectIn = new ObjectInputStream(serverConn.getInputStream());
        this.objectOut = new ObjectOutputStream(serverConn.getOutputStream());
        this.clientController = clientController;
    }


    public boolean initialiseHandshake(Player_Info playerInfo) {
        sendObject(playerInfo);
        ServerPayload gameStartPayload = getServerPayload();
        if (gameStartPayload != null  && gameStartPayload.gameEvent() == GameEvent.HANDSHAKE_SUCCESS) return true;
        else return false;
    }





    public ServerPayload getGameStart(){
        ServerPayload gameStartPayload = getServerPayload();
        if (gameStartPayload != null  && gameStartPayload.gameEvent() == GameEvent.GAME_STARTED) return gameStartPayload;
        clientController.killEverything(GameEvent.HANDSHAKE_FAILED);
        throw new RuntimeException();
    }





    public void startListeningForServerPayloads(){
        while (true) {
            ServerPayload serverPayload = getServerPayload();
            if (serverPayload == null) break;
            clientController.handleServerPayload(serverPayload);
        }
        Thread.currentThread().interrupt();
    }


    private ServerPayload getServerPayload(){
        Object incomingObject = getObjectFromServer();
        if (incomingObject instanceof ServerPayload serverPayload) return serverPayload;
        else clientController.killEverything(GameEvent.INVALID_PAYLOAD);
        throw new RuntimeException();
    }

    private Object getObjectFromServer() {
        try {
            Object incomingObject = objectIn.readObject();
            Utils.debugPrint("Received " + incomingObject);
            return incomingObject;
        }
        catch (IOException e) {
            clientController.killEverything(GameEvent.SERVER_DISCONNECTED);
        }
        catch (ClassNotFoundException ignored) {}
        throw new RuntimeException();
    }

    public void sendObject(Object object) {
        try {
            objectOut.reset();
            objectOut.writeObject(object);
            objectOut.flush();
            Utils.debugPrint("Sent " + object);
        }
        catch (IOException e) {
            clientController.killEverything(GameEvent.SERVER_DISCONNECTED);
        }
    }
}
