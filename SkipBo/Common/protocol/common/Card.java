package SkipBo.Common.protocol.common;

public class Card {

    public static String toStringRepr(int cardValue){
        if(cardValue == 0) return "SB";
        else return "" + cardValue;
    }

    public static int fromProtocol(String protocolCard){
        if(protocolCard.equals("SB")) return 0;
        else return Integer.parseInt(protocolCard);
    }
}
