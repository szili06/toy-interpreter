package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;

public record RelationalExp(IExp left, IExp right, RelOp op) implements IExp {

    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException {
        if(!(left.eval(symTable, heap) instanceof IntValue(int val)))
            throw new ExpressionException("Left operand is not an integer");
        if(!(right.eval(symTable, heap) instanceof IntValue(int val1)))
            throw new ExpressionException("Right operand is not an integer");

        return switch (op) {
            case EQ -> new BoolValue(val == val1);
            case LT -> new BoolValue(val < val1);
            case LTE -> new BoolValue(val <= val1);
            case GT -> new BoolValue(val > val1);
            case GTE -> new BoolValue(val >= val1);
            case NEQ -> new BoolValue(val != val1);
        };
    }

    @Override
    public IType typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        IType t1 = left.typecheck(typeEnv);
        IType t2 = right.typecheck(typeEnv);
        if (!t1.equals(new IntType()))
            throw new TypeCheckException("first operand of " + this + " is not an integer");
        if (!t2.equals(new IntType()))
            throw new TypeCheckException("second operand of " + this + " is not an integer");
        return new BoolType();
    }

    @Override
    public String toString() {
        return "(" + left + " " + op + " " + right + ")";
    }
}
