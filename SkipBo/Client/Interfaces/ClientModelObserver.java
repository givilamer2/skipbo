package SkipBo.Client.Interfaces;

import SkipBo.Client.ClientModel;

public interface ClientModelObserver {
    /**
     * Called when the client model state has changed.
     * @param clientModel the updated model
     * @requires clientModel != null
     */
    void onStateChanged(ClientModel clientModel);
}
