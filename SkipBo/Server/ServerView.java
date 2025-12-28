package SkipBo.Server;

import SkipBo.Common.ServerToClient.GameEvent;
import SkipBo.Common.ServerToClient.GameEventWrapper;

import java.io.PrintStream;

public class ServerView implements ServerModelObserver {

    public static final String RESET  = "\u001B[0m";
    public static final String RED    = "\u001B[31m";
    public static final String GREEN  = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE   = "\u001B[34m";

    private static final PrintStream out = System.out;
    private final ServerGameController serverGameController;

    public ServerView(ServerGameController serverGameController) {
        this.serverGameController = serverGameController;
    }

    public void printGameEndingEvent(GameEvent networkError) {
        println(networkError + ". Game will now end for all players for "+ serverGameController.getGameID());
    }

    @Override
    public void onEvent(SkipBo skipBo, GameEventWrapper gameEventWrapper) {
        var gameEvent = gameEventWrapper.gameEvent();
        var targetedPlayer = gameEventWrapper.targetedPlayer();
        var playerName = targetedPlayer.name;
        String text_output = switch (gameEvent) {
            case GameEvent.GAME_STARTED -> {
                yield "Game has started with %d players: %s".formatted(skipBo.numOfPlayers, skipBo.playerList);
            }
            case GameEvent.TURN_ENDED -> "Turn has ended for Player %s".formatted(playerName);
            case GameEvent.TURN_STARTED -> "Turn has started for Player %s".formatted(playerName);
            case GameEvent.GAME_OVER ->  "GAME OVER\nCongratulations! Player %s has won with a winning score of %d!".formatted(playerName, skipBo.winningScore);
            default -> playerName + ": " + gameEvent.toString();
        };
        println(text_output);
    }


    private void println(String msg){
        out.println("%sGame %.8s%s: %s".formatted(GREEN, serverGameController.getGameID(), RESET, msg));
    }

    public static void printLobbyMessage(String msg) {
        out.println("%sLobby Manager%s: %s".formatted(RED, RESET, msg));
    }
}
