package loganalyzer;

import java.time.LocalDateTime;

public final class LogEntry {
    private final LocalDateTime timestamp;
    private final String level;
    private final String logger;
    private final String message;

    public LogEntry(LocalDateTime timestamp, String level, String logger, String message) {
        this.timestamp = timestamp;
        this.level = level;
        this.logger = logger;
        this.message = message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getLevel() {
        return level;
    }

    public String getLogger() {
        return logger;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return timestamp + " [" + level + "] " + logger + " - " + message;
    }
}

