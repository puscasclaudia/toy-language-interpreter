package interpreter.model.stmt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.type.StringType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ExecuteResultTest {
    @TempDir
    Path dir;

    private PrgState state;

    private static IExp num(int n) { return new ValueExp(new IntValue(n)); }

    @BeforeEach
    void setUp() throws MyException {
        state = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new IntType()).execute(state);
        new VarDeclStmt("r", new RefType(new IntType())).execute(state);
    }

    @AfterEach
    void closeOpenFiles() throws Exception {   // lets @TempDir delete the folder on Windows
        for (var reader : state.getFileTable().toMap().values()) reader.close();
    }

    @Test void compStmtCreatesNoThread() throws MyException {
        assertTrue(new CompStmt(new NopStmt(), new NopStmt()).execute(state).isEmpty());
    }

    @Test void varDeclStmtCreatesNoThread() throws MyException {
        assertTrue(new VarDeclStmt("w", new IntType()).execute(state).isEmpty());
    }

    @Test void assignStmtCreatesNoThread() throws MyException {
        assertTrue(new AssignStmt("v", num(1)).execute(state).isEmpty());
    }

    @Test void printStmtCreatesNoThread() throws MyException {
        assertTrue(new PrintStmt(num(1)).execute(state).isEmpty());
    }

    @Test void ifStmtCreatesNoThread() throws MyException {
        var s = new IfStmt(new ValueExp(new BoolValue(true)), new NopStmt(), new NopStmt());
        assertTrue(s.execute(state).isEmpty());
    }

    @Test void nopStmtCreatesNoThread() throws MyException {
        assertTrue(new NopStmt().execute(state).isEmpty());
    }

    @Test void whileStmtCreatesNoThread() throws MyException {
        var s = new WhileStmt(new ValueExp(new BoolValue(false)), new NopStmt());
        assertTrue(s.execute(state).isEmpty());
    }

    @Test void newStmtCreatesNoThread() throws MyException {
        assertTrue(new NewStmt("r", num(1)).execute(state).isEmpty());
    }

    @Test void writeHeapStmtCreatesNoThread() throws MyException {
        new NewStmt("r", num(1)).execute(state);
        assertTrue(new WriteHeapStmt("r", num(2)).execute(state).isEmpty());
    }

    @Test void fileStatementsCreateNoThread() throws Exception {
        Path f = dir.resolve("n.in");
        Files.writeString(f, "7\n");
        IExp file = new ValueExp(new StringValue(f.toString()));
        assertTrue(new OpenRFileStmt(file).execute(state).isEmpty());
        assertTrue(new ReadFileStmt(file, "v").execute(state).isEmpty());
        assertTrue(new CloseRFileStmt(file).execute(state).isEmpty());
    }
}
