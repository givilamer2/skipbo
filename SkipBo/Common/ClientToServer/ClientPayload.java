package SkipBo.Common.ClientToServer;

import java.io.Serializable;
import java.util.UUID;

public record ClientPayload(UUID gameID, PlayerMove playerMove, String message) implements Serializable {

    /**
     * Create a client payload that wraps a player move and optional message.
     *
     * @param gameID the game id
     * @param playerMove the player's move
     * @param message optional message
     * @requires gameID != null
     * @requires playerMove != null
     * @ensures this.gameID == gameID
     */
    public ClientPayload(UUID gameID, PlayerMove playerMove, String message) {
        this.gameID = gameID;
        this.playerMove = new PlayerMove(playerMove);
        this.message = message;
    }
}
