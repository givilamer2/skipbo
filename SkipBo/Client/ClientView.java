package SkipBo.Client;

import SkipBo.Common.ServerToClient.GameEvent;
import SkipBo.Common.ClientToServer.PlayerMoveType;
import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.PlayerTurnInfo;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ClientView {

    private static final PrintStream out = System.out;

    private ClientModel clientModel;

    private Player playerYou;
    private PlayerTurnInfo playerTurnInfo;

    private List<Integer> yourHand;
    private List<Integer> playersVisibleStockPileCards;
    private List<List<Integer>> buildingPiles;
    private List<List<List<Integer>>> playersDiscardPiles;
    private List<Player> playerList;

    private int numOfPlayers;
    private int startingPlayerIndex;
    private int currentPlayerIndex;
    private int yourPlayerIndex;
    private List<String> playerNames;




    private void refreshDataFromModel (){
        playerYou = clientModel.playerYou;
        yourPlayerIndex = clientModel.yourPlayerIndex;
        playerTurnInfo = clientModel.playerTurnInfo;

        //extracting info from playerTurnInfo
        yourHand = playerTurnInfo.playerHand;
        playersVisibleStockPileCards  = playerTurnInfo.playersVisibleStockPileCards;
        buildingPiles  = playerTurnInfo.buildingPiles;
        playersDiscardPiles  = playerTurnInfo.discardPiles;
        playerList  = playerTurnInfo.playerList;
        startingPlayerIndex  = playerTurnInfo.startingPlayerIndex;
        currentPlayerIndex  = playerTurnInfo.currentPlayerIndex;
        numOfPlayers = playerList.size();
        playerNames = new ArrayList<>();
        for (int playerIndex = 0; playerIndex < playerList.size(); playerIndex++) {
            Player player = playerList.get(playerIndex);
            if (player.playerID.equals(playerYou.playerID)) yourPlayerIndex = playerIndex;
            playerNames.add(player.name);

        }
    }


    public void setClientModel(ClientModel clientModel) {
        this.clientModel = clientModel;
    }


    public void println(String message) {
        out.println(message);
    }

    public void handleInvalidMove(GameEvent gameEvent) {
        if (gameEvent.getEventType() != GameEvent.Type.INVALID_MOVE){
            throw new RuntimeException("Invalid event type passed");
        }
        out.printf("Invalid move: %s\n", eventToText(gameEvent));
        printUserPrompt();
    }

    private static String eventToText(GameEvent gameEvent) {
        return gameEvent.toString().replace('_', ' ');
    }

    public void handleNewState(GameEvent gameEvent) {

        if (gameEvent.getEventType() != GameEvent.Type.GAME_STATE_UPDATED){
            throw new RuntimeException("Invalid event type passed");
        }
        refreshDataFromModel();

        switch (gameEvent) {
            case GAME_STARTED -> {
                printGameStartAndPlayOrder();
                printGameState();
            }
            case OPPONENT_MOVED -> {
                int opponentIndex = currentPlayerIndex;
                out.println("Player %s made a move".formatted(playerNames.get(opponentIndex)));
                printBuildingPiles();
                printPlayerState(opponentIndex);
            }
            case YOU_MOVED -> {
                out.println("\nYou made a move\n");
                printGameState();
                printUserPrompt();
            }
            case YOUR_TURN -> {
                printUserPrompt();
            }

        }
    }

    public void printPlayerStatesEndingWithYours() {
        out.println("\nPlayers:");
        for (int i = 0; i < numOfPlayers; i++) {
            //this is so that the for loop will end with you 
            int rotatedPLayerIndex = (i + clientModel.yourPlayerIndex + 1)% numOfPlayers;
            printPlayerState(rotatedPLayerIndex);
        }
    }

    public void printPlayerState(int playerIndex) {
        out.println();
        var youIndicator = "";
        if (playerIndex == clientModel.yourPlayerIndex) youIndicator = " (You)";

        var currentPlayerIndicator = "";
        if (playerIndex == currentPlayerIndex) {
            if (playerIndex == yourPlayerIndex) currentPlayerIndicator = "Your turn -> ";
            else currentPlayerIndicator = "Their turn ->";
        }
        out.println("%sPlayer %s%s:\n".formatted(currentPlayerIndicator, playerNames.get(playerIndex), youIndicator));
        //print targetedPlayer discard piles
        var playerDiscardPile = playersDiscardPiles.get(playerIndex);
        for (int discardPileIndex = 0; discardPileIndex < playerDiscardPile.size(); discardPileIndex++) {
            var discardPile = playerDiscardPile.get(discardPileIndex);
            out.printf("Discard pile %d (Top to bottom):%s \n", discardPileIndex, discardPile);
        }


        out.println("\nTop Card: [%d]".formatted(playersVisibleStockPileCards.get(playerIndex)));
        //print your hand
        if (playerIndex == clientModel.yourPlayerIndex){
            out.println("Your hand: "+ yourHand);
        }
    }


    public void printBuildingPiles() {
        out.println("Building Piles: ");
        for (int buildingPileIndex = 0; buildingPileIndex < buildingPiles.size(); buildingPileIndex++) {
            var buildingPile = buildingPiles.get(buildingPileIndex);
            out.printf("Building pile %d: %s\n", buildingPileIndex, buildingPile);
        }
    }

    public void printGameStartAndPlayOrder() {
        String gameStartMessage = "Game has started with %d players!\n".formatted(playerList.size());
        Collections.rotate(new ArrayList<>(playerList), -startingPlayerIndex);
        gameStartMessage += "Play order: %s\n".formatted(playerList.stream().map(p->p.name).collect(Collectors.joining(" -> ")));
        out.println(gameStartMessage);
    }

    public void printMoveMenu() {
        out.print(PlayerMoveType.getMenu());
    }

    public void print(String s) {
        out.print(s);
    }

    public void printGameState(){
        printPlayerStatesEndingWithYours();
        printBuildingPiles();
    }


    public void printUserPrompt() {
        out.print("\nEnter move and arguments (e.g. discard 1 2)\n>>>");
    }

    public void handleServerNotification(GameEvent gameEvent) {
        out.println("\nServer: "+ eventToText(gameEvent));
    }
}
