package com.xdp.service;

import com.xdp.bsr.exception.BsrException;
import com.xdp.bsrlib.services.NotificationService;
import com.xdp.command.EventTestCommand;
import com.xdp.command.SystemConfigCommand;
import com.xdp.dto.BiddingDocumentDto;
import com.xdp.dto.SystemConfigContentDto;
import com.xdp.dto.SystemConfigDto;
import com.xdp.kafka.dto.EventRequest;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.State;
import com.xdp.model.SystemConfig;
import com.xdp.repository.StateRepository;
import com.xdp.repository.SystemConfigRepository;
import com.xdp.repository.TemplateGroupRepository;
import com.xdp.repository.TemplateRepository;
import com.xdp.utils.constant.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Log4j2
public class SystemConfigService extends BaseService<SystemConfig, String, SystemConfigRepository> implements Loggable {

    public SystemConfigService(SystemConfigRepository repository) {
        super(repository);
    }

    public SystemConfigDto getData(Long companyId, String uid) {
        List<SystemConfig> configs = repository.findByStatusAndCompanyId(Constants.ENTITY_ACTIVE, companyId, Constants.SYSTEM_CONFIG_TYPE);
        if (configs.size() > 0) {
            return MapperUtils.map(configs.get(0), SystemConfigDto.class);
        }
        return null;
    }

    public Long getSystemConfig(Long companyId, String uid) {
        SystemConfigDto dataConfig = getData(companyId, uid);
        if(dataConfig == null){
            throw new BusinessException("System config is empty");
        }
        SystemConfigContentDto config = MapperUtils.map(dataConfig.getContent(), SystemConfigContentDto.class);
        if (Objects.equals(config.getSource(), companyId)) {
            return config.getDestination();
        } else {
            return config.getSource();
        }
    }

    public Page filterTemplateNotice(Long companyId, String uid, String letter, Pageable pageable) {
        return repository.filterAndFind(companyId, Constants.ENTITY_ACTIVE, letter, pageable);
    }

    public SystemConfig getTemplateNotice(Long companyId, String uid, String id) {
        Optional<SystemConfig> configs = repository.findById(id);
        if (configs.isEmpty()){
            throw new BsrException(400, "not_found_template_notice");
        }
        return configs.get();
    }

    public SystemConfig createTemplateNotice(Long companyId, String uid, SystemConfigCommand command) {
        Optional<SystemConfig> configs = repository.findByStatusAndCompanyIdAndApplicationAndTypeAndLanguage(Constants.ENTITY_ACTIVE, companyId, command.getApplication(), command.getType(), command.getLanguage());
        if (configs.isPresent()) {
            throw new BsrException(400, "cannot_create_template");
        }

        SystemConfig result = SystemConfig.builder()
                .type(command.getType())
                .companyId(companyId)
                .createBy(uid)
                .application(command.getApplication())
                .language(command.getLanguage())
                .title(command.getTitle())
                .content(command.getContent())
                .build();
        return repository.save(result);
    }

    public SystemConfig updateTemplateNotice(Long companyId, String uid, String id, SystemConfigCommand command) {
        Optional<SystemConfig> check = repository.findById(id);

        if (check.isEmpty()) {
            throw new BsrException(400, "not_found_template_notice");
        }

        Optional<SystemConfig> configs = repository.findByStatusAndCompanyIdAndApplicationAndTypeAndLanguage(Constants.ENTITY_ACTIVE, companyId, command.getApplication(), command.getType(), command.getLanguage());
        if (configs.isPresent()) {
            if (!configs.get().getId().equals(id)) {
                throw new BsrException(400, "cannot_update_template_notice");
            }
        }

        SystemConfig result = check.get();
        result.setType(command.getType());
        result.setApplication(command.getApplication());
        result.setLanguage(command.getLanguage());
        result.setTitle(command.getTitle());
        result.setContent(command.getContent());
        return repository.save(result);
    }

    public SystemConfig deleteTemplateNotice(Long companyId, String uid, String id) {
        Optional<SystemConfig> check = repository.findById(id);

        if (check.isEmpty()) {
            throw new BsrException(400, "not_found_template_notice");
        }
        SystemConfig result = check.get();
        result.setStatus(0);
        repository.save(result);
        return new SystemConfig();
    }
}
