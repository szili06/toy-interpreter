package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.type.IType;
import interpreter.model.value.IValue;

public record VarExp(String var) implements IExp {
    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException {
        try {
            return symTable.lookup(var);
        } catch (MyException e) {
            throw new ExpressionException("variable not defined");
        }
    }

    @Override
    public String toString() {
        return var;
    }

    @Override
    public IType typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (!typeEnv.isDefined(var))
            throw new TypeCheckException("variable " + var + " is not declared");
        return typeEnv.lookup(var);
    }
}
