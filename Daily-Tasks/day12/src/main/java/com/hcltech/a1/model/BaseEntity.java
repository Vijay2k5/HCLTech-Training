package com.hcltech.a1.model;

import com.hcltech.a1.exception.ValidationException;
import java.util.Objects;

public abstract class BaseEntity<ID> {
    private final ID id;

    protected BaseEntity(ID id) {
        if (id == null || id.toString().isBlank()) {
            throw new ValidationException("ID must not be null or blank");
        }
        this.id = id;
    }

    public ID getId() {
        return id;
    }

    public abstract String describe();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseEntity<?> that = (BaseEntity<?>) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}