package SkipBo.Server;

import SkipBo.Common.ServerToClient.GameEventWrapper;

public interface ServerModelObserver {
    void onEvent(SkipBoModel skipBoModel, GameEventWrapper gameEventWrapper);
}
