package interpreter.model.adt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.ADTException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MyDictionaryCopyTest {
    private IDictionary<String, Integer> original;

    @BeforeEach
    void setUp() {
        original = new MyDictionary<>();
        original.put("a", 1);
        original.put("b", 2);
    }

    @Test
    void copyHasTheSameEntries() throws ADTException {
        var copy = original.copy();
        assertEquals(original.toMap(), copy.toMap());
        assertEquals(1, copy.lookup("a"));
    }

    @Test
    void copyIsAnotherObject() {
        assertNotSame(original, original.copy());
    }

    @Test
    void changesOfTheCopyAreNotSeenByTheOriginal() throws ADTException {
        var copy = original.copy();
        copy.update("a", 99);
        copy.put("c", 3);
        assertEquals(1, original.lookup("a"));
        assertFalse(original.isDefined("c"));
    }

    @Test
    void changesOfTheOriginalAreNotSeenByTheCopy() throws ADTException {
        var copy = original.copy();
        original.update("a", 99);
        original.remove("b");
        assertEquals(1, copy.lookup("a"));
        assertTrue(copy.isDefined("b"));
    }

    @Test
    void copyOfAnEmptyDictionaryIsEmpty() {
        assertTrue(new MyDictionary<String, Integer>().copy().toMap().isEmpty());
    }
}
