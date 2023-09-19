package com.xdp.event;

import com.xdp.model.BiddingPackage;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import javax.persistence.*;

public class AuditTrailListener {
    private static Log log = LogFactory.getLog(AuditTrailListener.class);

    @PrePersist
    @PreUpdate
    @PreRemove
    private void beforeAnyUpdate(BiddingPackage entity) {
        if (entity.getId() == null) {
            log.info("[Entity AUDIT] About to add a user");
        } else {
            log.info("[Entity AUDIT] About to update/delete user: " + entity.getId());
        }
    }

    @PostPersist
    @PostUpdate
    @PostRemove
    private void afterAnyUpdate(BiddingPackage entity) {
        log.info("[Entity AUDIT] add/update/delete complete for user: " + entity.getId());
    }
}
