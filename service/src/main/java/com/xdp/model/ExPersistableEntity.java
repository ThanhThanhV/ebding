package com.xdp.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xdp.lib.models.PersistableEntity;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Transient;
import org.springframework.beans.BeanUtils;

@MappedSuperclass
public abstract class ExPersistableEntity<ID> extends PersistableEntity<ID> {

    @JsonIgnore
    @Transient
    private transient ExPersistableEntity<ID> savedState;

    @JsonIgnore
    public String getAuditPrimaryKey() {
        return this.getId() != null
                ? String.valueOf(this.getId())
                : null;
    }

    @JsonIgnore
    public String getAuditParentRefKey() {
        return null;
    }

    @JsonIgnore
    public String getAuditTypeId() {
        return null;
    }

    protected void saveState() {

        try {

            ExPersistableEntity<ID> snapshot =
                    (ExPersistableEntity<ID>) this.getClass()
                            .getDeclaredConstructor()
                            .newInstance();

            BeanUtils.copyProperties(this, snapshot, "savedState");

            this.savedState = snapshot;

        } catch (Exception ex) {

            throw new IllegalStateException(
                    "Cannot create saved state for "
                            + this.getClass().getName(),
                    ex
            );
        }
    }

    public ExPersistableEntity<ID> getSavedState() {
        return this.savedState;
    }

    protected ExPersistableEntity(
            ExPersistableEntityBuilder<ID, ?, ?> b
    ) {
        super(b);
    }

    public ExPersistableEntity() {
    }

    public abstract static class ExPersistableEntityBuilder<
            ID,
            C extends ExPersistableEntity<ID>,
            B extends ExPersistableEntityBuilder<ID, C, B>
            >
            extends PersistableEntityBuilder<ID, C, B> {

        public ExPersistableEntityBuilder() {
        }
    }
}