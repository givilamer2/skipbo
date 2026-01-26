package SkipBo.Common.protocol.client;

import SkipBo.Common.protocol.Command;

/**
 * Client Command
 * Request the cards in your hand to the server
 */
public class Hand implements Command {

    public static final String COMMAND = clientSide.HAND.toString();

    @Override
    public String transformToProtocolString() {
        return COMMAND;
    }
}
