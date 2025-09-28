package org.example.daa.metrics;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Простая структура для сбора метрик:
 * - comparisons: число сравнений
 * - arrayAccesses: логические доступы к массиву (read/write)
 * - allocations: явные аллокации больших буферов
 * - recursion depth tracking (maxDepth)
 *
 * Методы enterRecursion()/exitRecursion() вызываются в начале/конце рекурсивной функции.
 */
public class Metrics {
    private final AtomicLong comparisons = new AtomicLong();
    private final AtomicLong arrayAccesses = new AtomicLong();
    private final AtomicLong allocations = new AtomicLong();

    private final ThreadLocal<Integer> depth = ThreadLocal.withInitial(() -> 0);
    private final AtomicInteger maxDepth = new AtomicInteger(0);

    public void reset() {
        comparisons.set(0);
        arrayAccesses.set(0);
        allocations.set(0);
        depth.set(0);
        maxDepth.set(0);
    }

    public void incComparisons(long delta) { comparisons.addAndGet(delta); }
    public void incArrayAccesses(long delta) { arrayAccesses.addAndGet(delta); }
    public void incAllocations(long delta) { allocations.addAndGet(delta); }

    public void enterRecursion() {
        int d = depth.get() + 1;
        depth.set(d);
        maxDepth.updateAndGet(prev -> Math.max(prev, d));
    }

    public void exitRecursion() {
        depth.set(Math.max(0, depth.get() - 1));
    }

    public long getComparisons() { return comparisons.get(); }
    public long getArrayAccesses() { return arrayAccesses.get(); }
    public long getAllocations() { return allocations.get(); }
    public int getMaxDepth() { return maxDepth.get(); }

    @Override
    public String toString() {
        return String.format("comp=%d access=%d alloc=%d depth=%d",
                getComparisons(), getArrayAccesses(), getAllocations(), getMaxDepth());
    }
}
