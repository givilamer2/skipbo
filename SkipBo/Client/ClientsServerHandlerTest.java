package SkipBo.Client;

import SkipBo.Client.Interfaces.ClientController_Interface;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.Enums.GameEvent;
import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.ServerPayload;
import SkipBo.Common.protocol.Command;
import SkipBo.Common.protocol.server.Welcome;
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

    /**
     * @Requires server thread not already started
     * @Ensures a server thread is launched and client connection is established for tests
     */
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

    /**
     * @Requires sockets opened in setup()
     * @Ensures sockets are closed and resources released after each test
     */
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

    /**
     * @Requires server socket not yet listening
     * @Ensures a ServerSocket is created on an ephemeral port and clientConn/object streams are set when a connection arrives
     */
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

    /**
     * @Requires client and server streams available
     * @Ensures handshake transmits the provided player to server and HANDSHAKE_SUCCESS is received
     */
    @Test
    void initialiseHandshake() {
        try {
            new Thread(()->client.initialiseHandshake(player)).start();
            Player incomingPlayer = (Player) objectIn.readObject();
            objectOut.reset();
            objectOut.writeObject(new ServerPayload(GameEvent.WELCOME));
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

    /**
     * @Requires client listening thread not already running
     * @Ensures when server sends ServerPayload, client receives it and handleServerPayload is called
     */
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

    /**
     * @Requires object streams connected between client and fake server
     * @Ensures object is sent from client and identical object is received by server side
     */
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
    public void handleServerCommand(Command serverCommand) {} //todo add tests

    /**
     * @Requires not used in this test harness
     * @Ensures this implementation ignores incoming PlayerMove (no-op)
     */
    @Override
    public void sendPlayerMove(PlayerMove playerMove) {} //ignored

    /**
     * @Requires not used in this test harness
     * @Ensures this implementation ignores killEverything (no-op)
     */
    @Override
    public void killEverything(GameEvent gameEvent) {}

    /**
     * @Requires serverPayload != null
     * @Ensures lastServerPayloadReceived is set to the provided payload
     */
    @Override
    public void handleServerPayload(ServerPayload serverPayload) {
        lastServerPayloadReceived = serverPayload;
    }

    @Override
    public void handleWelcome(Welcome welcome) {

    }
}