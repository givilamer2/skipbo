package SkipBo.Common.protocol.server;

import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.PlayerTurnInfo;
import SkipBo.Common.protocol.Command;
import SkipBo.Common.protocol.common.Card;
import SkipBo.Common.protocol.common.position.*;

import java.util.List;


/**
 * Client Command
 * Informs all players in a game about a play a player did
 */
public class Play implements Command {

    public static final String COMMAND = serverSide.PLAY.toString();
    public String player;
    public Position from;
    public Position to;



    public Play(PlayerTurnInfo playerTurnInfo){

        PlayerMove playerMove = playerTurnInfo.playerMove;
        String playerName = Player.findPlayerFromID(playerTurnInfo.playerList, playerMove.PlayerID()).getName();
        PlayData playData = translateMoveToPlayData(playerName, playerMove);

        this.player = playData.playerName;
        this.from = playData.from;
        this.to = playData.to;

    }

    @Override
    public String transformToProtocolString() {
        return COMMAND
                + SEPERATOR
                + player
                + SEPERATOR
                + this.from
                + SEPERATOR
                + this.to;
    }



    record PlayData (String playerName, Position from, Position to){} //lack of tuple things
    public static PlayData translateMoveToPlayData(String playerName, PlayerMove playerMove) {


        Position from = null,to = null;

        List<Integer> args = playerMove.arguments();

        switch (playerMove.playerMoveType()) {
            case PLAY_FROM_HAND -> {
                from = new HandPosition(new Card(args.get(0)));
                to = new NumberedPilePosition(NumberedPilePosition.Pile.BUILDING_PILE, args.get(1));
            }
            case PLAY_FROM_STOCK_PILE -> {
                from = new StockPilePosition();
                to = new NumberedPilePosition(NumberedPilePosition.Pile.BUILDING_PILE, args.get(0));
            }
            case PLAY_FROM_DISCARD_PILE -> {
                from = new NumberedPilePosition(NumberedPilePosition.Pile.DISCARD_PILE, args.get(0));
                to = new NumberedPilePosition(NumberedPilePosition.Pile.BUILDING_PILE, args.get(1));
            }
            case DISCARD -> {
                from = new HandPosition(new Card(args.get(0)));
                to = new NumberedPilePosition(NumberedPilePosition.Pile.DISCARD_PILE, args.get(1));

            }
            default -> {
                throw new RuntimeException();
            }
        }

        return new PlayData(playerName, from, to);
    }



}
