package SkipBo.Common.ServerToClient;

import SkipBo.Common.Enums.GameEvent;
import SkipBo.Common.protocol.Command;
import SkipBo.Common.protocol.ProtocolTranslationLayer;
import SkipBo.Common.protocol.server.Hand;
import SkipBo.Common.protocol.server.Start;
import SkipBo.Common.protocol.server.Stock;
import SkipBo.Common.protocol.server.Turn;

import java.io.Serializable;

import static java.util.Arrays.stream;

public record ServerPayload(GameEvent gameEvent, String message,
                            PlayerTurnInfo playerTurnInfo) implements Serializable {

    /**
     * Create a ServerPayload with optional message and player turn info.
     *
     * @param gameEvent      the game event
     * @param message        optional message
     * @param playerTurnInfo optional player turn info
     * @requires gameEvent != null
     * @ensures this.gameEvent == gameEvent
     */
    public ServerPayload(GameEvent gameEvent, String message, PlayerTurnInfo playerTurnInfo) {
        this.gameEvent = gameEvent;
        this.message = message;

        if (playerTurnInfo != null) {
            this.playerTurnInfo = new PlayerTurnInfo(playerTurnInfo);
        }
        else {
            this.playerTurnInfo = null;
        }

    }


    /**
     * Create a payload without a message.
     *
     * @param gameEvent      the game event
     * @param playerTurnInfo optional player turn info
     * @requires gameEvent != null
     */
    public ServerPayload(GameEvent gameEvent, PlayerTurnInfo playerTurnInfo) {
        this(gameEvent, null, playerTurnInfo);
    }

    /**
     * Create a payload without player turn info.
     *
     * @param gameEvent the game event
     * @param message   optional message
     * @requires gameEvent != null
     */
    public ServerPayload(GameEvent gameEvent, String message) {
        this(gameEvent, message, null);
    }

    /**
     * Create a payload that only contains a game event.
     *
     * @param gameEvent the game event
     * @requires gameEvent != null
     */
    public ServerPayload(GameEvent gameEvent) {
        this(gameEvent, null, null);
    }


    public String toProtocol() {
        return ProtocolTranslationLayer.toProtocol(this);
    }
}
