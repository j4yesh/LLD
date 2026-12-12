package Service;

import Abstract.RateLimiter;
import Model.RateLimitConfig;
import Model.User;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SlidingWindowRateCount extends RateLimiter{
    RateLimitConfig rateLimitConfig;


    private static class WindowCounter {
        long currWindowStart;
        int currCount;
        int prevCount;

        WindowCounter(long currWindowStartMs, int currCount, int prevCount) {
            this.currWindowStart = currWindowStartMs;
            this.currCount = currCount;
            this.prevCount = prevCount;
        }
    }

    Map<String,WindowCounter> userCount =new ConcurrentHashMap<>();

    public SlidingWindowRateCount(RateLimitConfig rateLimitConfig) {
        this.rateLimitConfig = rateLimitConfig;
    }

    @Override 
    public boolean Serve(User user){
        // it assumes the previous windows request arrived at even rate
        String userId = user.getUserId();
        long currentTime = System.currentTimeMillis()/1000;
        boolean [] result = new boolean[]{false};

        long curStart = currentTime - (currentTime%rateLimitConfig.getWindowInSeconds());

        userCount.compute(userId,(key,value)->{
            // new user aspect
            if(value == null){
                result[0]=true;
                return new WindowCounter(curStart, 1, 0);
            }
            WindowCounter curWindow = userCount.getOrDefault(userId, new WindowCounter(currentTime, 0, 0));

            long timeElapsed = curStart - curWindow.currWindowStart;
            int prevCount = curWindow.prevCount;
            int currCount = curWindow.currCount;
            if(timeElapsed == rateLimitConfig.getWindowInSeconds()){
                prevCount = currCount;
                currCount = 0;
                curWindow.currWindowStart=curStart;
            }else if(timeElapsed > rateLimitConfig.getWindowInSeconds()){
                prevCount = 0;
                currCount=0;
                curWindow.currWindowStart=curStart;
            }
            long leftPick = currentTime - rateLimitConfig.getWindowInSeconds();
            double lastFraction = (double)(curWindow.currWindowStart - leftPick)/rateLimitConfig.getWindowInSeconds();
            double estCount = lastFraction * prevCount;
            if((currCount + estCount + 1) <= rateLimitConfig.getMaxRequests()){
                result[0]=true;
                return new WindowCounter(curWindow.currWindowStart, currCount+1, prevCount);
            }else{
                result[0]=false;
                return new WindowCounter(curWindow.currWindowStart, currCount, prevCount);
            }
        });
        
        System.out.println(" USER : "+userId+" Req Time "+currentTime+" Status "+result[0]);        

        return result[0];
    }
}
