package com.expensetracker.util;

/**
 * Centralised console styling helper.
 *
 * Keeps every ANSI color code, banner, divider and table-drawing
 * routine in one place so the rest of the application never has to
 * deal with raw escape sequences.
 */
public final class ConsoleUI {

    // ---- ANSI color codes -------------------------------------------------
    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";
    public static final String GRAY = "\u001B[90m";

    private static final int WIDTH = 64;

    private ConsoleUI() {
    }

    public static void banner() {
        System.out.println(CYAN + BOLD);
        System.out.println("  ______                                ");
        System.out.println(" / _____)                               ");
        System.out.println("( (____  ____   ____  ____ _   _  ____  ");
        System.out.println(" \\____ \\|    \\ / _  |/ ___) | | |/ _  ) ");
        System.out.println(" _____) ) | | ( ( | | |   | |_| ( (/ /  ");
        System.out.println("(______/|_|_|_|\\_||_|_|    \\____|\\____) ");
        System.out.println();
        System.out.println("        S M A R T   E X P E N S E   T R A C K E R" + RESET);
        System.out.println(GRAY + line('=') + RESET);
        System.out.println(WHITE + "  Personal finance, from the command line." + RESET);
        System.out.println(GRAY + line('=') + RESET);
    }

    public static String line(char c) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < WIDTH; i++) sb.append(c);
        return sb.toString();
    }

    public static void section(String title) {
        System.out.println();
        System.out.println(BLUE + BOLD + " " + title + RESET);
        System.out.println(GRAY + line('-') + RESET);
    }

    public static void success(String msg) {
        System.out.println(GREEN + "  ✔ " + msg + RESET);
    }

    public static void warn(String msg) {
        System.out.println(YELLOW + "  ⚠ " + msg + RESET);
    }

    public static void error(String msg) {
        System.out.println(RED + "  ✘ " + msg + RESET);
    }

    public static void info(String msg) {
        System.out.println(CYAN + "  ℹ " + msg + RESET);
    }

    /** Renders an ASCII progress/usage bar, e.g. for budget consumption. */
    public static String bar(double fraction, int width) {
        fraction = Math.max(0, Math.min(1.2, fraction)); // allow slight overflow visual
        int filled = (int) Math.round(Math.min(1.0, fraction) * width);
        String color = fraction >= 1.0 ? RED : (fraction >= 0.8 ? YELLOW : GREEN);
        StringBuilder sb = new StringBuilder();
        sb.append(color);
        for (int i = 0; i < filled; i++) sb.append('█');
        for (int i = filled; i < width; i++) sb.append(GRAY).append('░');
        sb.append(RESET);
        return sb.toString();
    }

    public static void pause() {
        System.out.println(GRAY + line('-') + RESET);
    }
}
