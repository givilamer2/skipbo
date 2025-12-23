import java.util.UUID;

public class Player {
    public final String name;
    public final UUID playerID;

    public Player() {
        this(Utils.generateRandomName());
    }

    public Player(String name) {
        this.name = name;
        this.playerID = UUID.nameUUIDFromBytes((System.currentTimeMillis() + name).getBytes());
    }
}
