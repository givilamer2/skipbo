package SkipBo.Client.Computer;

import SkipBo.Client.ClientController_Interface;
import SkipBo.Client.ClientModel;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.ClientToServer.PlayerMoveType;
import SkipBo.Common.GameEvent;
import SkipBo.Common.ServerToClient.ServerPayload;
import SkipBo.Common.Utils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ComputerPlayerTest implements ClientController_Interface {


    private PlayerMove lastPlayerMove;
    private PrintStream originalOut = System.out;
    private ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    ComputerPlayer bot;
    ClientModel m;


    @BeforeEach
    void setup(){
        bot = new ComputerPlayer(this, true);
        m =  new ClientModel(bot.getPlayer());
        m.gameID = Utils.generateUUID("asdqwe");
        bot.onStateChanged(m);
        //capture bot messages into buffer
        System.setOut(new PrintStream(buffer));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    @Test
    void printsMessage() {


//
//        String output = buffer.toString();
//        assertTrue(output.contains("expected message"));
    }


    @Test
    void getPlayer() {
        Assertions.assertNotNull(bot);
    }

    @Test
    void handleServerMessage() {
        bot.handleServerMessage("Server message");
    }

    @Test
    void handleShutDown() {

        bot.handleShutDown(GameEvent.GAME_OVER);
        assertFalse(buffer.toString().isBlank());

    }

    @Test
    void startPlayer() {
        bot.startPlayer();
    }

    @Test
    void handleNonEndingGameEvent() {
        m.yourHand = new ArrayList<>(List.of(5));
        m.playersDiscardPiles = new ArrayList<>();
        m.playersDiscardPiles.add(new ArrayList<>());

        m.yourPlayerIndex = 0;

        bot.handleNonEndingGameEvent(GameEvent.YOUR_TURN);
        var expected = new PlayerMove(m.playerYou.playerID, PlayerMoveType.DISCARD, List.of(5, 0));

        assertEquals(expected, lastPlayerMove);

    }

    @Test
    void sendRandomMessage() {

        bot.sendRandomMessage();
        var expected = PlayerMoveType.CHAT;
        assertEquals(PlayerMoveType.CHAT, lastPlayerMove.playerMoveType());
    }

    @Test
    void handleChatFromOthers() {
        bot.handleChatFromOthers("");
        var expected = PlayerMoveType.CHAT;
        assertEquals(PlayerMoveType.CHAT, lastPlayerMove.playerMoveType());
    }

    @Test
    void handleChatFromYou() {
        bot.handleChatFromYou("");
    }

    @Test
    void onStateChanged() {
    }

    @Override
    public void sendPlayerMove(PlayerMove playerMove) {
        lastPlayerMove = playerMove;
    }

    @Override
    public void killEverything(GameEvent gameEvent) {} //ignore

    @Override
    public void handleServerPayload(ServerPayload serverPayload) {} //ignore
}