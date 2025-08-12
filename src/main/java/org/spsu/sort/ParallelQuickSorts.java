package org.spsu.sort;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/**
 * Утилиты для параллельной быстрой сортировки,
 * предоставляющие метод, явно принимающий коллекцию и компаратор.
 */
public final class ParallelQuickSorts {

    private ParallelQuickSorts() {
        // utility
    }

    /**
     * Сортирует элементы входной коллекции в порядке, заданном компаратором, и возвращает новый список.
     * Исходная коллекция не модифицируется.
     *
     * @param input      входная коллекция элементов произвольного типа
     * @param comparator объект-компаратор, задающий порядок
     * @param <T>        тип элементов
     * @return новый список с элементами, отсортированными по заданному порядку
     * @throws IllegalArgumentException если comparator == null или input == null
     */
    public static <T> List<T> sort(Collection<T> input, Comparator<? super T> comparator) {
        if (input == null) throw new IllegalArgumentException("Input collection must not be null");
        if (comparator == null) throw new IllegalArgumentException("Comparator must not be null");

        // Копируем в изменяемый список
        List<T> list = new ArrayList<>(input);

        // Используем параллельный QuickSort в ООП-реализации
        Sorter<T> sorter = new ParallelQuickSorter<>(comparator);
        sorter.sort(list);

        return list;
    }

    /**
     * Сортирует массив in-place в порядке, заданном компаратором.
     *
     * @param array      массив для сортировки
     * @param comparator объект-компаратор, задающий порядок
     * @param <T>        тип элементов
     * @throws IllegalArgumentException если comparator == null или array == null
     */
    public static <T> void sortInPlace(T[] array, Comparator<? super T> comparator) {
        if (array == null) throw new IllegalArgumentException("Array must not be null");
        if (comparator == null) throw new IllegalArgumentException("Comparator must not be null");
        Sorter<T> sorter = new ParallelQuickSorter<>(comparator);
        sorter.sort(array);
    }
}