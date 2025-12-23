import java.io.Serializable;
import java.util.List;

public class PlayerMove implements Serializable {

    public final PlayerMoveType playerMoveType;
    public final List<Integer> arguments;

    /**
     * @requires number of args be validated before creation
     */

    public PlayerMove(PlayerMoveType playerMoveType, List<Integer> arguments) {

        if (playerMoveType.noOfArgs != arguments.size()) {
            throw new IllegalArgumentException(String.format("Number of arguments (%d) does not match command %s's (%d)", playerMoveType.noOfArgs, playerMoveType, playerMoveType.noOfArgs));
        }

        this.arguments = arguments;
        this.playerMoveType = playerMoveType;
    }
}
