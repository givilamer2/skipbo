import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ClientHandler implements Runnable {

    public final Socket conn;
    public final BlockingQueue<ServerPayload> outQueue = new LinkedBlockingQueue<>();
    public final ObjectOutputStream objectOut;


    public ClientHandler(Socket conn) throws IOException {
        this.conn = conn;
        this.objectOut = new ObjectOutputStream(new BufferedOutputStream(conn.getOutputStream()));
    }


    public void sendPayload(ServerPayload serverPayload) {
        outQueue.add(serverPayload);
    }


    @Override
    public void run() {
        while (true) {
            try {
                ServerPayload outServerPayload = outQueue.take();
                objectOut.writeObject(outServerPayload);
                objectOut.flush();
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                ServerController.handleClientErrors(this, NetworkError.CLIENT_THREAD_INTERRUPTED);
            }
            catch (IOException e) {
                ServerController.handleClientErrors(this, NetworkError.CLIENT_DISCONNECTED);
            }

        }
    }
}
