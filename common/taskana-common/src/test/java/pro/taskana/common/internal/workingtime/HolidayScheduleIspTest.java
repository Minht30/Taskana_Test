package pro.taskana.common.internal.workingtime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;


import java.time.LocalDate;
import java.time.DateTimeException;

import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pro.taskana.common.api.CustomHoliday;

/** Test for the HolidaySchedule. */
class HolidayScheduleIspTest {

    private HolidaySchedule holidaySchedule;
    
    private HolidaySchedule holidayScheduleGerman;
    private HolidaySchedule holidayScheduleCustom;

    @BeforeEach
    void setUp() {
        // German holidays enabled, Corpus Christi enabled
        holidayScheduleGerman = new HolidaySchedule(true, true);
        // Only custom holidays, German holidays disabled
        holidayScheduleCustom = new HolidaySchedule(false, false, Set.of(CustomHoliday.of(15, 3)));
    }

    // Tests for isHoliday()
    @Test
    void shouldReturnTrueForGermanFixedHoliday() {
        LocalDate newYear = LocalDate.of(2026, 1, 1); // New Year
        assertThat(holidayScheduleGerman.isHoliday(newYear)).isTrue();
    }

    @Test
    void shouldReturnFalseForGermanHolidayWhenDisabled() {
        LocalDate newYear = LocalDate.of(2026, 1, 1);
        assertThat(holidayScheduleCustom.isHoliday(newYear)).isFalse();
    }

    @Test
    void shouldReturnTrueForEasterRelatedHoliday() {
        LocalDate easterMonday2026 = LocalDate.of(2026, 4, 6); // Easter Monday
        assertThat(holidayScheduleGerman.isHoliday(easterMonday2026)).isTrue();
    }

    @Test
    void shouldReturnTrueForCorpusChristiWhenEnabled() {
        LocalDate corpusChristi2026 = LocalDate.of(2026, 6, 15); // 60 days after Easter Sunday
        assertThat(holidayScheduleGerman.isHoliday(corpusChristi2026)).isTrue();
    }

    @Test
    void shouldReturnFalseForCorpusChristiWhenDisabled() {
        LocalDate corpusChristi2026 = LocalDate.of(2026, 6, 15);
        HolidaySchedule schedule = new HolidaySchedule(true, false);
        assertThat(schedule.isHoliday(corpusChristi2026)).isFalse();
    }

    @Test
    void shouldReturnTrueForCustomHoliday() {
        LocalDate custom = LocalDate.of(2026, 3, 15);
        assertThat(holidayScheduleCustom.isHoliday(custom)).isTrue();
    }

    @Test
    void shouldReturnFalseForNonHoliday() {
        LocalDate normalDay = LocalDate.of(2026, 3, 16);
        assertThat(holidayScheduleGerman.isHoliday(normalDay)).isFalse();
    }

    // Tests for isGermanHoliday()

    // Fixed-date German holidays
    @Test
    void shouldReturnTrueForNewYear() {
        assertThat(holidayScheduleGerman.isGermanHoliday(LocalDate.of(2026, 1, 1))).isTrue();
    }

    @Test
    void shouldReturnTrueForLabourDay() {
        assertThat(holidayScheduleGerman.isGermanHoliday(LocalDate.of(2026, 5, 1))).isTrue();
    }

    @Test
    void shouldReturnTrueForUnityDay() {
        assertThat(holidayScheduleGerman.isGermanHoliday(LocalDate.of(2026, 10, 3))).isTrue();
    }

    @Test
    void shouldReturnTrueForChristmasDays() {
        assertThat(holidayScheduleGerman.isGermanHoliday(LocalDate.of(2026, 12, 25))).isTrue();
        assertThat(holidayScheduleGerman.isGermanHoliday(LocalDate.of(2026, 12, 26))).isTrue();
    }

    // Easter-based holidays
    @Test
    void shouldReturnTrueForGoodFriday() {
        assertThat(holidayScheduleGerman.isGermanHoliday(LocalDate.of(2026, 4, 3))).isTrue();
    }

    @Test
    void shouldReturnTrueForEasterSunday() {
        assertThat(holidayScheduleGerman.isGermanHoliday(LocalDate.of(2026, 4, 5))).isTrue();
    }

    @Test
    void shouldReturnTrueForEasterMonday() {
        assertThat(holidayScheduleGerman.isGermanHoliday(LocalDate.of(2026, 4, 6))).isTrue();
    }

    @Test
    void shouldReturnTrueForAscensionDay() {
        assertThat(holidayScheduleGerman.isGermanHoliday(LocalDate.of(2026, 5, 14))).isTrue();
    }

    @Test
    void shouldReturnTrueForWhitMonday() {
        assertThat(holidayScheduleGerman.isGermanHoliday(LocalDate.of(2026, 5, 25))).isTrue();
    }

    // Leap year Easter Monday
    @Test
    void shouldReturnTrueForLeapYearEasterMonday() {
        assertThat(holidayScheduleGerman.isGermanHoliday(LocalDate.of(2024, 4, 1))).isTrue();
    }

    // Invalid/nonexistent date
    @Test
    void shouldThrowForInvalidDate() {
        assertThrows(DateTimeException.class, () -> LocalDate.of(2026, 2, 30));
    }
}
