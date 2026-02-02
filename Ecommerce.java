
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Ecommerce{

    static final long RESERVATION_LIMIT = 5000; // 5 seconds
    static int totalStock= 5;
    static int bookedStock=0;

    static  Map<String,Reservation> reservations=new HashMap<>();

    static void cleanupExpired(long currentTime){
        List<String> toRemove= new ArrayList<>();

        for (Map.Entry<String, Reservation> entry : reservations.entrySet()) {
            if(entry.getValue().expiryTime<currentTime){
                toRemove.add(entry.getKey());
            }
        }
        for(String userId: toRemove){
            reservations.remove(userId);
        }
    }

    static void process(Action a){
         if(a.actionType.equals("RESERVE")){
            int activeReserved=getActiveReserved();
            int available=totalStock-bookedStock-activeReserved;

            if(available>=a.quantity){
                long expiry=a.time+RESERVATION_LIMIT+1;
                reservations.put(a.userId, new Reservation(a.quantity,expiry));
                log(a, "SUCCESS");
            }
            else{
                log(a,"FAILED (Insufficient stock)");
            }
         }

         else if(a.actionType.equals("BOOK")){
            Reservation r=reservations.get(a.userId);
            if(r==null){
                log(a, "FAILED (Reservation expired)");
            }
            else if(r.quantity!=a.quantity){
                log(a, "FAILED (Quantity mismatch)");
            }
            else{
                bookedStock+=r.quantity;
                reservations.remove(a.userId);
                log(a, "SUCCESS");
            }
         }
    }

    static int getActiveReserved(){
        int sum=0;
        for(Reservation r: reservations.values()){
            sum+=r.quantity;
        }
        return sum;
    }

    static void log(Action a, String result){
        System.out.printf("%s User %s %s %d %s\n",
        formatTime(a.time),
        a.userId,
        a.actionType,
        a.quantity,
        result
        );
    }
    static String formatTime(long t){
        long ms=t%1000;
        t/=1000;
        long s=t%60;
        t/=60;
        long m=t%60;
        long h=t/60;

        return String.format("%02d:%02d:%02d.%03d", h, m, s, ms);
    }

    public static void main(String[] args) {
        
        List<Action> actions= new ArrayList<>();

        actions.add(new Action("R1","A","RESERVE",2,"11:05:56.999"));
        actions.add(new Action("R2","B","RESERVE",3,"11:05:58.200"));
        actions.add(new Action("R3","C","RESERVE",1,"11:06:00.100"));
        actions.add(new Action("R4","A","BOOK",2,"11:06:02.000"));
        actions.add(new Action("R5","B","BOOK",3,"11:06:06.500"));

        Collections.sort(actions);

        for(Action a: actions){
            cleanupExpired(a.time);
            process(a);
        }
        
    }

}

class Action implements Comparable<Action>{

    String requestId;
    String userId;
    String actionType;
    int quantity;
    long time;

    public Action(String requestId, String userId, String actionType, int quantity, String time){
        this.requestId=requestId;
        this.userId=userId;
        this.actionType=actionType;
        this.quantity=quantity;
        this.time=parseTime(time);
    }

    private long parseTime(String t){
        String[] parts=t.split("[:.]");
        int h=Integer.parseInt(parts[0]);
        int m=Integer.parseInt(parts[1]);
        int s=Integer.parseInt(parts[2]);
        int ms=Integer.parseInt(parts[3]);

        return ((h* 60L + m)* 60 +s)*1000 +ms;
    }

    public int compareTo(Action other){
        return Long.compare(this.time, other.time);
    }
}

class Reservation{
    int quantity;
    long expiryTime;

    public Reservation(int quantity, long expiryTime){
        this.quantity=quantity;
        this.expiryTime=expiryTime;
    }
}