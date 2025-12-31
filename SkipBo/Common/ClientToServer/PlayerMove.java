package SkipBo.Common.ClientToServer;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;


public record PlayerMove(UUID PlayerID, PlayerMoveType playerMoveType, List arguments) implements Serializable {
    public PlayerMove(UUID PlayerID, PlayerMoveType playerMoveType, List arguments) {
        this.PlayerID = PlayerID;
        this.playerMoveType = playerMoveType;
        this.arguments = List.copyOf(arguments);
    }

    public PlayerMove(PlayerMove playerMove) {
        this(playerMove.PlayerID, playerMove.playerMoveType, List.copyOf(playerMove.arguments));
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("PlayerMove{");
        sb.append("PlayerID=").append(PlayerID);
        sb.append(", playerMoveType=").append(playerMoveType);
        sb.append(", arguments=").append(arguments);
        sb.append('}');
        return sb.toString();
    }
}
