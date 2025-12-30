package SkipBo;

import SkipBo.Client.Client;
import SkipBo.Server.Server;

import java.io.IOException;

public class SkipBo {
    public static void main(String[] args) throws IOException {

        if (args.length == 0) {
            throw new IllegalArgumentException("Usage: server [port] | client <address> <port>");
        }
        String command = args[0].toLowerCase();
        String address = "localhost";
        int port = 12345;
        switch (command) {
            case "server" -> {
                if (args.length == 2) {
                    port = Integer.parseInt(args[1]);
                }
                Server.startServer(port);
            }
            case "client" -> {
                if (args.length == 3) {
                    address = args[1];
                    port = Integer.parseInt(args[2]);
                }
                Client.startHumanClient(address, port);
            }



        }
    }
}
