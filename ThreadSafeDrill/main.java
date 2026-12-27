import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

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
