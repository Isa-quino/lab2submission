import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LogManager {
    private static LogManager instance = null;
    private List<String> logs = new ArrayList<>();

    private LogManager() { }

    public static synchronized LogManager getInstance() {
        if (instance == null) instance = new LogManager();
        return instance;
    }

    public synchronized void add(String s) {
        logs.add(s);
    }

    public synchronized void saveToFile(String filename) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            for (String l : logs) {
                bw.write(l);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving logs: " + e.getMessage());
        }
    }
}
