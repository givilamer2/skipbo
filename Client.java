import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class Client {

    public static final int port = 12345;

    private static void startDuplexCommunication(Socket socket) {
        Thread serverListener = new Thread (()->{
            try (Scanner in = new Scanner(socket.getInputStream())){
                System.out.println("Ready to receive messages from server");
                while (in.hasNextLine()) {
                    System.out.println("\nMessage from Server: "+ in.nextLine());
                }
            }
            catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        serverListener.start();

        try (PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
            Scanner sc = new Scanner(System.in);
            while (true) {
                System.out.print("\nEnter message to server: ");
                out.println(sc.nextLine());
            }
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) throws IOException {
        Socket server = new Socket("localhost", port);
        System.out.println("Connected to server: " + server);
        startDuplexCommunication(server);
    }


}
