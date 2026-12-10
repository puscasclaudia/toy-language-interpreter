package interpreter.model.adt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.model.value.IntValue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class MyHeapConcurrencyTest {
    @Test
    void concurrentAllocationsGetDistinctAddresses() {
        IHeap heap = new MyHeap();
        Set<Integer> addresses = ConcurrentHashMap.newKeySet();
        try (var executor = Executors.newFixedThreadPool(8)) {
            IntStream.range(0, 10_000).forEach(i ->
                    executor.submit(() -> addresses.add(heap.allocate(new IntValue(i)))));
        }
        assertEquals(10_000, addresses.size());            // no address was given twice
        assertEquals(10_000, heap.getContent().size());    // no allocation was lost
    }
}