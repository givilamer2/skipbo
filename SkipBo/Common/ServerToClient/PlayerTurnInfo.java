package SkipBo.Common.ServerToClient;

import SkipBo.Common.Player;
import SkipBo.Server.ServerModel;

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

    public PlayerTurnInfo(ServerModel serverModel, Player player) {
        this.currentPlayerIndex = serverModel.currentPlayerIndex;
        this.playerHand = serverModel.playerHands.get(serverModel.playerList.indexOf(player));
        this.playersVisibleStockPileCards = serverModel.playersVisibleStockPileCards;
        this.buildingPiles = serverModel.buildingPiles;
        this.discardPiles = serverModel.discardPiles;
        this.startingPlayerIndex = serverModel.startingPlayerIndex;
        this.playerList = serverModel.playerList;
        this.gameID = serverModel.gameID;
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
