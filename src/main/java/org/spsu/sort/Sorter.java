package org.spsu.sort;

import java.util.List;

/**
 * Контракт сортировщика коллекций.
 *
 * @param <T> тип элементов
 */
public interface Sorter<T> {

    /**
     * Сортирует массив in-place.
     *
     * @param array массив (может быть пустым или null)
     */
    void sort(T[] array);

    /**
     * Сортирует список in-place.
     *
     * @param list список (может быть пустым или null)
     */
    void sort(List<T> list);
}