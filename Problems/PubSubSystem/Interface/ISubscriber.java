package Problems.PubSubSystem.Interface;

import Problems.PubSubSystem.Entities.Message;

public interface ISubscriber {
    public void onMessage(Message message);
    public void setOffset(ITopic p,int offset);
    public String getUserId();
    public void subscribe(String t);
}
