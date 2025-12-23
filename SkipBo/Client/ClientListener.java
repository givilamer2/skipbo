package SkipBo.Client;

import SkipBo.Common.Player;

import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public class ClientListener {

    public static final int port = 12345;

    private static Socket connectToServer(int reconnectInterval) {
        Socket server_conn;
        while (true) {
            try {
                server_conn = new Socket("localhost", ClientListener.port);
                break;
            }
            catch (IOException e) {
                System.out.println("Server is not up yet. Retrying");
                try {
                    TimeUnit.SECONDS.sleep(reconnectInterval);
                }
                catch (InterruptedException ex) {
                    throw new RuntimeException(ex);
                }
            }
        }
        System.out.println("Connected to server: " + server_conn);
        return server_conn;
    }

    private static Player getPlayerName() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter player name: ");
        String playerName =  sc.nextLine();
        if (playerName.isBlank()) {
            return new Player();
        }
        return new Player(playerName);
    }




    public static void main(String[] args) throws IOException {


//        Player player = getPlayerName();
        Player player = new Player();

        System.out.println(player);
        Socket server_conn = connectToServer(2);
        Thread serverHandlerThread = new Thread(new ClientHandler(server_conn, player));
        serverHandlerThread.start();

    }




}
