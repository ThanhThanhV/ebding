package com.xdp.service;

import com.google.gson.Gson;
import com.xdp.command.*;
import com.xdp.dto.AdjustInvitationDocumentDto;
import com.xdp.dto.AdjustInvitationDocumentItemDto;
import com.xdp.event.AsyncChangeStateEvent;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.AdjustInvitationDocument;
import com.xdp.model.AdjustInvitationDocumentItem;
import com.xdp.repository.AdjustInvitationDocumentItemRepository;
import com.xdp.repository.AdjustInvitationDocumentRepository;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.AdjustInvitationDocumentStateEnum;
import com.xdp.utils.enums.EOStateEnum;
import org.springframework.beans.BeanUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.*;

@Service
public class AdjustInvitationDocumentService extends BaseService<AdjustInvitationDocument, String, AdjustInvitationDocumentRepository> implements Loggable {

    private AdjustInvitationDocumentItemRepository adjustInvitationDocumentItemRepository;
    private ApplicationEventPublisher applicationEventPublisher;

    public AdjustInvitationDocumentService(AdjustInvitationDocumentRepository repository,
                                           AdjustInvitationDocumentItemRepository adjustInvitationDocumentItemRepository,
                                           ApplicationEventPublisher applicationEventPublisher) {
        super(repository);
        this.adjustInvitationDocumentItemRepository = adjustInvitationDocumentItemRepository;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Transactional
    public AdjustInvitationDocumentDto create(Long companyId, String actorId, AdjustInvitationDocumentCommand command) throws Exception {
        AdjustInvitationDocument adjustInvitationDocument = MapperUtils.map(command, AdjustInvitationDocument.class);

        adjustInvitationDocument.setLetters(new Gson().toJson(command.getLetters()));
        adjustInvitationDocument.setCompanyId(companyId);
        adjustInvitationDocument.setState(AdjustInvitationDocumentStateEnum.NEW.getValue());

        adjustInvitationDocument = repository.save(adjustInvitationDocument);

        List<AdjustInvitationDocumentItemCommand> items = command.getItems();
        List<AdjustInvitationDocumentItem> adjustInvitationDocumentItems = new ArrayList<>();
        String adjustInvitationDocumentId = adjustInvitationDocument.getId();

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
    public AdjustInvitationDocumentDto update(Long companyId, String actorId, String id, AdjustInvitationDocumentCommand command) {
        AdjustInvitationDocument adjustInvitationDocument = repository.findById(id).orElseThrow(() -> new BusinessException(BusinessCode.not_found));

        BeanUtils.copyProperties(command, adjustInvitationDocument, "id", "letters", "state");

        adjustInvitationDocument.setLetters(new Gson().toJson(command.getLetters()));

        adjustInvitationDocument = repository.save(adjustInvitationDocument);

        List<AdjustInvitationDocumentItemCommand> items = command.getItems();
        List<AdjustInvitationDocumentItem> adjustInvitationDocumentItems = new ArrayList<>();
        String adjustInvitationDocumentId = adjustInvitationDocument.getId();

        // get old list
        List<AdjustInvitationDocumentItem> orgAdjustInvitationDocumentItems = adjustInvitationDocumentItemRepository
                .findByCompanyIdAndAdjustInvitationDocumentIdAndStatus(companyId, id, Constants.ENTITY_ACTIVE);

        HashMap<String, AdjustInvitationDocumentItem> itemMapping = new HashMap<>();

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
    public AdjustInvitationDocumentDto detail(Long companyId, String actorId, String id) {
        AdjustInvitationDocument adjustInvitationDocument = repository.findById(id).orElseThrow(() -> new BusinessException(BusinessCode.not_found));

        List<AdjustInvitationDocumentItem> newAdjustInvitationDocumentItems = adjustInvitationDocumentItemRepository
                .findByCompanyIdAndAdjustInvitationDocumentIdAndStatus(companyId, id, Constants.ENTITY_ACTIVE);

        AdjustInvitationDocumentDto res = MapperUtils.map(adjustInvitationDocument, AdjustInvitationDocumentDto.class);
        res.setItems(MapperUtils.map(newAdjustInvitationDocumentItems, AdjustInvitationDocumentItemDto.class));

        return res;
    }

    @Transactional
    public AdjustInvitationDocument changeState(Long companyId, String actorId, String id, String state) {
        AdjustInvitationDocument adjustInvitationDocument = repository.findById(id).orElseThrow(() -> new BusinessException(BusinessCode.not_found));
        //@@@FIXME: check state
        adjustInvitationDocument.setState(state);

        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", AdjustInvitationDocument.class.getSimpleName());
            put("refId", id);
            put("state", state);
            put("executedPerson", adjustInvitationDocument.getCreateBy());
            put("executedAt", new Timestamp((new Date()).getTime()));
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, companyId, 0, "AsyncChangeStateEvent", changeCmd));

        return repository.save(adjustInvitationDocument);
    }

    public void handleEOffice(Long companyId, String id, EOStateEnum state, String reason) {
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
}
