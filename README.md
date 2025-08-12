# Параллельная обобщённая быстрая сортировка

Реализация параллельного QuickSort на базе Fork/Join:
- `Sorter<T>` — интерфейс сортировщика.
- `QuickSortConfig` — конфигурация алгоритма (cutoff, глубина распараллеливания).
- `ParallelQuickSorter<T>` — параллельная реализация QuickSort.
- `ParallelQuickSorts` — утилиты: сортировка произвольной коллекции + in-place для массивов.

Поддерживается сортировка массивов и списков для произвольного типа `T` при наличии `Comparator<? super T>`.

## Описание

Реализована параллельная обобщённая быстрая сортировка (QuickSort) на базе Fork/Join. Метод принимает коллекцию объектов произвольного типа и объект-компаратор, задающий порядок сортировки.

Сценарии:
- In-place сортировка массивов и списков через API сортировщика.
- Сортировка произвольной коллекции с возвратом нового списка (исходная коллекция не модифицируется).

Особенности:
- Параллельное распараллеливание подзадач (ForkJoinPool).
- Порог (cutoff) для мелких подзадач — сортировка вставками.
- Выбор опорного — median-of-three.
- Нестабильная сортировка (порядок равных элементов не гарантируется).

## Быстрый старт

Сборка и тесты:

``./gradlew clean build ./gradlew test
``

## Использование (API)

- Массив (in-place):
```java
import org.spsu.sort.ParallelQuickSorter;
import org.spsu.sort.QuickSortConfig;
import org.spsu.sort.Sorter;
import java.util.Comparator;

public class DemoArray { 
    public static void main(String[] args) { 
        Integer[] data = {5, 2, 9, 1, 5};
        Sorter sorter = new ParallelQuickSorter<>(); 
        sorter.sort(data);
    } 
}
```

- Список (in-place):
```java
import org.spsu.sort.ParallelQuickSorter;
import org.spsu.sort.Sorter;
import java.util.*;

public class DemoList { 
    public static void main(String[] args) { 
        Listwords = new ArrayList<>(List.of("bbb", "a", "cc", "dddd"));
        Sorter sorter = new ParallelQuickSorter<>(Comparator.comparingInt(String::length));
        sorter.sort(words); 
    } 
}
```

- Произвольная коллекция (возвращает новый список):
```java
import org.spsu.sort.ParallelQuickSorts;
import java.util.*;
public class DemoCollection {
    public static void main(String[] args) { 
        Collectionchars = List.of('d', 'a', 'c', 'b'); 
        List sorted = ParallelQuickSorts.sort(chars, Comparator.naturalOrder()); 
    } 
}
```

## Рекомендации по производительности
- Подбирать cutoff экспериментально (лучше 16–64).
- Ограничивать глубину распараллеливания от числа ядер (например, ~2 × log2(P)).
- Для очень маленьких входов параллельная версия может быть медленнее.

## Ограничения
- Сортировка нестабильна (как у классического QuickSort).
- В худшем случае возможна деградация, но median-of-three снижает риск дисбаланса разбиений.
