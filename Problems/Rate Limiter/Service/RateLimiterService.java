
package Service;

import java.util.HashMap;
import Abstract.RateLimiter;
import Enum.UserTier;
import Model.RateLimitConfig;
import Model.User;

public class RateLimiterService{
    HashMap<UserTier, RateLimiter> rateLimiterMap = new HashMap<>();

    public RateLimiterService(){


        rateLimiterMap.put(UserTier.FREE, new TokenBasedRateLimiter(new RateLimitConfig(5,60)));
        rateLimiterMap.put(UserTier.PREMIUM, new SlidingWindowRateLimiter(new RateLimitConfig(10,60)));
    }

    public boolean Serve(User user){
        RateLimiter rateLimiter = rateLimiterMap.get(user.getUserTier());
        return rateLimiter.Serve(user);
    }
}