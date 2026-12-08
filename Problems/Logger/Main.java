package Problems.Logger;

import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) {
        Logger logger = Logger.getInstance();
        LogAppender displayAppender = new DisplayLogAppender();
        LogAppender jsonAppender = new JsonLogAppender(Paths.get("Problems", "Logger", "logs.jsonl"));
        logger.addAppender(Level.INFO, displayAppender);
        logger.addAppender(Level.INFO, jsonAppender);
        logger.addAppender(Level.ERROR, displayAppender);
        logger.addAppender(Level.ERROR, jsonAppender);
        logger.addAppender(Level.WARN, displayAppender);
        logger.info("Logger started");
        logger.warn("Warning message");
        logger.error("Error message");
    }
}
