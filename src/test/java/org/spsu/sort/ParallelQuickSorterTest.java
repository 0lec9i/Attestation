package org.spsu.sort;

import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Модульные тесты параллельного QuickSort (массивы и списки).
 */
class ParallelQuickSorterTest {

    @Test
    void emptyAndSingle() {
        Sorter<Integer> sorter = new ParallelQuickSorter<>(Comparator.naturalOrder());

        Integer[] empty = {};
        Integer[] one = {7};
        sorter.sort(empty);
        sorter.sort(one);

        assertArrayEquals(new Integer[]{}, empty);
        assertArrayEquals(new Integer[]{7}, one);
    }

    @Test
    void randomNaturalOrderArray() {
        Sorter<Integer> sorter = new ParallelQuickSorter<>(Comparator.naturalOrder());
        Integer[] a = randomArray(60_000);
        Integer[] b = Arrays.copyOf(a, a.length);

        sorter.sort(a);
        Arrays.sort(b, Comparator.naturalOrder());

        assertArrayEquals(b, a);
    }

    @Test
    void reverseOrderArray() {
        Sorter<Integer> sorter = new ParallelQuickSorter<>(Comparator.<Integer>naturalOrder().reversed());
        Integer[] a = randomArray(50_000);
        Integer[] b = Arrays.copyOf(a, a.length);

        sorter.sort(a);
        Arrays.sort(b, Comparator.<Integer>naturalOrder().reversed());

        assertArrayEquals(b, a);
    }

    @Test
    void listSortingWithCustomComparator() {
        Sorter<String> sorter = new ParallelQuickSorter<>(Comparator.comparingInt(String::length));
        List<String> list = new ArrayList<>(List.of("bbb", "a", "cc", "dddd", "ee"));
        List<String> expected = new ArrayList<>(list);
        expected.sort(Comparator.comparingInt(String::length));

        sorter.sort(list);
        assertEquals(expected, list);
    }

    @Test
    void manyDuplicatesAndNegatives() {
        Sorter<Integer> sorter = new ParallelQuickSorter<>(Comparator.naturalOrder());
        Integer[] a = new Integer[40_000];
        Arrays.fill(a, 0);
        for (int i = 0; i < a.length; i += 7) a[i] = -1; // много повторов
        Integer[] b = Arrays.copyOf(a, a.length);

        sorter.sort(a);
        Arrays.sort(b);

        assertArrayEquals(b, a);
    }

    private static Integer[] randomArray(int n) {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        Integer[] a = new Integer[n];
        for (int i = 0; i < n; i++) a[i] = rnd.nextInt(-1_000_000, 1_000_001);
        return a;
    }
}