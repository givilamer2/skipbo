package SkipBo.Common.InGame;

public enum PlayerMoveType {
    DISCARD ("discard", 2, false),
    PLAY_FROM_HAND ("play", 2, false),
    PLAY_FROM_DISCARD_PILE("playd", 2, false),
    PLAY_FROM_STOCK_PILE ("plays",1, false),
    PRINT_MENU ("menu", 0, true);

    public final int noOfArgs;
    public final String commandText;
    public final boolean localOnly;

    PlayerMoveType(String commandText, int noOfArgs, boolean localOnly){
        this.noOfArgs = noOfArgs;
        this.commandText = commandText;
        this.localOnly = localOnly;
    }

    @Override
    public String toString() {
        return commandText;
    }
    
    public static String getMenu() {
        return String.format("""
                Available commands:
                - %s [card value in hand] [discard pile index]
                - %s [card value in hand] [building pile index]
                - %s [discard pile index] [building pile index]
                - %s [building pile index] (play stockpile's top card)
                - %s
                """, DISCARD, PLAY_FROM_HAND, PLAY_FROM_DISCARD_PILE, PLAY_FROM_STOCK_PILE, PRINT_MENU);
    }


    public static void main(String[] args) {
        System.out.println(getMenu());
    }
}
