package SkipBo.Common.ClientToServer;

import java.io.Serializable;
import java.util.UUID;

public record ClientPayload(UUID gameID, PlayerMove playerMove, String message) implements Serializable {

    public ClientPayload(UUID gameID, PlayerMove playerMove, String message) {
        this.gameID = gameID;
        this.playerMove = new PlayerMove(playerMove);
        this.message = message;
    }
}
