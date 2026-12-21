package Problems.PubSubSystem.Interface;

import Problems.PubSubSystem.Entities.Message;

public interface ITopic {
    void Publish(Message m);
    void deliver(ISubscriber sub);
    void addSubscriber(ISubscriber s);
    void setOffset(ISubscriber s, int offset1);
    void removeSubscriber(ISubscriber s); 
    String getName();
}
