package interpreter.model.stmt;

import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.ValueExp;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CloseRFileStmtTest {
    @TempDir
    Path dir;
    private PrgState state;
    private ValueExp file;

    @BeforeEach
    void setUp() throws Exception {
        Path f = dir.resolve("numbers.in");
        Files.writeString(f, "7\n");
        file = new ValueExp(new StringValue(f.toString()));
        state = PrgState.of(new NopStmt());
        new OpenRFileStmt(file).execute(state);
    }

    @Test
    void testWorks() {
        assertEquals(Optional.empty(), assertDoesNotThrow(() -> new CloseRFileStmt(file).execute(state)));
        assertFalse(state.getFileTable().isDefined((StringValue) file.eval(state.getSymTable(), state.getHeap())));
    }

    @Test
    void assertNotStringFilenameThrows() {
        assertThrows(StatementException.class, () -> new CloseRFileStmt(new ValueExp(new IntValue(2))).execute(state));
    }

    @Test
    void assertFileNotInFileTableThrows() {
        assertThrows(StatementException.class, () -> new CloseRFileStmt(new ValueExp(new StringValue("nonexistingfile.txt"))).execute(state));
    }

    @Test
    void testTypeCheckerOnNonStringFilenameThrows() {
        var stmt = new CloseRFileStmt(new ValueExp(new BoolValue(true)));
        assertThrows(TypeCheckException.class, () -> stmt.typecheck(new MyDictionary<>()));
    }

    @Test
    void testTypeCheckerWorks() {
        var stmt = new CloseRFileStmt(new ValueExp(new StringValue("aaa")));
        assertDoesNotThrow(() -> stmt.typecheck(new MyDictionary<>()));
    }
}