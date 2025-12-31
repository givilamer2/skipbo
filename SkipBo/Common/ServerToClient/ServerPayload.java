package SkipBo.Common.ServerToClient;

import SkipBo.Common.GameEvent;

import java.io.Serializable;

public record ServerPayload(GameEvent gameEvent, String message, PlayerTurnInfo playerTurnInfo) implements Serializable {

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

    public ServerPayload(GameEvent gameEvent) {
        this(gameEvent, "", null);
    }
}
