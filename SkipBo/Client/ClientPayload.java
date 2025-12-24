package SkipBo.Client;

import SkipBo.Common.InGame.PlayerMove;

import java.io.Serializable;
import java.util.UUID;

public record ClientPayload(UUID gameID, PlayerMove playerMove, String message) implements Serializable {
}
