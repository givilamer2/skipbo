public class Player {
    public final String name;

    public Player() {
        this(Utils.generateRandomName());
    }

    public Player(String name) {
        this.name = name;
    }
}
