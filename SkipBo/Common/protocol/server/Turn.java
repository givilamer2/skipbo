package SkipBo.Common.protocol.server;

import SkipBo.Common.ServerToClient.PlayerTurnInfo;
import SkipBo.Common.protocol.Command;

/**
 * Server Command
 * Inform all players in a game, which player is current turn.
 */
public class Turn implements Command {

    public static final String COMMAND = "TURN";
    public String player;

    public Turn(PlayerTurnInfo playerTurnInfo){
        this.player = playerTurnInfo.playerInfoList.get(playerTurnInfo.currentPlayerIndex).getName();
    }
    
    @Override
    public String transformToProtocolString() {
        return COMMAND + SEPERATOR + player;
    }
}
