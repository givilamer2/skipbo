package SkipBo.Client.Computer;

import SkipBo.Client.Interfaces.ClientController_Interface;
import SkipBo.Client.ClientModel;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.Enums.PlayerMoveType;
import SkipBo.Common.Enums.GameEvent;
import SkipBo.Common.ServerToClient.ServerPayload;
import SkipBo.Common.Utils;
import SkipBo.Common.protocol.Command;
import SkipBo.Common.protocol.server.Welcome;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ComputerPlayerTest implements ClientController_Interface {


    private PlayerMove lastPlayerMove;
    private PrintStream originalOut = System.out;
    private ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    ComputerPlayer bot;
    ClientModel m;


    /**
     * @Requires none
     * @Ensures bot and model are setup and System.out is redirected to capture output
     */
    @BeforeEach
    void setup(){
        bot = new ComputerPlayer(this, true);
        m =  new ClientModel(bot.getPlayer());
        m.gameID = Utils.generateUUID("asdqwe");
        bot.onStateChanged(m);
        //capture bot messages into buffer
        System.setOut(new PrintStream(buffer));
    }

    /**
     * @Requires System.out previously redirected
     * @Ensures System.out is restored to its original stream
     */
    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    /**
     * @Requires none
     * @Ensures placeholder test does not throw
     */
    @Test
    void printsMessage() {


//
//        String output = buffer.toString();
//        assertTrue(output.contains("expected message"));
    }


    /**
     * @Requires bot has been instantiated in setup()
     * @Ensures bot instance is non-null
     */
    @Test
    void getPlayer() {
        Assertions.assertNotNull(bot);
    }

    /**
     * @Requires none
     * @Ensures handleServerMessage executes without throwing
     */
    @Test
    void handleServerMessage() {
        bot.handleServerMessage("Server message");
    }

    /**
     * @Requires none
     * @Ensures bot handles GAME_OVER and prints a shutdown message
     */
    @Test
    void handleShutDown() {

        bot.handleShutDown(GameEvent.GAME_OVER);
        assertFalse(buffer.toString().isBlank());

    }

    /**
     * @Requires none
     * @Ensures startPlayer triggers bot start behavior without throwing
     */
    @Test
    void startPlayer() {
        bot.startPlayer();
    }

    /**
     * @Requires client model state set to valid non-ending turn state
     * @Ensures a DISCARD PlayerMove is sent for the configured hand and discard piles
     */
    @Test
    void handleNonEndingGameEvent() {
        m.yourHand = new ArrayList<>(List.of(5));
        m.playersDiscardPiles = new ArrayList<>();
        m.playersDiscardPiles.add(new ArrayList<>());

        m.yourPlayerIndex = 0;

        bot.handleNonEndingGameEvent(GameEvent.TURN_STARTED);
        var expected = new PlayerMove(m.playerYou.playerID, PlayerMoveType.END_TURN);

        assertEquals(expected, lastPlayerMove);

    }

    /**
     * @Requires none
     * @Ensures bot sends a CHAT PlayerMove
     */
    @Test
    void sendRandomMessage() {

        bot.sendRandomMessage();
        var expected = PlayerMoveType.CHAT;
        assertEquals(PlayerMoveType.CHAT, lastPlayerMove.playerMoveType());
    }

    /**
     * @Requires none
     * @Ensures handling chat from others results in a CHAT PlayerMove being sent
     */
    @Test
    void handleChatFromOthers() {
        bot.handleChatFromOthers("");
        var expected = PlayerMoveType.CHAT;
        assertEquals(PlayerMoveType.CHAT, lastPlayerMove.playerMoveType());
    }

    /**
     * @Requires none
     * @Ensures handling chat from you executes without throwing
     */
    @Test
    void handleChatFromYou() {
        bot.handleChatFromYou("");
    }

    /**
     * @Requires none
     * @Ensures onStateChanged executes without throwing for this test
     */
    @Test
    void onStateChanged() {
    }

    @Override
    public void handleServerCommand(Command serverCommand) {} //ignore lul

    /**
     * @Requires playerMove != null
     * @Ensures lastPlayerMove is set to the provided PlayerMove
     */
    @Override
    public void sendPlayerMove(PlayerMove playerMove) {
        lastPlayerMove = playerMove;
    }

    /**
     * @Requires not used in test harness
     * @Ensures no-op
     */
    @Override
    public void killEverything(GameEvent gameEvent) {} //ignore

    /**
     * @Requires not used in test harness
     * @Ensures no-op
     */
    @Override
    public void handleServerPayload(ServerPayload serverPayload) {} //ignore

    @Override
    public void handleWelcome(Welcome welcome) {

    }
}