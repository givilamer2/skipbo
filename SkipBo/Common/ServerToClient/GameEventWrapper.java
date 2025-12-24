package SkipBo.Common.ServerToClient;

import SkipBo.Common.Player;

public record GameEventWrapper (GameEvent gameEvent, Player targetedPlayer) {}
