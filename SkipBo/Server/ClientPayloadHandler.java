package SkipBo.Server;

import SkipBo.Common.ClientToServer.ClientPayload;

public interface ClientPayloadHandler {

    void handleIncomingClientPayload(ClientPayload clientPayload);
}
