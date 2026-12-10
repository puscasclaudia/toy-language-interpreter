package interpreter.controller;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.MyException;
import interpreter.exceptions.RepositoryException;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ControllerTest {
    @TempDir
    Path dir;

    private PrgState run(IStmt program) throws Exception {
        PrgState state = PrgState.of(program);
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();   // display off
        return state;
    }

    @Test
    void example1PrintsTwo() throws Exception {
        PrgState s = run(Examples.EX1);
        assertTrue(s.getExeStack().isEmpty());
        assertEquals(new IntValue(2), s.getOut().get(0));
        assertEquals(new IntValue(2), s.getSymTable().lookup("v"));
    }

    @Test
    void example2PrintsEighteen() throws Exception {
        PrgState s = run(Examples.EX2);
        assertTrue(s.getExeStack().isEmpty());
        assertEquals(1, s.getOut().size());
        assertEquals(new IntValue(18), s.getOut().get(0));
    }

    @Test
    void example3PrintsTwo() throws Exception {
        assertEquals(new IntValue(2), run(Examples.EX3).getOut().get(0));
    }

    @Test
    void example5PrintsFive() throws Exception {
        PrgState s = run(Examples.EX5);
        assertEquals(1, s.getOut().size());
        assertEquals(new IntValue(5), s.getOut().get(0));
    }

    @Test
    void fileExampleReadsBothNumbersAndClosesTheFile() throws Exception {
        Path in = dir.resolve("test.in");
        Files.writeString(in, "15\n50\n");
        PrgState s = run(Examples.fileExample(in.toString()));
        assertEquals(new IntValue(15), s.getOut().get(0));
        assertEquals(new IntValue(50), s.getOut().get(1));
        assertTrue(s.getFileTable().toMap().isEmpty());
    }

    @Test
    void fileExampleWithAnEmptyFilePrintsZeroZero() throws Exception {
        Path in = dir.resolve("empty.in");
        Files.writeString(in, "");
        PrgState s = run(Examples.fileExample(in.toString()));
        assertEquals(new IntValue(0), s.getOut().get(0));
        assertEquals(new IntValue(0), s.getOut().get(1));
    }

    @Test
    void runtimeErrorsAreReportedAsMyException() {
        IStmt bad = new interpreter.model.stmt.PrintStmt(new interpreter.model.exp.VarExp("zzz"));
        assertThrows(MyException.class, () -> run(bad));
    }

    @Test
    void logFileContainsTheFiveSectionsInOrder() throws Exception {
        run(Examples.EX1);
        String log = Files.readString(dir.resolve("log.txt"));
        int a = log.indexOf("ExeStack:"), b = log.indexOf("SymTable:"), c = log.indexOf("Out:"),
                d = log.indexOf("FileTable:"), e = log.indexOf("Heap:");
        assertTrue(0 <= a && a < b && b < c && c < d && d < e);
    }

    @Test
    void logFileHasTwoBlocksPerRound() throws Exception {
        run(Examples.EX1);   // 5 rounds x 2 (before and after the step) = 10 blocks
        String log = Files.readString(dir.resolve("log.txt"));
        assertEquals(10, log.split("ExeStack:", -1).length - 1);
    }

    @Test
    void unwritableLogFileThrowsRepositoryException() {
        PrgState state = PrgState.of(new NopStmt());
        var repo = new Repository(state, dir.resolve("no/such/dir/log.txt").toString());
        assertThrows(RepositoryException.class, () -> new Controller(repo, false).allStep());
    }
}
