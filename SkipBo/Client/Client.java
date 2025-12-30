package SkipBo.Client;

import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class Client {

    public static boolean debug = true;

    final static String server_address = "localhost";
    final static int port = 12345;
    final static int reconnect_interval_seconds = 2;

    public static void main(String[] args) throws IOException {
        if (args.length != 0 ) {
            int numOfBots = Integer.parseInt(args[0]);
            System.out.println("Creating " + numOfBots + " bots");
            startBot(server_address, port, numOfBots);
        }
        else {
            startHumanClient(server_address, port);
        }
    }

    public static void startHumanClient(String server_address, int port) throws IOException {
        Socket server_conn = ClientListener.getServerConn(server_address, port, reconnect_interval_seconds);
        ClientController clientController = new ClientController(server_conn, true, false);
        clientController.joinGame();
    }

    public static void startBot(String server_address, int port, int numOfBots) throws IOException {
        for (int i = 0; i < numOfBots; i++) {
            Socket server_conn = ClientListener.getServerConn(server_address, port, reconnect_interval_seconds);
            ClientController clientController = new ClientController(server_conn, true, true);
            clientController.start();
            System.out.println(clientController.getPlayer() + " started.");
        }
    }

}
