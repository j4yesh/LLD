package Problems.Logger;

public class ErrorLogHandler extends LogHandler {
    @Override
    public void handle(String msg) {
        for (LogAppender la : super.observer) {
            la.append(msg);
        }
    }
}
