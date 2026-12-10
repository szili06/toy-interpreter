package interpreter.model;

import interpreter.exceptions.StatementException;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrgStateTest {

    @Test
    void distinctIds() {
        PrgState state1 = PrgState.of(new NopStmt());
        PrgState state2 = PrgState.of(new NopStmt());
        PrgState state3 = PrgState.of(new NopStmt());
        PrgState state4 = PrgState.of(new NopStmt());
        assertTrue(state1.getId() != state2.getId());
        assertTrue(state1.getId() != state3.getId());
        assertTrue(state1.getId() != state4.getId());
        assertTrue(state2.getId() != state3.getId());
        assertTrue(state2.getId() != state4.getId());
        assertTrue(state3.getId() != state4.getId());
    }

    @Test
    void oneStepOnEmptyExeStackThrows() {
        PrgState state = PrgState.of(new NopStmt());
        assertDoesNotThrow(state::oneStep);
        assertThrows(StatementException.class, state::oneStep);
    }

    @Test
    void isNotCompletedOnlyWhileExeStackNotEmpty() {
        PrgState state = PrgState.of(new NopStmt());
        assertTrue(state.isNotCompleted());
        assertDoesNotThrow(state::oneStep);
        assertFalse(state.isNotCompleted());
    }
}