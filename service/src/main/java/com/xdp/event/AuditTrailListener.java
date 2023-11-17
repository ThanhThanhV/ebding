package com.xdp.event;

import com.xdp.lib.models.PersistableEntity;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.BiddingPackage;
import com.xdp.model.ExPersistableEntity;
import com.xdp.service.HistoryService;
import com.xdp.utils.constant.Constants;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import javax.persistence.*;

public class AuditTrailListener {
    private static Log log = LogFactory.getLog(AuditTrailListener.class);

//    @PreUpdate
//    @PreRemove
//    private <E extends ExPersistableEntity> void beforeAnyUpdate(E entity) {
//        //log.info("[Entity AUDIT] add/update/delete complete for user: " + entity.getId());
//    }

    @PostPersist
    private <E extends ExPersistableEntity> void afterCreate(E entity) {
//        StaticContextAccessor.getBean(HistoryService.class).auditLog(entity.getCompanyId(), entity.getUpdateBy(), Constants.ACTION_ADD, entity);
    }

    @PostUpdate
//    @PostRemove
    private <E extends ExPersistableEntity> void afterAnyUpdate(E entity) {
//        log.info("[Entity AUDIT] add/update/delete complete for user: " + entity.getId());
//        StaticContextAccessor.getBean(HistoryService.class).auditLog(entity.getCompanyId(), entity.getUpdateBy(), Constants.ACTION_UPDATE, entity);
    }
}
