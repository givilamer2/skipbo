package SkipBo.Common.protocol;

import SkipBo.Common.Enums.GameEvent;
import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.PlayerTurnInfo;
import SkipBo.Common.ServerToClient.ServerPayload;
import SkipBo.Server.Skipbo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ServerProtocolTranslationLayerTester {

    Skipbo skipbo;
    Player player = new Player("player1");
    Player player2 = new Player("player2");
    int playerIndex;
    int playerIndex2;

    @BeforeEach
    void setup(){
        skipbo = new Skipbo(List.of(player, player2));
        playerIndex = skipbo.playerList.indexOf(player);
        playerIndex2 = skipbo.playerList.indexOf(player2);
    }

    @Test
    void handTester() {
        var testHand = List.of(0, 1, 2, 3);
        skipbo.playerHands.set(playerIndex, testHand);
        PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipbo, player);

        ServerPayload serverPayload = new ServerPayload(GameEvent.HAND, playerTurnInfo);

        String protocolString = ProtocolTranslationLayer.toProtocol(serverPayload);
        String expectedString = "HAND~SB,1,2,3";

        assertEquals(expectedString, protocolString);
    }

    @Test
    void startTester() {
        PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipbo, player);


        ServerPayload serverPayload = new ServerPayload(GameEvent.GAME_STARTED, playerTurnInfo);

        String protocolString = ProtocolTranslationLayer.toProtocol(serverPayload);

        String expectedString = "START~player1,player2";

        assertEquals(expectedString, protocolString);
    }


    @Test
    void stockTesterSkipBo() {
        skipbo.stockPiles.get(playerIndex).set(0, 0);

        PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipbo, player);


        ServerPayload serverPayload = new ServerPayload(GameEvent.STOCK, playerTurnInfo);

        String protocolString = ProtocolTranslationLayer.toProtocol(serverPayload);

        String expectedString = "STOCK~player1~SB";

        assertEquals(expectedString, protocolString);
    }


    @Test
    void stockTester2() {
        skipbo.stockPiles.get(playerIndex).set(0, 2);

        PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipbo, player);


        ServerPayload serverPayload = new ServerPayload(GameEvent.STOCK, playerTurnInfo);

        String protocolString = ProtocolTranslationLayer.toProtocol(serverPayload);

        String expectedString = "STOCK~player1~2";

        assertEquals(expectedString, protocolString);
    }


    @Test
    void stockTesterYourTurn() {

        skipbo.currentPlayerIndex = 0;
        PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipbo, player);


        ServerPayload serverPayload = new ServerPayload(GameEvent.YOUR_TURN, playerTurnInfo);

        String protocolString = ProtocolTranslationLayer.toProtocol(serverPayload);

        String expectedString = "TURN~player1";
        assertEquals(expectedString, protocolString);
    }


    @Test
    void stockTesterOpponentTurn() {

        skipbo.currentPlayerIndex = 0;
        PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipbo, player);


        ServerPayload serverPayload = new ServerPayload(GameEvent.OPPONENT_TURN, playerTurnInfo);

        String protocolString = ProtocolTranslationLayer.toProtocol(serverPayload);

        String expectedString = "TURN~player1";
        assertEquals(expectedString, protocolString);
    }

}