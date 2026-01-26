package SkipBo.Common.protocol.server;

import SkipBo.Common.protocol.Command;

/**
 * Server Command
 * Command used to inform the client that its game request is received.
 */
public class Queue implements Command {

    public static final String COMMAND = serverSide.QUEUE.toString();

    @Override
    public String transformToProtocolString() {
        return COMMAND;
    }
}
