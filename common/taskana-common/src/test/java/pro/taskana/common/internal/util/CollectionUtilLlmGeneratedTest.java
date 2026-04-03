package pro.taskana.common.internal.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class CollectionUtilLlmGeneratedTest {

  @Test
  void shouldSplitInputIntoExpectedNumberOfChunks() {
    List<Integer> input = IntStream.rangeClosed(1, 1000).boxed().collect(Collectors.toList());

    Collection<List<Integer>> partitions = CollectionUtil.partitionBasedOnSize(input, 100);

    assertThat(partitions).hasSize(10);
  }

  @Test
  void shouldReturnEmptyPartitionCollectionForEmptyInput() {
    Collection<List<Integer>> partitions = CollectionUtil.partitionBasedOnSize(List.of(), 5);

    assertThat(partitions).isEmpty();
  }

  @Test
  void shouldThrowArithmeticExceptionWhenSizeIsZero() {
    assertThatThrownBy(() -> CollectionUtil.partitionBasedOnSize(List.of(1, 2, 3), 0))
        .isInstanceOf(ArithmeticException.class);
  }
}

