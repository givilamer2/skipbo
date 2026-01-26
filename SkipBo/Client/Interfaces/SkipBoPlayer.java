package SkipBo.Client.Interfaces;

import SkipBo.Common.Player;
import SkipBo.Common.Enums.GameEvent;
import SkipBo.Common.protocol.Command;

public interface SkipBoPlayer {
    /**
     * Return the player associated with this SkipBoPlayer implementation.
     * @return player info
     * @ensures \result != null
     */
    Player getPlayer();

    /**
     * Handle a server message (chat or informational).
     * @param message message text
     * @requires message != null
     */
    void handleServerMessage(String message); //for chat

    /**
     * Handle shutdown notification caused by a network/game event.
     * @param networkError event causing shutdown
     * @requires networkError != null
     */
    void handleShutDown(GameEvent networkError); //for displayPurposes

    /**
     * Start the player input/AI loop.
     */
    void startPlayer();

    /**
     * Handle game events that are not ending the game.
     * @param gameEvent event to handle
     * @requires gameEvent != null
     */
    void handleNonEndingGameEvent(GameEvent gameEvent);

    /**
     * Handle chat text from other players.
     * @param message chat text
     * @requires message != null
     */
    void handleChatFromOthers(String message);

    /**
     * Handle chat text that originated from this player (echo).
     * @param message chat text
     * @requires message != null
     */
    void handleChatFromYou(String message);

    void handleServerCommand(Command command);
}
