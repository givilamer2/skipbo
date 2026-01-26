package SkipBo.Client;

import SkipBo.Client.Interfaces.ClientController_Interface;
import SkipBo.Common.Utils;
import SkipBo.Common.Player;
import SkipBo.Common.Enums.GameEvent;
import SkipBo.Common.protocol.Command;
import SkipBo.Common.protocol.ProtocolTranslationLayer;
import SkipBo.Common.protocol.server.Welcome;

import java.io.*;
import java.net.Socket;

public class ClientsServerHandler {

    public final BufferedReader in;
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
        this.in = new BufferedReader(new InputStreamReader(serverConn.getInputStream()));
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
        Command gameStartPayload = getServerCommand();
        if (gameStartPayload instanceof Welcome welcome) {
            clientController.handleWelcome(welcome);
            return true;
        }
        else return false;
    }



    /**
     * Start the listening loop for server payloads and forward them to the controller.
     * This method blocks until the connection closes.
     */
    public void startListeningForServerPayloads(){
        while (true) {
            Command serverCommand = getServerCommand();
            if (serverCommand == null) break;
            clientController.handleServerCommand(serverCommand);
        }
        Thread.currentThread().interrupt();
    }


    private Command getServerCommand(){
        String incomingProtocol = getProtocolFromServer();
        Utils.debugPrint(incomingProtocol);
        if (incomingProtocol == null) {
            clientController.killEverything(GameEvent.INVALID_PAYLOAD);
            return null;
        }
        Command translatedCommand = ProtocolTranslationLayer.fromServerProtocol(incomingProtocol);
        if (translatedCommand == null) {
            clientController.killEverything(GameEvent.INVALID_PAYLOAD);
            return null;
        }
        return translatedCommand;
    }

    private String getProtocolFromServer() {
        try {
            String incomingProtocol = in.readLine();
            Utils.debugPrint("Received " + incomingProtocol);
            return incomingProtocol;
        }
        catch (IOException e) {
            clientController.killEverything(GameEvent.SERVER_DISCONNECTED);

        }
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
