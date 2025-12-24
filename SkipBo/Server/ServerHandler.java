package SkipBo.Server;

import SkipBo.Client.ClientPayload;
import SkipBo.Common.Player;
import SkipBo.Common.Protocol.NetworkError;
import SkipBo.Server.Game.ServerController;

import java.io.*;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ServerHandler extends Thread {

    public final Socket clientConn;
    public final BlockingQueue<ServerPayload> outQueue = new LinkedBlockingQueue<>();
    public final ObjectOutputStream objectOut;
    public final ObjectInputStream objectIn;
    public Player player;

    private final ServerController serverController;

    public ServerHandler(Socket clientConn, ServerController serverController) throws IOException {
        this.clientConn = clientConn;
        this.objectOut = new ObjectOutputStream(clientConn.getOutputStream());
        this.objectIn = new ObjectInputStream(clientConn.getInputStream());
        this.serverController = serverController;
    }


    public void sendPayload(ServerPayload serverPayload) {
        outQueue.add(serverPayload);
    }


    @Override
    public void run() {
        //only after game started
        startListeningForClientPayloads();
        prepareToSendServerPayloads();
    }

    private void prepareToSendServerPayloads(){
        new Thread(()-> {
            while (true) {
                try {
                    ServerPayload outServerPayload = outQueue.take();
                    objectOut.reset();
                    objectOut.writeObject(outServerPayload);
                    objectOut.flush();
                }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    ServerController.handleClientErrors(this, NetworkError.CLIENT_THREAD_INTERRUPTED);
                }
                catch (IOException e) {
                    ServerController.handleClientErrors(this, NetworkError.CLIENT_DISCONNECTED);
                }

            }
        }).start();

    }


    private void startListeningForClientPayloads(){
        new Thread(()-> {
            while (true) {
                try {
                    Object incomingObject = objectIn.readObject();
                    if (incomingObject instanceof ClientPayload clientPayload) {
                        serverController.handleIncomingClientPayload(clientPayload);

                    }
                    else {
                        throw new RuntimeException("Unexpected payload from client");
                    }
                }
                catch (IOException e) {
                    throw new RuntimeException(e);
                }
                catch (ClassNotFoundException e) {
                    throw new RuntimeException(e);
                }
            }
        }).start();
    }


    public Player getPlayer(){
        try {
            Object firstIncomingObj =  objectIn.readObject();
            switch (firstIncomingObj) {
                case Player player -> {
                    this.player = player;
                    return player;
                }
                default -> throw new RuntimeException("Player not sent");
            }

        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
        catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}
