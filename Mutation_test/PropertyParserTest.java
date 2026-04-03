package pro.taskana.common.internal.configuration.parser;

import static org.assertj.core.api.Assertions.*;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import pro.taskana.common.api.CustomHoliday;
import pro.taskana.common.api.exceptions.SystemException;
import pro.taskana.common.internal.configuration.TaskanaProperty;

class PropertyParserTest {

  private enum TestEnum {
    FIRST
  }

  private static class ParserFields {
    Integer integerField;
    String stringField;
    List<Integer> integerList;
    TestEnum enumField;
  }

  private Field getField(String name) throws NoSuchFieldException {
    return ParserFields.class.getDeclaredField(name);
  }

  @Test
  void shouldReturnSimpleParserForInteger() {
    assertThat(PropertyParser.getPropertyParser(Integer.class))
        .isInstanceOf(SimpleParser.class);
  }

  @Test
  void shouldReturnEnumPropertyParserForEnum() {
    assertThat(PropertyParser.getPropertyParser(TestEnum.class))
        .isInstanceOf(EnumPropertyParser.class);
  }

  @Test
  void shouldReturnCustomHolidayParser() {
    assertThat(PropertyParser.getPropertyParser(CustomHoliday.class))
        .isInstanceOf(CustomHolidayParser.class);
  }

  @Test
  void shouldThrowExceptionForUnsupportedClass() {
    assertThatThrownBy(() -> PropertyParser.getPropertyParser(Double.class))
        .isInstanceOf(SystemException.class)
        .hasMessageContaining("No PropertyParser configured");
  }

  @Test
  void defaultParseUsingFieldShouldWork() throws Exception {
    Field field = getField("integerField");
    PropertyParser<?> parser = PropertyParser.getPropertyParser(Integer.class);

    Optional<?> result = parser.parse("12", ",", field);

    assertThat(result).isPresent();
    assertThat(result.get()).isEqualTo(12);
  }

  @Test
  void defaultParseUsingFieldShouldFailForIncompatibleField() throws Exception {
    Field field = getField("stringField");
    PropertyParser<?> parser = PropertyParser.getPropertyParser(Integer.class);

    assertThatThrownBy(() -> parser.parse("12", ",", field))
        .isInstanceOf(SystemException.class)
        .hasMessageContaining("not compatible");
  }
  @Test
  void defaultParseUsingPropertiesShouldWork() throws Exception {
    Field field = getField("integerField");

    TaskanaProperty annotation =
        new TaskanaProperty() {
          @Override
          public String value() {
            return "my.int";
          }

          @Override
          public Class<? extends java.lang.annotation.Annotation> annotationType() {
            return TaskanaProperty.class;
          }
        };

    PropertyParser<?> parser = PropertyParser.getPropertyParser(Integer.class);

    Optional<?> result = parser.parse(Map.of("my.int", "12"), ",", field, annotation);

    assertThat(result).isPresent();
    assertThat(result.get()).isEqualTo(12);
  }
}