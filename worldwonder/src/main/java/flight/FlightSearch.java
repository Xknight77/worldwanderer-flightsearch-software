package flight;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.ResolverStyle;
import java.util.Set;

public class FlightSearch {
    private static final Set<String> ALLOWED_CLASSES = Set.of("economy","premium economy","business","first");
    private static final Set<String> ALLOWED_AIRPORTS = Set.of("syd","mel","lax","cdg","del","pvg","doh");
    private static final DateTimeFormatter FMT = new DateTimeFormatterBuilder().appendPattern("dd/MM/uuuu").toFormatter().withResolverStyle(ResolverStyle.STRICT);
    //sdfasdf
    private String departureDate, departureAirportCode, returnDate, destinationAirportCode, seatingClass;
    private boolean emergencyRowSeating;
    private int adultPassengerCount, childPassengerCount, infantPassengerCount;
    private final Clock clock;

    public static final String SENTINEL_DATE="00/00/0000", SENTINEL_CODE="xxx";
    public static final boolean SENTINEL_EMERGENCY=false;
    public static final int SENTINEL_COUNT=-1;

    public FlightSearch(){this(Clock.systemDefaultZone());}
    public FlightSearch(Clock c){clock=c;departureDate=SENTINEL_DATE;departureAirportCode=SENTINEL_CODE;emergencyRowSeating=SENTINEL_EMERGENCY;returnDate=SENTINEL_DATE;destinationAirportCode=SENTINEL_CODE;seatingClass="unknown";adultPassengerCount=childPassengerCount=infantPassengerCount=SENTINEL_COUNT;}

    private static LocalDate parseStrict(String d){return LocalDate.parse(d,FMT);}

    public boolean runFlightSearch(String depD,String depA,boolean emer,String retD,String dstA,String seat,int a,int c,int i){
        LocalDate dep,ret;
        try{dep=parseStrict(depD);ret=parseStrict(retD);}catch(Exception e){return false;}
        LocalDate today=LocalDate.now(clock);
        if(dep.isBefore(today))return false;
        if(ret.isBefore(dep))return false;
        if(!ALLOWED_CLASSES.contains(seat))return false;
        if(!ALLOWED_AIRPORTS.contains(depA)||!ALLOWED_AIRPORTS.contains(dstA)||depA.equals(dstA))return false;
        int total=a+c+i; if(total<1||total>9)return false;
        if(c>2*Math.max(0,a))return false;
        if(i>Math.max(0,a))return false;
        if(c>0&&"first".equals(seat))return false;
        if(emer&&c>0)return false;
        if(i>0&&"business".equals(seat))return false;
        if(emer&&i>0)return false;
        if(emer&&!"economy".equals(seat))return false;
        departureDate=depD;departureAirportCode=depA;emergencyRowSeating=emer;returnDate=retD;destinationAirportCode=dstA;seatingClass=seat;adultPassengerCount=a;childPassengerCount=c;infantPassengerCount=i;
        return true;
    }

    public String getDepartureDate(){return departureDate;}public String getDepartureAirportCode(){return departureAirportCode;}
    public boolean isEmergencyRowSeating(){return emergencyRowSeating;}public String getReturnDate(){return returnDate;}
    public String getDestinationAirportCode(){return destinationAirportCode;}public String getSeatingClass(){return seatingClass;}
    public int getAdultPassengerCount(){return adultPassengerCount;}public int getChildPassengerCount(){return childPassengerCount;}
    public int getInfantPassengerCount(){return infantPassengerCount;}
}
