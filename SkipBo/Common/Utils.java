package SkipBo.Common;

import java.util.List;
import java.util.UUID;

public class Utils {
    public static boolean debug = false;
    public static final String delimiter = " ";

    public static void debugPrint(String msg) {
        if (debug) {
            System.out.println( ANSI.RED + "DEBUG: " + ANSI.RESET + msg );
        }
    }

    public static String formatUUID(UUID uuid) {
        return ANSI.GREEN + String.format("%.8s", uuid) + ANSI.RESET;
    }

    public static UUID generateUUID(String uniqueString) {
        return UUID.nameUUIDFromBytes((System.currentTimeMillis() + uniqueString).getBytes());
    }


    public static List<?> deepCopy(List<?> list) {
        return list.stream()
                   .map(element -> {
                       if (element instanceof List<?> innerList) {
                           return deepCopy(innerList); // recursive copy
                       } else {
                           return element; // primitive/immutable (Integer)
                       }
                   })
                   .toList(); // creates an immutable copy
    }
}
