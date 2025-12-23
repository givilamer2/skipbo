import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class ServerController implements SkipBoObserver {


    public static final Map<UUID, Map<Player, ClientHandler>> clientMap = new ConcurrentHashMap<>();

    public static void handleClientErrors(ClientHandler clientHandler, NetworkError networkError) {
    }

    public static void addClient(UUID gameSerial, ClientHandler connectedClient, Player player) {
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

        ServerPayload serverPayload;
        String messageForAll, messageForAllExceptPlayer, messageForPlayer;
        Player currentPlayer = skipBo.playerList.get(skipBo.currentPlayerIndex);

        switch (gameEvent) {
            case GameEvent.GAME_STARTED -> {
                messageForAll = "Game has started with %d players!\n".formatted(skipBo.numOfPlayers);
                List<Player> tempPlayerList = skipBo.playerList;
                Collections.rotate(tempPlayerList, -skipBo.startingPlayerIndex);
                messageForAll += "Play order: %s\n".formatted(skipBo.playerList.stream().map(p->p.name).collect(Collectors.joining(" -> ")));

                serverPayload = new ServerPayload(GameEvent.GAME_STARTED, messageForAll, null);
                sendPayloadToAll(skipBo.gameID, serverPayload);
            }
            case GameEvent.GAME_OVER -> {
                Player winningPlayer = skipBo.playerList.get(skipBo.winningPlayerIndex);
                messageForAll = "GAME OVER\nCongratulations! Player %s has won with a winning score of %d!\n".formatted(winningPlayer.name, skipBo.winningScore);

                serverPayload = new ServerPayload(GameEvent.GAME_OVER, messageForAll, null);
                sendPayloadToAll(skipBo.gameID, serverPayload);
            }

            case GameEvent.TURN_ENDED -> {
                messageForAll = "Turn has ended for player %d".formatted(skipBo.currentPlayerIndex);

                serverPayload = new ServerPayload(GameEvent.TURN_ENDED, messageForAll, null);
                sendPayloadToAll(skipBo.gameID, serverPayload);
            }
            case GameEvent.TURN_STARTED -> {
                messageForPlayer = "It is now your turn!";
                PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipBo, currentPlayer);
                serverPayload = new ServerPayload(GameEvent.YOUR_TURN, messageForPlayer, playerTurnInfo);
                sendPayloadToOne(skipBo.gameID, currentPlayer, serverPayload);


                messageForAllExceptPlayer = "Turn has started for player %s".formatted(currentPlayer.name);

                for (Player player : skipBo.playerList) {
                    if (player != currentPlayer) {
                        PlayerTurnInfo nonPlayerTurnInfo = new PlayerTurnInfo(skipBo, player);
                        serverPayload = new ServerPayload(GameEvent.OPPONENT_TURN, messageForAllExceptPlayer, nonPlayerTurnInfo);
                        sendPayloadToOne(skipBo.gameID, currentPlayer, serverPayload);
                    }
                }
            }

            case GameEvent.MOVE_MADE -> {
                PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipBo, currentPlayer);
                serverPayload = new ServerPayload(GameEvent.YOU_MOVED, null, playerTurnInfo);
                sendPayloadToOne(skipBo.gameID, currentPlayer, serverPayload);


                for (Player player : skipBo.playerList) {
                    if (player != currentPlayer) {
                        PlayerTurnInfo nonPlayerTurnInfo = new PlayerTurnInfo(skipBo, player);
                        serverPayload = new ServerPayload(GameEvent.OPPONENT_MOVED, null, nonPlayerTurnInfo);
                        sendPayloadToOne(skipBo.gameID, currentPlayer, serverPayload);
                    }
                }


            }

            default -> throw new IllegalStateException("Unexpected value: " + gameEvent);
        };

    }


    private static void sendPayloadToAll(UUID gameSerial, ServerPayload serverPayload) {
        for (Map.Entry<Player, ClientHandler> player_client : clientMap.get(gameSerial).entrySet()) {
            ClientHandler clientHandler = player_client.getValue();
            clientHandler.sendPayload(serverPayload);
        }
    }

    private static void sendPayloadToOne(UUID gameSerial, Player player, ServerPayload serverPayload) {
        ClientHandler clientHandler = clientMap.get(gameSerial).get(player);
        clientHandler.sendPayload(serverPayload);
    }

}
