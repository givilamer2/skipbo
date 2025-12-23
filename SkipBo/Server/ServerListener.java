package SkipBo.Server;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerListener {

    final int port = 12345;


    public void startListening() {
        try (ServerSocket ss = new ServerSocket(port)){
            System.out.println("SkipBo.Server started, waiting for clients to connect.");

            while (true){
                Socket client_conn = ss.accept();
//                System.out.println("Connected to client from: "+ client_conn.getInetAddress());
                new Thread(new ServerHandler(client_conn)).start();
//                UUID gameSerial = UUID.randomUUID();
//                ServerController.addClient(gameSerial, connectedClient, newPlayer);
//                System.out.printf("SkipBo.Common.Player %s joined Game %s\n", newPlayer.name, gameSerial);



            }

        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args)  {
        ServerListener serverListener = new ServerListener();
        serverListener.startListening();
    }
}
