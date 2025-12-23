package SkipBo.Client;

import SkipBo.Common.InGame.GameEvent;
import SkipBo.Common.Player;
import SkipBo.Common.Protocol.PlayerTurnInfo;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ClientView {

    private static final PrintStream out = System.out;
    private static PlayerTurnInfo playerTurnInfo;


    public static void handleMessage(String message) {
        out.println(message);
    }

    public static void handleInvalidMove(GameEvent gameEvent) {
        if (gameEvent.getEventType() != GameEvent.Type.INVALID_MOVE){
            throw new RuntimeException("Invalid event type passed");
        }
        out.printf("Invalid move: %s\n", gameEvent.toString().replace('_', ' '));
    }

    public static void handleNewState(GameEvent gameEvent, PlayerTurnInfo newPlayerTurnInfo) {
        if (gameEvent.getEventType() != GameEvent.Type.GAME_STATE_UPDATED){
            throw new RuntimeException("Invalid event type passed");
        }

        playerTurnInfo = newPlayerTurnInfo;
        List<Integer> playerHand = playerTurnInfo.playerHand;
        List<Integer> playersVisibleStockPileCards  = playerTurnInfo.playersVisibleStockPileCards;
        List<List<Integer>> buildingPiles  = playerTurnInfo.buildingPiles;
        List<List<List<Integer>>> discardPiles  = playerTurnInfo.discardPiles;
        List<Player> playerList  = playerTurnInfo.playerList;
        int startingPlayerIndex  = playerTurnInfo.startingPlayerIndex;
        int currentPlayerIndex  = playerTurnInfo.currentPlayerIndex;

        int numOfPlayers = playerList.size();
        List<String> playerNames = new ArrayList<>();
        for (Player player : playerList) {
            playerNames.add(player.name);
        }


        switch (gameEvent) {
            case GAME_STARTED -> {
                String gameStartMessage = "Game has started with %d players!\n".formatted(playerList.size());
                Collections.rotate(new ArrayList<>(playerList), -startingPlayerIndex);
                gameStartMessage += "Play order: %s\n".formatted(playerList.stream().map(p->p.name).collect(Collectors.joining(" -> ")));
                out.println(gameStartMessage);

                StringBuilder playerTopCard_Display = new StringBuilder();
                StringBuilder playerDiscards_Display = new StringBuilder();
                StringBuilder yourHand_Display = new StringBuilder();
                StringBuilder buildingPile_Display = new StringBuilder();

                for (int i = 0; i < numOfPlayers; i++) {
                    var currentPlayerIndicator = "  ";
                    if (i == currentPlayerIndex) currentPlayerIndicator = "->";

                    var s = "%s Player %s: Top Card [%d]".formatted(currentPlayerIndicator, playerNames.get(i));

                    for (List<Integer> discardPile : discardPiles.get(i)) {


                    }


                    playerTopCard_Display.append("");

                }




            }
            case OPPONENT_MOVED -> {}
            case YOU_MOVED -> {}

        }
    }
}
