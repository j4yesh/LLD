import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

enum VehicleType{
    BIKE,CAR
}


abstract class Vehicle{
    String vehicleId;

    public String getVehicleId() {
        return vehicleId;
    }

    public VehicleType getVt() {
        return vt;
    }

    public Vehicle(String vehicleId, VehicleType vt) {
        this.vehicleId = vehicleId;
        this.vt = vt;
    }

    VehicleType vt;
    @Override
    public String toString() {
        return vt + " (" + vehicleId + ")";
    }
}

class Bike extends Vehicle{
    public Bike(String vehicleId, VehicleType vt) {
        super(vehicleId, vt);
    }
}

interface  FairStrategy{
     Double calculateFare(long intime,
                  long outtime,long window);

}

class SimpleFairStrategy implements FairStrategy{
    public Double calculateFare(long intime,long outtime,long window){
        // we can add condition based on windows
        long delta = outtime - intime;
        return 0.1*delta;
    }
}

interface  PaymentStrategy{
    boolean process(Double amt);
}

class SimplePaymentStrategy implements PaymentStrategy{
    public boolean process(Double amt){
        return true;
    }
}


class Ticket {
    private final String ticketId;
    private final String spotId;
    private final Vehicle vehicle;
    private final FairStrategy fareStrategy;
    private final PaymentStrategy paymentStrategy;
    private final long inTime; // epoch seconds: System.currentTimeMillis() / 1000
    private String note;
    private long exitTime;
    private long parkTime;
    private Double estimatedFair;

    public Ticket(String ticketId,
                  String spotId,
                  Vehicle vehicle,
                  long inTime,
                  Double estimatedFair,
                  FairStrategy fareStrategy,
                  long parkTime,
                  PaymentStrategy paymentStrategy) {
        this.ticketId = ticketId;
        this.spotId = spotId;
        this.vehicle = vehicle;
        this.inTime = inTime;
        this.estimatedFair = estimatedFair;
        this.fareStrategy = fareStrategy;
        this.paymentStrategy = paymentStrategy;
        this.parkTime =parkTime;
    }

    public void setNote(String str){
        this.note=str;
    }

    public String getTicketId() {
        return ticketId;
    }

    public String getSpotId() {
        return spotId;
    }

    public Vehicle getV() {
        return vehicle;
    }

    public FairStrategy getFs() {
        return fareStrategy;
    }

    public PaymentStrategy getPs() {
        return paymentStrategy;
    }

    public long getInTime() {
        return inTime;
    }

    public long getExitTime() {
        return exitTime;
    }

    public long getParkTime() {
        return parkTime;
    }

    public Double getEstimatedFair() {
        return estimatedFair;
    }

    public void setExitTime(long exitTime) {
        this.exitTime = exitTime;
        this.parkTime = Math.max(0, exitTime - this.inTime);
    }

    public void printStatus() {
        String exitStr = (exitTime > 0) ? String.valueOf(exitTime) : "Still Parked";
        String durationStr = (exitTime > 0) ? parkTime + "s" : "N/A";
        String fairStr = (estimatedFair != null) ? String.format("%.2f", estimatedFair) : "N/A";
        String fsName = (fareStrategy != null) ? fareStrategy.getClass().getSimpleName() : "N/A";
        String psName = (paymentStrategy != null) ? paymentStrategy.getClass().getSimpleName() : "N/A";

        System.out.println("========================================");
        System.out.println("             PARKING TICKET             ");
        System.out.println("========================================");
        System.out.printf("%-16s : %s%n", "Ticket ID", ticketId);
        System.out.printf("%-16s : %s%n", "Spot ID", spotId);
        System.out.printf("%-16s : %s%n", "Vehicle", vehicle);
        System.out.printf("%-16s : %d%n", "Entry Time", inTime);
        System.out.printf("%-16s : %s%n", "Exit Time", exitStr);
        System.out.printf("%-16s : %s%n", "Duration", durationStr);
        System.out.printf("%-16s : %s%n", "Estimated Fare", fairStr);
        System.out.printf("%-16s : %s%n", "Fare Strategy", fsName);
        System.out.printf("%-16s : %s%n", "Payment Method", psName);
        System.out.printf("%-16s : %s%n", "Note", note);
        System.out.println("========================================");
    }
}

class ParkingSpot{
    String spotId;
    Vehicle v;

    public ParkingSpot(String spotId, VehicleType vt) {
        this.vt = vt;
        this.spotId = spotId;
    }
    public void park(Vehicle v) { this.v = v;}
    public String getSpotId() {
        return spotId;
    }

    public Vehicle getV() {
        return v;
    }

    public VehicleType getVt() {
        return vt;
    }

    public Ticket getTicket() {
        return ticket;
    }

    VehicleType vt;
    Ticket ticket;

    public FairStrategy getFs() {
        return fs;
    }

    FairStrategy fs;
    public void setFs(FairStrategy fs){
        this.fs = fs;
    };

    boolean isOccupied(){
        return v!=null;
    }
    public void release(){
        this.v=null;
    }
}

class ParkingReq{


    public Vehicle getV() {
        return v;
    }

    public void setV(Vehicle v) {
        this.v = v;
    }

    public ParkingReq(Vehicle v, long time) {
        this.v = v;
        this.time = time;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    Vehicle v;
    long time;
}

class ParkingLotSystem{
    static volatile ParkingLotSystem instance;
    private final AtomicInteger ticketCnt = new AtomicInteger(0);

    private ParkingLotSystem() { this.ticketCnt.set(0); }
    List<ParkingSpot> parkingSpots = new CopyOnWriteArrayList<>();
    public static ParkingLotSystem getInstance(){

        if(instance == null){
            synchronized (ParkingLotSystem.class){
                if(instance == null){
                    instance = new ParkingLotSystem();
                }
            }
        }
        return instance;
    }



    Map<String, Ticket> activeTickets = new ConcurrentHashMap<>();

    public void addParkingSpot(ParkingSpot ps){
        // validate
        parkingSpots.add(ps);
    }

    public Ticket park(ParkingReq parkingReq){

        Vehicle vehicleToPark = parkingReq.getV();
        String vehicleId = vehicleToPark.getVehicleId();
        long time = parkingReq.getTime();


        // find the parking spot
        return activeTickets.compute(vehicleId,(key,existingTicket)->{
            if (existingTicket != null) {
                System.out.println("Vehicle already parked!");
                return existingTicket;
            }

            for(ParkingSpot ps : parkingSpots){

                synchronized (ps){
                    if(!ps.isOccupied() && vehicleToPark.vt == ps.vt){
                        FairStrategy fs = ps.getFs();
                        //                add the parking
                        long currentTime= System.currentTimeMillis()/1000;
                        //                fs.setIntime(currentTime);
                        ps.park(vehicleToPark);
                        String spotId = ps.getSpotId();
                        int ticketNo = ticketCnt.incrementAndGet();
                        String ticketId = ticketNo+" TICKET ";
                        Ticket ticket = new Ticket(ticketId,
                                spotId,
                                vehicleToPark,
                                currentTime,
                                fs.calculateFare(currentTime,
                                        currentTime+parkingReq.getTime(),
                                        parkingReq.getTime()),
                                fs,
                                parkingReq.getTime(),
                                new SimplePaymentStrategy());
                        System.out.println(" Vehicle Parked ");
                        ticket.printStatus();
                        return  ticket;
                    }
                }
            }
            // wait for reject
            System.out.println(" spot not found");
            return null;
        });

    }

    public Ticket unpark(Ticket ticket1){

        activeTickets.computeIfPresent(ticket1.getV().getVehicleId(),(key, ticket)->{

            ParkingSpot ps = parkingSpots.stream()
                    .filter(spot->spot.getSpotId().equals(ticket.getSpotId()))
                    .findFirst()
                    .orElse(null);
            long currentTime = System.currentTimeMillis()/1000;
            double moneyToCollect = ticket.getFs().calculateFare(ticket.getInTime(),
                    currentTime,ticket.getParkTime());

            //logging
            if(moneyToCollect > ticket.getEstimatedFair()){
                long deltaTime = currentTime - ticket.getInTime()-ticket.getParkTime();
                ticket.setNote("Came Late by "+deltaTime+" paying total "+moneyToCollect);
            }else{
                long deltaTime = ticket.getParkTime() - (currentTime - ticket.getInTime());
                ticket.setNote("Came before time by "+deltaTime+" paying total "+moneyToCollect);
            }

            if(ticket.getPs().process(moneyToCollect)){
                ticket.setExitTime(currentTime);
                synchronized (ps){
                    ps.release();
                }
                System.out.println("Vehicle out");
                ticket.printStatus();

                return null;
            }else{
                ticket.setNote("payment failed");
                System.out.println("payment failed");
            }

            ticket.printStatus();
            return ticket;
        });

        return ticket1;
    }

}

public class main {
    public static void main(String [] j) throws InterruptedException {
        ParkingLotSystem parkingLotSystem = ParkingLotSystem.getInstance();

        ParkingSpot p1 = new ParkingSpot("ps1",VehicleType.BIKE);
        p1.setFs(new SimpleFairStrategy());
        parkingLotSystem.addParkingSpot(p1);

        ParkingSpot p2 = new ParkingSpot("ps2",VehicleType.CAR);
        p2.setFs(new SimpleFairStrategy());
        parkingLotSystem.addParkingSpot(p2);

        Bike bike = new Bike("1111",VehicleType.BIKE);
        Bike bike1 = new Bike("1112",VehicleType.BIKE);

        Ticket t = parkingLotSystem.park(new ParkingReq(bike,5));
        try {
            Thread.sleep(10000);
        }finally {

        }
        parkingLotSystem.unpark(t);
//        parkingLotSystem.park(new ParkingReq(bike,50));

        // weired case : we can actually park same vehicle at dif
        // spots can be fix by validation logic
    }
}
