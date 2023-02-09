package com.xdp.service;

import com.xdp.bsrlib.services.NotificationService;
import com.xdp.command.EventTestCommand;
import com.xdp.dto.BiddingDocumentDto;
import com.xdp.dto.SystemConfigDto;
import com.xdp.kafka.dto.EventRequest;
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
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Log4j2
public class SystemConfigService extends BaseService<SystemConfig, String, SystemConfigRepository> implements Loggable {

    public SystemConfigService(SystemConfigRepository repository) {
        super(repository);
    }

    public SystemConfigDto getData(Long companyId, String uid) {
        List<SystemConfig> configs = repository.findByStatusAndCompanyId(Constants.ENTITY_ACTIVE, companyId);
        if (configs.size() > 0) {
            return MapperUtils.map(configs.get(0), SystemConfigDto.class);
        }
        return null;
    }
}
