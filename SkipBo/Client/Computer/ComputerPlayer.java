package SkipBo.Client.Computer;

import SkipBo.Client.SkipBoPlayer;
import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.GameEvent;

public class ComputerPlayer implements SkipBoPlayer {

    private final Player player;

    public ComputerPlayer() {
        this.player = new Player(true);
    }


    @Override
    public Player getPlayer() {
        return player;
    }

    @Override
    public void handleMessage(String message) {
        System.out.println(message);
    }


    @Override
    public void handleNetworkError(GameEvent networkError) {

    }

    @Override
    public void startPlayer() {

    }

    @Override
    public void handleNewGameEvent(GameEvent gameEvent) {

    }
}
