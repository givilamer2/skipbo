package SkipBo.Common;

import SkipBo.Common.InGame.GameEvent;
import SkipBo.Server.Game.SkipBo;
import SkipBo.Server.GameEventWrapper;

public interface SkipBoObserver {
    void onEvent(SkipBo skipBo, GameEventWrapper gameEventWrapper);
}
