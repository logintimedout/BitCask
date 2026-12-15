package net.logintimedout;

import java.io.DataInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

public class KeyDir {
    private static HashMap<String, Record> keyDir = new HashMap<>();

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
                    System.out.println("Loaded net.logintimedout.Record: " + "| Key: " + key + " | isActive: " + isActive + " | Offset: " + offset);
                } else {
                    keyDir.remove(key);
                    System.out.println("Excluded Deprecated net.logintimedout.Record: " + "| Key: " + key + " | isActive: " + isActive + " | Offset: " + offset);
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
                System.out.println("Written net.logintimedout.Record: " + "| Key: " + record.getKey() + " | isActive: " + record.getIsActive() + " | Offset: " + record.getOffset());
            } else {
                KeyDir.delete(record.getKey());
                DataFile.writeRecord(record);
                keyDir.put(record.getKey(), new Record(record.getKey(), record.getValue(), record.getIsActive(), record.getOffset()));
                System.out.println("Replaced net.logintimedout.Record: " + "| Key: " + record.getKey() + " | isActive: " + record.getIsActive() + " | Offset: " + record.getOffset());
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
            Record record = keyDir.get(key1);
            if(record != null) {
                keyDir.remove(key1);
                //Write net.logintimedout.Record with false to indicate its deprecated/deleted
                DataFile.writeRecord(new Record(record.getKey(), record.getValue(), false, Files.size(DataFile.getDataFile())));
                System.out.println("Deleted net.logintimedout.Record: " + "| Key: " + key1);
            } else {
                System.out.println("net.logintimedout.Record Does Not Exist Key: "  + key1);
            }
    }

    public static void readAll() {
        for(Record record : keyDir.values()) {
            System.out.println("net.logintimedout.Record: " + "| Key: " + record.getKey() + " | Value: " + record.getValue() + " | isActive: " + record.getIsActive() + " | Offset: " + record.getOffset());
        }
    }

    public static long getLen() {
        return keyDir.size();
    }
}
