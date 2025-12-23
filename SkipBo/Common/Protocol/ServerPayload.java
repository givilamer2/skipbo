package SkipBo.Common.Protocol;

import SkipBo.Common.InGame.GameEvent;

import java.io.Serializable;

public record ServerPayload(GameEvent gameEvent, String message, PlayerTurnInfo playerTurnInfo) implements Serializable {

}
