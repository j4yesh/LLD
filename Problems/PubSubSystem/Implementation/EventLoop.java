package Problems.PubSubSystem.Services;

import Problems.PubSubSystem.Entities.*;
import Problems.PubSubSystem.Interface.*;
import java.util.ArrayList;
import java.util.List;
import  java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;

public class EventLoop implements ITopic{
  private List<ISubscriber> topicSub;
  private List<Message> messages;
  private Map<String,Integer> offset;
  private ExecutorService es;
  private String name;


  public EventLoop(String name,ExecutorService es){
    this.name=name;
    this.es = es;
    this.messages = new ArrayList<>();
    this.offset = new ConcurrentHashMap<>();
    this.topicSub=new CopyOnWriteArrayList<>();
    this.run();
  }

  public synchronized void Publish(Message m){
    if (!m.getTopic().equals(this.name)) {
            System.out.println("Invalid topic for message: " + m.getTopic());
            return;
        }
    messages.add(m);
    notifyAll();
  }

  public void run(){
    Runnable task = (()->{
        while(Thread.currentThread().isInterrupted()==false){
           boolean deliveredAny = false;

           for(ISubscriber sub : topicSub){

             int curOffset = offset.get(sub.getUserId());
             int curMessageSize = messages.size();

             if(curOffset >= curMessageSize){
               continue;
             }else{
               synchronized (this) {
                 sub.onMessage(messages.get(curOffset));
                 offset.put(sub.getUserId(), curOffset+1);
                 deliveredAny = true;
               }
             }
           }

           if(deliveredAny==false){
             synchronized (this) {
               try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
                 
             }
           }
        }
    });
    es.submit(task);
  }



  public synchronized void addSubscriber(ISubscriber s){
    offset.put(s.getUserId(), 0);
    topicSub.add(s);
    notifyAll();
  }
  public synchronized void setOffset(ISubscriber s, int offset1){
    // lets keep it simple
    if (offset.containsKey(s.getUserId())) {
        offset.put(s.getUserId(), offset1);
        notifyAll();
    }

  }
  public void removeSubscriber(ISubscriber s){
    topicSub.removeIf(sub -> sub.getUserId().equals(s.getUserId()));
    offset.remove(s.getUserId());
  } 

    public String getName() {
        return name;
    }
    
}
