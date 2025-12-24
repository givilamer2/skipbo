package SkipBo.Common.ClientToServer;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;


public record PlayerMove(UUID PlayerID, PlayerMoveType playerMoveType, List<Integer> arguments) implements Serializable {

    /**
     * @requires number of args be validated before creation
     */
    public PlayerMove {
        if (playerMoveType.noOfArgs != arguments.size()) {
            throw new IllegalArgumentException(String.format("Number of arguments (%d) does not match command %s's (%d)", playerMoveType.noOfArgs, playerMoveType, playerMoveType.noOfArgs));
        }

    }
}
