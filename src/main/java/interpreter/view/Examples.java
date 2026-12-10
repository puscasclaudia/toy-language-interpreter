package interpreter.view;

import interpreter.model.exp.*;
import interpreter.model.stmt.*;
import interpreter.model.type.*;
import interpreter.model.value.*;
import interpreter.model.type.RefType;
public final class Examples {
    private Examples() {}

    private static IExp num(int n) { return new ValueExp(new IntValue(n)); }
    private static final IType REF_INT = new RefType(new IntType());
    private static final IType REF_REF_INT = new RefType(REF_INT);

    // Ex1: int v; v = 2; print(v)
    public static final IStmt EX1 = new CompStmt(new VarDeclStmt("v", new IntType()),
            new CompStmt(new AssignStmt("v", num(2)),
                    new PrintStmt(new VarExp("v"))));

    // Ex2: int a; int b; a = 2 + 3 * 5; b = a + 1; print(b)
    public static final IStmt EX2 = new CompStmt(new VarDeclStmt("a", new IntType()),
            new CompStmt(new VarDeclStmt("b", new IntType()),
                    new CompStmt(new AssignStmt("a",
                            new ArithExp(ArithOp.ADD, num(2),
                                    new ArithExp(ArithOp.MUL, num(3), num(5)))),
                            new CompStmt(new AssignStmt("b",
                                    new ArithExp(ArithOp.ADD, new VarExp("a"), num(1))),
                                    new PrintStmt(new VarExp("b"))))));

    // Ex3: bool a; int v; a = true; (if a then v = 2 else v = 3); print(v)
    public static final IStmt EX3 = new CompStmt(new VarDeclStmt("a", new BoolType()),
            new CompStmt(new VarDeclStmt("v", new IntType()),
                    new CompStmt(new AssignStmt("a", new ValueExp(new BoolValue(true))),
                            new CompStmt(new IfStmt(new VarExp("a"),
                                    new AssignStmt("v", num(2)),
                                    new AssignStmt("v", num(3))),
                                    new PrintStmt(new VarExp("v"))))));

    // Ex4: string varf; varf = "test.in"; openRFile(varf); int varc;
    //      readFile(varf, varc); print(varc); readFile(varf, varc); print(varc); closeRFile(varf)
    public static IStmt fileExample(String fileName) {
        return new CompStmt(new VarDeclStmt("varf", new StringType()),
                new CompStmt(new AssignStmt("varf", new ValueExp(new StringValue(fileName))),
                        new CompStmt(new OpenRFileStmt(new VarExp("varf")),
                                new CompStmt(new VarDeclStmt("varc", new IntType()),
                                        new CompStmt(new ReadFileStmt(new VarExp("varf"), "varc"),
                                                new CompStmt(new PrintStmt(new VarExp("varc")),
                                                        new CompStmt(new ReadFileStmt(new VarExp("varf"), "varc"),
                                                                new CompStmt(new PrintStmt(new VarExp("varc")),
                                                                        new CloseRFileStmt(new VarExp("varf"))))))))));
    }

    public static final IStmt EX4 = fileExample("test.in");

    // Ex5: int a; int b; a = 5; b = 7; (if a < b then print(a) else print(b))
    public static final IStmt EX5 = new CompStmt(new VarDeclStmt("a", new IntType()),
            new CompStmt(new VarDeclStmt("b", new IntType()),
                    new CompStmt(new AssignStmt("a", num(5)),
                            new CompStmt(new AssignStmt("b", num(7)),
                                    new IfStmt(new RelationalExp(RelOp.LT, new VarExp("a"), new VarExp("b")),
                                            new PrintStmt(new VarExp("a")),
                                            new PrintStmt(new VarExp("b")))))));

    // Ex6: Ref int v; new(v, 20); Ref Ref int a; new(a, v); print(v); print(a)
    public static final IStmt EX6 = new CompStmt(new VarDeclStmt("v", REF_INT),
            new CompStmt(new NewStmt("v", num(20)),
                    new CompStmt(new VarDeclStmt("a", REF_REF_INT),
                            new CompStmt(new NewStmt("a", new VarExp("v")),
                                    new CompStmt(new PrintStmt(new VarExp("v")),
                                            new PrintStmt(new VarExp("a")))))));

    // Ex7: Ref int v; new(v, 20); Ref Ref int a; new(a, v); print(rH(v)); print(rH(rH(a)) + 5)
    public static final IStmt EX7 = new CompStmt(new VarDeclStmt("v", REF_INT),
            new CompStmt(new NewStmt("v", num(20)),
                    new CompStmt(new VarDeclStmt("a", REF_REF_INT),
                            new CompStmt(new NewStmt("a", new VarExp("v")),
                                    new CompStmt(new PrintStmt(new ReadHeapExp(new VarExp("v"))),
                                            new PrintStmt(new ArithExp(ArithOp.ADD,
                                                    new ReadHeapExp(new ReadHeapExp(new VarExp("a"))),
                                                    num(5))))))));

    // Ex8: Ref int v; new(v, 20); print(rH(v)); wH(v, 30); print(rH(v) + 5)
    public static final IStmt EX8 = new CompStmt(new VarDeclStmt("v", REF_INT),
            new CompStmt(new NewStmt("v", num(20)),
                    new CompStmt(new PrintStmt(new ReadHeapExp(new VarExp("v"))),
                            new CompStmt(new WriteHeapStmt("v", num(30)),
                                    new PrintStmt(new ArithExp(ArithOp.ADD,
                                            new ReadHeapExp(new VarExp("v")),
                                            num(5)))))));

    // Ex9: Ref int v; new(v, 20); Ref Ref int a; new(a, v); new(v, 30); print(rH(rH(a)))
    public static final IStmt EX9 = new CompStmt(new VarDeclStmt("v", REF_INT),
            new CompStmt(new NewStmt("v", num(20)),
                    new CompStmt(new VarDeclStmt("a", REF_REF_INT),
                            new CompStmt(new NewStmt("a", new VarExp("v")),
                                    new CompStmt(new NewStmt("v", num(30)),
                                            new PrintStmt(new ReadHeapExp(
                                                    new ReadHeapExp(new VarExp("a")))))))));

    // Ex10: int v; v = 4; (while (v > 0) (print(v); v = v - 1)); print(v)
    public static final IStmt EX10 = new CompStmt(new VarDeclStmt("v", new IntType()),
            new CompStmt(new AssignStmt("v", num(4)),
                    new CompStmt(new WhileStmt(
                            new RelationalExp(RelOp.GT, new VarExp("v"), num(0)),
                            new CompStmt(new PrintStmt(new VarExp("v")),
                                    new AssignStmt("v", new ArithExp(ArithOp.SUB,
                                            new VarExp("v"), num(1))))),
                            new PrintStmt(new VarExp("v")))));
    // Ex11: int v; Ref int a; v = 10; new(a, 22);
//       fork(wH(a, 30); v = 32; print(v); print(rH(a))); print(v); print(rH(a))
    public static final IStmt EX11 = new CompStmt(new VarDeclStmt("v", new IntType()),
            new CompStmt(new VarDeclStmt("a", REF_INT),
                    new CompStmt(new AssignStmt("v", num(10)),
                            new CompStmt(new NewStmt("a", num(22)),
                                    new CompStmt(new ForkStmt(
                                            new CompStmt(new WriteHeapStmt("a", num(30)),
                                                    new CompStmt(new AssignStmt("v", num(32)),
                                                            new CompStmt(new PrintStmt(new VarExp("v")),
                                                                    new PrintStmt(new ReadHeapExp(new VarExp("a"))))))),
                                            new CompStmt(new PrintStmt(new VarExp("v")),
                                                    new PrintStmt(new ReadHeapExp(new VarExp("a")))))))));
}

