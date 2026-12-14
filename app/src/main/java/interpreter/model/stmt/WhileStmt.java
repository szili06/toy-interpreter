package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.value.BoolValue;

import java.util.Optional;

public record WhileStmt(IExp cond, IStmt body) implements IStmt {
    // S13
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        // TODO: evaluate cond; not a BoolValue -> StatementException
        // true: push this, then push body; false: do nothing
        if (!(cond.eval(state.getSymTable(), state.getHeap()) instanceof BoolValue(boolean val))) {
            throw new StatementException("While loop condition is not BoolType");
        }
        if (val) {
            state.getExeStack().push(this);
            state.getExeStack().push(body);
        }
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {
        if (!cond.typecheck(typeEnv).equals(new BoolType()))
            throw new TypeCheckException("the condition of " + this + " is not a boolean");
        body.typecheck(typeEnv.copy());
        return typeEnv;
    }

    @Override public String toString() { return "(while (" + cond + ") " + body + ")"; }
}
