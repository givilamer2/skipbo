package SkipBo.Common.ServerToClient;

import SkipBo.Common.GameEvent;
import SkipBo.Common.Player;

public record GameEventWrapper (GameEvent gameEvent, Player targetedPlayer) {


}
