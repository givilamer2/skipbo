package SkipBo.Server;

public class Server {
    final static int port = 12345;


    public static void main(String[] args)  {
        startServer(port);
    }

    public static void startServer(int port) {
        ServerLobbyManager serverLobbyManager = new ServerLobbyManager();
        serverLobbyManager.start();
        ServerListener serverListener = new ServerListener(port, serverLobbyManager);
        serverListener.listenForClients();
    }
}
