package SkipBo.Common.protocol.server;

import SkipBo.Common.Player;
import SkipBo.Common.ServerToClient.PlayerTurnInfo;
import SkipBo.Common.protocol.Command;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Server Command
 * Informs the players in a game a round has finished, and a new game should be started
 */
public class Round implements Command {

    public static final String COMMAND = "ROUND";
    public final List<Score> ScoreObjectList = new ArrayList<>();

    public Round(PlayerTurnInfo playerTurnInfo){
        var scores =  playerTurnInfo.scores;
        var playerNames = playerTurnInfo.playerInfoList.stream().map(Player::getName).toList();

        if (scores.size() != playerNames.size()) throw new RuntimeException("Size of scores do not match playernames in PlayerTurnInfo");

        for (int i = 0; i < playerNames.size(); i++) {
            Integer score = scores.get(i);
            String playerName = playerNames.get(i);
            ScoreObjectList.add(new Score(playerName, score));
        }
    }

    public static class Score {
        private String player;
        private Integer score;

        public Score(String player, Integer score){
            this.player = player;
            this.score = score;
        }
        public String toString(){
            return player + VALUE_SEPERATOR + score;
        }
    }
    @Override
    public String transformToProtocolString() {
        return COMMAND + SEPERATOR + ScoreObjectList.stream().map(Score::toString).collect(Collectors.joining(LIST_SEPERATOR));
    }
}
