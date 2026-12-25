package com.college.placement.entity;

import jakarta.persistence.MappedSuperclass;
import java.io.Serializable;
import java.util.Objects;

/**
 * Abstract base entity demonstrating Inheritance and Abstraction.
 * Subclasses map directly to existing database primary keys without
 * introducing non-existent columns into college_placement_db.
 */
@MappedSuperclass
public abstract class BaseEntity<ID extends Serializable> implements Serializable {

    public abstract ID getId();

    public abstract void setId(ID id);

    public boolean isNew() {
        return getId() == null;
    }

    /**
     * Subclasses may override to provide a human-readable identifier (Polymorphism).
     */
    public String getDisplayLabel() {
        return getClass().getSimpleName() + "#" + (getId() != null ? getId() : "new");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        BaseEntity<?> other = (BaseEntity<?>) o;
        ID thisId = getId();
        return thisId != null && Objects.equals(thisId, other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return getDisplayLabel();
    }
}
