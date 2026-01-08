package SkipBo.Server;

import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.Enums.NetworkError;
import SkipBo.Common.Player;
import SkipBo.Common.Enums.GameEvent;
import SkipBo.Common.ServerToClient.ServerPayload;
import SkipBo.Common.Utils;
import SkipBo.Server.Interfaces.NetworkController;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.concurrent.*;

public class ServersClientHandler {
    private final Socket clientConn;
    private final ObjectOutputStream objectOut;
    private final ObjectInputStream objectIn;

    private final BlockingQueue<ServerPayload> outQueue = new LinkedBlockingQueue<>();
    private final BlockingQueue<Object> inQueue = new LinkedBlockingQueue<>();


    private final Player player;
    private NetworkController networkController;

    private final ExecutorService es = Executors.newVirtualThreadPerTaskExecutor();


    /**
     * Construct a server-side client handler and perform initial handshake to obtain player info.
     *
     * @param clientConn connected client socket
     * @param networkController controller to delegate client payloads
     * @throws IOException stream errors
     * @throws ClassNotFoundException when handshake payload parsing fails
     * @requires clientConn != null
     * @requires networkController != null
     * @ensures this.player != null
     */
    public ServersClientHandler(Socket clientConn, NetworkController networkController) throws IOException, ClassNotFoundException {
        this.clientConn = clientConn;
        this.objectOut = new ObjectOutputStream(clientConn.getOutputStream());
        this.objectIn = new ObjectInputStream(clientConn.getInputStream());
        this.player =  getPlayerFromHandshake();
        this.networkController = networkController;
        startServerHandler();
    }

    /**
     * Return the player associated with this connection.
     *
     * @return player info
     * @ensures \result != null
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Swap the network controller used to process incoming client payloads.
     *
     * @param networkController new network controller
     * @requires networkController != null
     */
    public void swapNetworkController(NetworkController networkController) {
        this.networkController = networkController;
    }

    /**
     * Return the current network controller.
     *
     * @return current network controller
     * @ensures \result == networkController
     */
    public NetworkController getNetworkController() {
        return networkController;
    }

    private void startServerHandler() {
        es.submit(this::startUninterruptibleListeningThread);
        es.submit(this::serverPayloadOutThread);
        es.submit(this::clientPayloadInThread);
    }

    /**
     * Enqueue a payload to be sent to the connected client.
     *
     * @param serverPayload payload to send
     * @requires serverPayload != null
     */
    public void sendPayload(ServerPayload serverPayload) {
        outQueue.add(serverPayload);
    }


    /**
     * Kill this client handler and close the connection.
     *
     * @ensures connection closed and threads interrupted
     */
    public void killClient() {
        es.shutdownNow();
        Thread.currentThread().interrupt();
        try {
            clientConn.close();
        }
        catch (IOException ignored) {
        }
    }


    private void handleNetworkError (NetworkError networkError) {
        Utils.debugPrint("CLIENT HANDLER %s: got new termination event %s from %s".formatted(this.player.getFormattedName(),networkError.toString() , Thread.currentThread().getName()));
        networkController.handleNetworkError(networkError, this);

    }



    /**
     * this connects to its internal sendQueue only
     */
    private void serverPayloadOutThread() {
        while (true) {
            try {
                ServerPayload outServerPayload = outQueue.take();
                sendObjectOut(outServerPayload);
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            catch (IOException e) {
                handleNetworkError(NetworkError.CLIENT_DISCONNECTED);
                return;
            }
        }
    }

    private void startUninterruptibleListeningThread(){
        while (true){
            try {
                Object object = getIncomingObject();
                inQueue.put(object);
            }
            catch (IOException e) {
                Utils.debugPrint("Client Handler's listener for  %s permanently closed due to connection lost".formatted(player.getFormattedName()));
                handleNetworkError(NetworkError.CLIENT_DISCONNECTED);
                return;
            }
            catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }
            catch (InterruptedException e) {
                Utils.debugPrint("Client Handler's listener thread for %s stopped".formatted(player.getFormattedName()));
                Thread.currentThread().interrupt();
                return;
            }
        }
    }


    private void clientPayloadInThread() {
        while (true) {
            try {
                Object incomingObject = inQueue.take();
                if (incomingObject instanceof ClientPayload clientPayload) {
                    networkController.processClientPayload(clientPayload);
                }
                else {
                    handleNetworkError(NetworkError.INVALID_PAYLOAD); //not thread killing yet
                }
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

        }
    }

    private void sendObjectOut(Object payload) throws IOException {
        objectOut.reset();
        objectOut.writeObject(payload);
        objectOut.flush();
        Utils.debugPrint("Sent: " + payload);
    }

    private Object getIncomingObject() throws IOException, ClassNotFoundException {
        Object object = objectIn.readObject();
        Utils.debugPrint("Received: " + object);
        return object;
    }


    private Player getPlayerFromHandshake() throws IOException, ClassNotFoundException {
        Player player = getPlayerFromHandShake();
        sendObjectOut(new ServerPayload(GameEvent.HANDSHAKE_SUCCESS));
        return player;
    }



    private Player getPlayerFromHandShake() throws IOException, ClassNotFoundException { //pre-game method
        Object firstIncomingObj = getIncomingObject();
        if (firstIncomingObj instanceof Player playerInfo) {
            return playerInfo;
        }
        throw new ClassNotFoundException("Player not sent");
    }



}
