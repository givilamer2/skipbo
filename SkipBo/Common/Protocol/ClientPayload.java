package SkipBo.Common.Protocol;

import SkipBo.Common.InGame.PlayerMove;

import java.io.Serializable;
import java.util.UUID;

public record ClientPayload(UUID playerID, UUID gameID, PlayerMove playerMove, String message) implements Serializable {
}
