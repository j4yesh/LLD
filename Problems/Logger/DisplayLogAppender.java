package Problems.Logger;

public class DisplayLogAppender implements LogAppender {
    
    @Override
    public void append(String msg){
        synchronized (this) {
            System.out.println(System.currentTimeMillis() + " "+msg);
        }
    }

}
