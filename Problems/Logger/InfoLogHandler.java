package Problems.Logger;

public class InfoLogHandler extends LogHandler {
    
    @Override
    public void handle(String msg){
        for(LogAppender la : super.observer){
            la.append(msg);
        }
    }
}
