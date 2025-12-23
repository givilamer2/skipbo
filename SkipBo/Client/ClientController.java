package SkipBo.Client;

import SkipBo.Common.InGame.GameEvent;
import SkipBo.Common.Protocol.PlayerTurnInfo;
import SkipBo.Common.Protocol.ServerPayload;

public class ClientController {


    public static void handleServerPayload(ServerPayload serverPayload) {
        String message = serverPayload.message();
        if (message != null && !message.isBlank()) ClientView.handleMessage(message);

        GameEvent gameEvent = serverPayload.gameEvent();
        GameEvent.Type eventType = gameEvent.getEventType();
        switch (eventType) {
            case GameEvent.Type.GAME_STATE_UPDATED -> {
                PlayerTurnInfo playerTurnInfo = serverPayload.playerTurnInfo();
                ClientView.handleNewState(gameEvent, playerTurnInfo);
            }
            case GameEvent.Type.INVALID_MOVE -> {
                ClientView.handleInvalidMove(gameEvent);
            }

            case SERVER_NOTIFICATION -> {}//do nothing because already printed above
            default -> throw new RuntimeException("Unexpected event");
        }

    }
}
