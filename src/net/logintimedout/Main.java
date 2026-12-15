package net.logintimedout;

import java.io.IOException;
import java.nio.file.*;
import java.util.Scanner;


public class Main {
    public static void main(String[] args) throws IOException {
        System.out.println("Starting BitCask");
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter Database Name(Use Existing/Create New)");
        Path dataFile = Paths.get(scanner.nextLine());
        DataFile.setDataFile(dataFile);

        //Initialize Keydir
        KeyDir.loadMap();

        //REPL
        // REPL
        while (true) {
            System.out.print("> ");

            String input = scanner.nextLine().trim();

            if (input.isEmpty()) continue;

            String[] shellArgs = input.split("\\s+");
            String command = shellArgs[0];

            if (command.equalsIgnoreCase("exit")) {

                System.out.println("Closing Database..");
                break;

            } else if (command.equalsIgnoreCase("get")) {

                if (shellArgs.length < 2) {
                    System.out.println("Usage: get <key>");
                    continue;
                }

                Record record = KeyDir.get(shellArgs[1]);

                System.out.println("net.logintimedout.Record: " + "| Key: " + record.getKey() + " | Value: " + record.getValue() + " | isActive: " + record.getIsActive() + " | Offset: " + record.getOffset());


            } else if (command.equalsIgnoreCase("put")) {

                if (shellArgs.length < 3) {
                    System.out.println("Usage: put <key> <value>");
                    continue;
                }

                String key = shellArgs[1];
                String value = shellArgs[2];

                boolean isActive = true;
                long offset = Files.size(dataFile);

                Record record = new Record(key, value, isActive, offset);

                KeyDir.put(record);

            } else if (command.equalsIgnoreCase("delete")) {

                if (shellArgs.length < 2) {
                    System.out.println("Usage: delete <key>");
                    continue;
                }

                String key = shellArgs[1];

                KeyDir.delete(key);

            } else if (command.equalsIgnoreCase("readall")) {

                KeyDir.readAll();

            } else if(command.equalsIgnoreCase("len")) {
                System.out.println("Length: " + KeyDir.getLen());
            }
            else {

                System.out.println("Unknown command: " + command);
            }

        }

        scanner.close();
    }
}
