package pro.taskana.common.internal.configuration.parser;

import static org.assertj.core.api.Assertions.*;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import pro.taskana.common.api.exceptions.SystemException;

class CollectionPropertyParserTest {

  private static class ParserFields {
    List<Integer> integerList;
    String plainString;
  }

  private Field getField(String name) throws NoSuchFieldException {
    return ParserFields.class.getDeclaredField(name);
  }

  @Test
  void shouldParseIntegerList() throws Exception {
    CollectionPropertyParser<List<Object>> parser =
        new CollectionPropertyParser<>((Class<List<Object>>) (Class<?>) List.class, ArrayList::new);

    Type type = getField("integerList").getGenericType();
    Optional<List<Object>> result = parser.parse("1, 2, 3", ",", type);

    assertThat(result).isPresent();
    assertThat(result.get()).containsExactly(1, 2, 3);
  }

  @Test
  void shouldIgnoreEmptyTokensAndTrimValues() throws Exception {
    CollectionPropertyParser<List<Object>> parser =
        new CollectionPropertyParser<>((Class<List<Object>>) (Class<?>) List.class, ArrayList::new);

    Type type = getField("integerList").getGenericType();
    Optional<List<Object>> result = parser.parse("1, , 2,   ,3", ",", type);

    assertThat(result).isPresent();
    assertThat(result.get()).containsExactly(1, 2, 3);
  }

  @Test
  void shouldReturnEmptyWhenAllTokensAreBlank() throws Exception {
    CollectionPropertyParser<List<Object>> parser =
        new CollectionPropertyParser<>((Class<List<Object>>) (Class<?>) List.class, ArrayList::new);

    Type type = getField("integerList").getGenericType();
    Optional<List<Object>> result = parser.parse(" ,   , ", ",", type);

    assertThat(result).isEmpty();
  }

  @Test
  void shouldReturnEmptyForNullValue() throws Exception {
    CollectionPropertyParser<List<Object>> parser =
        new CollectionPropertyParser<>((Class<List<Object>>) (Class<?>) List.class, ArrayList::new);

    Type type = getField("integerList").getGenericType();
    assertThat(parser.parse(null, ",", type)).isEmpty();
  }

  @Test
  void shouldThrowExceptionForWrongCollectionTargetType() throws Exception {
    CollectionPropertyParser<List<Object>> parser =
        new CollectionPropertyParser<>((Class<List<Object>>) (Class<?>) List.class, ArrayList::new);

    Type wrongType = getField("plainString").getGenericType();

    assertThatThrownBy(() -> parser.parse("1,2,3", ",", wrongType))
        .isInstanceOf(SystemException.class)
        .hasMessageContaining("is not a");
  }
}