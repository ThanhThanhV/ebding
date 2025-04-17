package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.DeliveryOrderItem;
import org.springframework.data.jpa.repository.Modifying;

import java.util.List;

public interface DeliveryOrderItemRepository extends BaseRepo<DeliveryOrderItem, Long> {
    List<DeliveryOrderItem> findByDeliveryOrderId(Long deliveryOrderId);
    @Modifying
    void deleteAllByDeliveryOrderIdAndCompanyId(Long deliveryOrderId, Long companyId);
}
