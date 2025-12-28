package SkipBo.Client;

import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.PlayerTurnInfo;

import java.util.ArrayList;
import java.util.List;

public class ClientModel {

    //set on client bootup
    public final Player playerYou;

    //mutates based on server payloads
    public PlayerTurnInfo playerTurnInfo;
    public int yourPlayerIndex;
    public int numOfPlayers;
    public List<String> playerNames = new ArrayList<>();

    private final List<ClientModelObserver> clientModelObservers = new ArrayList<>();

    public void addObserver(ClientModelObserver clientModelObserver) {
        clientModelObservers.add(clientModelObserver);

    }

    public void updateObservers() {
        for (ClientModelObserver clientModelObserver : clientModelObservers) {
            clientModelObserver.onStateChanged(this);

        }
    }



    public ClientModel(Player playerYou) {
        this.playerYou = playerYou;
        this.playerTurnInfo = null;
        this.yourPlayerIndex = -1;
    }

    public void updateState(PlayerTurnInfo playerTurnInfo){
        this.playerTurnInfo = playerTurnInfo;
        for (int playerIndex = 0; playerIndex < playerTurnInfo.playerList.size(); playerIndex++) {
            Player player = playerTurnInfo.playerList.get(playerIndex);
            if (player.playerID.equals(playerYou.playerID)) yourPlayerIndex = playerIndex;
            playerNames.add(player.name);

        }
        numOfPlayers = playerNames.size();
        updateObservers();

    }


}
