package SkipBo.Common.ServerToClient;

import SkipBo.Common.ClientToServer.PlayerMove;
import SkipBo.Common.GameEvent;
import SkipBo.Common.Player;

public record GameEventWrapper (GameEvent gameEvent, Player playerInfo, PlayerMove playerMove) {


    public GameEventWrapper(GameEvent gameEvent, Player playerInfo) {
        this(gameEvent, playerInfo, null);
    }

    public GameEventWrapper(GameEvent gameEvent, PlayerMove playerMove) {
        this(gameEvent, null, playerMove);
    }

    public GameEventWrapper(GameEvent gameEvent) {
        this(gameEvent, null, null);
    }


}
