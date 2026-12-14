package com.hcl.parking.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryRepository<T, ID> implements CrudRepository<T, ID> {
    // LinkedHashMap preserves insertion order while providing O(1) lookups
    private final Map<ID, T> store = new LinkedHashMap<>();

    @Override
    public T save(ID id, T entity) {
        store.put(id, entity);
        return entity;
    }

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void deleteById(ID id) {
        store.remove(id);
    }
}