package SkipBo.Server;

import SkipBo.Common.Player;
import SkipBo.Common.Protocol.ServerPayload;
import SkipBo.Common.Protocol.NetworkError;
import SkipBo.Server.Game.ServerController;

import java.io.*;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ServerHandler implements Runnable {

    public final Socket clientConn;
    public final BlockingQueue<ServerPayload> outQueue = new LinkedBlockingQueue<>();
    public final ObjectOutputStream objectOut;
    public final ObjectInputStream objectIn;
    public final Player player;

    public ServerHandler(Socket clientConn) throws IOException {
        this.clientConn = clientConn;
        this.objectOut = new ObjectOutputStream(clientConn.getOutputStream());
        this.objectIn = new ObjectInputStream(clientConn.getInputStream());
        this.player = getPlayer();
        System.out.printf("%s: %s joined\n", clientConn.getInetAddress(), player.name);
    }


    public void sendPayload(ServerPayload serverPayload) {
        outQueue.add(serverPayload);
    }


    @Override
    public void run() {
        startInThread();
        startOutThread();
    }

    private void startOutThread(){
        new Thread(()-> {
            while (true) {
                try {
                    ServerPayload outServerPayload = outQueue.take();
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


    private void startInThread(){
        new Thread(()-> {
            while (true) {
                try {
                    Object incomingObject = objectIn.readObject();
                    switch (incomingObject) {
                        case ServerPayload serverPayload-> {
                            System.out.printf("%s: ", player);
                            System.out.println(serverPayload);
                        }
                        default -> {}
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


    private Player getPlayer(){
        try {
            Object firstIncomingObj =  objectIn.readObject();
            switch (firstIncomingObj) {
                case Player player -> { return player;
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
