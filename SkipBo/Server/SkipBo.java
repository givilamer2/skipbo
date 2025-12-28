package SkipBo.Server;

import SkipBo.Common.ServerToClient.GameEvent;
import SkipBo.Common.Player;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.ClientToServer.PlayerMoveType;
import SkipBo.Common.ServerToClient.GameEventWrapper;

import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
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

////    normal game
//    private static final int HIGHEST_CARD_VALUE = 12;
//    private static final int COMPLETE_BUILDING_PILE_SIZE = HIGHEST_CARD_VALUE - LOWEST_CARD_VALUE +1;
//    private static final int NUMBER_OF_SKIP_BOS = 18;
//    private static final int NUMBER_OF_SETS = 12;
//    private static final int CARDS_DEALT_LESS_PLAYERS = 30;
//    private static final int CARDS_DEALT_MORE_PLAYERS = 20;


    //easy-dev mode
    private static final int HIGHEST_CARD_VALUE = 2;
    private static final int COMPLETE_BUILDING_PILE_SIZE = 2;
    private static final int NUMBER_OF_SKIP_BOS = 10;
    private static final int NUMBER_OF_SETS = 30;
    private static final int CARDS_DEALT_LESS_PLAYERS = 2;
    private static final int CARDS_DEALT_MORE_PLAYERS = 20;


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
    public final List<Player> playerList;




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
    public SkipBo(List<Player> playerList) {
        //non-game stuff
        this.gameID = UUID.nameUUIDFromBytes((System.currentTimeMillis() + playerList.toString()).getBytes());

        //game stuff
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
    }

    private void notifyObservers(GameEvent gameEvent, Player player) {
        for (ServerModelObserver observer : observers) {
            observer.onEvent(this, new GameEventWrapper(gameEvent, player));
        }
    }

    private void notifyObservers(GameEvent gameEvent) {
        Player currentPlayer = playerList.get(currentPlayerIndex);
        for (ServerModelObserver observer : observers) {
            observer.onEvent(this, new GameEventWrapper(gameEvent, currentPlayer));
        }
    }


    public GameEvent startGame() {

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

            Player currentPlayer = playerList.get(currentPlayerIndex);


            //refreshes top cards after every turn
            for (int playerIndex = 0; playerIndex < numOfPlayers; playerIndex++) {
                playersVisibleStockPileCards.set(playerIndex, stockPiles.get(playerIndex).get(0));
            }
            //refill hand
            refillHand(currentPlayerHand, drawPile);


            notifyObservers(GameEvent.TURN_STARTED);


            currentTurn:
            while (true) {


                //execute move
                try  {
                    PlayerMove playerMove =  incomingPlayerMoveQueue.take();
                    PlayerMoveType playerMoveType = playerMove.playerMoveType();
                    List<Integer> playerMoveArgList = playerMove.arguments();

                    UUID incomingPlayerID = playerMove.PlayerID();

                    if (!incomingPlayerID.equals(currentPlayer.playerID)) {
                        for (Player badPlayer : playerList) {
                            if (badPlayer.playerID.equals(incomingPlayerID)){
                                notifyObservers(GameEvent.NOT_YOUR_TURN, badPlayer);
                                continue currentTurn;
                            }
                        }
                    }


                    switch (playerMoveType) {
                        case PlayerMoveType.DISCARD -> {
                            int valueToDiscard = playerMoveArgList.get(0);
                            int discardPileIndex = playerMoveArgList.get(1);


                            int indexOfDiscard = currentPlayerHand.indexOf(valueToDiscard); //finds index

                            if (cardNotInHand(indexOfDiscard)) continue;


                            int discardedCard = currentPlayerHand.remove(indexOfDiscard); //pops card


                            currentPlayerDiscard.get(discardPileIndex).add(discardedCard); //adds card to selected discardPile

                            break currentTurn;
                        }

                        case PlayerMoveType.PLAY_FROM_HAND -> {

                            int valueToPlay = playerMoveArgList.get(0);
                            int selectedBuildingPileIndex = playerMoveArgList.get(1);

                            int indexToPlay = currentPlayerHand.indexOf(valueToPlay); //finds index

                            if (cardNotInHand(indexToPlay)) continue;

                            //checks rules

                            List<Integer> selectedBuildingPile = buildingPiles.get(selectedBuildingPileIndex);


                            if (cardPlayedIsInvalid(selectedBuildingPileIndex, selectedBuildingPile, valueToPlay)) {continue;}


                            //play actual card
                            int playedCard = currentPlayerHand.remove(indexToPlay);
                            selectedBuildingPile.add(playedCard);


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

                            List<Integer> selectedBuildingPile = buildingPiles.get(selectedBuildingPileIndex);
                            List<Integer> selectedDiscardPile = currentPlayerDiscard.get(selectedDiscardPileIndex);

                            if (selectedDiscardPile.isEmpty()) {
                                notifyObservers(GameEvent.DISCARD_PILE_IS_EMPTY);
                                continue;
                            }

                            int discardPileValue = selectedDiscardPile.get(0); //finds index

                            //checks rules for normal cards

                            if (cardPlayedIsInvalid(selectedBuildingPileIndex, selectedBuildingPile, discardPileValue))
                                continue;


                            //play actual card
                            int playedCard = selectedDiscardPile.remove(0);
                            selectedBuildingPile.add(playedCard);


                            //clears pile if full
                            clearBuildingPileIfFull(selectedBuildingPile);

                        }


                        case PlayerMoveType.PLAY_FROM_STOCK_PILE -> {

                            int selectedBuildingPileIndex = playerMoveArgList.get(0);
                            List<Integer> selectedBuildingPile = buildingPiles.get(selectedBuildingPileIndex);


                            //checks rules for card to be played
                            if (cardPlayedIsInvalid(selectedBuildingPileIndex, selectedBuildingPile, currentPlayerStockPile.get(0)))
                                continue;


                            //play actual card
                            int playedCard = currentPlayerStockPile.remove(0);
                            selectedBuildingPile.add(playedCard);


                            //clears pile if full
                            clearBuildingPileIfFull(selectedBuildingPile);

                        }

                        default -> {
                            throw new RuntimeException("Unsupported command");
                        }
                    }

                }
                catch (InterruptedException e) {
                    throw new RuntimeException("SkipBo.Server.Game.SkipBo thread interrupted");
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
        return GameEvent.GAME_OVER;

    }

    private boolean cardNotInHand(int indexToPlay) {
        if (indexToPlay == -1) {
            notifyObservers(GameEvent.CARD_NOT_FOUND_IN_HAND);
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


    private boolean cardPlayedIsInvalid(int selectedBuildingPileIndex, List<Integer> selectedBuildingPile, int valueToPlay) {
        if (valueToPlay != SKIP_BO_VALUE) { //skip-bos can be played always, (assumes size is always valid)
            if (selectedBuildingPile.isEmpty()) {
                if (valueToPlay != 1) {
                    notifyObservers(GameEvent.INVALID_STARTING_CARD_FOR_BUILDING_PILE);
                    return true;
                }
            }
            else {
                int buildingPileTopCardSupposedValue = getBuildingPileTopCardSupposedValue(selectedBuildingPile, selectedBuildingPileIndex);
                if (valueToPlay - buildingPileTopCardSupposedValue != 1) {
                    notifyObservers(GameEvent.INVALID_CARD_FOR_BUILDING_PILE);
                    return true;
                }
            }
        }
        return false;
    }

    private void refillHand(List<Integer> currentPlayerHand, List<Integer> drawPile) {
        int missingCards = MAX_DRAW - currentPlayerHand.size();
        for (int missingCard = 0; missingCard < missingCards; missingCard++) {
            if (drawPile.isEmpty()) {
                notifyObservers(GameEvent.DRAW_PILE_EMPTY);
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
