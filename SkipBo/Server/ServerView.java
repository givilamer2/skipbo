package SkipBo.Server;

import SkipBo.Common.ANSI;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.GameEvent;
import SkipBo.Common.Player_Info;
import SkipBo.Common.ServerToClient.GameEventWrapper;

import java.io.PrintStream;

public class ServerView implements ServerModelObserver {

    private static final PrintStream out = System.out;
    private final ServerGameController serverGameController;

    public ServerView(ServerGameController serverGameController) {
        this.serverGameController = serverGameController;
    }

    static String formatPlayerChatMessage(PlayerMove playerMove, Player_Info playerInfo) {
        String chat_message = String.join(" ", playerMove.arguments());
        return "(CHAT) %s: %s".formatted(playerInfo.name, chat_message);
    }

    public void printGameEndingEvent(GameEvent networkError) {
        printGameMessage(ANSI.RED +  networkError + ANSI.RESET + ". Game will now end for all players for "+ serverGameController.getGameID());
    }

    @Override
    public void onEvent(SkipBoModel skipBoModel, GameEventWrapper gameEventWrapper) {
        var gameEvent = gameEventWrapper.gameEvent();
        var targetedPlayer = gameEventWrapper.playerInfo();
        var playerName = targetedPlayer.name;
        String text_output = switch (gameEvent) {
            case GameEvent.GAME_STARTED -> {
                yield "Game has started with %d players: %s".formatted(skipBoModel.numOfPlayers, skipBoModel.playerInfoList);
            }
            case GameEvent.TURN_ENDED -> "Turn has ended for Player %s".formatted(playerName);
            case GameEvent.TURN_STARTED -> "Turn has started for Player %s".formatted(playerName);
            case GameEvent.GAME_OVER ->  "GAME OVER\nCongratulations! Player %s has won with a winning score of %d!".formatted(playerName, skipBoModel.winningScore);
            default -> playerName + ": " + gameEvent.toString();
        };
        printGameMessage(text_output);
    }


    public void printGameMessage(String msg){
        out.println("%sGame %.8s%s: %s".formatted(ANSI.GREEN, serverGameController.getGameID(), ANSI.RESET, msg));
    }

    public static void printLobbyMessage(String msg) {
        out.println("%sLobby Manager%s: %s".formatted(ANSI.BLUE, ANSI.RESET, msg));
    }
}
