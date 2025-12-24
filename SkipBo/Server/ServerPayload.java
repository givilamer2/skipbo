package SkipBo.Server;

import SkipBo.Common.InGame.GameEvent;
import SkipBo.Common.Protocol.PlayerTurnInfo;

import java.io.Serializable;

public record ServerPayload(GameEvent gameEvent, String message, PlayerTurnInfo playerTurnInfo) implements Serializable {

}
