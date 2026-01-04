package SkipBo.Server;

public class Server {
    final static int port = 12345;
    final static int autostartPlayers = -1;


    public static void main(String[] args)  {
        startServer(port, autostartPlayers);
    }

    public static void startServer(int port, int autostartPlayers) {
        ServerLobbyManager serverLobbyManager = new ServerLobbyManager(autostartPlayers);
        serverLobbyManager.start();
        ServerListener serverListener = new ServerListener(port, serverLobbyManager);
        serverListener.listenForClients();
    }
}
