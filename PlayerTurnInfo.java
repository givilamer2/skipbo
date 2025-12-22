import java.util.List;

public class PlayerTurnInfo{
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

    public PlayerTurnInfo() {
        var temp = List.of(1,2,3);
        this.currentPlayerHand = temp;
        this.playersVisibleStockPileCards = temp;
        this.buildingPiles = null;
        this.discardPiles = null;
    }
}
