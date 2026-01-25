package SkipBo.Common.ClientToServer;

import SkipBo.Common.Enums.PlayerMoveType;
import SkipBo.Common.Utils;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;


public record PlayerMove(UUID PlayerID, PlayerMoveType playerMoveType, List arguments) implements Serializable {
    /**
     * Construct a PlayerMove, copying the argument list.
     *
     * @param PlayerID id of the player making the move
     * @param playerMoveType type of the player move
     * @param arguments arguments for the move
     * @requires PlayerID != null
     * @requires playerMoveType != null
     * @requires arguments != null
     * @ensures this.arguments != null
     */
    public PlayerMove(UUID PlayerID, PlayerMoveType playerMoveType, List arguments) {
        this.PlayerID = PlayerID;
        this.playerMoveType = playerMoveType;
        this.arguments = List.copyOf(arguments);
    }

    /**
     * Empty move args convenience constructor
     */
    public PlayerMove(UUID PlayerID, PlayerMoveType playerMoveType) {
        this(PlayerID, playerMoveType, List.of());
    }

    /**
     * Copy constructor for PlayerMove.
     *
     * @param playerMove the move to copy
     * @requires playerMove != null
     * @ensures \result != null
     */
    public PlayerMove(PlayerMove playerMove) {
        this(playerMove.PlayerID, playerMove.playerMoveType, List.copyOf(playerMove.arguments));
    }

    /**
     * Convert the move to a readable string.
     *
     * @return string representation of the move
     * @ensures \result != null
     */
    @Override
    public String toString() {
        return playerMoveType + Utils.delimiter + arguments;
    }
}
