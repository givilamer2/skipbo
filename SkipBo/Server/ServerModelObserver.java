package SkipBo.Server;

import SkipBo.Common.ServerToClient.GameEventWrapper;

public interface ServerModelObserver {
    void handleSkipBoEvent(SkipBo skipBo, GameEventWrapper gameEventWrapper);
}
