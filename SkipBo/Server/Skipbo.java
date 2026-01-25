package SkipBo.Server;

import SkipBo.Common.Enums.GameEvent;
import SkipBo.Common.Player;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.Enums.PlayerMoveType;
import SkipBo.Common.ServerToClient.GameEventWrapper;
import SkipBo.Common.Utils;
import SkipBo.Server.Interfaces.SkipBoObserver;

import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadLocalRandom;


/**
 * The main SkipBo game
 * <p><b>@Invariant</b><p/>
 * <ul>
 *   <li>{@code drawPile.size() == INITIAL_CORRECT_DRAW_PILE_SIZE}</li>
 *   <li>{@code drawPile.size() == INITIAL_CORRECT_DRAW_PILE_SIZE - (noOfCardsDealt + MAX_DRAW)* numOfPlayers}</li>
 *   <li>{@code stockPiles.get(player).size() == noOfCardsDealt}</li>
 *   <li>{@code playerHands.get(player).size() == MAX_DRAW}</li>
 *   <li>{@code 0 <= currentPlayerIndex < numOfPlayers}</li>
 * </ul>
 */
public class Skipbo {

    // constants based on skip-bo rules
    public static final int INITIAL_CORRECT_DRAW_PILE_SIZE = 162;
    public static final int MAX_PLAYERS = 6;
    public static final int MIN_PLAYERS = 2;
    public static final int MAX_DRAW = 5;
    public static final int BUILDING_PILES_COUNT = 4;
    public static final int DISCARD_PILES_COUNT = 4;
    public static final int WINNING_BONUS = 25;
    public static final int SKIP_BO_VALUE = 0;
    public static final int LOWEST_CARD_VALUE = 1;
    public static final int WINNING_THRESHOLD = 500;



//    normal game
    public static final int HIGHEST_CARD_VALUE = 12;
    public static final int COMPLETE_BUILDING_PILE_SIZE = HIGHEST_CARD_VALUE - LOWEST_CARD_VALUE +1;
    public static final int NUMBER_OF_SKIP_BOS = 18;
    public static final int NUMBER_OF_SETS = 12;
    public static final int STOCKPILE_SIZE_LESS_PLAYERS = 30;
    public static final int STOCKPILE_SIZE_MORE_PLAYERS = 20;


//    //short easy game
//    public static final int HIGHEST_CARD_VALUE = 5;
//    public static final int COMPLETE_BUILDING_PILE_SIZE = HIGHEST_CARD_VALUE - LOWEST_CARD_VALUE +1;
//    public static final int NUMBER_OF_SKIP_BOS = 18;
//    public static final int NUMBER_OF_SETS = 12;
//    public static final int STOCKPILE_SIZE_LESS_PLAYERS = 5;
//    public static final int STOCKPILE_SIZE_MORE_PLAYERS = 20;

//
//    //easy-dev mode
//    public static final int HIGHEST_CARD_VALUE = 2;
//    public static final int COMPLETE_BUILDING_PILE_SIZE = 2;
//    public static final int NUMBER_OF_SKIP_BOS = 0;
//    public static final int NUMBER_OF_SETS = 30;
//    public static final int STOCKPILE_SIZE_LESS_PLAYERS = 3;
//    public static final int STOCKPILE_SIZE_MORE_PLAYERS = 6;


    //setup constants

    //meta
    private final List<SkipBoObserver> observers = new ArrayList<>();
    private final BlockingQueue<PlayerMove> incomingPlayerMoveQueue = new LinkedBlockingQueue<>();


    //observable game info

    //game exclusive stuff

    public final UUID gameID;
    public final List<Player> playerList;
    public final List<Integer> scores;
    public final int noOfCardsDealt;
    public final int numOfPlayers;

    public final List<Integer> disconnectedPlayersIndex = new ArrayList<>();

    //round exclusive stuff (changes every round)

    public int startingPlayerIndex;
    boolean currentPlayerDiscarded;

    //secret (obscured from players)
    public List<Integer> drawPile;
    public List<List<Integer>> stockPiles;
    public List<List<Integer>> playerHands;

    //common game info
    public List<List<List<Integer>>> discardPiles;
    public List<List<Integer>> buildingPiles;


    //internal but helpful for observers
    public int currentPlayerIndex = -1;
    public int winningPlayerIndex = -1;
    public int winningScore = -1;


    /**
     * Adds {@link SkipBoObserver} to this game
     *
     * <h6>@Requires</h6>
     * <ul>
     *   <li>{@code skipBoObserver != null}</li>
     * </ul>
     *
     * <h6>@Ensures</h6>
     * <ul>
     *   <li>skipBoObserver is added to this game's internal observer list, and will be notified whenever a new event happens</li>
     * </ul>
     */
    public void addObserver(SkipBoObserver skipBoObserver){observers.add(skipBoObserver);}

    /**
     * Adds an incoming {@link PlayerMove} to the game's internal move queue
     *
     * <h6>@Requires</h6>
     * <ul>
     *   <li>{@code playerMove != null}</li>
     * </ul>
     *
     * <h6>@Ensures</h6>
     * <ul>
     *   <li>playerMove is added to this game's internal blocking queue, and will be processed by the main game loop</li>
     * </ul>
     */
    public void addPlayerMoveToQueue(PlayerMove playerMove) {
        incomingPlayerMoveQueue.add(playerMove);
    }

    /**
     * Initialises all game states to proper values by distributes cards, need to add observers manually and start game via startGame()
     * <h6>@Requires</h6>
     * <ul>
     *   <li>{@code clientList.size()} <= {@link Skipbo#MAX_PLAYERS} </li>
     *   <li>{@code clientList.size()} >= {@link Skipbo#MIN_PLAYERS} </li>
     *   <li> {@link SkipBoObserver} to be added manually</li>
     * </ul>
     */
    public Skipbo(List<Player> playerList) {
        //non-game stuff
        this.gameID = Utils.generateUUID(playerList.toString());

        //game stuff
        this.playerList = playerList;
        this.numOfPlayers = playerList.size();
        this.scores = new ArrayList<>(Collections.nCopies(numOfPlayers, 0));


        if (!(numOfPlayers <= MAX_PLAYERS & numOfPlayers >= MIN_PLAYERS)) {
            throw new IllegalStateException(String.format("Number of players is %d instead of [%d, %d]", numOfPlayers, MIN_PLAYERS, MAX_PLAYERS));
        }

        if (numOfPlayers <= 4) {
            noOfCardsDealt = STOCKPILE_SIZE_LESS_PLAYERS;
        }else{
            noOfCardsDealt = STOCKPILE_SIZE_MORE_PLAYERS;
        }
        setupNewGame();


    }

    /**
     * Starts and runs the main game loop.
     * <h6>@Ensures</h6>
     * <ul>
     *   <li>Game ends once a player has emptied their stockpile</li>
     *   <li>Invalid moves (such as wrong player )are rejected </li>
     *   <li>Observers are notified for all externally visible game events.</li>
     * </ul>
     */
    public void startGame() {
        notifyObservers(new GameEventWrapper(GameEvent.GAME_STARTED));

        GameLoop:
        while (true) {
            notifyObservers(new GameEventWrapper(GameEvent.HAND));
            notifyObservers(new GameEventWrapper(GameEvent.STOCK));
            RoundLoop:
            while (true) {

                //dc player check
                if (disconnectedPlayersIndex.contains(currentPlayerIndex)) {
                    currentPlayerIndex = (currentPlayerIndex + 1) % numOfPlayers;
                    continue;
                }

                //current player takes turn
                Player currentPlayer = playerList.get(currentPlayerIndex);
                currentPlayerDiscarded = false;

                //refill hand before the start of every turn
                if (!drawPile.isEmpty()) refillHand(playerHands.get(currentPlayerIndex), drawPile);

                TurnLoop:
                while (true) {
                    notifyObservers(new GameEventWrapper(GameEvent.TURN_STARTED));
                    notifyObservers(new GameEventWrapper(GameEvent.HAND));
                    PlayerMove playerMove;
                    try {
                        playerMove =  incomingPlayerMoveQueue.take();
                        if (playerMove.playerMoveType() == PlayerMoveType.Player_Disconnected) {
                            if (numOfPlayers - disconnectedPlayersIndex.size() - 1 < MIN_PLAYERS) break GameLoop;
                            int disconnectedPlayerIndex = playerList.indexOf(Player.findPlayerFromID(playerList, playerMove.PlayerID()));
                            disconnectedPlayersIndex.add(disconnectedPlayerIndex);

                            if (currentPlayerIndex == disconnectedPlayerIndex) break TurnLoop;
                        }


                    }
                    catch (InterruptedException e) {
                        return;
                    }

                    GameEventWrapper moveOutcome = validateAndExecuteMove(playerMove, currentPlayer);


                    if (moveOutcome.gameEvent() == GameEvent.TURN_ENDED ){
                        break;
                    }
                    else if (moveOutcome.gameEvent() == GameEvent.DISCARD_BOT_GAME_OVER) {
                        break GameLoop; //to end game when its just mindless discarding
                    }


                    notifyObservers(moveOutcome);

                    //win check
                    if (currentPlayerHasEmptiedStockpile()) break RoundLoop;

                    if (moveOutcome.gameEvent() == GameEvent.MOVE_MADE){
                        notifyObservers(new GameEventWrapper(GameEvent.STOCK));
                        notifyObservers(new GameEventWrapper(GameEvent.HAND, currentPlayer));

                    }
                }
                notifyObservers(new GameEventWrapper(GameEvent.TURN_ENDED));
                //next targetedPlayer
                currentPlayerIndex = (currentPlayerIndex + 1) % numOfPlayers;
            }

            int roundWinnerIndex = currentPlayerIndex;
            int roundWinningScore = calculateWinningScore(WINNING_BONUS, roundWinnerIndex, stockPiles, numOfPlayers);

            //update scores
            this.scores.set(roundWinnerIndex, scores.get(roundWinnerIndex) + roundWinningScore);

            //break if winner score > 500
            if (scores.get(roundWinnerIndex) >= WINNING_THRESHOLD) break;

            //else start next round
            notifyObservers(new GameEventWrapper(GameEvent.ROUND_OVER));
            setupNewGame();

        }
        notifyObservers(new GameEventWrapper(GameEvent.GAME_OVER));
    }



    /**
     * 1.validates if its from current player - if not return NOT_YOUR_TURN type INVALID_MOVE
     * 2.validates if current move is valid logically - if not return corresponding INVALID_MOVE
     * 3.executes move and returns MOVE_MADE with the original move back in wrapper
     *
     * @Requires playerMove != null and contains valid player id
     * @Ensures returns appropriate GameEventWrapper: either an INVALID move wrapper or MOVE_MADE with the original move
     */
    public GameEventWrapper validateAndExecuteMove(PlayerMove playerMove, Player currentPlayer) {

        GameEventWrapper NOT_YOUR_TURN = validateMoveIsFromCurrentPlayer(playerMove, currentPlayer);
        if (NOT_YOUR_TURN != null) return NOT_YOUR_TURN;

        List<List<Integer>> currentPlayerDiscard = discardPiles.get(currentPlayerIndex);
        List<Integer> currentPlayerHand = playerHands.get(currentPlayerIndex);
        List<Integer> currentPlayerStockPile = stockPiles.get(currentPlayerIndex);
        PlayerMoveType playerMoveType = playerMove.playerMoveType();
        List<Integer> playerMoveArgList = playerMove.arguments();

        //validates and process player move
        return switch (playerMoveType) {

            case PlayerMoveType.END_TURN -> {
                if (!currentPlayerDiscarded) yield new GameEventWrapper(GameEvent.CANNOT_END_TURN_WITHOUT_DISCARDING, currentPlayer);
                yield new GameEventWrapper(GameEvent.TURN_ENDED, currentPlayer);
            }

            case PlayerMoveType.PLAY_FROM_HAND -> {
                yield playCardFromHand(playerMove, currentPlayer, playerMoveArgList, currentPlayerHand);
            }

            case PlayerMoveType.PLAY_FROM_DISCARD_PILE -> {
                yield playCardFromDiscardPile(playerMove, currentPlayer, playerMoveArgList, currentPlayerDiscard);
            }

            case PlayerMoveType.PLAY_FROM_STOCK_PILE -> {
                yield playCardFromStockPile(playerMove, currentPlayer, playerMoveArgList, currentPlayerStockPile, buildingPiles);

            }

            case PlayerMoveType.DISCARD -> {
                if (currentPlayerDiscarded) yield new GameEventWrapper(GameEvent.CANNOT_DISCARD_TWICE, currentPlayer);
                currentPlayerDiscarded = true;
                yield discardCard(playerMove, currentPlayer, playerMoveArgList, currentPlayerHand, currentPlayerDiscard);

            }

            default -> {
                yield new GameEventWrapper(GameEvent.UNSUPPORTED_MOVE_TYPE, currentPlayer);
            }
        };
    }

    /**
     * @Requires playerMove != null and playerList contains player ids
     * @Ensures returns NOT_YOUR_TURN wrapper if move is not from current player, otherwise null
     */
    private GameEventWrapper validateMoveIsFromCurrentPlayer(PlayerMove playerMove, Player currentPlayer) {
        Player susPlayer = Player.findPlayerFromID(playerList, playerMove.PlayerID());

        assert susPlayer != null;

        if (!moveIsFromCurrentPlayer(currentPlayer, susPlayer)) {
            return new GameEventWrapper(GameEvent.NOT_YOUR_TURN, susPlayer);
        }
        return null;
    }

    /**
     * @Requires playerMove != null and currentPlayerHand/currentPlayerDiscard are non-null and indices valid
     * @Ensures either returns a GameEventWrapper describing the error or MOVE_MADE and discards the card appropriately
     */
    private GameEventWrapper discardCard(PlayerMove playerMove, Player currentPlayer, List<Integer> playerMoveArgList, List<Integer> currentPlayerHand, List<List<Integer>> currentPlayerDiscard) {
        int valueInHandToDiscard = playerMoveArgList.get(0);
        int discardPileIndex = playerMoveArgList.get(1);

        if (cardNotIn(currentPlayerHand, valueInHandToDiscard))
            return new GameEventWrapper(GameEvent.CARD_VALUE_NOT_FOUND, currentPlayer);

        if (indexIsOutOfBounds(discardPileIndex, currentPlayerDiscard))
            return new GameEventWrapper(GameEvent.INDEX_OUT_OF_BOUNDS, currentPlayer);

        int discardedCard = currentPlayerHand.remove(currentPlayerHand.indexOf(valueInHandToDiscard)); //pops card


        currentPlayerDiscard.get(discardPileIndex).addFirst(discardedCard); //adds card to selected discardPile


        if (currentPlayerHand.isEmpty() && drawPile.isEmpty())
            return new GameEventWrapper(GameEvent.DISCARD_BOT_GAME_OVER, currentPlayer);


        return new GameEventWrapper(GameEvent.MOVE_MADE, playerMove);
    }

    /**
     * @Requires playerMove != null and currentPlayerStockPile/buildingPiles non-null and indices valid
     * @Ensures removes the top card of the stock pile and plays it to the selected building pile when valid, and returns MOVE_MADE or appropriate error wrapper
     */
    private static GameEventWrapper playCardFromStockPile(PlayerMove playerMove, Player currentPlayer, List<Integer> playerMoveArgList, List<Integer> currentPlayerStockPile, List<List<Integer>> buildingPiles) {
        int selectedBuildingPileIndex = playerMoveArgList.getFirst();


        if (indexIsOutOfBounds(selectedBuildingPileIndex, buildingPiles))
            return new GameEventWrapper(GameEvent.INDEX_OUT_OF_BOUNDS, currentPlayer);


        List<Integer> selectedBuildingPile = buildingPiles.get(selectedBuildingPileIndex);


        //checks rules for card to be played
        if (cardToBePlayedIsInvalid(selectedBuildingPile, currentPlayerStockPile.getFirst()))
            return new GameEventWrapper(GameEvent.INVALID_CARD_FOR_BUILDING_PILE, currentPlayer);


        //play actual card
        int playedCard = currentPlayerStockPile.removeFirst();
        selectedBuildingPile.addFirst(playedCard);


        //clears pile if full
        clearBuildingPileIfFull(selectedBuildingPile);
        return new GameEventWrapper(GameEvent.MOVE_MADE, playerMove);
    }

    /**
     * @Requires playerMove != null and currentPlayerDiscard/buildingPiles non-null and indices valid
     * @Ensures moves the top card from the selected discard pile to the selected building pile and returns MOVE_MADE or an error wrapper
     */
    private GameEventWrapper playCardFromDiscardPile(PlayerMove playerMove, Player currentPlayer, List<Integer> playerMoveArgList, List<List<Integer>> currentPlayerDiscard) {
        int selectedDiscardPileIndex = playerMoveArgList.get(0);
        int selectedBuildingPileIndex = playerMoveArgList.get(1);

        if (indexIsOutOfBounds(selectedDiscardPileIndex, currentPlayerDiscard))
            return new GameEventWrapper(GameEvent.INDEX_OUT_OF_BOUNDS, currentPlayer);


        if (indexIsOutOfBounds(selectedBuildingPileIndex, buildingPiles))
            return new GameEventWrapper(GameEvent.INDEX_OUT_OF_BOUNDS, currentPlayer);


        List<Integer> selectedBuildingPile = buildingPiles.get(selectedBuildingPileIndex);
        List<Integer> selectedDiscardPile = currentPlayerDiscard.get(selectedDiscardPileIndex);

        if (selectedDiscardPile.isEmpty()) return new GameEventWrapper(GameEvent.DISCARD_PILE_IS_EMPTY, currentPlayer);


        int discardPileValue = selectedDiscardPile.getFirst(); //finds index

        //checks rules for normal cards

        if (cardToBePlayedIsInvalid(selectedBuildingPile, discardPileValue))
            return new GameEventWrapper(GameEvent.INVALID_CARD_FOR_BUILDING_PILE, currentPlayer);


        //play actual card
        int playedCard = selectedDiscardPile.removeFirst();
        selectedBuildingPile.addFirst(playedCard);


        //clears pile if full
        clearBuildingPileIfFull(selectedBuildingPile);


        return new GameEventWrapper(GameEvent.MOVE_MADE, playerMove);
    }

    /**
     * @Requires playerMove != null and currentPlayerHand/buildingPiles non-null and indices valid
     * @Ensures removes specified card from hand and plays it to building pile, refills hand if needed, and returns MOVE_MADE or an error wrapper
     */
    private GameEventWrapper playCardFromHand(PlayerMove playerMove, Player currentPlayer, List<Integer> playerMoveArgList, List<Integer> currentPlayerHand) {
        int valueToPlayFromHand = playerMoveArgList.get(0);
        int selectedBuildingPileIndex = playerMoveArgList.get(1);


        if (cardNotIn(currentPlayerHand, valueToPlayFromHand))
            return new GameEventWrapper(GameEvent.CARD_VALUE_NOT_FOUND, currentPlayer);

        if (indexIsOutOfBounds(selectedBuildingPileIndex, buildingPiles))
            return new GameEventWrapper(GameEvent.INDEX_OUT_OF_BOUNDS, currentPlayer);

        //checks rules
        List<Integer> selectedBuildingPile = buildingPiles.get(selectedBuildingPileIndex);

        if (cardToBePlayedIsInvalid(selectedBuildingPile, valueToPlayFromHand))
            return new GameEventWrapper(GameEvent.INVALID_CARD_FOR_BUILDING_PILE, currentPlayer);


        //play actual card
        int playedCard = currentPlayerHand.remove(currentPlayerHand.indexOf(valueToPlayFromHand));
        selectedBuildingPile.addFirst(playedCard);


        //refill hand if played till empty
        if (currentPlayerHand.isEmpty()) {
            if (!drawPile.isEmpty()) refillHand(currentPlayerHand, drawPile);
        }

        //clears pile if full
        clearBuildingPileIfFull(selectedBuildingPile);

        return new GameEventWrapper(GameEvent.MOVE_MADE, playerMove);
    }


    /**
     * Returns an immutable list of the visible stockpile cards to players, mainly for creating client-only info
     *
     * <h6>@Requires</h6>
     * <ul>
     *   <li>Game to be started via startGame()</li>
     * </ul>
     *
     * <h6>@Ensures</h6>
     * <ul>
     *   <li> Returns an immutable list of the first card (index 0) from every player's stockpile </li>
     * </ul>
     */
    public List<Integer> getVisibleStockPileCards() {
        List<Integer> output = new ArrayList<>();
        for (List<Integer> stockPile : stockPiles) {
            if (!stockPile.isEmpty()) output.add(stockPile.getFirst());
        }
        return output;

    }

    /**
     * @Requires game has been initialised (initialiseGame called) and stockPiles populated
     * @Ensures returns immutable list of counts of remaining cards in each player's stockpile
     */
    public List<Integer> getRemainingStockPileCards() {
        List<Integer> output = new ArrayList<>();
        for (List<Integer> stockPile : stockPiles) {
            output.add(stockPile.size());
        }
        return output;

    }



    /**
     * @Requires playerList != null and numOfPlayers > 0
     * @Ensures sets up drawPile, stockPiles, playerHands, discardPiles, buildingPiles and sets currentPlayerIndex
     */
    private void setupNewGame() {
        drawPile  = new ArrayList<>();
        stockPiles = new ArrayList<>();
        playerHands = new ArrayList<>();
        discardPiles = new ArrayList<>();
        buildingPiles = new ArrayList<>();

        //initialise drawPile then shuffle
        for (int sets = 0; sets < NUMBER_OF_SETS; sets++) {
            for (int cardNumber = LOWEST_CARD_VALUE; cardNumber < HIGHEST_CARD_VALUE + 1; cardNumber++) {
                drawPile.add(cardNumber);
            }
        }
        for (int skipBo = 0; skipBo < NUMBER_OF_SKIP_BOS; skipBo++) {
            drawPile.add(SKIP_BO_VALUE);

        }

        Collections.shuffle(drawPile);


        //set up empty buildingPiles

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




            //distribute starting hand
            for (int draw = 0; draw < MAX_DRAW; draw++) {
                playerHands.get(player).add(drawPile.remove(0));
            }


        }

        startingPlayerIndex = ThreadLocalRandom.current().nextInt(numOfPlayers);
        currentPlayerIndex = startingPlayerIndex;
    }


    /**
     * @Requires currentPlayerIndex valid
     * @Ensures returns true iff current player's stockpile is empty
     */
    private boolean currentPlayerHasEmptiedStockpile() {
        return stockPiles.get(currentPlayerIndex).isEmpty();
    }


//tested

    /**
     * Static helper method to calculate the correct value of the top card with the presence of SkipBo cards
     *
     * <h6>@Requires</h6>
     * <ul>
     *   <li>{@code selectedBuildingPile != null}</li>
     * </ul>
     *
     * <h6>@Ensures</h6>
     * <ul>
     *   <li>The correct integer value of the top card is returned </li>
     * </ul>
     */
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

    /**
     * @Requires WINNING_BONUS >= 0 and stockPiles non-null with sizes for each player
     * @Ensures returns total score: WINNING_BONUS + 5 * sum of non-winning players' stock sizes
     */
    public static int calculateWinningScore(int WINNING_BONUS, int winningPlayerIndex, List<List<Integer>> stockPiles, int numOfPlayers) {
        int winningScore = WINNING_BONUS;
        for (int player = 0; player < numOfPlayers; player++) {
            if (player != winningPlayerIndex) {
                winningScore += stockPiles.get(player).size()*5;
            }
        }
        return winningScore;
    }


    //untested

    /**
     * @Requires susPlayer and currentPlayer non-null
     * @Ensures returns true iff susPlayer has the same playerID as currentPlayer
     */
    public static boolean moveIsFromCurrentPlayer(Player susPlayer, Player currentPlayer)  {
        return susPlayer.playerID.equals(currentPlayer.playerID);
    }

    /**
     * @Requires currentPlayerHand non-null
     * @Ensures returns true iff valueToPlayFromHand is not contained in the hand
     */
    public static boolean cardNotIn(List<Integer> currentPlayerHand, int valueToPlayFromHand) {
        return !currentPlayerHand.contains(valueToPlayFromHand);
    }

    /**
     * @Requires listToCheck non-null
     * @Ensures returns true iff indexToPlay is outside [0, listToCheck.size()-1]
     */
    public static boolean indexIsOutOfBounds(int indexToPlay, List listToCheck) {
        return indexToPlay < 0 | indexToPlay >= listToCheck.size();
    }

    /**
     * @Requires selectedBuildingPile non-null
     * @Ensures clears the building pile if it has reached COMPLETE_BUILDING_PILE_SIZE
     */
    public static void clearBuildingPileIfFull(List<Integer> selectedBuildingPile) {
        if (selectedBuildingPile.size() == COMPLETE_BUILDING_PILE_SIZE) {
            selectedBuildingPile.clear();
        }
    }

    /**
     * @Requires selectedBuildingPile and valueToPlay valid
     * @Ensures returns true iff the provided valueToPlay is invalid for the selected building pile under game rules
     */
    public static boolean cardToBePlayedIsInvalid(List<Integer> selectedBuildingPile, int valueToPlay) {
        if (valueToPlay != SKIP_BO_VALUE) { //skip-bos can be played always, (assumes size is always valid)
            if (selectedBuildingPile.isEmpty()) {
                return valueToPlay != 1;
            }
            else {
                int buildingPileTopCardSupposedValue = getBuildingPileTopCardSupposedValue(selectedBuildingPile);
                return valueToPlay - buildingPileTopCardSupposedValue != 1;
            }
        }
        return false;
    }

    /**
     * @Requires drawPile and currentPlayerHand non-null
     * @Ensures refills currentPlayerHand up to MAX_DRAW by removing from drawPile where available
     */
    public static void refillHand(List<Integer> currentPlayerHand, List<Integer> drawPile) {
        int missingCards = MAX_DRAW - currentPlayerHand.size();
        for (int missingCard = 0; missingCard < missingCards; missingCard++) {
            if (!drawPile.isEmpty()) {
                currentPlayerHand.addFirst(drawPile.remove(0));
            }
        }
    }

    /**
     * @Requires observers list non-null
     * @Ensures notifies all observers with provided GameEventWrapper
     */
    private void notifyObservers(GameEventWrapper gameEventWrapper) {
        for (SkipBoObserver observer : observers) {
            observer.handleSkipBoEvent(this, gameEventWrapper);
        }
    }



}
