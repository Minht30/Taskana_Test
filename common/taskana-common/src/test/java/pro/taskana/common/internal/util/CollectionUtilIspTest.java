package pro.taskana.common.internal.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.Test;

class CollectionUtilIspTest {

  @Test
  void should_SplitListIntoChunks_When_CallingPartitionBasedOnSize() {
    List<Integer> listWith1000Entries =
        IntStream.rangeClosed(1, 1000).boxed().collect(Collectors.toList());
    assertThat(listWith1000Entries).hasSize(1000);
    Collection<List<Integer>> partitions =
        CollectionUtil.partitionBasedOnSize(listWith1000Entries, 100);
    assertThat(partitions).hasSize(10);
  }
  
  @Test
    void isCollectionEmpty() {
        List<Integer> emptyList = List.of();
        Collection<List<Integer>> partitions = CollectionUtil.partitionBasedOnSize(emptyList, 5);
        assertThat(partitions).isEmpty();
    }

    @Test
    void SingleElement() {
        List<Integer> list = List.of(7);
        Collection<List<Integer>> partitions = CollectionUtil.partitionBasedOnSize(list, 5);
        assertThat(partitions).hasSize(1);
        assertThat(partitions.iterator().next()).containsExactly(7);
    }

    @Test
    void ExactMultiple() {
        List<Integer> list = IntStream.rangeClosed(1, 10).boxed().toList();
        Collection<List<Integer>> partitions = CollectionUtil.partitionBasedOnSize(list, 5);
        assertThat(partitions).hasSize(2);
        assertThat(partitions).allMatch(chunk -> chunk.size() == 5);
    }

    @Test
    void NotExactMultiple() {
        List<Integer> list = IntStream.rangeClosed(1, 12).boxed().toList();
        Collection<List<Integer>> partitions = CollectionUtil.partitionBasedOnSize(list, 5);
        assertThat(partitions).hasSize(3);
        Iterator<List<Integer>> it = partitions.iterator();
        assertThat(it.next()).hasSize(5);
        assertThat(it.next()).hasSize(5);
        assertThat(it.next()).hasSize(2);
    }

    @Test
    void SizeLargerThanCollection() {
        List<Integer> list = IntStream.rangeClosed(1, 5).boxed().toList();
        Collection<List<Integer>> partitions = CollectionUtil.partitionBasedOnSize(list, 10);
        assertThat(partitions).hasSize(1);
        assertThat(partitions.iterator().next()).hasSize(5);
    }

    @Test
    void SizeIsOne() {
        List<Integer> list = IntStream.rangeClosed(1, 3).boxed().toList();
        Collection<List<Integer>> partitions = CollectionUtil.partitionBasedOnSize(list, 1);
        assertThat(partitions).hasSize(3);
        assertThat(partitions).allMatch(chunk -> chunk.size() == 1);
    }

    @Test
    void SizeIsZero() {
        List<Integer> list = List.of(1, 2, 3);
        assertThatThrownBy(() -> CollectionUtil.partitionBasedOnSize(list, 0))
            .isInstanceOf(ArithmeticException.class);
    }

    @Test
    void SizeIsNegative() {
        List<Integer> list = List.of(1, 2, 3);
        assertThatThrownBy(() -> CollectionUtil.partitionBasedOnSize(list, -1))
            .isInstanceOf(ArithmeticException.class);
    }

  
}
