import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Main.java
 * 
 * This is the entry point for the ThreadPulse Concurrent Log Analyzer.
 * It performs the following tasks:
 *  1. Creates a sample 'logs' directory and populates it with dummy log files if empty.
 *  2. Initializes the LogStatistics tracker which will gather shared results.
 *  3. Creates an ExecutorService with a fixed thread pool to process files in parallel.
 *  4. Dispatches a LogProcessor task for each log file discovered in the directory.
 *  5. Shuts down the thread pool and waits for execution to complete.
 *  6. Invokes the ReportGenerator to display beautiful console summary statistics.
 * 
 * Designed for beginners to grasp Java multithreading and system concepts.
 */
public class Main {

    private static final String LOGS_DIR_PATH = "logs";
    private static final int THREAD_POOL_SIZE = 3;

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("     ThreadPulse: Concurrent Log Processing      ");
        System.out.println("=================================================");

        // Step 1: Ensure logs directory exists and contains sample files
        File logsDirectory = new File(LOGS_DIR_PATH);
        setupSampleLogs(logsDirectory);

        // Step 2: Discover all .log files inside the directory
        File[] logFiles = logsDirectory.listFiles((dir, name) -> name.toLowerCase().endsWith(".log"));

        if (logFiles == null || logFiles.length == 0) {
            System.err.println("Error: No .log files found to process in directory: " + logsDirectory.getAbsolutePath());
            return;
        }

        System.out.println("Found " + logFiles.length + " log file(s) in '" + LOGS_DIR_PATH + "/' folder.");
        System.out.println("Initializing thread pool with " + THREAD_POOL_SIZE + " worker thread(s)...");

        // Step 3: Initialize the shared thread-safe statistics object
        LogStatistics statistics = new LogStatistics();

        // Step 4: Create the ExecutorService thread pool
        // An ExecutorService manages a pool of worker threads, automatically allocating tasks to them.
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_POOL_SIZE);

        long startTime = System.currentTimeMillis();

        // Step 5: Submit a LogProcessor task for each log file
        for (File file : logFiles) {
            System.out.println("Submitting task to process file: " + file.getName());
            Runnable workerTask = new LogProcessor(file, statistics);
            executor.submit(workerTask);
        }

        // Step 6: Gracefully shut down the ExecutorService
        // shutdown() stops accepting new tasks and allows existing tasks in the pool to finish.
        executor.shutdown();

        try {
            // awaitTermination blocks the main thread until all tasks complete or the timeout expires.
            System.out.println("Waiting for all background processing threads to finish...");
            boolean finished = executor.awaitTermination(60, TimeUnit.SECONDS);

            if (!finished) {
                System.err.println("Warning: Thread pool timed out before all log files were processed.");
            } else {
                long duration = System.currentTimeMillis() - startTime;
                System.out.println("All threads finished. Processing completed in " + duration + " ms.");
            }
        } catch (InterruptedException e) {
            System.err.println("Main thread was interrupted while waiting for execution: " + e.getMessage());
            Thread.currentThread().interrupt(); // Restore interrupted status
        }

        // Step 7: Print final execution summary dashboard
        System.out.println("\nGenerating Summary Report...");
        ReportGenerator.printSummary(statistics);
    }

    /**
     * Helper method to set up sample log files so the project works immediately out of the box.
     */
    private static void setupSampleLogs(File logsDir) {
        if (!logsDir.exists()) {
            System.out.println("Creating directory '" + logsDir.getName() + "' for sample log files...");
            logsDir.mkdirs();
        }

        // Create sample logs if directory is empty
        File[] files = logsDir.listFiles();
        if (files == null || files.length == 0) {
            System.out.println("No logs detected. Creating 3 sample log files for demonstration...");
            createSampleLogFile(new File(logsDir, "server1.log"), 
                "INFO: Server Started\n" +
                "WARNING: Memory Usage High\n" +
                "INFO: Active connections: 45\n" +
                "ERROR: Database Timeout on query SELECT * FROM users\n" +
                "INFO: Cache Warmup Completed\n"
            );
            createSampleLogFile(new File(logsDir, "server2.log"), 
                "INFO: Connection Established\n" +
                "ERROR: Network Port 8080 Closed\n" +
                "WARNING: Disk Space Low (less than 5% left)\n" +
                "INFO: Attempting reconnection...\n" +
                "ERROR: Connection Failed\n"
            );
            createSampleLogFile(new File(logsDir, "server3.log"), 
                "INFO: Batch Process Completed\n" +
                "INFO: User Authenticated: deivanai\n" +
                "WARNING: Slow Query Detected (took 2.4s)\n" +
                "INFO: Cache Cleared\n"
            );
        }
    }

    private static void createSampleLogFile(File file, String content) {
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(content);
            System.out.println(" -> Created file: " + file.getPath());
        } catch (IOException e) {
            System.err.println("Could not create sample file " + file.getName() + ": " + e.getMessage());
        }
    }
}
