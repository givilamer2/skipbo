package SkipBo.Client;

import SkipBo.Client.Interfaces.ClientController_Interface;
import SkipBo.Common.Utils;
import SkipBo.Common.Player;
import SkipBo.Common.Enums.GameEvent;
import SkipBo.Common.ServerToClient.ServerPayload;

import java.io.*;
import java.net.Socket;

public class ClientsServerHandler {

    public final ObjectInputStream objectIn;
    public final ObjectOutputStream objectOut;
    public final Socket serverConn;
    private ClientController_Interface clientController;


    /**
     * Create a handler to communicate with the server over the provided socket.
     *
     * @param serverConn connected socket to the server
     * @throws IOException when stream creation fails
     * @requires serverConn != null
     * @ensures this.serverConn == serverConn
     */
    public ClientsServerHandler(Socket serverConn) throws IOException {
        this.serverConn = serverConn;
        this.objectIn = new ObjectInputStream(serverConn.getInputStream());
        this.objectOut = new ObjectOutputStream(serverConn.getOutputStream());
    }

    /**
     * Set the controller that will receive parsed server payloads.
     *
     * @param clientController the controller to receive events
     * @requires clientController != null
     */
    public void setClientController(ClientController_Interface clientController) {
        this.clientController = clientController;
    }

    /**
     * Perform a handshake by sending player info and reading the server response.
     *
     * @param playerInfo player information to send
     * @return true if handshake succeeded
     * @requires troubleCausingPlayer != null
     */
    public boolean initialiseHandshake(Player playerInfo) {
        sendObject(playerInfo);
        ServerPayload gameStartPayload = getServerPayload();
        if (gameStartPayload != null  && gameStartPayload.gameEvent() == GameEvent.HANDSHAKE_SUCCESS) return true;
        else return false;
    }



    /**
     * Start the listening loop for server payloads and forward them to the controller.
     * This method blocks until the connection closes.
     */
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
        return null;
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
        return null;
    }

    /**
     * Send a serializable object to the server.
     *
     * @param object object to send
     * @requires object != null
     */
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
