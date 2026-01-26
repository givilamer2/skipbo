package SkipBo.Common.protocol.server;

import SkipBo.Common.ServerToClient.PlayerTurnInfo;
import SkipBo.Common.protocol.Command;

/**
 * Server Command
 * Inform all players in a game, which player is current turn.
 */
public class Turn implements Command {

    public static final String COMMAND = serverSide.TURN.toString();
    public String player;

    public Turn(PlayerTurnInfo playerTurnInfo){
        this.player = playerTurnInfo.playerList.get(playerTurnInfo.currentPlayerIndex).getName();
    }
    
    @Override
    public String transformToProtocolString() {
        return COMMAND + SEPERATOR + player;
    }
}
