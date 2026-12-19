package Problems.PubSubSystem.Interface;

import Problems.PubSubSystem.Entities.Message;
import Problems.PubSubSystem.Services.Topic;

public interface ISubscriber {
    public void onMessage(Message message);
    public void setOffset(Topic p,int offset);
    public String getUserId();
    public void subscribe(String t);
}
