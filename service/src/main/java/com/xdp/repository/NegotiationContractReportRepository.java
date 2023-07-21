package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.NegotiationContractReport;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface NegotiationContractReportRepository extends JpaRepository<NegotiationContractReport, String>, BaseRepo<NegotiationContractReport, String> {
    List<NegotiationContractReport> findByTypeAndBiddingCodeAndStatus(String type, String biddingCode, int status);
    List<NegotiationContractReport> findByTypeAndBiddingCodeAndStateNotAndStatusAndTaskIsNullAndConfirm(String type, String biddingCode, String state, int status, Boolean confirm);
    List<NegotiationContractReport> findByTypeAndBiddingCodeAndStateNotInAndConfirmAndStatusAndTaskIsNull(String type, String biddingCode, Set<String> state, Boolean confirm, int status);
    List<NegotiationContractReport> findByTypeInAndBiddingCodeAndStateInAndStatusAndTaskIsNull(List<String> type, String biddingCode, Set<String> state, int status);
    List<NegotiationContractReport> findByTypeInAndBiddingCodeAndStateNotInAndConfirmAndStatusAndTaskIsNull(List<String> type, String biddingCode, Set<String> state, Boolean confirm, int status);
    List<NegotiationContractReport> findByTypeAndStateIn(String type, Set<String> state);
//    List<NegotiationContractReport> findByTypeAndBiddingCodeAndStateAndVendorCode(String type, String biddingCode, String state, String vendorCode);
    List<NegotiationContractReport> findByTypeAndBiddingCodeAndStateAndStatusAndTaskIsNullOrderByCreateDateDesc(String type, String biddingCode, String state, int status);
    List<NegotiationContractReport> findByTypeAndBiddingCodeAndConfirmAndStatusAndTaskIsNullOrderByCreateDateDesc(String type, String biddingCode, Boolean confirm, int status);
    List<NegotiationContractReport> findByTypeAndBiddingCodeAndStateNotInAndConfirmAndStatusAndTaskIsNullOrderByCreateDateDesc(String type, String biddingCode, Set<String> state, Boolean confirm, int status);
    List<NegotiationContractReport> findByTypeAndBiddingCodeAndStateInAndStatusAndTaskIsNullOrderByCreateDateDesc(String type, String biddingCode, Set<String> state, int status);

    @Query(value = "select br " +
            "from NegotiationContractReport as br " +
            "where br.companyId = :companyId " +
            "  and br.status = 1 " +
            "  and ((lower(br.biddingCode) like concat('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
            "    or (lower(br.biddingName) like concat('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
            "    ) " +
            "  and (br.biddingCode = :biddingCode or COALESCE(:biddingCode, '#') = '#') " +
            "  and (br.state in (:state) or COALESCE(:state, '#') = '#') " +
            "  and (br.type = :type or COALESCE(:type, '#') = '#') " +
            "  and (br.vendorSelectionMethod in (:vendorSelectionMethod) or COALESCE(:vendorSelectionMethod, '#') = '#') " +
            "  and (br.vendorSelectionType in (:vendorSelectionType) or COALESCE(:vendorSelectionType, '#') = '#') " +
            "order by br.createDate desc")
    Page<NegotiationContractReport> filter(@Param("companyId") Long companyId,
                               @Param("letter") String letter,
                               @Param("biddingCode") String biddingCode,
                               @Param("state") List<String> state,
                               @Param("type") String type,
                               @Param("vendorSelectionMethod") List<String> vendorSelectionMethod,
                               @Param("vendorSelectionType") List<String> vendorSelectionType,
                               Pageable pageable);

    Optional<NegotiationContractReport> findByIdAndStateInAndStatusAndConfirm(String id, Set<String> states, int status, Boolean confirm);
    Optional<NegotiationContractReport> findByIdAndStateNotInAndStatusAndConfirm(String id, Set<String> states, int status, Boolean confirm);
    List<NegotiationContractReport> findByCompanyIdAndBiddingCodeAndStateNotInAndStatusAndConfirm(Long companyId, String biddingCode, Set<String> states, int status, Boolean confirm);

    List<NegotiationContractReport> findByCompanyIdAndBiddingCodeAndStatusAndStateNot
            (Long companyId, String biddingCode, int status, String state);

    List<NegotiationContractReport> findByCompanyIdAndStatusAndTypeAndTaskIsNullAndStateNotInAndConfirm(Long companyId, int status, String type, Set<String> state, Boolean confirm);

    List<NegotiationContractReport> findByCompanyIdAndTypeAndTaskIsNullAndStatusAndConfirm(Long companyId, String type, int status, Boolean confirm);
}