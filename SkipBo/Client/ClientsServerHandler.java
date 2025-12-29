package SkipBo.Client;

import SkipBo.Common.Utils;
import SkipBo.Common.Player;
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


    public ServerPayload sendPlayerAndWaitForGameStart(Player player) {
        sendObject(player);
        return getServerPayload();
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
        try {
            Object incomingObject = objectIn.readObject();
            Utils.debugPrint("Received " + incomingObject);
            if (incomingObject instanceof ServerPayload serverPayload) return serverPayload;
            throw new RuntimeException("Unrecognised payload");
        }
        catch (IOException e) {
            clientController.handleGameEndingError(GameEvent.SERVER_DISCONNECTED);
        }
        catch (ClassNotFoundException e) {
            clientController.handleGameEndingError(GameEvent.UNEXPECTED_PAYLOAD);
        }
        return null;
    }

    public void sendObject(Object object) {
        try {
            objectOut.reset();
            objectOut.writeObject(object);
            objectOut.flush();
            Utils.debugPrint("Sent " + object);
        }
        catch (IOException e) {
            clientController.handleGameEndingError(GameEvent.SERVER_DISCONNECTED);
        }
    }
}
