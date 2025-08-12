// Java
package org.spsu.sort;

import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты утилитного API, принимающего Collection и Comparator.
 */
class ParallelQuickSortsTest {

    @Test
    void sortCollectionOfIntegersAscDesc() {
        Collection<Integer> input = List.of(5, 2, 9, 1, 5);
        List<Integer> asc = ParallelQuickSorts.sort(input, Comparator.naturalOrder());
        List<Integer> desc = ParallelQuickSorts.sort(input, Comparator.<Integer>naturalOrder().reversed());

        assertEquals(List.of(1, 2, 5, 5, 9), asc);
        assertEquals(List.of(9, 5, 5, 2, 1), desc);
        // исходная коллекция не меняется
        assertEquals(List.of(5, 2, 9, 1, 5), new ArrayList<>(input));
    }

    @Test
    void sortCollectionOfStringsByLength() {
        Collection<String> input = List.of("bbb", "a", "cc", "dddd", "ee");
        List<String> sorted = ParallelQuickSorts.sort(input, Comparator.comparingInt(String::length));
        assertEquals(List.of("a", "cc", "ee", "bbb", "dddd"), sorted);
    }

    @Test
    void sortCollectionOfCharsNatural() {
        Collection<Character> input = List.of('d', 'a', 'c', 'b');
        List<Character> sorted = ParallelQuickSorts.sort(input, Comparator.naturalOrder());
        assertEquals(List.of('a', 'b', 'c', 'd'), sorted);
    }

    @Test
    void sortCollectionOfDoubles() {
        Collection<Double> input = List.of(3.14, 2.71, -1.0, 0.0);
        List<Double> sorted = ParallelQuickSorts.sort(input, Comparator.naturalOrder());
        assertEquals(List.of(-1.0, 0.0, 2.71, 3.14), sorted);
    }

    @Test
    void nullSafety() {
        assertThrows(IllegalArgumentException.class, () -> ParallelQuickSorts.sort(null, Comparator.naturalOrder()));
        assertThrows(IllegalArgumentException.class, () -> ParallelQuickSorts.sort(List.of(1, 2, 3), null));
    }
}
