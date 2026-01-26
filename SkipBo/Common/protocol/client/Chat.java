package SkipBo.Common.protocol.client;

import SkipBo.Common.protocol.Command;

//client chat
public class Chat implements Command {

    public static final String COMMAND = clientSide.CHAT.toString();
    public String message;


    public Chat(String message) {
        this.message = message;
    }

    @Override
    public String transformToProtocolString() {
        return COMMAND + SEPERATOR + message;
    }
}
