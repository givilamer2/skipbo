package SkipBo.Common.ServerToClient;

import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.Enums.GameEvent;
import SkipBo.Common.Player;

/**
 * Wrapper for game events sent to clients. Carries optional player info and player move.
 */
public record GameEventWrapper (GameEvent gameEvent, Player troubleCausingPlayer, PlayerMove playerMove) {

    /**
     * Construct a wrapper with event and player info.
     * @param gameEvent the game event
     * @param playerInfo optional player info
     * @requires gameEvent != null
     */
    public GameEventWrapper(GameEvent gameEvent, Player playerInfo) {
        this(gameEvent, playerInfo, null);
    }

    /**
     * Construct a wrapper with event and player move.
     * @param gameEvent the game event
     * @param playerMove optional player move
     * @requires gameEvent != null
     */
    public GameEventWrapper(GameEvent gameEvent, PlayerMove playerMove) {
        this(gameEvent, null, playerMove);
    }

    /**
     * Construct a wrapper with only the event.
     * @param gameEvent the game event
     * @requires gameEvent != null
     */
    public GameEventWrapper(GameEvent gameEvent) {
        this(gameEvent, null, null);
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("GameEventWrapper{");
        sb.append("").append(gameEvent);
        if (troubleCausingPlayer != null) sb.append(", ").append(troubleCausingPlayer.getName());
        if (playerMove != null) sb.append(", ").append(playerMove);
        sb.append('}');
        return sb.toString();
    }
}
