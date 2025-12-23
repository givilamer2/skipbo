package SkipBo.Common;

import java.io.Serializable;
import java.util.UUID;

public class Player implements Serializable {
    public final String name;
    public final UUID playerID;

    public Player() {
        this(Utils.generateRandomName());
    }

    public Player(String name) {
        this.name = name;
        this.playerID = UUID.nameUUIDFromBytes((System.currentTimeMillis() + name).getBytes());
    }


    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("Player{");
        sb.append("name='").append(name).append('\'');
        sb.append(", playerID=").append(playerID);
        sb.append('}');
        return sb.toString();
    }
}
