package SkipBo.Common.protocol.server;

import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.PlayerTurnInfo;
import SkipBo.Common.protocol.Command;
import SkipBo.Common.protocol.common.Card;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Server Command
 * Informs specific clients a new game starts, with the specified players
 */
public class Start implements Command {

    public static final String COMMAND = "START";
    public List<String> players;


    public Start(PlayerTurnInfo playerTurnInfo) {
        this.players = playerTurnInfo.playerInfoList.stream().map(Player::getName).toList();
    }
    
    @Override
    public String transformToProtocolString() {
        return COMMAND + SEPERATOR + players.stream().collect(Collectors.joining(LIST_SEPERATOR));
    }
}
