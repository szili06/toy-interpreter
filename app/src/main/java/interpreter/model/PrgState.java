package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.adt.*;
import interpreter.model.stmt.IStmt;
import interpreter.model.value.IValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.util.Optional;
import java.util.TreeMap;

public class PrgState {
    private IStack<IStmt> exeStack;
    private IDictionary<String, IValue> symTable;
    private IList<IValue> out;
    private IDictionary<StringValue, BufferedReader> fileTable;
    private final IStmt originalProgram;
    private MyHeap heap;

    private final int id;
    private static int nextId = 1;

    public static synchronized int newID() {
        return nextId++;
    };

    public PrgState(IStack<IStmt> exeStack, IDictionary<String, IValue> symTable,
                    IList<IValue> out, IDictionary<StringValue, BufferedReader> fileTable, MyHeap heap, IStmt program) {
        this.exeStack = exeStack;
        this.symTable = symTable;
        this.out = out;
        this.fileTable = fileTable;
        this.heap = heap;
        this.originalProgram = program;
        this.id = newID();
        exeStack.push(program);
    }

    public int getId() {
        return id;
    }

    public boolean isNotCompleted() {
        return !exeStack.isEmpty();
    }

    public static PrgState of(IStmt program) {
        return new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), new MyDictionary<>(), new MyHeap(), program);
    }

    public IStack<IStmt> getExeStack() {
        return this.exeStack;
    }

    public void setExeStack(IStack<IStmt> newExeStack) {
        this.exeStack = newExeStack;
    }

    public IDictionary<String, IValue> getSymTable() {
        return this.symTable;
    }

    public void setSymTable(IDictionary<String, IValue> newSymTable) {
        this.symTable = newSymTable;
    }

    public IList<IValue> getOut() {
        return this.out;
    }

    public void setOut(IList<IValue> newOut) {
        this.out = newOut;
    }

    public String toString() {
        return "Id:" + this.id +", ExeStack: " + this.exeStack + ", SymTable: " + this.symTable + ", FileTable:" + this.fileTable + ", Out: " + this.out;
    }

    public void fullReset() {
        exeStack = new MyStack<>();
        symTable = new MyDictionary<>();
        out = new MyList<>();
        exeStack.push(originalProgram);
    }

    public void setFileTable(IDictionary<StringValue, BufferedReader> newFiletable) {
        this.fileTable = newFiletable;
    }

    public IDictionary<StringValue, BufferedReader> getFileTable() {
        return this.fileTable;
    }

    public MyHeap getHeap() {
        return heap;
    }

    public String toLogString() {
        var sb = new StringBuilder();
        sb.append("Id: ").append(this.id).append("\n");
        sb.append("ExeStack:\n");
        exeStack.toList().forEach(s -> sb.append(s).append('\n'));
        sb.append("SymTable:\n");
        symTable.toMap().forEach((k, v) ->
                sb.append(k).append(" --> ").append(v).append('\n'));
        sb.append("Out:\n");
        out.toList().forEach(v -> sb.append(v).append('\n'));
        sb.append("FileTable:\n");
        fileTable.toMap().keySet().forEach(f -> sb.append(f.val()).append('\n'));
        sb.append("Heap:\n");
        new TreeMap<>(heap.getContent()).forEach((k, v)->sb.append(k).append(" --> ").append(v).append('\n'));
        return sb.toString();
    }

    public Optional<PrgState> oneStep() throws MyException {
        if (exeStack.isEmpty())
            throw new StatementException("program state stack is empty");
        IStmt crtStmt = exeStack.pop();
        return crtStmt.execute(this);
    }
}
