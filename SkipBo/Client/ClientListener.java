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

    /**
     * Create a client listener that attempts to connect to the server at the given address and port.
     *
     * @param serverAddress server host
     * @param port server port
     * @param reconnectInterval seconds between reconnect attempts
     * @requires serverAddress != null
     * @requires port > 0
     */
    public ClientListener(String serverAddress, int port, int reconnectInterval) {
        this.serverAddress = serverAddress;
        this.port = port;
        this.reconnectInterval = reconnectInterval;
    }


    /**
     * Attempt to obtain a connected socket to the server; this blocks and retries until successful.
     *
     * @return connected server socket
     * @ensures \result != null
     */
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
