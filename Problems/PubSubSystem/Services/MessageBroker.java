package Problems.PubSubSystem.Services;

import Problems.PubSubSystem.Entities.Message;
import Problems.PubSubSystem.Implementation.EventDrivenTopic;
import Problems.PubSubSystem.Interface.IPublisher;
import Problems.PubSubSystem.Interface.ISubscriber;
import Problems.PubSubSystem.Interface.ITopic;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MessageBroker {
    private Map<String,ITopic> topics;
    private static volatile MessageBroker instance;
    private ExecutorService es;

    private MessageBroker() {
        topics = new ConcurrentHashMap<>();
        es = Executors.newCachedThreadPool();
    }


    public static MessageBroker getInstance(){
        if(instance == null){
            synchronized (MessageBroker.class) {
                if(instance == null){
                    instance = new MessageBroker();
                }
            }
        }
        // double check makes it thread safe
        return instance;
    }

    public void createTopic(String topicName){
        topics.computeIfAbsent(topicName, (key)->{
            ITopic t = new EventDrivenTopic(topicName, es);
            return t;
        });
    }

    public void publish(IPublisher p,Message m){
        createTopic(m.getTopic());
        ITopic t = topics.get(m.getTopic());
        t.Publish(m);
    }

    public void subscribe(ISubscriber s,String topic){
                createTopic(topic);
        ITopic t = topics.get(topic);
        t.addSubscriber(s);
}

    public void unsubscribe(ISubscriber s,String topic){
        
        ITopic t = topics.get(topic);
        t.removeSubscriber(s);
    }

    public void setOffset(ISubscriber s, String topicName, int offset){
        ITopic t = topics.get(topicName);
        t.setOffset(s, offset);
    }

    void shutDown(){
        es.shutdownNow();
    }

}
