import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.StandardOpenOption;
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
                    System.out.println("Loaded Record: " + "| Key: " + key + " | isActive: " + isActive + " | Offset: " + offset);
                } else {
                    keyDir.remove(key);
                    System.out.println("Excluded Deprecated Record: " + "| Key: " + key + " | isActive: " + isActive + " | Offset: " + offset);
                }
            }
        } catch (RuntimeException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void put(String key1, Record record) {
            //Write a record and put into Map
            DataFile.writeRecord(record, record.getIsActive());
            keyDir.put(record.getKey(), new Record(record.getKey(), record.getValue(), record.getIsActive(), record.getOffset()));
            System.out.println("Written Record: " + "| Key: " + record.getKey() + " | isActive: " + record.getIsActive() + " | Offset: " + record.getOffset());
    }

    public static Record get(String key) {
        return keyDir.get(key);
    }

    public static void delete(String key1) {
            Record record = keyDir.get(key1);
            if(record != null) {
                keyDir.remove(key1);
                //Write Record with false to indicate its deprecated/deleted
                DataFile.writeRecord(record, false);
                System.out.println("Deleted Record: " + "| Key: " + key1);
            } else {
                System.out.println("Record Does Not Exist Key: "  + key1);
            }
    }

    public static long getLen() {
        return keyDir.size();
    }
}
