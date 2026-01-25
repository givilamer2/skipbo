package SkipBo.Client.Player;

import SkipBo.Client.ClientController;
import SkipBo.Client.ClientModel;
import SkipBo.Client.Interfaces.ClientModelObserver;
import SkipBo.Common.ANSI;
import SkipBo.Common.Player;
import SkipBo.Common.Enums.GameEvent;
import SkipBo.Common.Enums.PlayerMoveType;
import SkipBo.Common.Utils;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.stream.Collectors;

public class PlayerView implements ClientModelObserver {

    private static final PrintStream out = System.out;
    private final ClientController clientController;
    private ClientModel m;

    /**
     * Create a PlayerView bound to the provided controller.
     * @param clientController controller used to query state/actions
     * @requires clientController != null
     */
    public PlayerView(ClientController clientController) {
        this.clientController = clientController;
    }

    public void printNewGameEvent(GameEvent gameEvent) {
        switch (gameEvent) {
            case LOBBY_JOINED -> {
                printMenu();
                printUserPrompt();
            }
            case GAME_STARTED -> {
                printGameStartAndPlayOrder();
                printGameStateNoMenu();
                printMenu();
            }
            case MOVE_MADE -> {
                printGameStateNoMenu();
            }
            case TURN_STARTED -> {
                if(m.currentPlayerIndex == m.yourPlayerIndex) {
                    printGameStateNoMenu();
                    printServerMessage("It is your turn, %s!".formatted(m.playerYou.getFormattedName()));
                    printUserPrompt();

                }
                else {
                    printServerMessage("It is Player %s's turn".formatted(m.playerNames.get(m.currentPlayerIndex)));

                }
            }
            case TURN_ENDED -> {
                printServerMessage("Turn has ended for Player %s".formatted(m.playerNames.get(m.currentPlayerIndex)));
            }

            case GAME_OVER -> {
                Player winningPlayer = m.playerInfoList.get(m.winningPlayerIndex);
                if (winningPlayer.equals(m.playerYou)) {
                    printServerMessage("GAME OVER\nCongratulations! You won with a winning score of %d!\n".formatted(m.scores));
                }
                else {
                    printServerMessage("GAME OVER\nCongratulations! Player %s has won with a winning score of %d!\n".formatted(winningPlayer.getFormattedName(), m.scores));

                }
            }
            default -> {
                GameEvent.Type eventType = gameEvent.getEventType();
                switch (eventType){
                    case INVALID_MOVE -> {
                        printErrorMessage("Server: "+ gameEventToText(gameEvent));
                        printUserPrompt();
                    }
                    case GAME_NOTIFICATION -> {
                        printServerMessage("\nServer: "+ gameEventToText(gameEvent));
                    }
                    case GAME_ENDING_ERROR -> {
                        printNetworkError(gameEvent);
                    }
                    case LOBBY -> {
                        printUserPrompt();
                    }
                    default -> throw new RuntimeException("Invalid event type passed");

                }
            }
        }


    }

    /**
     * Print a green informational message to the user.
     * @param formatted message text
     * @requires formatted != null
     */
    public void printServerMessage(String formatted) {
        out.println(ANSI.GREEN+formatted+ANSI.RESET);
    }

    /**
     * Print a yellow prompt/inline message to the user.
     * @param formatted message text
     * @requires formatted != null
     */
    public void printInputMessage(String formatted) {
        out.print(ANSI.YELLOW+formatted+ANSI.RESET);
    }

    /**
     * Print an error message in red.
     * @param formatted message text
     * @requires formatted != null
     */
    public void printErrorMessage(String formatted) {
        out.println(ANSI.RED+formatted+ANSI.RESET);
    }

    /**
     * Print informational player-scoped text.
     * @param formatted message
     * @requires formatted != null
     */
    public void printPlayerInfo(String formatted) {
        out.println(ANSI.BLUE+formatted+ANSI.RESET);
    }


    @Override
    public void onStateChanged(ClientModel clientModel){this.m = clientModel;}


    /**
     * Print a network error as a user-facing message.
     * @param gameEvent network game event
     * @requires gameEvent != null
     */
    public void printNetworkError(GameEvent gameEvent) {
        printErrorMessage("\nGame ending error has occurred: " + gameEventToText(gameEvent));
    }




    public void printMenu() {
        out.println(PlayerMoveType.getMenu(clientController.getCurrentScope()));
    }

    public void printGameStateNoMenu(){
        printPlayerStatesEndingWithYours();
        printBuildingPiles();
    }

    public void printUserPrompt() {
        printInputMessage("\nEnter move and arguments (e.g. discard 1%s2)\n>>>".formatted(Utils.delimiter));
    }


    private void printPlayerStatesEndingWithYours() {
        out.println("\nPlayers:");
        for (int i = 0; i < m.numOfPlayers; i++) {
            //this is so that the for loop will end with you
            int rotatedPLayerIndex = (i + m.yourPlayerIndex + 1)% m.numOfPlayers;
            printPlayerState(rotatedPLayerIndex);
        }
    }

    private void printPlayerState(int playerIndex) {
        out.println();
        var youIndicator = "";
        if (playerIndex == m.yourPlayerIndex) youIndicator = " (You)";

        var currentPlayerIndicator = "";
        if (playerIndex == m.currentPlayerIndex) {
            if (playerIndex == m.yourPlayerIndex) currentPlayerIndicator = "Your turn -> ";
            else currentPlayerIndicator = "Their turn ->";
        }
        printPlayerInfo("%sPlayer %s%s:\n".formatted(currentPlayerIndicator, m.playerNames.get(playerIndex), youIndicator));
        //print targetedPlayer discard piles
        var playerDiscardPile = m.playersDiscardPiles.get(playerIndex);
        for (int discardPileIndex = 0; discardPileIndex < playerDiscardPile.size(); discardPileIndex++) {
            var discardPile = playerDiscardPile.get(discardPileIndex);
            out.printf("Discard pile %d: %s \n", discardPileIndex, discardPile.reversed());
        }


        out.println("\nTop Card (%d remain): [%d]".formatted(m.remainingStockPileCards.get(playerIndex) ,m.playersVisibleStockPileCards.get(playerIndex)));
        //print your hand
        if (playerIndex == m.yourPlayerIndex){
            out.println("Your hand: "+ m.yourHand);
        }
    }

    private void printBuildingPiles() {
        out.println("Building Piles: ");
        for (int buildingPileIndex = 0; buildingPileIndex < m.buildingPiles.size(); buildingPileIndex++) {
            var buildingPile = m.buildingPiles.get(buildingPileIndex);
            out.printf("Building pile %d: %s\n", buildingPileIndex, buildingPile.reversed());
        }
    }

    private void printGameStartAndPlayOrder() {
        String gameStartMessage = "Game has started with %d players!\n".formatted(m.playerInfoList.size());
        Collections.rotate(new ArrayList<>(m.playerInfoList), -m.startingPlayerIndex);
        gameStartMessage += "Play order: %s\n".formatted(m.playerInfoList.stream().map(p-> p.getFormattedName()).collect(Collectors.joining(" -> ")));
        printServerMessage(gameStartMessage);
    }

    private static String gameEventToText(GameEvent gameEvent) {
        return gameEvent.toString().replace('_', ' ');
    }


    /**
     * Display a chat message to the user and reprint the prompt.
     * @param message chat text
     * @requires message != null
     */
    public void displayChatMessage(String message) {
        out.println("\n" + message);
        printUserPrompt();
    }
}
