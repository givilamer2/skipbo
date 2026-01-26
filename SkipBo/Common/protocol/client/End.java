package SkipBo.Common.protocol.client;

import SkipBo.Common.protocol.Command;

/**
 * Client Command
 * Indicates the end of a turn
 */
public class End implements Command {

    public static final String COMMAND = clientSide.END.toString();

    @Override
    public String transformToProtocolString() {
        return COMMAND;
    }
}
