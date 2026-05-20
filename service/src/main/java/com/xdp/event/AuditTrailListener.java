package com.xdp.event;

import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.ExPersistableEntity;
import com.xdp.utils.constant.Constants;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostRemove;
import jakarta.persistence.PostUpdate;
import org.springframework.context.ApplicationEventPublisher;

public class AuditTrailListener {

    public AuditTrailListener() {
    }

    @PostPersist
    private <E extends ExPersistableEntity<?>> void afterCreate(E entity) {
        getPublisher().publishEvent(
                new AsyncAuditEvent(this, entity.getCompanyId(), 0, Constants.ACTION_ADD, entity)
        );
    }

    @PostUpdate
    private <E extends ExPersistableEntity<?>> void afterAnyUpdate(E entity) {
        getPublisher().publishEvent(
                new AsyncAuditEvent(this, entity.getCompanyId(), 0, Constants.ACTION_UPDATE, entity)
        );
    }

    @PostRemove
    private <E extends ExPersistableEntity<?>> void afterAnyRemove(E entity) {
        getPublisher().publishEvent(
                new AsyncAuditEvent(this, entity.getCompanyId(), 0, Constants.ACTION_DELETE, entity)
        );
    }

    private ApplicationEventPublisher getPublisher() {
        return StaticContextAccessor.getBean(ApplicationEventPublisher.class);
    }

}