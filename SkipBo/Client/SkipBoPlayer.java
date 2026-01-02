package SkipBo.Client;

import SkipBo.Common.Player;
import SkipBo.Common.GameEvent;

public interface SkipBoPlayer {
    Player getPlayer();

    void handleServerMessage(String message); //for chat

    void handleShutDown(GameEvent networkError); //for displayPurposes

    void startPlayer();

    void handleNonEndingGameEvent(GameEvent gameEvent);

    void handleChatFromOthers(String message);

    void handleChatFromYou(String message);
}
