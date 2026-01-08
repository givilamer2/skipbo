package SkipBo.Common;

import SkipBo.Common.Enums.SyntaxValidationError;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class Player implements Serializable {
    private final String name;
    public final UUID playerID;
    public final boolean isComputer;

    /**
     * Create a player with the provided name, ID, and type.
     *
     * @param name player's display name
     * @param playerID the UUID for the player
     * @param isComputer whether the player is a computer
     * @requires name != null
     * @requires playerNameValid(name) == true (must be alphanumeric with underscores/dashes)
     * @requires playerID != null
     * @ensures this.name == name && this.playerID == playerID && this.isComputer == isComputer
     */

    public Player(String name, UUID playerID, boolean isComputer) {
        if (!playerNameValid(name)) {
            throw new RuntimeException(SyntaxValidationError.INVALID_NAME.errorMessage);
        }
        this.name = name;
        this.playerID = playerID;
        this.isComputer = isComputer;
    }

    /**
     * Create an anonymous player with a provided playerID.
     *
     * @param playerID the UUID for the player
     * @requires playerID != null
     * @ensures this.playerID == playerID
     */
    public Player(UUID playerID) {
        this(null, playerID, false);
    }

    /**
     * Create a computer player with a generated bot name.
     *
     * @param isComputer whether the player is a computer
     * @ensures name != null && playerID != null && this.isComputer == isComputer
     */
    public Player(boolean isComputer) {
        String name = generateBotName();
        this(name, Utils.generateUUID(name), isComputer);
    }

    /**
     * Create a human player with a generated name.
     *
     * @ensures name != null && playerID != null
     */
    public Player() {
        String name = generateRandomName();
        this(generateRandomName(), Utils.generateUUID(name), false);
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
        this(name, Utils.generateUUID(name), false);
    }

    /**
     * Return the player's name
     *
     * @return player name
     * @requires name != null
     * @ensures \result != null
     */
    public String getName(){
        return name;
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

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("Player_Info{");
        sb.append("name='").append(getFormattedName()).append('\'');
        sb.append(", playerID=").append(playerID);
        sb.append(", isComputer=").append(isComputer);
        sb.append('}');
        return sb.toString();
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
    private static String formatBotName(String name) {return ANSI.PINK + name + ANSI.RESET;}

    /**
     * Generate a display name for computer players.
     *
     * @return a formatted bot name
     * @ensures \result != null
     */
    private static String generateBotName() {
        return "BOT_" + generateRandomName();
    }


    public String getFormattedName() {
        if (isComputer){
            return formatBotName(name);
        }else{
            return formatHumanName(name);
        }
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
     * Validate a player name against allowed characters.
     *
     * @param name the name to validate
     * @return true if valid
     * @requires name != null
     */

    public static boolean playerNameValid(String name) {
        return name != null && name.matches("[A-Za-z0-9_-]+");
    }



}
