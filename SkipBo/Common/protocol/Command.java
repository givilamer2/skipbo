package SkipBo.Common.protocol;

import SkipBo.Common.protocol.server.*;
import SkipBo.Common.protocol.server.Error;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.List;

public interface Command {

    enum serverSide {
        WELCOME(Welcome.class),
        WINNER(Winner.class),
        TURN(Turn.class),
        TABLE(Table.class),
        STOCK(Stock.class),
        START(Start.class),
        ROUND(Round.class),
        PLAY(Play.class),
        HAND(Hand.class),
        ERROR(Error.class),
        CHAT(Chat.class),

        //NOT IMPLEMENTED
        QUEUE(Queue.class),
        ;

        private final Class<? extends Command> clazz;

        serverSide(Class<? extends Command> clazz) {
            this.clazz = clazz;
        }

        public Class<? extends Command> getClazz() {
            return clazz;
        }


        @Override
        public String toString() {
            return this.name();
        }
    }

    enum clientSide {
        END(SkipBo.Common.protocol.client.End.class),

        HAND(SkipBo.Common.protocol.client.Hand.class),
        HELLO(SkipBo.Common.protocol.client.Hello.class),
        PLAY(SkipBo.Common.protocol.client.Play.class),
        TABLE(SkipBo.Common.protocol.client.Table.class),

        CHAT(SkipBo.Common.protocol.client.Chat.class),

        //NOT IMPLEMENTED
        GAME(SkipBo.Common.protocol.client.Game.class),


        ;

        private final Class<? extends Command> clazz;

        clientSide(Class<? extends Command> clazz) {
            this.clazz = clazz;
        }

        public Class<? extends Command> getClazz() {
            return clazz;
        }



        @Override
        public String toString() {
            return this.name();
        }
    }


    public static void main(String[] args) throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {

    }

    record ProtocolArgsWrapper(String[] args) {}





    static final String SEPERATOR = "~" ;
    static final String LIST_SEPERATOR = ",";
    static final String VALUE_SEPERATOR = ".";

    String transformToProtocolString();



}
