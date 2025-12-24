package SkipBo.Common;

import java.io.Serializable;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class Player implements Serializable {
    public final String name;
    public final UUID playerID;


    private static String generateRandomName() {
        final String[] ADJECTIVES = {
                "Swift", "Mighty", "Sneaky", "Brave", "Clever", "Fierce", "Shadow"
        };

        final String[] NOUNS = {
                "Tiger", "Falcon", "Wizard", "Ninja", "Knight", "Dragon", "Samurai"
        };

        int adjIndex = ThreadLocalRandom.current().nextInt(ADJECTIVES.length);
        int nounIndex = ThreadLocalRandom.current().nextInt(NOUNS.length);
        int number = ThreadLocalRandom.current().nextInt(1, 1000); // optional number suffix
        return ADJECTIVES[adjIndex]  + NOUNS[nounIndex] + "_" + number;
    }


    public Player() {
        this(generateRandomName());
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
