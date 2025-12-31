package SkipBo.Client;

import SkipBo.Common.Utils;

import java.io.IOException;
import java.io.PrintStream;
import java.net.Socket;
import java.util.concurrent.TimeUnit;

public class ClientListener {


    private final String serverAddress;
    private final int port;
    private final int reconnectInterval;

    private static final PrintStream out = System.out;

    public ClientListener(String serverAddress, int port, int reconnectInterval) {
        this.serverAddress = serverAddress;
        this.port = port;
        this.reconnectInterval = reconnectInterval;
    }


    public Socket getServerConn() {
        Socket server_conn;
        while (true) {
            try {
                Utils.debugPrint("Connecting to %s:%d...".formatted(serverAddress, port));
                server_conn = new Socket(serverAddress, port);
                break;
            }
            catch (IOException e) {
                out.println("Server is not up yet. Retrying");
                try {
                    TimeUnit.SECONDS.sleep(reconnectInterval);
                }
                catch (InterruptedException ex) {
                    throw new RuntimeException(ex);
                }
            }
        }
        Utils.debugPrint("Connected to server: " + server_conn);
        return server_conn;
    }











}
