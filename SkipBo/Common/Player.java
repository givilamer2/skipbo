package SkipBo.Common;

import SkipBo.Common.Enums.SyntaxValidationError;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class Player implements Serializable {
    public final String name;
    public final UUID playerID;
    public final boolean isComputer;

    /**
     * Create an anonymous player with a provided playerID.
     *
     * @param playerID the UUID for the player
     * @requires playerID != null
     * @ensures this.playerID == playerID
     */
    public Player(UUID playerID) {
        this.name = null;
        this.playerID = playerID;
        this.isComputer = false;
    }

    /**
     * Return the player's name with ANSI color codes stripped.
     *
     * @return cleaned player name
     * @requires name != null
     * @ensures \result != null
     */
    public String getCleanName(){
        return name.replaceAll("\u001B\\[[;\\d]*m", "");
    }

    /**
     * Format a human-readable name with ANSI pencil color.
     *
     * @param name the name to format
     * @return formatted name
     * @requires name != null
     * @ensures \result != null
     */
    private static String formatHumanName(String name) {
        return ANSI.PENCIL + name + ANSI.RESET;
    }

    /**
     * Generate a display name for computer players.
     *
     * @return a formatted bot name
     * @ensures \result != null
     */
    private static String generateBotName() {
        return ANSI.PINK + "BOT_" + generateRandomName() + ANSI.RESET;
    }

    /**
     * Generate a random name using adjective+noun+number.
     *
     * @return generated random name
     * @ensures \result != null
     */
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

    /**
     * Generate a random integer in [start, end).
     *
     * @param start lower bound (inclusive)
     * @param end upper bound (exclusive)
     * @return random integer between start (inclusive) and end (exclusive)
     * @requires end > start
     * @ensures \result >= start && \result < end
     */
    private static int generateRandomInt(int start, int end) {
        int number = ThreadLocalRandom.current().nextInt(start, end); // optional number suffix
        return number;
    }


    /**
     * Create a human player with a generated name.
     *
     * @ensures name != null && playerID != null
     */
    public Player() {
        this.name = formatHumanName(generateRandomName());
        this.playerID = Utils.generateUUID(name);
        this.isComputer = false;
    }

    /**
     * Create a human player with the provided name.
     *
     * @param name player's display name (must not contain spaces)
     * @requires name != null
     * @requires !name.contains(" ")
     * @ensures this.name != null && this.playerID != null
     */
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

    /**
     * Check if the provided UUID matches this player's ID.
     *
     * @param playerID the id to compare
     * @return true if equal
     * @requires playerID != null
     * @ensures \result == Objects.equals(this.playerID, playerID)
     */
    public boolean samePlayerID(UUID playerID) {
        return Objects.equals(this.playerID, playerID);
    }


    /**
     * Create a computer player with a generated bot name.
     *
     * @param isComputer whether the player is a computer
     * @ensures name != null && playerID != null && this.isComputer == isComputer
     */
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

    /**
     * Find a player by UUID in an iterable of players.
     *
     * @param players iterable collection of players
     * @param playerIDToFind the id to search for
     * @return the matching player or null if not found
     * @requires players != null
     * @requires playerIDToFind != null
     */
    public static Player findPlayerFromID(Iterable<Player> players, UUID playerIDToFind){
        for (Player player : players) {
            if (player.playerID.equals(playerIDToFind)) return player;
        }
        return null;
    }


}
