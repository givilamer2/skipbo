import java.io.Serializable;
import java.util.List;

public class PlayerTurnInfo implements Serializable {
    public final List<Integer> playerHand;
    public final List<Integer> playersVisibleStockPileCards;
    public final List<List<Integer>> buildingPiles;
    public final List<List<List<Integer>>> discardPiles;

    public PlayerTurnInfo(SkipBo skipBo, Player player) {
        this.playerHand = skipBo.playerHands.get(skipBo.playerList.indexOf(player));
        this.playersVisibleStockPileCards = skipBo.playersVisibleStockPileCards;
        this.buildingPiles = skipBo.buildingPiles;
        this.discardPiles = skipBo.discardPiles;
    }
}
