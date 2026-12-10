package interpreter.model;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.exp.ValueExp;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.PrintStmt;
import interpreter.model.value.IntValue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.Test;

class PrgStateThreadTest {
    @Test
    void idsAreDistinct() {
        var a = PrgState.of(new NopStmt());
        var b = PrgState.of(new NopStmt());
        assertNotEquals(a.getId(), b.getId());
    }

    @Test
    void idsStayDistinctWhenStatesAreCreatedConcurrently() {
        Set<Integer> ids = ConcurrentHashMap.newKeySet();
        try (var executor = Executors.newFixedThreadPool(8)) {
            for (int i = 0; i < 1_000; i++)
                executor.submit(() -> ids.add(PrgState.of(new NopStmt()).getId()));
        }
        assertEquals(1_000, ids.size());
    }

    @Test
    void stateWithAStatementOnTheStackIsNotCompleted() {
        assertTrue(PrgState.of(new NopStmt()).isNotCompleted());
    }

    @Test
    void stateWithAnEmptyStackIsCompleted() throws MyException {
        var state = PrgState.of(new NopStmt());
        state.oneStep();
        assertFalse(state.isNotCompleted());
    }

    @Test
    void oneStepExecutesTheTopStatement() throws MyException {
        var state = PrgState.of(new PrintStmt(new ValueExp(new IntValue(7))));
        var created = state.oneStep();
        assertTrue(created.isEmpty());
        assertEquals(new IntValue(7), state.getOut().get(0));
        assertTrue(state.getExeStack().isEmpty());
    }

    @Test
    void oneStepOnAnEmptyStackThrows() throws MyException {
        var state = PrgState.of(new NopStmt());
        state.oneStep();
        var ex = assertThrows(StatementException.class, state::oneStep);
        assertEquals("program state stack is empty", ex.getMessage());
    }

    @Test
    void logStringStartsWithTheId() {
        var state = PrgState.of(new NopStmt());
        assertTrue(state.toLogString().startsWith("Id: " + state.getId() + "\nExeStack:\n"));
    }

    @Test
    void toStringShowsTheIdFirst() {
        var state = PrgState.of(new NopStmt());
        assertTrue(state.toString().startsWith("Id: " + state.getId() + "\n"));
    }
}