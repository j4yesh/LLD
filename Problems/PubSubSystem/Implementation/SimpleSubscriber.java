package Problems.PubSubSystem.Implementation;

import Problems.PubSubSystem.Entities.Message;
import Problems.PubSubSystem.Interface.ISubscriber;
import Problems.PubSubSystem.Interface.ITopic;
import Problems.PubSubSystem.Services.*;

public class SimpleSubscriber implements ISubscriber{
    private String userId;

    public SimpleSubscriber(String userId) {
        this.userId=userId;
    }

    
    public void onMessage(Message message){
        System.out.println(userId + " got the message \n "+message.toString());
    }
    public void setOffset(ITopic t, int offset){
        MessageBroker mb = MessageBroker.getInstance();
        mb.setOffset(this,t.getName(), offset);
    }

    @Override
    public String getUserId(){
        return userId;
    }

    public void subscribe(String t){
        MessageBroker mb = MessageBroker.getInstance();
        mb.subscribe(this, t);
    }
}
