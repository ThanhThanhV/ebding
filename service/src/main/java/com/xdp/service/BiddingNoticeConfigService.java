package com.xdp.service;


import com.xdp.utils.JsonUtils;
import com.xdp.ebiddinglib.utils.enums.NoticeFuncCodeEnum;
import com.xdp.command.NoticeConfigCreateOrUpdateCommand;
import com.xdp.command.NoticeConfigItemCreateOrUpdateCommand;
import com.xdp.dto.NoticeConfigDto;
import com.xdp.dto.NoticeConfigItemDto;
import com.xdp.event.AsyncChangeStateEvent;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Constants;

import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingPackage;
import com.xdp.model.NoticeConfig;
import com.xdp.model.NoticeConfigItem;
import com.xdp.repository.NoticeConfigItemRepository;
import com.xdp.repository.NoticeConfigRepository;
import com.xdp.utils.StringFormat;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.CommonStateEnum;
import org.springframework.beans.BeanUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class BiddingNoticeConfigService extends BaseService<NoticeConfig, String, NoticeConfigRepository>  {

    private final NoticeConfigItemRepository noticeConfigItemRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    public BiddingNoticeConfigService(NoticeConfigRepository noticeConfigRepository, NoticeConfigItemRepository noticeConfigItemRepository, ApplicationEventPublisher applicationEventPublisher) {
        super(noticeConfigRepository);
        this.noticeConfigItemRepository = noticeConfigItemRepository;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    //@Transactional(readOnly = true)
    public List<NoticeConfigDto> filter(Long companyId, String uid) {
        List<NoticeConfig> noticeConfigs = repository.filter(companyId);

        return MapperUtils.map(noticeConfigs, NoticeConfigDto.class);
    }

    @Transactional(readOnly = true)
    public List<String> defaultContent(Long companyId, String uid, String biddingType) {
        List<String> codes = new ArrayList<>();

        for (Map.Entry<String, List<String>> item : NoticeFuncCodeEnum.mapGroup().entrySet()) {
            if (item.getValue().contains(biddingType)) {
                codes.add(item.getKey());
            }
        }
        return codes;
    }

    @Transactional
    public NoticeConfigDto create(Long companyId, String uid, NoticeConfigCreateOrUpdateCommand command) {
        NoticeConfig noticeConfig = MapperUtils.map(command, NoticeConfig.class);

        // not allow dumplicate condition
        boolean conditionExist = repository.existsByCompanyIdAndConditionAndCodeAndStatus(companyId,
                noticeConfig.getCondition(), noticeConfig.getCode(), Constants.ENTITY_ACTIVE);
        if (conditionExist) {
            throw new BusinessException(BusinessCode.selection_vendor_method_existed);
        }

        noticeConfig.setCompanyId(companyId);
        noticeConfig.setRefType(BiddingPackage.class.getSimpleName());
        noticeConfig.setState(CommonStateEnum.NO.getValue());

        noticeConfig = repository.save(noticeConfig);

        // make items
        List<NoticeConfigItem> noticeConfigItems = new ArrayList<>();
        for(NoticeConfigItemCreateOrUpdateCommand configItem: command.getItems().getList()) {
            NoticeConfigItem noticeConfigItem = new NoticeConfigItem();
            noticeConfigItem.setNoticeConfig(noticeConfig.getId());
            noticeConfigItem.setFuncCode(configItem.getFuncCode());
            noticeConfigItem.setCompanyId(companyId);

            if (configItem.getTemplateCode() != null) {
                noticeConfigItem.setTemplateCode(JsonUtils.toJson(configItem.getTemplateCode()));
            } else {
                noticeConfigItem.setTemplateCode(null);
            }

            if (configItem.getTimes() != null) {
                noticeConfigItem.setTimes(StringFormat.convertToString(configItem.getTimes().getList(), ";"));
            } else {
                noticeConfigItem.setTimes(null);
            }

            noticeConfigItems.add(noticeConfigItem);
        }
        noticeConfigItems = noticeConfigItemRepository.saveAll(noticeConfigItems);

        NoticeConfigDto noticeConfigDto = MapperUtils.map(noticeConfig, NoticeConfigDto.class);
        noticeConfigDto.setItems(MapperUtils.map(noticeConfigItems, NoticeConfigItemDto.class));
        return noticeConfigDto;
    }

    @Transactional
    public NoticeConfigDto update(Long companyId, String uid, String id, NoticeConfigCreateOrUpdateCommand command) {
        NoticeConfig noticeConfig = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        BeanUtils.copyProperties(command, noticeConfig, "id", "refType");

        noticeConfig = repository.save(noticeConfig);

        List<NoticeConfigItem> olderNoticeConfigItems = noticeConfigItemRepository.findAllByCompanyIdAndNoticeConfigAndStatus(
                companyId, noticeConfig.getId(), Constants.ENTITY_ACTIVE);

        Map<String, NoticeConfigItemCreateOrUpdateCommand> updateItems =
                command.getItems().getList().stream()
                        .collect(Collectors.toMap(
                                NoticeConfigItemCreateOrUpdateCommand::getFuncCode,
                                Function.identity(),
                                (oldItem, newItem) -> newItem
                        ));

        for (NoticeConfigItem noticeConfigItem: olderNoticeConfigItems) {
            if (updateItems.containsKey(noticeConfigItem.getFuncCode())) {
                if (updateItems.get(noticeConfigItem.getFuncCode()).getTemplateCode() != null) {
                    noticeConfigItem.setTemplateCode(
                            JsonUtils.toJson(updateItems.get(noticeConfigItem.getFuncCode()).getTemplateCode())
                    );
                } else {
                    noticeConfigItem.setTemplateCode(null);
                }

                if (updateItems.get(noticeConfigItem.getFuncCode()).getTimes() != null) {
                    noticeConfigItem.setTimes(
                            StringFormat.convertToString(updateItems.get(noticeConfigItem.getFuncCode()).getTimes().getList(), ";")
                    );
                } else {
                    noticeConfigItem.setTimes(null);
                }
            }
        }
        olderNoticeConfigItems = noticeConfigItemRepository.saveAll(olderNoticeConfigItems);

        NoticeConfigDto noticeConfigDto = MapperUtils.map(noticeConfig, NoticeConfigDto.class);
        noticeConfigDto.setItems(MapperUtils.map(olderNoticeConfigItems, NoticeConfigItemDto.class));
        return noticeConfigDto;
    }

    @Transactional(readOnly = true)
    public NoticeConfigDto detail(Long companyId, String uid, String id) {
        NoticeConfig noticeConfig = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        List<NoticeConfigItem> noticeConfigItems = noticeConfigItemRepository.findAllByCompanyIdAndNoticeConfigAndStatus(
                companyId, noticeConfig.getId(), Constants.ENTITY_ACTIVE);

        NoticeConfigDto noticeConfigDto = MapperUtils.map(noticeConfig, NoticeConfigDto.class);
        noticeConfigDto.setItems(MapperUtils.map(noticeConfigItems, NoticeConfigItemDto.class));
        return noticeConfigDto;
    }

    @Transactional
    public List<NoticeConfigItemDto> getItems(Long companyId, String uid, String configId) {
        List<NoticeConfigItem> noticeConfigItems = noticeConfigItemRepository.findAllByCompanyIdAndNoticeConfigAndStatus(
                companyId, configId, Constants.ENTITY_ACTIVE);

        return MapperUtils.map(noticeConfigItems, NoticeConfigItemDto.class);
    }

    @Transactional
    public NoticeConfigDto changeState(Long companyId, String uid, String id) {
        NoticeConfig noticeConfig = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        // nếu đang ở trạng thái disable --> active
        if (CommonStateEnum.NO.getValue().equals(noticeConfig.getState())) {
            // kiểm tra chỉ cho phép 1 mục active
            boolean conditionExist = repository.existsByCompanyIdAndConditionAndStateAndStatus(companyId,
                    noticeConfig.getCondition(), CommonStateEnum.YES.getValue(), Constants.ENTITY_ACTIVE);
            if (conditionExist) {
                throw new BusinessException(ValidationCode.only_allow_active_one_same_condition);
            }
            noticeConfig.setState(CommonStateEnum.YES.getValue());
        }
        else {
            noticeConfig.setState(CommonStateEnum.NO.getValue());
        }
        NoticeConfig newNoticeConfig = repository.save(noticeConfig);

        NoticeConfigDto noticeConfigDto = MapperUtils.map(newNoticeConfig, NoticeConfigDto.class);

        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", NoticeConfig.class.getSimpleName());
            put("refId", id);
            put("state", newNoticeConfig.getState());
            put("executedPerson", newNoticeConfig.getCreateBy());
            put("executedAt", Instant.now());
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, companyId, 0, "AsyncChangeStateEvent", changeCmd));

        return noticeConfigDto;
    }
}
