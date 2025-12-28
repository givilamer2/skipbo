package SkipBo.Client;

import java.io.IOException;
import java.net.Socket;

public class Client {

    public static boolean debug = true;

    final static String server_address = "localhost";
    final static int port = 12345;
    final static int reconnect_interval_seconds = 2;

    public static void main(String[] args) throws IOException {
        startClient(server_address, port);
    }

    public static void startClient(String server_address, int port) throws IOException {

        Socket server_conn = ClientListener.getServerConn(server_address, port, reconnect_interval_seconds);
        ClientController clientController = new ClientController(server_conn, true);
        clientController.joinGameAsPlayer();
    }
}
