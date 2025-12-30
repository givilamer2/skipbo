package SkipBo.Client;

import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.PlayerTurnInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ClientModel {

    //set on client bootup
    public final Player playerYou;


    public List<Player> playerList;

    public List<Integer> yourHand;
    public List<Integer> playersVisibleStockPileCards;
    public List<List<Integer>> buildingPiles;
    public List<List<List<Integer>>> playersDiscardPiles;


    public int currentPlayerIndex;
    public int startingPlayerIndex;


    //mutates based on server payloads
    public PlayerTurnInfo playerTurnInfo;
    public int yourPlayerIndex;
    public int numOfPlayers;
    public List<String> playerNames;

    public int winningScore;
    public int winningPlayerIndex;

    public UUID gameID;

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
    }



    public void updateState(PlayerTurnInfo playerTurnInfo){
        //unwraps playerTurnInfo and force updates everything
        playerNames = new ArrayList<>();
        for (int playerIndex = 0; playerIndex < playerTurnInfo.playerList.size(); playerIndex++) {
            Player player = playerTurnInfo.playerList.get(playerIndex);
            if (player.playerID.equals(playerYou.playerID)) yourPlayerIndex = playerIndex;
            playerNames.add(player.name);

        }
        numOfPlayers = playerNames.size();
        yourHand = playerTurnInfo.playerHand;


        playersVisibleStockPileCards  = playerTurnInfo.playersVisibleStockPileCards;

        buildingPiles  = playerTurnInfo.buildingPiles;
        playersDiscardPiles  = playerTurnInfo.discardPiles;
        playerList  = playerTurnInfo.playerList;
        currentPlayerIndex  = playerTurnInfo.currentPlayerIndex;
        startingPlayerIndex = playerTurnInfo.startingPlayerIndex;

        winningScore = playerTurnInfo.winningScore;
        winningPlayerIndex = playerTurnInfo.winningPlayerIndex;
        gameID = playerTurnInfo.gameID;

        updateObservers();

    }


}
