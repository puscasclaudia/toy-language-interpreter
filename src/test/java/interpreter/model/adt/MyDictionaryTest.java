package interpreter.model.adt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.ADTException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MyDictionaryTest {
    private IDictionary<String, Integer> dict;

    @BeforeEach
    void setUp() { dict = new MyDictionary<>(); }

    @Test
    void putThenLookupReturnsValue() throws ADTException {
        dict.put("a", 1);
        assertTrue(dict.isDefined("a"));
        assertEquals(1, dict.lookup("a"));
    }

    @Test
    void lookupOfMissingKeyThrows() {
        assertFalse(dict.isDefined("a"));
        assertThrows(ADTException.class, () -> dict.lookup("a"));
    }

    @Test
    void updateReplacesValue() throws ADTException {
        dict.put("a", 1);
        dict.update("a", 5);
        assertEquals(5, dict.lookup("a"));
    }

    @Test
    void updateOfMissingKeyThrows() {
        assertThrows(ADTException.class, () -> dict.update("a", 1));
    }

    @Test
    void removeDeletesKey() throws ADTException {
        dict.put("a", 1);
        dict.remove("a");
        assertFalse(dict.isDefined("a"));
    }

    @Test
    void removeOfMissingKeyThrows() {
        assertThrows(ADTException.class, () -> dict.remove("a"));
    }

    @Test
    void toMapIsAReadOnlyCopy() {
        dict.put("a", 1);
        var map = dict.toMap();
        assertEquals(1, map.get("a"));
        assertThrows(UnsupportedOperationException.class, () -> map.put("b", 2));
        dict.put("b", 2);
        assertFalse(map.containsKey("b"));
    }
}

