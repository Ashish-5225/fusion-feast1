package com.fusionfeast.servlet;

import com.fusionfeast.util.EmailService;
import org.junit.jupiter.api.Test;
import java.sql.Time;
import static org.junit.jupiter.api.Assertions.*;

public class ReservationServletTest {

    @Test
    public void testParseTime12HourFormat() {
        Time t1 = ReservationServlet.parseTime("6:00 PM");
        assertNotNull(t1);
        assertEquals("18:00:00", t1.toString());

        Time t2 = ReservationServlet.parseTime("12:30 PM");
        assertNotNull(t2);
        assertEquals("12:30:00", t2.toString());

        Time t3 = ReservationServlet.parseTime("1:00 AM");
        assertNotNull(t3);
        assertEquals("01:00:00", t3.toString());
    }

    @Test
    public void testParseTime24HourFormat() {
        Time t1 = ReservationServlet.parseTime("19:30");
        assertNotNull(t1);
        assertEquals("19:30:00", t1.toString());

        Time t2 = ReservationServlet.parseTime("19:30:00");
        assertNotNull(t2);
        assertEquals("19:30:00", t2.toString());
    }

    @Test
    public void testParseTimeInvalid() {
        assertNull(ReservationServlet.parseTime("invalid time"));
        assertNull(ReservationServlet.parseTime(null));
        assertNull(ReservationServlet.parseTime(""));
    }

    @Test
    public void testJsonEscaping() {
        String input = "Hello \"World\"\nTest \\ Slash\tTab";
        String escaped = EmailService.jsonEscape(input);
        assertEquals("Hello \\\"World\\\"\\nTest \\\\ Slash\\tTab", escaped);
    }
}
