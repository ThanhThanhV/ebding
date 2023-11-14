package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
import org.apache.commons.lang.SerializationUtils;

import javax.persistence.EntityListeners;
import javax.persistence.MappedSuperclass;
import javax.persistence.PostLoad;
import javax.persistence.Transient;

//@EntityListeners(AuditTrailListener.class)
@MappedSuperclass
public abstract class ExPersistableEntity<ID> extends PersistableEntity<ID> {
    @Transient
    private transient ExPersistableEntity savedState;

    // @PostConstruct
    @PostLoad
    private void saveState(){
        this.savedState = (ExPersistableEntity)SerializationUtils.clone(this);
    }

    public ExPersistableEntity getSavedState() {
        return this.savedState;
    }

    protected ExPersistableEntity(ExPersistableEntityBuilder<ID, ?, ?> b) {
        super(b);
    }
    public ExPersistableEntity() {
    }

    public abstract static class ExPersistableEntityBuilder<ID, C extends ExPersistableEntity<ID>, B extends ExPersistableEntityBuilder<ID, C, B>> extends PersistableEntityBuilder<ID, C, B> {
        public ExPersistableEntityBuilder() {

        }
    }
}
