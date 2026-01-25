package SkipBo.Common.Enums;

import SkipBo.Common.ANSI;
import SkipBo.Common.Utils;
import SkipBo.Server.Skipbo;

public enum PlayerMoveType {
    PLAY_FROM_HAND ("play", "[card value in hand] [building pile index]",2),
    PLAY_FROM_STOCK_PILE ("plays","[building pile index] (play stockpile's top card)",1),
    PLAY_FROM_DISCARD_PILE("playd", "[discard pile index] [building pile index]",2),
    DISCARD ("discard", "[card value in hand] [discard pile index]" ,2),


    END_TURN("end", "ends current turn after discarding" ,0),
    TABLE("game", "(requests game state from server)", 0),




    HOST_GAME ("grab", "(grab players to start a game) [playerName 1] [playerName2] [playerName3]...", -1, String.class, Scope.LOBBY, false),

    CHAT ("chat", "[chat message]", -1, String.class, Scope.ALL, false), //-1 means infinite arguments allowed after command
    PRINT_MENU ("menu", "(print menu)", 0, String.class ,Scope.ALL, true),



    //new lobby system
    CREATE_LOBBY ("create", "[lobby name] (create a lobby to host game)", 1, String.class, Scope.LOBBY, false),
    JOIN_LOBBY ("join", "[lobby name] (join an existing lobby)", 1, String.class, Scope.LOBBY, false),
    START_LOBBY ("start", "[lobby name] start game within lobby (need min %d players)".formatted(Skipbo.MIN_PLAYERS), 1, String.class, Scope.LOBBY, false),
    INFO("info", "shows all lobbies and players", 0, String.class, Scope.LOBBY, false),



    //internal use only
    PLAYER_DISCONNECTED("", "internal move to kick skipbo out of waiting", 0, String.class ,Scope.INTERNAL, false),
    ;
    public final String commandText;
    public final String explanation;
    public final int noOfArgs;
    public final Class<?> argumentType;
    public final Scope scope;
    public final boolean is_client_side;

    public enum Scope {
        INTERNAL,
        IN_GAME,
        LOBBY,
        ALL,

    }


    public boolean isValidInThisScope(Scope scope) {
        return switch (this.scope) {
            case INTERNAL -> false;
            case IN_GAME, LOBBY -> this.scope == scope;
            case ALL -> true;
        };
    }

    public Scope getScope() {
        return scope;
    }

    PlayerMoveType(String commandText, String explanation, int noOfArgs, Class<?> argumentType, Scope scope, boolean is_client_side){
        this.explanation = explanation;
        this.noOfArgs = noOfArgs;
        this.commandText = commandText;
        this.scope = scope;
        this.argumentType = argumentType;
        this.is_client_side = is_client_side;
    }



    PlayerMoveType(String commandText, String explanation, int noOfArgs){
        this.commandText = commandText;
        this.explanation = explanation;
        this.noOfArgs = noOfArgs;
        this.argumentType = Integer.class;
        this.scope = Scope.IN_GAME;
        this.is_client_side = false;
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
    
    public static String getMenu(Scope scope) {
        StringBuilder stringBuilder = new StringBuilder("\nAvailable Commands (Args seperated by [%s]):".formatted(Utils.delimiter));
        for (PlayerMoveType playerMoveType : PlayerMoveType.values()) {
            if ( playerMoveType.isValidInThisScope(scope)) {
                stringBuilder.append("\n-> %s %s".formatted(ANSI.BLUE +playerMoveType.commandText + ANSI.RESET, playerMoveType.explanation));
            }
        }
        return stringBuilder.toString();
    }

    public boolean isClientSide() {
        return is_client_side;
    }

}
