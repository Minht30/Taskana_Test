package pro.taskana.common.internal.workingtime;

import static org.assertj.core.api.Assertions.*;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;

import org.junit.jupiter.api.Test;
import pro.taskana.common.api.LocalTimeInterval;

class WorkingTimeScheduleIspTest {

    // Helper method to create schedule
    private WorkingTimeSchedule createSchedule(Map<DayOfWeek, Set<LocalTimeInterval>> map) {
        return new WorkingTimeSchedule(map);
    }

    @Test
    void shouldReturnSortedIntervalsWhenUnsortedInput() {
        Set<LocalTimeInterval> intervals = Set.of(
            new LocalTimeInterval(LocalTime.of(13, 0), LocalTime.of(17, 0)),
            new LocalTimeInterval(LocalTime.of(9, 0), LocalTime.of(12, 0))
        );

        WorkingTimeSchedule schedule = createSchedule(Map.of(DayOfWeek.MONDAY, intervals));

        List<LocalTimeInterval> result = new ArrayList<>(schedule.workSlotsFor(DayOfWeek.MONDAY));

        assertThat(result.get(0).getBegin()).isEqualTo(LocalTime.of(9, 0));
        assertThat(result.get(1).getBegin()).isEqualTo(LocalTime.of(13, 0));
    }

    @Test
    void shouldReturnSingleInterval() {
        Set<LocalTimeInterval> intervals = Set.of(
            new LocalTimeInterval(LocalTime.of(9, 0), LocalTime.of(17, 0))
        );

        WorkingTimeSchedule schedule = createSchedule(Map.of(DayOfWeek.MONDAY, intervals));

        assertThat(schedule.workSlotsFor(DayOfWeek.MONDAY)).hasSize(1);
    }

    @Test
    void shouldReturnEmptySetWhenDayNotDefined() {
        WorkingTimeSchedule schedule = createSchedule(Map.of(
            DayOfWeek.MONDAY,
            Set.of(new LocalTimeInterval(LocalTime.of(9, 0), LocalTime.of(17, 0)))
        ));

        assertThat(schedule.workSlotsFor(DayOfWeek.SUNDAY)).isEmpty();
    }

    @Test
    void shouldReturnOnlyRequestedDayIntervals() {
        Map<DayOfWeek, Set<LocalTimeInterval>> map = Map.of(
            DayOfWeek.MONDAY,
            Set.of(new LocalTimeInterval(LocalTime.of(9, 0), LocalTime.of(12, 0))),
            DayOfWeek.TUESDAY,
            Set.of(new LocalTimeInterval(LocalTime.of(13, 0), LocalTime.of(17, 0)))
        );

        WorkingTimeSchedule schedule = createSchedule(map);

        assertThat(schedule.workSlotsFor(DayOfWeek.MONDAY))
            .allMatch(i -> i.getBegin().equals(LocalTime.of(9, 0)));
    }

    @Test
    void shouldKeepOrderWhenAlreadySorted() {
        Set<LocalTimeInterval> intervals = new LinkedHashSet<>();
        intervals.add(new LocalTimeInterval(LocalTime.of(9, 0), LocalTime.of(12, 0)));
        intervals.add(new LocalTimeInterval(LocalTime.of(13, 0), LocalTime.of(17, 0)));

        WorkingTimeSchedule schedule = createSchedule(Map.of(DayOfWeek.MONDAY, intervals));

        List<LocalTimeInterval> result = new ArrayList<>(schedule.workSlotsFor(DayOfWeek.MONDAY));

        assertThat(result.get(0).getBegin()).isEqualTo(LocalTime.of(9, 0));
        assertThat(result.get(1).getBegin()).isEqualTo(LocalTime.of(13, 0));
    }

    @Test
    void shouldReturnImmutableSet() {
        Set<LocalTimeInterval> intervals = Set.of(
            new LocalTimeInterval(LocalTime.of(9, 0), LocalTime.of(17, 0))
        );

        WorkingTimeSchedule schedule = createSchedule(Map.of(DayOfWeek.MONDAY, intervals));

        SortedSet<LocalTimeInterval> result = schedule.workSlotsFor(DayOfWeek.MONDAY);

        assertThatThrownBy(() ->
            result.add(new LocalTimeInterval(LocalTime.of(18, 0), LocalTime.of(19, 0)))
        ).isInstanceOf(UnsupportedOperationException.class);
    }
    
}
