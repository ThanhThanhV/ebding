package com.xdp.repository;

import com.xdp.dto.CheckListAssignedDtoInterface;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.CheckList;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CheckListRepository extends BaseRepo<CheckList, String> {
    Optional<CheckList> findByCompanyIdAndTypeAndRefTypeAndRefId(Long companyId, String type, String refType, String refId);
    Page<CheckList> findByCompanyId(Long companyId, Pageable pageable);
    Page<CheckList> findByCompanyIdAndBiddingPackageCode(Long companyId, String biddingPackageCode, Pageable pageable);

    @Query(value = "SELECT c.id as id, c.biddingPackageCode as biddingPackageCode, c.refType as refType, c.refId as refId," +
            "c.requireDone as requireDone, c.payload as payload, c.title as title, c.content as content, c.state as state, " +
            "o.userId as userId, o.state as userState, c.createDate as createDate, c.modifiedDate as modifiedDate, " +
            "c.priority as priority " +
            "from CheckList c " +
            "left join ObjectAssign o " +
            "on (o.refType = 'CheckList' and o.refId = c.id) " +
            "where c.companyId = :companyId " +
            "and o.userId = :uid " +
            "and (o.state in (:states) or COALESCE(:states, '#') = '#') " +
            "and (c.refId in (:biddingPackageCode) or c.biddingPackageCode in (:biddingPackageCode) or COALESCE(:biddingPackageCode, '#') = '#') " +
            "and (c.refId in (:prNumber) or COALESCE(:prNumber, '#') = '#') " +
            "and ((lower(c.title)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "order by c.createDate desc " +
            "")
    Page<CheckListAssignedDtoInterface> findByCompanyIdAndAssigneePaging(Long companyId, String uid, List<String> states,
                                                                         List<String> biddingPackageCode, List<String> prNumber,
                                                                         String query, Pageable pageable);

    @Query(value = "SELECT count(c.id) " +
            "from CheckList c " +
            "left join ObjectAssign o " +
            "on (o.refType = 'CheckList' and o.refId = c.id) " +
            "where c.companyId = :companyId " +
            "and o.userId = :uid " +
            "and (o.state in (:states) or COALESCE(:states, '#') = '#')")
    long countByCompanyIdAndAssignee(Long companyId, String uid, List<String> states);

    @Query(value = "SELECT c " +
            "from CheckList c " +
            "left join ObjectAssign o " +
            "on (o.refType = 'CheckList' and o.refId = c.id) " +
            "where c.companyId = :companyId " +
            "and o.userId = :uid " +
            "and c.type = :type " +
            "and c.refType = :refType " +
            "and c.refId = :refId " +
            "order by c.createDate desc " +
            "")
    Optional<CheckList> findByCompanyIdAndRefAndAssignee(Long companyId, String type, String refType, String refId, String uid);

    @Query(value = "SELECT c.id as id, c.biddingPackageCode as biddingPackageCode, c.refType as refType, c.refId as refId," +
            "c.requireDone as requireDone, c.title as title, c.content as content, c.state as state, o.userId as userId, o.state as userState " +
            "from CheckList c " +
            "left join ObjectAssign o " +
            "on (o.refType = 'CheckList' and o.refId = c.id) " +
            "where c.companyId = :companyId " +
            "and c.id = :id " +
            "and o.userId = :uid " +
            "order by c.createDate desc " +
            "")
    CheckListAssignedDtoInterface getDetail(Long companyId, String id, String uid);
}
