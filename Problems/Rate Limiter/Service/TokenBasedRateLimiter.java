
package Service;

import Abstract.RateLimiter;
import Model.RateLimitConfig;
import Model.User;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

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
        double refillRate = (double) rateLimitConfig.getWindowInSeconds() / rateLimitConfig.getMaxRequests();
        boolean[] result = {false};

        userReqCountMap.compute(userId, (key, existingToken) -> {
            long lastRefillTime = userReqTimeMap.getOrDefault(userId, currentTime);
            long timeElapsed = Math.max(0, currentTime - lastRefillTime);
            long newlyAddedToken = (long) (timeElapsed / refillRate);

            int currentToken = (existingToken == null) ? rateLimitConfig.getMaxRequests() : existingToken;
            int updatedTokens = (int) Math.min(rateLimitConfig.getMaxRequests(), currentToken + newlyAddedToken);

            if (existingToken == null || updatedTokens == rateLimitConfig.getMaxRequests()) {
                userReqTimeMap.put(userId, currentTime);
            } else if (newlyAddedToken > 0) {
                // Advance only by the time spent generating tokens (preserves leftover seconds)
                long newRefillTime = lastRefillTime + (long) (newlyAddedToken * refillRate);
                userReqTimeMap.put(userId, newRefillTime);
            }

            if (updatedTokens > 0) {
                result[0] = true;
                return updatedTokens - 1;
            } else {
                result[0] = false;
                return updatedTokens;
            }
        });

        System.out.println(" USER : " + userId + " Req Time " + currentTime + " Status " + result[0]);
        return result[0];
        
    }
}