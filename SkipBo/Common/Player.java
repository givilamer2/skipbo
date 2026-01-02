package SkipBo.Common;

import SkipBo.Common.Exceptions.SyntaxValidationError;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class Player implements Serializable {
    public final String name;
    public final UUID playerID;
    public final boolean isComputer;

    public Player(UUID playerID) {
        this.name = null;
        this.playerID = playerID;
        this.isComputer = false;
    }

    public String getCleanName(){
        return name.replaceAll("\u001B\\[[;\\d]*m", "");
    }

    private static String formatHumanName(String name) {
        return ANSI.PENCIL + name + ANSI.RESET;
    }

    private static String generateBotName() {
        return ANSI.PINK + "BOT_" + generateRandomName() + ANSI.RESET;
    }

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
        this.name = formatHumanName(generateRandomName());
        this.playerID = Utils.generateUUID(name);
        this.isComputer = false;
    }

    public Player(String name) {
        if (name.contains(" ")) {
            throw new RuntimeException(SyntaxValidationError.NAME_NO_SPACES.errorMessage);
        }
        this.name = formatHumanName(name);
        this.playerID = Utils.generateUUID(name);
        this.isComputer = false;
    }



    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        Player playerInfo = (Player) object;
        return Objects.equals(playerID, playerInfo.playerID);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(playerID);
    }

    public boolean samePlayerID(UUID playerID) {
        return Objects.equals(this.playerID, playerID);
    }


    public Player(boolean isComputer) {
        this.name = generateBotName();
        this.isComputer = isComputer;
        this.playerID = Utils.generateUUID(name);
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("Player_Info{");
        sb.append("name='").append(name).append('\'');
        sb.append(", playerID=").append(playerID);
        sb.append(", isComputer=").append(isComputer);
        sb.append('}');
        return sb.toString();
    }

    public static Player findPlayerFromID(Iterable<Player> players, UUID playerIDToFind){
        for (Player player : players) {
            if (player.playerID.equals(playerIDToFind)) return player;
        }
        return null;
    }


}
