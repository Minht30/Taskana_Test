package pro.taskana.common.internal.configuration.parser;

import static org.assertj.core.api.Assertions.*;

import java.lang.reflect.Field;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import pro.taskana.common.api.exceptions.SystemException;

class EnumPropertyParserTest {

  private final EnumPropertyParser parser = new EnumPropertyParser();

  private enum TestEnum {
    FIRST,
    SECOND
  }

  @Test
  void shouldParseEnumIgnoringCase() {
    Optional<Enum<?>> result = parser.parse("first", ",", TestEnum.class);

    assertThat(result).contains(TestEnum.FIRST);
  }

  @Test
  void shouldParseExactEnumValue() {
    Optional<Enum<?>> result = parser.parse("SECOND", ",", TestEnum.class);

    assertThat(result).contains(TestEnum.SECOND);
  }

  @Test
  void shouldThrowExceptionForInvalidEnumValue() {
    assertThatThrownBy(() -> parser.parse("THIRD", ",", TestEnum.class))
        .isInstanceOf(SystemException.class)
        .hasMessageContaining("Invalid property value");
  }

  @Test
  void shouldThrowExceptionForNonEnumTargetType() {
    assertThatThrownBy(() -> parser.parse("anything", ",", String.class))
        .isInstanceOf(SystemException.class)
        .hasMessageContaining("is not a");
  }

  @Test
  void shouldReturnEmptyForNullValue() {
    assertThat(parser.parse(null, ",", TestEnum.class)).isEmpty();
  }
  @Test
  void shouldValidateEnumField() throws Exception {
    EnumPropertyParser parser = new EnumPropertyParser();

    class TestFields {
      TestEnum enumField;
      String stringField;
    }

    Field enumField = TestFields.class.getDeclaredField("enumField");
    Field stringField = TestFields.class.getDeclaredField("stringField");

    assertThat(parser.validateTargetField(enumField)).isTrue();
    assertThat(parser.validateTargetField(stringField)).isFalse();
  }
}

