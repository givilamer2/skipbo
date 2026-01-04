package SkipBo.Server.Interfaces;

import SkipBo.Common.ServerToClient.GameEventWrapper;
import SkipBo.Server.Skipbo;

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
    void handleSkipBoEvent(Skipbo skipBo, GameEventWrapper gameEventWrapper);
}
