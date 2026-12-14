package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.type.StringType;
import interpreter.model.value.StringValue;

import java.io.IOException;
import java.util.Optional;

public record CloseRFileStmt(IExp exp) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        if (!(exp.eval(state.getSymTable(), state.getHeap()) instanceof StringValue fileName)) {
            throw new StatementException("closeRFile: " + exp + " is not a string");
        }
        if (!state.getFileTable().isDefined(fileName)) {
            throw new StatementException("closeRFile: file " + fileName + " is not open");
        }

        try {
            var file = state.getFileTable().lookup(fileName);
            file.close();
            state.getFileTable().remove(fileName);
        } catch (IOException e) {
            throw new StatementException("IO error when closing file!");
        }
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        IType expType = exp.typecheck(typeEnv);

        if (!expType.equals(new StringType())) {
            throw new TypeCheckException("filename for " + this + "is not a string");
        }
        return typeEnv;
    }

    @Override
    public String toString() {
        return "closeRFile(" + exp + ")";
    }
}
