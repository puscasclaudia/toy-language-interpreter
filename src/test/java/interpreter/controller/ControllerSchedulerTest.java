package interpreter.controller;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.*;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ControllerSchedulerTest {
    @TempDir
    Path dir;

    private static ValueExp num(int n) { return new ValueExp(new IntValue(n)); }

    private Repository repoFor(PrgState state) {
        return new Repository(state, dir.resolve("log.txt").toString());
    }

    private static List<String> sortedOut(PrgState s) {
        return s.getOut().toList().stream().map(Object::toString).sorted().toList();
    }



    @Test
    void removeCompletedPrgKeepsOnlyTheRunningStates() throws MyException {
        var running = PrgState.of(new PrintStmt(num(1)));
        var done = PrgState.of(new NopStmt());
        done.oneStep();
        var controller = new Controller(repoFor(running), false);
        assertEquals(List.of(running), controller.removeCompletedPrg(List.of(running, done)));
    }

    @Test
    void removeCompletedPrgOfOnlyCompletedStatesIsEmpty() throws MyException {
        var done = PrgState.of(new NopStmt());
        done.oneStep();
        var controller = new Controller(repoFor(done), false);
        assertTrue(controller.removeCompletedPrg(List.of(done)).isEmpty());
    }

    @Test
    void removeCompletedPrgReturnsAMutableList() {
        var s = PrgState.of(new NopStmt());
        var controller = new Controller(repoFor(s), false);
        var result = controller.removeCompletedPrg(List.of(s));
        assertDoesNotThrow(() -> result.add(PrgState.of(new NopStmt())));
    }

    // ---- Ex11 and fork ----

    @Test
    void example11GivesTheResultOfTheAssignment() throws Exception {
        PrgState main = PrgState.of(Examples.EX11);
        var repo = repoFor(main);
        new Controller(repo, false).allStep();

        assertEquals(List.of("10", "30", "30", "32"), sortedOut(main));
        assertEquals(Map.of(1, new IntValue(30)), main.getHeap().getContent());
        assertEquals(new IntValue(10), main.getSymTable().lookup("v"));
        assertEquals(new RefValue(1, new IntType()), main.getSymTable().lookup("a"));

        PrgState child = repo.getPrgList().getFirst();
        assertNotEquals(main.getId(), child.getId());
        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new RefValue(1, new IntType()), child.getSymTable().lookup("a"));
    }

    @Test
    void logOfExample11ShowsTheIdsOfBothThreads() throws Exception {
        PrgState main = PrgState.of(Examples.EX11);
        var repo = repoFor(main);
        new Controller(repo, false).allStep();
        String log = java.nio.file.Files.readString(dir.resolve("log.txt"));
        assertTrue(log.contains("Id: " + main.getId() + "\n"));
        assertTrue(log.contains("Id: " + repo.getPrgList().getFirst().getId() + "\n"));
    }

    @Test
    void forkInsideForkRunsAllThreads() throws Exception {
        PrgState main = PrgState.of(new ForkStmt(new ForkStmt(new PrintStmt(num(1)))));
        new Controller(repoFor(main), false).allStep();
        assertEquals(List.of("1"), sortedOut(main));
    }

    @Test
    void anErrorInAChildThreadReachesTheCaller() {
        IStmt program = new CompStmt(new ForkStmt(new PrintStmt(new VarExp("zzz"))), new NopStmt());
        PrgState main = PrgState.of(program);
        var ex = assertThrows(MyException.class,
                () -> new Controller(repoFor(main), false).allStep());
        assertEquals("variable zzz is not defined", ex.getMessage());
    }

    @Test
    void twoThreadsAllocatingInTheSameRoundGetDistinctAddresses() throws Exception {

        var refInt = new RefType(new IntType());
        IStmt program = new CompStmt(new VarDeclStmt("a", refInt),
                new CompStmt(new VarDeclStmt("b", refInt),
                        new CompStmt(new ForkStmt(new NewStmt("a", num(1))),
                                new NewStmt("b", num(2)))));
        PrgState main = PrgState.of(program);
        new Controller(repoFor(main), false).allStep();
        var heap = main.getHeap().getContent();
        assertEquals(2, heap.size());
        assertEquals(java.util.Set.of(new IntValue(1), new IntValue(2)),
                new java.util.HashSet<>(heap.values()));
    }

    @Test
    void completedProgramCanBeRunAgainWithoutError() throws Exception {
        PrgState main = PrgState.of(new PrintStmt(num(1)));
        var controller = new Controller(repoFor(main), false);
        controller.allStep();
        assertDoesNotThrow(controller::allStep);
        assertEquals(1, main.getOut().size());
    }



    @Test
    void aLocationReachableOnlyFromTheSymTableOfAChildThreadIsKept() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        PrgState child = new ForkStmt(new NopStmt()).execute(parent).orElseThrow();
        parent.getHeap().allocate(new IntValue(20));
        parent.getHeap().allocate(new IntValue(99));
        child.getSymTable().put("r", new RefValue(1, new IntType()));

        new Controller(repoFor(parent), false).collectGarbage(List.of(parent, child));

        assertEquals(java.util.Set.of(1), parent.getHeap().getContent().keySet());
    }

    @Test
    void aLocationNoThreadReachesIsRemoved() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        PrgState child = new ForkStmt(new NopStmt()).execute(parent).orElseThrow();
        parent.getHeap().allocate(new IntValue(1));

        new Controller(repoFor(parent), false).collectGarbage(List.of(parent, child));

        assertTrue(parent.getHeap().getContent().isEmpty());
    }
}
