import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class DataFile {
    private static Path dataFile;


    public static Path getDataFile() {
        return dataFile;
    }

    public static void setDataFile(Path datafile) throws IOException {
        if (Files.notExists(datafile)) {
            Files.createFile(datafile);
            System.out.println("Created data file");
        }

        dataFile = datafile;
    }

    //Move all DiskFile operations to this class If I have enough :)

}
