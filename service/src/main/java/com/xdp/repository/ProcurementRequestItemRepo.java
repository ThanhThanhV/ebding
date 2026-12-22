package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ProcurementPlanItem;
import com.xdp.model.ProcurementRequestItem;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface ProcurementRequestItemRepo extends BaseRepo<ProcurementRequestItem, Long> {
    List<ProcurementRequestItem> findAllByProcurementRequestId(Long procurementRequestId);
    List<ProcurementRequestItem> findAllByCompanyIdAndProcurementRequestId(Long cid, Long procurementRequestId);

    List<ProcurementRequestItem> findByCompanyIdAndProcurementRequestIdAndStatus(Long companyId, Long procurementRequestId, Integer status);

    List<ProcurementRequestItem> findByCompanyIdAndStatusAndProcurementRequestIdIn(Long companyId, Integer status, List<Long> procurementRequestIds);

    /** Ghi id dòng PR scm-po tương ứng với dòng YCMS (sau khi đồng bộ), chỉ đụng cột liên kết. */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("UPDATE ProcurementRequestItem i SET i.scmPrLineId = :lineId WHERE i.companyId = :cid AND i.id = :id")
    int updateScmPrLineId(@Param("cid") Long cid, @Param("id") Long id, @Param("lineId") Long lineId);
}
