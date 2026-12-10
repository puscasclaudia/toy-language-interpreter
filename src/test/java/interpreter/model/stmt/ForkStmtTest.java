package interpreter.model.stmt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import java.util.List;
import org.junit.jupiter.api.Test;

class ForkStmtTest {
    private static ValueExp num(int n) { return new ValueExp(new IntValue(n)); }

    @Test
    void forkCreatesAChildWithACopyOfTheSymTableAndTheSharedStructures() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new IntType()).execute(parent);
        var body = new AssignStmt("v", num(32));

        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();

        assertNotEquals(parent.getId(), child.getId());
        assertSame(parent.getHeap(), child.getHeap());
        assertSame(parent.getOut(), child.getOut());
        assertSame(parent.getFileTable(), child.getFileTable());
        assertNotSame(parent.getSymTable(), child.getSymTable());

        child.oneStep();   // v = 32 in the child
        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new IntValue(0), parent.getSymTable().lookup("v"));
    }

    @Test
    void childStackHoldsOnlyTheForkedStatement() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        var body = new PrintStmt(num(1));
        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();
        assertEquals(List.of(body), child.getExeStack().toList());
        assertTrue(child.getOut().toList().isEmpty());
    }

    @Test
    void parentStackIsNotChangedByFork() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        parent.getExeStack().pop();
        IStmt next = new PrintStmt(num(1));
        parent.getExeStack().push(next);

        new ForkStmt(new NopStmt()).execute(parent);

        assertEquals(List.of(next), parent.getExeStack().toList());
    }

    @Test
    void aChangeInTheParentAfterTheForkIsNotSeenByTheChild() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new IntType()).execute(parent);
        PrgState child = new ForkStmt(new NopStmt()).execute(parent).orElseThrow();

        new AssignStmt("v", num(5)).execute(parent);

        assertEquals(new IntValue(0), child.getSymTable().lookup("v"));
    }

    @Test
    void childAllocationIsSeenByTheParentThroughTheSharedHeap() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        new VarDeclStmt("r", new RefType(new IntType())).execute(parent);
        PrgState child = new ForkStmt(new NewStmt("r", num(5))).execute(parent).orElseThrow();

        child.oneStep();   // new(r, 5) in the child

        assertEquals(new IntValue(5), parent.getHeap().get(1));
        assertEquals(new RefValue(1, new IntType()), child.getSymTable().lookup("r"));
        assertEquals(new RefValue(0, new IntType()), parent.getSymTable().lookup("r"));
    }

    @Test
    void childPrintIsSeenInTheSharedOut() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        PrgState child = new ForkStmt(new PrintStmt(num(7))).execute(parent).orElseThrow();

        child.oneStep();

        assertEquals(new IntValue(7), parent.getOut().get(0));
    }

    @Test
    void forkInsideForkCreatesAGrandchildWithItsOwnId() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        PrgState child = new ForkStmt(new ForkStmt(new NopStmt())).execute(parent).orElseThrow();

        PrgState grandchild = child.oneStep().orElseThrow();

        assertNotEquals(parent.getId(), grandchild.getId());
        assertNotEquals(child.getId(), grandchild.getId());
        assertSame(parent.getHeap(), grandchild.getHeap());
    }

    @Test
    void toStringShowsTheForkedStatement() {
        assertEquals("fork(print(1))", new ForkStmt(new PrintStmt(num(1))).toString());
    }
}
