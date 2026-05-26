import java.util.Map;

/**
 * ReportGenerator.java
 * 
 * This class is responsible for printing a beautiful, professional, and structured
 * summary dashboard of the processed logs directly to the console.
 * 
 * --- BEGINNER CONCEPTS EXPLAINED ---
 * 1. ANSI ESCAPE CODES (Console Colors):
 *    Terminals support special sequences of characters called "ANSI Escape Codes".
 *    When the terminal sees a sequence like '\u001B[31m', it doesn't print that text;
 *    instead, it changes the text color to RED!
 *    We must remember to print the RESET code ('\u001B[0m') at the end of the text to 
 *    return the terminal's color back to default.
 * 
 * 2. STRUCTURED FORMATTING (String.format):
 *    Instead of trying to align columns manually using spaces or tabs (which will break 
 *    when counts change), we use 'System.out.printf' or 'String.format'.
 *    - '%-12s' means: print a string, left-aligned, taking up exactly 12 characters.
 *    - '%6d' means: print an integer, right-aligned, taking up exactly 6 characters.
 *    This ensures our table borders align perfectly regardless of count size!
 */
public class ReportGenerator {

    // ANSI Escape Color Codes
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    
    // Sleek, harmonized colors (standard ANSI)
    private static final String CYAN = "\u001B[36m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED = "\u001B[31m";
    private static final String PURPLE = "\u001B[35m";

    /**
     * Formats and prints the final log aggregation dashboard to the console.
     * 
     * @param statistics The shared LogStatistics object containing the final counts.
     */
    public static void printSummary(LogStatistics statistics) {
        // Retrieve the counts snapshot
        Map<String, Integer> counts = statistics.getAllCounts();
        
        int infoCount = counts.getOrDefault("INFO", 0);
        int warningCount = counts.getOrDefault("WARNING", 0);
        int errorCount = counts.getOrDefault("ERROR", 0);
        int totalLogs = infoCount + warningCount + errorCount;

        // Print a premium console dashboard
        System.out.println("\n" + BOLD + CYAN + "=================================================" + RESET);
        System.out.println(BOLD + CYAN + "          THREADPULSE ANALYSIS REPORT            " + RESET);
        System.out.println(BOLD + CYAN + "=================================================" + RESET);
        
        // Print table header
        System.out.printf(BOLD + "  %-15s | %12s | %10s\n" + RESET, "LOG LEVEL", "OCCURRENCES", "PERCENTAGE");
        System.out.println("  -----------------------------------------------");

        // Print row for INFO
        double infoPercent = totalLogs > 0 ? (infoCount * 100.0 / totalLogs) : 0.0;
        System.out.printf("  " + GREEN + "%-15s" + RESET + " | " + BOLD + "%12d" + RESET + " | %8.1f%%\n", 
            "INFO", infoCount, infoPercent);

        // Print row for WARNING
        double warningPercent = totalLogs > 0 ? (warningCount * 100.0 / totalLogs) : 0.0;
        System.out.printf("  " + YELLOW + "%-15s" + RESET + " | " + BOLD + "%12d" + RESET + " | %8.1f%%\n", 
            "WARNING", warningCount, warningPercent);

        // Print row for ERROR
        double errorPercent = totalLogs > 0 ? (errorCount * 100.0 / totalLogs) : 0.0;
        System.out.printf("  " + RED + "%-15s" + RESET + " | " + BOLD + "%12d" + RESET + " | %8.1f%%\n", 
            "ERROR", errorCount, errorPercent);

        System.out.println("  -----------------------------------------------");
        
        // Print aggregate totals
        System.out.printf(BOLD + PURPLE + "  %-15s | %12d | %8.1f%%\n" + RESET, 
            "TOTAL LOGS", totalLogs, 100.0);
            
        System.out.println(BOLD + CYAN + "=================================================" + RESET);
        
        // Quick visual health assessment based on error count
        System.out.print(BOLD + "  System Health Status: " + RESET);
        if (errorCount == 0 && warningCount == 0) {
            System.out.println(GREEN + BOLD + "EXCELLENT" + RESET + " (0 errors, 0 warnings)");
        } else if (errorCount == 0) {
            System.out.println(YELLOW + BOLD + "STABLE WITH WARNINGS" + RESET + " (0 errors, " + warningCount + " warning(s))");
        } else if (errorCount < 3) {
            System.out.println(YELLOW + BOLD + "DEGRADED" + RESET + " (" + errorCount + " error(s) detected, investigation advised)");
        } else {
            System.out.println(RED + BOLD + "CRITICAL" + RESET + " (" + errorCount + " errors detected, immediate action required!)");
        }
        System.out.println(BOLD + CYAN + "=================================================\n" + RESET);
    }
}
