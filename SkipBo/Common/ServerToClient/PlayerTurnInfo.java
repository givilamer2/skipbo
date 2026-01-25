package SkipBo.Common.ServerToClient;

import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.Player;
import SkipBo.Common.Utils;
import SkipBo.Server.Skipbo;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;


/**
 * returns an immutable representation of skipbo data
 */
public class PlayerTurnInfo implements Serializable {
    public final List<Integer> playerHand;
    public final List<Integer> playersVisibleStockPileCards;
    public final List<List<Integer>> buildingPiles;
    public final List<List<List<Integer>>> discardPiles;
    public final List<Player> playerList;

    public final int startingPlayerIndex;
    public final int currentPlayerIndex;
    public final UUID gameID;

    public final PlayerMove lastPlayerMove;

    public final List<Integer> scores;
    public final List<Integer> remainingStockPileCards;
    public final int targetedPlayerIndex;

    /**
     * Create a PlayerTurnInfo by extracting state from the Skipbo game for the given player.
     *
     * @param skipBo the game instance
     * @param playerInfo the player to extract info for
     * @requires skipBo != null
     * @requires playerInfo != null
     * @ensures \result != null
     */
    public PlayerTurnInfo(Skipbo skipBo, Player playerInfo) {
        this.currentPlayerIndex = skipBo.currentPlayerIndex;
        this.startingPlayerIndex = skipBo.startingPlayerIndex;
        this.gameID = skipBo.gameID;

        this.targetedPlayerIndex = skipBo.playerList.indexOf(playerInfo);

        this.scores = List.copyOf(skipBo.scores);
        this.playerHand = List.copyOf(skipBo.playerHands.get(targetedPlayerIndex));
        this.playersVisibleStockPileCards = skipBo.getVisibleStockPileCards();
        this.playerList = List.copyOf(skipBo.playerList);
        this.buildingPiles = List.copyOf(skipBo.buildingPiles);
        this.discardPiles = List.copyOf(skipBo.discardPiles);
        this.remainingStockPileCards = skipBo.getRemainingStockPileCards();
    }

    /**
     * Copy constructor for PlayerTurnInfo.
     *
     * @param playerTurnInfo the info to copy
     * @requires playerTurnInfo != null
     * @ensures \result != null
     */
    public PlayerTurnInfo(PlayerTurnInfo playerTurnInfo) {
        this.currentPlayerIndex = playerTurnInfo.currentPlayerIndex;
        this.startingPlayerIndex = playerTurnInfo.startingPlayerIndex;
        this.gameID = playerTurnInfo.gameID;
        this.targetedPlayerIndex = playerTurnInfo.targetedPlayerIndex;

        this.scores = (playerTurnInfo.scores == null) ? null : List.copyOf(playerTurnInfo.scores);
        this.playerHand = (playerTurnInfo.playerHand == null) ? null : List.copyOf(playerTurnInfo.playerHand);
        this.playersVisibleStockPileCards = (playerTurnInfo.playersVisibleStockPileCards == null) ? null : List.copyOf(playerTurnInfo.playersVisibleStockPileCards);
        this.playerList = (playerTurnInfo.playerList == null) ? null : List.copyOf(playerTurnInfo.playerList);
        this.buildingPiles = (playerTurnInfo.buildingPiles == null) ? null : (List<List<Integer>>) Utils.deepCopy(playerTurnInfo.buildingPiles);
        this.discardPiles = (playerTurnInfo.discardPiles == null) ? null : (List<List<List<Integer>>>) Utils.deepCopy(playerTurnInfo.discardPiles);
        this.remainingStockPileCards =  (playerTurnInfo.remainingStockPileCards == null) ? null : List.copyOf(playerTurnInfo.remainingStockPileCards);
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
