package pro.taskana.common.internal.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class EnumUtilLlmGeneratedTest {

  private enum Color {
    RED,
    GREEN,
    BLUE
  }

  @Test
  void shouldThrowExceptionWhenValuesNull() {
    assertThatThrownBy(() -> EnumUtil.allValuesExceptFor((Color[]) null))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("values must be present");
  }

  @Test
  void shouldThrowExceptionWhenValuesEmpty() {
    assertThatThrownBy(() -> EnumUtil.allValuesExceptFor())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("values must be present");
  }

  @Test
  void shouldReturnAllExceptGivenValues() {
    Color[] result = EnumUtil.allValuesExceptFor(Color.RED, Color.BLUE);
    assertThat(result).containsExactly(Color.GREEN);
  }
}

