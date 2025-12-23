package SkipBo.Common;

import SkipBo.Common.InGame.GameEvent;
import SkipBo.Server.Game.SkipBo;

public interface SkipBoObserver {
    void onEvent(SkipBo skipBo, GameEvent gameEvent);
}
