package com.xdp.service;

import com.google.gson.Gson;
import com.xdp.bsr.exception.BsrException;
import com.xdp.bsrlib.utils.enums.NoticeFuncCodeEnum;
import com.xdp.command.NoticeConfigCreateOrUpdateCommand;
import com.xdp.command.NoticeConfigItemCreateOrUpdateCommand;
import com.xdp.dto.NoticeConfigDto;
import com.xdp.dto.NoticeConfigItemDto;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingPackage;
import com.xdp.model.NoticeConfig;
import com.xdp.model.NoticeConfigItem;
import com.xdp.repository.NoticeConfigItemRepository;
import com.xdp.repository.NoticeConfigRepository;
import com.xdp.utils.StringFormat;
import io.netty.util.Constant;
import org.apache.commons.collections.map.DefaultedMap;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class BiddingNoticeConfigService extends BaseService<NoticeConfig, String, NoticeConfigRepository> implements Loggable {

    private final NoticeConfigItemRepository noticeConfigItemRepository;

    public BiddingNoticeConfigService(NoticeConfigRepository noticeConfigRepository, NoticeConfigItemRepository noticeConfigItemRepository) {
        super(noticeConfigRepository);
        this.noticeConfigItemRepository = noticeConfigItemRepository;
    }

    @Transactional(readOnly = true)
    public List<NoticeConfigDto> filter(Long companyId, String uid) {
        List<NoticeConfig> noticeConfigs = repository.filter(companyId);

        return MapperUtils.map(noticeConfigs, NoticeConfigDto.class);
    }

    @Transactional(readOnly = true)
    public List<NoticeConfigDto> defaultContent(Long companyId, String uid) {
        HashMap<String, List<String>> selectionVendorForms = new HashMap<String, List<String>>() {{
            put("key1", List.of("value1"));  // Trình phê duyệt các Tổ triển khai
            put("key2", List.of("value1"));  // Thẩm định dự toán
            put("key2", List.of("value1"));  // Soạn thảo HSMT/HSYC
            put("key2", List.of("value1"));  // Thẩm định HSMT
            put("key2", List.of("value1"));  // Trình phê duyệt KHLCNT
            put("key2", List.of("value1"));  // Phê duyệt KHLCNT
            put("key2", List.of("value1"));  // Đăng báo
            put("key2", List.of("value1"));  // Gửi công văn
            put("key2", List.of("value1"));  // Đánh giá HSDT
            put("key2", List.of("value1"));  // Phê duyệt kết quả LCNT
        }};

//        return MapperUtils.map(noticeConfigs, NoticeConfigDto.class);
        return null;
    }

    @Transactional
    public NoticeConfigDto create(Long companyId, String uid, NoticeConfigCreateOrUpdateCommand command) {
        NoticeConfig noticeConfig = MapperUtils.map(command, NoticeConfig.class);

        // not allow dumplicate condition
        boolean conditionExist = repository.existsByCompanyIdAndConditionAndStatus(companyId, noticeConfig.getCondition(), Constants.ENTITY_ACTIVE);
        if (conditionExist) {
            throw new BsrException(400, "selection-vendor-method-existed");
        }

        noticeConfig.setCompanyId(companyId);
        noticeConfig.setRefType(BiddingPackage.class.getSimpleName());

        noticeConfig = repository.save(noticeConfig);

        // make default items
        List<NoticeConfigItem> noticeConfigs = new ArrayList<>();
        for(String funcCode: NoticeFuncCodeEnum.getNames()) {
            noticeConfigs.add(
                    NoticeConfigItem.builder()
                            .noticeConfig(noticeConfig.getId())
                            .funcCode(funcCode)
                            .templateCode(null)
                            .times(null)
                            .build()
            );
        }
        noticeConfigItemRepository.saveAll(noticeConfigs);

        return MapperUtils.map(noticeConfig, NoticeConfigDto.class);
    }

    @Transactional
    public NoticeConfigDto update(Long companyId, String uid, String id, NoticeConfigCreateOrUpdateCommand command) {
        NoticeConfig noticeConfig = repository.findById(id).orElseThrow(() -> new BsrException(400, "not-found"));

        BeanUtils.copyProperties(command, noticeConfig, "id", "refType");

        noticeConfig = repository.save(noticeConfig);

        return MapperUtils.map(noticeConfig, NoticeConfigDto.class);
    }

    @Transactional(readOnly = true)
    public NoticeConfigDto detail(Long companyId, String uid, String id) {
        NoticeConfig noticeConfig = repository.findById(id).orElseThrow(() -> new BsrException(400, "not-found"));

        return MapperUtils.map(noticeConfig, NoticeConfigDto.class);
    }

    @Transactional
    public List<NoticeConfigItemDto> createOrUpdateItems(Long companyId,
                                                         String uid,
                                                         String configId,
                                                         List<NoticeConfigItemCreateOrUpdateCommand> command) {

        List<NoticeConfigItem> olderNoticeConfigItems = noticeConfigItemRepository.findAllByCompanyIdAndNoticeConfigAndStatus(
                companyId, configId, Constants.ENTITY_ACTIVE);

        Map<String, NoticeConfigItemCreateOrUpdateCommand> updateItems = command.stream().collect(
                Collectors.toMap(NoticeConfigItemCreateOrUpdateCommand::getFuncCode,
                        item->item));

        for (NoticeConfigItem noticeConfigItem : olderNoticeConfigItems) {
            if (updateItems.containsKey(noticeConfigItem.getFuncCode())) {
                if (updateItems.get(noticeConfigItem.getFuncCode()).getTemplateCode() != null) {
                    noticeConfigItem.setTemplateCode(
                            new Gson().toJson(updateItems.get(noticeConfigItem.getFuncCode()).getTemplateCode())
                    );
                } else {
                    noticeConfigItem.setTemplateCode(null);
                }

                if (updateItems.get(noticeConfigItem.getFuncCode()).getTimes() != null) {
                    noticeConfigItem.setTimes(
                            StringFormat.convertToString(updateItems.get(noticeConfigItem.getFuncCode()).getTimes(), ";")
                    );
                } else {
                    noticeConfigItem.setTimes(null);
                }
            }
        }
        olderNoticeConfigItems = noticeConfigItemRepository.saveAll(olderNoticeConfigItems);

        return MapperUtils.map(olderNoticeConfigItems, NoticeConfigItemDto.class);
    }

    @Transactional
    public List<NoticeConfigItemDto> getItems(Long companyId, String uid, String configId) {
        List<NoticeConfigItem> noticeConfigItems = noticeConfigItemRepository.findAllByCompanyIdAndNoticeConfigAndStatus(
                companyId, configId, Constants.ENTITY_ACTIVE);

        return MapperUtils.map(noticeConfigItems, NoticeConfigItemDto.class);
    }
}
