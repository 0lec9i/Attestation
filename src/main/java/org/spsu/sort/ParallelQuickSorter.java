package org.spsu.sort;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;

/**
 * Параллельная реализация быстрой сортировки на основе Fork/Join.
 * <p>Нестабильна. Работает in-place для массивов; для списков использует промежуточный массив.</p>
 *
 * @param <T> тип элементов
 */
public final class ParallelQuickSorter<T> implements Sorter<T> {

    private final Comparator<? super T> comparator;
    private final QuickSortConfig config;

    /**
     * Создаёт сортировщик с указанным компаратором и конфигурацией по умолчанию.
     *
     * @param comparator компаратор порядка (не должен быть null)
     */
    public ParallelQuickSorter(Comparator<? super T> comparator) {
        this(comparator, QuickSortConfig.defaults());
    }

    /**
     * Создаёт сортировщик с явной конфигурацией.
     *
     * @param comparator компаратор порядка (не должен быть null)
     * @param config     параметры алгоритма (не должны быть null)
     */
    public ParallelQuickSorter(Comparator<? super T> comparator, QuickSortConfig config) {
        if (comparator == null) throw new IllegalArgumentException("Comparator must not be null");
        if (config == null) throw new IllegalArgumentException("Config must not be null");
        this.comparator = comparator;
        this.config = config;
    }

    @Override
    public void sort(T[] array) {
        if (array == null || array.length < 2) return;
        ForkJoinPool.commonPool().invoke(new Task<>(array, 0, array.length - 1, comparator, config));
    }

    @SuppressWarnings("unchecked")
    @Override
    public void sort(List<T> list) {
        if (list == null || list.size() < 2) return;
        T[] a = (T[]) list.toArray();
        sort(a);
        for (int i = 0; i < a.length; i++) {
            list.set(i, a[i]);
        }
    }

    private static final class Task<T> extends RecursiveAction {
        private final T[] a;
        private final int lo, hi;
        private final Comparator<? super T> cmp;
        private final QuickSortConfig cfg;
        private final int depthLeft;

        Task(T[] a, int lo, int hi, Comparator<? super T> cmp, QuickSortConfig cfg) {
            this(a, lo, hi, cmp, cfg, cfg.maxParallelDepth());
        }

        Task(T[] a, int lo, int hi, Comparator<? super T> cmp, QuickSortConfig cfg, int depthLeft) {
            this.a = a;
            this.lo = lo;
            this.hi = hi;
            this.cmp = cmp;
            this.cfg = cfg;
            this.depthLeft = depthLeft;
        }

        @Override
        protected void compute() {
            int n = hi - lo + 1;
            if (n <= cfg.insertionSortCutoff()) {
                insertionSort(a, lo, hi, cmp);
                return;
            }

            int mid = lo + ((hi - lo) >>> 1);
            T pivot = medianOfThree(a, lo, mid, hi, cmp);

            int i = lo, j = hi;
            while (i <= j) {
                while (cmp.compare(a[i], pivot) < 0) i++;
                while (cmp.compare(a[j], pivot) > 0) j--;
                if (i <= j) {
                    swap(a, i, j);
                    i++; j--;
                }
            }

            boolean forkable = depthLeft > 0
                    && (j - lo) > cfg.insertionSortCutoff()
                    && (hi - i) > cfg.insertionSortCutoff();

            if (forkable) {
                Task<T> left = (lo < j) ? new Task<>(a, lo, j, cmp, cfg, depthLeft - 1) : null;
                Task<T> right = (i < hi) ? new Task<>(a, i, hi, cmp, cfg, depthLeft - 1) : null;
                if (left != null && right != null) {
                    invokeAll(left, right);
                } else if (left != null) {
                    left.invoke();
                } else if (right != null) {
                    right.invoke();
                }
            } else {
                if (lo < j) new Task<>(a, lo, j, cmp, cfg, 0).compute();
                if (i < hi) new Task<>(a, i, hi, cmp, cfg, 0).compute();
            }
        }
    }

    private static <T> void insertionSort(T[] a, int lo, int hi, Comparator<? super T> cmp) {
        for (int i = lo + 1; i <= hi; i++) {
            T key = a[i];
            int j = i - 1;
            while (j >= lo && cmp.compare(a[j], key) > 0) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = key;
        }
    }

    private static <T> T medianOfThree(T[] a, int i, int j, int k, Comparator<? super T> cmp) {
        T ai = a[i], aj = a[j], ak = a[k];
        if (cmp.compare(ai, aj) > 0) { T t = ai; ai = aj; aj = t; }
        if (cmp.compare(aj, ak) > 0) { T t = aj; aj = ak; ak = t; }
        if (cmp.compare(ai, aj) > 0) { T t = ai; ai = aj; aj = t; }
        return aj;
    }

    private static void swap(Object[] a, int i, int j) {
        Object t = a[i]; a[i] = a[j]; a[j] = t;
    }
}