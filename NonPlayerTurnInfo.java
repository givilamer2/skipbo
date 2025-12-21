import java.util.List;

public class NonPlayerTurnInfo {

    public List<Integer> playersVisibleStockPileCards;
    public List<List<Integer>> buildingPiles;
    public List<List<List<Integer>>> discardPiles;

    public NonPlayerTurnInfo(SkipBo skipBo) {
        this.playersVisibleStockPileCards = skipBo.playersVisibleStockPileCards;
        this.buildingPiles = skipBo.buildingPiles;
        this.discardPiles = skipBo.discardPiles;
    }
}
