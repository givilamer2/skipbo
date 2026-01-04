package SkipBo.Server;

import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.NetworkError;
import SkipBo.Common.Player;
import SkipBo.Common.GameEvent;
import SkipBo.Common.ServerToClient.ServerPayload;
import SkipBo.Common.Utils;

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


    public ServersClientHandler(Socket clientConn, NetworkController networkController) throws IOException, ClassNotFoundException {
        this.clientConn = clientConn;
        this.objectOut = new ObjectOutputStream(clientConn.getOutputStream());
        this.objectIn = new ObjectInputStream(clientConn.getInputStream());
        this.player =  getPlayerFromHandshake();
        this.networkController = networkController;
        startServerHandler();
    }

    public Player getPlayer() {
        return player;
    }

    public void swapNetworkController(NetworkController networkController) {
        this.networkController = networkController;
    }

    public NetworkController getNetworkController() {
        return networkController;
    }

    private void startServerHandler() {
        es.submit(this::startUninterruptibleListeningThread);
        es.submit(this::serverPayloadOutThread);
        es.submit(this::clientPayloadInThread);
    }

    public void sendPayload(ServerPayload serverPayload) {
        outQueue.add(serverPayload);
    }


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
        Utils.debugPrint("CLIENT HANDLER %s: got new termination event %s from %s".formatted(this.player.name ,networkError.toString() , Thread.currentThread().getName()));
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
                Object object = objectIn.readObject();
                inQueue.put(object);
            }
            catch (IOException e) {
                Utils.debugPrint("Client Handler's listener for  %s permanently closed due to connection lost".formatted(player.name));
                handleNetworkError(NetworkError.CLIENT_DISCONNECTED);
                return;
            }
            catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }
            catch (InterruptedException e) {
                Utils.debugPrint("Client Handler's listener thread for %s stopped".formatted(player.name));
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
