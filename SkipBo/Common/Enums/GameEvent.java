package SkipBo.Common.Enums;

public enum GameEvent {
    //internal server-use only

    MOVE_MADE (Type.INTERNAL_SERVER_ONLY),

    //server -> client codes below
    //initial connection
    HANDSHAKE_SUCCESS,


    //universal events
    CHAT_FROM_OTHERS,
    CHAT_FROM_YOU,

    //lobby only events
    LOBBY_INFO(Type.LOBBY),
    LOBBY_JOINED(Type.LOBBY),
    LOBBY_COMMAND_ERROR(Type.LOBBY),



    //in game only events


    GAME_STARTED (Type.GAME_STATE_UPDATED),
    TURN_STARTED (Type.GAME_STATE_UPDATED),



    HAND (Type.GAME_STATE_UPDATED),
    STOCK (Type.GAME_STATE_UPDATED),


    OPPONENT_MOVED (Type.GAME_STATE_UPDATED),
    YOU_MOVED (Type.GAME_STATE_UPDATED),
    ROUND_OVER(Type.GAME_STATE_UPDATED), //
    GAME_OVER(Type.GAME_STATE_UPDATED), //



    //notification purposes only
    YOUR_TURN,
    OPPONENT_TURN,
    TURN_ENDED,


    //invalid moves
    INDEX_OUT_OF_BOUNDS(Type.INVALID_MOVE),  //003
    CARD_VALUE_NOT_FOUND(Type.INVALID_MOVE), //003

    INVALID_PAYLOAD(Type.INVALID_MOVE), //204

    UNSUPPORTED_MOVE_TYPE(Type.INVALID_MOVE), //205

    CANNOT_END_TURN_WITHOUT_DISCARDING(Type.INVALID_MOVE), //206
    CANNOT_DISCARD_TWICE(Type.INVALID_MOVE), //206
    DISCARD_PILE_IS_EMPTY(Type.INVALID_MOVE), //206
    INVALID_CARD_FOR_BUILDING_PILE(Type.INVALID_MOVE), //206
    NOT_YOUR_TURN(Type.INVALID_MOVE), //206





    //game ending errors
    CLIENT_DISCONNECTED, //103




    SERVER_DISCONNECTED(Type.GAME_ENDING_ERROR),
    HANDSHAKE_FAILED(Type.GAME_ENDING_ERROR),

    DISCARD_BOT_GAME_OVER(Type.GAME_ENDING_ERROR),
    SERVER_INTERNAL_ERROR(Type.GAME_ENDING_ERROR),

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
        LOBBY,
    }

    private final Type type;


    public Type getEventType() {
        return type;
    }
}