package com.hcltech.a1.repository;

import com.hcltech.a1.exception.ValidationException;
import com.hcltech.a1.model.BaseEntity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

public class InMemoryRepository<T extends BaseEntity<ID>, ID> implements CrudRepository<T, ID> {
    // Map: O(1) average lookup by primary key ID
    private final Map<ID, T> store = new HashMap<>();

    @Override
    public void save(T entity) {
        if (entity == null) {
            throw new ValidationException("Cannot save null entity");
        }
        store.put(entity.getId(), entity);
    }

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public boolean existsById(ID id) {
        return store.containsKey(id);
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public List<T> findBy(Predicate<? super T> filter) {
        List<T> matches = new ArrayList<>();
        for (T entity : store.values()) {
            if (filter.test(entity)) {
                matches.add(entity);
            }
        }
        return Collections.unmodifiableList(matches);
    }
}