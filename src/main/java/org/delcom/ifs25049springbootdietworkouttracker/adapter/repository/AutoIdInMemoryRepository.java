package org.delcom.ifs25049springbootdietworkouttracker.adapter.repository;

import java.util.function.BiFunction;
import java.util.function.ToIntFunction;

/**
 * Repository in-memory dengan penomoran ID otomatis untuk entity yang dibuat dengan ID 0.
 * Dipakai pada unit test sebagai pengganti repository JDBC.
 */
public abstract class AutoIdInMemoryRepository<T> extends InMemoryRepository<T, Integer> {
    private final ToIntFunction<T> idOf;
    private final BiFunction<T, Integer, T> withId;
    private int counter = 0;

    protected AutoIdInMemoryRepository(ToIntFunction<T> idOf, BiFunction<T, Integer, T> withId) {
        super(idOf::applyAsInt);
        this.idOf = idOf;
        this.withId = withId;
    }

    @Override
    public T save(T entity) {
        counter++;
        T stored = withId.apply(entity, counter);
        data.add(stored);
        return stored;
    }

    @Override
    public void update(T entity) {
        int id = idOf.applyAsInt(entity);
        for (int i = 0; i < data.size(); i++) {
            if (idOf.applyAsInt(data.get(i)) == id) {
                data.set(i, entity);
                return;
            }
        }
    }
}
