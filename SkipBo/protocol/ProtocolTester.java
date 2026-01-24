package SkipBo.protocol;

import SkipBo.protocol.client.Play;
import SkipBo.protocol.common.Card;
import SkipBo.protocol.common.position.HandPosition;
import SkipBo.protocol.common.position.NumberedPilePosition;

import java.net.ProtocolException;

public class ProtocolTester {
    public static void main (String[] args) throws ProtocolException {

        Command play = new Play(
            new HandPosition(new Card(2)),
            new NumberedPilePosition(NumberedPilePosition.Pile.BUILDING_PILE, 0)
        );
        System.out.println("Line: " + play.transformToProtocolString());
    }
}
