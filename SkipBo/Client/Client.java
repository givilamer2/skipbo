package SkipBo.Client;

import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;
import java.util.concurrent.Executors;

public class Client {

    public static boolean debug = true;

    final static String server_address = "localhost";
    final static int port = 12345;
    final static int reconnect_interval_seconds = 2;
    final static boolean skipName = true;
    final static boolean muteMoveMessages = true;


    public static void main(String[] args) throws IOException {
        if (args.length != 0 ) {
            int numOfBots = Integer.parseInt(args[0]);
            System.out.println("Creating " + numOfBots + " bots");
            startBot(server_address, port, numOfBots, muteMoveMessages);
        }
        else {
            startHumanClient(server_address, port, skipName);
        }
    }

    public static void startHumanClient(String server_address, int port, boolean skipName) throws IOException {
        ClientListener clientListener = new ClientListener (server_address, port, reconnect_interval_seconds);
        ClientsServerHandler clientsServerHandler = new ClientsServerHandler(clientListener.getServerConn());

        ClientController clientController = new ClientController(clientsServerHandler, skipName, false, false);
        clientController.start();
    }

    public static void startBot(String server_address, int port, int numOfBots, boolean muteMoveMessages) throws IOException {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < numOfBots; i++) {
                ClientListener clientListener = new ClientListener (server_address, port, reconnect_interval_seconds);
                ClientsServerHandler clientsServerHandler = new ClientsServerHandler(clientListener.getServerConn());

                ClientController clientController = new ClientController(clientsServerHandler, true, true, muteMoveMessages);
                executor.submit(clientController::start);
                System.out.println("%d. %s started.".formatted(i+1, clientController.getPlayer().name));
            }
        }


    }

}
