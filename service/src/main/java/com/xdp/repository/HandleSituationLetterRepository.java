package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.HandleSituationLetter;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HandleSituationLetterRepository  extends BaseRepo<HandleSituationLetter, String> {
    Optional<HandleSituationLetter> findByCompanyIdAndIdAndStatus(Long companyId, String id, int status);
}
