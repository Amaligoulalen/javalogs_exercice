package loganalyzer;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class LogParser {

    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    public static LogEntry parseLogLine(String line) {
        if (line == null || line.length() < 50) {
            return null; 
        }

        try {
            
            String timestampStr = line.substring(0, 23);
            LocalDateTime timestamp = LocalDateTime.parse(timestampStr, dtf);

            
            int startLevel = line.indexOf('[', 24);
            int endLevel = line.indexOf(']', startLevel);
            if (startLevel == -1 || endLevel == -1) return null;
            String level = line.substring(startLevel + 1, endLevel).trim();

            
            int loggerEnd = line.indexOf(" - ", endLevel);
            if (loggerEnd == -1) return null;
            String logger = line.substring(endLevel + 2, loggerEnd).trim();

            
            String message = line.substring(loggerEnd + 3).trim();

            
            return new LogEntry(timestamp, level, logger, message);

        } catch (DateTimeParseException | IndexOutOfBoundsException e) {
            return null; 
        }
    }
}

