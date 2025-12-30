package SkipBo.Server;

import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.ClientToServer.PlayerMoveType;
import SkipBo.Common.Utils;
import SkipBo.Common.Player;
import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.GameEvent;
import SkipBo.Common.ServerToClient.PlayerTurnInfo;
import SkipBo.Common.ServerToClient.GameEventWrapper;
import SkipBo.Common.ServerToClient.ServerPayload;

import java.util.*;
import java.util.concurrent.*;

public class ServerGameController extends Thread implements ServerModelObserver {

    private final ExecutorService gameES;
    private final ExecutorCompletionService <GameEvent> gameECS;
    private final Map<Player, ServersClientHandler> playerToClientHandlers = new ConcurrentHashMap<>();
    private final SkipBo skipBo;
    private final ServerView serverView;

    public UUID getGameID() {
        return skipBo.gameID;
    }



    public ServerGameController(List<ServersClientHandler> clientList) {
        List<Player> playerList = new ArrayList<>();
        int numOfPlayers = clientList.size();
        gameES = Executors.newFixedThreadPool(numOfPlayers+1);
        gameECS = new ExecutorCompletionService<>(gameES);
        for (int i = 0; i < numOfPlayers; i++) {
            Player player = clientList.get(i).getPlayer();
            playerList.add(player);
            ServersClientHandler serversClientHandler = clientList.get(i);
            playerToClientHandlers.put(player, serversClientHandler);
            gameECS.submit(()->serversClientHandler.startServerHandler(this)); //opens game event tunnel with client
        }
        serverView = new ServerView(this);
        skipBo = new SkipBo(playerList);
        skipBo.addObserver(this);
        skipBo.addObserver(serverView);
    }

    @Override
    public void run() {
        startGame();
    }

    private void startGame(){
        gameECS.submit(skipBo::startGame);
        while (true) {
            try {
                GameEvent firstGameEndingEvent = gameECS.take().get();
                if (firstGameEndingEvent.getEventType() == GameEvent.Type.GAME_ENDING_EVENT) {
                    sendPayloadToAll(new ServerPayload(firstGameEndingEvent, null, null));
                    gameES.shutdownNow();

                }
                else if (firstGameEndingEvent == GameEvent.GAME_OVER){
                    continue;
//                    gameES.shutdownNow(); // todo maybe add an optional new game
                }
                else {
                    throw new RuntimeException("Unexpected event passed internally: " + firstGameEndingEvent);
                }
                serverView.printGameEndingEvent(firstGameEndingEvent);
                break;
            }
            catch (InterruptedException e) {
                gameES.shutdownNow();
            }
            catch (ExecutionException e) {
                sendPayloadToAll(new ServerPayload(GameEvent.SERVER_INTERNAL_ERROR, e.getMessage(), null));
                gameES.shutdownNow();
                throw new RuntimeException(e);
            }
        }
    }



    public void handleIncomingClientPayload(ClientPayload clientPayload) {
        SkipBo skipBo = ServerLobbyManager.gameControllers.get(clientPayload.gameID()).skipBo;
        if (skipBo == null) throw new RuntimeException("Game not found");
        PlayerMove playerMove = clientPayload.playerMove();

        if (playerMove.playerMoveType() == PlayerMoveType.CHAT) {
            handleChatMessage(playerMove);
        }
        else {
            skipBo.enqueuePlayerMove(playerMove);
        }

    }

    private void handleChatMessage(PlayerMove playerMove) {

        Player sender = this.skipBo.playerList.stream().filter(p->p.samePlayerID(playerMove.PlayerID())).findAny().get();
        String chat_message = String.join(" ", playerMove.arguments());
        String formatted_chat_message = "(CHAT) %s: %s".formatted(sender.name, chat_message);
        serverView.printGameMessage(formatted_chat_message);
        sendPayloadToOne(sender, new ServerPayload(GameEvent.CHAT_FROM_YOU, formatted_chat_message, null));
        sendPayloadToAllExcept(sender, new ServerPayload(GameEvent.CHAT_FROM_OTHERS, formatted_chat_message, null));
    }


    @Override
    public void onEvent(SkipBo skipBo, GameEventWrapper gameEventWrapper) {
        //unwraps gameEventWrapper to find optional targetedPlayer
        GameEvent gameEvent = gameEventWrapper.gameEvent();
        Player targetedPlayer = gameEventWrapper.targetedPlayer();


        //set up commonly used variables in switch cases
        ServerPayload serverPayload;
        String messageForAll, messageForAllExceptPlayer, messageForPlayer;
        Player currentPlayer = skipBo.playerList.get(skipBo.currentPlayerIndex);
        GameEvent.Type gameEventType = gameEvent.getEventType();

        Utils.debugPrint("Game sent " + gameEvent);

        switch (gameEvent) {
            case GameEvent.GAME_STARTED -> {
                for (Player player : skipBo.playerList) {
                    PlayerTurnInfo playerInfo = new PlayerTurnInfo(skipBo, player);
                    serverPayload = new ServerPayload(GameEvent.GAME_STARTED, null, playerInfo);
                    sendPayloadToOne(player, serverPayload);
                }
            }
            case GameEvent.GAME_OVER -> {
                for (Player player : skipBo.playerList) {
                    PlayerTurnInfo playerInfo = new PlayerTurnInfo(skipBo, player);
                    serverPayload = new ServerPayload(GameEvent.GAME_OVER, null, playerInfo);
                    sendPayloadToOne(player, serverPayload);
                }
            }

            case GameEvent.TURN_ENDED -> {
                serverPayload = new ServerPayload(GameEvent.TURN_ENDED, null, null);
                sendPayloadToAll(serverPayload);
            }
            case GameEvent.TURN_STARTED -> {
                PlayerTurnInfo playerInfo = new PlayerTurnInfo(skipBo, currentPlayer);
                serverPayload = new ServerPayload(GameEvent.YOUR_TURN, null, playerInfo);
                sendPayloadToOne(currentPlayer, serverPayload);
                for (Player player : skipBo.playerList) {
                    if (!player.equals(currentPlayer)) {
                        serverPayload = new ServerPayload(GameEvent.OPPONENT_TURN, null, null);
                        sendPayloadToOne(player, serverPayload);
                    }
                }
            }
            case GameEvent.MOVE_MADE -> {
                PlayerTurnInfo playerTurnInfo = new PlayerTurnInfo(skipBo, currentPlayer);
                serverPayload = new ServerPayload(GameEvent.YOU_MOVED, null, playerTurnInfo);
                sendPayloadToOne(currentPlayer, serverPayload);


                for (Player nonPlayer : skipBo.playerList) {
                    if (!nonPlayer.equals(currentPlayer)) {
                        PlayerTurnInfo nonPlayerTurnInfo = new PlayerTurnInfo(skipBo, nonPlayer);
                        serverPayload = new ServerPayload(GameEvent.OPPONENT_MOVED, null, nonPlayerTurnInfo);
                        sendPayloadToOne(nonPlayer, serverPayload);
                    }
                }
            }

            default -> {
                switch (gameEventType) {
                    case INVALID_MOVE -> {
                        serverPayload = new ServerPayload(gameEvent, null, null);
                        sendPayloadToOne(targetedPlayer, serverPayload);
                    }
                    case GAME_NOTIFICATION -> {
                        serverPayload = new ServerPayload(gameEvent, null, null);
                        sendPayloadToAll(serverPayload);
                    }
                }


            }
        };

    }


    private void sendPayloadToAll(ServerPayload serverPayload) {
        for (Map.Entry<Player, ServersClientHandler> player_client : playerToClientHandlers.entrySet()) {
            ServersClientHandler serversClientHandler = player_client.getValue();
            serversClientHandler.addPayloadToOutQueue(serverPayload);
        }
    }

    private void sendPayloadToAllExcept(Player exceptThisPlayer, ServerPayload serverPayload) {
        for (Map.Entry<Player, ServersClientHandler> player_client : playerToClientHandlers.entrySet()) {
            Player player = player_client.getKey();
            if (player.equals(exceptThisPlayer)) {continue;}
            ServersClientHandler serversClientHandler = player_client.getValue();
            serversClientHandler.addPayloadToOutQueue(serverPayload);
        }
    }

    private void sendPayloadToOne(Player player, ServerPayload serverPayload) {
        ServersClientHandler serversClientHandler = playerToClientHandlers.get(player);
        serversClientHandler.addPayloadToOutQueue(serverPayload);
    }
}
