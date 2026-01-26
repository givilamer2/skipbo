package SkipBo.Common.protocol.server;

import SkipBo.Common.ServerToClient.PlayerTurnInfo;
import SkipBo.Common.protocol.Command;


public class Chat implements Command {

    public static final String COMMAND = serverSide.CHAT.toString();
    public String player;
    public String message;


    public Chat(String player, String message) {
        this.player = player;
        this.message = message;
    }

    @Override
    public String transformToProtocolString() {
        return COMMAND + SEPERATOR + player + SEPERATOR + message;
    }
}
