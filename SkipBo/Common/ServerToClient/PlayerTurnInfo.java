package SkipBo.Common.ServerToClient;

import SkipBo.Common.Player;
import SkipBo.Common.Utils;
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
        this.startingPlayerIndex = skipBo.startingPlayerIndex;
        this.gameID = skipBo.gameID;
        this.winningScore = skipBo.winningScore;
        this.winningPlayerIndex = skipBo.winningPlayerIndex;

        this.playerHand = List.copyOf(skipBo.playerHands.get(skipBo.playerList.indexOf(player)));
        this.playersVisibleStockPileCards = List.copyOf(skipBo.playersVisibleStockPileCards);
        this.playerList = List.copyOf(skipBo.playerList);
        this.buildingPiles = List.copyOf(skipBo.buildingPiles);
        this.discardPiles = List.copyOf(skipBo.discardPiles);
    }

    public PlayerTurnInfo(PlayerTurnInfo playerTurnInfo) {
        this.currentPlayerIndex = playerTurnInfo.currentPlayerIndex;
        this.startingPlayerIndex = playerTurnInfo.startingPlayerIndex;
        this.gameID = playerTurnInfo.gameID;
        this.winningScore = playerTurnInfo.winningScore;
        this.winningPlayerIndex = playerTurnInfo.winningPlayerIndex;

        this.playerHand = List.copyOf(playerTurnInfo.playerHand);
        this.playersVisibleStockPileCards = List.copyOf(playerTurnInfo.playersVisibleStockPileCards);
        this.playerList = List.copyOf(playerTurnInfo.playerList);
        this.buildingPiles = (List<List<Integer>>) Utils.deepCopy(playerTurnInfo.buildingPiles);
        this.discardPiles = (List<List<List<Integer>>>) Utils.deepCopy(playerTurnInfo.discardPiles);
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
