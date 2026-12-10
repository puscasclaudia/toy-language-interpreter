package interpreter.model.adt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.ADTException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MyListTest {
    private IList<String> list;

    @BeforeEach
    void setUp() { list = new MyList<>(); }

    @Test
    void addThenGetAndSize() throws ADTException {
        list.add("x");
        list.add("y");
        assertEquals(2, list.size());
        assertEquals("x", list.get(0));
        assertEquals("y", list.get(1));
    }

    @Test
    void getOutOfBoundsThrows() {
        assertThrows(ADTException.class, () -> list.get(0));
        list.add("x");
        assertThrows(ADTException.class, () -> list.get(1));
        assertThrows(ADTException.class, () -> list.get(-1));
    }

    @Test
    void toListKeepsInsertionOrder() {
        list.add("x");
        list.add("y");
        assertEquals(List.of("x", "y"), list.toList());
    }
}
