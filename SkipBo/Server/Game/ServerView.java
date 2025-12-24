package SkipBo.Server.Game;

import SkipBo.Common.InGame.GameEvent;
import SkipBo.Common.SkipBoObserver;
import SkipBo.Server.GameEventWrapper;

import java.io.PrintStream;

public class ServerView implements SkipBoObserver {

    static final PrintStream out = System.out;

    @Override
    public void onEvent(SkipBo skipBo, GameEventWrapper gameEventWrapper) {
        var gameEvent = gameEventWrapper.gameEvent();
        var targetedPlayer = gameEventWrapper.targetedPlayer();
        var playerName = targetedPlayer.name;
        String text_output = switch (gameEvent) {
            case GameEvent.GAME_STARTED -> "Game has started with %d players:".formatted(skipBo.numOfPlayers);
            case GameEvent.TURN_ENDED -> "Turn has ended for Player %s".formatted(playerName);
            case GameEvent.TURN_STARTED -> "Turn has started for Player %s".formatted(playerName);
            case GameEvent.GAME_OVER ->  "GAME OVER\nCongratulations! Player %s has won with a winning score of %d!".formatted(playerName, skipBo.winningScore);
            default -> playerName + ": " + gameEvent.toString();
        };
        out.println(text_output);

    }
}
