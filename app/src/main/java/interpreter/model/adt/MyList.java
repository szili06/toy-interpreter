package interpreter.model.adt;

import interpreter.exceptions.ADTException;

import java.util.ArrayList;
import java.util.List;

public class MyList<T> implements IList<T> {
    private final ArrayList<T> list;
    public MyList() {
        list = new ArrayList<>();
    }
    @Override
    public synchronized void add(T val) {
        list.add(val);
    }

    @Override
    public synchronized T get(int pos) throws ADTException {
        if(pos >= list.size() || pos < 0) throw new ADTException("position out of range");
        return list.get(pos);
    }

    @Override
    public synchronized int size() {
        return list.size();
    }

    @Override
    public synchronized List<T> toList() {
        return List.copyOf(list);
    }

    public String toString() {
        return list.toString();
    }
}
