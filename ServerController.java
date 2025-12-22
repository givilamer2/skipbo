import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class ServerController implements skipBoObserver {


    public static final Map<Integer, Map<Player, ClientHandler>> clientMap = new ConcurrentHashMap<>();

    public static void handleClientErrors(ClientHandler clientHandler, NetworkError networkError) {
    }

    public static void addClient(int gameSerial, ClientHandler connectedClient, Player player) {
        if (!clientMap.containsKey(gameSerial)) {
            Map<Player, ClientHandler> newGameMap = new ConcurrentHashMap<>();
            newGameMap.put(player, connectedClient);
            clientMap.put(gameSerial, newGameMap);
        }
        else {
            clientMap.get(gameSerial).put(player, connectedClient);
        }
    }


    @Override
    public void onEvent(SkipBo skipBo, GameEvent gameEvent) {

        Payload payload;
        String messageForAll, messageForAllExceptPlayer, messageForPlayer;
        Player currentPlayer = skipBo.playerList.get(skipBo.currentPlayerIndex);

        switch (gameEvent) {
            case GameEvent.GAME_STARTED -> {
                messageForAll = "Game has started with %d players!\n".formatted(skipBo.numOfPlayers);
                List<Player> tempPlayerList = skipBo.playerList;
                Collections.rotate(tempPlayerList, -skipBo.startingPlayerIndex);
                messageForAll += "Play order: %s\n".formatted(skipBo.playerList.stream().map(p->p.name).collect(Collectors.joining(" -> ")));

                payload = new Payload(GameEvent.GAME_STARTED, messageForAll, null, null);
                sendPayloadToAll(skipBo.gameSerial, payload);
            }
            case GameEvent.GAME_OVER -> {
                Player winningPlayer = skipBo.playerList.get(skipBo.winningPlayerIndex);
                messageForAll = "GAME OVER\nCongratulations! Player %s has won with a winning score of %d!\n".formatted(winningPlayer.name, skipBo.winningScore);

                payload = new Payload(GameEvent.GAME_OVER, messageForAll, null, null);
                sendPayloadToAll(skipBo.gameSerial, payload);
            }

            case GameEvent.TURN_ENDED -> {
                messageForAll = "Turn has ended for player %d".formatted(skipBo.currentPlayerIndex);

                payload = new Payload(GameEvent.TURN_ENDED, messageForAll, null, null);
                sendPayloadToAll(skipBo.gameSerial, payload);
            }
            case GameEvent.TURN_STARTED -> {
                messageForPlayer = "It is now your turn!";

                payload = new Payload(GameEvent.YOUR_TURN, messageForPlayer, null, null);
                sendPayloadToOne(skipBo.gameSerial, currentPlayer, payload);


                messageForAllExceptPlayer = "Turn has started for player %s".formatted(currentPlayer.name);

                payload = new Payload(GameEvent.OPPONENT_TURN, messageForAllExceptPlayer, null, null);
                sendPayloadToAllExceptOne(skipBo.gameSerial, currentPlayer, payload);
            }

            case GameEvent.MOVE_MADE -> {
                PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipBo);
                payload = new Payload(GameEvent.YOU_MOVED, null, playerTurnInfo, null);
                sendPayloadToOne(skipBo.gameSerial, currentPlayer, payload);

                NonPlayerTurnInfo nonPlayerTurnInfo = new NonPlayerTurnInfo(skipBo);
                payload = new Payload(GameEvent.OPPONENT_MOVED, null, null, nonPlayerTurnInfo);
                sendPayloadToAllExceptOne(skipBo.gameSerial, currentPlayer, payload);
            }

        };

    }


    private static void sendPayloadToAll(int gameSerial, Payload payload) {
        for (Map.Entry<Player, ClientHandler> player_client : clientMap.get(gameSerial).entrySet()) {
            ClientHandler clientHandler = player_client.getValue();
            clientHandler.sendPayload(payload);
        }
    }

    private static void sendPayloadToOne(int gameSerial, Player player, Payload payload) {
        ClientHandler clientHandler = clientMap.get(gameSerial).get(player);
        clientHandler.sendPayload(payload);
    }

    private static void sendPayloadToAllExceptOne(int gameSerial, Player excludedPlayer, Payload payload) {
        for (Map.Entry<Player, ClientHandler> player_client : clientMap.get(gameSerial).entrySet()) {
            Player player = player_client.getKey();
            if (player == excludedPlayer) {
                continue;
            }
            ClientHandler clientHandler = player_client.getValue();
            clientHandler.sendPayload(payload);
        }
    }

}
