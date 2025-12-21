import java.util.List;

public class PlayerTurnInfo {
    public List<Integer> currentPlayerHand;
    public List<Integer> playersVisibleStockPileCards;
    public List<List<Integer>> buildingPiles;
    public List<List<List<Integer>>> discardPiles;

    public PlayerTurnInfo(SkipBo skipBo) {
        this.currentPlayerHand = skipBo.currentPlayerHand;
        this.playersVisibleStockPileCards = skipBo.playersVisibleStockPileCards;
        this.buildingPiles = skipBo.buildingPiles;
        this.discardPiles = skipBo.discardPiles;
    }
}
