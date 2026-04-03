/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package pro.taskana.common.internal.util;

/*import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;*/
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

enum Color {
    RED, GREEN, BLUE
}

/**
 *
 * @author mustansir
 */
public class EnumUtilIspTest {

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
    
}
