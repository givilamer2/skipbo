package SkipBo.Client.Computer;

import SkipBo.Client.*;
import SkipBo.Client.Interfaces.ClientController_Interface;
import SkipBo.Client.Interfaces.ClientModelObserver;
import SkipBo.Client.Interfaces.SkipBoPlayer;
import SkipBo.Common.ANSI;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.Player;
import SkipBo.Common.Enums.GameEvent;
import SkipBo.Common.Enums.PlayerMoveType;
import SkipBo.Common.Utils;
import SkipBo.Common.protocol.Command;
import SkipBo.Common.protocol.server.Hand;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class ComputerPlayer implements SkipBoPlayer, ClientModelObserver {

    private final Player bot;
    private final ClientController_Interface clientController;
    private ClientModel m;

    private static long MIN_INTERVAL_MS = 90*1000; //min message interval
    private long lastSentTime = 0;
    private int chat_message_delay_ms = 4000;

    private final boolean muteMoveMessages;

    /**
     * Create a computer player bound to the given controller.
     * @param clientController controller to send moves through
     * @param muteMoveMessages whether to suppress move debug messages
     * @requires clientController != null
     * @ensures this.bot != null
     */
    public ComputerPlayer(ClientController_Interface clientController, boolean muteMoveMessages) {
        this.clientController = clientController;
        this.muteMoveMessages = muteMoveMessages;
        this.bot = new Player(true);
    }


    @Override
    public Player getPlayer() {
        return bot;
    }

    @Override
    public void handleServerMessage(String message) {
    }

    /**
     * Handle shutdown by printing a message and interrupting the thread.
     * @param networkError shutdown reason
     * @requires networkError != null
     */
    @Override
    public void handleShutDown(GameEvent networkError) {
        botPrint(ANSI.RED + networkError + ANSI.RESET);
        Thread.currentThread().interrupt();
    }

    @Override
    public void startPlayer() {
    }

    /**
     * React to non-ending game events (AI move decisions happen here).
     * @param gameEvent event to handle
     * @requires gameEvent != null
     */
    @Override
    public void handleNonEndingGameEvent(GameEvent gameEvent) {
        switch (gameEvent) {
            case TURN_STARTED -> {
                if(m.currentPlayerIndex != m.yourPlayerIndex) return;

                //analyse game

                //always play top card first if possible
                //then play any valid card from hand

                //discard highest card
                if (m !=null && m.yourHand != null && !m.yourHand.isEmpty()) {
                    int highestCardValue = Collections.max(m.yourHand);
                    int chosenDiscardPileIndex = -1; //be default
                    for (int i = 0; i < m.playersDiscardPiles.get(m.yourPlayerIndex).size(); i++) {
                        List<Integer> discardPile = m.playersDiscardPiles.get(m.yourPlayerIndex).get(i);
                        if (!discardPile.isEmpty() && discardPile.getFirst() == highestCardValue ) {
                            chosenDiscardPileIndex = i;
                            break;
                        }
                    }
                    if (chosenDiscardPileIndex == -1) {
                        for (int i = 0; i < m.playersDiscardPiles.get(m.yourPlayerIndex).size(); i++) {
                            List<Integer> discardPile = m.playersDiscardPiles.get(m.yourPlayerIndex).get(i);
                            if (discardPile.isEmpty()) {
                                chosenDiscardPileIndex = i;
                                break;
                            }
                            else if (discardPile.getFirst() == highestCardValue + 1){
                                chosenDiscardPileIndex = i;
                                break;
                            }

                        }
                    }
                    if (chosenDiscardPileIndex == -1) chosenDiscardPileIndex = 0;
                    var args = Arrays.asList(highestCardValue, chosenDiscardPileIndex);


                    PlayerMove discard = new PlayerMove(m.playerYou.playerID, PlayerMoveType.DISCARD, args);
                    PlayerMove endTurn = new PlayerMove(m.playerYou.playerID, PlayerMoveType.END_TURN);

                    clientController.sendPlayerMove(discard);
                    clientController.sendPlayerMove(endTurn);

                    if (!muteMoveMessages) {
                        botPrint(String.valueOf(discard));
                        botPrint(String.valueOf(endTurn));
                        sendRandomMessage();
                    }


                }


            }
            case GAME_OVER -> {
                Player winningPlayer = m.playerInfoList.get(m.winningPlayerIndex);
                if (!winningPlayer.equals(m.playerYou)) {
                    botPrint("lost to %s with total points of %d.".formatted(winningPlayer.getFormattedName(), m.scores));
                }
                else {
                    botPrint("won with total points of %d.".formatted(m.scores));

                }
                handleShutDown(gameEvent);
            }
            default -> {

            }
        }


    }



    /**
     * Return a random chat response string.
     * @return random response
     * @ensures \result != null
     */
    public static String getRandomResponse() {
        List<String> RESPONSES = List.of(
                "git gud", "no u", "ez clap", "?", "problem?", "67");

        int index = ThreadLocalRandom.current().nextInt(RESPONSES.size());
        return RESPONSES.get(index);
    }


    /**
     * Send a random chat message, rate-limited by MIN_INTERVAL_MS.
     * @requires m != null
     */
    public void sendRandomMessage() {
        long now = System.currentTimeMillis();
        if (now - lastSentTime < MIN_INTERVAL_MS) {
            // Too soon, skip sending
            return;
        }
        lastSentTime = now;
        try {
            chat_message_delay_ms = 1000;
            TimeUnit.MILLISECONDS.sleep(chat_message_delay_ms);
        }
        catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        PlayerMove chatMove = new PlayerMove(m.playerYou.playerID, PlayerMoveType.CHAT, Arrays.asList(getRandomResponse()));
        clientController.sendPlayerMove(chatMove);
    }

    @Override
    public void handleChatFromOthers(String message) {
        sendRandomMessage();
    }

    @Override
    public void handleChatFromYou(String message) {
    }

    @Override
    public void handleServerCommand(Command command) {
        switch (command) {
            case Hand hand-> {
                var args = Arrays.asList(hand.cards[0], 0);
                PlayerMove discard = new PlayerMove(m.playerYou.playerID, PlayerMoveType.DISCARD, args);
                PlayerMove endTurn = new PlayerMove(m.playerYou.playerID, PlayerMoveType.END_TURN);

                clientController.sendPlayerMove(discard);
                clientController.sendPlayerMove(endTurn);

                if (!muteMoveMessages) {
                    botPrint(String.valueOf(discard));
                    botPrint(String.valueOf(endTurn));
                    sendRandomMessage();
                }

            }
            default -> {}//ignored
        }
    }

    /**
     * Print a bot log message to stdout.
     * @param msg message to print
     * @requires msg != null
     */
    private void botPrint(String msg) {
        System.out.println("Game %s %s: %s".formatted(Utils.formatUUID(m.gameID), bot.getFormattedName(), msg));
    }

    @Override
    public void onStateChanged(ClientModel clientModel) {
        if (clientModel != null) this.m = clientModel;
    }
}
