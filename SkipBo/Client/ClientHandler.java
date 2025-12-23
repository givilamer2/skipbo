package SkipBo.Client;

import SkipBo.Common.Protocol.ServerPayload;
import SkipBo.Common.Player;

import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable{

    public final ObjectInputStream objectIn;
    public final ObjectOutputStream objectOut;
    public final Socket serverConn;
    public final Player player;


    public ClientHandler(Socket serverConn, Player player) throws IOException {
        this.serverConn = serverConn;
        this.objectIn = new ObjectInputStream(serverConn.getInputStream());
        this.objectOut = new ObjectOutputStream(serverConn.getOutputStream());
        this.player = player;
    }


    @Override
    public void run() {
        sendPlayer(player);
        startListeningForServerPayloads();
    }


    private void startListeningForServerPayloads(){
        new Thread (() -> {
            while (true) {
                try {
                    Object incomingObject = objectIn.readObject();
                    switch (incomingObject) {
                        case ServerPayload serverPayload -> {
                            System.out.println(serverPayload);
                            ClientController.handleServerPayload(serverPayload);

                        }
                        default -> {
                            System.out.println("Unrecognised payload");
                        }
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



    private void sendPlayer(Player player){
        try {
            objectOut.writeObject(player);
            objectOut.flush();
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }






}
