package Problems.PubSubSystem.Entities;

public class Message {
    private String publisher;
    private String topic;
    private String message;
    // get need getter and setter

    public Message(String publisher,String topic,String message){
        this.publisher = publisher;
        this.topic = topic;
        this.message = message;
    }

    @Override
    public String toString(){
        return new String("Publisher : "+this.publisher+" Topic: "+ this.topic+" Message : "+this.message);
    }

    public String getPublisher() {
        return publisher;
    }

    public String getTopic() {
        return topic;
    }

    public String getMessage() {
        return message;
    }
}
