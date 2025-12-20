import java.util.List;

public class GameCommand {
    public final List<Integer> arguments;
    public final PlayerCommand playerCommand;

    public GameCommand(PlayerCommand playerCommand, List<Integer> arguments) {
        if (playerCommand.noOfArgs != arguments.size()) {
            throw new IllegalArgumentException(String.format("Number of arguments (%d) does not match command %s's (%d)", playerCommand.noOfArgs, playerCommand, playerCommand.noOfArgs));
        }
        this.arguments = arguments;
        this.playerCommand = playerCommand;
    }
}
