package com.xdp.service;

import com.xdp.command.FilterTemplateGroupCommand;
import com.xdp.command.TemplateGroupCreateCommand;
import com.xdp.command.TemplateGroupUpdateCommand;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;

import com.xdp.model.TemplateGroup;
import com.xdp.repository.TemplateGroupRepository;
import com.xdp.repository.TemplateRepository;
import com.xdp.utils.constant.Constants;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
@Log4j2
public class TemplateGroupService extends BaseService<TemplateGroup, String, TemplateGroupRepository>  {

    private final TemplateRepository templateRepository;
    public TemplateGroupService(TemplateGroupRepository repository, TemplateRepository templateRepository) {
        super(repository);
        this.templateRepository = templateRepository;
    }

    public Page findTemplateGroup(Long cid, String uid, String letter, FilterTemplateGroupCommand command, Pageable pageable) {

        Set<String> functions = (command.getFunction() == null || command.getFunction().isEmpty()) ? null : command.getFunction();
        Set<String> types = (command.getType() == null || command.getType().isEmpty()) ? null : command.getType();
        Page result = repository.findByCompanyIdAndLetter(cid, letter, command.getStatus(), functions, types, pageable);
        return result;
    }

    public TemplateGroup createTemplateGroup(Long cid, String uid, TemplateGroupCreateCommand command) {
        TemplateGroup templateGroup = new TemplateGroup();

        Set<Integer> statusActive = new HashSet<>();
        statusActive.add(1);

        if (command.getCode() == null) {
            throw new BusinessException("template_group_code_is_null");
        }

        Optional<TemplateGroup> templateGroupCheck = repository.findByCompanyIdAndFunctionGroupAndTypeAndCodeAndStatusIn(
                cid, command.getFunctionGroup(), command.getType(),command.getCode(), statusActive);
        if (templateGroupCheck.isPresent()) {
            throw new BusinessException("template_group_code_is_existed");
        }

//        Optional<TemplateGroup> templateGroupCheckCode = repository.findByCompanyIdAndCodeAndStatusIn(
//                cid, command.getCode(), statusActive);
//        if (templateGroupCheckCode.isPresent()) {
//            throw new BusinessException("template_group_code_is_existed");
//        }

        templateGroup.setCode(command.getCode());
        templateGroup.setDescription(command.getDescription());
        templateGroup.setFunctionGroup(command.getFunctionGroup());
        templateGroup.setType(command.getType());
        templateGroup.setCompanyId(cid);
        templateGroup.setStatus(Constants.ENTITY_ACTIVE);
        return repository.save(templateGroup);
    }

    @Transactional
    public TemplateGroup updateTemplateGroup(Long cid, String uid, TemplateGroupUpdateCommand command, String id) {
        TemplateGroup templateGroup = new TemplateGroup();

        Set<Integer> statusActive = new HashSet<>();
        statusActive.add(1);

        if (command.getCode() == null) {
            throw new BusinessException("template_group_code_is_null");
        }

        Optional<TemplateGroup> templateGroupCheck = repository.findById(id);
        if (templateGroupCheck.isEmpty()) {
            throw new BusinessException("template_group_code_is_not_existed");
        }

        if (!templateGroupCheck.get().getCode().equals(command.getCode())) {
            Optional<TemplateGroup> templateGroupCheckDuplicate = repository.findByCompanyIdAndFunctionGroupAndTypeAndStatusIn(
                    cid, command.getFunctionGroup(), command.getType(), statusActive);
            if (templateGroupCheckDuplicate.isPresent()) {
                throw new BusinessException("template_group_code_is_existed");
            }
        }
        templateGroup = templateGroupCheck.get();

        if(templateGroup.getStatus() != Constants.ENTITY_ACTIVE &&
                command.getStatus() != Constants.ENTITY_ACTIVE ){
            throw new BusinessException("template_group_is_expired");
        }

        templateGroup.setCode(command.getCode());
        templateGroup.setDescription(command.getDescription());
        templateGroup.setFunctionGroup(command.getFunctionGroup());
        templateGroup.setType(command.getType());
        templateGroup.setCompanyId(cid);
        templateGroup.setStatus(command.getStatus());
        return repository.save(templateGroup);
    }


}
