package SkipBo.Common.ServerToClient;

public enum GameEvent {
    //internal server-use only
    TURN_STARTED (Type.INTERNAL_SERVER_ONLY),
    MOVE_MADE (Type.INTERNAL_SERVER_ONLY),
    CLIENT_TERMINATED_BY_OTHERS (Type.INTERNAL_SERVER_ONLY),

    //server -> client codes below

    GAME_STARTED (Type.GAME_STATE_UPDATED),
    OPPONENT_MOVED (Type.GAME_STATE_UPDATED),
    YOU_MOVED (Type.GAME_STATE_UPDATED),
    GAME_OVER(Type.GAME_STATE_UPDATED) ,


    //notification purposes only
    TURN_ENDED,
    OPPONENT_TURN,
    YOUR_TURN,

    BUILDING_PILE_COMPLETED,
    REFILLING_HAND,
    DRAW_PILE_EMPTY,

    //invalid moves
    CARD_NOT_FOUND_IN_HAND (Type.INVALID_MOVE),
    DISCARD_PILE_IS_EMPTY(Type.INVALID_MOVE),
    INVALID_STARTING_CARD_FOR_BUILDING_PILE(Type.INVALID_MOVE),
    INVALID_CARD_FOR_BUILDING_PILE(Type.INVALID_MOVE),
    NOT_YOUR_TURN(Type.INVALID_MOVE),

    //errors
    CLIENT_DISCONNECTED(Type.GAME_ENDING_ERROR),
    SERVER_DISCONNECTED(Type.GAME_ENDING_ERROR),
    HANDSHAKE_FAILED(Type.GAME_ENDING_ERROR),
    UNEXPECTED_PAYLOAD(Type.GAME_ENDING_ERROR),

    ;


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
        GAME_ENDING_ERROR,
    }

    private final Type type;


    public Type getEventType() {
        return type;
    }
}