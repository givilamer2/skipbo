package SkipBo.Client;

import SkipBo.Common.Player_Info;
import SkipBo.Common.ServerToClient.GameEvent;

public interface SkipBoPlayer {
    Player_Info getPlayer();

    void handleServerMessage(String message); //for chat

    void handleShutDown(GameEvent networkError); //for displayPurposes

    void startPlayer();

    void handleNonEndingGameEvent(GameEvent gameEvent);

    void handleChatFromOthers(String message);

    void handleChatFromYou(String message);
}
