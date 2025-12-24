package SkipBo.Server;

import SkipBo.Server.Game.ServerController;
import SkipBo.Server.Game.SkipBo;

public class Server {


    public static void main(String[] args)  {

        ServerController serverController = new ServerController();
        ServerListener serverListener = new ServerListener(serverController);
        serverListener.startListening();
    }
}
