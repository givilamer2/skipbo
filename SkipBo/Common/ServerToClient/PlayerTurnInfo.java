package SkipBo.Common.ServerToClient;

import SkipBo.Common.Player;
import SkipBo.Server.SkipBo;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

public class PlayerTurnInfo implements Serializable {
    public final List<Integer> playerHand;
    public final List<Integer> playersVisibleStockPileCards;
    public final List<List<Integer>> buildingPiles;
    public final List<List<List<Integer>>> discardPiles;

    public final List<Player> playerList;
    public final int startingPlayerIndex;
    public final int currentPlayerIndex;
    public final UUID gameID;

    public final int winningScore;
    public final int winningPlayerIndex;

    public PlayerTurnInfo(SkipBo skipBo, Player player) {
        this.currentPlayerIndex = skipBo.currentPlayerIndex;
        this.playerHand = skipBo.playerHands.get(skipBo.playerList.indexOf(player));
        this.playersVisibleStockPileCards = skipBo.playersVisibleStockPileCards;
        this.buildingPiles = skipBo.buildingPiles;
        this.discardPiles = skipBo.discardPiles;
        this.startingPlayerIndex = skipBo.startingPlayerIndex;
        this.playerList = skipBo.playerList;
        this.gameID = skipBo.gameID;
        this.winningScore = skipBo.winningScore;
        this.winningPlayerIndex = skipBo.winningPlayerIndex;
    }


    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("PlayerTurnInfo{");
        sb.append("playerHand=").append(playerHand);
        sb.append(", playersVisibleStockPileCards=").append(playersVisibleStockPileCards);
        sb.append(", buildingPiles=").append(buildingPiles);
        sb.append(", discardPiles=").append(discardPiles);
        sb.append(", playerList=").append(playerList);
        sb.append(", startingPlayerIndex=").append(startingPlayerIndex);
        sb.append(", currentPlayerIndex=").append(currentPlayerIndex);
        sb.append('}');
        return sb.toString();
    }
}
