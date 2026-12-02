package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Optional;

public record ReadFileStmt(IExp exp, String varName) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        try {
            IValue fileName = exp.eval(state.getSymTable(), state.getHeap());
            if (!(fileName instanceof StringValue)) {
                throw new StatementException("filename not a string!");
            }
            if (!state.getFileTable().isDefined((StringValue) fileName)) {
              throw new StatementException("file " + fileName + " not opened!");
            }

            if (!state.getSymTable().isDefined(varName)) {
                throw new StatementException("readFile: variable " + varName + " is not declared");
            }
            if (!(state.getSymTable().lookup(varName) instanceof IntValue)) {
                throw new StatementException("variable not of type int!");
            }

            BufferedReader reader = state.getFileTable().lookup((StringValue) fileName);

            String line = reader.readLine();

            if(line == null) {
                state.getSymTable().update(varName, new IntValue(0));
                return Optional.empty();
            }

            IntValue val = new IntValue(Integer.parseInt(line.strip()));

            state.getSymTable().update(varName, val);
        } catch (IOException e) {
            throw new StatementException("reading from file threw " + e.getMessage());
        } catch (NumberFormatException e) {
            throw new StatementException("reading from file didn't return integer");
        }

        return Optional.empty();
    }

    @Override
    public String toString() {
        return "readFile(" + exp + ", " + varName + ")";
    }
}
