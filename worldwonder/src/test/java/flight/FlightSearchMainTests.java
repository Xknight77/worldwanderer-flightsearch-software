package flight;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class FlightSearchMainTests {

    private static final ZoneId ZONE = ZoneId.of("Australia/Sydney");
    private static final LocalDate FIXED_TODAY = LocalDate.of(2025, 10, 20);
    private static final Clock FIXED_CLOCK =
            Clock.fixed(FIXED_TODAY.atStartOfDay(ZONE).toInstant(), ZONE);

    private FlightSearch fs;

    // Base-valid inputs
    private String depDate = "20/10/2025";
    private String retDate = "21/10/2025";
    private String depAir  = "mel";
    private String dstAir  = "pvg";
    private String seat    = "economy";
    private boolean er     = false;
    private int a = 1, c = 0, i = 0;

    @BeforeEach
    void setUp() {
        fs = new FlightSearch(FIXED_CLOCK);
    }

    // Helper that asserts Note 7 attribute behaviour
    private void assertRun(boolean expected,
                           String d, String dep, boolean emergency, String r, String dst, String cls,
                           int adults, int children, int infants) {
        boolean res = fs.runFlightSearch(d, dep, emergency, r, dst, cls, adults, children, infants);
        assertEquals(expected, res);
        if (expected) {
            assertEquals(d,   fs.getDepartureDate());
            assertEquals(dep, fs.getDepartureAirportCode());
            assertEquals(emergency, fs.isEmergencyRowSeating());
            assertEquals(r,   fs.getReturnDate());
            assertEquals(dst, fs.getDestinationAirportCode());
            assertEquals(cls, fs.getSeatingClass());
            assertEquals(adults,   fs.getAdultPassengerCount());
            assertEquals(children, fs.getChildPassengerCount());
            assertEquals(infants,  fs.getInfantPassengerCount());
        } else {
            assertEquals(FlightSearch.SENTINEL_DATE, fs.getDepartureDate());
            assertEquals(FlightSearch.SENTINEL_CODE, fs.getDepartureAirportCode());
            assertEquals(FlightSearch.SENTINEL_EMERGENCY, fs.isEmergencyRowSeating());
            assertEquals(FlightSearch.SENTINEL_DATE, fs.getReturnDate());
            assertEquals(FlightSearch.SENTINEL_CODE, fs.getDestinationAirportCode());
            assertEquals("unknown", fs.getSeatingClass());
            assertEquals(FlightSearch.SENTINEL_COUNT, fs.getAdultPassengerCount());
            assertEquals(FlightSearch.SENTINEL_COUNT, fs.getChildPassengerCount());
            assertEquals(FlightSearch.SENTINEL_COUNT, fs.getInfantPassengerCount());
        }
    }

    @Test @DisplayName("C1: Total passengers 1..9")
    void C1_totalPassengers() {
        assertRun(false, depDate, depAir, er, retDate, dstAir, seat, 0, 0, 0); // 0 total -> invalid
        setUp();
        assertRun(true,  depDate, depAir, er, retDate, dstAir, seat, 9, 0, 0); // 9 total -> valid
    }

    @Test @DisplayName("C2: Children not in first class / emergency row")
    void C2_childrenRules() {
        // first class with child -> invalid
        assertRun(false, depDate, depAir, er, retDate, dstAir, "first", a, 1, 0);
        setUp();
        // emergency row with child -> invalid
        assertRun(false, depDate, depAir, true, retDate, dstAir, "economy", a, 1, 0);
    }

    @Test @DisplayName("C3: Infants not in business / emergency row")
    void C3_infantRules() {
        // business with infant -> invalid
        assertRun(false, depDate, depAir, er, retDate, dstAir, "business", a, 0, 1);
        setUp();
        // emergency row with infant -> invalid
        assertRun(false, depDate, depAir, true, retDate, dstAir, "economy", a, 0, 1);
    }

    @Test @DisplayName("C4: ≤ 2 children per adult")
    void C4_childRatio() {
        assertRun(false, depDate, depAir, er, retDate, dstAir, seat, 1, 3, 0);
        setUp();
        assertRun(true,  depDate, depAir, er, retDate, dstAir, seat, 1, 2, 0);
    }

    @Test @DisplayName("C5: ≤ 1 infant per adult")
    void C5_infantRatio() {
        assertRun(false, depDate, depAir, er, retDate, dstAir, seat, 1, 0, 2);
        setUp();
        assertRun(true,  depDate, depAir, er, retDate, dstAir, seat, 2, 0, 2);
    }

    @Test @DisplayName("C6: Departure not in the past")
    void C6_departureNotPast() {
        assertRun(false, "19/10/2025", depAir, er, retDate, dstAir, seat, a, c, i);
        setUp();
        assertRun(true,  "20/10/2025", depAir, er, retDate, dstAir, seat, a, c, i);
    }

    @Test @DisplayName("C7: Strict date format / leap year valid")
    void C7_strictDates() {
        assertRun(false, "31/04/2026", depAir, er, retDate, dstAir, seat, a, c, i); // invalid date
        setUp();
        assertRun(true,  "29/02/2028", depAir, er, "01/03/2028", dstAir, seat, a, c, i); // leap day ok
    }

    @Test @DisplayName("C8: Return >= departure")
    void C8_returnAfterOrEqual() {
        assertRun(false, "22/10/2025", depAir, er, "21/10/2025", dstAir, seat, a, c, i);
        setUp();
        assertRun(true,  "21/10/2025", depAir, er, "21/10/2025", dstAir, seat, a, c, i);
    }

    @Test @DisplayName("C9: Allowed seating classes")
    void C9_allowedClasses() {
        assertRun(false, depDate, depAir, er, retDate, dstAir, "eco", a, c, i);
        setUp();
        assertRun(true,  depDate, depAir, er, retDate, dstAir, "premium economy", a, c, i);
    }

    @Test @DisplayName("C10: Emergency row only with economy")
    void C10_emergencyOnlyEconomy() {
        assertRun(false, depDate, depAir, true, retDate, dstAir, "business", a, c, i);
        setUp();
        assertRun(true,  depDate, depAir, true, retDate, dstAir, "economy", a, 0, 0);
    }

    @Test @DisplayName("C11: Valid airports and not equal")
    void C11_airportsValidAndDistinct() {
        assertRun(false, depDate, "mel", er, retDate, "mel", seat, a, c, i);
        setUp();
        assertRun(true,  depDate, "mel", er, retDate, "pvg", seat, a, c, i);
    }
}
