import java.io.Serializable;

public class ServerPayload implements Serializable {
    public final GameEvent gameEvent;
    public final String message;
    public final PlayerTurnInfo playerTurnInfo;

    public ServerPayload(GameEvent gameEvent, String message, PlayerTurnInfo playerTurnInfo) {
        this.gameEvent = gameEvent;
        this.message = message;
        this.playerTurnInfo = playerTurnInfo;
    }
}
