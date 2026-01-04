package SkipBo.Server;

import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.ServerToClient.GameEventWrapper;

public interface SkipBoObserver {


    /**
     * Handles Game Events from Observed SkipBo-Model
     *
     * <p><b>@Requires</b></p>
     * <ul>
     *   <li>{@code skipbo != null && gameEventWrapper != null}</li>
     * </ul>
     *
     *
     */
    void handleSkipBoEvent(SkipBo skipBo, GameEventWrapper gameEventWrapper);
}
