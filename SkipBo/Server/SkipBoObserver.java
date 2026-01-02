package SkipBo.Server;

import SkipBo.Common.ServerToClient.GameEventWrapper;

public interface SkipBoObserver {
    void handleSkipBoEvent(SkipBo skipBo, GameEventWrapper gameEventWrapper);
}
