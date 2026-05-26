import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * LogProcessor.java
 * 
 * This class implements the 'Runnable' interface, which allows it to be executed
 * concurrently as a separate task inside a thread pool.
 * It is responsible for processing a single log file.
 * 
 * --- BEGINNER CONCEPTS EXPLAINED ---
 * 1. THE Runnable INTERFACE:
 *    To run code in a separate thread in Java, we define a class that implements the 
 *    'Runnable' interface and override its single 'run()' method.
 *    The 'run()' method acts like the "main" method for that specific thread.
 * 
 * 2. CONCURRENT EXECUTION:
 *    When the ExecutorService starts this task, it assigns it to one of its active worker 
 *    threads (e.g., "pool-1-thread-2"). The thread executes the 'run()' method.
 *    Because multiple LogProcessor tasks are submitted, different worker threads will run 
 *    their respective 'run()' methods in parallel on separate CPU cores!
 * 
 * 3. TRACKING THREAD EXECUTION:
 *    We use 'Thread.currentThread().getName()' to find out exactly which background thread 
 *    is processing which file. This is crucial for verifying that multithreading is working!
 */
public class LogProcessor implements Runnable {

    private final File logFile;
    private final LogStatistics statistics;
    private final LogFileReader fileReader;

    /**
     * Constructor for the LogProcessor.
     * 
     * @param logFile The file to read and analyze
     * @param statistics The shared statistics object where we accumulate counts
     */
    public LogProcessor(File logFile, LogStatistics statistics) {
        this.logFile = logFile;
        this.statistics = statistics;
        // Each processor gets its own file reader helper instance
        this.fileReader = new LogFileReader();
    }

    @Override
    public void run() {
        // Fetch the name of the thread currently executing this task
        String threadName = Thread.currentThread().getName();
        
        System.out.println(">>> [" + threadName + "] Started processing file: " + logFile.getName());

        int processedLines = 0;
        int errorCount = 0;
        int warningCount = 0;
        int infoCount = 0;

        try {
            // Step 1: Read all lines from the log file using our LogFileReader helper
            List<String> lines = fileReader.readLines(logFile);

            // Step 2: Iterate through each line and parse the log level
            for (String line : lines) {
                processedLines++;
                
                // Trim leading/trailing spaces for safety
                String trimmedLine = line.trim();

                // Step 3: Classify log types based on their prefix
                if (trimmedLine.startsWith("INFO:")) {
                    statistics.incrementCount("INFO");
                    infoCount++;
                } else if (trimmedLine.startsWith("WARNING:")) {
                    statistics.incrementCount("WARNING");
                    warningCount++;
                } else if (trimmedLine.startsWith("ERROR:")) {
                    statistics.incrementCount("ERROR");
                    errorCount++;
                }
            }

            // Step 4: Output completion status showing thread execution details
            System.out.println("<<< [" + threadName + "] Finished file: " + logFile.getName() 
                + " (" + processedLines + " lines parsed) "
                + " -> Local Counts: [INFO: " + infoCount 
                + ", WARNING: " + warningCount 
                + ", ERROR: " + errorCount + "]");

        } catch (IOException e) {
            System.err.println("!!! [" + threadName + "] Error reading file " + logFile.getName() 
                + ": " + e.getMessage());
        }
    }
}
