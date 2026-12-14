package interpreter.controller;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyList;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.*;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Ref;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static interpreter.view.Examples.*;
import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {
    @TempDir
    Path dir;

    private PrgState run(IStmt program) throws MyException, InterruptedException {
        PrgState state = PrgState.of(program);
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();
        return state;
    }

    static Stream<Arguments> programs() {
        return Stream.of(
                Arguments.of(EX1, List.of(new IntValue(2))),
                Arguments.of(EX2, List.of(new IntValue(18))),
                Arguments.of(EX3, List.of(new IntValue(2))),
                Arguments.of(EX5, List.of(new IntValue(5))),
                Arguments.of(EX6, List.of(new RefValue(1, new IntType()), new RefValue(2, new RefType(new IntType())))), Arguments.of(EX7, List.of(new IntValue(20), new IntValue(25))),
                Arguments.of(EX8, List.of(new IntValue(20), new IntValue(35))),
                Arguments.of(EX9, List.of(new IntValue(20))),
                Arguments.of(EX10, List.of(new IntValue(4), new IntValue(3), new IntValue(2), new IntValue(1), new IntValue(0)))
                );
    }

    @Test
    void ex11OutputInAnyOrder() throws MyException, InterruptedException {
        List<IValue> out = run(EX11).getOut().toList();
        var expected = new ArrayList<IValue>(List.of(new IntValue(10), new IntValue(30), new IntValue(32), new IntValue(30)));
        assertEquals(expected.size(), out.size());
        out.forEach(v -> assertTrue(expected.remove(v)));
    }

    @ParameterizedTest(name = "program {index}")
    @MethodSource("programs")
    void testProg(IStmt program, List<IValue> expected) throws ADTException {
        var state = PrgState.of(program);
        var repo  = new Repository(state, dir.resolve("log.txt").toString());
        assertDoesNotThrow(() -> new Controller(repo, false).allStep());
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(expected.size(), state.getOut().size());
        assertEquals(expected, state.getOut().toList());
    }

    @Test
    void TestProgFourOnEmpty() throws MyException, IOException, InterruptedException {
        Path in = dir.resolve("test.in");
        Files.writeString(in, "");
        PrgState s = run(Examples.fileExample(in.toString()));
        assertEquals(new IntValue(0), s.getOut().get(0));
        assertEquals(new IntValue(0), s.getOut().get(1));
        assertTrue(s.getFileTable().toMap().isEmpty());
    }

    @Test
    void logFileContainsTheFourSectionsInOrder() throws IOException {
        var state = PrgState.of(new PrintStmt(new ValueExp(new IntValue(2))));
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        var controller = new Controller(repo, false);
        assertDoesNotThrow(controller::allStep);
        String log = Files.readString(dir.resolve("log.txt"));
        int a = log.indexOf("ExeStack:"), b = log.indexOf("SymTable:"),
                c = log.indexOf("Out:"),
                d = log.indexOf("FileTable:");
        assertTrue(0 <= a && a < b && b < c && c < d);
    }

    @Test
    void removeCompletedPrgOnlyKeepsRunningStates() throws MyException {
        var state1 = PrgState.of(new NopStmt());
        var state2 = PrgState.of(new NopStmt());
        var state3 = PrgState.of(new NopStmt());
        var prgStateList = new ArrayList<PrgState>();
        prgStateList.add(state1);
        prgStateList.add(state2);
        prgStateList.add(state3);

        var repo = new Repository(state1, dir.resolve("log.txt").toString());
        repo.setPrgList(prgStateList);
        var controller = new Controller(repo, false);

        ArrayList<PrgState> testList;
        testList = new ArrayList<>();
        testList.add(state1);
        testList.add(state2);
        testList.add(state3);

        state1.oneStep();

        testList.remove(state1);
        List<PrgState> newList = controller.removeCompletedPrg(repo.getPrgList());

        assertTrue(newList.containsAll(testList));
        assertFalse(newList.contains(state1));
    }

    @Test
    void gcKeepsLocationReachableOnlyFromChild() throws MyException, InterruptedException {
        // Ref int a; new(a, 5); fork(nop; nop; print(rH(a))); new(a, 7); nop; nop; nop
        IStmt child = new CompStmt(new NopStmt(),
                new CompStmt(new NopStmt(), new PrintStmt(new ReadHeapExp(new VarExp("a")))));
        IStmt program = new CompStmt(new VarDeclStmt("a", new RefType(new IntType())),
                new CompStmt(new NewStmt("a", new ValueExp(new IntValue(5))),
                new CompStmt(new ForkStmt(child),
                new CompStmt(new NewStmt("a", new ValueExp(new IntValue(7))),
                new CompStmt(new NopStmt(), new CompStmt(new NopStmt(), new NopStmt()))))));
        PrgState state = run(program);
        assertEquals(List.of(new IntValue(5)), state.getOut().toList());
    }

    private Controller controllerFor(IStmt program) throws Exception {
        return new Controller(new Repository(PrgState.of(program), "build/test-log.txt"), false);
    }
    @Test
    void forkCreatesASecondProgramStateInTheSameRound() throws Exception {
        Controller controller = controllerFor(Examples.EX11);
        int maxStates = 0;
        while (controller.runOneRound())
            maxStates = Math.max(maxStates, controller.getPrgList().size());
        assertEquals(2, maxStates);
        assertTrue(controller.isFinished());
    }
    @Test
    void roundByRoundGivesTheSameOutputAsAllStep() throws Exception {
        Controller controller = controllerFor(Examples.EX11);
        while (controller.runOneRound()) { }
        List<String> output = controller.getPrgList().getFirst().getOut().toList()
                .stream().map(Object::toString).toList();
        assertEquals(List.of("10", "30", "32", "30"), output);
    }
    @Test
    void aFinishedProgramIsNotExecutedAgain() throws Exception {
        Controller controller = controllerFor(Examples.EX1);
        while (controller.runOneRound()) { }
        assertFalse(controller.runOneRound());
        // no exception, nothing happens
    }

    @Test
    void testIsFinishedWorks() throws Exception {
        Controller controller = controllerFor(Examples.EX1);
        assertFalse(controller.isFinished());
        while (controller.runOneRound()) { }
        assertTrue(controller.isFinished());
    }
}