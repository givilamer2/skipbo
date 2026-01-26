package SkipBo.Server;

import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.Enums.NetworkError;
import SkipBo.Common.Exceptions.HandshakeFailed;
import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.ServerPayload;
import SkipBo.Common.Utils;
import SkipBo.Common.protocol.Command;
import SkipBo.Common.protocol.server.Welcome;
import SkipBo.Server.Interfaces.NetworkController;

import java.io.*;
import java.net.Socket;
import java.util.concurrent.*;

public class ServersClientHandler {
    private final Socket clientConn;
    private final PrintWriter out;
    private final ObjectInputStream in;

    private final BlockingQueue<String> outQueue = new LinkedBlockingQueue<>();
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
    public ServersClientHandler(Socket clientConn, NetworkController networkController) throws IOException, ClassNotFoundException, HandshakeFailed {
        this.clientConn = clientConn;
        this.out = new PrintWriter(clientConn.getOutputStream(), true);
        this.in = new ObjectInputStream(clientConn.getInputStream());
        this.networkController = networkController;
        this.player =  performHandshakeAndGetPlayer();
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
    public void send(ServerPayload serverPayload) {
        Utils.debugPrint("Converting: " + serverPayload);
        outQueue.add(serverPayload.toProtocol());
    }

    public void send(Command command) {
        outQueue.add(command.transformToProtocolString());
    }

    public void send(String string) {
        outQueue.add(string);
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
                String outServerPayload = outQueue.take();
                sendProtocol(outServerPayload);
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
                Object object = listenForObject();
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

    private void sendProtocol(String protocol) throws IOException {
        out.print(protocol);
        Utils.debugPrint("Sent: " + protocol);
    }

    private void sendCommand(Command command) throws IOException {
        sendProtocol(command.transformToProtocolString());
    }




    private Object listenForObject() throws IOException, ClassNotFoundException {
        Object incoming = in.readObject();
        Utils.debugPrint("Received: " + incoming);
        return incoming;
    }


    //handshake including validatingPlayerName

    private Player performHandshakeAndGetPlayer() throws IOException, ClassNotFoundException, HandshakeFailed {

        Object firstIncomingObj = listenForObject();
        if (!(firstIncomingObj instanceof Player)) throw new HandshakeFailed("Player not sent");


        Player player = (Player) firstIncomingObj;
        String playerName = player.getName();


        Command validationResult = networkController.validateConnectingPlayer(player);
        if (validationResult != null) {
            sendCommand(validationResult);
            throw new HandshakeFailed(validationResult.transformToProtocolString());
        }


        Command welcome = new Welcome(playerName, networkController.getSupportedFeatures());
        sendCommand(welcome);
        networkController.broadcast(welcome);

        return player;

    }




}
