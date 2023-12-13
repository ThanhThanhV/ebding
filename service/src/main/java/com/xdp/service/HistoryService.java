package com.xdp.service;

import camundajar.impl.com.google.gson.Gson;
import camundajar.impl.scala.util.parsing.json.JSONObject;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.dto.HistoryDto;
import com.xdp.dto.StateHistoryDto;
import com.xdp.ebiddinglib.services.dto.ObjectChangeDto;
import com.xdp.ebiddinglib.utils.enums.ObjectDiff;
import com.xdp.extern.EofficeService;
import com.xdp.kafka.dto.EventRequest;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.*;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.EvaluationTypeRepository;
import com.xdp.repository.HistoryRepository;
import com.xdp.utils.constant.Constants;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
@Log4j2
public class HistoryService extends BaseService<History, String, HistoryRepository> implements Loggable {
    public HistoryService(HistoryRepository repository) {
        super(repository);
    }

    public Page<HistoryDto> filterByRef(String refType, String refId, Pageable pageable) {
        Page<History> histories =  repository.findByRefTypeAndRefId(refType, refId, pageable);
        List<HistoryDto> dtos = MapperUtils.map(histories.getContent(), HistoryDto.class);
        return new PageImpl<>(dtos, pageable, histories.getTotalElements());
    }

    public String checkAction(List<ObjectChangeDto> diffs) {
        if (diffs == null) return null;
        for(ObjectChangeDto diff: diffs) {
            if (diff.getFieldName().equals("status") && diff.getNewValue().equals(Constants.ENTITY_INACTIVE)) {
                return Constants.ACTION_DELETE;
            }
        }
        return Constants.ACTION_UPDATE;
    }

    private <E extends ExPersistableEntity> List<ObjectChangeDto> getFromObjectAlone(E entity) {
        ObjectMapper objectMapper = new ObjectMapper();
        List<ObjectChangeDto> diffs = new ArrayList<>();
        Map<String, Object> map = objectMapper.convertValue(entity, new TypeReference<Map<String, Object>>() {});

        for (Map.Entry<String, Object> entry : map.entrySet()) {
            diffs.add(ObjectChangeDto.builder()
                            .oldValue(null)
                            .newValue(entry.getValue() != null? entry.getValue().toString() : null)
                            .action("PROPERTY_VALUE_CHANGED")
                            .fieldName(entry.getKey())
                    .build());
        }
        return diffs;
    }

    public <E extends ExPersistableEntity> void auditLog(Long companyId, String userId, String action, E entity) throws ClassNotFoundException, InstantiationException, IllegalAccessException {
        log.info("===========> auditLog");
        List<ObjectChangeDto> diffs;

        if (action.equals(Constants.ACTION_ADD)) {
            diffs = getFromObjectAlone(entity);
        }
        else if (action.equals(Constants.ACTION_DELETE)) {
            diffs = getFromObjectAlone(entity);
//            action = checkAction(diffs);
        }
        else {
            diffs = ObjectDiff.compare(((ExPersistableEntity) entity).getSavedState(), entity);
            if (diffs == null) return;

            action = checkAction(diffs);
        }
        String id = entity.getAuditTypeId();
        EvaluationType type = null;
        if (id != null) {
            type = StaticContextAccessor.getBean(EvaluationTypeRepository.class)
                    .findById(id)
                    .orElse(null);
        }

        Gson gson = new Gson();
        History history = History.builder()
                .companyId(companyId)
                .content(gson.toJson(diffs))
                .refType(entity.getClass().getSimpleName())
                .refId(entity.getAuditPrimaryKey())
                .parentRef(entity.getAuditParentRefKey())
                .evaluationName(type != null ? type.getEvaluationName() : null)
                .action(action)
                .createBy(userId)
                .updateBy(userId)
                .build();
        History newHistory = repository.save(history);
        log.info(String.format("Log history for object (%s, %s)", newHistory.getClass().getSimpleName(), newHistory.getId()));
    }

    //@Transactional(readOnly = true)
    public Page<HistoryDto> history(Long companyId, String parentRef,String refId,String refType, Pageable pageable) {

        if (refType == null) {
            Page<History> stateHistories = repository.findByCompanyIdAndParentRefAndRefId(companyId, parentRef, refId, pageable);
            List<HistoryDto> dtos = MapperUtils.map(stateHistories.getContent(), HistoryDto.class);

            return new PageImpl<>(dtos,pageable,stateHistories.getTotalElements());
        }
        Page<History> stateHistories = repository.findByCompanyIdAndParentRefAndRefIdAndRefType(companyId, parentRef, refId, refType, pageable);

        List<HistoryDto> dtos = MapperUtils.map(stateHistories.getContent(), HistoryDto.class);

        return new PageImpl<>(dtos,pageable,stateHistories.getTotalElements());
    }

}
