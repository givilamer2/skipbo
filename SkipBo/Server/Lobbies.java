package SkipBo.Server;

import SkipBo.Common.protocol.Command;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

public class Lobbies {

    public static class Lobby {
        private final String lobbyName;
        private final List<ServersClientHandler> clientList = new CopyOnWriteArrayList<>();
        private final ServersClientHandler admin;

        public Lobby(String lobbyName, ServersClientHandler admin) {
            this.lobbyName = lobbyName;
            this.admin = admin;
            this.clientList.add(admin);
        }

        public String getName() {
            return lobbyName;
        }

        public boolean contains(ServersClientHandler client) {
            return clientList.contains(client);
        }

        public void add(ServersClientHandler client) {
            clientList.add(client);
        }

        public List<ServersClientHandler> getClientList() {
            return clientList;
        }

        @Override
        public String toString() {
            final StringBuilder sb = new StringBuilder();
            sb.append(lobbyName);
            sb.append(Command.VALUE_SEPERATOR);
            sb.append(clientList.stream().map((c) -> c.getPlayer().getName()).collect(Collectors.joining(Command.VALUE_SEPERATOR)));
            return sb.toString();
        }
    }

    private final ServerLobbyManager serverLobbyManager;
    private final Map<String, Lobby> lobbyMap = new ConcurrentHashMap<>();




    //assumes name is prevalidated
    public void create(ServersClientHandler client, String lobbyName) {
        var newLobby = new Lobby(lobbyName, client);
        lobbyMap.put(lobbyName, newLobby);
    }

    //assumes client is not already in one and lobby name is valid
    public void join(ServersClientHandler client, String lobbyName) {
        Lobby lobbyToJoin = lobbyMap.get(lobbyName);
        if (lobbyToJoin == null) throw new RuntimeException("Caller should check");
        lobbyToJoin.add(client);
    }


    //assumes client is in this lobby and lobby name is valid
    public void start(ServersClientHandler client, String lobbyName) {
        List<ServersClientHandler> clientList = lobbyMap.get(lobbyName).getClientList();
        lobbyMap.remove(lobbyName);
        this.serverLobbyManager.startGame(clientList);
    }

    public String getInfo() {
        return lobbyMap.values().stream().map(Lobby::toString).collect(Collectors.joining(Command.LIST_SEPERATOR));
    }




    public Lobbies(ServerLobbyManager serverLobbyManager) {
        this.serverLobbyManager = serverLobbyManager;
    }

    public boolean lobbyExists(String lobbyName) {
        return lobbyMap.containsKey(lobbyName);
    }

    public boolean clientInThisLobby(String lobbyName, ServersClientHandler client) {

        Lobby lobby = lobbyMap.get(lobbyName);
        if (lobby == null) return false;

        return lobby.contains(client);
    }




    public boolean clientInALobby(ServersClientHandler client) {
        for (Lobby lobby : lobbyMap.values()) {
            if (lobby.contains(client)) {
                return true;
            }
        }
        return false;
    }

    public boolean validNewLobbyName(String lobbyName) {
        for (Lobby lobby : lobbyMap.values()) {
            if (lobby.getName().equals(lobbyName)) return false;
        }
        return true;
    }

}
