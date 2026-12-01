package com.hcltech.a1.repository;

import com.hcltech.a1.model.BaseEntity;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public interface CrudRepository<T extends BaseEntity<ID>, ID> {
    void save(T entity);
    Optional<T> findById(ID id);
    boolean existsById(ID id);
    List<T> findAll();
    List<T> findBy(Predicate<? super T> filter);
}