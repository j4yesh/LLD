
package Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

import Abstract.RateLimiter;
import Model.RateLimitConfig;
import Model.User;

public class TokenBasedRateLimiter extends RateLimiter{
    private final RateLimitConfig rateLimitConfig;
    private final Map<String, Integer> userReqCountMap = new ConcurrentHashMap<>();
    private final Map<String, Long> userReqTimeMap = new ConcurrentHashMap<>();

    public TokenBasedRateLimiter(RateLimitConfig rateLimitConfig){
        this.rateLimitConfig = rateLimitConfig; 
    }

    @Override
    public boolean Serve(User user) {
        long currentTime = System.currentTimeMillis() / 1000;
        String userId = user.getUserId();
        // time window / req
        double refillRate = (double) rateLimitConfig.getWindowInSeconds() / rateLimitConfig.getMaxRequests();

        boolean[] result = {false};


        userReqCountMap.compute(userId,(key,existingToken)->{
                long lastReqTime = userReqTimeMap.getOrDefault(userId, currentTime);
                long timeElapsed = currentTime - lastReqTime;
                long newlyAddedToken = (long) (timeElapsed / refillRate);
                int currentToken = existingToken==null?rateLimitConfig.getMaxRequests():existingToken; 
                int tokensToAdd = (int) Math.min(rateLimitConfig.getMaxRequests(),currentToken+ newlyAddedToken);
                
                if(newlyAddedToken > 0 || userReqTimeMap.containsKey(userId)==false){
                    userReqTimeMap.put(userId, currentTime);
                }

                if (tokensToAdd > 0) {
                    result[0] = true;
                    return tokensToAdd-1;
                } else {
                    result[0] = false;
                    return tokensToAdd;
                }
        });

        System.out.println(" USER : "+userId+" Req Time "+currentTime+" Status "+result[0]);        
        return result[0];
        
    }
}