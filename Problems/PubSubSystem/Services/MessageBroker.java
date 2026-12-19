package Problems.PubSubSystem.Services;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Flow.Publisher;
import java.util.concurrent.Flow.Subscriber;

public class MessageBroker {
    private Map<String,Topics> topics;
    private static volatile MessageBroker instance;
    private ExecutorService es;

    public static MessageBroker getInstance(){
        if(instance == null){
            synchronized (MessageBroker.class) {
                if(instance == null){
                    instance = new MessageBroker();
                }
            }
        }
        return instance;
    }

    public void createTopic(Topic t){

    }
    public void publish(Publisher p,Topic t){

    }
    public void subscribe(Subscriber s,String topic){

    }
    public void unsubscribe(Subscriber s,String topic){

    }
    public void setOffset(Subscriber s, int offset){

    }
    void shutDown()

}
