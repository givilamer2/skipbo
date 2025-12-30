package SkipBo.Server;

import java.io.*;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServerLobbyManager {

    public static final Map<UUID, ServerGameController> gameControllers = new ConcurrentHashMap<>();

    private final int maxSupportedGames = 100;
    private final ExecutorService gamesES = Executors.newFixedThreadPool(maxSupportedGames);
//    private final ExecutorService gamesES = Executors.newCachedThreadPool();
    private final int port;
    private final int minStart = 6;


    public ServerLobbyManager(int port) {
        this.port = port;
    }


    public void start() {
        try (ServerSocket ss = new ServerSocket(port)){
            ServerView.printLobbyMessage("SkipBo.Server started, waiting for clients to connect.");
            while (true){
                List<ServersClientHandler> waitingClientList = new ArrayList<>();

                while (waitingClientList.size() < minStart) { //assumes that clients
                    Socket client_conn = ss.accept();
                    InetAddress clientIPAddress = client_conn.getInetAddress();

//                    ServerView.printLobbyMessage("Connecting to client from: "+ clientIPAddress);

                    ServersClientHandler waitingClient = null;
                    try {
                        waitingClient = new ServersClientHandler(client_conn);
                    }
                    catch (ClassNotFoundException e) {
                        ServerView.printLobbyMessage("Handshake failed. Disconnecting "+ clientIPAddress);
                        continue;
                    }


                    ServerView.printLobbyMessage("%s: %s joined the lobby".formatted(clientIPAddress, waitingClient.getPlayer().name));
                    waitingClientList.add(waitingClient);

                }
                ServerGameController newGame = new ServerGameController(waitingClientList);
                gameControllers.put(newGame.getGameID(), newGame);
                gamesES.submit(newGame::start);
//                ServerView.printLobbyMessage("New Game started, back to listening...");

            }

        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
}
