package SkipBo.Server;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerListener {
    private final int port;
    private final ServerLobbyManager serverLobbyManager;

    public ServerListener(int port, ServerLobbyManager serverLobbyManager) {
        this.port = port;
        this.serverLobbyManager = serverLobbyManager;
    }


    public void listenForClients() {
        try (ServerSocket ss = new ServerSocket(port)){
            ServerView.printLobbyMessage("SkipBo.Server started, waiting for clients to connect.");
            while (true){
                Socket client_conn = ss.accept();

                serverLobbyManager.addNewClientToLobby(client_conn);
            }

        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
}
