package pro.taskana.common.internal.configuration.parser;

import static org.assertj.core.api.Assertions.*;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import pro.taskana.common.api.exceptions.SystemException;
import pro.taskana.common.internal.configuration.TaskanaProperty;

class MapPropertyParserTest {

  private final MapPropertyParser parser = new MapPropertyParser();

  private static class ParserFields {
    @TaskanaProperty("my.map")
    Map<String, Integer> stringIntegerMap;

    String plainString;
  }

  private Field getField(String name) throws NoSuchFieldException {
    return ParserFields.class.getDeclaredField(name);
  }

  @Test
  void shouldParseMapFromProperties() throws Exception {
    Field field = getField("stringIntegerMap");
    TaskanaProperty annotation = field.getAnnotation(TaskanaProperty.class);

    Map<String, String> properties =
        Map.of(
            "my.map.one", "1",
            "my.map.two", "2");

    Optional<Map<?, ?>> result = parser.parse(properties, ",", field, annotation);

    assertThat(result).isPresent();

    @SuppressWarnings("unchecked")
    Map<String, Integer> parsedMap = (Map<String, Integer>) result.get();

    assertThat(parsedMap)
        .containsEntry("one", 1)
        .containsEntry("two", 2);
  }

  @Test
  void shouldReturnEmptyWhenNoMatchingPropertiesExist() throws Exception {
    Field field = getField("stringIntegerMap");
    TaskanaProperty annotation = field.getAnnotation(TaskanaProperty.class);

    Map<String, String> properties = Map.of("other.map.one", "1");

    assertThat(parser.parse(properties, ",", field, annotation)).isEmpty();
  }

  @Test
  void shouldThrowExceptionWhenFieldIsNotAMap() throws Exception {
    Field field = getField("plainString");

    TaskanaProperty fakeAnnotation =
        new TaskanaProperty() {
          @Override
          public String value() {
            return "plain";
          }

          @Override
          public Class<? extends java.lang.annotation.Annotation> annotationType() {
            return TaskanaProperty.class;
          }
        };

    assertThatThrownBy(() -> parser.parse(Map.of("plain.a", "1"), ",", field, fakeAnnotation))
        .isInstanceOf(SystemException.class)
        .hasMessageContaining("is not a Map");
  }

  @Test
  void parseByStringAndFieldShouldThrowBecauseMapCannotBeNested() throws Exception {
    Field field = getField("stringIntegerMap");

    assertThatThrownBy(() -> parser.parse("anything", ",", field))
        .isInstanceOf(SystemException.class)
        .hasMessageContaining("can't be nested");
  }

  @Test
  void parseByStringAndTypeShouldThrowBecauseMapCannotBeNested() throws Exception {
    Field field = getField("stringIntegerMap");

    assertThatThrownBy(() -> parser.parse("anything", ",", field.getGenericType()))
        .isInstanceOf(SystemException.class)
        .hasMessageContaining("can't be nested");
  }
}