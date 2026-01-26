package SkipBo.Common.protocol;

import SkipBo.Common.Enums.GameEvent;
import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.PlayerTurnInfo;
import SkipBo.Common.ServerToClient.ServerPayload;
import SkipBo.Common.protocol.common.Feature;
import SkipBo.Common.protocol.server.Welcome;
import SkipBo.Server.Skipbo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static SkipBo.Common.Enums.GameEvent.*;
import static SkipBo.Common.protocol.ProtocolTranslationLayer.fromServerProtocol;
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
        PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipbo, player, null, -1);

        ServerPayload serverPayload = new ServerPayload(GameEvent.HAND, playerTurnInfo);

        String protocolString = ProtocolTranslationLayer.toServerProtocol(serverPayload);
        String expectedString = "HAND~SB,1,2,3";

        assertEquals(expectedString, protocolString);
    }

    @Test
    void startTester() {
        PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipbo, player, null, -1);


        ServerPayload serverPayload = new ServerPayload(GameEvent.GAME_STARTED, playerTurnInfo);

        String protocolString = ProtocolTranslationLayer.toServerProtocol(serverPayload);

        String expectedString = "START~player1,player2";

        assertEquals(expectedString, protocolString);
    }


    @Test
    void stockTesterSkipBo() {
        skipbo.stockPiles.get(playerIndex).set(0, 0);

        PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipbo, player, null, playerIndex);


        ServerPayload serverPayload = new ServerPayload(GameEvent.STOCK, playerTurnInfo);

        String protocolString = ProtocolTranslationLayer.toServerProtocol(serverPayload);

        String expectedString = "STOCK~player1~SB";

        assertEquals(expectedString, protocolString);
    }


    @Test
    void stockTester2() {
        skipbo.stockPiles.get(playerIndex).set(0, 2);

        PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipbo, player, null, playerIndex);


        ServerPayload serverPayload = new ServerPayload(GameEvent.STOCK, playerTurnInfo);

        String protocolString = ProtocolTranslationLayer.toServerProtocol(serverPayload);

        String expectedString = "STOCK~player1~2";

        assertEquals(expectedString, protocolString);
    }


    @Test
    void stockTesterYourTurn() {

        skipbo.currentPlayerIndex = 0;
        PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipbo, player, null, -1);


        ServerPayload serverPayload = new ServerPayload(GameEvent.TURN_STARTED, playerTurnInfo);

        String protocolString = ProtocolTranslationLayer.toServerProtocol(serverPayload);

        String expectedString = "TURN~player1";
        assertEquals(expectedString, protocolString);
    }


    @Test
    void stockTesterOpponentTurn() {

        skipbo.currentPlayerIndex = 0;
        PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipbo, player, null, -1);


        ServerPayload serverPayload = new ServerPayload(GameEvent.TURN_STARTED, playerTurnInfo);

        String protocolString = ProtocolTranslationLayer.toServerProtocol(serverPayload);

        String expectedString = "TURN~player1";
        assertEquals(expectedString, protocolString);
    }


    @Test
    void roundOverTester() {

        skipbo.scores.set(0, 1);
        skipbo.scores.set(1, 4);
        skipbo.currentPlayerIndex = 0;
        PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipbo, player, null, -1);


        ServerPayload serverPayload = new ServerPayload(GameEvent.ROUND_OVER, playerTurnInfo);

        String protocolString = ProtocolTranslationLayer.toServerProtocol(serverPayload);

        String expectedString = "ROUND~player1.1,player2.4";
        assertEquals(expectedString, protocolString);
    }


    @Test
    void gameOverTester() {

        skipbo.scores.set(0, 1);
        skipbo.scores.set(1, 4);
        skipbo.currentPlayerIndex = 0;
        PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipbo, player, null, -1);


        ServerPayload serverPayload = new ServerPayload(GameEvent.GAME_OVER, playerTurnInfo);

        String protocolString = ProtocolTranslationLayer.toServerProtocol(serverPayload);

        String expectedString = "WINNER~player1.1,player2.4";
        assertEquals(expectedString, protocolString);
    }

    @Test
    void Table_Tester() {

        skipbo.buildingPiles.get(0).add(0);
        skipbo.buildingPiles.get(1).add(5);
        skipbo.buildingPiles.get(2).add(3);
        skipbo.buildingPiles.get(3).add(11);


        skipbo.stockPiles.get(playerIndex).set(0, 0);
        skipbo.stockPiles.get(playerIndex2).set(0, 1);

        skipbo.discardPiles.get(playerIndex).get(0).add(3);
        skipbo.discardPiles.get(playerIndex).get(1).add(3);
        skipbo.discardPiles.get(playerIndex).get(3).add(2);
        skipbo.discardPiles.get(playerIndex2).get(0).add(7);
        skipbo.discardPiles.get(playerIndex2).get(2).add(7);
        skipbo.discardPiles.get(playerIndex2).get(3).add(10);


        skipbo.currentPlayerIndex = 0;
        PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipbo, player, null, -1);
        ServerPayload serverPayload = new ServerPayload(GameEvent.TABLE, playerTurnInfo);
        String protocolString = ProtocolTranslationLayer.toServerProtocol(serverPayload);

        String expectedString = "TABLE~SB.5.3.11~player1.SB.3.3.X.2,player2.1.7.X.7.10";
        assertEquals(expectedString, protocolString);

    }



    @Test
    void INVALID_MOVE_TESTER() {

        skipbo.currentPlayerIndex = 0;
        PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipbo, player, null, -1);

        for (GameEvent invalidMoveGameEvent : List.of(NOT_YOUR_TURN, DISCARD_PILE_IS_EMPTY, INVALID_CARD_FOR_BUILDING_PILE, CANNOT_DISCARD_TWICE, CANNOT_END_TURN_WITHOUT_DISCARDING)) {
            ServerPayload serverPayload = new ServerPayload(invalidMoveGameEvent, playerTurnInfo);
            String protocolString = ProtocolTranslationLayer.toServerProtocol(serverPayload);
            String expectedString = "ERROR~206";
            assertEquals(expectedString, protocolString);
        }

    }

    @Test
    void COMMAND_NOT_ALLOWED_TESTER() {

        skipbo.currentPlayerIndex = 0;
        PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipbo, player, null, -1);

        for (GameEvent invalidMoveGameEvent : List.of(UNSUPPORTED_MOVE_TYPE)) {
            ServerPayload serverPayload = new ServerPayload(invalidMoveGameEvent, playerTurnInfo);
            String protocolString = ProtocolTranslationLayer.toServerProtocol(serverPayload);
            String expectedString = "ERROR~205";
            assertEquals(expectedString, protocolString);
        }

    }


    @Test
    void INVALID_ARGUMENT_TESTER() {

        skipbo.currentPlayerIndex = 0;
        PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipbo, player, null, -1);

        for (GameEvent invalidMoveGameEvent : List.of(INDEX_OUT_OF_BOUNDS, CARD_VALUE_NOT_FOUND)) {
            ServerPayload serverPayload = new ServerPayload(invalidMoveGameEvent, playerTurnInfo);
            String protocolString = ProtocolTranslationLayer.toServerProtocol(serverPayload);
            String expectedString = "ERROR~003";
            assertEquals(expectedString, protocolString);
        }

    }


    @Test
    void PLAYER_DISCONNECTED_TESTER() {

        skipbo.currentPlayerIndex = 0;
        PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipbo, player, null, -1);

        for (GameEvent invalidMoveGameEvent : List.of(CLIENT_DISCONNECTED)) {
            ServerPayload serverPayload = new ServerPayload(invalidMoveGameEvent, playerTurnInfo);
            String protocolString = ProtocolTranslationLayer.toServerProtocol(serverPayload);
            String expectedString = "ERROR~103";
            assertEquals(expectedString, protocolString);
        }

    }



    @Test
    void INVALID_COMMAND_TESTER() {

        skipbo.currentPlayerIndex = 0;
        PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipbo, player, null, -1);

        for (GameEvent invalidMoveGameEvent : List.of(INVALID_PAYLOAD)) {
            ServerPayload serverPayload = new ServerPayload(invalidMoveGameEvent, playerTurnInfo);
            String protocolString = ProtocolTranslationLayer.toServerProtocol(serverPayload);
            String expectedString = "ERROR~204";
            assertEquals(expectedString, protocolString);
        }

    }


    @Test
    void serverTranslationHandTester() {
        String protocol = "HAND~1.2.3.4.SB";
        assertEquals(protocol, fromServerProtocol(protocol).transformToProtocolString());
    }



    @Test
    void serverTranslationWelcomeTester() {

//        var welcome = new Welcome("test", new Feature[] {Feature.LOBBY, Feature.CHAT});
//        System.out.println(welcome.transformToProtocolString());



        String protocol = "WELCOME~test~C,L";
        Command command = fromServerProtocol(protocol);
        String actual = command.transformToProtocolString();
        assertEquals(protocol, actual);
    }






}