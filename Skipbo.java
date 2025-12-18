import java.util.*;

public class Skipbo {


    static final int initialCorrectDrawPileSize = 162;
    static final int maxPlayers = 6;
    static final int minPlayers = 2;
    static final int maxDraw = 5;
    static final int buildingPilesCount = 4;
    static final int discardPilesCount = 4;
    static final int winningBonus = 25;
    static final int skipBoValue = 0;
    static final int lowestCardValue = 1;

//    normal game
    static final int highestCardValue = 12;
    static final int completeBuildingPileSize = highestCardValue-lowestCardValue+1;
    static final int numberOfSkipBos = 18;
    static final int numberOfSets = 12;
    static final int cardsDealtLessPlayers = 30;
    static final int cardsDealtMorePlayers = 20;


//    //easy mode
//    static final int highestCardValue = 2;
//    static final int completeBuildingPileSize = 2;
//    static final int numberOfSkipBos = 10;
//    static final int numberOfSets = 30;
//    static final int cardsDealtLessPlayers = 2;
//    static final int cardsDealtMorePlayers = 20;



    public static void main(String[] args) {
        Random rand = new Random();

        //actual important game setup
        int numOfPLayers = 2;



        assert numOfPLayers <= maxPlayers & numOfPLayers >= minPlayers;

        int startingPlayer = rand.nextInt(numOfPLayers);
        System.out.println("Starting player is:"+ startingPlayer);
        System.out.println();



        List<Integer> drawPile = new ArrayList<>();


        //initialise draw

        for (int sets = 0; sets < numberOfSets; sets++) {
            for (int cardNumber = lowestCardValue; cardNumber < highestCardValue + 1; cardNumber++) {
                drawPile.add(cardNumber);
            }
        }
        for (int skipBo = 0; skipBo < numberOfSkipBos; skipBo++) {
            drawPile.add(skipBoValue);
            
        }
        System.out.println("Draw pile size is: " + drawPile.size());
        assert drawPile.size() == initialCorrectDrawPileSize;

        Collections.shuffle(drawPile);

        int noOfCardsDealt;
        if (numOfPLayers <= 4) {
            noOfCardsDealt = cardsDealtLessPlayers;
        }else{
            noOfCardsDealt = cardsDealtMorePlayers;
        }


        //game piles - fixed at size of 4
        List<List<Integer>> buildingPiles = new ArrayList<>();
        for (int buildingPile = 0; buildingPile < buildingPilesCount; buildingPile++) {
            buildingPiles.add(new ArrayList<Integer>());
        }

        //set up player piles
        List<List<Integer>> stockPiles = new ArrayList<>();
        List<List<Integer>> playerHands = new ArrayList<>();
        List<List<List<Integer>>> discardPiles = new ArrayList<>();

        for (int player = 0; player < numOfPLayers; player++) {
            stockPiles.add(new ArrayList<Integer>());
            playerHands.add(new ArrayList<Integer>());
            discardPiles.add(new ArrayList<List<Integer>>());
            for (int discardPile = 0; discardPile < discardPilesCount; discardPile++) {
                discardPiles.get(player).add(new ArrayList<Integer>());
            }
        }
        for (int player = 0; player < numOfPLayers; player++) {

            //distribute stockpile
            for (int cardDealt = 0; cardDealt < noOfCardsDealt; cardDealt++) {
                stockPiles.get(player).add(drawPile.remove(0));
            }
            assert stockPiles.get(player).size() == noOfCardsDealt;


            //distribute starting hand
            for (int draw = 0; draw < maxDraw; draw++) {
                playerHands.get(player).add(drawPile.remove(0));
            }
            assert playerHands.get(player).size() == maxDraw;


        }
        assert drawPile.size() == initialCorrectDrawPileSize - (noOfCardsDealt + maxDraw)*numOfPLayers;


        int winningPlayer = -1;
        int currentPlayer = startingPlayer;

        Scanner sc = new Scanner(System.in);
        String menu = """
                Available commands:
                - discard [card value in hand] [discard pile index]
                - play [card value in hand] [building pile index]
                - playd [discard pile index] [building pile index]
                - plays [building pile index] (play stockpile's top card)
                - menu
                """;

        mainGame:
        while (true) {
            //current player takes turn
            List<List<Integer>> currentPlayerDiscard = discardPiles.get(currentPlayer);
            List<Integer> currentPlayerHand = playerHands.get(currentPlayer);
            List<Integer> currentPlayerStockPile = stockPiles.get(currentPlayer);
            //refill hand

            refillHand(currentPlayerHand, drawPile);


            //menu printing
            System.out.println(menu);

            currentTurn:
            while (true) {

                //execute move
                try {
                    printGameState(currentPlayer, stockPiles, discardPiles, buildingPiles, currentPlayerStockPile, currentPlayerHand, currentPlayerDiscard);
                    System.out.print("Enter command: ");
                    String rawInput = sc.nextLine().toLowerCase();
                    List<String> inputArr =  new ArrayList<>(Arrays.asList(rawInput.split(" ")));
                    String command = inputArr.get(0);
                    System.out.println();
                    switch (command) {
                        case "discard" -> {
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

                        case "play" -> {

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
                            if (selectedBuildingPile.size() == completeBuildingPileSize) {
                                System.out.printf("\n* Building pile %d is now complete. Clearing.\n\n", selectedBuildingPileIndex);
                                selectedBuildingPile.clear();
                            }
                            
                            
                            //refill hand if played till empty
                            if (currentPlayerHand.isEmpty()) {
                                System.out.println("\n* Hand is empty. Refilling. \n");
                                refillHand(currentPlayerHand, drawPile);
                            }

                        }

                        case "playd" -> {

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
                            if (selectedBuildingPile.size() == completeBuildingPileSize) {
                                System.out.printf("\n* Building pile %d is now complete. Clearing.\n\n", selectedBuildingPileIndex);
                                selectedBuildingPile.clear();
                            }

                        }


                        case "plays" -> {

                            int selectedBuildingPileIndex = Integer.parseInt(inputArr.get(1));
                            List<Integer> selectedBuildingPile = buildingPiles.get(selectedBuildingPileIndex);

                            int stockPileTopCard = currentPlayerStockPile.get(0);
                            //checks rules for card to be played
                            if (cardPlayedIsInvalid(selectedBuildingPileIndex, selectedBuildingPile, stockPileTopCard))
                                continue;


                            //play actual card
                            int playedCard = currentPlayerStockPile.remove(0);
                            selectedBuildingPile.add(playedCard);

                            System.out.println("Played " + playedCard + " into building pile " + selectedBuildingPileIndex);

                            //clears pile if full
                            if (selectedBuildingPile.size() == completeBuildingPileSize) {
                                System.out.printf("\n* Building pile %d is now complete. Clearing.\n\n", selectedBuildingPileIndex);
                                selectedBuildingPile.clear();
                            }

                        }

                        case "menu" -> {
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
                for (int player = 0; player < numOfPLayers; player++) {
                    if (stockPiles.get(player).isEmpty()) {
                        winningPlayer = player;
                        break mainGame;
                    }
                }

            }


            System.out.println();
            System.out.print("Turn ended for player " + currentPlayer +". Press Enter to proceed: " );
            sc.nextLine();
            //next player
            currentPlayer = (currentPlayer + 1) % numOfPLayers;
            System.out.println();

        }

        System.out.println("Winning player is "+ winningPlayer);


        int winningScore = winningBonus;
        for (int player = 0; player < numOfPLayers; player++) {
            if (player != winningPlayer) {
                winningScore += stockPiles.get(player).size()*5;
            }
        }
        System.out.println("Winning score: " + winningScore);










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
        if (valueToPlay != skipBoValue) { //skip-bos can be played always, (assumes size is always valid)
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
        int missingCards = maxDraw- currentPlayerHand.size();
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
        if (buildingPileTopCard == skipBoValue) {
            if (selectedBuildingPile.size() == 1) {
                buildingPileTopCardSupposedValue = lowestCardValue;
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
