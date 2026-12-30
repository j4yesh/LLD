import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

//Drill 1: Atomic Claim (compareAndSet) — 2 min
//Where it applies: Claiming a parking spot, booking a movie seat, acquiring a ride.
//Task: Write a Seat class with an AtomicBoolean isBooked and a boolean book() method.
// If two threads call book() at the exact same time, only one should return true
class Seat{
    final AtomicBoolean isBooked = new AtomicBoolean(false);

    public boolean book(){
        boolean res = isBooked.compareAndSet(false,true);
        return res;
    }
}


//   Drill 2: Per-Key Atomic Update (ConcurrentHashMap.compute) — 3 min
//   Where it applies: Inventory stock deduction, Rate Limiter counters, Wallet balances.
//
//   Task: Given ConcurrentHashMap<String, Integer> stock, write boolean deductStock(String itemId, int qty).
//
//   Rule: Use stock.compute(...) so checking available >= qty and subtracting qty happen atomically for that
//   item—without locking the whole map. Return true if deducted, false if insufficient stock.
class InventoryStock{
    final ConcurrentHashMap<String,Integer> stock = new ConcurrentHashMap<>();
    InventoryStock(){
        stock.put("test",5);
    }
    public int deduct(String k){
        AtomicInteger res = new AtomicInteger();
        stock.compute(k,(key,value)->{
            if(value == null || value == 0){
                res.set(-1);
                return value;
            }
            res.set(value-1);
            return value-1;
        });
        return res.get();
    }
}

// Drill 3: Thread-Safe Resource Pool (ConcurrentLinkedQueue) — 2 min
// Where it applies: Parking spots, Cab pool, Connection pool.
// Task: Given ConcurrentLinkedQueue<String> freeSpots, write String
// assignSpot() and void releaseSpot(String spotId)
// so two threads can never be handed the same spot, and assignSpot() returns null if empty.
class SpotQueue{
    ConcurrentLinkedQueue<String> freeSpot = new ConcurrentLinkedQueue();

    String assignSpot(){
        return freeSpot.poll();
    }

    void releaseSpot(String spot){
        freeSpot.offer(spot);
    }
}


//Drill 4: Multi-Entity Lock Without Deadlock (ReentrantLock) — 3 min
//Where it applies: Bank/Splitwise transfers (Account A -> Account B), booking multiple seats at once.
//Task: Given an Account class with int id, int balance, and ReentrantLock lock, write boolean transfer
// (Account from, Account to, int amount).
//Rule: Always acquire locks in a consistent order (e.g., lower id first) and release them in a finally
// block so two opposite transfers (A -> B and B -> A) never deadlock.
class Account{
    int id;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBalance() {
        return balance;
    }

    public void setBalance(int balance) {
        this.balance = balance;
    }

    public ReentrantLock getLock() {
        return lock;
    }

    public void setLock(ReentrantLock lock) {
        this.lock = lock;
    }

    int balance;
    ReentrantLock lock = new ReentrantLock();

    boolean transfer(Account from, Account to, int amount){
        if (from == to || amount <= 0) return false;
        ReentrantLock lock1 = null;
        ReentrantLock lock2 = null;
        if(from.getId()<to.getId()){
            lock1 = from.lock;
            lock2 = to.lock;
        }else{
            lock1 = to.lock;
            lock2 = from.lock;
        }

        lock1.lock();
        try {
            lock2.lock();
            try {
                if (from.balance < amount) return false;
                from.balance -= amount;
                to.balance += amount;
                return true;
            } finally {
                lock2.unlock();
            }
        } finally {
            lock1.unlock();
        }
    }
}


//1. ReentrantReadWriteLock (Read-Heavy Systems)
//        Where it applies: In-memory Cache (LRU/LFU), Config Store, Movie Seat Availability.
//
//        Why: Multiple threads can read simultaneously without blocking each other, while a write gets exclusive access.

class RW{
    ReentrantReadWriteLock rrw = new ReentrantReadWriteLock();
    String msg = "rw test";
    public void read(){
        try{
            rrw.readLock().lock();
            System.out.println(msg);
        }finally {
            rrw.readLock().unlock();
        }
    }
    public void write(String updatedmsg){
        try{
            rrw.writeLock().lock();
            msg = updatedmsg;
        }finally {
            rrw.writeLock().unlock();
        }
    }
}

//2. BlockingQueue + ExecutorService (Producer-Consumer)
//        Where it applies: Pub-Sub / Message Broker, Async Logger, Notification Service, Task Scheduler.
//
//        Why: Decouples fast producers from slower consumers with built-in backpressure—put() blocks when full,
//        take() blocks when empty.

class MessageBroker{
    BlockingQueue<String> q = new LinkedBlockingQueue<>();
    ExecutorService es = Executors.newFixedThreadPool(4);

    MessageBroker(){
        es.submit(()->{
           while(!Thread.currentThread().isInterrupted()){
               String s = q.poll();
               System.out.println(s);
           }
        });

        es.submit(()->{
            while(!Thread.currentThread().isInterrupted()){
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                q.add(" test ");
            }
        });
    }
}


//3. ScheduledExecutorService (TTL Expiry & Periodic Jobs)
//        Where it applies: BookMyShow temporary seat locks (auto-release after 5 min), Cache TTL eviction, Token Bucket refill.
//
//        Why: Runs delayed or periodic cleanup without manual Thread.sleep() loops.

class SeatLockRelease{
    ScheduledExecutorService es = Executors.newScheduledThreadPool(1);

    SeatLockRelease(){
        // One-off delayed task (e.g., release unpaid seat lock after 5 mins)
        es.schedule(() -> {
            System.out.println(" seat lock released ");
        }, 5, TimeUnit.MINUTES);
    }
}

//4. Semaphore (Limiting Concurrent Access to $N$)Where it applies: Database Connection Pool,
// Concurrent API Rate Limiter, Download Manager.Why: Caps how many threads can enter a section
// at the same time (like a lock with $N$ permits instead of 1).

class ConcurrentAPIrateLimiter{
    Semaphore semaphore = new Semaphore(5);
    void execute() throws InterruptedException{
        semaphore.acquire();
        try{
            System.out.println(" doing something ");
        }finally {
            semaphore.release();
        }
    }
}


//5. lock.tryLock(timeout) (Fail-Fast / Avoid Hanging)
//        Where it applies: Seat booking, Ride matching, Distributed-style lock simulation.
//        Why: Instead of waiting forever on lock.lock(), a thread tries for a short window and fails
//        cleanly if the resource is busy.
class lockTimeout{
    ReentrantLock lock = new ReentrantLock();
    lockTimeout() throws InterruptedException{
        if(lock.tryLock(500, TimeUnit.MILLISECONDS)){
            System.out.println("Lock acquired");
        }else{
            System.out.println("lock timeout");
        }
    }
}

public class main {
    public static void main(String [] j) {
//        Seat s = new Seat();
//        new Thread(()->{
//            System.out.println("Thread 1");
//            System.out.println(s.isBooked());
//        }).start();
//
//        new Thread(()->{
//            System.out.println("Thread 2");
//            System.out.println(s.isBooked());
//        }).start();

        InventoryStock is = new InventoryStock();

        new Thread(()->{
            System.out.println(is.deduct("test"));
        }).start();

        new Thread(()->{
            System.out.println(is.deduct("test"));
        }).start();

    }
}
