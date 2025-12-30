package SkipBo.Client.Computer;

import SkipBo.Client.ClientController;
import SkipBo.Client.ClientModel;
import SkipBo.Client.ClientModelObserver;
import SkipBo.Client.SkipBoPlayer;
import SkipBo.Common.ANSI;
import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.Player;
import SkipBo.Common.GameEvent;
import SkipBo.Common.PlayerMoveType;

import java.sql.SQLOutput;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class ComputerPlayer implements SkipBoPlayer, ClientModelObserver {

    private final Player player;
    private final ClientController clientController;
    private ClientModel m;

    public ComputerPlayer(ClientController clientController) {
        this.clientController = clientController;
        this.player = new Player(true);
    }


    @Override
    public Player getPlayer() {
        return player;
    }

    @Override
    public void handleServerMessage(String message) {}

    @Override
    public void shutDown(GameEvent networkError) {
        botPrint(ANSI.RED + networkError + ANSI.RESET);
        Thread.currentThread().interrupt();
        return;
//        System.exit(0);
    }

    @Override
    public void startPlayer() {
        System.out.println(player.name + " joined Game " + ANSI.GREEN +m.gameID +ANSI.RESET);
    }

    @Override
    public void handleNewGameEvent(GameEvent gameEvent) {
        switch (gameEvent) {
            case YOUR_TURN -> {
                //analyse game

                //always play top card first if possible
                //then play any valid card from hand

                //discard highest card
                if (m.yourHand != null && !m.yourHand.isEmpty()) {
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
                    botPrint(String.valueOf(playerMove));
                    clientController.sendPlayerMove(playerMove);

                }


            }
            case GAME_OVER -> shutDown(gameEvent);
            default -> {

            }
        }


    }

    private void botPrint(String msg) {
        System.out.println(player.name + ": " + msg);
    }

    @Override
    public void onStateChanged(ClientModel clientModel) {
        if (clientModel != null) this.m = clientModel;
    }
}
