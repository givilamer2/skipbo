package SkipBo.Server;

import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.ServerToClient.GameEventWrapper;
import SkipBo.Common.Utils;
import SkipBo.Common.Player_Info;
import SkipBo.Common.GameEvent;
import SkipBo.Common.ServerToClient.ServerPayload;

import java.io.*;
import java.net.Socket;
import java.util.concurrent.*;

public class ServersClientHandler {


    private final BlockingQueue<ServerPayload> outQueue = new LinkedBlockingQueue<>();


    private final Socket clientConn;
    private final ObjectOutputStream objectOut;
    private final ObjectInputStream objectIn;
    private  Player_Info playerInfo;

    private ClientPayloadHandler clientPayloadHandler;

    private ExecutorService es;
    private ExecutorCompletionService <GameEventWrapper> ecs;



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

    public void shutdownServerHandlerButLeaveConnectionOpen(){
        GameEventWrapper poisonPill = new GameEventWrapper(GameEvent.POISON_PILL);
        es.submit(() -> poisonPill);
        es.shutdownNow();
    }


    public GameEventWrapper startServerHandler (ClientPayloadHandler clientPayloadHandler) {
        es = Executors.newFixedThreadPool(2);
        ecs = new ExecutorCompletionService<>(es);
        this.clientPayloadHandler =  clientPayloadHandler;
        try {
            ecs.submit(this::serverPayloadOutThread);
            ecs.submit(this::clientPayloadInThread);
            GameEventWrapper firstGameEventErrorWrapper = ecs.take().get();  //blocks until the first problematic game event thrown
            if (firstGameEventErrorWrapper.gameEvent() == GameEvent.POISON_PILL)  return gameEventWrapperMaker(GameEvent.HANDED_OFF_TO_GAME_CONTROLLER);
            else return firstGameEventErrorWrapper; //only returns if this connection is the problem causing one
        }
        catch (InterruptedException e) {//only called when terminated because of others (above or laterally)
            es.shutdownNow();
            return gameEventWrapperMaker(GameEvent.CLIENT_TERMINATED_BY_OTHERS);
        }
        catch (ExecutionException e) {
            //all checked exceptions are caught and converted into game events so this should never happen
            throw new RuntimeException(e);
        }
    }


    /**
     * this connects to its internal sendQueue only
     */
    private GameEventWrapper serverPayloadOutThread()  {
        while (true) {
            try {
                ServerPayload outServerPayload = outQueue.take();
                sendObjectOut(outServerPayload);
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            catch (IOException e) {
                return gameEventWrapperMaker(GameEvent.CLIENT_DISCONNECTED);
            }
        }
    }

    private GameEventWrapper clientPayloadInThread()  {
        while (true) {
            try {
                Object incomingObject = getIncomingObject();
                if (incomingObject instanceof ClientPayload clientPayload) {
                    clientPayloadHandler.handleIncomingClientPayload(clientPayload);
                }
                else {
                    return gameEventWrapperMaker(GameEvent.INVALID_PAYLOAD);
                }
            }
            catch (IOException e) {
                return gameEventWrapperMaker(GameEvent.CLIENT_DISCONNECTED);
            }
            catch (ClassNotFoundException e) {
                return gameEventWrapperMaker(GameEvent.INVALID_PAYLOAD);
            }

        }
    }

    private GameEventWrapper gameEventWrapperMaker(GameEvent gameEvent) {
        return new GameEventWrapper(gameEvent, playerInfo);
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
        Object firstIncomingObj =  getIncomingObject();
        if (firstIncomingObj instanceof Player_Info playerInfo) {
            return playerInfo;
        }
        throw new ClassNotFoundException("Player not sent");
    }


    public void disconnectPermanently() {
        try {
            clientConn.close();
        }
        catch (IOException ignored) {}
    }

}
