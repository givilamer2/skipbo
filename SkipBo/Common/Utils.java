package SkipBo.Common;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class Utils {
    public static boolean debug = false;
    public static final String delimiter = " ";
    public static final String argsDelimiter = ",";
    public static final String argDelimiter = ".";

    /**
     * Print a debug message to stdout when debug mode is enabled.
     *
     * @param msg message to print
     * @requires msg != null
     * @ensures if debug is true, message is printed to stdout
     */
    public static void debugPrint(String msg) {
        if (debug) {
            System.out.println( ANSI.RED + "DEBUG: " + ANSI.RESET + msg );
        }
    }

    /**
     * Format a UUID as a short green-highlighted string.
     *
     * @param uuid the UUID to format
     * @return a short, colored string representation of the UUID
     * @requires uuid != null
     * @ensures \result != null
     */
    public static String formatUUID(UUID uuid) {
        return ANSI.GREEN + String.format("%.8s", uuid) + ANSI.RESET;
    }

    /**
     * Generate a UUID based on the current time and a unique string.
     *
     * @param uniqueString a string used to derive the UUID
     * @return a UUID derived from the input and current time
     * @requires uniqueString != null
     * @ensures \result != null
     */
    public static UUID generateUUID(String uniqueString) {
        return UUID.nameUUIDFromBytes((System.currentTimeMillis() + uniqueString).getBytes());
    }


    /**
     * Create a deep copy of a list containing nested lists (recursively).
     * The copy is shallow for non-list elements and creates new list objects for nested lists.
     *
     * @param list the list to copy
     * @return a (possibly immutable) copy of the input list structure
     * @requires list != null
     * @ensures \result != null
     */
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


    public static List<String> splitArgs (String argsString){
        return new ArrayList<>(List.of(argsString.split("\\"+ Utils.argsDelimiter)));
    }

    public static List<String> splitArg (String argString){
        return new ArrayList<>(List.of(argString.split("\\"+ Utils.argDelimiter)));
    }

    public static List<String> splitCommand (String commandStr){
        return new ArrayList<>(List.of(commandStr.split( Utils.delimiter)));
    }



    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        while (true) {
            String input = scanner.nextLine();
            System.out.println(splitCommand(input));
        }
    }
}
