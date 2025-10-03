package org.example.demo1.models.util;

public class ColorLogger {
    private static final String RESET = "\u001B[0m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[34m";
    private static final String CYAN = "\u001B[36m";

    public static void info(String msg) {
        System.out.println(BLUE + "[INFO] " + RESET + msg);
    }

    public static void success(String msg) {
        System.out.println(GREEN + "[SUCCESS] " + RESET + msg);
    }

    public static void warn(String msg) {
        System.out.println(YELLOW + "[WARN] " + RESET + msg);
    }

    public static void error(String msg) {
        System.out.println(RED + "[ERROR] " + RESET + msg);
    }

    public static void debug(String msg) {
        System.out.println(CYAN + "[DEBUG] " + RESET + msg);
    }
}
