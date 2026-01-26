package SkipBo.Common.protocol.client;

import SkipBo.Common.protocol.Command;

/**
 * Client Command
 * Request an overview what the table currently looks like
 */
public class Table implements Command {

    public static final String COMMAND = clientSide.TABLE.toString();

    @Override
    public String transformToProtocolString() {
        return COMMAND;
    }
}
