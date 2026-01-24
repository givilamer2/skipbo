package SkipBo.Common.protocol.common.position;

import SkipBo.Common.protocol.Command;
import SkipBo.Common.protocol.common.Card;

public class HandPosition implements Position {

    private final static String REP = "H";
    private Card card;

    public HandPosition(Card card){
        this.card = card;
    }

    public String toString(){
        return REP + Command.VALUE_SEPERATOR + (card == null ? "X" : card.toString());
    }
}
