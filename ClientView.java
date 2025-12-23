import java.util.List;

public class ClientView implements SkipBoObserver {

    private static void printGameState(int currentPlayer, List<List<Integer>> stockPiles, List<List<List<Integer>>> discardPiles, List<List<Integer>> buildingPiles, List<Integer> currentPlayerStockPile, List<Integer> currentPlayerHand, List<List<Integer>> currentPlayerDiscard) {
        System.out.println("Current player is: " + currentPlayer);

        System.out.print("Player Stock Piles: " );
        stockPiles.forEach(inner -> System.out.print(inner.get(0) + " "));
        System.out.println();


        System.out.println("Player Discard Piles: " );
        discardPiles.forEach(System.out::println);
        System.out.println();

        System.out.println("Building Piles: " + buildingPiles);

        System.out.println();

        System.out.println("Your stockpile top card, size: "+ currentPlayerStockPile.get(0) + "," + currentPlayerStockPile.size());

        System.out.println("Your hand: "+ currentPlayerHand);

        System.out.println("Your discard pile: "+ currentPlayerDiscard);
    }


    @Override
    public void onEvent(SkipBo skipBo, GameEvent gameEvent) {

    }
}
