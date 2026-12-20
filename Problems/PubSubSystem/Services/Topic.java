  package Problems.PubSubSystem.Services;

  import Problems.PubSubSystem.Entities.*;
  import Problems.PubSubSystem.Interface.*;
  import java.util.ArrayList;
  import java.util.List;
  import  java.util.Map;
  import java.util.concurrent.ConcurrentHashMap;
  import java.util.concurrent.CopyOnWriteArrayList;
  import java.util.concurrent.ExecutorService;
  import java.util.concurrent.locks.ReentrantReadWriteLock;

  public class Topic{
    private List<ISubscriber> topicSub;
    private List<Message> messages;
    private Map<String,Integer> offset;
    private ExecutorService es;
    private String name;
    private ReentrantReadWriteLock rrwl = new ReentrantReadWriteLock();

    Topic(String name,ExecutorService es){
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

    public void addSubscriber(ISubscriber s){
      offset.put(s.getUserId(), 0);
      topicSub.add(s);
      deliver(s);
    }

    public void setOffset(ISubscriber s, int offset1){
      // lets keep it simple
      synchronized (s) {
          if (offset.containsKey(s.getUserId())) {
              offset.put(s.getUserId(), offset1);
          }
      }
      deliver(s);

    }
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
