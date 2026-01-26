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

    public static final String COMMAND = serverSide.HAND.toString();
    public String[] cards;


    public Hand(PlayerTurnInfo playerTurnInfo) {
        this.cards = playerTurnInfo.playerHand.stream().map(Card::toStringRepr).toArray(String[]::new);
    }


    //translation logic here
    public Hand(ProtocolArgsWrapper protocolArgs) {
        String[] args = protocolArgs.args();
        if (args.length != 1) throw new RuntimeException();
        this.cards = args[0].split(LIST_SEPERATOR);
    }

    
    @Override
    public String transformToProtocolString() {
        return COMMAND + SEPERATOR + String.join(LIST_SEPERATOR, cards);
    }
}
