package Problems.PubSubSystem;

import Problems.PubSubSystem.Entities.Message;
import Problems.PubSubSystem.Implementation.SimplePublisher;
import Problems.PubSubSystem.Implementation.SimpleSubscriber;
import Problems.PubSubSystem.Interface.IPublisher;
import Problems.PubSubSystem.Interface.ISubscriber;

public class main {
    public static void main(String [] jayesh){
        IPublisher pub1 = new SimplePublisher("pub1");
        ISubscriber sub1 = new SimpleSubscriber("Sub1");
        pub1.publish(new Message(pub1, "MMA", " Khabib wins! "));
    }
}
