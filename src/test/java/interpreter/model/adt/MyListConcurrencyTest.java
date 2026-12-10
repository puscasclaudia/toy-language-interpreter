package interpreter.model.adt;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.Executors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class MyListConcurrencyTest {
    @Test
    void concurrentAddsLoseNoValue() {
        IList<Integer> list = new MyList<>();
        try (var executor = Executors.newFixedThreadPool(8)) {
            IntStream.range(0, 10_000).forEach(i -> executor.submit(() -> list.add(i)));
        }
        assertEquals(10_000, list.size());
        assertEquals(10_000, list.toList().stream().distinct().count());
    }
}