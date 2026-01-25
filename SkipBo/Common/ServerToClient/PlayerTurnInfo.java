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

    public final PlayerMove playerMove;

    public final List<Integer> scores;
    public final List<Integer> remainingStockPileCards;
    public final int handFilterIndex;
    public final int topCardFilterIndex;

    /**
     * Create a CONFIDENTIAL PlayerTurnInfo by extracting state from the Skipbo game ONLY for the given player.
     *
     * @param skipBo             the game instance
     * @param targetedPlayer     the player to extract info for
     * @param playerMove
     * @param topCardFilterIndex
     * @requires skipBo != null
     * @requires troubleCausingPlayer != null
     * @ensures result != null
     */
    public PlayerTurnInfo(Skipbo skipBo, Player targetedPlayer, PlayerMove playerMove, int topCardFilterIndex) {
        this.currentPlayerIndex = skipBo.currentPlayerIndex;
        this.startingPlayerIndex = skipBo.startingPlayerIndex;
        this.gameID = skipBo.gameID;


        this.handFilterIndex = skipBo.playerList.indexOf(targetedPlayer);
        this.playerHand = List.copyOf(skipBo.playerHands.get(handFilterIndex)); //only sends the hand to targetedPlayer


        this.scores = List.copyOf(skipBo.scores);

        this.playersVisibleStockPileCards = skipBo.getVisibleStockPileCards();
        this.playerList = List.copyOf(skipBo.playerList);
        this.buildingPiles = List.copyOf(skipBo.buildingPiles);
        this.discardPiles = List.copyOf(skipBo.discardPiles);
        this.remainingStockPileCards = skipBo.getRemainingStockPileCards();

        this.topCardFilterIndex = topCardFilterIndex;
        this.playerMove = playerMove;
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
        this.handFilterIndex = playerTurnInfo.handFilterIndex;
        this.playerMove = playerTurnInfo.playerMove;

        this.topCardFilterIndex = playerTurnInfo.topCardFilterIndex;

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
