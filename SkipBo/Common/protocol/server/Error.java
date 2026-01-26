package SkipBo.Common.protocol.server;

import SkipBo.Common.protocol.Command;
import SkipBo.Common.protocol.common.ErrorCode;

/**
 * Server Command
 * Indicates something went wrong
 */
public class Error implements Command {

    public static final String COMMAND = serverSide.ERROR.toString();
    public ErrorCode errorCode;

    public Error(ErrorCode errorCode){
        this.errorCode = errorCode;
    }

    @Override
    public String transformToProtocolString() {
        return COMMAND + SEPERATOR + errorCode.getCode();
    }
}
