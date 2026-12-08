package Problems.Logger;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public abstract class LogHandler {
    protected final List<LogAppender> observer;

    public LogHandler() {
        this.observer = new CopyOnWriteArrayList<>();
    }
    
    public void addAppender(LogAppender la) {
        this.observer.add(la);
    }

    public void removeAppender(LogAppender la) {
        this.observer.remove(la);
    }

    public abstract void handle(String msg);
}
