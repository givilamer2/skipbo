package SkipBo.Client;

import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.GameEvent;
import SkipBo.Common.ServerToClient.ServerPayload;

public interface ClientController_Interface {

    void sendPlayerMove(PlayerMove playerMove);

    void killEverything(GameEvent gameEvent);

    void handleServerPayload(ServerPayload serverPayload);
}
