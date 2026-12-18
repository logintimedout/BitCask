package net.logintimedout;

import java.nio.file.Path;

public final class ConsoleUI {

    private ConsoleUI() {
    }

    public static void printBanner() {
        //Ascii Art
        System.out.println();
        System.out.println("  ____  _ _    ____          _    ");
        System.out.println(" | __ )(_) |_ / ___|__ _ ___| | __");
        System.out.println(" |  _ \\| | __| |   / _` / __| |/ /");
        System.out.println(" | |_) | | |_| |__| (_| \\__ \\   < ");
        System.out.println(" |____/|_|\\__|\\____\\__,_|___/_|\\_\\");
        System.out.println(" ----------------------------------------");
        System.out.println(" BitCask Shell 0.1");
        System.out.println();
    }

    public static void printPrompt(String dbName) {
        System.out.print(dbName + "> ");
    }

    public static void printDbPrompt() {
        System.out.print("Enter Database Name (Use Existing/Create New): ");
    }

    public static void printConnected(Path dataFile) {
        System.out.println("Using database: " + dataFile.toString());
        System.out.println("Type help for available commands, or exit to quit.");
        System.out.println();
    }

    public static void printInfo(String tag, String message) {
        System.out.println("[" + tag + "] " + message);
    }

    public static void printSuccess(String tag, String message) {
        System.out.println("[" + tag + "] " + message);
    }

    public static void printWarn(String tag, String message) {
        System.out.println("[" + tag + "] " + message);
    }

    public static void printError(String message) {
        System.out.println("Error: " + message);
    }

    public static void printUsage(String usage) {
        System.out.println("Usage: " + usage);
    }

    public static void printRecord(Record record) {
        if (record == null) {
            System.out.println("null");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append(field("  _key", stringVal(record.getKey()), true));
        sb.append(field("  value", stringVal(record.getValue()), true));
        sb.append(field("  isActive", boolVal(record.getIsActive()), true));
        sb.append(field("  offset", numberVal(record.getOffset()), false));
        sb.append("}");
        System.out.println(sb.toString());
    }

    public static void printAck(String action, String key, long offset) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append(field("  acknowledged", boolVal(true), true));
        sb.append(field("  action", stringVal(action), true));
        sb.append(field("  _key", stringVal(key), true));
        sb.append(field("  offset", numberVal(offset), false));
        sb.append("}");
        System.out.println(sb.toString());
    }

    public static void printDeleteResult(String key, int deletedCount) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append(field("  acknowledged", boolVal(true), true));
        sb.append(field("  deletedCount", numberVal(deletedCount), true));
        sb.append(field("  _key", stringVal(key), false));
        sb.append("}");
        System.out.println(sb.toString());
    }

    public static void printCount(long count) {
        System.out.println(count);
    }

    public static void printHelp() {
        System.out.println("BitCask Shell Commands:");
        printHelpLine("put <key> <value>", "Insert or replace a record");
        printHelpLine("get <key>", "Find a record by key");
        printHelpLine("delete <key>", "Delete a record by key");
        printHelpLine("readall", "Display all active records");
        printHelpLine("len", "Count active records");
        printHelpLine("match <key> <val>", "Find a record matching key and value");
        printHelpLine("help", "Show this help message");
        printHelpLine("filesize", "Gets filesize in current bytes");
        printHelpLine("benchmark", "Gets records per second, by deleting and rewriting per n times");
        printHelpLine("exit", "Close the database and exit");
    }

    private static void printHelpLine(String cmd, String desc) {
        System.out.printf("  %-20s%s%n", cmd, desc);
    }

    private static String field(String name, String formattedValue, boolean trailingComma) {
        return name + ": " + formattedValue + (trailingComma ? "," : "") + "\n";
    }

    public static String stringVal(String value) {
        if (value == null) {
            return "null";
        }
        return "'" + escape(value) + "'";
    }

    public static String boolVal(boolean value) {
        return String.valueOf(value);
    }

    public static String numberVal(long value) {
        return String.valueOf(value);
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("'", "\\'");
    }
}
