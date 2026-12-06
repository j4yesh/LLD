
package Model;

public class RateLimitConfig{
    final int maxRequest;
    final int timeWindow;
    public RateLimitConfig(int maxRequest, int timeWindow){
        this.maxRequest = maxRequest;
        this.timeWindow = timeWindow;
    }
    public int getMaxRequests(){
        return maxRequest;
    }
    public int getWindowInSeconds(){
        return timeWindow;
    }
}