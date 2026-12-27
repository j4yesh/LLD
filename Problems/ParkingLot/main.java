import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

enum VehicleType{
    BIKE,CAR
}


abstract class Vehicle{
    String vehicleId;
    VehicleType vt;
}

class Bike extends Vehicle{
    String vehicleId;
    VehicleType vt;
}

interface  FairStrategy{
     Double calculateFare(long intime,
                  long outtime);
}

class SimpleFairStrategy implements FairStrategy{
    public Double calculateFare(long intime,long window){
        long currentTime = System.currentTimeMillis()/1000;
        long delta = currentTime - intime;
        if(delta <= window){
            return 0.1*window;
        }
        return 0.1*window+0.1*delta;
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


class Ticket{
  String ticketId;
  String spotId;
  Vehicle v;
  FairStrategy fs;
  PaymentStrategy ps;
  long inTime;
  long parkTime;
  Double estimatedFair;
}

class ParkingSpot{
    String spotId;
    Vehicle v;
    VehicleType vt;
    Ticket ticket;
    boolean isOccupied(){
        return v!=null;
    }
}

class ParkingReq{
    Vehicle v;
    long time;
}

class ParkingLotSystem{
    static ParkingLotSystem instance;

    List<ParkingSpot> parkingSpots = new ArrayList<>();
    public static ParkingLotSystem getInstance(){
        //  it should be double checking thread safe
        if(instance == null){
            instance = new ParkingLotSystem();
        }
        return instance;
    }

    Set<Ticket> activeTickets = new HashSet<>();

    public void addParkingSpot(ParkingSpot ps){
        // validate
        parkingSpots.add(ps);
    }

    int tickitCnt = 0;
    public Ticket park(ParkingReq parkingReq){
        String ticketId = tickitCnt+"TICKET";
        tickitCnt++;
        Vehicle vehicleToPark = parkingReq.getVehicle();
        long time = parkingReq.getTime();

        // find the parking spot
        for(ParkingSpot ps : parkingSpots){
            if(!ps.isOccupied() && vehicleToPark.vt == ps.vt){
                FairStrategy fs = ps.getFairStrategy();
                long currentTime= System.currentTimeMillis()/1000;
                fs.setIntime(currentTime);
                ps.setVehicle(vehicleToPark);
                String spotId = ps.getSpotId();
                Ticket ticket = new Ticket(ticketId,spotId,vehicleToPark,time,
                        fs.calculateFare(currentTime,time),
                        new SimplePaymentStrategy());
                activeTickets.add(ticket);
                return  ticket;
                break;
            }
        }
        // wait for reject
        return null;
    }

    public Ticket unpark(Ticket ticket){
        if(!activeTickets.contains(ticket)){
            // handle exception here
            return null;
        }
        ParkingSpot ps = parkingSpots.stream().filter(a.getSpotId().equals(ticket.getSpotId());
        double moneyToCollect = ticket.fairStrategy().calculateFair();
//        try{
            if(ticket.PaymentStrategy().process(moneyToCollect)){
                ps.release();
                ticket.setExpire(true);
            }else{
                System.out.println("payment failed");
            }
//        }catch (Exception e){
//
//        }
        return ticket;
    }

}

public class main {
    public static void main(String [] j) {

    }
}
