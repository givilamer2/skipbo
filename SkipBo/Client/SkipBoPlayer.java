package SkipBo.Client;

import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.GameEvent;

public interface SkipBoPlayer {
    Player getPlayer();

    void handleMessage(String message); //for chat

    void handleNetworkError(GameEvent networkError); //for displayPurposes

    void startPlayer();

    void handleNewGameEvent(GameEvent gameEvent);
}
