package interpreter.model.adt;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.Executors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class MyDictionaryConcurrencyTest {
    @Test
    void concurrentPutsLoseNoEntry() {
        IDictionary<Integer, Integer> dict = new MyDictionary<>();
        try (var executor = Executors.newFixedThreadPool(8)) {
            IntStream.range(0, 10_000).forEach(i -> executor.submit(() -> dict.put(i, i)));
        }
        assertEquals(10_000, dict.toMap().size());
    }
}
