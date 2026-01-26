package SkipBo.Common.protocol.server;

import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.PlayerTurnInfo;
import SkipBo.Common.protocol.Command;
import SkipBo.Common.protocol.common.Card;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Server Command
 * Informs the requested client about the whole table layout
 */
public class Table implements Command {

    public static final String COMMAND = serverSide.TABLE.toString();
    public String buildingPile1;
    public String buildingPile2;
    public String buildingPile3;
    public String buildingPile4;
    public PlayerTable[] playerDetails;

    private String buildingPileToProtocol(List<Integer> buildingPile) {
        if (buildingPile.isEmpty()) return null;
        else return Card.toStringRepr(buildingPile.getFirst());
    }

    private String discardPileToProtocol(List<Integer> discardPile) {
        if (discardPile.isEmpty()) return null;
        return Card.toStringRepr(discardPile.getFirst());
    }


    public Table(PlayerTurnInfo info){

        var buildingPileProtocols = new ArrayList<String>();

        for (List<Integer> buildingPile : info.buildingPiles) {
            if (buildingPile.isEmpty()) buildingPileProtocols.add(null);
            else buildingPileProtocols.add(buildingPileToProtocol(buildingPile));
        }

        this.buildingPile1 = buildingPileProtocols.get(0);
        this.buildingPile2 = buildingPileProtocols.get(1);
        this.buildingPile3 = buildingPileProtocols.get(2);
        this.buildingPile4 = buildingPileProtocols.get(3);


        playerDetails = new PlayerTable[info.playerList.size()];

        for (int i = 0; i < info.playerList.size(); i++) {
            String player = info.playerList.get(i).getName();
            String stockpileTopCard = Card.toStringRepr(info.playersVisibleStockPileCards.get(i));

            var discardPileProtocols = new ArrayList<String>();
            List<List<Integer>> playerDiscardPiles = info.discardPiles.get(i);
            for (List<Integer> playerDiscardPile : playerDiscardPiles) {
                discardPileProtocols.add(discardPileToProtocol(playerDiscardPile));
            }

            playerDetails[i] = new PlayerTable(
                    player,
                    stockpileTopCard,
                    discardPileProtocols.get(0),
                    discardPileProtocols.get(1),
                    discardPileProtocols.get(2),
                    discardPileProtocols.get(3)
            );
        }




    }


    public static class PlayerTable {
        private String player;
        private String discardPile1;
        private String discardPile2;
        private String discardPile3;
        private String discardPile4;
        private String stockpileTopCard;

        public PlayerTable(String player, String stockpileTopCard, String discardPile1, String discardPile2, String discardPile3, String discardPile4){
            this.player = player;
            this.discardPile1 = discardPile1;
            this.discardPile2 = discardPile2;
            this.discardPile3 = discardPile3;
            this.discardPile4 = discardPile4;
            this.stockpileTopCard = stockpileTopCard;
        }
        public String toString(){
            return player
                    + VALUE_SEPERATOR
                    + (stockpileTopCard == null ? "X" : stockpileTopCard)
                    + VALUE_SEPERATOR
                    + (discardPile1 == null ? "X" : discardPile1)
                    + VALUE_SEPERATOR
                    + (discardPile2 == null ? "X" : discardPile2)
                    + VALUE_SEPERATOR
                    + (discardPile3 == null ? "X" : discardPile3)
                    + VALUE_SEPERATOR
                    + (discardPile4 == null ? "X" : discardPile4);
        }
    }
    @Override
    public String transformToProtocolString() {
        return COMMAND
                + SEPERATOR
                + (buildingPile1 == null ? "X" : buildingPile1)
                + VALUE_SEPERATOR
                + (buildingPile2 == null ? "X" : buildingPile2)
                + VALUE_SEPERATOR
                + (buildingPile3 == null ? "X" : buildingPile3)
                + VALUE_SEPERATOR
                + (buildingPile4 == null ? "X" : buildingPile4)
                + SEPERATOR
                + Stream.of(playerDetails).map(PlayerTable::toString).collect(Collectors.joining(LIST_SEPERATOR));
    }
}
