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

    public List<Template> getTemplateByGroupId(Long cid, String uid, String id) {
        Map<String, Date> templateDate = new HashMap<>();

        Date now = new Date();
        List<Template> list = repository.getTemplateByGroupId(id);
        for (Template t : list) {
            String name = t.getType() + t.getForm() + t.getMethod() + t.getRole() + t.getLanguage();

            if (templateDate.get(name) == null && t.getStartDate().before(now) ) {
                templateDate.put(name, t.getStartDate());
            } else if(templateDate.get(name) !=  null) {
                Date current = templateDate.get(name);
                if (current.before(t.getStartDate()) && t.getStartDate().before(now)) {
                    templateDate.put(name, t.getStartDate());
                }
            }
        }

        for (int i = 0; i < list.size(); i++){
            String name = list.get(i).getType() + list.get(i).getForm() + list.get(i).getMethod() + list.get(i).getRole() + list.get(i).getLanguage();
            Date date = templateDate.get(name);
            if (list.get(i).getStartDate().equals(date)){
                list.get(i).setStatus(Constants.STATE_COMPLETED);
            }
            else if (list.get(i).getStartDate().after(date)){
                list.get(i).setStatus(Constants.ENTITY_ACTIVE);
            }else
                list.get(i).setStatus(Constants.STATE_RESERVE);
        }
        return list;
    }

    public Template createTemplate(Long cid, String uid, TemplateCreateCommand command) {
        Template template = new Template();

        if (command.getAttachmentId() == null) {
            throw new BusinessException("biểu mẫu k có tài liệu đính kèm");
        }

        Date start = command.getStartDate();
        Date now = new Date();
        if (start.before(now)) {
            throw new BusinessException("ngày ở quá khú");
        }

        Optional<Template> checkDate = repository.checkDateOfTemplate(command.getType(), command.getForm(),
                command.getMethod(), command.getRole(),
                command.getLanguage(), command.getTemplateGroupId(), command.getStartDate());
        if (checkDate.isPresent()) {
            throw new BusinessException("đã tồn tại biểu mẫu vào ngày chọn");
        }

        template.setType(command.getType());
        template.setForm(command.getForm());
        template.setMethod(command.getMethod());
        template.setRole(command.getRole());
        template.setLanguage(command.getLanguage());
        template.setAttachmentId(command.getAttachmentId());
        template.setStartDate(command.getStartDate());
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
        if (now.after(templateCheck.get().getStartDate())) {
            throw new BusinessException("Không được phép chỉnh sửa");
        }
        if (start.before(now)) {
            throw new BusinessException("ngày ở quá khú");
        }

        Optional<Template> checkDate = repository.checkDateOfTemplate(command.getType(), command.getForm(),
                command.getMethod(), command.getRole(),
                command.getLanguage(), command.getTemplateGroupId(), command.getStartDate());
        if (checkDate.isPresent()) {
            throw new BusinessException("đã tồn tại biểu mẫu vào ngày chọn");
        }
        template = templateCheck.get();

        template.setType(command.getType());
        template.setForm(command.getForm());
        template.setMethod(command.getMethod());
        template.setRole(command.getRole());
        template.setLanguage(command.getLanguage());
        template.setAttachmentId(command.getAttachmentId());
        template.setStartDate(command.getStartDate());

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
        if (templateActive.isPresent()) {
            return true;
        } else
            return false;
    }

}
