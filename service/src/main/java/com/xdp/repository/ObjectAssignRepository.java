package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ObjectAssign;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface ObjectAssignRepository extends BaseRepo<ObjectAssign, String> {
    Optional<ObjectAssign> findByCompanyIdAndRefTypeAndRefIdAndUserId(Long companyId, String refType, String refId, String userId);
    Optional<ObjectAssign> findByCompanyIdAndRefTypeAndRefIdAndUserName(Long companyId, String refType, String refId, String userName);
    Page<ObjectAssign> findByCompanyId(Long companyId, Pageable pageable);

    @Query(value = "select oba.refId " +
            "from ObjectAssign oba " +
            "where oba.companyId = :companyId " +
            " and oba.status = 1 " +
            " and (oba.refType = :refType or COALESCE(:refType, '#') = '#') " +
            " and (oba.userId = :userId or COALESCE(:userId, '#') = '#') "
            )
    List<String> findByCompanyIdAndRefTypeAndUserId(Long companyId, String refType, String userId);

    @Query(value = "select oba " +
            "from ObjectAssign oba " +
            "where oba.companyId = :companyId " +
            " and (oba.refType = :refType or COALESCE(:refType, '#') = '#') " +
            " and (oba.refId = :refId or COALESCE(:refId, '#') = '#') " +
            " and (oba.userId = :userId or COALESCE(:userId, '#') = '#') "
    )
    List<ObjectAssign> getByCompanyIdAndRefTypeAndRefIdAndUserId(Long companyId, String refType, String refId, String userId);

    List<String> findByCompanyIdAndRefTypeAndUserName(Long companyId, String refType, String userName);
}
