package com.xdp.repository;

import com.xdp.dto.BiddingPackageLetterInterface;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackageLetter;
import com.xdp.model.BiddingPackageLetterVendor;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface BiddingPackageLetterRepository extends BaseRepo<BiddingPackageLetter, String> {
    @Query(value = "select bpl " +
            "from BiddingPackageLetter as bpl " +
            "where bpl.companyId = :companyId " +
            "  and bpl.status = 1 " +
            "  and ((lower(bpl.description) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(bpl.code) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    ) " +
            "  and (bpl.biddingPackageCode in (:biddingPackageCode) or COALESCE(:biddingPackageCode, '#') = '#') " +
            "  and (bpl.state in (:state) or COALESCE(:state, '#') = '#') " +
            "  and (bpl.type in (:type) or COALESCE(:type, '#') = '#') " +
            "  and (bpl.createDate >= :from or COALESCE(:from, '1970-01-01 17:01:14.0000000') = '1970-01-01 17:01:14.0000000') " +
            "  and (bpl.createDate <= :to or COALESCE(:to, '1970-01-01 17:01:14.0000000') = '1970-01-01 17:01:14.0000000') " +
            "order by bpl.createDate desc")
    Page<BiddingPackageLetter> filter(@Param("companyId") Long companyId, @Param("query") String query,
                                      @Param("biddingPackageCode") List<String> biddingPackageCode,
                                      @Param("state") List<String> state,
                                      @Param("type") List<String> type,
                                      @Param("from") Date from,
                                      @Param("to") Date to,
                                      Pageable pageable);

    Optional<BiddingPackageLetter> findByCompanyIdAndIdAndStatus(Long companyId, String id, int status);

    boolean existsByCompanyIdAndBiddingPackageCodeAndStatusAndStateNotAndType
            (Long companyId, String biddingPackageCode, int status, String state, String type);

    Optional<BiddingPackageLetter> findByCompanyIdAndBiddingPackageCodeAndStatusAndStateNotAndType
            (Long companyId, String biddingPackageCode, int status, String state, String type);

    @Query(value = "select bpl " +
            "from BiddingPackageLetter bpl " +
            "where bpl.companyId = :companyId " +
            "and bpl.type = :type " +
            "and bpl.biddingPackageCode = :biddingPackageCode " +
            "and bpl.status =  1 " +
            "and bpl.state not in (:exceptState) ")
    List<BiddingPackageLetter> filterExtensionLetter(@Param("companyId") Long companyId,
                                                     @Param("biddingPackageCode") String biddingPackageCode,
                                                     @Param("type") String type,
                                                     @Param("exceptState") List<String> exceptState);

    List<BiddingPackageLetter> findAllByCompanyIdAndBiddingPackageCodeAndStatusAndType
            (Long companyId, String biddingPackageCode, int status, String type);

    @Query(value = "select bpl " +
            "from BiddingPackageLetter bpl " +
            "where bpl.companyId = :companyId " +
            "and bpl.biddingPackageCode = :biddingPackageCode " +
            "and bpl.status = 1 " +
            "and bpl.type = 'EXTENSION_LETTER' " +
            "and bpl.state = 'APPROVED' " +
            "order by bpl.createDate desc ")
    List<BiddingPackageLetter> filterApprovedExtensionLetter(@Param("companyId") Long companyId,
                                                             @Param("biddingPackageCode") String biddingPackageCode);

//    @Query(value = "select bpl.id as  biddingPackageLetterId, " +
//            " bpl.code as biddingPackageLetterCode, " +
//            " bpl.description as description, " +
//            " bplv.nthExtensionTime as nthExtensionTime, " +
//            " bpl.biddingPackageCode as biddingPackageCode, " +
//            " bpl.biddingPackageName as biddingPackageName, " +
//            " bplv.biddingPackageVendorIds as biddingPackageVendorIds " +
//            "from BiddingPackageLetter bpl join BiddingPackageLetterVendor bplv " +
//            "on bpl.id = bplv.biddingPackageLetterId " +
//            "where bpl.companyId = :companyId " +
//            "and bpl.status = 1 " +
//            "and bpl.biddingPackageCode = :biddingPackageCode " +
//            "and ( bpl.state = :state or coalesce(:state, '#') = '#') " +
//            "and bplv.status = 1 " +
//            "and ( bpl.type = :type or coalesce(:type, '#') = '#') ")
//    List<BiddingPackageLetterInterface> filterVendorsInBiddingPackageLetter(@Param("companyId") Long companyId,
//                                                                            @Param("biddingPackageCode") String biddingPackageCode,
//                                                                            @Param("state") String state,
//                                                                            @Param("type") String type);
}
