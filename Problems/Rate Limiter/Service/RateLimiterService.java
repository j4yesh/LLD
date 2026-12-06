
class RateLimiterService{
    HashMap<UserTier, RateLimiter> rateLimiterMap = new HashMap<>();

    RateLimiterService(){
        rateLimiterMap.put(UserTier.FREE, new RateLimiter(5, 1));
        rateLimiterMap.put(UserTier.PREMIUM, new RateLimiter(10, 1));
    }

    boolean Serve(User user){
        RateLimiter rateLimiter = rateLimiterMap.get(user.getUserTier());
        return rateLimiter.Serve();
    }
}