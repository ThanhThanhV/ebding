package com.xdp.event;

import com.xdp.model.ExPersistableEntity;
import com.xdp.utils.constant.Constants;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.context.ApplicationEventPublisher;

import jakarta.persistence.*;
import java.util.HashMap;

public class AuditTrailListener {
    private static Log log = LogFactory.getLog(AuditTrailListener.class);
    private final ApplicationEventPublisher applicationEventPublisher;

    public AuditTrailListener(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

//    @PreUpdate
//    @PreRemove
//    private <E extends ExPersistableEntity> void beforeAnyUpdate(E entity) {
//        //log.info("[Entity AUDIT] add/update/delete complete for user: " + entity.getId());
//    }

    @PostPersist
    private <E extends ExPersistableEntity> void afterCreate(E entity) {
//        StaticContextAccessor.getBean(HistoryService.class).auditLog(entity.getCompanyId(), entity.getUpdateBy(), Constants.ACTION_ADD, entity);
        applicationEventPublisher.publishEvent(new AsyncAuditEvent(this, entity.getCompanyId(), 0, Constants.ACTION_ADD, entity));
    }

    @PostUpdate
//    @PostRemove
    private <E extends ExPersistableEntity> void afterAnyUpdate(E entity) {
//        log.info("[Entity AUDIT] add/update/delete complete for user: " + entity.getId());
//        StaticContextAccessor.getBean(HistoryService.class).auditLog(entity.getCompanyId(), entity.getUpdateBy(), Constants.ACTION_UPDATE, entity);
        applicationEventPublisher.publishEvent(new AsyncAuditEvent(this, entity.getCompanyId(), 0, Constants.ACTION_UPDATE, entity));
    }

    @PostRemove
    private <E extends ExPersistableEntity> void afterAnyRemove(E entity) {
//        log.info("[Entity AUDIT] add/update/delete complete for user: " + entity.getId());
//        StaticContextAccessor.getBean(HistoryService.class).auditLog(entity.getCompanyId(), entity.getUpdateBy(), Constants.ACTION_UPDATE, entity);
        applicationEventPublisher.publishEvent(new AsyncAuditEvent(this, entity.getCompanyId(), 0, Constants.ACTION_DELETE, entity));
    }
}
