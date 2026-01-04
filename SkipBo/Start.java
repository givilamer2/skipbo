package SkipBo;

import SkipBo.Client.Client;
import SkipBo.Server.Server;

import java.io.IOException;

public class Start {
    /**
     * CLI entry point to start server, client or bots.
     *
     * @param args command line arguments
     *             server <port> [autostartPlayers]
     *             client <address> <port> [name? (true/false)]
     *             bot <address> <port> <numberOfBots> [mute move messages]
     * @throws IOException on network errors when starting client/server
     * @requires args != null
     */
    public static void main(String[] args) throws IOException {
        String usage = "Usage: \n> server <port> [autostartPlayers]\n> client <address> <port> [name? (true/false)]\n> bot <address> <port> <numberOfBots> [mute move messages]";
        System.out.println(usage);
        if (args.length == 0) {
            throw new IllegalArgumentException(usage);
        }
        String command = args[0].toLowerCase();
        String address = "localhost";

        int port = 12345;
        int autostartPlayers = -1;
        boolean wantName = true;
        switch (command) {
            case "server" -> {
                if (args.length == 2) {
                    port = Integer.parseInt(args[1]);
                }
                else if (args.length == 3) {
                    port = Integer.parseInt(args[1]);
                    autostartPlayers = Integer.parseInt(args[2]);
                }
                Server.startServer(port, autostartPlayers);
            }
            case "client" -> {
                if (args.length == 3) {
                    address = args[1];
                    port = Integer.parseInt(args[2]);
                }else if (args.length == 4) {
                    address = args[1];
                    port = Integer.parseInt(args[2]);
                    wantName = Boolean.parseBoolean(args[3]);
                }
                Client.startHumanClient(address, port, !wantName);
            }

            case "bot" -> {
                int noOfBots = 1;
                boolean muteMove = false;
                if (args.length == 4) {
                    address = args[1];
                    port = Integer.parseInt(args[2]);
                    noOfBots = Integer.parseInt(args[3]);
                } else if (args.length == 5) {
                    address = args[1];
                    port = Integer.parseInt(args[2]);
                    noOfBots = Integer.parseInt(args[3]);
                    muteMove = Boolean.parseBoolean(args[4]);
                }
                Client.startBot(address, port, noOfBots, muteMove);
            }



        }
    }
}
