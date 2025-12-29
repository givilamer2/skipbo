package SkipBo.Common.ClientToServer;

public enum PlayerMoveType {
    DISCARD ("discard", "[card value in hand] [discard pile index]" ,2, false),
    PLAY_FROM_HAND ("play", "[card value in hand] [building pile index]",2, false),
    PLAY_FROM_DISCARD_PILE("playd", "[discard pile index] [building pile index]",2, false),
    PLAY_FROM_STOCK_PILE ("plays","[building pile index] (play stockpile's top card)",1, false),
    PRINT_MENU ("menu", "(print menu only)", 0, true),
    PRINT_GAME ("game", "(print everything)", 0, true);

    public final String explanation;
    public final int noOfArgs;
    public final String commandText;
    public final boolean localOnly;




    PlayerMoveType(String commandText, String explanation, int noOfArgs, boolean localOnly){
        this.explanation = explanation;
        this.noOfArgs = noOfArgs;
        this.commandText = commandText;
        this.localOnly = localOnly;
    }

    public static PlayerMoveType toMove(String move) throws IllegalArgumentException{
        for (PlayerMoveType playerMoveType : PlayerMoveType.values()) {
            if (move.equals(playerMoveType.toString())) return playerMoveType;
        }
        throw new IllegalArgumentException();
    }

    @Override
    public String toString() {
        return commandText;
    }
    
    public static String getMenu() {
        StringBuilder stringBuilder = new StringBuilder("\nAvailable Moves:\n");
        for (PlayerMoveType playerMoveType : PlayerMoveType.values()) {
            stringBuilder.append("-> %s %s\n".formatted(playerMoveType.commandText, playerMoveType.explanation));
        }
        return stringBuilder.toString();
    }

    public boolean isLocalOnly() {
        return localOnly;
    }
    public static void main(String[] args) {
        System.out.println(getMenu());
    }
}
