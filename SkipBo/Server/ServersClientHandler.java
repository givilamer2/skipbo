package SkipBo.Server;

import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.Utils;
import SkipBo.Common.Player;
import SkipBo.Common.GameEvent;
import SkipBo.Common.ServerToClient.ServerPayload;

import java.io.*;
import java.net.Socket;
import java.util.concurrent.*;

public class ServersClientHandler {


    private final BlockingQueue<ServerPayload> outQueue = new LinkedBlockingQueue<>();
    private final ExecutorService es = Executors.newFixedThreadPool(2);

    private final Socket clientConn;
    private final ObjectOutputStream objectOut;
    private final ObjectInputStream objectIn;
    private final Player player;

    private ServerGameController serverGameController;



    public ServersClientHandler(Socket clientConn) throws IOException, ClassNotFoundException {
        this.clientConn = clientConn;
        this.objectOut = new ObjectOutputStream(clientConn.getOutputStream());
        this.objectIn = new ObjectInputStream(clientConn.getInputStream());
        this.player = getPlayerInfoFromHandshake();
    }


    public void addPayloadToOutQueue(ServerPayload serverPayload) {
        outQueue.add(serverPayload);
    }

    public Player getPlayer() {
        return player;
    }

    public GameEvent startServerHandler (ServerGameController serverGameController) {
        this.serverGameController = serverGameController;
        ExecutorCompletionService <GameEvent> ecs = new ExecutorCompletionService<>(es);
        Future<GameEvent> firstGameEventErrorFuture;
        GameEvent firstGameEventError;
        try {
            ecs.submit(this::serverPayloadOutThread); //doesnt matter
            ecs.submit(this::clientPayloadInThread); // doesnt matter
             //blocks until the first problematic game event thrown
            firstGameEventErrorFuture = ecs.take();
            //blocks until the first problematic game event thrown
            firstGameEventError = firstGameEventErrorFuture.get();
            return firstGameEventError; //only returns if this connection is the problem causing one
        }
        catch (InterruptedException e) {//only called when terminated because of others (above or laterally)
            es.shutdownNow();
        }
        catch (ExecutionException e) {
            //all checked exceptions are caught and converted into game events so this should never happen
            throw new RuntimeException(e);
        }
        return GameEvent.CLIENT_TERMINATED_BY_OTHERS;
    }


    private GameEvent serverPayloadOutThread()  {
        while (true) {
            try {
                ServerPayload outServerPayload = outQueue.take();
                sendObjectOut(outServerPayload);
            }
            catch (InterruptedException e) {
                closeConnection();
                Thread.currentThread().interrupt();
            }
            catch (IOException e) {
                return GameEvent.CLIENT_DISCONNECTED;
            }
        }
    }

    private GameEvent clientPayloadInThread()  {
        while (true) {
            try {
                Object incomingObject = getIncomingObject();
                if (incomingObject instanceof ClientPayload clientPayload) {
                    serverGameController.handleIncomingClientPayload(clientPayload);
                }
                else {
                    return GameEvent.UNEXPECTED_PAYLOAD;
                }
            }
            catch (IOException e) {
                closeConnection();
                return GameEvent.CLIENT_DISCONNECTED;
            }
            catch (ClassNotFoundException e) {
                return GameEvent.UNEXPECTED_PAYLOAD;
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




    public Player getPlayerInfoFromHandshake() throws IOException, ClassNotFoundException { //pre-game method
        Object firstIncomingObj =  getIncomingObject();
        if (firstIncomingObj instanceof Player player) {
            return player;
        }
        throw new ClassNotFoundException("Player not sent");
    }


    private void closeConnection() {
        try {
            clientConn.close();
        }
        catch (IOException ignored) {}
    }
}
