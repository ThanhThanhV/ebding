package com.xdp.service;

import com.xdp.command.EmailConfigCreateCommand;
import com.xdp.dto.EmailConfigDto;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.EmailConfig;
import com.xdp.repository.EmailConfigRepository;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;


@Service
public class EmailConfigService extends BaseService<EmailConfig, String, EmailConfigRepository> implements Loggable {

    private final EmailConfigRepository emailConfigRepository;

    public EmailConfigService(EmailConfigRepository emailConfigRepository) {
        super(emailConfigRepository);
        this.emailConfigRepository = emailConfigRepository;
    }

    public List<EmailConfigDto> getByApplicationTempCodeAndTempAction(Long companyId, String application, String tempCode, String tempAction) {
        List<EmailConfig> emailConfigs = emailConfigRepository.findByCompanyIdAndApplicationAndTempCodeAndTempAction(
                companyId, application, tempCode, tempAction);

        return MapperUtils.map(emailConfigs, EmailConfigDto.class);
    }

    @Transactional
    public List<EmailConfig> updateOrCreate(Long companyId, String userId, EmailConfigCreateCommand command) {

        List<EmailConfig> fields = new ArrayList<>();

        // xoa het field cu truoc khi tao lai danh sach
        this.repository.deleteByCompanyIdAndApplicationAndTempCodeAndTempAction(
                companyId, command.getApplication(), command.getTempCode(), command.getTempAction());

        command.getFields().forEach(field -> {
            EmailConfig emailConfig = EmailConfig.builder()
                    .companyId(companyId)
                    .application(command.getApplication())
                    .tempCode(command.getTempCode())
                    .tempAction(command.getTempAction())
                    .field(field.getField())
                    .fieldName(field.getFieldName())
                    .build();
            fields.add(emailConfig);
        });

        return this.repository.saveAll(fields);
    }






}




