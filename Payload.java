import java.io.Serializable;

public class Payload implements Serializable {
    public final GameEvent gameEvent;
    public final String message;
    public final PlayerTurnInfo playerTurnInfo;
    public final NonPlayerTurnInfo nonPlayerTurnInfo;

    public Payload(GameEvent gameEvent, String message, PlayerTurnInfo playerTurnInfo, NonPlayerTurnInfo nonPlayerTurnInfo) {
        this.gameEvent = gameEvent;
        this.message = message;
        this.playerTurnInfo = playerTurnInfo;
        this.nonPlayerTurnInfo = nonPlayerTurnInfo;
    }
}
