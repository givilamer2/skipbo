package SkipBo.Common;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class Player implements Serializable {
    public final String name;
    public final UUID playerID;
    public final boolean isComputer;


    private static String generateRandomName() {
        final String[] ADJECTIVES = {
                "Swift", "Mighty", "Sneaky", "Brave", "Clever", "Fierce", "Shadow"
        };

        final String[] NOUNS = {
                "Tiger", "Falcon", "Wizard", "Ninja", "Knight", "Dragon", "Samurai"
        };

        int adjIndex = ThreadLocalRandom.current().nextInt(ADJECTIVES.length);
        int nounIndex = ThreadLocalRandom.current().nextInt(NOUNS.length);
        int number = generateRandomInt(1, 1000);
        return ADJECTIVES[adjIndex]  + NOUNS[nounIndex] + "_" + number;
    }

    private static int generateRandomInt(int start, int end) {
        int number = ThreadLocalRandom.current().nextInt(start, end); // optional number suffix
        return number;
    }


    public Player() {
        this(generateRandomName());
    }

    public Player(String name) {
        this.name = ANSI.PENCIL+name+ANSI.RESET;
        this.playerID = Utils.generateUUID(name);
        this.isComputer = false;
    }


    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        Player player = (Player) object;
        return Objects.equals(playerID, player.playerID);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(playerID);
    }

    public boolean samePlayerID(UUID playerID) {
        return Objects.equals(this.playerID, playerID);
    }


    public Player(boolean isComputer) {
        this.name = ANSI.PINK+"BOT_"+generateRandomName() +ANSI.RESET;
        this.isComputer = isComputer;
        this.playerID = Utils.generateUUID(name);
    }

    @Override
    public String toString() {
        return name;
    }



}
