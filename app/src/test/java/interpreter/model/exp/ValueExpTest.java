package interpreter.model.exp;

import interpreter.model.adt.MyDictionary;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValueExpTest {
    @Test
    void returnsValue() {
        var exp = new ValueExp(new IntValue(5));
        assertEquals(new IntValue(5), exp.eval(null, null));
    }

    @Test
    void testTypeCheckerReturnTypeOfValueOnSuccess () {
        var exp = new ValueExp(new IntValue(1));
        IType expType = exp.typecheck(new MyDictionary<>());
        assertEquals(new IntType(), expType);
    }
}