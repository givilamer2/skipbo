package SkipBo.Common.ClientToServer;

import SkipBo.Common.PlayerMoveType;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;


public record PlayerMove(UUID PlayerID, PlayerMoveType playerMoveType, List<Integer> arguments) implements Serializable {
    public PlayerMove(UUID PlayerID, PlayerMoveType playerMoveType, List<Integer> arguments) {
        this.PlayerID = PlayerID;
        this.playerMoveType = playerMoveType;
        this.arguments = List.copyOf(arguments);
    }

    public PlayerMove(PlayerMove playerMove) {
        this(playerMove.PlayerID, playerMove.playerMoveType, List.copyOf(playerMove.arguments));
    }

    @Override
    public String toString() {
        return playerMoveType + " " +arguments;
    }
}
