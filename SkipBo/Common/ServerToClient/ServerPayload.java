package SkipBo.Common.ServerToClient;

import java.io.Serializable;

public record ServerPayload(GameEvent gameEvent, String message, PlayerTurnInfo playerTurnInfo) implements Serializable {

}
