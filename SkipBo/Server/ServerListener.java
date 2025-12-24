package SkipBo.Server;

import SkipBo.Common.Player;
import SkipBo.Server.Game.ServerController;
import SkipBo.Server.Game.ServerView;
import SkipBo.Server.Game.SkipBo;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ServerListener {

    final static int port = 12345;
    final static int minStart = 2;

    private final ServerController serverController;

    public ServerListener(ServerController serverController) {
        this.serverController = serverController;
    }


    public void startListening() {
        try (ServerSocket ss = new ServerSocket(port)){
            System.out.println("SkipBo.Server started, waiting for clients to connect.");

            while (true){
                List<ServerHandler> waitingClientList = new ArrayList<>();
                List<Player> waitingPlayerList = new ArrayList<>();

                while (waitingPlayerList.size() < minStart) { //assumes that clients
                    Socket client_conn = ss.accept();
                    System.out.println("Connected to client from: "+ client_conn.getInetAddress());
                    ServerHandler waitingClient = new ServerHandler(client_conn, serverController);
                    Player player = waitingClient.getPlayer();
                    System.out.printf("%s: %s joined\n", client_conn.getInetAddress(), player.name);
                    waitingPlayerList.add(player);
                    waitingClientList.add(waitingClient);

                }
                serverController.addNewGameAndStart(waitingPlayerList, waitingClientList);

            }

        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
}
