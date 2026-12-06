package Abstract;

import Model.RateLimitConfig;
import Model.User;

public abstract class RateLimiter{
    RateLimitConfig rateLimitConfig;
    public abstract boolean Serve(User user);
}
