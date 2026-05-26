import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * LogFileReader.java
 * 
 * This class is responsible for reading the contents of a log file line by line
 * and returning them as a list of strings.
 * 
 * --- BEGINNER CONCEPTS EXPLAINED ---
 * 1. LINE-BY-LINE STREAMING (BufferedReader):
 *    Log files can be extremely large. If we tried to read a 10GB file directly into memory 
 *    all at once, the program would crash with an OutOfMemoryError.
 *    By using a 'BufferedReader' coupled with a 'FileReader', Java reads the file in small chunks 
 *    into an internal memory buffer, allowing us to read and process it line-by-line efficiently.
 * 
 * 2. RESOURCE MANAGEMENT (Try-with-Resources):
 *    When you open a file in systems programming, the operating system gives your program a 
 *    "File Descriptor" (a handle). The OS has a limited number of these handles. 
 *    If we open files and forget to close them, we cause a "Resource Leak". Eventually, our 
 *    program won't be able to open any more files!
 *    In Java, standard practice is to use the "try-with-resources" block:
 *       try (BufferedReader reader = ...) { ... }
 *    This tells Java: "No matter what happens inside this block (even if an error occurs), 
 *    automatically close the 'reader' when we leave!"
 * 
 * 3. CHECKED EXCEPTIONS:
 *    File I/O operations can fail for external reasons: the file might be deleted, locked 
 *    by another process, or permissions might change. Java forces us to handle these by 
 *    throwing/catching 'IOException'.
 */
public class LogFileReader {

    /**
     * Reads all lines from a given file and returns them as a List of Strings.
     * 
     * @param file The File object representing the log file to read
     * @return A list containing all lines read from the file
     * @throws IOException If an input/output error occurs while opening or reading the file
     */
    public List<String> readLines(File file) throws IOException {
        List<String> lines = new ArrayList<>();

        // Try-with-resources block automatically closes BufferedReader and FileReader when done!
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            
            // Read line-by-line until the end of the file (reader.readLine() returns null)
            while ((line = reader.readLine()) != null) {
                // If a line is empty or just spaces, skip it
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
            }
        }

        return lines;
    }
}
