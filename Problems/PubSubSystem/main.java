package Problems.PubSubSystem;

import Problems.PubSubSystem.Entities.Message;
import Problems.PubSubSystem.Implementation.SimplePublisher;
import Problems.PubSubSystem.Implementation.SimpleSubscriber;
import Problems.PubSubSystem.Interface.IPublisher;
import Problems.PubSubSystem.Interface.ISubscriber;
import java.util.Random;

public class main {
    public static void main(String [] jayesh){
        String publisherId = "pub1";
        IPublisher pub1 = new SimplePublisher(publisherId);
        
        ISubscriber sub1 = new SimpleSubscriber("Sub1");
        ISubscriber sub2 = new SimpleSubscriber("Sub2");
        sub1.subscribe("MMA");
        sub1.subscribe("Space");
        System.out.println(" start ");

        Random random = new Random();

        while (true) { 
               String message = random.nextInt()+" TEST ";
               pub1.publish(new Message(publisherId, "MMA", message));
               pub1.publish(new Message(publisherId, "Space", "Apollo" + message));
               try {
                   Thread.sleep(800);
               } catch (Exception e) {
               }
        }
    }
}
