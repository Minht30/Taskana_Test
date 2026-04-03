import org.junit.jupiter.api.Test;

class SimpleParserTest {

  @Test
  void shouldParseLong() {
    SimpleParser<Long> parser = new SimpleParser<>(Long.class, Long::parseLong);

    Optional<Long> result = parser.parse("1234567890", ",", Long.class);

    assertThat(result).contains(1234567890L);
  }

  @Test
  void shouldParseDouble() {
    SimpleParser<Double> parser = new SimpleParser<>(Double.class, Double::parseDouble);

    Optional<Double> result = parser.parse("3.14159", ",", Double.class);

    assertThat(result).contains(3.14159);
  }

  @Test
  void shouldParseBoolean() {
    SimpleParser<Boolean> parser = new SimpleParser<>(Boolean.class, Boolean::parseBoolean);

    Optional<Boolean> resultTrue = parser.parse("true", ",", Boolean.class);
    Optional<Boolean> resultFalse = parser.parse("false", ",", Boolean.class);

    assertThat(resultTrue).contains(true);
    assertThat(resultFalse).contains(false);
  }

  @Test
  void shouldParseString() {
    SimpleParser<String> parser = new SimpleParser<>(String.class, Function.identity());

    Optional<String> result = parser.parse("Hello, World!", ",", String.class);

    assertThat(result).contains("Hello, World!");
  }
}
