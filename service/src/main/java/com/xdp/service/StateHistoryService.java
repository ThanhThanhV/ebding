package com.xdp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.dto.StateHistoryDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.StateHistory;
import com.xdp.repository.StateHistoryRepository;
import com.xdp.utils.constant.BusinessCode;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@Log4j2
public class StateHistoryService extends BaseService<StateHistory, String, StateHistoryRepository> implements Loggable {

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
                if (stateHistory.getExecutedAt() == null) stateHistory.setExecutedAt(new Timestamp((new Date()).getTime()));
                if (stateHistory.getExecutedPerson() == null) stateHistory.setExecutedPerson(uid);
                stateHistory = repository.save(stateHistory);
            }
            return stateHistory;
        }
        catch (Exception ex) {
            throw new BusinessException(BusinessCode.request_error);
        }
    }

    @Transactional(readOnly = true)
    public Page<StateHistoryDto> historyCriteria(Long companyId, String state, String refId, Pageable pageable) {

//        Page <StateHistory> histories = repository.filter(companyId,refId,state,pageable);
        Page<StateHistory> stateHistories = repository.findByCompanyIdAndStateAndRefId(companyId,state,refId,pageable);


        List<StateHistoryDto> dtos = MapperUtils.map(stateHistories.getContent(), StateHistoryDto.class);

        return new PageImpl<>(dtos,pageable,stateHistories.getTotalElements());
    }
}
