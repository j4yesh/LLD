package Service;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import Abstract.RateLimiter;
import Model.RateLimitConfig;
import Model.User;

public class FixedWindowLimiter extends RateLimiter{
    RateLimitConfig rateLimitConfig; 
    Map<String, Integer> reqCount = new ConcurrentHashMap<>();
    Map<String, Long> lastReq = new ConcurrentHashMap<>();


    FixedWindowLimiter(RateLimitConfig rateLimitConfig) {
        this.rateLimitConfig = rateLimitConfig;
    }

    @Override 
    public boolean Serve(User user){
        String userId = user.getUserId();
        long currentTime = System.currentTimeMillis()/1000;
        AtomicBoolean result = new AtomicBoolean(false);

        reqCount.compute(userId,(key, curReqCnt)->{
            int curCnt = curReqCnt==null?0:curReqCnt;
            Long  lastTimeReq = lastReq.getOrDefault(userId, null);
            if(rateLimitConfig.getMaxRequests()==0){
                result.set(false);
                return 0;
            }
            if(lastTimeReq == null){
                lastReq.put(userId, currentTime);
                result.set(true);
                return 1;
            }else{
                long timeElapsed = currentTime-lastTimeReq;
                
                if(timeElapsed < rateLimitConfig.getWindowInSeconds() && 
                    curCnt >= rateLimitConfig.getMaxRequests()){
                    result.set(false);
                    return curCnt;
                }
                if(timeElapsed < rateLimitConfig.getWindowInSeconds() && 
                    curCnt < rateLimitConfig.getMaxRequests()){
                    result.set(true);
                    return curCnt+1;
                }
                // if(timeElapsed > rateLimitConfig.getWindowInSeconds()){
                    lastReq.put(userId, currentTime);
                    result.set(true);
                    return 1;
                // }
            }
        });
        System.out.println(" USER : "+userId+" Req Time "+currentTime+" Status "+result.get());        

        return result.get();
    }
}
