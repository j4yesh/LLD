  package Problems.PubSubSystem.Implementation;

  import Problems.PubSubSystem.Entities.*;
  import Problems.PubSubSystem.Interface.*;
  import java.util.ArrayList;
  import java.util.List;
  import  java.util.Map;
  import java.util.concurrent.ConcurrentHashMap;
  import java.util.concurrent.CopyOnWriteArrayList;
  import java.util.concurrent.ExecutorService;
  import java.util.concurrent.locks.ReentrantReadWriteLock;

  public class EventDrivenTopic implements ITopic{
    private List<ISubscriber> topicSub;
    private List<Message> messages;
    private Map<String,Integer> offset;
    private ExecutorService es;
    private String name;
    private ReentrantReadWriteLock rrwl = new ReentrantReadWriteLock();

    public EventDrivenTopic(String name,ExecutorService es){
      this.name=name;
      this.es = es;
      this.messages = new ArrayList<>();
      this.offset = new ConcurrentHashMap<>();
      this.topicSub=new CopyOnWriteArrayList<>();
    }

    public void Publish(Message m){
      if (!m.getTopic().equals(this.name)) {
              System.out.println("Invalid topic for message: " + m.getTopic());
              return;
          }
      
      rrwl.writeLock().lock();
      messages.add(m);
      rrwl.writeLock().unlock();
      for(ISubscriber sub : topicSub){
        deliver(sub);
      }
    }

    // since this is EventDriven delivery system
    // we will assign new task for each isubscriber
    // we are strictly using synchronized for ISubscriber
    // and securing the messages using recurrentreadwritelock
    // which will allow the multiple reader but single writer
    void deliver(ISubscriber sub){
      Runnable task = ()->{
        synchronized (sub) {
          String userId = sub.getUserId();
          int offset1 = offset.get(userId);
          while (true) { 

            rrwl.readLock().lock();
            Message msg;
            try {
              if(messages.size()>offset1){
                msg = messages.get(offset1);
              }else{
                break;
              } 
            } finally{
              rrwl.readLock().unlock();
            }
            
            sub.onMessage(msg);
            offset1++;
            offset.put(userId, offset1);
          }
          
        }
      };
      es.submit(task);
    }

    // offset is concurrent hashmap and topicsub if copyonwritearraylist
    // not using synchronized here
    public void addSubscriber(ISubscriber s){
      offset.put(s.getUserId(), 0);
      topicSub.add(s);
      deliver(s);
    }


    // if the system is sending the messages to ISubscriber s
    // we must sync its offset thats why synchronized is necessary
    public void setOffset(ISubscriber s, int offset1){
      // lets keep it simple
      synchronized (s) {
          if (offset.containsKey(s.getUserId())) {
              offset.put(s.getUserId(), offset1);
          }
      }
      deliver(s);

    }

    //since the offset is concurrent hashmap
    // and the topicSub is copyOnWriteArrayList
    // we are not using the synchronized here
    public void removeSubscriber(ISubscriber s){
      // synchronized (s) {
        offset.remove(s.getUserId());
        topicSub.removeIf(sub -> sub.getUserId().equals(s.getUserId()));
      // }
    } 

    public String getName() {
        return name;
    }
      
  }
