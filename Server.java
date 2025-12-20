import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

public class Server {

    static int port = 12345;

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

        try (ServerSocket ss = new ServerSocket(port)){
            System.out.println("Server started, waiting for client to connect.");
            Socket client = ss.accept();
            System.out.println("Connected to client: "+ client);
            startDuplexCommunication(client);
        }
        catch (IOException e) {
            e.printStackTrace();
        }


    }
}
