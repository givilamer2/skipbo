import java.util.ArrayList;
import java.util.List;

public class GameCommand {
    public final List<Integer> arguments;
    public final PlayerCommand playerCommand;

    public GameCommand(PlayerCommand playerCommand) {
        if (playerCommand.noOfArgs != 0) {
            throw new IllegalArgumentException("Number of arguments needed isn't 0 for "+ playerCommand);
        }
        this.arguments = null;
        this.playerCommand = playerCommand;

    }


    public GameCommand(PlayerCommand playerCommand, List<Integer> arguments) {
        if (playerCommand.noOfArgs != arguments.size()) {
            throw new IllegalArgumentException(String.format("Number of arguments (%d) does not match command %s's (%d)", playerCommand.noOfArgs, playerCommand, playerCommand.noOfArgs));
        }
        this.arguments = arguments;
        this.playerCommand = playerCommand;
    }


    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("GameCommand{");
        sb.append("arguments=").append(arguments);
        sb.append(", playerCommand=").append(playerCommand);
        sb.append('}');
        return sb.toString();
    }

    public static void main(String[] args) {
        System.out.println(new GameCommand(PlayerCommand.DISCARD));
    }
}
