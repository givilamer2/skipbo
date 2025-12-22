import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ClientHandler implements Runnable {

    public final Socket conn;
    public final BlockingQueue<Payload> outQueue = new LinkedBlockingQueue<>();
    public final ObjectOutputStream objectOut;


    public ClientHandler(Socket conn) throws IOException {
        this.conn = conn;
        this.objectOut = new ObjectOutputStream(new BufferedOutputStream(conn.getOutputStream()));
    }


    public void sendPayload(Payload payload) {
        outQueue.add(payload);
    }


    @Override
    public void run() {
        while (true) {
            try {
                Payload outPayload = outQueue.take();
                objectOut.writeObject(outPayload);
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
