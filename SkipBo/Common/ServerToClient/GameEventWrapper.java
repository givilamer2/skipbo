package SkipBo.Common.ServerToClient;

import SkipBo.Common.GameEvent;
import SkipBo.Common.Player_Info;

public record GameEventWrapper (GameEvent gameEvent, Player_Info playerInfo) {

    public GameEventWrapper(GameEvent gameEvent) {
        this(gameEvent, null);
    }
}
