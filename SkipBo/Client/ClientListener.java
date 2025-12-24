package SkipBo.Client;

import SkipBo.Common.Player;

import java.io.IOException;
import java.io.PrintStream;
import java.net.Socket;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public class ClientListener {


    
    private final ClientView clientView;

    public ClientListener(ClientView clientView) {
        this.clientView = clientView;
    }


    public Socket connectToServer(String serverAddress, int port, int reconnectInterval) {
        Socket server_conn;
        while (true) {
            try {
                clientView.println("Connecting to %s:%d...".formatted(serverAddress, port));
                server_conn = new Socket(serverAddress, port);
                break;
            }
            catch (IOException e) {
                clientView.println("Server is not up yet. Retrying");
                try {
                    TimeUnit.SECONDS.sleep(reconnectInterval);
                }
                catch (InterruptedException ex) {
                    throw new RuntimeException(ex);
                }
            }
        }
        clientView.println("Connected to server: " + server_conn);
        return server_conn;
    }











}
