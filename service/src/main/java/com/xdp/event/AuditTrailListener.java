package com.xdp.event;

import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.ExPersistableEntity;
import com.xdp.utils.constant.Constants;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostRemove;
import jakarta.persistence.PostUpdate;
import org.springframework.context.ApplicationContext;

public class AuditTrailListener {

    @PostPersist
    private <E extends ExPersistableEntity<?>> void afterCreate(E entity) {
        publish(entity, Constants.ACTION_ADD);
    }

    @PostUpdate
    private <E extends ExPersistableEntity<?>> void afterAnyUpdate(E entity) {
        publish(entity, Constants.ACTION_UPDATE);
    }

    @PostRemove
    private <E extends ExPersistableEntity<?>> void afterAnyRemove(E entity) {
        publish(entity, Constants.ACTION_DELETE);
    }

    private <E extends ExPersistableEntity<?>> void publish(E entity, String action) {
        SpringContextHolder.publishEvent(
                new AsyncAuditEvent(this, entity.getCompanyId(), 0, action, entity)
        );
    }
}