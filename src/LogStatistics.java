import java.util.HashMap;
import java.util.Map;

/**
 * LogStatistics.java
 * 
 * This class stores the aggregate counts of each log type (INFO, WARNING, ERROR)
 * across all processed files.
 * 
 * --- BEGINNER CONCEPTS EXPLAINED ---
 * 1. MULTITHREADING & SHARED STATE:
 *    Multiple thread workers (LogProcessors) will read files concurrently. When they detect 
 *    a log level, they must update this central LogStatistics object. 
 *    If two threads try to update the same counter at the exact same fraction of a millisecond, 
 *    they could overwrite each other's changes. This is called a "RACE CONDITION".
 * 
 * 2. SYNCHRONIZATION:
 *    By adding the 'synchronized' keyword to our methods, we create a "lock".
 *    Only ONE thread can enter any synchronized method on this object at a time.
 *    If Thread-A is incrementing a count, Thread-B must wait outside in a queue until 
 *    Thread-A is finished. This guarantees that our counts are 100% accurate!
 */
public class LogStatistics {

    // HashMap to store the counts. Key: "INFO", "WARNING", or "ERROR". Value: total count.
    private final Map<String, Integer> logCounts;

    public LogStatistics() {
        this.logCounts = new HashMap<>();
        // Pre-populate the map with 0 counts for our standard levels
        // so that getCount() never returns null for expected log types.
        logCounts.put("INFO", 0);
        logCounts.put("WARNING", 0);
        logCounts.put("ERROR", 0);
    }

    /**
     * Increments the count for a specific log type in a thread-safe manner.
     * The 'synchronized' keyword ensures that only one thread can execute this method at a time.
     * 
     * @param logType The log level to increment (e.g., "INFO", "WARNING", "ERROR")
     */
    public synchronized void incrementCount(String logType) {
        // Normalize input to uppercase (e.g., "error" -> "ERROR") to avoid key mismatch
        String normalizedType = logType.toUpperCase().trim();
        
        // Retrieve current count, defaulting to 0 if it's an unrecognized log type
        int currentCount = logCounts.getOrDefault(normalizedType, 0);
        
        // Save the updated count back to the HashMap
        logCounts.put(normalizedType, currentCount + 1);
    }

    /**
     * Thread-safely retrieves the count of a specific log type.
     * 
     * @param logType The log level to check
     * @return The current total count
     */
    public synchronized int getCount(String logType) {
        String normalizedType = logType.toUpperCase().trim();
        return logCounts.getOrDefault(normalizedType, 0);
    }

    /**
     * Returns a copy of all log counts.
     * 
     * --- BEGINNER CONCEPTS EXPLAINED: DEFENSIVE COPYING ---
     * Returning the original 'logCounts' HashMap reference directly is dangerous. 
     * If the main thread starts reading the map while other worker threads are still writing to it, 
     * it will crash with a 'ConcurrentModificationException'.
     * By creating and returning a NEW HashMap filled with the current values, we provide a 
     * safe "snapshot" for reporting.
     * 
     * @return A snapshot of the log counts Map
     */
    public synchronized Map<String, Integer> getAllCounts() {
        return new HashMap<>(this.logCounts);
    }
}
