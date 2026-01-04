package SkipBo.Server;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerListener {
    private final int port;
    private final ServerLobbyManager serverLobbyManager;

    /**
     * Create a listener that binds to the specified port and registers incoming connections
     * with the lobby manager.
     *
     * @param port port to bind
     * @param serverLobbyManager manager to register new clients
     * @requires port > 0
     * @requires serverLobbyManager != null
     */
    public ServerListener(int port, ServerLobbyManager serverLobbyManager) {
        this.port = port;
        this.serverLobbyManager = serverLobbyManager;
    }


    /**
     * Accept incoming client connections and delegate them to the lobby manager.
     * This method blocks until the server socket is closed.
     */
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
