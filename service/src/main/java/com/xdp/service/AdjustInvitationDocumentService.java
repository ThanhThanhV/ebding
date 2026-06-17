package com.xdp.service;

import com.google.gson.Gson;
import com.xdp.command.*;
import com.xdp.dto.AdjustInvitationDocumentDto;
import com.xdp.dto.AdjustInvitationDocumentItemDto;
import com.xdp.event.AsyncChangeStateEvent;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.*;
import com.xdp.repository.AdjustInvitationDocumentItemRepository;
import com.xdp.repository.AdjustInvitationDocumentRepository;
import com.xdp.repository.DataProcessAutoCallRepo;
import com.xdp.utils.MapUtils;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.AdjustInvitationDocumentStateEnum;
import com.xdp.utils.enums.EOStateEnum;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import org.springframework.beans.BeanUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class AdjustInvitationDocumentService extends BaseService<AdjustInvitationDocument, Long, AdjustInvitationDocumentRepository> {

    private AdjustInvitationDocumentItemRepository adjustInvitationDocumentItemRepository;
    private ApplicationEventPublisher applicationEventPublisher;

    private final WorkflowService workflowService;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;
    public AdjustInvitationDocumentService(AdjustInvitationDocumentRepository repository,
                                           AdjustInvitationDocumentItemRepository adjustInvitationDocumentItemRepository,
                                           ApplicationEventPublisher applicationEventPublisher, WorkflowService workflowService, DataProcessAutoCallRepo dataProcessAutoCallRepo) {
        super(repository);
        this.adjustInvitationDocumentItemRepository = adjustInvitationDocumentItemRepository;
        this.applicationEventPublisher = applicationEventPublisher;
        this.workflowService = workflowService;
        this.dataProcessAutoCallRepo = dataProcessAutoCallRepo;
    }

    @Transactional
    public AdjustInvitationDocumentDto create(Long companyId, String actorId, AdjustInvitationDocumentCommand command) throws Exception {
        AdjustInvitationDocument adjustInvitationDocument = MapperUtils.map(command, AdjustInvitationDocument.class);

        adjustInvitationDocument.setLetters(new Gson().toJson(command.getLetters()));
        adjustInvitationDocument.setCompanyId(companyId);
        adjustInvitationDocument.setState(AdjustInvitationDocumentStateEnum.NEW.getValue());
        adjustInvitationDocument.setAidState(AdjustInvitationDocumentStateEnum.NEW.getValue());

        adjustInvitationDocument = repository.save(adjustInvitationDocument);
        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                AdjustInvitationDocument.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(adjustInvitationDocument).getMap());
        workflowService.startRequest(RequestContext.of(companyId, actorId), adjustInvitationDocument.getId(), entityName, entityName, adjustInvitationDocument.getBiddingPackageName(), variables);
        List<AdjustInvitationDocumentItemCommand> items = command.getItems().getList();
        List<AdjustInvitationDocumentItem> adjustInvitationDocumentItems = new ArrayList<>();
        Long adjustInvitationDocumentId = adjustInvitationDocument.getId();

        items.forEach((item) -> {
            AdjustInvitationDocumentItem adjustInvitationDocumentItem = MapperUtils.map(item, AdjustInvitationDocumentItem.class);
            adjustInvitationDocumentItem.setAdjustInvitationDocumentId(adjustInvitationDocumentId);
            adjustInvitationDocumentItem.setCompanyId(companyId);
            adjustInvitationDocumentItems.add(adjustInvitationDocumentItem);}
        );

        List<AdjustInvitationDocumentItem> newAdjustInvitationDocumentItems = adjustInvitationDocumentItemRepository.saveAll(adjustInvitationDocumentItems);

        AdjustInvitationDocumentDto res = MapperUtils.map(adjustInvitationDocument, AdjustInvitationDocumentDto.class);
        res.setItems(MapperUtils.map(newAdjustInvitationDocumentItems, AdjustInvitationDocumentItemDto.class));

        return res;
    }

    @Transactional
    public AdjustInvitationDocumentDto update(Long companyId, String actorId, Long id, AdjustInvitationDocumentCommand command) {
        AdjustInvitationDocument adjustInvitationDocument = repository.findById(id).orElseThrow(() -> new BusinessException(BusinessCode.not_found));

        BeanUtils.copyProperties(command, adjustInvitationDocument, "id", "letters", "state");

        adjustInvitationDocument.setLetters(new Gson().toJson(command.getLetters()));

        adjustInvitationDocument = repository.save(adjustInvitationDocument);

        List<AdjustInvitationDocumentItemCommand> items = command.getItems().getList();
        List<AdjustInvitationDocumentItem> adjustInvitationDocumentItems = new ArrayList<>();
        Long adjustInvitationDocumentId = adjustInvitationDocument.getId();

        // get old list
        List<AdjustInvitationDocumentItem> orgAdjustInvitationDocumentItems = adjustInvitationDocumentItemRepository
                .findByCompanyIdAndAdjustInvitationDocumentIdAndStatus(companyId, id, Constants.ENTITY_ACTIVE);

        HashMap<Long, AdjustInvitationDocumentItem> itemMapping = new HashMap<>();

        for (AdjustInvitationDocumentItem item: orgAdjustInvitationDocumentItems) {
            itemMapping.put(item.getId(), item);
        }

        items.forEach((item) -> {
            if (itemMapping.containsKey(item.getId())) {
                AdjustInvitationDocumentItem adjustInvitationDocumentItem = itemMapping.get(item.getId());
                BeanUtils.copyProperties(item, adjustInvitationDocumentItem, "id");
                adjustInvitationDocumentItems.add(adjustInvitationDocumentItem);
                itemMapping.remove(item.getId());
            }
            else {
                AdjustInvitationDocumentItem adjustInvitationDocumentItem = MapperUtils.map(item, AdjustInvitationDocumentItem.class);
                adjustInvitationDocumentItem.setAdjustInvitationDocumentId(adjustInvitationDocumentId);
                adjustInvitationDocumentItem.setCompanyId(companyId);
                adjustInvitationDocumentItems.add(adjustInvitationDocumentItem);}
            }
        );

        List<AdjustInvitationDocumentItem> newAdjustInvitationDocumentItems = adjustInvitationDocumentItemRepository.saveAll(adjustInvitationDocumentItems);

        if (itemMapping.size() > 0) {
            List<AdjustInvitationDocumentItem> removedAdjustInvitationDocumentItems = new ArrayList(itemMapping.values());
            adjustInvitationDocumentItemRepository.deleteAll(removedAdjustInvitationDocumentItems);
        }

        AdjustInvitationDocumentDto res = MapperUtils.map(adjustInvitationDocument, AdjustInvitationDocumentDto.class);
        res.setItems(MapperUtils.map(newAdjustInvitationDocumentItems, AdjustInvitationDocumentItemDto.class));

        return res;
    }

    @Transactional
    public AdjustInvitationDocumentDto detail(Long companyId, String actorId, Long id) {
        AdjustInvitationDocument adjustInvitationDocument = repository.findById(id).orElseThrow(() -> new BusinessException(BusinessCode.not_found));

        List<AdjustInvitationDocumentItem> newAdjustInvitationDocumentItems = adjustInvitationDocumentItemRepository
                .findByCompanyIdAndAdjustInvitationDocumentIdAndStatus(companyId, id, Constants.ENTITY_ACTIVE);

        AdjustInvitationDocumentDto res = MapperUtils.map(adjustInvitationDocument, AdjustInvitationDocumentDto.class);
        res.buildConfigWorkflow();
        res.setItems(MapperUtils.map(newAdjustInvitationDocumentItems, AdjustInvitationDocumentItemDto.class));

        return res;
    }

    @Transactional
    public AdjustInvitationDocument changeState(Long companyId, String actorId, Long id, String state) {
        AdjustInvitationDocument adjustInvitationDocument = repository.findById(id).orElseThrow(() -> new BusinessException(BusinessCode.not_found));
        //@@@FIXME: check state
        adjustInvitationDocument.setState(state);

        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", AdjustInvitationDocument.class.getSimpleName());
            put("refId", id);
            put("state", state);
            put("executedPerson", adjustInvitationDocument.getCreateBy());
            put("executedAt", Instant.now());
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, companyId, 0, "AsyncChangeStateEvent", changeCmd));

        return repository.save(adjustInvitationDocument);
    }

    public void handleEOffice(Long companyId, Long id, EOStateEnum state, String reason) {
        AdjustInvitationDocument adjustInvitationDocument = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        String nexState = null;
        if (state == EOStateEnum.APPROVED) {
            nexState = AdjustInvitationDocumentStateEnum.APPROVED.getValue();

        } else if (state == EOStateEnum.REJECTED) {
            nexState = AdjustInvitationDocumentStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.CANCELED) {
            nexState = AdjustInvitationDocumentStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.SIGNING) {
            nexState = AdjustInvitationDocumentStateEnum.PENDING.getValue();

        } else if (state == EOStateEnum.RETURNED) {
            nexState = AdjustInvitationDocumentStateEnum.REJECTED.getValue();

        } else if (state == EOStateEnum.DRAFT) {
            nexState = AdjustInvitationDocumentStateEnum.RECALL.getValue();

        } else {
            // nexState = null;
        }
        if (nexState != null) {
            changeState(companyId, null, adjustInvitationDocument.getId(), nexState);
        }
    }

    public AdjustInvitationDocument deleteById(Long id) {
        Optional<AdjustInvitationDocument> optional = repository.findById(id);
        if (optional.isEmpty()) {
            throw new BusinessException("Not found AdjustInvitationDocument");
        }
        optional.get().setStatus(0);

        return repository.save(optional.get());
    }

    public void checkLogError(String data , String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }

    public void syncWaiting( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , com.xdp.utils.constant.Constants.PENDING , req); // 2 chờ phê duyệt
    }

    public void syncReject( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , com.xdp.utils.constant.Constants.REJECT, req); // từ chối
    }

    public void syncApprove( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , com.xdp.utils.constant.Constants.APPROVED , req); // 3 phê duyệt
    }

    public void syncCancel( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , com.xdp.utils.constant.Constants.CANCELED , req); // 3 phê duyệt
    }

    public void syncStage(Long cid , String uid , String stage , Map<String , Object> req) {
        if(req.get("processInstanceId") == null){
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        var pr = repository.findByCompanyIdAndStatusAndId(cid, com.xdp.utils.constant.Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new AdjustInvitationDocument());
        if(pr.isNew()){
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setState(stage);
        pr.setAidState(stage);
        repository.save(pr);
    }
}
