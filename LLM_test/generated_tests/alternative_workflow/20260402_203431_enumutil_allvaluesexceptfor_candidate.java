import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

enum Color {
    RED, GREEN, BLUE
}

public class EnumUtilTest {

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
    void shouldReturnAllExceptSingleValue() {
        Color[] result = EnumUtil.allValuesExceptFor(Color.RED);
        assertThat(result).containsExactlyInAnyOrder(Color.GREEN, Color.BLUE);
    }

    @Test
    void shouldReturnAllExceptSubset() {
        Color[] result = EnumUtil.allValuesExceptFor(Color.RED, Color.BLUE);
        assertThat(result).containsExactly(Color.GREEN);
    }

    @Test
    void shouldReturnEmptyWhenAllValuesExcluded() {
        Color[] result = EnumUtil.allValuesExceptFor(Color.RED, Color.GREEN, Color.BLUE);
        assertThat(result).isEmpty();
    }

    @Test
    void shouldIgnoreDuplicatesInInput() {
        Color[] result = EnumUtil.allValuesExceptFor(Color.RED, Color.RED);
        assertThat(result).containsExactlyInAnyOrder(Color.GREEN, Color.BLUE);
    }

    @Test
    void shouldReturnAllWhenNoValuesExcluded() {
        Color[] result = EnumUtil.allValuesExceptFor(Color.RED, Color.GREEN, Color.BLUE);
        assertThat(result).containsExactlyInAnyOrder(Color.RED, Color.GREEN, Color.BLUE);
    }

    @Test
    void shouldReturnAllWhenSingleValueExcluded() {
        Color[] result = EnumUtil.allValuesExceptFor(Color.RED);
        assertThat(result).containsExactlyInAnyOrder(Color.GREEN, Color.BLUE);
    }

    @Test
    void shouldReturnAllWhenMultipleValuesExcluded() {
        Color[] result = EnumUtil.allValuesExceptFor(Color.RED, Color.GREEN);
        assertThat(result).containsExactlyInAnyOrder(Color.BLUE);
    }

    @Test
    void shouldReturnAllWhenAllValuesAreExcluded() {
        Color[] result = EnumUtil.allValuesExceptFor(Color.RED, Color.GREEN, Color.BLUE);
        assertThat(result).isEmpty();
    }

    @Test
    void shouldReturnEmptyArrayWhenNoValuesProvided() {
        Color[] result = EnumUtil.allValuesExceptFor();
        assertThat(result).isEmpty();
    }
}
