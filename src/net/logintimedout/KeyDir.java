package net.logintimedout;

import java.io.DataInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class KeyDir {
    private static HashMap<String, Record> keyDir = new HashMap<>();

    private String dbName;
    private int maxRecords;

    //Unused (For Now) indicates if compaction is manual(main thread) or automatically runs(seperate worker)
    private boolean autoCompact;

    public KeyDir() {
        this.dbName = "default.db";
        this.maxRecords = 1000;
        this.autoCompact = true;
    }

    public KeyDir(String dbName, int maxRecords, boolean autoCompact) {
        this.dbName = dbName;
        this.maxRecords = maxRecords;
        this.autoCompact = autoCompact;
    }


    //Unused (For Now)
    public String getDbName() {
        return this.dbName;
    }

    public void setDbName(String dbName) {
        this.dbName = dbName;
    }

    public int getMaxRecords() {
        return this.maxRecords;
    }

    public void setMaxRecords(int maxRecords) {
        this.maxRecords = maxRecords;
    }

    public boolean getAutoCompact() {
        return this.autoCompact;
    }

    public void setAutoCompact(boolean autoCompact) {
        this.autoCompact = autoCompact;
    }
    //

    public Record findMatchingRecord(Record target) {
        for (Record record : keyDir.values()) {
            if (record.getIsActive() && record.isSameRecord(target)) {
                return record;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return "KeyDir{dbName='" + dbName + "', maxRecords=" + maxRecords + ", autoCompact=" + autoCompact + ", size=" + keyDir.size() + "}";
    }

    public static void loadMap() {
        //READ ALL Records and Append Individually
        try(DataInputStream in = new DataInputStream(
                Files.newInputStream(DataFile.getDataFile())
        )) {
            while(in.available() > 0) {
                int keyLength = in.readInt();
                byte[] keyBytes = new byte[keyLength];
                in.readFully(keyBytes);

                int valueLength = in.readInt();
                byte[] valueBytes = new byte[valueLength];
                in.readFully(valueBytes);


                String key = new String(keyBytes, StandardCharsets.UTF_8);
                String value = new String(valueBytes, StandardCharsets.UTF_8);
                boolean isActive = in.readBoolean();
                long offset = in.readLong();

                //Only appends Active Records to Map
                if(isActive) {
                    keyDir.put(key, new Record(key, value, isActive, offset));
                    ConsoleUI.printInfo("KeyDir", "Loaded " + ConsoleUI.stringVal(key) + " (offset=" + ConsoleUI.numberVal(offset) + ")");
                } else {
                    keyDir.remove(key);
                    ConsoleUI.printWarn("KeyDir", "Excluded deprecated " + ConsoleUI.stringVal(key) + " (offset=" + ConsoleUI.numberVal(offset) + ")");
                }
            }
        } catch (RuntimeException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void put(Record record) throws IOException {
            //Write a record and put into Map
            Record dummyRecord = KeyDir.get(record.getKey());
            if(dummyRecord == null) {
                DataFile.writeRecord(record);
                keyDir.put(record.getKey(), new Record(record.getKey(), record.getValue(), record.getIsActive(), record.getOffset()));
                ConsoleUI.printAck("inserted", record.getKey(), record.getOffset());
            } else {
                KeyDir.delete(record.getKey(), false);
                DataFile.writeRecord(record);
                keyDir.put(record.getKey(), new Record(record.getKey(), record.getValue(), record.getIsActive(), record.getOffset()));
                ConsoleUI.printAck("replaced", record.getKey(), record.getOffset());
            }
    }

    public static Record get(String key) {
        Record record = keyDir.get(key);
        if(record != null) {
            return record;
        } else {
            return null;
        }
    }

    public static void delete(String key1) throws IOException {
        delete(key1, true);
    }

    private static void delete(String key1, boolean printOutput) throws IOException {
            Record record = keyDir.get(key1);
            if(record != null) {
                keyDir.remove(key1);
                DataFile.writeRecord(new Record(record.getKey(), record.getValue(), false, Files.size(DataFile.getDataFile())));
                if (printOutput) {
                    ConsoleUI.printDeleteResult(key1, 1);
                }
            } else if (printOutput) {
                ConsoleUI.printDeleteResult(key1, 0);
            }
    }

    
    public static void readAll() {
        if (keyDir.isEmpty()) {
            System.out.println("[]");
            return;
        }
        for(Record record : keyDir.values()) {
            ConsoleUI.printRecord(record);
        }
    }

    public static void rebuild() throws IOException {
        Path dataFile = DataFile.getDataFile();
        //Deletes current Database(ALl records are now getting according to whats stored in memory)
        //(hopefully improve this for safe rebuild)
        Files.deleteIfExists(DataFile.getDataFile());

        ConsoleUI.printWarn("Compaction", "Rebuilding database, please wait...");
        for(Record record : keyDir.values()) {
            DataFile.setDataFile(dataFile);
            record = new Record(record.getKey(), record.getValue(), record.getIsActive(), Files.size(dataFile));
            DataFile.writeRecord(record);
            ConsoleUI.printInfo("Compaction", "Loaded " + ConsoleUI.stringVal(record.getKey()) + " (offset=" + ConsoleUI.numberVal(record.getOffset()) + ")");
        }
        ConsoleUI.printSuccess("Compaction", "Finished rebuilding database.");
    }


    public static long getLen() {
        return keyDir.size();
    }
}
