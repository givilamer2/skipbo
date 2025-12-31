package SkipBoTest;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static SkipBo.Server.SkipBoModel.*;
import SkipBo.Server.SkipBoModel;
import static org.junit.jupiter.api.Assertions.*;
class SkipBoModelTest {
    
    
    private final int lowest = SkipBoModel.LOWEST_CARD_VALUE;
    private final int joker = SkipBoModel.SKIP_BO_VALUE;

    @Test
    void testGetBuildingPileTopCardSupposedValue() {
        List<Integer> listToTest = Arrays.asList(3, 2, 1);
        int correctFirst = 3;
        assertEquals(correctFirst, getBuildingPileTopCardSupposedValue(listToTest));
    }

    @Test
    void testGetBuildingPileTopCardSupposedValue2() {
        List<Integer> listToTest = Arrays.asList(joker, 2, 1);
        int correctFirst = 3;
        assertEquals(correctFirst, getBuildingPileTopCardSupposedValue(listToTest));
    }

    @Test
    void testGetBuildingPileTopCardSupposedValue3() {
        List<Integer> listToTest = Arrays.asList(joker, joker, 1);
        int correctFirst = 3;
        assertEquals(correctFirst, getBuildingPileTopCardSupposedValue(listToTest));
    }

    @Test
    void testGetBuildingPileTopCardSupposedValue4() {
        List<Integer> listToTest = Arrays.asList(joker, joker, joker);
        int correctFirst = lowest  + listToTest.size()  -1;
        assertEquals(correctFirst, getBuildingPileTopCardSupposedValue(listToTest));
    }


    @Test
    void testGetBuildingPileTopCardSupposedValue5() {
        List<Integer> listToTest = Arrays.asList(joker, joker);
        int correctFirst = lowest  + listToTest.size()  -1;
        assertEquals(correctFirst, getBuildingPileTopCardSupposedValue(listToTest));
    }

    @Test
    void testGetBuildingPileTopCardSupposedValue6() {
        List<Integer> listToTest = Arrays.asList(joker);
        int correctFirst = lowest  + listToTest.size()  -1;
        assertEquals(correctFirst, getBuildingPileTopCardSupposedValue(listToTest));
    }


    @Test
    void testGetBuildingPileTopCardSupposedValue7() {
        List<Integer> listToTest = Arrays.asList(joker,3);
        int correctFirst = 4;
        assertEquals(correctFirst, getBuildingPileTopCardSupposedValue(listToTest));
    }


    @Test
    void testGetBuildingPileTopCardSupposedValue8() {
        List<Integer> listToTest = Arrays.asList(1);
        int correctFirst = 1;
        assertEquals(correctFirst, getBuildingPileTopCardSupposedValue(listToTest));
    }


}