import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class SkipBo {

    // constants based on skip-bo rules
    private static final int INITIAL_CORRECT_DRAW_PILE_SIZE = 162;
    private static final int MAX_PLAYERS = 6;
    private static final int MIN_PLAYERS = 2;
    private static final int MAX_DRAW = 5;
    private static final int BUILDING_PILES_COUNT = 4;
    private static final int DISCARD_PILES_COUNT = 4;
    private static final int WINNING_BONUS = 25;
    private static final int SKIP_BO_VALUE = 0;
    private static final int LOWEST_CARD_VALUE = 1;

//    normal game
    private static final int HIGHEST_CARD_VALUE = 12;
    private static final int COMPLETE_BUILDING_PILE_SIZE = HIGHEST_CARD_VALUE - LOWEST_CARD_VALUE +1;
    private static final int NUMBER_OF_SKIP_BOS = 18;
    private static final int NUMBER_OF_SETS = 12;
    private static final int CARDS_DEALT_LESS_PLAYERS = 30;
    private static final int CARDS_DEALT_MORE_PLAYERS = 20;


//    //easy-dev mode
//    static final int highestCardValue = 2;
//    static final int completeBuildingPileSize = 2;
//    static final int numberOfSkipBos = 10;
//    static final int numberOfSets = 30;
//    static final int cardsDealtLessPlayers = 2;
//    static final int cardsDealtMorePlayers = 20;


    //setup constants
    private final int noOfCardsDealt;
    private final List<skipBoObserver> listeners;

    public final int numOfPlayers;
    public final int startingPlayerIndex;

    public final List<Player> playerList;

    public final int gameSerial;


    //mutatable game info for observers

    //secret
    public List<Integer> drawPile;
    public List<List<Integer>> stockPiles;
    public List<List<Integer>> playerHands;

    //common game info
    public List<List<List<Integer>>> discardPiles;
    public List<List<Integer>> buildingPiles;
    public List<Integer> playersVisibleStockPileCards;


    //player turn info
    public List<Integer> currentPlayerHand;


    //internal but helpful for observers
    public int currentPlayerIndex;
    public List<List<Integer>> currentPlayerDiscard;
    public List<Integer> currentPlayerStockPile;

    public int winningPlayerIndex = -1;
    public int winningScore = WINNING_BONUS;



    public SkipBo(List<Player> playerList, List<skipBoObserver> listeners, int gameSerial) {

        this.listeners = listeners;
        this.gameSerial = gameSerial;
        this.numOfPlayers = playerList.size();
        this.playerList = playerList;


        if (!(numOfPlayers <= MAX_PLAYERS & numOfPlayers >= MIN_PLAYERS)) {
            throw new IllegalStateException(String.format("Number of players is %d instead of [%d, %d]", numOfPlayers, MIN_PLAYERS, MAX_PLAYERS));
        }


        //setup of fixed values
        this.startingPlayerIndex = ThreadLocalRandom.current().nextInt(numOfPlayers);
        if (numOfPlayers <= 4) {
            noOfCardsDealt = CARDS_DEALT_LESS_PLAYERS;
        }else{
            noOfCardsDealt = CARDS_DEALT_MORE_PLAYERS;
        }

        setUpGame();
    }

    private void updateObservers(GameEvent gameEvent) {
        for (skipBoObserver listener : listeners) {
            listener.onEvent(this, gameEvent);
        }
    }


    private void setUpGame() {

        drawPile  = new ArrayList<>();
        stockPiles = new ArrayList<>();
        playerHands = new ArrayList<>();
        discardPiles = new ArrayList<>();
        buildingPiles = new ArrayList<>();
        playersVisibleStockPileCards = new ArrayList<>();


        //initialise drawPile
        for (int sets = 0; sets < NUMBER_OF_SETS; sets++) {
            for (int cardNumber = LOWEST_CARD_VALUE; cardNumber < HIGHEST_CARD_VALUE + 1; cardNumber++) {
                drawPile.add(cardNumber);
            }
        }
        for (int skipBo = 0; skipBo < NUMBER_OF_SKIP_BOS; skipBo++) {
            drawPile.add(SKIP_BO_VALUE);

        }

        if (drawPile.size() != INITIAL_CORRECT_DRAW_PILE_SIZE) {
            throw new IllegalStateException(String.format("Draw pile size is %d instead of %d", drawPile.size(), INITIAL_CORRECT_DRAW_PILE_SIZE));
        }

        Collections.shuffle(drawPile);


        //set up buildingPiles

        for (int buildingPile = 0; buildingPile < BUILDING_PILES_COUNT; buildingPile++) {
            buildingPiles.add(new ArrayList<Integer>());
        }

        //set up player piles
        for (int player = 0; player < numOfPlayers; player++) {
            stockPiles.add(new ArrayList<Integer>());
            playerHands.add(new ArrayList<Integer>());
            discardPiles.add(new ArrayList<List<Integer>>());
            for (int discardPile = 0; discardPile < DISCARD_PILES_COUNT; discardPile++) {
                discardPiles.get(player).add(new ArrayList<Integer>());
            }
        }

        //distribute cards to players
        for (int player = 0; player < numOfPlayers; player++) {

            //distribute stockpile
            for (int cardDealt = 0; cardDealt < noOfCardsDealt; cardDealt++) {
                stockPiles.get(player).add(drawPile.remove(0));
            }

            if (stockPiles.get(player).size() != noOfCardsDealt) {
                throw new IllegalStateException(String.format("Player %d's stockpile is size %d instead of %d", player, stockPiles.get(player).size(), noOfCardsDealt));
            }

            //initialise stockpile top cards
            playersVisibleStockPileCards.add(stockPiles.get(player).get(0));


            //distribute starting hand
            for (int draw = 0; draw < MAX_DRAW; draw++) {
                playerHands.get(player).add(drawPile.remove(0));
            }
            if (playerHands.get(player).size() != MAX_DRAW) {
                throw new IllegalStateException(String.format("Player %d's starting hand is size %d instead of %d", player, playerHands.get(player).size(), MAX_DRAW));
            }


        }


        if (playersVisibleStockPileCards.size() != numOfPlayers) {
            throw new IllegalStateException(String.format("playersVisibleStockPileCards.size() [%d] != numOfPlayers [%d]", playersVisibleStockPileCards.size(), numOfPlayers));
        }

        if (drawPile.size() != INITIAL_CORRECT_DRAW_PILE_SIZE - (noOfCardsDealt + MAX_DRAW)* numOfPlayers) {
            throw new IllegalStateException(String.format("Draw pile is size %d instead of %d", drawPile.size(), INITIAL_CORRECT_DRAW_PILE_SIZE - (noOfCardsDealt + MAX_DRAW)* numOfPlayers));
        }

        currentPlayerIndex = startingPlayerIndex;

        Scanner sc = new Scanner(System.in);

        final String discardCommand = "discard";
        final String playFromHandCommand = "play";
        final String playFromDiscardCommand = "playd";
        final String playFromStockPileCommand = "plays";
        final String menuCommand = "menu";

        String menu = String.format("""
                Available commands:
                - %s [card value in hand] [discard pile index]
                - %s [card value in hand] [building pile index]
                - %s [discard pile index] [building pile index]
                - %s [building pile index] (play stockpile's top card)
                - %s
                """, discardCommand, playFromHandCommand, playFromDiscardCommand, playFromStockPileCommand, menuCommand);

        mainGame:
        while (true) {

            //refreshes top cards before every turn
            for (int playerIndex = 0; playerIndex < numOfPlayers; playerIndex++) {
                playersVisibleStockPileCards.set(playerIndex, stockPiles.get(playerIndex).get(0));
            }


            //current player takes turn
            currentPlayerDiscard = discardPiles.get(currentPlayerIndex);
            currentPlayerHand = playerHands.get(currentPlayerIndex);
            currentPlayerStockPile = stockPiles.get(currentPlayerIndex);

            //refill hand

            refillHand(currentPlayerHand, drawPile);


            //menu printing
            System.out.println(menu);

            currentTurn:
            while (true) {

                //execute move
                try {
                    printGameState(currentPlayerIndex, stockPiles, discardPiles, buildingPiles, currentPlayerStockPile, currentPlayerHand, currentPlayerDiscard);
                    System.out.print("Enter command: ");
                    String rawInput = sc.nextLine().toLowerCase();
                    List<String> inputArr =  new ArrayList<>(Arrays.asList(rawInput.split(" ")));
                    String command = inputArr.get(0);
                    System.out.println();

                    switch (command) {
                        case discardCommand -> {
                            int valueToDiscard = Integer.parseInt(inputArr.get(1));
                            int discardPileIndex = Integer.parseInt(inputArr.get(2));


                            int indexOfDiscard = currentPlayerHand.indexOf(valueToDiscard); //finds index

                            if (indexOfDiscard == -1) {
                                System.out.println("Card value not found in hand. Try again");
                                continue;
                            }


                            int discardedCard = currentPlayerHand.remove(indexOfDiscard); //pops card


                            currentPlayerDiscard.get(discardPileIndex).add(discardedCard); //adds card to selected discardPile

                            break currentTurn;
                        }

                        case playFromHandCommand -> {

                            int valueToPlay = Integer.parseInt(inputArr.get(1));
                            int selectedBuildingPileIndex = Integer.parseInt(inputArr.get(2));

                            int indexToPlay = currentPlayerHand.indexOf(valueToPlay); //finds index

                            if (indexToPlay == -1) {
                                System.out.println("Card value not found in hand. Try again");
                                continue;
                            }

                            //checks rules

                            List<Integer> selectedBuildingPile = buildingPiles.get(selectedBuildingPileIndex);


                            if (cardPlayedIsInvalid(selectedBuildingPileIndex, selectedBuildingPile, valueToPlay)) continue;


                            //play actual card
                            int playedCard = currentPlayerHand.remove(indexToPlay);
                            selectedBuildingPile.add(playedCard);

                            System.out.println("Played " + playedCard + " into building pile " + selectedBuildingPileIndex);

                            //clears pile if full
                            if (selectedBuildingPile.size() == COMPLETE_BUILDING_PILE_SIZE) {
                                System.out.printf("\n* Building pile %d is now complete. Clearing.\n\n", selectedBuildingPileIndex);
                                selectedBuildingPile.clear();
                            }


                            //refill hand if played till empty
                            if (currentPlayerHand.isEmpty()) {
                                System.out.println("\n* Hand is empty. Refilling. \n");
                                refillHand(currentPlayerHand, drawPile);
                            }

                        }

                        case playFromDiscardCommand -> {

                            int selectedDiscardPileIndex = Integer.parseInt(inputArr.get(1));
                            int selectedBuildingPileIndex = Integer.parseInt(inputArr.get(2));

                            List<Integer> selectedBuildingPile = buildingPiles.get(selectedBuildingPileIndex);
                            List<Integer> selectedDiscardPile = currentPlayerDiscard.get(selectedDiscardPileIndex);

                            if (selectedDiscardPile.isEmpty()) {
                                System.out.printf("Discard pile %d is empty\n", selectedDiscardPileIndex);
                                continue;
                            }

                            int discardPileValue = selectedDiscardPile.get(0); //finds index

                            //checks rules for normal cards

                            if (cardPlayedIsInvalid(selectedBuildingPileIndex, selectedBuildingPile, discardPileValue))
                                continue;


                            //play actual card
                            int playedCard = selectedDiscardPile.remove(0);
                            selectedBuildingPile.add(playedCard);

                            System.out.println("Played " + playedCard + " into building pile " + selectedBuildingPileIndex);

                            //clears pile if full
                            if (selectedBuildingPile.size() == COMPLETE_BUILDING_PILE_SIZE) {
                                System.out.printf("\n* Building pile %d is now complete. Clearing.\n\n", selectedBuildingPileIndex);
                                selectedBuildingPile.clear();
                            }

                        }


                        case playFromStockPileCommand -> {

                            int selectedBuildingPileIndex = Integer.parseInt(inputArr.get(1));
                            List<Integer> selectedBuildingPile = buildingPiles.get(selectedBuildingPileIndex);


                            //checks rules for card to be played
                            if (cardPlayedIsInvalid(selectedBuildingPileIndex, selectedBuildingPile, currentPlayerStockPile.get(0)))
                                continue;


                            //play actual card
                            int playedCard = currentPlayerStockPile.remove(0);
                            selectedBuildingPile.add(playedCard);

                            System.out.println("Played " + playedCard + " into building pile " + selectedBuildingPileIndex);


                            //clears pile if full
                            if (selectedBuildingPile.size() == COMPLETE_BUILDING_PILE_SIZE) {
                                System.out.printf("\n* Building pile %d is now complete. Clearing.\n\n", selectedBuildingPileIndex);
                                selectedBuildingPile.clear();
                            }

                        }

                        case menuCommand -> {
                            System.out.println(menu);
                        }

                        default -> {
                            System.out.println("Unrecognised command");
                        }
                    }

                }
                catch (Exception e) {
//                    System.out.println("Invalid command");
//                    System.out.println(e.getMessage());
                    throw e;
                    //continue;
                }
                //win check
                for (int player = 0; player < numOfPlayers; player++) {
                    if (stockPiles.get(player).isEmpty()) {
                        winningPlayerIndex = player;
                        break mainGame;
                    }
                }

            }


            System.out.println();
            System.out.print("Turn ended for player " + currentPlayerIndex +". Press Enter to proceed: ");
            sc.nextLine();
            //next player
            currentPlayerIndex = (currentPlayerIndex + 1) % numOfPlayers;
            System.out.println();

        }

        System.out.println("Winning player is "+ winningPlayerIndex);


        for (int player = 0; player < numOfPlayers; player++) {
            if (player != winningPlayerIndex) {
                winningScore += stockPiles.get(player).size()*5;
            }
        }
        System.out.println("Winning score: " + winningScore);

    }


    public static void main(String[] args) {

    }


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

    private static boolean cardPlayedIsInvalid(int selectedBuildingPileIndex, List<Integer> selectedBuildingPile, int valueToPlay) {
        if (valueToPlay != SKIP_BO_VALUE) { //skip-bos can be played always, (assumes size is always valid)
            if (selectedBuildingPile.isEmpty()) {
                if (valueToPlay != 1) {
                    System.out.println("Starting card for blank building pile must be 1 or Skip-Bo");
                    return true;
                }
            }
            else {
                int buildingPileTopCardSupposedValue = getBuildingPileTopCardSupposedValue(selectedBuildingPile, selectedBuildingPileIndex);
                if (valueToPlay - buildingPileTopCardSupposedValue != 1) {
                    System.out.printf("Must play a %d for Building pile %d\n", buildingPileTopCardSupposedValue+1, selectedBuildingPileIndex);
                    return true;
                }
            }
        }
        return false;
    }

    private static void refillHand(List<Integer> currentPlayerHand, List<Integer> drawPile) {
        int missingCards = MAX_DRAW - currentPlayerHand.size();
        for (int missingCard = 0; missingCard < missingCards; missingCard++) {
            if (drawPile.isEmpty()) {
                System.out.println("\n* DRAW PILE IS EMPTY.\n");
                break;
            }
            else {
                currentPlayerHand.add(drawPile.remove(0));
            }
        }
    }

    private static int getBuildingPileTopCardSupposedValue(List<Integer> selectedBuildingPile, int buildingPileIndex) {
        int buildingPileTopCard = selectedBuildingPile.get(0);
        int buildingPileTopCardSupposedValue = -1;

        //deals with skip bos
        if (buildingPileTopCard == SKIP_BO_VALUE) {
            if (selectedBuildingPile.size() == 1) {
                buildingPileTopCardSupposedValue = LOWEST_CARD_VALUE;
            }
            else {
                buildingPileTopCardSupposedValue = selectedBuildingPile.get(buildingPileIndex +1) + 2;
            }
        }else {
            buildingPileTopCardSupposedValue = buildingPileTopCard;
        }
        return buildingPileTopCardSupposedValue;
    }
}
