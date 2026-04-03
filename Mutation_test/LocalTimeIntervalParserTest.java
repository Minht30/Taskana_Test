package pro.taskana.common.internal.configuration.parser;

import static org.assertj.core.api.Assertions.*;

import java.time.LocalTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import pro.taskana.common.api.LocalTimeInterval;
import pro.taskana.common.api.exceptions.SystemException;

class LocalTimeIntervalParserTest {

  private final LocalTimeIntervalParser parser = new LocalTimeIntervalParser();

  @Test
  void shouldParseLocalTimeInterval() {
    Optional<LocalTimeInterval> result =
        parser.parse("08:00-12:00", ",", LocalTimeInterval.class);

    assertThat(result).isPresent();
    assertThat(result.get().getBegin()).isEqualTo(LocalTime.of(8, 0));
    assertThat(result.get().getEnd()).isEqualTo(LocalTime.of(12, 0));
  }

  @Test
  void shouldConvertMidnightEndToLocalTimeMax() {
    Optional<LocalTimeInterval> result =
        parser.parse("08:00-00:00", ",", LocalTimeInterval.class);

    assertThat(result).isPresent();
    assertThat(result.get().getBegin()).isEqualTo(LocalTime.of(8, 0));
    assertThat(result.get().getEnd()).isEqualTo(LocalTime.MAX);
  }

  @Test
  void shouldTrimPartsWhenParsingLocalTimeInterval() {
    Optional<LocalTimeInterval> result =
        parser.parse(" 08:00 - 12:00 ", ",", LocalTimeInterval.class);

    assertThat(result).isPresent();
    assertThat(result.get().getBegin()).isEqualTo(LocalTime.of(8, 0));
    assertThat(result.get().getEnd()).isEqualTo(LocalTime.of(12, 0));
  }

  @Test
  void shouldThrowSystemExceptionForWrongFormat() {
    assertThatThrownBy(() -> parser.parse("08:00", ",", LocalTimeInterval.class))
        .isInstanceOf(SystemException.class);
  }

  @Test
  void shouldReturnEmptyForNullValue() {
    assertThat(parser.parse(null, ",", LocalTimeInterval.class)).isEmpty();
  }
}