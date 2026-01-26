package SkipBo.Client.Interfaces;

import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.Enums.GameEvent;
import SkipBo.Common.ServerToClient.ServerPayload;
import SkipBo.Common.protocol.Command;
import SkipBo.Common.protocol.server.Welcome;

public interface ClientController_Interface {

    void handleServerCommand(Command serverCommand);

    /**
     * Send a validated player move to the server-side handler.
     * @param playerMove move to send
     * @requires playerMove != null
     */
    void sendPlayerMove(PlayerMove playerMove);

    /**
     * Kill client and cleanup due to network or game-ending event.
     * @param gameEvent reason for shutdown
     * @requires gameEvent != null
     */
    void killEverything(GameEvent gameEvent);

    /**
     * Handle an incoming payload from the server.
     * @param serverPayload payload to process
     * @requires serverPayload != null
     */
    void handleServerPayload(ServerPayload serverPayload);


    void handleWelcome(Welcome welcome);
}
