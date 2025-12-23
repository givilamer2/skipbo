import java.io.Serializable;
import java.util.List;
import java.util.UUID;

public class ClientPayload implements Serializable {
    public final UUID playerID;
    public final UUID gameID;
    public final PlayerMove playerMove;
    public final String message;

    public ClientPayload(UUID playerID, UUID gameID, PlayerMove playerMove, String message) {
        this.playerID = playerID;
        this.gameID = gameID;
        this.playerMove = playerMove;
        this.message = message;
    }
}
