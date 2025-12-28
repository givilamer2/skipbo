package SkipBo.Client;

import java.io.IOException;
import java.io.PrintStream;
import java.net.Socket;
import java.util.concurrent.TimeUnit;

public class ClientListener {



    private static final PrintStream out = System.out;


    public static Socket getServerConn(String serverAddress, int port, int reconnectInterval) {
        Socket server_conn;
        while (true) {
            try {
                out.println("Connecting to %s:%d...".formatted(serverAddress, port));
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
        out.println("Connected to server: " + server_conn);
        return server_conn;
    }











}
