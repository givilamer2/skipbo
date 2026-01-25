package SkipBo.Common.protocol.common;

public class Card {

    final int cardValue;

    public Card(int cardValue) {
        this.cardValue = cardValue;
    }


    @Override
    public String toString() {
        return toStringRepr(this.cardValue);
    }

    public static String toStringRepr(int cardValue){
        if(cardValue == 0) return "SB";
        else return "" + cardValue;
    }

}
