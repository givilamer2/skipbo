package SkipBo.Common.protocol.server;

import SkipBo.Common.ServerToClient.PlayerTurnInfo;
import SkipBo.Common.protocol.Command;
import SkipBo.Common.protocol.common.Card;

import java.util.List;

/**
 * Server Command
 * Informs a specific player about the cards in their hand
 */
public class Hand implements Command {

    public static final String COMMAND = "HAND";
    public List<String> cards;


    public Hand(PlayerTurnInfo playerTurnInfo) {
        this.cards = playerTurnInfo.playerHand.stream().map(Card::toStringRepr).toList();
    }
    
    @Override
    public String transformToProtocolString() {
        return COMMAND + SEPERATOR + String.join(LIST_SEPERATOR, cards);
    }
}
