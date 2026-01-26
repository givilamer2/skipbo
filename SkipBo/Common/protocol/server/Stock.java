package SkipBo.Common.protocol.server;

import SkipBo.Common.ServerToClient.PlayerTurnInfo;
import SkipBo.Common.protocol.Command;
import SkipBo.Common.protocol.common.Card;

/**
 * Server Command
 * Informs everyone about a new top card on someone stock pile
 */
public class Stock implements Command {

    public static final String COMMAND = serverSide.STOCK.toString();
    public String topCard;
    public String player;


    public Stock(PlayerTurnInfo playerTurnInfo) {
        var topCardInt = playerTurnInfo.playersVisibleStockPileCards.get(playerTurnInfo.topCardFilterIndex);
        this.topCard = Card.toStringRepr(topCardInt);
        this.player = playerTurnInfo.playerList.get(playerTurnInfo.handFilterIndex).getName();
    }
    
    @Override
    public String transformToProtocolString() {
        return COMMAND + SEPERATOR + player + SEPERATOR + (topCard == null ? "X": topCard);
    }
}
