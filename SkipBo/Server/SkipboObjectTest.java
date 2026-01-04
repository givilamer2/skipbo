package SkipBo.Server;

import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.Enums.PlayerMoveType;
import SkipBo.Common.Enums.GameEvent;
import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.GameEventWrapper;
import SkipBo.Server.Interfaces.SkipBoObserver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SkipboObjectTest implements SkipBoObserver {

    Player player0  = new Player("Player_0");
    Player player1 = new Player("Player_1");
    Player currentPlayer = player0;
    List<Player> playerList = List.of(player0, player1);
    int currentPlayerIndex = playerList.indexOf(currentPlayer);

    Skipbo skipbo;
    BlockingQueue<GameEventWrapper> emittedEvents = new LinkedBlockingQueue<>();


    @Override
    public void handleSkipBoEvent(Skipbo skipBo, GameEventWrapper gameEventWrapper) {
        emittedEvents.add(gameEventWrapper);
    }


    @BeforeEach
    void setup(){
        skipbo = new Skipbo(playerList);
        skipbo.currentPlayerIndex = currentPlayerIndex;
        skipbo.addObserver(this);
    }

    /**
     * @requires skipbo != null
     * @ensures when playing a stock-card that empties all stockpiles the game emits GAME_STARTED, DRAW_PILE_EMPTY, TURN_STARTED, MOVE_MADE, GAME_OVER
     */
    @Test
    void testPlay1CardFromStockPileEmptyAndWinGame() {

        var playerHand = new ArrayList<Integer>();
        skipbo.playerHands.set(currentPlayerIndex, playerHand);

        var testStockPile = new ArrayList<Integer>(List.of(0));

        for (int i = 0; i < playerList.size(); i++) {
            skipbo.stockPiles.set(i, testStockPile);
        }

        List<Integer> testDrawPile = new ArrayList<>();
        skipbo.drawPile = testDrawPile;

        var moveArgs = List.of(0);
        PlayerMove playerMove = new PlayerMove(player0.playerID, PlayerMoveType.PLAY_FROM_STOCK_PILE, moveArgs);

        var expectedOutcome = List.of(
                new GameEventWrapper(GameEvent.GAME_STARTED),
                new GameEventWrapper(GameEvent.DRAW_PILE_EMPTY),
                new GameEventWrapper(GameEvent.TURN_STARTED, currentPlayer),
                new GameEventWrapper(GameEvent.MOVE_MADE, playerMove),
                new GameEventWrapper(GameEvent.GAME_OVER)
                                     );

        List<GameEventWrapper> outcome = sendPlayerMoveToSkipBoAndGetOutcomes(playerMove, expectedOutcome.size());



        assertEquals(expectedOutcome, outcome);
        assertEquals(List.of(), skipbo.getVisibleStockPileCards());
        assertEquals(List.of(0, 0), skipbo.getRemainingStockPileCards());

    }

    private List<GameEventWrapper> sendPlayerMoveToSkipBoAndGetOutcomes(PlayerMove playerMove, int numberOfOutcomes) {
        skipbo.enqueuePlayerMove(playerMove);
        new Thread(skipbo::startGame).start();

        List<GameEventWrapper> outcomes = new ArrayList<>();
        for (int i = 0; i < numberOfOutcomes; i++) {
            try {
                var outcome = emittedEvents.take();
                outcomes.add(outcome);
            }
            catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        return outcomes;
    }

    /**
     * @requires skipbo != null
     * @ensures invalid hand play returns CARD_VALUE_NOT_FOUND
     */
    @Test
    void testPlayCardFromHandCardNotFound() {
        var testHand = new ArrayList<>(List.of(1,2,3,4,0));
        skipbo.playerHands.set(currentPlayerIndex, testHand);
        var args = List.of(5, 0);
        PlayerMove playerMove = new PlayerMove(player0.playerID, PlayerMoveType.PLAY_FROM_HAND, args);
        var outcome = skipbo.validateAndExecuteMove(playerMove, player0);
        var expectedOutcome = new GameEventWrapper(GameEvent.CARD_VALUE_NOT_FOUND, player0);

        assertEquals(expectedOutcome, outcome);

    }


    /**
     * @requires skipbo != null
     * @ensures invalid building index returns INDEX_OUT_OF_BOUNDS
     */
    @Test
    void testPlayCardFromHand_INDEX_OUT_OF_BOUNDS() {
        var testHand = new ArrayList<>(List.of(1,2,3,4,0));
        skipbo.playerHands.set(currentPlayerIndex, testHand);
        var args = List.of(3, Skipbo.BUILDING_PILES_COUNT);
        PlayerMove playerMove = new PlayerMove(player0.playerID, PlayerMoveType.PLAY_FROM_HAND, args);
        var outcome = skipbo.validateAndExecuteMove(playerMove, player0);
        var expectedOutcome = new GameEventWrapper(GameEvent.INDEX_OUT_OF_BOUNDS, player0);

        assertEquals(expectedOutcome, outcome);

    }

    /**
     * @requires skipbo != null
     * @ensures invalid negative building index returns INDEX_OUT_OF_BOUNDS
     */
    @Test
    void testPlayCardFromHand_INDEX_OUT_OF_BOUNDS2() {
        var testHand = new ArrayList<>(List.of(1,2,3,4,0));
        skipbo.playerHands.set(currentPlayerIndex, testHand);
        var args = List.of(3, -1);
        PlayerMove playerMove = new PlayerMove(player0.playerID, PlayerMoveType.PLAY_FROM_HAND, args);
        var outcome = skipbo.validateAndExecuteMove(playerMove, player0);
        var expectedOutcome = new GameEventWrapper(GameEvent.INDEX_OUT_OF_BOUNDS, player0);

        assertEquals(expectedOutcome, outcome);

    }

    /**
     * @requires skipbo != null
     * @ensures invalid card play for building pile returns INVALID_CARD_FOR_BUILDING_PILE
     */
    @Test
    void testPlayCardFromHand_INVALID_CARD_FOR_BUILDING_PILE() {
        var testHand = new ArrayList<>(List.of(1,2,3,4,0));
        skipbo.playerHands.set(currentPlayerIndex, testHand);
        int selectedBuildingPileIndex = 0;
        var testBuildingPile = new ArrayList<>(List.of(1,2));
        skipbo.buildingPiles.set(selectedBuildingPileIndex, testBuildingPile);


        var args = List.of(4, selectedBuildingPileIndex);
        PlayerMove playerMove = new PlayerMove(player0.playerID, PlayerMoveType.PLAY_FROM_HAND, args);
        var outcome = skipbo.validateAndExecuteMove(playerMove, player0);
        var expectedOutcome = new GameEventWrapper(GameEvent.INVALID_CARD_FOR_BUILDING_PILE, player0);

        assertEquals(expectedOutcome, outcome);

    }



    /**
     * @requires skipbo != null
     * @ensures playing from discard pile yields MOVE_MADE
     */
    @Test
    void playCardFromDiscardPileSuccess() {
        var testDiscardPile = new ArrayList<>(List.of(1,2));
        int selectedDiscardPileIndex = 0;
        skipbo.discardPiles.get(currentPlayerIndex).set(selectedDiscardPileIndex, testDiscardPile);
        var args = List.of(selectedDiscardPileIndex, 0);
        PlayerMove playerMove = new PlayerMove(player0.playerID, PlayerMoveType.PLAY_FROM_DISCARD_PILE, args);
        var outcome = skipbo.validateAndExecuteMove(playerMove, player0);
        var expectedOutcome = new GameEventWrapper(GameEvent.MOVE_MADE, playerMove);

        assertEquals(expectedOutcome, outcome);

    }


    /**
     * @requires skipbo != null
     * @ensures discarding a card results in MOVE_MADE
     */
    @Test
    void testDiscard() {
        var testDiscardPile = new ArrayList<Integer>();
        int selectedDiscardPileIndex = 0;
        skipbo.discardPiles.get(currentPlayerIndex).set(selectedDiscardPileIndex, testDiscardPile);

        var testHand = new ArrayList<>(List.of(1));
        skipbo.playerHands.set(currentPlayerIndex, testHand);
        var args = List.of(1, selectedDiscardPileIndex);


        PlayerMove playerMove = new PlayerMove(player0.playerID, PlayerMoveType.DISCARD, args);
        var outcome = skipbo.validateAndExecuteMove(playerMove, player0);
        var expectedOutcome = new GameEventWrapper(GameEvent.MOVE_MADE, playerMove);

        assertEquals(expectedOutcome, outcome);

    }



}