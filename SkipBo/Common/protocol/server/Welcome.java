package SkipBo.Common.protocol.server;

import SkipBo.Common.protocol.Command;
import SkipBo.Common.protocol.common.Feature;

import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Server Command
 * Used to inform all connected clients, that a new player connected.
 */
public class Welcome implements Command {

    public static final String COMMAND = serverSide.WELCOME.toString();

    public String playerName;
    public Feature[] supportedFeatures;


    public Welcome(String name, Feature[] supportedFeatures){
        this.playerName = name;
        this.supportedFeatures = supportedFeatures;
    }

    //translation logic here
    public Welcome(ProtocolArgsWrapper protocolArgs) {
        String[] args = protocolArgs.args();
        if (args.length != 2) throw new RuntimeException();
        this.playerName = args[0];
        String[] splitSecondArgs = args[1].split(LIST_SEPERATOR);
        supportedFeatures = new Feature[splitSecondArgs.length];
        for (int i = 0; i < splitSecondArgs.length; i++) {
            String splitFirstArg = splitSecondArgs[i];
            Feature feature = Feature.lookup( splitFirstArg);
            supportedFeatures[i] = feature;
        }
    }



    @Override
    public String transformToProtocolString() {
        return COMMAND
                + SEPERATOR
                + this.playerName
                + SEPERATOR
                + Stream.of(supportedFeatures)
                    .sorted()
                    .map(Feature::getLetter)
                    .map(Object::toString)
                    .collect(Collectors.joining(LIST_SEPERATOR));
    }
}
