package Problems.PubSubSystem.Implementation;

import Problems.PubSubSystem.Entities.Message;
import Problems.PubSubSystem.Interface.IPublisher;
import Problems.PubSubSystem.Services.MessageBroker;

public class SimplePublisher implements IPublisher {
    String userId;

    public SimplePublisher(String userId) {
        this.userId = userId;
    }
    
    public String getUserId() {
        return userId;
    }

    public void publisher(Message message){
        MessageBroker mb = MessageBroker.getInstance();
        mb.publish(this, message);  
    }
}
