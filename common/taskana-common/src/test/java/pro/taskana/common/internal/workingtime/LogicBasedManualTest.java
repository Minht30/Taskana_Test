package pro.taskana.common.internal.workingtime;

//  COE891 - Logic-Based Testing
//  Group 3 - Section 12
//  Methods tested:
//    1. WorkingTimeCalculatorImpl.isWorkingDay(Instant)
//    2. WorkingTimeCalculatorImpl.isWeekend(Instant)
//    3. WorkingTimeCalculatorImpl.calculateDirection(Duration)
//    4. HolidaySchedule.isHoliday(LocalDate)
//    5. HolidaySchedule.isGermanHoliday(LocalDate)


import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pro.taskana.common.api.LocalTimeInterval;

class LogicBasedManualTest {



    private WorkingTimeCalculatorImpl calculatorNoHolidays;
    private WorkingTimeCalculatorImpl calculatorWithHolidays;
    private HolidaySchedule noHolidaySchedule;
    private HolidaySchedule germanHolidaySchedule;
    private final ZoneId zone = ZoneId.of("Europe/Berlin");

    @BeforeEach
    void setUp() {
        noHolidaySchedule    = new HolidaySchedule(false, false, Collections.emptySet());
        germanHolidaySchedule = new HolidaySchedule(true, false, Collections.emptySet());

        Map<DayOfWeek, Set<LocalTimeInterval>> weekdaySchedule = new HashMap<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            if (day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY) {
                weekdaySchedule.put(day,
                    Set.of(new LocalTimeInterval(LocalTime.of(9, 0), LocalTime.of(17, 0))));
            }
        }

        calculatorNoHolidays   = new WorkingTimeCalculatorImpl(noHolidaySchedule,   weekdaySchedule, zone);
        calculatorWithHolidays = new WorkingTimeCalculatorImpl(germanHolidaySchedule, weekdaySchedule, zone);
    }


    @Test
    @DisplayName("isWorkingDay - TC1a (c1 active, c1=T): weekday + not holiday -> TRUE")
    void isWorkingDay_TC1a_weekdayNotHoliday_returnsTrue() {
        // Monday 2026-03-30: c1=TRUE (Monday IS in schedule), c2=TRUE (not a holiday)
        Instant monday = LocalDate.of(2026, 3, 30).atStartOfDay(zone).toInstant();
        assertThat(calculatorNoHolidays.isWorkingDay(monday)).isTrue();
    }

    @Test
    @DisplayName("isWorkingDay - TC1b (c1 active, c1=F): weekend + not holiday -> FALSE")
    void isWorkingDay_TC1b_weekendNotHoliday_returnsFalse() {
        // Saturday 2026-03-28: c1=FALSE (Saturday NOT in schedule), c2=TRUE (not a holiday)
        Instant saturday = LocalDate.of(2026, 3, 28).atStartOfDay(zone).toInstant();
        assertThat(calculatorNoHolidays.isWorkingDay(saturday)).isFalse();
    }

    @Test
    @DisplayName("isWorkingDay - TC2b (c2 active, c2=F): weekday + IS holiday -> FALSE")
    void isWorkingDay_TC2b_weekdayIsHoliday_returnsFalse() {
        // Christmas 2026-12-25 is a Friday (weekday): c1=TRUE, c2=FALSE (IS a German holiday)
        Instant christmas = LocalDate.of(2026, 12, 25).atStartOfDay(zone).toInstant();
        assertThat(calculatorWithHolidays.isWorkingDay(christmas)).isFalse();
    }

    // Additional boundary: Sunday that is also a holiday (both c1 and c2 false)
    @Test
    @DisplayName("isWorkingDay - Both clauses false: weekend + IS holiday -> FALSE")
    void isWorkingDay_weekendAndHoliday_returnsFalse() {
        // Easter Sunday 2026-03-29: c1=FALSE (Sunday), c2=FALSE (IS a holiday)
        Instant easterSunday = LocalDate.of(2026, 3, 29).atStartOfDay(zone).toInstant();
        assertThat(calculatorWithHolidays.isWorkingDay(easterSunday)).isFalse();
    }



    @Test
    @DisplayName("isWeekend - TC3a (c1 active, c1=T): Saturday -> TRUE")
    void isWeekend_TC3a_saturday_returnsTrue() {
        // Saturday 2026-03-28: c1=TRUE (Saturday), c2=FALSE (not Sunday)
        Instant saturday = LocalDate.of(2026, 3, 28).atStartOfDay(zone).toInstant();
        assertThat(calculatorNoHolidays.isWeekend(saturday)).isTrue();
    }

    @Test
    @DisplayName("isWeekend - TC3b (c1 active, c1=F): weekday -> FALSE")
    void isWeekend_TC3b_weekday_returnsFalse() {
        // Monday 2026-03-30: c1=FALSE (not Saturday), c2=FALSE (not Sunday)
        Instant monday = LocalDate.of(2026, 3, 30).atStartOfDay(zone).toInstant();
        assertThat(calculatorNoHolidays.isWeekend(monday)).isFalse();
    }

    @Test
    @DisplayName("isWeekend - TC4a (c2 active, c2=T): Sunday -> TRUE")
    void isWeekend_TC4a_sunday_returnsTrue() {
        // Sunday 2026-03-29: c1=FALSE (not Saturday), c2=TRUE (Sunday)
        Instant sunday = LocalDate.of(2026, 3, 29).atStartOfDay(zone).toInstant();
        assertThat(calculatorNoHolidays.isWeekend(sunday)).isTrue();
    }

    // Additional boundary: Friday (last weekday before weekend)
    @Test
    @DisplayName("isWeekend - Friday (boundary): -> FALSE")
    void isWeekend_friday_returnsFalse() {
        Instant friday = LocalDate.of(2026, 4, 3).atStartOfDay(zone).toInstant();
        assertThat(calculatorNoHolidays.isWeekend(friday)).isFalse();
    }

    @Test
    @DisplayName("calculateDirection - TC5a (c1=T): negative duration -> exception (guard fires)")
    void calculateDirection_TC5a_negativeDuration_throwsException() {
        // Negative duration triggers the guard before calculateDirection can
        // return -1; the exception confirms the negative-branch is reached.
        Instant monday = LocalDate.of(2026, 3, 30).atStartOfDay(zone).toInstant();
        assertThatThrownBy(
                () -> calculatorNoHolidays.addWorkingTime(monday, Duration.ofMillis(-1)))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("calculateDirection - TC5b (c1=F): positive duration -> result is after start")
    void calculateDirection_TC5b_positiveDuration_movesForward() {
        // Positive duration: the calculator should move the instant forward.
        Instant monday9am = LocalDate.of(2026, 3, 30).atStartOfDay(zone)
                               .withHour(9).toInstant();
        Instant result = calculatorNoHolidays.addWorkingTime(monday9am, Duration.ofHours(1));
        assertThat(result).isAfter(monday9am);
    }

    @Test
    @DisplayName("calculateDirection - TC5c (boundary): zero duration -> same instant returned")
    void calculateDirection_TC5c_zeroDuration_returnsSameInstant() {
        // Duration.ZERO is non-negative; the method should return the same point in time.
        Instant monday9am = LocalDate.of(2026, 3, 30).atStartOfDay(zone)
                               .withHour(9).toInstant();
        Instant result = calculatorNoHolidays.addWorkingTime(monday9am, Duration.ZERO);
        assertThat(result).isEqualTo(monday9am);
    }


    @Test
    @DisplayName("isHoliday - TC6a (c1 active, c1=T): German holiday, no custom -> TRUE")
    void isHoliday_TC6a_germanHolidayNoCustom_returnsTrue() {
        // New Year 2026-01-01: German holidays enabled, is a German holiday (c1=T),
        // no custom holiday defined for this date (c2=F)
        HolidaySchedule schedule = new HolidaySchedule(true, false, Collections.emptySet());
        assertThat(schedule.isHoliday(LocalDate.of(2026, 1, 1))).isTrue();
    }

    @Test
    @DisplayName("isHoliday - TC6b (c1 active, c1=F): not German holiday, no custom -> FALSE")
    void isHoliday_TC6b_notGermanHolidayNoCustom_returnsFalse() {
        // 2026-03-16 (Monday): German holidays enabled but this date is not a holiday (c1=F),
        // no custom holidays defined (c2=F)
        HolidaySchedule schedule = new HolidaySchedule(true, false, Collections.emptySet());
        assertThat(schedule.isHoliday(LocalDate.of(2026, 3, 16))).isFalse();
    }

    @Test
    @DisplayName("isHoliday - TC7a (c2 active, c2=T): not German holiday, IS custom -> TRUE")
    void isHoliday_TC7a_notGermanHolidayIsCustom_returnsTrue() {
        // German holidays DISABLED (c1 always false); custom holiday set to March 15
        // 2026-03-15: c1=F (German off), c2=T (matches custom holiday)
        pro.taskana.common.api.CustomHoliday customHoliday =
            pro.taskana.common.api.CustomHoliday.of(15, 3); // day=15, month=3
        HolidaySchedule schedule =
            new HolidaySchedule(false, false, Set.of(customHoliday));
        assertThat(schedule.isHoliday(LocalDate.of(2026, 3, 15))).isTrue();
    }

    @Test
    @DisplayName("isHoliday - Both clauses true: German holiday AND custom holiday -> TRUE")
    void isHoliday_bothClausesTrue_returnsTrue() {
        // New Year (German holiday) AND also added as custom holiday
        // This tests the case where both c1 and c2 are true simultaneously
        pro.taskana.common.api.CustomHoliday newYearCustom =
            pro.taskana.common.api.CustomHoliday.of(1, 1);
        HolidaySchedule schedule =
            new HolidaySchedule(true, false, Set.of(newYearCustom));
        assertThat(schedule.isHoliday(LocalDate.of(2026, 1, 1))).isTrue();
    }


    @Test
    @DisplayName("isGermanHoliday - TC8a (c1 active, c1=T): Corpus Christi enabled + IS CC date -> TRUE")
    void isGermanHoliday_TC8a_corpusChristiEnabledAndIsDate_returnsTrue() {
        // c1=TRUE (corpusChristi enabled), c2=TRUE (June 15, 2026 IS Corpus Christi)
        HolidaySchedule schedule = new HolidaySchedule(true, true); // second param = corpusChristi
        assertThat(schedule.isGermanHoliday(LocalDate.of(2026, 6, 15))).isTrue();
    }

    @Test
    @DisplayName("isGermanHoliday - TC8b (c1 active, c1=F): Corpus Christi DISABLED + IS CC date -> FALSE")
    void isGermanHoliday_TC8b_corpusChristiDisabledButIsDate_returnsFalse() {
        // c1=FALSE (corpusChristi disabled), c2=TRUE (June 15, 2026 IS Corpus Christi)
        // With Corpus Christi disabled, that specific date should NOT be treated as a holiday
        HolidaySchedule schedule = new HolidaySchedule(true, false); // German on, CC off
        assertThat(schedule.isGermanHoliday(LocalDate.of(2026, 6, 15))).isFalse();
    }

    @Test
    @DisplayName("isGermanHoliday - TC9b (c2 active, c2=F): Corpus Christi enabled + NOT CC date -> other holidays still work")
    void isGermanHoliday_TC9b_corpusChristiEnabledButNotCCDate_checkNormalHoliday() {
        // c1=TRUE (enabled), c2=FALSE (June 16 is NOT Corpus Christi)
        // June 16 is just a normal day, so the CC predicate contributes FALSE
        // We verify it returns false for the CC clause specifically
        HolidaySchedule schedule = new HolidaySchedule(true, true);
        assertThat(schedule.isGermanHoliday(LocalDate.of(2026, 6, 16))).isFalse();
    }

    // Fixed German holidays: single-clause predicates — PC/CC/CACC all coincide.
    // These form the baseline truth for all other holiday tests.

    @Test
    @DisplayName("isGermanHoliday - Fixed: New Year (Jan 1) -> TRUE")
    void isGermanHoliday_newYear_returnsTrue() {
        assertThat(germanHolidaySchedule.isGermanHoliday(LocalDate.of(2026, 1, 1))).isTrue();
    }

    @Test
    @DisplayName("isGermanHoliday - Fixed: Labour Day (May 1) -> TRUE")
    void isGermanHoliday_labourDay_returnsTrue() {
        assertThat(germanHolidaySchedule.isGermanHoliday(LocalDate.of(2026, 5, 1))).isTrue();
    }

    @Test
    @DisplayName("isGermanHoliday - Fixed: German Unity Day (Oct 3) -> TRUE")
    void isGermanHoliday_unityDay_returnsTrue() {
        assertThat(germanHolidaySchedule.isGermanHoliday(LocalDate.of(2026, 10, 3))).isTrue();
    }

    @Test
    @DisplayName("isGermanHoliday - Easter-based: Good Friday (2 days before Easter) -> TRUE")
    void isGermanHoliday_goodFriday2026_returnsTrue() {
        // Easter Sunday 2026 = April 5; Good Friday = April 3
        assertThat(germanHolidaySchedule.isGermanHoliday(LocalDate.of(2026, 4, 3))).isTrue();
    }

    @Test
    @DisplayName("isGermanHoliday - Easter-based: Easter Monday (1 day after Easter) -> TRUE")
    void isGermanHoliday_easterMonday2026_returnsTrue() {
        // Easter Monday 2026 = April 6
        assertThat(germanHolidaySchedule.isGermanHoliday(LocalDate.of(2026, 4, 6))).isTrue();
    }

    @Test
    @DisplayName("isGermanHoliday - Non-holiday ordinary day -> FALSE")
    void isGermanHoliday_ordinaryDay_returnsFalse() {
        // 2026-03-16 is a regular Monday — not a German holiday
        assertThat(germanHolidaySchedule.isGermanHoliday(LocalDate.of(2026, 3, 16))).isFalse();
    }
}
