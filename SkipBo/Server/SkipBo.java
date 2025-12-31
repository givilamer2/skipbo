package SkipBo.Server;

import SkipBo.Common.ServerToClient.GameEvent;
import SkipBo.Common.Player_Info;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.ClientToServer.PlayerMoveType;
import SkipBo.Common.ServerToClient.GameEventWrapper;
import SkipBo.Common.Utils;

import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadLocalRandom;


public class SkipBo {

    // constants based on skip-bo rules
    private static final int INITIAL_CORRECT_DRAW_PILE_SIZE = 162;
    public static final int MAX_PLAYERS = 6;
    public static final int MIN_PLAYERS = 2;
    private static final int MAX_DRAW = 5;
    private static final int BUILDING_PILES_COUNT = 4;
    private static final int DISCARD_PILES_COUNT = 4;
    private static final int WINNING_BONUS = 25;
    public static final int SKIP_BO_VALUE = 0;
    public static final int LOWEST_CARD_VALUE = 1;

////    normal game
//    private static final int HIGHEST_CARD_VALUE = 12;
//    private static final int COMPLETE_BUILDING_PILE_SIZE = HIGHEST_CARD_VALUE - LOWEST_CARD_VALUE +1;
//    private static final int NUMBER_OF_SKIP_BOS = 18;
//    private static final int NUMBER_OF_SETS = 12;
//    private static final int STOCKPILE_SIZE_LESS_PLAYERS = 30;
//    private static final int STOCKPILE_SIZE_MORE_PLAYERS = 20;

    //short easy game
    private static final int HIGHEST_CARD_VALUE = 6;
    private static final int COMPLETE_BUILDING_PILE_SIZE = HIGHEST_CARD_VALUE - LOWEST_CARD_VALUE +1;
    private static final int NUMBER_OF_SKIP_BOS = 18;
    private static final int NUMBER_OF_SETS = 12;
    private static final int STOCKPILE_SIZE_LESS_PLAYERS = 5;
    private static final int STOCKPILE_SIZE_MORE_PLAYERS = 20;




//    //easy-dev mode
//    private static final int HIGHEST_CARD_VALUE = 2;
//    private static final int COMPLETE_BUILDING_PILE_SIZE = 2;
//    private static final int NUMBER_OF_SKIP_BOS = 0;
//    private static final int NUMBER_OF_SETS = 30;
//    private static final int STOCKPILE_SIZE_LESS_PLAYERS = 3;
//    private static final int STOCKPILE_SIZE_MORE_PLAYERS = 6;


    //setup constants

    private final List<ServerModelObserver> observers = new ArrayList<>();

    public void addObserver(ServerModelObserver serverModelObserver){observers.add(serverModelObserver);}


    private final BlockingQueue<PlayerMove> incomingPlayerMoveQueue = new LinkedBlockingQueue<>();

    public void enqueuePlayerMove(PlayerMove playerMove) {
        incomingPlayerMoveQueue.add(playerMove);
    }


    public final UUID gameID;


    private final int noOfCardsDealt;
    public final int numOfPlayers;
    public final int startingPlayerIndex;
    public final List<Player_Info> playerInfoList;




    //mutatable game info for observers

    //secret
    public List<Integer> drawPile;
    public List<List<Integer>> stockPiles;
    public List<List<Integer>> playerHands;

    //common game info
    public List<List<List<Integer>>> discardPiles;
    public List<List<Integer>> buildingPiles;
    public List<Integer> playersVisibleStockPileCards;




    //internal but helpful for observers
    public int currentPlayerIndex;


    public int winningPlayerIndex = -1;
    public int winningScore = WINNING_BONUS;


    /**
     * @requires need to set observers manually afterwards
     */
    public SkipBo(List<Player_Info> playerInfoList) {
        //non-game stuff
        this.gameID = Utils.generateUUID(playerInfoList.toString());

        //game stuff
        this.numOfPlayers = playerInfoList.size();
        this.playerInfoList = playerInfoList;


        if (!(numOfPlayers <= MAX_PLAYERS & numOfPlayers >= MIN_PLAYERS)) {
            throw new IllegalStateException(String.format("Number of players is %d instead of [%d, %d]", numOfPlayers, MIN_PLAYERS, MAX_PLAYERS));
        }

        //setup of fixed values
        this.startingPlayerIndex = ThreadLocalRandom.current().nextInt(numOfPlayers);
        if (numOfPlayers <= 4) {
            noOfCardsDealt = STOCKPILE_SIZE_LESS_PLAYERS;
        }else{
            noOfCardsDealt = STOCKPILE_SIZE_MORE_PLAYERS;
        }
    }

    private void notifyObservers(GameEvent gameEvent, Player_Info playerInfo) {
        for (ServerModelObserver observer : observers) {
            observer.handleSkipBoEvent(this, new GameEventWrapper(gameEvent, playerInfo));
        }
    }

    private void notifyObservers(GameEvent gameEvent) {
        Player_Info currentPlayerInfo = playerInfoList.get(currentPlayerIndex);
        for (ServerModelObserver observer : observers) {
            observer.handleSkipBoEvent(this, new GameEventWrapper(gameEvent, currentPlayerInfo));
        }
    }


    public void startGame() {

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

        assert drawPile.size() == INITIAL_CORRECT_DRAW_PILE_SIZE;

        Collections.shuffle(drawPile);


        //set up buildingPiles

        for (int buildingPile = 0; buildingPile < BUILDING_PILES_COUNT; buildingPile++) {
            buildingPiles.add(new ArrayList<Integer>());
        }

        //set up targetedPlayer piles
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

        assert drawPile.size() == INITIAL_CORRECT_DRAW_PILE_SIZE - (noOfCardsDealt + MAX_DRAW)* numOfPlayers;

        currentPlayerIndex = startingPlayerIndex;


        notifyObservers(GameEvent.GAME_STARTED);

        mainGame:
        while (true) {
            //current targetedPlayer takes turn

            //for convenience
            List<List<Integer>> currentPlayerDiscard = discardPiles.get(currentPlayerIndex);
            List<Integer> currentPlayerHand = playerHands.get(currentPlayerIndex);
            List<Integer> currentPlayerStockPile = stockPiles.get(currentPlayerIndex);

            Player_Info currentPlayerInfo = playerInfoList.get(currentPlayerIndex);


            //refreshes top cards after every move

            //refill hand before the start of every turn
            boolean successfullyRefilledAtLeast1Card = refillHand(currentPlayerHand, drawPile);
            if (!successfullyRefilledAtLeast1Card) {
                notifyObservers(GameEvent.EMPTY_DRAWPILE_AND_HAND_BOT_TRIGGERED_GAME_OVER);
            }

            currentTurn:
            while (true) {
                refreshVisibleStockPileCards();
                notifyObservers(GameEvent.TURN_STARTED);
                //execute move
                try  {
                    PlayerMove playerMove = getPlayerMoveFromTheRightPlayer(currentPlayerInfo);
                    PlayerMoveType playerMoveType = playerMove.playerMoveType();
                    List<Integer> playerMoveArgList = playerMove.arguments();
                    switch (playerMoveType) {
                        case PlayerMoveType.PLAY_FROM_HAND -> {

                            int valueToPlayFromHand = playerMoveArgList.get(0);
                            int selectedBuildingPileIndex = playerMoveArgList.get(1);


                            if (cardNotIn(currentPlayerHand, valueToPlayFromHand)) continue;

                            if (indexIsOutOfBounds(selectedBuildingPileIndex, buildingPiles)) continue;

                            //checks rules
                            List<Integer> selectedBuildingPile = buildingPiles.get(selectedBuildingPileIndex);


                            if (cardToBePlayedIsInvalid(selectedBuildingPile, valueToPlayFromHand)) {continue;}


                            //play actual card
                            int playedCard = currentPlayerHand.remove(currentPlayerHand.indexOf(valueToPlayFromHand));
                            selectedBuildingPile.addFirst(playedCard);


                            //clears pile if full
                            clearBuildingPileIfFull(selectedBuildingPile);


                            //refill hand if played till empty
                            if (currentPlayerHand.isEmpty()) {
                                notifyObservers(GameEvent.REFILLING_HAND);

                                refillHand(currentPlayerHand, drawPile);
                            }

                        }

                        case PlayerMoveType.PLAY_FROM_DISCARD_PILE -> {

                            int selectedDiscardPileIndex = playerMoveArgList.get(0);
                            int selectedBuildingPileIndex = playerMoveArgList.get(1);

                            if (indexIsOutOfBounds(selectedDiscardPileIndex, currentPlayerDiscard)) continue;
                            if (indexIsOutOfBounds(selectedBuildingPileIndex, buildingPiles)) continue;



                            List<Integer> selectedBuildingPile = buildingPiles.get(selectedBuildingPileIndex);
                            List<Integer> selectedDiscardPile = currentPlayerDiscard.get(selectedDiscardPileIndex);

                            if (selectedDiscardPile.isEmpty()) {
                                notifyObservers(GameEvent.DISCARD_PILE_IS_EMPTY);
                                continue;
                            }

                            int discardPileValue = selectedDiscardPile.get(0); //finds index

                            //checks rules for normal cards

                            if (cardToBePlayedIsInvalid(selectedBuildingPile, discardPileValue))
                                continue;


                            //play actual card
                            int playedCard = selectedDiscardPile.remove(0);
                            selectedBuildingPile.addFirst(playedCard);


                            //clears pile if full
                            clearBuildingPileIfFull(selectedBuildingPile);

                        }


                        case PlayerMoveType.PLAY_FROM_STOCK_PILE -> {

                            int selectedBuildingPileIndex = playerMoveArgList.get(0);


                            if (indexIsOutOfBounds(selectedBuildingPileIndex, buildingPiles)) continue;


                            List<Integer> selectedBuildingPile = buildingPiles.get(selectedBuildingPileIndex);


                            //checks rules for card to be played
                            if (cardToBePlayedIsInvalid(selectedBuildingPile, currentPlayerStockPile.get(0)))
                                continue;


                            //play actual card
                            int playedCard = currentPlayerStockPile.remove(0);
                            selectedBuildingPile.addFirst(playedCard);


                            //clears pile if full
                            clearBuildingPileIfFull(selectedBuildingPile);

                        }

                        case PlayerMoveType.DISCARD -> {
                            int valueInHandToDiscard = playerMoveArgList.get(0);
                            int discardPileIndex = playerMoveArgList.get(1);

                            if (cardNotIn(currentPlayerHand, valueInHandToDiscard)) continue;

                            if (indexIsOutOfBounds(discardPileIndex, currentPlayerDiscard)) continue;

                            int discardedCard = currentPlayerHand.remove(currentPlayerHand.indexOf(valueInHandToDiscard)); //pops card


                            currentPlayerDiscard.get(discardPileIndex).addFirst(discardedCard); //adds card to selected discardPile

                            notifyObservers(GameEvent.MOVE_MADE);
                            break currentTurn;
                        }

                        default -> {
                            throw new RuntimeException("Unsupported command");
                        }
                    } //validates and process player move
                }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }


                notifyObservers(GameEvent.MOVE_MADE);


                //win check
                for (int player = 0; player < numOfPlayers; player++) {
                    if (stockPiles.get(player).isEmpty()) {
                        winningPlayerIndex = player;
                        break mainGame;
                    }
                }

            }

            notifyObservers(GameEvent.TURN_ENDED);

            //next targetedPlayer
            currentPlayerIndex = (currentPlayerIndex + 1) % numOfPlayers;

        }

        for (int player = 0; player < numOfPlayers; player++) {
            if (player != winningPlayerIndex) {
                winningScore += stockPiles.get(player).size()*5;
            }
        }

        notifyObservers(GameEvent.GAME_OVER);
    }

    private void refreshVisibleStockPileCards() {
        for (int playerIndex = 0; playerIndex < numOfPlayers; playerIndex++) {
            playersVisibleStockPileCards.set(playerIndex, stockPiles.get(playerIndex).get(0));
        }
    }

    private PlayerMove getPlayerMoveFromTheRightPlayer(Player_Info currentPlayerInfo) throws InterruptedException {
        PlayerMove playerMove;
        while (true) {
            playerMove =  incomingPlayerMoveQueue.take();
            UUID incomingPlayerID = playerMove.PlayerID();
            if (!incomingPlayerID.equals(currentPlayerInfo.playerID)) {
                for (Player_Info badPlayerInfo : playerInfoList) {
                    if (badPlayerInfo.playerID.equals(incomingPlayerID)){
                        notifyObservers(GameEvent.NOT_YOUR_TURN, badPlayerInfo);
                    }
                }
            }else {break;}
        }
        return playerMove;
    }

    private boolean cardNotIn(List<Integer> currentPlayerHand, int valueToPlayFromHand) {
        if (!currentPlayerHand.contains(valueToPlayFromHand)) {
            notifyObservers(GameEvent.CARD_VALUE_NOT_FOUND);
            return true;
        }
        return false;
    }

    private boolean indexIsOutOfBounds(int indexToPlay, List listToCheck) {
        if (indexToPlay < 0 | indexToPlay >= listToCheck.size()) {
            notifyObservers(GameEvent.INDEX_OUT_OF_BOUNDS);
            return true;
        }
        return false;
    }

    private void clearBuildingPileIfFull(List<Integer> selectedBuildingPile) {
        if (selectedBuildingPile.size() == COMPLETE_BUILDING_PILE_SIZE) {
            notifyObservers(GameEvent.BUILDING_PILE_COMPLETED);
            selectedBuildingPile.clear();
        }
    }


    private boolean cardToBePlayedIsInvalid(List<Integer> selectedBuildingPile, int valueToPlay) {
        if (valueToPlay != SKIP_BO_VALUE) { //skip-bos can be played always, (assumes size is always valid)
            if (selectedBuildingPile.isEmpty()) {
                if (valueToPlay != 1) {
                    notifyObservers(GameEvent.INVALID_STARTING_CARD_FOR_BUILDING_PILE);
                    return true;
                }
            }
            else {
                int buildingPileTopCardSupposedValue = getBuildingPileTopCardSupposedValue(selectedBuildingPile);
                if (valueToPlay - buildingPileTopCardSupposedValue != 1) {
                    notifyObservers(GameEvent.INVALID_CARD_FOR_BUILDING_PILE);
                    return true;
                }
            }
        }
        return false;
    }

    private boolean refillHand(List<Integer> currentPlayerHand, List<Integer> drawPile) {
        int missingCards = MAX_DRAW - currentPlayerHand.size();
        for (int missingCard = 0; missingCard < missingCards; missingCard++) {
            if (drawPile.isEmpty()) {
                if (currentPlayerHand.isEmpty()) {
                    return false;
                }

                notifyObservers(GameEvent.DRAW_PILE_EMPTY);
            }
            else {
                currentPlayerHand.addFirst(drawPile.remove(0));
            }
        }
        return true;
    }

    public static int getBuildingPileTopCardSupposedValue(List<Integer> selectedBuildingPile) {
        for (int i = 0; i < selectedBuildingPile.size(); i++) {
            int cardValue = selectedBuildingPile.get(i);
            if (cardValue != SKIP_BO_VALUE) //if any real card is found
                return cardValue + i; //add its value + how deep it is
            else{ //if its skip-bo, skip unless its the last card at the deck
                if (i == selectedBuildingPile.size() - 1) //if its the last card at the deck
                    return LOWEST_CARD_VALUE + i; //if
            }
        }
        return LOWEST_CARD_VALUE; // if selectedBuildingPile is empty
    }
}
