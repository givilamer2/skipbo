package SkipBo.Server.Interfaces;

import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.Enums.NetworkError;
import SkipBo.Common.Player;
import SkipBo.Common.protocol.Command;
import SkipBo.Common.protocol.common.Feature;
import SkipBo.Server.ServersClientHandler;

public interface NetworkController {



    /**
     * Handles incoming {@link ClientPayload} from {@link ServersClientHandler}
     *
     * <p><b>@Requires</b></p>
     * <ul>
     *   <li>{@code clientPayload != null}</li>
     * </ul>
     *
     * <p><b>@Ensures</b></p>
     * <ul>
     *   <li> {@code troubleCausingClient} is disconnected </li>
     * </ul>
     *
     */

    void processClientPayload(ClientPayload clientPayload);



    /**
     * Handles {@link NetworkError} from {@link ServersClientHandler}
     *
     * <p><b>@Requires</b></p>
     * <ul>
     *   <li>{@code networkError != null}</li>
     *   <li>{@code troubleCausingClient != null}</li>
     * </ul>
     *
     * <p><b>@Ensures</b></p>
     * <ul>
     *   <li> {@code troubleCausingClient} is disconnected </li>
     * </ul>
     *
     */
    void handleNetworkError(NetworkError networkError, ServersClientHandler serversClientHandler);


    Feature[] getSupportedFeatures();

    Command validateConnectingPlayer(Player player);

    void broadcast(Command command);
}
