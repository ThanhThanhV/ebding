package com.xdp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.dto.StateHistoryDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;

import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.StateHistory;
import com.xdp.repository.StateHistoryRepository;
import com.xdp.utils.constant.BusinessCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.time.Instant;
import java.util.List;

@Service
@Slf4j
public class StateHistoryService extends BaseService<StateHistory, String, StateHistoryRepository>  {

    public StateHistoryService(StateHistoryRepository repository) {
        super(repository);
    }

    public StateHistory updateOrCreate(Long cid, String uid, StateHistoryDto dto) {
        try {
            StateHistory stateHistory = repository.findByCompanyIdAndRefTypeAndRefIdAndState(
                    cid, dto.getRefType(), dto.getRefId(), dto.getState()).orElse(MapperUtils.map(dto, StateHistory.class));
            if (stateHistory.isNew()) {
                stateHistory.setCompanyId(cid);
                stateHistory.setType("CHANGE_STATE");
                stateHistory.setContent(dto.getContent());
                if (stateHistory.getExecutedAt() == null) stateHistory.setExecutedAt(Instant.now());
                if (stateHistory.getExecutedPerson() == null) stateHistory.setExecutedPerson(uid);
                stateHistory = repository.save(stateHistory);
            }
            return stateHistory;
        }
        catch (Exception ex) {
            throw new BusinessException(BusinessCode.request_error);
        }
    }
}
