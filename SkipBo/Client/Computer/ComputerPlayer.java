package SkipBo.Client.Computer;

import SkipBo.Client.*;
import SkipBo.Common.ANSI;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.Player;
import SkipBo.Common.GameEvent;
import SkipBo.Common.ClientToServer.PlayerMoveType;
import SkipBo.Common.Utils;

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

    @Override
    public void handleShutDown(GameEvent networkError) {
        botPrint(ANSI.RED + networkError + ANSI.RESET);
        Thread.currentThread().interrupt();
    }

    @Override
    public void startPlayer() {
    }

    @Override
    public void handleNonEndingGameEvent(GameEvent gameEvent) {
        switch (gameEvent) {
            case YOUR_TURN -> {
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
                    PlayerMove playerMove = new PlayerMove(m.playerYou.playerID, PlayerMoveType.DISCARD, args);




                    clientController.sendPlayerMove(playerMove);

                    if (!muteMoveMessages) {
                        botPrint(String.valueOf(playerMove));
                        sendRandomMessage();
                    }


                }


            }
            case GAME_OVER -> {
                Player winningPlayer = m.playerInfoList.get(m.winningPlayerIndex);
                if (!winningPlayer.equals(m.playerYou)) {
                    botPrint("lost to %s with total points of %d.".formatted(winningPlayer.name, m.winningScore));
                }
                else {
                    botPrint("won with total points of %d.".formatted(m.winningScore));

                }
                handleShutDown(gameEvent);
            }
            default -> {

            }
        }


    }



    public static String getRandomResponse() {
        List<String> RESPONSES = List.of(
                "git gud", "no u", "ez clap", "?", "problem?", "67");

        int index = ThreadLocalRandom.current().nextInt(RESPONSES.size());
        return RESPONSES.get(index);
    }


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

    private void botPrint(String msg) {
        System.out.println("Game %s %s: %s".formatted(Utils.formatUUID(m.gameID), bot.name, msg));
    }

    @Override
    public void onStateChanged(ClientModel clientModel) {
        if (clientModel != null) this.m = clientModel;
    }
}
