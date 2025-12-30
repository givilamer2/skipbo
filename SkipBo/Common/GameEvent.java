package SkipBo.Common;

public enum GameEvent {
    //internal server-use only
    TURN_STARTED (Type.INTERNAL_SERVER_ONLY),
    MOVE_MADE (Type.INTERNAL_SERVER_ONLY),
    CLIENT_TERMINATED_BY_OTHERS (Type.INTERNAL_SERVER_ONLY),

    //server -> client codes below

    GAME_STARTED (Type.GAME_STATE_UPDATED),
    OPPONENT_MOVED (Type.GAME_STATE_UPDATED),
    YOU_MOVED (Type.GAME_STATE_UPDATED),
    GAME_OVER(Type.GAME_STATE_UPDATED),
    YOUR_TURN (Type.GAME_STATE_UPDATED),

    //notification purposes only
    TURN_ENDED,
    OPPONENT_TURN,
    BUILDING_PILE_COMPLETED,
    REFILLING_HAND,
    DRAW_PILE_EMPTY,

    CHAT_FROM_OTHERS,
    CHAT_FROM_YOU,

    //invalid moves
    INDEX_OUT_OF_BOUNDS(Type.INVALID_MOVE),
    DISCARD_PILE_IS_EMPTY(Type.INVALID_MOVE),
    INVALID_STARTING_CARD_FOR_BUILDING_PILE(Type.INVALID_MOVE),
    INVALID_CARD_FOR_BUILDING_PILE(Type.INVALID_MOVE),
    NOT_YOUR_TURN(Type.INVALID_MOVE),
    CARD_VALUE_NOT_FOUND(Type.INVALID_MOVE),

    //game ending errors
    CLIENT_DISCONNECTED(Type.GAME_ENDING_EVENT),
    SERVER_DISCONNECTED(Type.GAME_ENDING_EVENT),
    HANDSHAKE_FAILED(Type.GAME_ENDING_EVENT),
    UNEXPECTED_PAYLOAD(Type.GAME_ENDING_EVENT),
    EMPTY_DRAWPILE_AND_HAND_BOT_TRIGGERED_GAME_OVER(Type.GAME_ENDING_EVENT),
    SERVER_INTERNAL_ERROR(Type.GAME_ENDING_EVENT);




    GameEvent(Type type) {
        this.type = type;
    }

    GameEvent() {
        this(Type.GAME_NOTIFICATION);
    }


    public enum Type {
        INTERNAL_SERVER_ONLY,
        GAME_STATE_UPDATED,
        INVALID_MOVE,
        GAME_NOTIFICATION,
        GAME_ENDING_EVENT,
    }

    private final Type type;


    public Type getEventType() {
        return type;
    }
}