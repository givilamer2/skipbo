package SkipBo.Client;

import SkipBo.Common.Player;

import java.io.IOException;
import java.net.Socket;

public class Client {

    final static String server_address = "localhost";
    final static int port = 12345;
    final static int reconnect_interval_seconds = 2;

    public static void main(String[] args) throws IOException {
        startClient(server_address, port);
    }

    public static void startClient(String server_address, int port) throws IOException {
        ClientView clientView = new ClientView();
        ClientTUI clientTUI = new ClientTUI(clientView);

//        Player playerYou = clientTUI.getPlayer();
        Player playerYou = new Player();
        ClientModel clientModel = new ClientModel(playerYou);
        clientView.setClientModel(clientModel);
        ClientController clientController = new ClientController(clientModel, clientView, clientTUI);
        clientTUI.setClientController(clientController);

        ClientListener clientListener = new ClientListener(clientView);

        Socket server_conn = clientListener.connectToServer(server_address, port, reconnect_interval_seconds);
        ClientHandler clientHandler = new ClientHandler(server_conn, clientController);

        clientController.setClientHandler(clientHandler);
        clientHandler.start();
    }
}
