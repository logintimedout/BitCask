import java.io.DataInputStream;
import java.io.DataOutputStream;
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
        } catch (Exception e) {
            if (e.getClass().equals(NoSuchFileException.class)) {

                System.out.println("File doesn't exist");
            } else {
                //Improve exception handling
                e.printStackTrace();
            }
        }


    }

    public static void put(String key1, Record record1) {
        //Write a record and put into Map
        try(DataOutputStream out = new DataOutputStream(
                Files.newOutputStream(DataFile.getDataFile(),
                        StandardOpenOption.CREATE,
                        StandardOpenOption.WRITE,
                        StandardOpenOption.APPEND)
        )) {
            byte[] key = record1.getKey().getBytes(StandardCharsets.UTF_8);
            byte[] value = record1.getValue().getBytes(StandardCharsets.UTF_8);
            boolean isActive = record1.getIsActive();
            long offset = record1.getOffset();

            out.writeInt(key.length);
            out.write(key);

            out.writeInt(value.length);
            out.write(value);

            out.writeBoolean(isActive);
            out.writeLong(offset);

            keyDir.put(record1.getKey(), new Record(record1.getKey(), record1.getValue(), record1.getIsActive(), record1.getOffset()));
            System.out.println("Written Record: " + "| Key: " + record1.getKey() + " | isActive: " + record1.getIsActive() + " | Offset: " + record1.getOffset());
        } catch (Exception e) {
            if (e.getClass().equals(NoSuchFileException.class)) {
                System.out.println("File doesn't exist");
            } else {
                //Improve exception handling
                e.printStackTrace();
            }
        }
    }

    public static Record get(String key) {
        return keyDir.get(key);
    }

    public static void delete(String key1) {
        Record record = keyDir.get(key1);
        try(DataOutputStream out = new DataOutputStream(
                Files.newOutputStream(DataFile.getDataFile(),
                        StandardOpenOption.CREATE,
                        StandardOpenOption.WRITE,
                        StandardOpenOption.APPEND
                )
        )) {
            keyDir.remove(key1);
            byte[] key = record.getKey().getBytes(StandardCharsets.UTF_8);
            byte[] value = record.getValue().getBytes(StandardCharsets.UTF_8);
            //set isActive to false to indicate deleted key
            boolean isActive = false;
            long offset = out.size();

            out.writeInt(key.length);
            out.write(key);

            out.writeInt(value.length);
            out.write(value);

            out.writeBoolean(isActive);
            out.writeLong(offset);
            System.out.println("Deleted Record: " + "| Key: " + key1);
        } catch (Exception e) {
            if (e.getClass().equals(NoSuchFileException.class)) {
                System.out.println("File doesn't exist");
            } else {
                //Improve exception handling
                e.printStackTrace();
            }
        }
    }

    public static long getLen() {
        return keyDir.size();
    }
}
