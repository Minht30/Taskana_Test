import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class CollectionUtilTest {

    @Test
    void should_SplitListIntoChunks_When_CallingPartitionBasedOnSize() {
        List<Integer> listWith1000Entries = IntStream.rangeClosed(1, 1000).boxed().collect(Collectors.toList());
        assertThat(listWith1000Entries).hasSize(1000);
        Collection<List<Integer>> partitions = CollectionUtil.partitionBasedOnSize(listWith1000Entries, 100);
        assertThat(partitions).hasSize(10);
    }

    @Test
    void should_ReturnEmptyPartition_When_InputIsEmpty() {
        Collection<List<Integer>> partitions = CollectionUtil.partitionBasedOnSize(List.of(), 5);
        assertThat(partitions).isEmpty();
    }

    @Test
    void Should_SplitSingleElementIntoOneChunk_When_InputHasOneElement() {
        List<Integer> singleElementList = List.of(7);
        Collection<List<Integer>> partitions = CollectionUtil.partitionBasedOnSize(singleElementList, 5);
        assertThat(partitions).hasSize(1);
        assertThat(partitions.iterator().next()).containsExactly(7);
    }

    @Test
    void Should_SplitIntoChunksOfCorrectSize_When_InputIsExactMultiple() {
        List<Integer> list = IntStream.rangeClosed(1, 10).boxed().toList();
        Collection<List<Integer>> partitions = CollectionUtil.partitionBasedOnSize(list, 5);
        assertThat(partitions).hasSize(2);
        assertThat(partitions).allMatch(chunk -> chunk.size() == 5);
    }

    @Test
    void Should_SplitIntoChunksOfCorrectSize_When_InputIsNotExactMultiple() {
        List<Integer> list = IntStream.rangeClosed(1, 12).boxed().toList();
        Collection<List<Integer>> partitions = CollectionUtil.partitionBasedOnSize(list, 5);
        assertThat(partitions).hasSize(3);
        Iterator<List<Integer>> it = partitions.iterator();
        assertThat(It.next()).hasSize(5);
        assertThat(It.next()).hasSize(5);
        assertThat(It.next()).hasSize(2);
    }

    @Test
    void Should_SplitIntoOneChunk_When_InputIsLargerThanSize() {
        List<Integer> list = IntStream.rangeClosed(1, 5).boxed().toList();
        Collection<List<Integer>> partitions = CollectionUtil.partitionBasedOnSize(list, 10);
        assertThat(partitions).hasSize(1);
        assertThat(partitions.iterator().next()).hasSize(5);
    }

    @Test
    void Should_SplitIntoChunksOfOneElement_When_InputIsSmallerThanSize() {
        List<Integer> list = List.of(1, 2, 3);
        Collection<List<Integer>> partitions = CollectionUtil.partitionBasedOnSize(list, 1);
        assertThat(partitions).hasSize(3);
        assertThat(partitions).allMatch(chunk -> chunk.size() == 1);
    }

    @Test
    void Should_ThrowArithmeticException_When_SizeIsZero() {
        List<Integer> list = List.of(1, 2, 3);
        assertThatThrownBy(() -> CollectionUtil.partitionBasedOnSize(list, 0))
            .isInstanceOf(ArithmeticException.class);
    }

    @Test
    void Should_ThrowArithmeticException_When_SizeIsNegative() {
        List<Integer> list = List.of(1, 2, 3);
        assertThatThrownBy(() -> CollectionUtil.partitionBasedOnSize(list, -1))
            .isInstanceOf(ArithmeticException.class);
    }
}
