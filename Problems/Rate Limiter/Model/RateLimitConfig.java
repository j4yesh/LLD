
class RateLimitConfig{
    final int maxRequest;
    final int timeWindow;
    RateLimitConfig(int maxRequest, int timeWindow){
        this.maxRequest = maxRequest;
        this.timeWindow = timeWindow;
    }
    public int getMaxRequest(){
        return maxRequest;
    }
    public int getTimeWindow(){
        return timeWindow;
    }
}