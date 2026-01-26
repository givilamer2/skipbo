package SkipBo.Common.protocol;

import SkipBo.Common.Enums.GameEvent;
import SkipBo.Common.ServerToClient.PlayerTurnInfo;
import SkipBo.Common.ServerToClient.ServerPayload;
import SkipBo.Common.protocol.common.ErrorCode;
import SkipBo.Common.protocol.server.*;
import SkipBo.Common.protocol.server.Error;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;

/**
 * Goal is to be able to plug this into ServersClientHandler and ClientServersHandler
 */

public class ProtocolTranslationLayer {

    public static Command fromServerProtocol(String protocol) {

//        String protocol = "HAND~1.3.5";
        String[] split = protocol.split(Command.SEPERATOR);

        String protocolHeader = split[0];

        String[] protocolArgs = Arrays.copyOfRange(split, 1, split.length);
        Command.ProtocolArgsWrapper argsWrapper = new Command.ProtocolArgsWrapper(protocolArgs);

        Command.serverSide serverSide = Command.serverSide.valueOf(protocolHeader);
        Class<? extends Command> clazz = serverSide.getClazz();

        Command translatedCommand = null;
        try {
            translatedCommand = clazz.getDeclaredConstructor(Command.ProtocolArgsWrapper.class).newInstance(argsWrapper);
        }
        catch (InstantiationException | InvocationTargetException | NoSuchMethodException | IllegalAccessException e ) {
            throw new RuntimeException(e);
        }

//        translatedCommand =  switch (serverSide) {
//            case WELCOME -> new Welcome(argsWrapper);
//            case WINNER -> null;
//            case TURN -> null;
//            case TABLE -> null;
//            case STOCK -> null;
//            case START -> null;
//            case ROUND -> null;
//            case PLAY -> null;
//            case HAND -> null;
//            case ERROR -> null;
//            case CHAT -> null;
//            case QUEUE -> null;
//        };

        return translatedCommand;
    }


    public static Command fromClientProtocol(String protocol) {

//        String protocol = "HAND~1.3.5";
        String[] split = protocol.split(Command.SEPERATOR);

        String protocolHeader = split[0];

        String[] protocolArgs = Arrays.copyOfRange(split, 1, split.length);
        var argsWrapper = new Command.ProtocolArgsWrapper(protocolArgs);

        Class<? extends Command> clazz = Command.serverSide.valueOf(protocolHeader).getClazz();

        Command translatedCommand = null;
        try {
            translatedCommand = clazz.getDeclaredConstructor(Command.ProtocolArgsWrapper.class).newInstance(argsWrapper);
        }
        catch (InstantiationException | InvocationTargetException | NoSuchMethodException | IllegalAccessException e ) {
            throw new RuntimeException(e);
        }

        return translatedCommand;
    }



    public static String toServerProtocol(ServerPayload serverPayload) {

        PlayerTurnInfo playerTurnInfo = serverPayload.playerTurnInfo();
        GameEvent gameEvent = serverPayload.gameEvent();

        Command command = switch (gameEvent) {
            case GAME_STARTED -> {
                yield new Start(playerTurnInfo);
            }
            case TURN_STARTED -> {
                yield new Turn(playerTurnInfo);
            }
            case HAND -> {
                yield new Hand(playerTurnInfo);
            }
            case STOCK -> {
                yield new Stock(playerTurnInfo);
            }
            case MOVE_MADE -> {
                yield new Play(playerTurnInfo);
            }
            case ROUND_OVER -> {
                yield new Round(playerTurnInfo);
            }
            case GAME_OVER -> {
                yield new Winner(playerTurnInfo);
            }

            case TABLE -> {
                yield new Table(playerTurnInfo);
            }


            case NOT_YOUR_TURN, DISCARD_PILE_IS_EMPTY, INVALID_CARD_FOR_BUILDING_PILE, CANNOT_DISCARD_TWICE, CANNOT_END_TURN_WITHOUT_DISCARDING -> {
                yield new Error(ErrorCode.INVALID_MOVE);
            }
            case UNSUPPORTED_MOVE_TYPE -> {
                yield new Error(ErrorCode.COMMAND_NOT_ALLOWED);
            }
            case INDEX_OUT_OF_BOUNDS, CARD_VALUE_NOT_FOUND -> {
                yield new Error(ErrorCode.INVALID_ARGUMENT);
            }
            case CLIENT_DISCONNECTED -> {
                yield new Error(ErrorCode.PLAYER_DISCONNECTED);
            }
            case INVALID_PAYLOAD -> {
                yield new Error(ErrorCode.INVALID_COMMAND);
            }



            default -> {
                throw new RuntimeException("Invalid Protocol Command");
            }
        };

        return command.transformToProtocolString();

    }



}
