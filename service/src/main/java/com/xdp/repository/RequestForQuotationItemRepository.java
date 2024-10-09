package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.RequestForQuotationItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RequestForQuotationItemRepository extends BaseRepo<RequestForQuotationItem, String> {
    Page<RequestForQuotationItem> findByCompanyIdAndRfqNumber(Long companyId, String rfqNumber, Pageable pageable);
    Page<RequestForQuotationItem> findByRfqNumber(String rfqNumber, Pageable pageable);

    List<RequestForQuotationItem> findByCompanyIdAndRfqNumber(Long companyId, String rfqNumber);

    List<RequestForQuotationItem> findByRfqNumberAndPrNumberAndItemNumberIn
            (String rfqNumber, String prNumber, List<String> itemNumbers);

    List<RequestForQuotationItem> findByCompanyIdAndRfqNumberIn(Long companyId, List<String> rfqNumber);
    List<RequestForQuotationItem> findByBiddingPackageId(String biddingPackageId);

    List<RequestForQuotationItem> findByCompanyIdAndBiddingPackageIdAndMaterialCodeInAndStatus(Long companyId, String biddingPackageId, List<String> materialCodes, Integer status);
}
