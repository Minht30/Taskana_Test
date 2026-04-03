package pro.taskana.common.internal.configuration.parser;

import static org.assertj.core.api.Assertions.*;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import pro.taskana.common.api.exceptions.SystemException;

class SimpleParserTest {

  @Test
  void shouldParseInteger() {
    SimpleParser<Integer> parser = new SimpleParser<>(Integer.class, Integer::parseInt);

    Optional<Integer> result = parser.parse("42", ",", Integer.class);

    assertThat(result).contains(42);
  }

  @Test
  void shouldReturnEmptyForNullValue() {
    SimpleParser<Integer> parser = new SimpleParser<>(Integer.class, Integer::parseInt);

    assertThat(parser.parse(null, ",", Integer.class)).isEmpty();
  }

  @Test
  void shouldThrowExceptionWhenTargetTypeDoesNotMatch() {
    SimpleParser<Integer> parser = new SimpleParser<>(Integer.class, Integer::parseInt);

    assertThatThrownBy(() -> parser.parse("42", ",", String.class))
        .isInstanceOf(SystemException.class)
        .hasMessageContaining("is not a");
  }

  @Test
  void splitStringAndTrimElementsShouldSplitTrimAndRemoveEmptyValues() {
    assertThat(SimpleParser.splitStringAndTrimElements(" a , , b , c ", ","))
        .containsExactly("a", "", "b", "c");
  }
}