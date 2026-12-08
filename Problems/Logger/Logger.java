package Problems.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Logger {
    private static Logger instance;
    private final Map<Level, LogHandler> logHandlerMap;

    private Logger() {
        this.logHandlerMap = new HashMap<>();
        this.logHandlerMap.put(Level.INFO, new InfoLogHandler());
        this.logHandlerMap.put(Level.WARN, new WarnLogHandler());
        this.logHandlerMap.put(Level.ERROR, new ErrorLogHandler());
    }

    public static synchronized Logger getInstance(){
        if(instance == null){
            instance = new Logger();
        }
        return instance;
    }

    public void addAppender(Level level, LogAppender appender) {
        LogHandler handler = this.logHandlerMap.get(Objects.requireNonNull(level, "level"));
        if (handler == null) {
            throw new IllegalArgumentException("No handler configured for level " + level);
        }
        handler.addAppender(Objects.requireNonNull(appender, "appender"));
    }

    public void warn(String msg){
        this.logHandlerMap.get(Level.WARN).handle(msg);
    }

    public void error(String msg){
        this.logHandlerMap.get(Level.ERROR).handle(msg);
    }
    public void info(String msg){
        this.logHandlerMap.get(Level.INFO).handle(msg);
    }


    
}
