package SkipBo.Server.Game;

import SkipBo.Common.InGame.GameEvent;
import SkipBo.Common.SkipBoObserver;

import java.io.PrintStream;

public class ServerView implements SkipBoObserver {

    static final PrintStream out = System.out;

    @Override
    public void onEvent(SkipBo skipBo, GameEvent gameEvent) {
        String text_output = switch (gameEvent) {
            case GameEvent.GAME_STARTED -> "Game has started with %d players".formatted(skipBo.numOfPlayers);
            case GameEvent.TURN_ENDED -> "Turn has ended for player %d".formatted(skipBo.currentPlayerIndex);
            case GameEvent.TURN_STARTED -> "Turn has started for player %d".formatted(skipBo.currentPlayerIndex);
            case GameEvent.GAME_OVER ->  "GAME OVER\nCongratulations! SkipBo.Common.Player %d has won with a winning score of %d!\n".formatted(skipBo.currentPlayerIndex, skipBo.winningScore);
            default -> throw new IllegalStateException("Unexpected value: " + gameEvent);
        };
        out.println("\n"+text_output);

    }
}
