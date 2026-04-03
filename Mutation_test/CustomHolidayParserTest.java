package pro.taskana.common.internal.configuration.parser;

import static org.assertj.core.api.Assertions.*;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import pro.taskana.common.api.CustomHoliday;
import pro.taskana.common.api.exceptions.WrongCustomHolidayFormatException;

class CustomHolidayParserTest {

  private final CustomHolidayParser parser = new CustomHolidayParser();

  @Test
  void shouldParseValidCustomHoliday() {
    Optional<CustomHoliday> result = parser.parse("1.5", ",", CustomHoliday.class);

    assertThat(result).contains(CustomHoliday.of(1, 5));
  }

  @Test
  void shouldTrimPartsWhenParsingCustomHoliday() {
    Optional<CustomHoliday> result = parser.parse(" 1 . 5 ", ",", CustomHoliday.class);

    assertThat(result).contains(CustomHoliday.of(1, 5));
  }

  @Test
  void shouldThrowExceptionForWrongCustomHolidayFormat() {
    assertThatThrownBy(() -> parser.parse("1.5.2024", ",", CustomHoliday.class))
        .isInstanceOf(WrongCustomHolidayFormatException.class);
  }

  @Test
  void shouldThrowExceptionForMissingPart() {
    assertThatThrownBy(() -> parser.parse("1", ",", CustomHoliday.class))
        .isInstanceOf(WrongCustomHolidayFormatException.class);
  }

  @Test
  void shouldReturnEmptyForNullValue() {
    assertThat(parser.parse(null, ",", CustomHoliday.class)).isEmpty();
  }
}