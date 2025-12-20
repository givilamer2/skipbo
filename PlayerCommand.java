
public enum PlayerCommand {
    DISCARD ("discard", 2 ),
    PLAY_FROM_HAND ("play", 2),
    PLAY_FROM_DRAW_PILE ("playd", 2),
    PLAY_FROM_STOCK_PILE ("plays",1),
    PRINT_MENU ("menu", 0);

    public final int noOfArgs;
    public final String commandText;

    PlayerCommand(String commandText, int noOfArgs){
        this.noOfArgs = noOfArgs;
        this.commandText = commandText;
    }

    @Override
    public String toString() {
        return commandText;
    }
}
