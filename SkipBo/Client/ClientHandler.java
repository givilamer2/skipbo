package SkipBo.Client;

import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.ServerPayload;

import java.io.*;
import java.net.Socket;

public class ClientHandler extends Thread{

    public final ObjectInputStream objectIn;
    public final ObjectOutputStream objectOut;
    public final Socket serverConn;
    public final ClientController clientController;


    public ClientHandler(Socket serverConn, ClientController clientController) throws IOException {
        this.serverConn = serverConn;
        this.objectIn = new ObjectInputStream(serverConn.getInputStream());
        this.objectOut = new ObjectOutputStream(serverConn.getOutputStream());
        this.clientController = clientController;
    }


    public ServerPayload sendPlayerAndWaitForGameStart(Player player) {
        sendObject(player);
        return getServerPayload();
    }


    @Override
    public void run() {
        clientController.initiateHandshake();
        startListeningForServerPayloads();
        clientController.startTUI();
    }


    private void startListeningForServerPayloads(){
        new Thread (() -> {
            while (true) {
                ServerPayload serverPayload = getServerPayload();
                clientController.handleServerPayload(serverPayload);
            }
        }).start();

    }


    private ServerPayload getServerPayload(){
        try {
            Object incomingObject = objectIn.readObject();
            if (incomingObject instanceof ServerPayload serverPayload) return serverPayload;
            throw new RuntimeException("Unrecognised payload");
        }
        catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }

    }

    public void sendObject(Object object) {
        try {
            objectOut.reset();
            objectOut.writeObject(object);
            objectOut.flush();
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
