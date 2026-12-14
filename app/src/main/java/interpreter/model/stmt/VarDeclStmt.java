package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;

import java.util.Optional;

public record VarDeclStmt(String name, IType type) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        if(symTable.isDefined(name)) {
            throw new StatementException("variable " + name + " already declared");
        }
        var val = type.defaultValue();
        symTable.put(name, val);
        return Optional.empty();
    }

    @Override
    public String toString() {
        return type + " " + name;
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {
        if (typeEnv.isDefined(name))
            throw new TypeCheckException("variable " + name + " is already declared");
        typeEnv.put(name, type);
        return typeEnv;
    }
}
