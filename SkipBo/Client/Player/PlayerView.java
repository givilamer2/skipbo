package SkipBo.Client.Player;

import SkipBo.Client.ClientModel;
import SkipBo.Client.ClientModelObserver;
import SkipBo.Common.ANSI;
import SkipBo.Common.Player;
import SkipBo.Common.GameEvent;
import SkipBo.Common.ClientToServer.PlayerMoveType;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.stream.Collectors;

public class PlayerView implements ClientModelObserver {

    private static final PrintStream out = System.out;
    private ClientModel m;

    public void printNewGameEvent(GameEvent gameEvent) {
        switch (gameEvent) {
            case GAME_STARTED -> {
                printGameStartAndPlayOrder();
                printGameStateNoMenu();
                printMenu();
            }
            case OPPONENT_MOVED -> {
                int opponentIndex = m.currentPlayerIndex;
                printServerMessage("Player %s made a move".formatted(m.playerNames.get(opponentIndex)));
                printGameStateNoMenu();
            }
            case YOU_MOVED -> {
                printServerMessage("\nYou made a move\n");
            }
            case YOUR_TURN -> {
                printGameStateNoMenu();
                printServerMessage("It is your turn, %s!".formatted(m.playerYou.name));
                printUserPrompt();
            }
            case OPPONENT_TURN -> {
                printServerMessage("It is Player %s's turn".formatted(m.playerNames.get(m.currentPlayerIndex)));
            }
            case TURN_ENDED -> {
                printServerMessage("Turn has ended for Player %s".formatted(m.playerNames.get(m.currentPlayerIndex)));
            }

            case GAME_OVER -> {
                Player winningPlayer = m.playerList.get(m.winningPlayerIndex);
                printServerMessage("GAME OVER\nCongratulations! Player %s has won with a winning score of %d!\n".formatted(winningPlayer.name, m.winningScore));
            }
            default -> {
                GameEvent.Type eventType = gameEvent.getEventType();
                switch (eventType){
                    case INVALID_MOVE -> {
                        printErrorMessage("Server: "+ gameEventToText(gameEvent));
                    }
                    case GAME_NOTIFICATION -> {
                        printServerMessage("\nServer: "+ gameEventToText(gameEvent));
                    }
                    case GAME_ENDING_EVENT -> {
                        printNetworkError(gameEvent);
                    }
                    default -> throw new RuntimeException("Invalid event type passed");

                }
            }
        }


    }

    public void printServerMessage(String formatted) {
        out.println(ANSI.GREEN+formatted+ANSI.RESET);
    }

    public void printInputMessage(String formatted) {
        out.print(ANSI.YELLOW+formatted+ANSI.RESET);
    }

    public void printErrorMessage(String formatted) {
        out.println(ANSI.RED+formatted+ANSI.RESET);
    }

    public void printPlayerInfo(String formatted) {
        out.println(ANSI.BLUE+formatted+ANSI.RESET);
    }


    @Override
    public void onStateChanged(ClientModel clientModel){this.m = clientModel;}


    public void printNetworkError(GameEvent gameEvent) {
        printErrorMessage("\nGame ending error has occurred: " + gameEventToText(gameEvent));
    }




    public void printMenu() {
        out.println(PlayerMoveType.getMenu());
    }


    public void printGameStateNoMenu(){
        printPlayerStatesEndingWithYours();
        printBuildingPiles();
    }

    public void printUserPrompt() {
        printInputMessage("\nEnter move and arguments (e.g. discard 1 2)\n>>>");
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
            out.printf("Discard pile %d (Top to bottom):%s \n", discardPileIndex, discardPile);
        }


        out.println("\nTop Card: [%d]".formatted(m.playersVisibleStockPileCards.get(playerIndex)));
        //print your hand
        if (playerIndex == m.yourPlayerIndex){
            out.println("Your hand: "+ m.yourHand);
        }
    }

    private void printBuildingPiles() {
        out.println("Building Piles: ");
        for (int buildingPileIndex = 0; buildingPileIndex < m.buildingPiles.size(); buildingPileIndex++) {
            var buildingPile = m.buildingPiles.get(buildingPileIndex);
            out.printf("Building pile %d: %s\n", buildingPileIndex, buildingPile);
        }
    }

    private void printGameStartAndPlayOrder() {
        String gameStartMessage = "Game has started with %d players!\n".formatted(m.playerList.size());
        Collections.rotate(new ArrayList<>(m.playerList), -m.startingPlayerIndex);
        gameStartMessage += "Play order: %s\n".formatted(m.playerList.stream().map(p->p.name).collect(Collectors.joining(" -> ")));
        printServerMessage(gameStartMessage);
    }

    private static String gameEventToText(GameEvent gameEvent) {
        return gameEvent.toString().replace('_', ' ');
    }


    public void displayChatMessage(String message) {
        out.println("\n" + message);
        printUserPrompt();
    }
}
