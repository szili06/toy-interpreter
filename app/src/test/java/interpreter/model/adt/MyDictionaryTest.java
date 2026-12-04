package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.MyException;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class MyDictionaryTest {
    private IDictionary<String, IValue> dict;
    @BeforeEach
    void setupEach() {
        dict = new MyDictionary<>();
    }

    @Test
    void testPut() throws MyException {
        var val = new IntValue(1);
        assertDoesNotThrow(() -> dict.put("a", val));
        var val2 = new BoolValue(true);
        assertDoesNotThrow(() -> dict.put("ok", val2));
        assertEquals(val, dict.lookup("a"));
        assertEquals(val2, dict.lookup("ok"));
    }

    @Test
    void putExistingKeyThrows() {
        var val = new IntValue(1);
        assertDoesNotThrow(() -> dict.put("a", val));
        assertThrows(ADTException.class, () -> dict.put("a", val));
    }

    @Test
    void lookupNonexistingKeyThrows() {
        assertThrows(ADTException.class, () -> dict.lookup("a"));
    }

    @Test
    void testUpdate() throws MyException {
        var val1 = new IntValue(1);
        var val2 = new IntValue(2);
        dict.put("a", val1);
        assertDoesNotThrow(() -> dict.update("a", val2));
        assertEquals(val2, dict.lookup("a"));
    }

    @Test
    void undefinedKeyUpdateThrows() {
        assertThrows(ADTException.class, () -> dict.update("a", new BoolValue(false)));
    }

    @Test
    void testIsDefined() {
        assertDoesNotThrow(() -> dict.put("a", new IntValue(2)));
        assertDoesNotThrow(() -> dict.put("b", new BoolValue(true)));
        assertTrue(dict.isDefined("a"));
        assertTrue(dict.isDefined("b"));
        assertFalse(dict.isDefined("ok"));
    }

    @Test
    void testToMap() throws MyException {
        dict.put("a", new IntValue(2));
        dict.put("b", new IntValue(0));
        dict.put("ok", new BoolValue(true));
        var map = dict.toMap();
        assertEquals(new IntValue(2), map.get("a"));
        assertEquals(new IntValue(0), map.get("b"));
        assertEquals(new BoolValue(true), map.get("ok"));
    }

    @Test
    void testRemoveWorks() throws MyException {
        assertDoesNotThrow(() -> dict.put("a", new IntValue(2)));

        assertEquals(new IntValue(2), dict.lookup("a"));

        assertDoesNotThrow(() -> dict.remove("a"));
        assertThrows(ADTException.class, () -> dict.lookup("a"));
    }

    @Test
    void testRemoveThrows() throws MyException {
        assertThrows(ADTException.class, () -> dict.lookup("a"));
        assertDoesNotThrow(() -> dict.put("a", new BoolValue(false)));
        assertDoesNotThrow(() -> dict.remove("a"));
        assertThrows(ADTException.class, () -> dict.remove("a"));
    }

    @Test
    void testCopyActuallyCopies() throws MyException {
        dict.put("a", new IntValue(0));
        var newDict = dict.copy();
        newDict.update("a", new IntValue(3));
        assertEquals(new IntValue(3), newDict.lookup("a"));
        assertEquals(new IntValue(0), dict.lookup("a"));
    }
}