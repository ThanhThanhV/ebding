package com.xdp.repository;


import com.xdp.model.BiddingPackage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;

import java.time.Instant;
import java.util.*;

public class CustomBiddingPackageRepositoryImpl implements CustomBiddingPackageRepository {
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<BiddingPackage> customFilter(@Param("companyId") Long companyId,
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
                                             Pageable pageable) {

        HashMap<String, Object> _params = new HashMap<>();
        _params.put("companyId", companyId);
        _params.put("query", query);
        _params.put("state", state);
        _params.put("biddingType", biddingType);
        _params.put("vendorSelectionMethod", vendorSelectionMethod);
        _params.put("contractType", contractType);
        _params.put("biddingPackageType", biddingPackageType);
        _params.put("prNumbers", prNumbers);
        _params.put("buyerCodes", buyerCodes);
        _params.put("isCanceled", isCanceled);
        _params.put("canCancel", canCancel);
        _params.put("overCostEstimate", overCostEstimate);
        _params.put("full", full);
        _params.put("userIds", userIds);
        _params.put("groups", groups);
        _params.put("orgId", orgId);
        _params.put("closeTimeStart", closeTimeStart);
        _params.put("closeTimeEnd", closeTimeEnd);
        _params.put("filterCloseTime", filterCloseTime);

        StringBuilder queryStr = new StringBuilder("select DISTINCT pa from BiddingPackage pa ");
        StringBuilder queryCountStr = new StringBuilder("select count(DISTINCT pa.id) from BiddingPackage pa ");

        List<String> sqlSections = new ArrayList<>();

        if (partState != null) {
            sqlSections.add(" inner join BiddingPackagePart bpp on pa.code = bpp.biddingPackageCode ");
        }
        if (taxNumber != null && taxNumber != "") {
            sqlSections.add(" inner join BiddingPackageVendor bpv on pa.code = bpv.biddingPackageCode ");
        }

        sqlSections.add(" left join Share s on s.status = 1 and  pa.code = s.refId and s.refType = 'BiddingPackage' ");

        sqlSections.add(" where pa.companyId = :companyId " +
                "  and pa.status = 1 " +
                "  and (((lower(pa.code)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
                "    or ((lower(pa.email)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')" +
                "    or ((lower(pa.buyerFullName)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')" +
                "    or ((lower(pa.prNumbers)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')" +
                "    or (lower(pa.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
                "  and (pa.state in (:state) or COALESCE(:state, '#') = '#') " +
                "  and (pa.biddingType in (:biddingType) or COALESCE(:biddingType, '#') = '#') " +
                "  and (pa.vendorSelectionMethod in (:vendorSelectionMethod) or COALESCE(:vendorSelectionMethod, '#') = '#') " +
                "  and (pa.contractType in (:contractType) or COALESCE(:contractType, '#') = '#') " +
                "  and (pa.biddingPackageType in (:biddingPackageType) or COALESCE(:biddingPackageType, '#') = '#') " +
                "  and (pa.prNumbers in (:prNumbers) or COALESCE(:prNumbers, '#') = '#')" +
                "  and (pa.buyer in (:buyerCodes) or COALESCE(:buyerCodes, '#') = '#')" +
                "  and ((pa.partCodes <> pa.currentPartCodes or pa.state = 'CANCEL') or COALESCE(:isCanceled, 0) = 0) " +
                "  and (pa.currentPartCodes IS NOT NULL or COALESCE(:canCancel, 0) = 0) " +
                "  and ((pa.filterCloseTime IS NULL and COALESCE(:filterCloseTime, 0) = 0) or pa.filterCloseTime BETWEEN :closeTimeStart AND :closeTimeEnd) " +
                "  and (pa.overCostEstimate = (:overCostEstimate) or COALESCE(:overCostEstimate, '#') = '#') " +
                "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
                "      or (s.grantType = 'Group' and s.grantId in (:groups)) " +
                "      or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
                "      or pa.createBy in (:userIds) or COALESCE(:full, 0) = 1) ");

        if (partState != null) {
            sqlSections.add(" and (bpp.state in (:partState) or COALESCE(:partState, '#') = '#') ");
            _params.put("partState", partState);
        }
        if (taxNumber != null && taxNumber != "") {
            sqlSections.add(" and bpv.taxIdentificationNumber = :taxNumber ");
            _params.put("taxNumber", taxNumber);
        }


        sqlSections.forEach((itemStr) -> {
            queryStr.append(itemStr + " ");
            queryCountStr.append(itemStr + " ");
        });
        queryStr.append(" ORDER BY pa.createDate DESC ");
        Query _query = entityManager.createQuery(queryStr.toString(), BiddingPackage.class);
        Query _queryTotal = entityManager.createQuery(queryCountStr.toString());

        int pageNumber = pageable.getPageNumber();
        int pageSize = pageable.getPageSize();

        _query.setFirstResult((pageNumber) * pageSize);
        _query.setMaxResults(pageSize);

        for (Map.Entry<String, Object> item : _params.entrySet()) {
            _query.setParameter(item.getKey(), item.getValue());
            _queryTotal.setParameter(item.getKey(), item.getValue());
        }

        List dataList = _query.getResultList();

        long countResult = (long) _queryTotal.getSingleResult();
        int i = (int) countResult;
//
//        List<BiddingPackage> dataList = new ArrayList<>();  // Khởi tạo danh sách trống
//
//        try {
//            // Thực hiện truy vấn và lấy kết quả
//            dataList = _query.getResultList();
//        } catch (Exception e) {
//            // Bắt ngoại lệ và xử lý (nếu cần)
//            e.printStackTrace();  // Ghi log hoặc xử lý lỗi tùy trường hợp
//        }
//
//// Nếu danh sách kết quả trống hoặc null, xử lý trả về
//        if (dataList == null || dataList.isEmpty()) {
//            return new PageImpl<>(Collections.emptyList(), pageable, 0);
//        }
//        long countResult = (long) _queryTotal.getSingleResult();
//        int i = (int) countResult;

        return new PageImpl<>(dataList, pageable, i);
    }

    @Override
    public Page<BiddingPackage> customFilter(Long companyId, String query, List<String> state, List<String> biddingType, List<String> partState, List<String> vendorSelectionMethod, List<String> contractType, List<String> biddingPackageType, List<String> prNumbers, List<String> buyerCodes, Integer isCanceled, Integer canCancel, String overCostEstimate, Integer full, List<String> userIds, List<String> groups, String orgId, Instant closeTimeStart, Instant closeTimeEnd, Integer filterCloseTime, String taxNumber, Pageable pageable) {
        return null;
    }
}
