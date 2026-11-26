package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ProcurementPlanItem;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcurementPlanItemRepository extends BaseRepo<ProcurementPlanItem, Long> {

    List<ProcurementPlanItem> findAllByProcurementPlanId(Long procurementPlanId);

    /** Toàn bộ dòng KHMS của công ty — dùng chuyển id hàng sang danh mục MD mới (ItemCatalogMigrationService). */
    List<ProcurementPlanItem> findAllByCompanyId(Long companyId);
}
