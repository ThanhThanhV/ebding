package com.xdp.service;

import com.xdp.command.TemplateCreateCommand;
import com.xdp.command.TemplateGroupUpdateCommand;
import com.xdp.command.TemplateUpdateCommand;
import com.xdp.config.share.utils.Constants;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.Template;
import com.xdp.model.TemplateGroup;
import com.xdp.repository.TemplateRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Log4j2
public class TemplateService extends BaseService<Template, String, TemplateRepository> implements Loggable {
    public TemplateService(TemplateRepository repository) {
        super(repository);
    }

    public List<Template> getTemplateByGroupId(Long cid, String uid, String id){
        return repository.getTemplateByGroupId(id);
    }

    public Template createTemplate(Long cid, String uid, TemplateCreateCommand command) {
        Template template = new Template();

        if (command.getAttachmentId() == null) {
            throw new BusinessException("biểu mẫu k có tài liệu đính kèm");
        }

        Date start = command.getStartDate();
        Date now = new Date();
        Date end = command.getEndDate();
        if (end.before(start)) {
            throw new BusinessException("after-date must be after before-date");
        }
        if (start.before(now)) {
            command.setStartDate(now);
        }

        template.setType(command.getType());
        template.setForm(command.getForm());
        template.setMethod(command.getMethod());
        template.setRole(command.getRole());
        template.setLanguage(command.getLanguage());
        template.setAttachmentId(command.getAttachmentId());
        template.setStartDate(command.getStartDate());
        template.setEndDate(command.getEndDate());
        template.setTemplateGroupId(command.getTemplateGroupId());
        template.setCompanyId(cid);
        template.setStatus(Constants.ENTITY_ACTIVE);
        return repository.save(template);
    }

    @Transactional
    public Template updateTemplate(Long cid, String uid, TemplateUpdateCommand command, String id) {
        Template template = new Template();

        Set<Integer> statusActive = new HashSet<>();
        statusActive.add(1);
        statusActive.add(2);

        if (command.getAttachmentId() == null) {
            throw new BusinessException("biểu mẫu k có tài liệu đính kèm");
        }

        Optional<Template> templateCheck = repository.findById(id);
        if (templateCheck.isEmpty()) {
            throw new BusinessException("template_is_not_existed");
        }

        Date start = command.getStartDate();
        Date now = new Date();
        Date end = command.getEndDate();
        if (end.before(start)) {
            throw new BusinessException("after-date must be after before-date");
        }
        if (start.before(now)) {
            command.setStartDate(now);
        }
        template = templateCheck.get();

        template.setType(command.getType());
        template.setForm(command.getForm());
        template.setMethod(command.getMethod());
        template.setRole(command.getRole());
        template.setLanguage(command.getLanguage());
        template.setAttachmentId(command.getAttachmentId());
        template.setStartDate(command.getStartDate());
        template.setEndDate(command.getEndDate());
        template.setTemplateGroupId(command.getTemplateGroupId());

        return repository.save(template);
    }

    public Boolean checkStateTemplate(Long cid, String uid, String id) {
        Template template = new Template();
        Optional<Template> templateCheck = repository.findById(id);
        if (templateCheck.isEmpty()) {
            throw new BusinessException("template_is_not_existed");
        }
        template = templateCheck.get();
        Optional<Template> templateActive = repository.checkStatusTemplate(template.getType(), template.getForm(),
                template.getMethod(), template.getRole(), template.getLanguage(), template.getTemplateGroupId());
        if(templateActive.isPresent()){
            return true;
        }else
            return false;
    }

    @Transactional
    public Template changeStateTemplate(Long cid, String uid, String id) {
        Template template = new Template();

        Optional<Template> templateCheck = repository.findById(id);
        if (templateCheck.isEmpty()) {
            throw new BusinessException("template_is_not_existed");
        }
        template = templateCheck.get();

        Optional<Template> templateActive = repository.checkStatusTemplate(template.getType(), template.getForm(),
                template.getMethod(), template.getRole(), template.getLanguage(), template.getTemplateGroupId());

        if (templateActive.isPresent() && !id.equals(templateActive.get().getId())) {
            throw new BusinessException("đã có biểu mẫu ban hành");
        }

//        if (template.getEndDate() == null){
//            template.setEndDate();
//        }

        Date start = template.getStartDate();
        Date now = new Date();
        Date end = template.getEndDate();

        if (template.getStatus().equals(Constants.STATE_RESERVE)) {
            throw new BusinessException("biểu mẫu đã ngừng ban hành");
        }

        if (template.getStatus().equals(Constants.ENTITY_ACTIVE)) {
            if (start.before(now)) {
                template.setStartDate(now);
            }
            template.setStatus(Constants.STATE_COMPLETED);
        } else if (template.getStatus().equals(Constants.STATE_COMPLETED)) {
            if (now.before(end)) {
                template.setEndDate(now);
            }
            template.setStatus(Constants.STATE_RESERVE);
        }

        return repository.save(template);
    }

    @Transactional
    public void deleteTemplate(Long cid, String uid, String id){
        Template template ;

        Optional<Template> templateCheck = repository.findById(id);
        if (templateCheck.isEmpty()) {
            throw new BusinessException("template_is_not_existed");
        }
        template = templateCheck.get();
        if (!template.getStatus().equals(Constants.ENTITY_ACTIVE)){
            throw new BusinessException("không được phép xóa");
        }
        repository.deleteById(id);
    }
}
