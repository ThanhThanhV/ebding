package com.xdp.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
import org.apache.commons.lang.SerializationUtils;

import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PostLoad;
import jakarta.persistence.Transient;

//@EntityListeners(AuditTrailListener.class)
@MappedSuperclass
public abstract class ExPersistableEntity<ID> extends PersistableEntity<ID> {
    @JsonIgnore
    @Transient
    private transient ExPersistableEntity savedState;
//    @Transient
//    protected transient String auditPrimaryKey = "id";
//    @Transient
//    protected transient String auditParentRefKey = null;
    @JsonIgnore
    public String getAuditPrimaryKey() {
        return (String) this.getId();
    }

    @JsonIgnore
    public String getAuditParentRefKey() {
        return null;
    }

    @JsonIgnore
    public String getAuditTypeId() {
        return null;
    }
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

//    public String getAuditPrimaryKey() {
//        return this.auditPrimaryKey;
//    }
//
//    public String getAuditParentRefKey() {
//        return this.auditParentRefKey;
//    }
}
