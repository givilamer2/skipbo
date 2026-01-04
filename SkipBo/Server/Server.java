package SkipBo.Server;

/**
 * The Server class is responsible for starting the game server,
 * listening for client connections, and managing game lobbies.
 */
public class Server {
    final static int port = 12345;
    final static int autostartPlayers = -1;


    /**
     * Start the server using default port and autostart configuration.
     *
     * @param args command-line args
     * @requires args != null
     */
    public static void main(String[] args)  {
        startServer(port, autostartPlayers);
    }

    /**
     * Start a server listening on the provided port with optional autostart players.
     *
     * @param port listening port
     * @param autostartPlayers number of players to autostart (-1 for disabled)
     * @requires port > 0
     */
    public static void startServer(int port, int autostartPlayers) {
        ServerLobbyManager serverLobbyManager = new ServerLobbyManager(autostartPlayers);
        serverLobbyManager.start();
        ServerListener serverListener = new ServerListener(port, serverLobbyManager);
        serverListener.listenForClients();
    }
}
