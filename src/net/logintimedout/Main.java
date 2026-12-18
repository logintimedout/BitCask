package net.logintimedout;

import java.io.IOException;
import java.nio.file.*;
import java.util.Scanner;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


public class Main {
    public static boolean isHalted = false;

    public static void main(String[] args) throws IOException {
        //Print Ascii LOGO
        ConsoleUI.printBanner();

        Scanner scanner = new Scanner(System.in);
        ConsoleUI.printDbPrompt();

        Path dataFile = Paths.get(scanner.nextLine().trim());
        String dbName = dataFile.getFileName().toString();

        DataFile.setDataFile(dataFile);

        //Initialize Keydir
        KeyDir session = new KeyDir(dbName, 1000, true);
        KeyDir.loadMap();
        ConsoleUI.printConnected(dataFile);
        //Loading scheduler to spawn threads
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

        //Starting worker in the background for a specific time interval to load SnapShot and to rebuild database
        //on the condition AutoCompact is true for the KeyDir object
            scheduler.scheduleAtFixedRate(() -> {
                if (session.getAutoCompact()) {
                    isHalted = true;

                    try {
                        System.out.println();
                        KeyDir.compact();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }

                    ConsoleUI.printPrompt(dbName);
                    isHalted = false;
                }
            }, 30, 30, TimeUnit.SECONDS);


        //REPL
        while (true) {
            ConsoleUI.printPrompt(dbName);

            String input = scanner.nextLine().trim();

            if (input.isEmpty()) continue;


            //Even blocks exit command to prevent data corruption(also cause Im lazy)
            if (isHalted) {
                ConsoleUI.printWarn("Halted", "Database is halted. Commands are disabled.");
                continue;
            }

            String[] shellArgs = input.split("\\s+");
            String command = shellArgs[0];

            if (command.equalsIgnoreCase("exit")) {

                ConsoleUI.printInfo("BitCask", "Closing database...");
                break;

            } else if(command.equalsIgnoreCase("benchmark")) {
                if(shellArgs.length < 2) {
                    ConsoleUI.printUsage("benchmark <amountOfRecords>");
                    continue;
                }

                //Turn off AutoCompact so it doesn't interfere with benchmark
                session.setAutoCompact(false);
                int amountOfRecords = Integer.parseInt(shellArgs[1]);

                KeyDir.benchmark(amountOfRecords);
                //Turn it back on after
                session.setAutoCompact(true);
            } else if (command.equalsIgnoreCase("get")) {

                if (shellArgs.length < 2) {
                    ConsoleUI.printUsage("get <key>");
                    continue;
                }

                Record record = KeyDir.get(shellArgs[1]);

                ConsoleUI.printRecord(record);

            } else if (command.equalsIgnoreCase("put")) {

                if (shellArgs.length < 3) {
                    ConsoleUI.printUsage("put <key> <value>");
                    continue;
                }

                String key = shellArgs[1];
                String value = shellArgs[2];

                boolean isActive = true;
                long offset = DataFile.getFileSize();

                Record record = new Record(key, value, isActive, offset);

                KeyDir.put(record, true);

            } else if (command.equalsIgnoreCase("delete")) {

                if (shellArgs.length < 2) {
                    ConsoleUI.printUsage("delete <key>");
                    continue;
                }

                String key = shellArgs[1];

                KeyDir.delete(key);

            } else if (command.equalsIgnoreCase("readall")) {

                KeyDir.readAll();

            } else if(command.equalsIgnoreCase("filesize")) {
                
                System.out.println(DataFile.getFileSize() + " bytes");

            } else if (command.equalsIgnoreCase("len")) {

                ConsoleUI.printCount(KeyDir.getLen());

            } else if(command.equalsIgnoreCase("compact")){
                //manual compaction
                KeyDir.compact();
            } else if (command.equalsIgnoreCase("match")) {

                if (shellArgs.length < 3) {
                    ConsoleUI.printUsage("match <key> <value>");
                    continue;
                }

                Record target = new Record(shellArgs[1], shellArgs[2]);
                Record found = session.findMatchingRecord(target);
                if(found == null) {
                    ConsoleUI.printError("Error: Key/Value does not match an existing record");
                } else {
                    ConsoleUI.printRecord(found);
                }

            } else if (command.equalsIgnoreCase("help")) {

                ConsoleUI.printHelp();

            } else {

                ConsoleUI.printError("Unknown command '" + command + "'. Type 'help' for available commands.");
            }
        }

        scheduler.shutdown();
        scanner.close();
    }
}
