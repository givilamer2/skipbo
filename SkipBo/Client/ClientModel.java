package SkipBo.Client;

import SkipBo.Client.Interfaces.ClientModelObserver;
import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.PlayerTurnInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ClientModel {






    //set on client bootup
    public final Player playerYou;


    public List<Player> playerInfoList;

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

    public List<Integer> remainingStockPileCards;

    private final List<ClientModelObserver> clientModelObservers = new ArrayList<>();

    /**
     * Register an observer to receive model updates.
     *
     * @param clientModelObserver observer to register
     * @requires clientModelObserver != null
     */
    public void addObserver(ClientModelObserver clientModelObserver) {
        clientModelObservers.add(clientModelObserver);

    }

    /**
     * Notify all registered observers that the model has changed.
     */
    public void updateObservers() {
        for (ClientModelObserver clientModelObserver : clientModelObservers) {
            clientModelObserver.onStateChanged(this);

        }
    }
    /**
     * Create a client model for the given player.
     *
     * @param playerYou the local player
     * @requires playerYou != null
     * @ensures this.playerYou == playerYou
     */
    public ClientModel(Player playerYou) {
        this.playerYou = playerYou;
    }






    /**
     * Update the entire client state from a server-sent PlayerTurnInfo.
     *
     * @param playerTurnInfo state snapshot from server
     * @requires playerTurnInfo != null
     * @ensures this.playerTurnInfo == playerTurnInfo
     */
    public void updateState(PlayerTurnInfo playerTurnInfo){
        //unwraps playerTurnInfo and force updates everything
        playerNames = new ArrayList<>();
        for (int playerIndex = 0; playerIndex < playerTurnInfo.playerInfoList.size(); playerIndex++) {
            Player playerInfo = playerTurnInfo.playerInfoList.get(playerIndex);
            if (playerInfo.playerID.equals(playerYou.playerID)) yourPlayerIndex = playerIndex;
            playerNames.add(playerInfo.getName());

        }
        numOfPlayers = playerNames.size();
        yourHand = playerTurnInfo.playerHand;


        playersVisibleStockPileCards  = playerTurnInfo.playersVisibleStockPileCards;

        buildingPiles  = playerTurnInfo.buildingPiles;
        playersDiscardPiles  = playerTurnInfo.discardPiles;
        playerInfoList = playerTurnInfo.playerInfoList;
        currentPlayerIndex  = playerTurnInfo.currentPlayerIndex;
        startingPlayerIndex = playerTurnInfo.startingPlayerIndex;

        winningScore = playerTurnInfo.winningScore;
        winningPlayerIndex = playerTurnInfo.winningPlayerIndex;
        gameID = playerTurnInfo.gameID;
        remainingStockPileCards = playerTurnInfo.remainingStockPileCards;

        updateObservers();

    }


}
