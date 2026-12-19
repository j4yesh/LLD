package Problems.PubSubSystem.Interface;

public interface ISubscriber {
    public void onMessage(Message message);
    public void setOffset(Topic p,int offset);
    public String getUserId();
}
