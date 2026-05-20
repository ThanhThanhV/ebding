package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingDecisionNote;
import com.xdp.model.BiddingReport;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface BiddingDecisionNoteRepository extends BaseRepo<BiddingDecisionNote, Long> {
    @Query(value = "select br " +
            "from BiddingDecisionNote as br " +
            "where br.companyId = :companyId " +
            "  and br.status = 1 " +
            "  and ((lower(br.biddingPackageCode) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(br.biddingPackageName) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    ) " +
            "  and (br.biddingPackageCode in (:biddingPackageCode) or COALESCE(:biddingPackageCode, '#') = '#') " +
            "  and (br.state in (:state) or COALESCE(:state, '#') = '#') " +
            "  and (br.type in (:type) or COALESCE(:type, '#') = '#') " +
            "  and (:fromEmpty = 1 or br.createDate >= :from) " +
            "  and (:toEmpty = 1 or br.createDate <= :to) " +
            "order by br.createDate desc")
    Page<BiddingDecisionNote> filter(@Param("companyId") Long companyId,
                                      @Param("query") String query,
                                      @Param("biddingPackageCode") List<String> biddingPackageCode,
                                      @Param("state") List<String> state,
                                      @Param("type") List<String> type,
                                     @Param("from") Instant from,
                                     @Param("fromEmpty") Integer fromEmpty,
                                     @Param("to") Instant to,
                                     @Param("toEmpty") Integer toEmpty,
                                      Pageable pageable);

    BiddingDecisionNote findTopByCompanyIdAndTypeAndStatusOrderByCreateDateDesc(Long companyId, String type, int entityActive);

    List<BiddingDecisionNote> findAllByCompanyIdAndBiddingPackageCodeAndStatus(Long companyId, String biddingPackageCode, int status);

    boolean existsByCompanyIdAndBiddingPackageCodeAndTypeAndStateInAndStatus
            (Long companyId, String biddingPackageCode, String type, List<String> state, int status);

    Optional<BiddingDecisionNote> findByCompanyIdAndStatusAndProcessInstanceId(Long cid, Integer status, Long pid);
}
