package SkipBo.Server;

import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.NetworkError;
import SkipBo.Common.Player_Info;
import SkipBo.Common.ServerToClient.GameEvent;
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


    private Player_Info playerInfo;
    private NetworkController networkController;

    private final ExecutorService es = Executors.newVirtualThreadPerTaskExecutor();


    public ServersClientHandler(Socket clientConn) throws IOException {
        this.clientConn = clientConn;
        this.objectOut = new ObjectOutputStream(clientConn.getOutputStream());
        this.objectIn = new ObjectInputStream(clientConn.getInputStream());
    }


    public void addPayloadToOutQueue(ServerPayload serverPayload) {
        outQueue.add(serverPayload);
    }

    public Player_Info getPlayerInfo() {
        return playerInfo;
    }

    public void setClientPayloadHandler(NetworkController networkController) {
        this.networkController = networkController;
    }

    public void startServerHandler() {
        es.submit(this::startUninterruptibleListeningThread);
        es.submit(this::serverPayloadOutThread);
        es.submit(this::clientPayloadInThread);
    }

    private void handleNetworkError (NetworkError networkError) {
        Utils.debugPrint ("CLIENT HANDLER %s: got new termination event %s from %s".formatted(this.playerInfo.name ,networkError.toString() , Thread.currentThread().getName()) );
        networkController.handleNetworkError(networkError, this);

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
                Utils.debugPrint("Client Handler's listener for  %s permanently closed due to connection lost".formatted(playerInfo.name));
                handleNetworkError(NetworkError.CLIENT_DISCONNECTED);
                return;
            }
            catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }
            catch (InterruptedException e) {
                Utils.debugPrint("Client Handler's listener thread for %s stopped".formatted(playerInfo.name));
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


    public void performHandshake() throws IOException, ClassNotFoundException {
        this.playerInfo = getPlayerInfoFromHandShake();
        sendObjectOut(new ServerPayload(GameEvent.HANDSHAKE_SUCCESS));
    }


    private Player_Info getPlayerInfoFromHandShake() throws IOException, ClassNotFoundException { //pre-game method
        Object firstIncomingObj = getIncomingObject();
        if (firstIncomingObj instanceof Player_Info playerInfo) {
            return playerInfo;
        }
        throw new ClassNotFoundException("Player not sent");
    }




}
