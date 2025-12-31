package SkipBo.Server;

import SkipBo.Common.ClientToServer.ClientPayload;
import SkipBo.Common.NetworkError;

public interface NetworkController {

    void processClientPayload(ClientPayload clientPayload);

    void handleNetworkError(NetworkError networkError, ServersClientHandler serversClientHandler);
}
