import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;
import java.util.UUID;

public class ServerListener {

    final int port = 12345;

    private static void startDuplexCommunication(Socket socket) {
        Thread serverListener = new Thread (()->{
            try (Scanner in = new Scanner(socket.getInputStream())){
                System.out.println("Ready to receive client's messages");
                while (in.hasNextLine()) {
                    System.out.println("\nMessage from Client: "+ in.nextLine());
                }
            }
            catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        serverListener.start();

        try (PrintWriter out = new PrintWriter(socket.getOutputStream(), true)){
            Scanner sc = new Scanner(System.in);
            while (true) {
                System.out.print("\nEnter message to client: ");
                out.println(sc.nextLine());
            }
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    public static void main(String[] args)  {
        ServerListener serverListener = new ServerListener();
        serverListener.start();
    }

    private void start() {
        try (ServerSocket ss = new ServerSocket(port)){
            System.out.println("Server started, waiting for clients to connect.");

            while (true){
                Socket client_conn = ss.accept();
                System.out.println("Connecting to client from: "+ client_conn.getInetAddress());
                ClientHandler connectedClient = new ClientHandler(client_conn);

                UUID gameSerial = UUID.randomUUID();
                Player newPlayer = new Player();
                ServerController.addClient(gameSerial, connectedClient, newPlayer);

                new Thread (connectedClient).start();
                System.out.printf("Player %s joined Game %d\n", newPlayer.name, gameSerial);
            }

        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
}
