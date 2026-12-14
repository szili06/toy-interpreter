package interpreter.controller;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.IHeap;
import interpreter.model.stmt.IStmt;
import interpreter.repository.IRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.*;
import java.util.stream.Collectors;

import static interpreter.controller.GarbageCollector.*;

public class Controller {
    private final IRepository repo;
    private boolean displayFlag;
    private ExecutorService executor;
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();

    public Controller(IRepository repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    List<PrgState> removeCompletedPrg(List<PrgState> inPrgList) {
        return inPrgList.stream()
                .filter(PrgState::isNotCompleted)
                .collect(Collectors.toList());
        // a mutable list
    }

    void oneStepForAllPrg(List<PrgState> prgList) throws MyException, InterruptedException {
        for (PrgState prg : prgList) repo.logPrgStateExec(prg);
        // before the step
        List<Callable<Optional<PrgState>>> callList = prgList.stream()
                .map(p -> (Callable<Optional<PrgState>>) p::oneStep)
                .toList();
        List<PrgState> newPrgList = new ArrayList<>();
        for (Future<Optional<PrgState>> future : executor.invokeAll(callList)) {
            try {
                future.get().ifPresent(newPrgList::add);
                // a new thread?
            } catch (ExecutionException e) {
                // a statement failed
                if (e.getCause() instanceof MyException me) throw me;
                throw new MyException("unexpected error: " + e.getCause());
            }
        }
        prgList.addAll(newPrgList); // the new threads

        for (PrgState prg : prgList) {
            repo.logPrgStateExec(prg);
            if (displayFlag)
                display(prg);
        };
        repo.setPrgList(prgList);
        listeners.forEach(Runnable::run);
    }

    public void allStep() throws MyException, InterruptedException {
        executor = Executors.newFixedThreadPool(2);
        try {
            List<PrgState> prgList = removeCompletedPrg(repo.getPrgList());
            while (!prgList.isEmpty()) {
                collectGarbage(prgList);
                // section 2.7
                oneStepForAllPrg(prgList);
                prgList = removeCompletedPrg(repo.getPrgList());
            }
        } finally {
            executor.shutdownNow();
            // also after an error
        }
    }

    private void collectGarbage(List<PrgState> prgList) {
        Set<Integer> roots = getAddrFromSymTable(prgList.stream()
                .flatMap(p -> p.getSymTable().toMap().values().stream())
                .toList());
        // the values of ALL SymTables
        IHeap heap = prgList.getFirst().getHeap();
        // shared by all threads
        heap.setContent(safeGarbageCollector(roots, heap.getContent()));
    }

    public void display(PrgState state) {
        if(displayFlag) { IO.println(state.toString()); }
    }

    public boolean runOneRound() throws MyException, InterruptedException {
        if (executor == null)
            executor = Executors.newFixedThreadPool(2);
        // created at the first round
        List<PrgState> prgList = removeCompletedPrg(repo.getPrgList());
        if (prgList.isEmpty()) {
            // nothing left to execute
            shutdown();
            return false;
        }
        try {
            collectGarbage(prgList);
            // as in allStep
            oneStepForAllPrg(prgList);
            // sets the new list in repo
            return true;
        } catch (MyException | InterruptedException e) {
            shutdown();
            // the program cannot go on
            throw e;
        }
    }
    public boolean isFinished() {
        return removeCompletedPrg(repo.getPrgList()).isEmpty();
    }
    public List<PrgState> getPrgList() { return repo.getPrgList(); }
    // for the view
    public void shutdown() {
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
    }

    public void addChangeListener(Runnable listener) { listeners.add(listener); }
}
