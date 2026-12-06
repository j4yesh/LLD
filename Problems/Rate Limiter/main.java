
import Enum.UserTier;
import Model.User;
import Service.RateLimiterService;

class main {
    public static void main(String[] args) {
        RateLimiterService rateLimiterService = new RateLimiterService();
        User user1 = new User("u1",UserTier.FREE);
        User user2 = new User("u2",UserTier.PREMIUM);
        for(int i=0;i<20;i++){
            // new Thread(()->{
            //     try {
            //         // rateLimiterService.Serve(user1);
            //     } catch (Throwable t) {
            //         t.printStackTrace();
            //     }
            // }).start();
            rateLimiterService.Serve(user2);

            // new Thread(()->{
            //     rateLimiterService.Serve(user2);
            // }).start();
        }
    }
}