package SkipBo.Common;

import java.util.concurrent.ThreadLocalRandom;

public class Utils {

    public static String generateRandomName() {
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
}
