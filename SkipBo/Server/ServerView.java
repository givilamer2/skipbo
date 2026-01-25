package SkipBo.Server;

import SkipBo.Common.ANSI;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.Enums.GameEvent;
import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.GameEventWrapper;
import SkipBo.Common.Utils;
import SkipBo.Server.Interfaces.SkipBoObserver;

import java.io.PrintStream;
import java.util.UUID;

public class ServerView implements SkipBoObserver {

    private static final PrintStream out = System.out;
    private final ServerGameController serverGameController;

    /**
     * Create a view bound to the given game controller.
     *
     * @param serverGameController controller to query for game information
     * @requires serverGameController != null
     */
    public ServerView(ServerGameController serverGameController) {
        this.serverGameController = serverGameController;
    }

    /**
     * Format a chat message coming from a player move.
     *
     * @param playerMove the player move containing chat arguments
     * @param playerInfo the player who sent the chat
     * @return formatted chat string
     * @requires playerMove != null
     * @requires troubleCausingPlayer != null
     * @ensures \result != null
     */
    static String formatPlayerChatMessage(PlayerMove playerMove, Player playerInfo) {
        String chat_message = String.join(" ", playerMove.arguments());
        return "(CHAT) %s: %s".formatted(playerInfo.getFormattedName(), chat_message);
    }

    /**
     * Print a game-ending notification for the given error.
     *
     * @param networkError error to report
     * @requires networkError != null
     */
    public void printGameEndingEvent(Enum<?> networkError) {
        printGameMessage(ANSI.RED +  networkError + ANSI.RESET + ". Game will now end for all players in Game "+ Utils.formatUUID(serverGameController.getGameID()));
    }


    /**
     * @implSpec <b>@Ensures</b> game events are displayed properly
     */

    @Override
    public void handleSkipBoEvent(Skipbo skipBo, GameEventWrapper gameEventWrapper) {
        var gameEvent = gameEventWrapper.gameEvent();
        String playerName = "";
        if (gameEventWrapper.troubleCausingPlayer() != null) playerName = gameEventWrapper.troubleCausingPlayer().getFormattedName();

        String text_output = switch (gameEvent) {
            case GameEvent.GAME_STARTED -> {
                yield "Game has started with %d players: %s".formatted(skipBo.numOfPlayers, skipBo.playerList.stream()
                                                                                                             .map((p) -> p.getFormattedName())
                                                                                                             .toList());
            }
            case GameEvent.TURN_ENDED -> "Turn has ended for Player %s".formatted(playerName);
            case GameEvent.TURN_STARTED -> "Turn has started for Player %s".formatted(playerName);
            case GameEvent.GAME_OVER ->  "GAME OVER\nCongratulations! Player %s has won with a winning score of %d!".formatted(playerName, skipBo.winningScore);
            case GameEvent.MOVE_MADE -> {
                PlayerMove playerMove = gameEventWrapper.playerMove();
                UUID playerIDToFind = playerMove.PlayerID();
                String targetedPlayerName = Player.findPlayerFromID(skipBo.playerList, playerIDToFind).getFormattedName();
                yield "%s made a move: %s".formatted(targetedPlayerName, playerMove);
            }

            default -> playerName + ": " + gameEvent.toString();
        };
        printGameMessage(text_output);
    }


    /**
     * Print a game message for this game controller.
     *
     * @param msg message to display
     * @requires msg != null
     */
    public void printGameMessage(String msg){
        out.println("%sGame %s%s: %s".formatted(ANSI.GREEN,  Utils.formatUUID(serverGameController.getGameID()), ANSI.RESET, msg));
    }



    /**
     * Print a message for the lobby manager.
     *
     * @param msg message to display
     * @requires msg != null
     */
    public static void printLobbyMessage(String msg) {
        out.println("%sLobby Manager%s: %s".formatted(ANSI.BLUE, ANSI.RESET, msg));
    }
}
