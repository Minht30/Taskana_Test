/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package pro.taskana.common.internal.workingtime;

import static org.junit.jupiter.api.Assertions.*;

import java.time.*;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 *
 * @author mustansir
 */
public class WorkingDayCalculatorImplIspTest {
    
    private WorkingDayCalculatorImpl calculator;
    private HolidaySchedule holidaySchedule;

    @BeforeEach
    void setup() {
        // Simple HolidaySchedule for testing
        holidaySchedule = new HolidaySchedule(false, false, Collections.emptySet()) {
            @Override
            public boolean isHoliday(LocalDate date) {
                // Let's say Wednesday, 2026-03-25 is a holiday
                return date.equals(LocalDate.of(2026, 3, 25));
            }

            @Override
            public boolean isGermanHoliday(LocalDate date) {
                return false;
            }
        };
        calculator = new WorkingDayCalculatorImpl(holidaySchedule, ZoneId.of("UTC"));
    }


    // addWorkingTime tests
    @Test
    void testAddWorkingTimeSimple() throws Exception {
        Instant start = LocalDate.of(2026, 3, 30).atStartOfDay(ZoneOffset.UTC).toInstant(); // Monday
        Instant result = calculator.addWorkingTime(start, Duration.ofDays(1));
        Instant expected = LocalDate.of(2026, 3, 31).atStartOfDay(ZoneOffset.UTC).toInstant(); // Tuesday
        assertEquals(expected, result);
    }

    @Test
    void testAddWorkingTimeOverWeekend() {
        Instant start = LocalDate.of(2026, 3, 27).atStartOfDay(ZoneOffset.UTC).toInstant(); // Friday
        Instant result = calculator.addWorkingTime(start, Duration.ofDays(3));
        Instant expected = LocalDate.of(2026, 3, 31).atStartOfDay(ZoneOffset.UTC).toInstant(); // Wednesday
        assertEquals(expected, result);
    }

    @Test
    void testAddWorkingTimeWithHoliday() {
        Instant start = LocalDate.of(2026, 3, 24).atStartOfDay(ZoneOffset.UTC).toInstant(); // Tuesday
        Instant result = calculator.addWorkingTime(start, Duration.ofDays(3));
        Instant expected = LocalDate.of(2026, 3, 29).atStartOfDay(ZoneOffset.UTC).toInstant(); // Skips 25th holiday
        assertEquals(expected, result);
    }


    // subtractWorkingTime tests
    @Test
    void testSubtractWorkingTimeSimple() {
        Instant start = LocalDate.of(2026, 3, 31).atStartOfDay(ZoneOffset.UTC).toInstant(); // Tuesday
        Instant result = calculator.subtractWorkingTime(start, Duration.ofDays(1));
        Instant expected = LocalDate.of(2026, 3, 30).atStartOfDay(ZoneOffset.UTC).toInstant(); // Monday
        assertEquals(expected, result);
    }

    @Test
    void testSubtractWorkingTimeOverWeekend() {
        Instant start = LocalDate.of(2026, 4, 1).atStartOfDay(ZoneOffset.UTC).toInstant(); // Wednesday
        Instant result = calculator.subtractWorkingTime(start, Duration.ofDays(3));
        Instant expected = LocalDate.of(2026, 3, 27).atStartOfDay(ZoneOffset.UTC).toInstant(); // Friday
        assertEquals(expected, result);
    }

    @Test
    void testSubtractWorkingTimeWithHoliday() {
        Instant start = LocalDate.of(2026, 3, 27).atStartOfDay(ZoneOffset.UTC).toInstant(); // Friday
        Instant result = calculator.subtractWorkingTime(start, Duration.ofDays(2));
        Instant expected = LocalDate.of(2026, 3, 24).atStartOfDay(ZoneOffset.UTC).toInstant(); // Skips 25th holiday
        assertEquals(expected, result);
    }

    
    // workingTimeBetween tests
    @Test
    void testWorkingTimeBetweenWeekdays() {
        Instant start = LocalDate.of(2026, 3, 30).atStartOfDay(ZoneOffset.UTC).toInstant(); // Monday
        Instant end = LocalDate.of(2026, 4, 2).atStartOfDay(ZoneOffset.UTC).toInstant();   // Thursday
        Duration result = calculator.workingTimeBetween(start, end);
        assertEquals(Duration.ofDays(3), result); // Tue, Wed, Thu
    }

    @Test
    void testWorkingTimeBetweenIncludingWeekend() {
        Instant start = LocalDate.of(2026, 3, 27).atStartOfDay(ZoneOffset.UTC).toInstant(); // Friday
        Instant end = LocalDate.of(2026, 3, 31).atStartOfDay(ZoneOffset.UTC).toInstant();   // Tuesday
        Duration result = calculator.workingTimeBetween(start, end);
        assertEquals(Duration.ofDays(2), result); // Mon, Tue
    }

    @Test
    void testWorkingTimeBetweenWithHoliday() {
        Instant start = LocalDate.of(2026, 3, 24).atStartOfDay(ZoneOffset.UTC).toInstant(); // Tuesday
        Instant end = LocalDate.of(2026, 3, 27).atStartOfDay(ZoneOffset.UTC).toInstant();   // Friday
        Duration result = calculator.workingTimeBetween(start, end);
        assertEquals(Duration.ofDays(2), result); // Tue, Thu (Wed is holiday)
    }
    
}
