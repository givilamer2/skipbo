package SkipBo.Client;

import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.GameEvent;
import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.ServerPayload;
import SkipBo.Common.Utils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientsServerHandlerTest implements ClientController_Interface {

    private ServerPayload lastServerPayloadReceived;
    private ClientsServerHandler client;
    private Socket clientConn;
    private ObjectOutputStream objectOut;
    private ObjectInputStream objectIn;
    String localhost = "localhost";
    int port;
    Player player = new Player();
    Socket serverConn;

    final Object lock = new Object();
    boolean reached = false;

    @BeforeEach
    void setup(){
        new Thread(this::startServerThread).start();
        synchronized (lock) {
            while (!reached) {
                try {
                    lock.wait();
                }
                catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        try {
            serverConn = new ClientListener(localhost, port, 1).getServerConn(); //blocks on this
            this.client = new ClientsServerHandler(serverConn);
            this.client.setClientController(this);
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @AfterEach
    void afterEach(){
        try {
            clientConn.close();
            serverConn.close();
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void startServerThread(){
        try {
            ServerSocket serverSocket = new ServerSocket(0);
            synchronized (lock) {
                reached = true;
                port = serverSocket.getLocalPort();
                lock.notify();
            }
            this.clientConn = serverSocket.accept();
            this.objectOut = new ObjectOutputStream(clientConn.getOutputStream());
            this.objectIn = new ObjectInputStream(clientConn.getInputStream());

        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    @Test
    void initialiseHandshake() {
        try {
            new Thread(()->client.initialiseHandshake(player)).start();
            Player incomingPlayer = (Player) objectIn.readObject();
            objectOut.reset();
            objectOut.writeObject(new ServerPayload(GameEvent.HANDSHAKE_SUCCESS));
            objectOut.flush();
            assertEquals(player, incomingPlayer);
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
        catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void startListeningForServerPayloads() {
        var payloadToSend = new ServerPayload(GameEvent.GAME_STARTED);

        try {
            objectOut.reset();
            objectOut.writeObject(payloadToSend);
            objectOut.flush();
            new Thread(()->{
                client.startListeningForServerPayloads();
            }).start();

            TimeUnit.SECONDS.sleep(1);

            assertEquals(payloadToSend, lastServerPayloadReceived);

        }
        catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void sendObject() {

        var payloadToSend = "123";

        try {
            client.sendObject(payloadToSend);
            var received = objectIn.readObject();
            assertEquals(payloadToSend, received);

        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
        catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }


    }

    @Override
    public void sendPlayerMove(PlayerMove playerMove) {} //ignored

    @Override
    public void killEverything(GameEvent gameEvent) {}

    @Override
    public void handleServerPayload(ServerPayload serverPayload) {
        lastServerPayloadReceived = serverPayload;
    }
}