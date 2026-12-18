package net.logintimedout;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class DataFile {
    private static Path dataFile;


    public static Path getDataFile() {
        return dataFile;
    }

    public static void setDataFile(Path datafile) throws IOException {
        if (Files.notExists(datafile)) {
            Files.createFile(datafile);
            ConsoleUI.printSuccess("Storage", "Created data file " + ConsoleUI.stringVal(datafile.toString()));
        }

        dataFile = datafile;
    }

    //Manual Read
    //Unused (For Now)
    public static Record readRecord() {
        try (DataInputStream in = new DataInputStream(
                Files.newInputStream(dataFile)
        )) {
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


            return new Record(key, value, isActive, offset);
        } catch (RuntimeException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    //Manual Write Does not Append to Map
    public static void writeRecord(Record record) {
        try (DataOutputStream out = new DataOutputStream(
                Files.newOutputStream(DataFile.getDataFile(),
                        StandardOpenOption.CREATE,
                        StandardOpenOption.WRITE,
                        StandardOpenOption.APPEND)
        )) {
            byte[] key = record.getKey().getBytes(StandardCharsets.UTF_8);
            byte[] value = record.getValue().getBytes(StandardCharsets.UTF_8);
            long offset = record.getOffset();

            out.writeInt(key.length);
            out.write(key);

            out.writeInt(value.length);
            out.write(value);

            out.writeBoolean(record.getIsActive());
            out.writeLong(offset);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static long getFileSize() throws IOException {
        return Files.size(DataFile.getDataFile());
    }


}
