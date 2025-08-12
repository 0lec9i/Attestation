package org.spsu.sort;

/**
 * Конфигурация параллельного QuickSort.
 * Позволяет управлять порогом для последовательной обработки и максимальной глубиной распараллеливания.
 */
public final class QuickSortConfig {

    private final int insertionSortCutoff;
    private final int maxParallelDepth;

    private QuickSortConfig(int insertionSortCutoff, int maxParallelDepth) {
        if (insertionSortCutoff < 1) throw new IllegalArgumentException("insertionSortCutoff must be >= 1");
        if (maxParallelDepth < 0) throw new IllegalArgumentException("maxParallelDepth must be >= 0");
        this.insertionSortCutoff = insertionSortCutoff;
        this.maxParallelDepth = maxParallelDepth;
    }

    /**
     * Порог, ниже которого используется сортировка вставками.
     */
    public int insertionSortCutoff() {
        return insertionSortCutoff;
    }

    /**
     * Максимальная глубина распараллеливания задач.
     */
    public int maxParallelDepth() {
        return maxParallelDepth;
    }

    /**
     * Базовая конфигурация по умолчанию.
     */
    public static QuickSortConfig defaults() {
        int p = Math.max(1, Runtime.getRuntime().availableProcessors());
        int depth = 2 * (31 - Integer.numberOfLeadingZeros(p)); // ~2*log2(P)
        return new QuickSortConfig(32, depth);
    }

    /**
     * Конфигурация, учитывающая число ядер.
     *
     * @param cores число доступных ядер
     */
    public static QuickSortConfig defaultForCores(int cores) {
        int p = Math.max(1, cores);
        int depth = 2 * (31 - Integer.numberOfLeadingZeros(p));
        return new QuickSortConfig(32, depth);
    }

    /**
     * Кастомная конфигурация.
     */
    public static QuickSortConfig of(int insertionSortCutoff, int maxParallelDepth) {
        return new QuickSortConfig(insertionSortCutoff, maxParallelDepth);
    }
}