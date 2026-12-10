package interpreter.repository;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.MyException;
import interpreter.exceptions.RepositoryException;
import interpreter.model.PrgState;
import interpreter.model.stmt.NopStmt;
import interpreter.model.value.IntValue;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RepositoryTest {
    @TempDir
    Path dir;

    private PrgState state;
    private Path logFile;
    private IRepository repo;

    @BeforeEach
    void setUp() {
        state = PrgState.of(new NopStmt());
        logFile = dir.resolve("log.txt");
        repo = new Repository(state, logFile.toString());
    }

    @Test
    void theListHoldsOnlyTheMainProgram() {
        assertEquals(1, repo.getPrgList().size());
        assertSame(state, repo.getPrgList().getFirst());
    }

    @Test
    void getPrgListReturnsACopy() {
        List<PrgState> list = repo.getPrgList();
        list.add(PrgState.of(new NopStmt()));
        assertEquals(1, repo.getPrgList().size());
    }

    @Test
    void setPrgListStoresACopy() {
        List<PrgState> list = new ArrayList<>(List.of(state));
        repo.setPrgList(list);
        list.clear();
        assertEquals(1, repo.getPrgList().size());
    }

    @Test
    void setPrgListReplacesTheList() {
        var other = PrgState.of(new NopStmt());
        repo.setPrgList(List.of(state, other));
        assertEquals(2, repo.getPrgList().size());
    }

    @Test
    void loggingWritesTheIdAndTheFiveSectionsInOrder() throws Exception {
        repo.logPrgStateExec(state);
        String log = Files.readString(logFile);
        int i = log.indexOf("Id: " + state.getId()), a = log.indexOf("ExeStack:"),
                b = log.indexOf("SymTable:"), c = log.indexOf("Out:"),
                d = log.indexOf("FileTable:"), e = log.indexOf("Heap:");
        assertTrue(0 <= i && i < a && a < b && b < c && c < d && d < e);
    }

    @Test
    void loggingWritesTheStateThatWasGiven() throws Exception {
        var other = PrgState.of(new NopStmt());
        other.getOut().add(new IntValue(42));
        repo.logPrgStateExec(other);
        String log = Files.readString(logFile);
        assertTrue(log.contains("Id: " + other.getId()));
        assertTrue(log.contains("Out:\n42\n"));
        assertFalse(log.contains("Id: " + state.getId() + "\n"));
    }

    @Test
    void everyCallAppendsAnotherBlock() throws Exception {
        repo.logPrgStateExec(state);
        repo.logPrgStateExec(state);
        String log = Files.readString(logFile);
        assertEquals(2, log.split("ExeStack:", -1).length - 1);
    }

    @Test
    void loggingKeepsTheExistingContentOfTheFile() throws Exception {
        Files.writeString(logFile, "old line\n");
        repo.logPrgStateExec(state);
        assertTrue(Files.readString(logFile).startsWith("old line\n"));
    }

    @Test
    void loggingToAnUnwritablePathThrowsRepositoryException() {
        IRepository bad = new Repository(state, dir.resolve("no/such/dir/log.txt").toString());
        var ex = assertThrows(RepositoryException.class, () -> bad.logPrgStateExec(state));
        assertTrue(ex.getMessage().startsWith("cannot write the log file"));
    }

    @Test
    void repositoryExceptionIsAMyException() {
        IRepository bad = new Repository(state, dir.resolve("no/such/dir/log.txt").toString());
        assertThrows(MyException.class, () -> bad.logPrgStateExec(state));
    }
}