package pro.taskana.common.internal.configuration.parser;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

class SimpleParserLlmGeneratedTest {

  @Test
  void shouldParseLongValue() {
    SimpleParser<Long> parser = new SimpleParser<>(Long.class, Long::parseLong);

    Optional<Long> result = parser.parse("1234567890", ",", Long.class);

    assertThat(result).contains(1234567890L);
  }

  @Test
  void shouldParseDoubleValue() {
    SimpleParser<Double> parser = new SimpleParser<>(Double.class, Double::parseDouble);

    Optional<Double> result = parser.parse("3.14159", ",", Double.class);

    assertThat(result).contains(3.14159);
  }

  @Test
  void shouldParseStringValue() {
    SimpleParser<String> parser = new SimpleParser<>(String.class, Function.identity());

    Optional<String> result = parser.parse("Hello", ",", String.class);

    assertThat(result).contains("Hello");
  }
}

