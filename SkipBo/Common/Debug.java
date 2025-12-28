package SkipBo.Common;

public class Debug {
    public static final boolean debug = false;

    public static void print(String msg) {
        if (debug) {
            System.out.println(msg);
        }
    }
}
