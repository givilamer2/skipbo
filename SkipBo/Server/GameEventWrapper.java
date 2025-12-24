package SkipBo.Server;

import SkipBo.Common.InGame.GameEvent;
import SkipBo.Common.Player;

public record GameEventWrapper (GameEvent gameEvent, Player targetedPlayer) {}
