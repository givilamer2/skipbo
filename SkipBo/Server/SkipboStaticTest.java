package SkipBo.Server;

import SkipBo.Common.Player;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static SkipBo.Server.Skipbo.*;
import static org.junit.jupiter.api.Assertions.*;
class SkipboStaticTest {
    
    
    private final int lowest = Skipbo.LOWEST_CARD_VALUE;
    private final int joker = Skipbo.SKIP_BO_VALUE;

    /**
     * @Requires none
     * @Ensures getBuildingPileTopCardSupposedValue returns expected value for a non-joker leading list
     */
    @Test
    void testGetBuildingPileTopCardSupposedValue() {
        List<Integer> listToTest = Arrays.asList(3, 2, 1);
        int correctFirst = 3;
        assertEquals(correctFirst, getBuildingPileTopCardSupposedValue(listToTest));
    }

    /**
     * @Requires none
     * @Ensures computes correct top value when leading element is SKIP_BO followed by real card
     */
    @Test
    void testGetBuildingPileTopCardSupposedValue2() {
        List<Integer> listToTest = Arrays.asList(joker, 2, 1);
        int correctFirst = 3;
        assertEquals(correctFirst, getBuildingPileTopCardSupposedValue(listToTest));
    }

    /**
     * @Requires none
     * @Ensures computes top value when two SKIP_BO lead to a real card
     */
    @Test
    void testGetBuildingPileTopCardSupposedValue3() {
        List<Integer> listToTest = Arrays.asList(joker, joker, 1);
        int correctFirst = 3;
        assertEquals(correctFirst, getBuildingPileTopCardSupposedValue(listToTest));
    }

    /**
     * @Requires none
     * @Ensures computes top value when all cards are SKIP_BO
     */
    @Test
    void testGetBuildingPileTopCardSupposedValue4() {
        List<Integer> listToTest = Arrays.asList(joker, joker, joker);
        int correctFirst = lowest  + listToTest.size()  -1;
        assertEquals(correctFirst, getBuildingPileTopCardSupposedValue(listToTest));
    }


    /**
     * @Requires none
     * @Ensures computes top value when two SKIP_BO present
     */
    @Test
    void testGetBuildingPileTopCardSupposedValue5() {
        List<Integer> listToTest = Arrays.asList(joker, joker);
        int correctFirst = lowest  + listToTest.size()  -1;
        assertEquals(correctFirst, getBuildingPileTopCardSupposedValue(listToTest));
    }

    /**
     * @Requires none
     * @Ensures computes top value when single SKIP_BO present
     */
    @Test
    void testGetBuildingPileTopCardSupposedValue6() {
        List<Integer> listToTest = Arrays.asList(joker);
        int correctFirst = lowest  + listToTest.size()  -1;
        assertEquals(correctFirst, getBuildingPileTopCardSupposedValue(listToTest));
    }


    /**
     * @Requires none
     * @Ensures computes top value when SKIP_BO followed by 3
     */
    @Test
    void testGetBuildingPileTopCardSupposedValue7() {
        List<Integer> listToTest = Arrays.asList(joker,3);
        int correctFirst = 4;
        assertEquals(correctFirst, getBuildingPileTopCardSupposedValue(listToTest));
    }


    /**
     * @Requires none
     * @Ensures computes top value for a single real card 1
     */
    @Test
    void testGetBuildingPileTopCardSupposedValue8() {
        List<Integer> listToTest = Arrays.asList(1);
        int correctFirst = 1;
        assertEquals(correctFirst, getBuildingPileTopCardSupposedValue(listToTest));
    }

    /**
     * @Requires none
     * @Ensures behaves correctly for empty building pile
     */
    @Test
    void testGetBuildingPileTopCardSupposedValueEmpty() {
        List<Integer> listToTest = Arrays.asList();
        assertEquals(LOWEST_CARD_VALUE, getBuildingPileTopCardSupposedValue(listToTest));
    }



    /**
     * @Requires stockPiles given and winner index valid
     * @Ensures calculateWinningScore returns only bonus when others empty
     */
    @Test
    void returnsWinningBonusWhenOtherPlayersHaveEmptyStockpiles() {
        int bonus = 100;
        int winner = 0;

        List<List<Integer>> stockPiles = List.of(
                List.of(), // winner
                List.of(),
                List.of()
                                                );

        int score = calculateWinningScore(bonus, winner, stockPiles, 3);

        assertEquals(100, score);
    }

    /**
     * @Requires stockPiles given and winner index valid
     * @Ensures adds 5 points per card for each non-winning player
     */
    @Test
    void addsFivePointsPerCardForEachNonWinningPlayer() {
        int bonus = 50;
        int winner = 1;

        List<List<Integer>> stockPiles = List.of(
                List.of(1, 2),      // +10
                List.of(),          // winner
                List.of(3, 4, 5)    // +15
                                                );

        int score = calculateWinningScore(bonus, winner, stockPiles, 3);

        assertEquals(75, score);
    }

    /**
     * @Requires stockPiles given and winner index valid
     * @Ensures ignore winning player's stockpile in score calculation
     */
    @Test
    void ignoresWinningPlayersStockpile() {
        int bonus = 20;
        int winner = 2;

        List<List<Integer>> stockPiles = List.of(
                List.of(1),         // +5
                List.of(1, 2),      // +10
                List.of(1, 2, 3, 4) // ignored
                                                );

        int score = calculateWinningScore(bonus, winner, stockPiles, 3);

        assertEquals(35, score);
    }

    /**
     * @Requires numOfPlayers may be 1
     * @Ensures returns bonus even for single-player scenario
     */
    @Test
    void worksWithSinglePlayerGame() {
        int bonus = 30;
        int winner = 0;

        List<List<Integer>> stockPiles = List.of(
                List.of(1, 2, 3)
                                                );

        int score = calculateWinningScore(bonus, winner, stockPiles, 1);

        assertEquals(30, score);
    }


    /**
     * @Requires two Player objects
     * @Ensures moveIsFromCurrentPlayer returns appropriate boolean comparisons
     */
    @Test
    void testmoveIsFromCurrentPlayer(){
        Player p1 = new Player();
        Player p2 = new Player();


        assertFalse(moveIsFromCurrentPlayer(p1,p2));
        assertTrue(moveIsFromCurrentPlayer(p1,p1));
        assertTrue(moveIsFromCurrentPlayer(p2,p2));

    }


    /**
     * @Requires hand list
     * @Ensures cardNotIn correctly identifies membership
     */
    @Test
    void testcardNotIn(){
        List<Integer> hand = List.of(1, 2, 3);

        assertTrue(cardNotIn(hand,4));
        assertTrue(cardNotIn(hand,-1));
        assertTrue(cardNotIn(hand,0));
        assertFalse(cardNotIn(hand,1));
        assertFalse(cardNotIn(hand,2));
        assertFalse(cardNotIn(hand,3));

    }



    /**
     * @Requires list provided
     * @Ensures indexIsOutOfBounds correctly identifies invalid indices
     */
    @Test
    void testIndexIsOutOfBounds(){
        List<Integer> hand = List.of(1, 2, 3);

        assertTrue(indexIsOutOfBounds(-1, hand));
        assertTrue(indexIsOutOfBounds(3,hand));
        assertTrue(indexIsOutOfBounds(4, hand));
        assertFalse(indexIsOutOfBounds(0,hand));
        assertFalse(indexIsOutOfBounds(1,hand));
        assertFalse(indexIsOutOfBounds(2,hand));
    }


    /**
     * @Requires building pile of COMPLETE_BUILDING_PILE_SIZE
     * @Ensures clearBuildingPileIfFull empties the pile when full
     */
    @Test
    void testClearBuildingPileIfFull(){
        List<Integer> buildingPile = new ArrayList<>();
        for (int i = 0; i < COMPLETE_BUILDING_PILE_SIZE; i++) {
            buildingPile.add(i);
        }
        clearBuildingPileIfFull(buildingPile);
        assertTrue(buildingPile.isEmpty());

    }


    /**
     * @Requires building pile smaller than COMPLETE_BUILDING_PILE_SIZE
     * @Ensures clearBuildingPileIfFull does not clear the pile
     */
    @Test
    void testClearBuildingPileIfFull2(){
        List<Integer> buildingPile = new ArrayList<>();
        int ogSize = COMPLETE_BUILDING_PILE_SIZE - 1;
        for (int i = 0; i < ogSize; i++) {
            buildingPile.add(i);
        }
        clearBuildingPileIfFull(buildingPile);

        assertFalse(buildingPile.isEmpty());
        assertEquals(ogSize, buildingPile.size());

    }


    /**
     * @Requires buildingPile and value to test
     * @Ensures cardToBePlayedIsInvalid returns false for valid play
     */
    @Test
    void testCardToBePlayedIsInvalidFalse(){
        List<Integer> buildingPile = Arrays.asList(3,2,1);

        assertFalse(cardToBePlayedIsInvalid(buildingPile, 4));

    }


    /**
     * @Requires buildingPile and values to test
     * @Ensures cardToBePlayedIsInvalid returns true for invalid plays
     */
    @Test
    void testCardToBePlayedIsInvalidTrue(){
        List<Integer> buildingPile = Arrays.asList(3,2,1);
        assertTrue(cardToBePlayedIsInvalid(buildingPile, 1));
        assertTrue(cardToBePlayedIsInvalid(buildingPile, 2));
        assertTrue(cardToBePlayedIsInvalid(buildingPile, 3));
        assertTrue(cardToBePlayedIsInvalid(buildingPile, 10));
        assertTrue(cardToBePlayedIsInvalid(buildingPile, 5));
        assertTrue(cardToBePlayedIsInvalid(buildingPile, -1));

    }


    /**
     * @Requires empty building pile
     * @Ensures correct behavior for LOWEST_CARD_VALUE and LOWEST_CARD_VALUE+1
     */
    @Test
    void testCardToBePlayedIsInvalidEmpty(){
        List<Integer> buildingPile = Arrays.asList();
        assertFalse(cardToBePlayedIsInvalid(buildingPile, LOWEST_CARD_VALUE));
        assertTrue(cardToBePlayedIsInvalid(buildingPile, LOWEST_CARD_VALUE+1));

    }


    /**
     * @Requires empty building pile
     * @Ensures SKIP_BO is always valid to play
     */
    @Test
    void testCardToBePlayedIsSkipBo(){
        List<Integer> buildingPile = Arrays.asList();
        assertFalse(cardToBePlayedIsInvalid(buildingPile, SKIP_BO_VALUE));

    }


    /**
     * @Requires drawPile with sufficient cards and empty hand
     * @Ensures refillHand fills up to MAX_DRAW and reduces drawPile accordingly
     */
    @Test
    void testRefillHandEmptyHand(){
        List<Integer> hand = new ArrayList<>();
        List<Integer> drawPile = new ArrayList<>(Arrays.asList(1,2,3,4,5,6));
        int drawPileNewSize  = drawPile.size()-  (MAX_DRAW - hand.size());
        refillHand(hand, drawPile);


        assertTrue(hand.size() == MAX_DRAW);
        assertTrue(drawPile.size() == drawPileNewSize);

    }

    /**
     * @Requires empty draw pile and empty hand
     * @Ensures refillHand leaves both lists empty
     */
    @Test
    void testRefillHandEmptyHand1(){
        List<Integer> hand = new ArrayList<>();
        List<Integer> drawPile = new ArrayList<>();
        refillHand(hand, drawPile);

        assertTrue(hand.size() == 0);
        assertTrue(drawPile.size() == 0);

    }






}