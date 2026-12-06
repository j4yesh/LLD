package Service;

import Abstract.RateLimiter;
import Model.RateLimitConfig;
import Model.User;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class SlidingWindowRateLimiter extends RateLimiter{
    RateLimitConfig rateLimitConfig;
    Map<String,Queue<Integer>> userQueue = new ConcurrentHashMap<>(); 

    public SlidingWindowRateLimiter(RateLimitConfig rateLimitConfig) {
        this.rateLimitConfig = rateLimitConfig;

    }

    @Override 
    public boolean Serve(User user){
        // Sliding Window
        // track the last req
        // we have timeframe
        // single map of userid and queue
        long currentTime = System.currentTimeMillis()/1000;
        String userId = user.getUserId();
        // get compute set as a single automic operation
        AtomicBoolean result = new AtomicBoolean(false);
        userQueue.compute(userId,(key,curQue)->{
            Queue<Integer> curQ = curQue == null ? new LinkedList<>() : curQue;
            if(curQ.isEmpty()){
                curQ.add((int)currentTime);
                result.set(true);
                return curQ;
            }else{
                int leftMostTime = curQ.peek();

                while(!curQ.isEmpty() && 
                (currentTime-curQ.peek())>rateLimitConfig.getWindowInSeconds()){
                    curQ.poll();
                }   

                if(curQ.size()==rateLimitConfig.getMaxRequests()){
                    result.set(false);
                    return curQ;
                }else{
                    curQ.add((int)currentTime);
                    result.set(true);
                    return curQ;
                }
            }
        });

        System.out.println(" USER : "+userId+" Req Time "+currentTime+" Status "+result.get());        

        return result.get();
    }
}
