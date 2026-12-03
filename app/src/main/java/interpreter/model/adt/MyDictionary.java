package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.MyException;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class MyDictionary<K, V> implements IDictionary<K,V> {
    private final HashMap<K, V> map;
    public MyDictionary() {
        map = new HashMap<>();
    }
    @Override
    public synchronized boolean isDefined(K key) {
        return map.containsKey(key);
    }

    @Override
    public synchronized V lookup(K key) throws MyException {
        if(!map.containsKey(key)) throw new ADTException("key is not in dictionary");
        return map.get(key);
    }

    @Override
    public synchronized void put(K key, V val) throws MyException {
        if(map.containsKey(key)) throw new ADTException("dictionary already contains key");
        map.put(key, val);
    }

    @Override
    public synchronized void update(K key, V val) throws MyException {
        if(!map.containsKey(key)) throw new ADTException("dictionary doesn't contain key");
        map.replace(key, val);
    }

    @Override
    public synchronized void remove(K key) throws ADTException {
        if(!map.containsKey(key)) {
            throw new ADTException("dictionary doesn't contain key");
        }
        map.remove(key);
    }

    @Override
    public synchronized Map<K, V> toMap() {
        return Map.copyOf(map);
    }

    @Override
    public String toString() {
        return map.toString();
    }

    public synchronized IDictionary<K, V> copy() {
        IDictionary<K, V> newDictionary = new MyDictionary<>();
        for (Map.Entry<K, V> kvEntry : map.entrySet()) {
            try {
                newDictionary.put(kvEntry.getKey(), kvEntry.getValue());
            } catch (MyException e) {
                throw new RuntimeException(e);
            }
        }
        return newDictionary;
    }
}
