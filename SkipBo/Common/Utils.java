package SkipBo.Common;

import java.util.UUID;

public class Utils {
    public static final boolean debug = false;

    public static void debugPrint(String msg) {
        if (debug) {
            System.out.println(msg);
        }
    }

    public static UUID generateUUID(String uniqueString) {
        return UUID.nameUUIDFromBytes((System.currentTimeMillis() + uniqueString).getBytes());
    }
}
