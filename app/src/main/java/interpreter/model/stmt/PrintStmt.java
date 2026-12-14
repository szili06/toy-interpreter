package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.type.StringType;

import java.util.Optional;

public record PrintStmt(IExp exp) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var val = exp.eval(state.getSymTable(), state.getHeap());
        state.getOut().add(val);
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        IType printableType = exp.typecheck(typeEnv);

        if (!printableType.equals(new StringType())) {
            throw new TypeCheckException("Printable of " + this + " not a string");
        }
        return typeEnv;
    }

    @Override
    public String toString() {
        return "print(" + exp + ")";
    }
}
