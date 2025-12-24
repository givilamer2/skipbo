package SkipBo.Server;

public class Server {
    final static int port = 12345;


    public static void main(String[] args)  {
        startServer(port);
    }

    public static void startServer(int port) {
        ServerController serverController = new ServerController();
        ServerListener serverListener = new ServerListener(serverController, port);
        serverListener.startListening();
    }
}
