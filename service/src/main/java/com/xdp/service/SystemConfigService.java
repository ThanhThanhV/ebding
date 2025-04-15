package com.xdp.service;

import com.xdp.command.SystemConfigCommand;
import com.xdp.dto.SystemConfigContentDto;
import com.xdp.dto.SystemConfigDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;

import com.xdp.lib.tenant.TenantManager;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.SystemConfig;
import com.xdp.repository.SystemConfigRepository;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.Constants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Log4j2
public class SystemConfigService extends BaseService<SystemConfig, String, SystemConfigRepository>  {
    @Value("${nspace.service.tenantVendor:ebiding-public-tenant}")
    public String tenantVendor;
    private final TenantManager tm;
    public SystemConfigService(SystemConfigRepository repository, TenantManager tm) {
        super(repository);
        this.tm = tm;
    }

    private void switchTenant(String tenant) {
        for(Object t: tm.getTenantList()) {
            if (t.toString().equals(tenantVendor)) {
                tm.getCurrentTenant().set(tenantVendor);
                break;
            }
        }
    }

    public SystemConfigDto getData(Long companyId, String uid, String type) {
        switchTenant(tenantVendor);
        SystemConfig config = repository.findByCompanyIdAndType(companyId, type).orElse(null);
        if (config != null) {
            return MapperUtils.map(config, SystemConfigDto.class);
        }
        return null;
    }

    public Long getSystemConfig(Long companyId, String uid) {
        SystemConfigDto dataConfig = getData(companyId, uid, Constants.SYSTEM_CONFIG_COMPANY);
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

    public Long getSourceCompanyConfig(Long companyId, String uid) {
        SystemConfigDto dataConfig = getData(companyId, uid, Constants.SYSTEM_CONFIG_COMPANY);
        if(dataConfig == null){
            throw new BusinessException("System config is empty");
        }
        SystemConfigContentDto config = MapperUtils.map(dataConfig.getContent(), SystemConfigContentDto.class);
        return config.getSource();
    }

    public Page filterTemplateNotice(Long companyId, String uid, String letter, Pageable pageable) {
        return repository.filterAndFind(companyId, Constants.ENTITY_ACTIVE, letter, pageable);
    }

    public SystemConfig getTemplateNotice(Long companyId, String uid, String id) {
        Optional<SystemConfig> configs = repository.findById(id);
        if (configs.isEmpty()){
            throw new BusinessException(BusinessCode.not_found_notice_template);
        }
        return configs.get();
    }

    public SystemConfig createTemplateNotice(Long companyId, String uid, SystemConfigCommand command) {
        Optional<SystemConfig> configs = repository.findByStatusAndCompanyIdAndApplicationAndTypeAndLanguage(Constants.ENTITY_ACTIVE, companyId, command.getApplication(), command.getType(), command.getLanguage());
        if (configs.isPresent()) {
            throw new BusinessException(BusinessCode.cannot_create_template);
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
            throw new BusinessException(BusinessCode.not_found_notice_template);
        }

        Optional<SystemConfig> configs = repository.findByStatusAndCompanyIdAndApplicationAndTypeAndLanguage(Constants.ENTITY_ACTIVE, companyId, command.getApplication(), command.getType(), command.getLanguage());
        if (configs.isPresent()) {
            if (!configs.get().getId().equals(id)) {
                throw new BusinessException(BusinessCode.cannot_update_notice_template);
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
            throw new BusinessException(BusinessCode.not_found_notice_template);
        }
        SystemConfig result = check.get();
        result.setStatus(0);
        repository.save(result);
        return new SystemConfig();
    }

    public SystemConfig createOrUpdate(Long companyId, String uid, SystemConfigCommand command) {
        SystemConfig config = repository.findByCompanyIdAndTypeAndLanguage(companyId, command.getType(), command.getLanguage())
                .orElse(MapperUtils.map(command, SystemConfig.class));
        if (config.isNew()) {
            config.setCreateBy(uid);
            config.setCompanyId(companyId);
        }
        config.setContent(command.getContent());
        return repository.save(config);
    }

    public Long getSource(Long companyId, String uid) {
        SystemConfigDto dataConfig = getData(companyId, uid, Constants.SYSTEM_CONFIG_COMPANY);
        if(dataConfig == null){
            throw new BusinessException("System config is empty");
        }
        SystemConfigContentDto config = MapperUtils.map(dataConfig.getContent(), SystemConfigContentDto.class);
        if (Objects.equals(config.getSource(), companyId)) {
            return config.getSource();
        } else {
            return config.getDestination();
        }
    }

    public Long getSourceCompanyConfig(Long companyId, String uid) {
        SystemConfigDto dataConfig = getData(companyId, uid, Constants.SYSTEM_CONFIG_COMPANY);
        if(dataConfig == null){
            throw new BusinessException("System config is empty");
        }
        SystemConfigContentDto config = MapperUtils.map(dataConfig.getContent(), SystemConfigContentDto.class);
        return config.getSource();
    }
}
