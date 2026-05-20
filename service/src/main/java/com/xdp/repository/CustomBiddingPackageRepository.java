package com.xdp.repository;


import com.xdp.dto.BpBdInterface;
import com.xdp.model.BiddingPackage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Date;
import java.util.List;

public interface CustomBiddingPackageRepository {
    Page<BiddingPackage> customFilter(@Param("companyId") Long companyId,
                                      @Param("query") String query,
                                      @Param("state") List<String> state,
                                      @Param("biddingType") List<String> biddingType,
                                      @Param("partState") List<String> partState,
                                      @Param("vendorSelectionMethod") List<String> vendorSelectionMethod,
                                      @Param("contractType") List<String> contractType,
                                      @Param("biddingPackageType") List<String> biddingPackageType,
                                      @Param("prNumbers") List<String> prNumbers,
                                      @Param("buyerCodes") List<String> buyerCodes,
                                      @Param("isCanceled") Integer isCanceled,
                                      @Param("canCancel") Integer canCancel,
                                      @Param("overCostEstimate") String overCostEstimate,
                                      @Param("full") Integer full,
                                      @Param("userIds") List<String> userIds,
                                      @Param("groups") List<String> groups,
                                      @Param("orgId") String orgId,
                                      @Param("closeTimeStart") Date closeTimeStart,
                                      @Param("closeTimeEnd") Date closeTimeEnd,
                                      @Param("filterCloseTime") Integer filterCloseTime,
                                      @Param("taxNumber") String taxNumber,
                                      Pageable pageable);

    Page<BiddingPackage> customFilter(
            @Param("companyId") Long companyId,
            @Param("query") String query,
            @Param("state") List<String> state,
            @Param("biddingType") List<String> biddingType,
            @Param("partState") List<String> partState,
            @Param("vendorSelectionMethod") List<String> vendorSelectionMethod,
            @Param("contractType") List<String> contractType,
            @Param("biddingPackageType") List<String> biddingPackageType,
            @Param("prNumbers") List<String> prNumbers,
            @Param("buyerCodes") List<String> buyerCodes,
            @Param("isCanceled") Integer isCanceled,
            @Param("canCancel") Integer canCancel,
            @Param("overCostEstimate") String overCostEstimate,
            @Param("full") Integer full,
            @Param("userIds") List<String> userIds,
            @Param("groups") List<String> groups,
            @Param("orgId") String orgId,
            @Param("closeTimeStart") Instant closeTimeStart,
            @Param("closeTimeEnd") Instant closeTimeEnd,
            @Param("filterCloseTime") Integer filterCloseTime,
            @Param("taxNumber") String taxNumber,
            Pageable pageable
    );
}
