package SkipBo.Client;

import SkipBo.Common.Player;
import SkipBo.Common.GameEvent;

public interface SkipBoPlayer {
    Player getPlayer();

    void handleServerMessage(String message); //for chat

    void shutDown(GameEvent networkError); //for displayPurposes

    void startPlayer();

    void handleNewGameEvent(GameEvent gameEvent);
}
