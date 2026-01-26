package SkipBo.Common.protocol.client;

import SkipBo.Common.protocol.Command;
import SkipBo.Common.protocol.common.position.Position;

/**
 * Client Command
 * To a specific move (play a card from a position ot another position)
 */
public class Play implements Command {

    public static final String COMMAND = clientSide.PLAY.toString();
    public Position from;
    public Position to;


    public Play(Position from, Position to){
        this.from = from;
        this.to = to;
    }

    @Override
    public String transformToProtocolString() {
        return COMMAND
                + SEPERATOR
                + this.from
                + SEPERATOR
                + this.to;
    }
}
