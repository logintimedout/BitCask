import java.io.IOException;
import java.nio.file.*;
import java.util.Random;


public class Main {
    public static void main(String[] args) throws IOException {
        int leftLimit = 97;
        int rightLimit = 122;
        int length = 10;
        Random random = new Random();

        String result = random.ints(leftLimit, rightLimit + 1)
                .limit(length)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                .toString();

        Path dataFile = Paths.get("output.db");
        DataFile.setDataFile(dataFile);

        //Initialize Keydir
        KeyDir.loadMap();

        Record testRecord = new Record(result, "world", true, Files.size(dataFile));
        KeyDir.put(testRecord.getKey(), testRecord);
        KeyDir.delete("estfdnoalt");
        System.out.println("Key: " + KeyDir.get("untprteqsp").getKey() + " Value: " + KeyDir.get("untprteqsp").getValue());
    }
}