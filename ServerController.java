import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ServerController implements skipBoObserver {


    final SkipBoServer skipBoServer;

    public ServerController(SkipBoServer skipBoServer) {
        this.skipBoServer = skipBoServer;
    }

    @Override
    public void onEvent(SkipBo skipBo, GameEvent gameEvent) {

        switch (gameEvent) {
            case GameEvent.GAME_STARTED -> {
                String messageAll = "Game has started with %d players!\n".formatted(skipBo.numOfPlayers);
                List<Player> tempPlayerList = skipBo.playerList;
                Collections.rotate(tempPlayerList, -skipBo.startingPlayerIndex);
                messageAll += "Play order: %s\n".formatted(skipBo.playerList.stream().map(p->p.name).collect(Collectors.joining(" -> ")));

                skipBoServer.messageAll(skipBo.gameSerial, messageAll);
            }
            case GameEvent.GAME_OVER -> {
                Player winningPlayer = skipBo.playerList.get(skipBo.winningPlayerIndex);
                String messageAll = "GAME OVER\nCongratulations! Player %s has won with a winning score of %d!\n".formatted(winningPlayer.name, skipBo.winningScore);

                skipBoServer.messageAll(skipBo.gameSerial, messageAll);
            }

            case GameEvent.TURN_ENDED -> {
                String messageAll = "Turn has ended for player %d".formatted(skipBo.currentPlayerIndex);

                skipBoServer.messageAll(skipBo.gameSerial, messageAll);
            }
            case GameEvent.TURN_STARTED -> {
                Player currentPlayer = skipBo.playerList.get(skipBo.currentPlayerIndex);
                String messageForAllExceptPlayer = "Turn has started for player %s".formatted(currentPlayer.name);
                String messageForPlayer = "It is now your turn!";

                skipBoServer.sendCodeToPlayer(skipBo.gameSerial, currentPlayer, NetworkCode.YOUR_TURN);
                skipBoServer.messagePlayer(skipBo.gameSerial, currentPlayer, messageForPlayer);


                skipBoServer.sendCodeToNonPlayers(skipBo.gameSerial, currentPlayer, NetworkCode.OPPONENT_TURN);
                skipBoServer.messageAllExceptPlayer(skipBo.gameSerial, currentPlayer, messageForAllExceptPlayer);
            }

            case GameEvent.MOVE_MADE -> {
                Player currentPlayer = skipBo.playerList.get(skipBo.currentPlayerIndex);
                PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipBo);
                NonPlayerTurnInfo nonPlayerTurnInfo = new NonPlayerTurnInfo(skipBo);


                skipBoServer.sendCodeToPlayer(skipBo.gameSerial, currentPlayer, NetworkCode.YOU_MOVED);
                skipBoServer.sendTurnInfoToPlayer(skipBo.gameSerial, currentPlayer, playerTurnInfo);


                skipBoServer.sendCodeToNonPlayers(skipBo.gameSerial, currentPlayer, NetworkCode.OPPONENT_MOVED);
                skipBoServer.sendTurnInfoToNonPlayers(skipBo.gameSerial, currentPlayer, nonPlayerTurnInfo);

            }

        };

    }
}
