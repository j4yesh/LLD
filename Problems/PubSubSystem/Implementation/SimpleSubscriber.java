package Problems.PubSubSystem.Implementation;

import Problems.PubSubSystem.Entities.Message;
import Problems.PubSubSystem.Interface.ISubscriber;
import Problems.PubSubSystem.Services.MessageBroker;

public class SimpleSubscriber implements ISubscriber{
    private String userId;
    public void onMessage(Message message){
        System.out.println(userId + " got the message \n "+message.toString());
    }
    public void setOffset(Topic p,int offset){
        MessageBroker mb = MessageBroker.getInstant();
        mb.setOffset(Subscriber s, offset);
    }
    public void getUserId(){
        return userId;
    }
}
