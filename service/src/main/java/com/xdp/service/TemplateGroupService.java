package com.xdp.service;

import com.xdp.command.FilterTemplateGroupCommand;
import com.xdp.command.TemplateGroupCreateCommand;
import com.xdp.command.TemplateGroupUpdateCommand;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.TemplateGroup;
import com.xdp.repository.TemplateGroupRepository;
import com.xdp.repository.TemplateRepository;
import com.xdp.utils.constant.Constant;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
@Log4j2
public class TemplateGroupService extends BaseService<TemplateGroup, String, TemplateGroupRepository> implements Loggable {

    private final TemplateRepository templateRepository;
    public TemplateGroupService(TemplateGroupRepository repository, TemplateRepository templateRepository) {
        super(repository);
        this.templateRepository = templateRepository;
    }

    public Page findTemplateGroup(Long cid, String uid, String letter, Integer status, Pageable pageable) {
        return repository.findByCompanyIdAndLetter(cid, letter, status, pageable);
    }

    public Page filterTemplateGroup(Long cid, String uid, FilterTemplateGroupCommand command, Pageable pageable) {
        String function = command.getFunction();
        String type = command.getType();
        Integer status = command.getStatus();
        return repository.filterByCompanyId(cid, function, type, status, pageable);
    }

    public TemplateGroup createTemplateGroup(Long cid, String uid, TemplateGroupCreateCommand command) {
        TemplateGroup templateGroup = new TemplateGroup();

        Set<Integer> statusActive = new HashSet<>();
        statusActive.add(1);
        statusActive.add(2);

        if (command.getCode() == null) {
            throw new BusinessException("commerce_term_code_is_null");
        }

        Optional<TemplateGroup> commerceTermCheck = repository.findByCompanyIdAndCodeAndStatusIn(
                cid, command.getCode(), statusActive);
        if (!commerceTermCheck.isEmpty()) {
            throw new BusinessException("commerce_term_is_existed");
        }

        templateGroup.setCode(command.getCode());
        templateGroup.setDescription(command.getDescription());
        templateGroup.setFunctionGroup(command.getFunction());
        templateGroup.setType(command.getType());
        templateGroup.setCompanyId(cid);
        templateGroup.setStatus(Constant.ENTITY_ACTIVE);
        return repository.save(templateGroup);
    }

    @Transactional
    public TemplateGroup updateTemplateGroup(Long cid, String uid, TemplateGroupUpdateCommand command, String id) {
        TemplateGroup templateGroup = new TemplateGroup();

        Set<Integer> statusActive = new HashSet<>();
        statusActive.add(1);
        statusActive.add(2);

        if (command.getCode() == null) {
            throw new BusinessException("commerce_term_code_is_null");
        }

        Optional<TemplateGroup> templateGroupCheck = repository.findById(id);
        if (templateGroupCheck.isEmpty()) {
            throw new BusinessException("commerce_term_version_is_not_existed");
        }

        if (!templateGroupCheck.get().getCode().equals(command.getCode())) {
            Optional<TemplateGroup> unitCheckDuplicate = repository.findByCompanyIdAndCodeAndStatusIn(
                    cid, command.getCode(), statusActive);
            if (!unitCheckDuplicate.isEmpty()) {
                throw new BusinessException("commerce_term_is_existed");
            }
        }
        templateGroup = templateGroupCheck.get();

        templateGroup.setCode(command.getCode());
        templateGroup.setDescription(command.getDescription());
        templateGroup.setFunctionGroup(command.getFunction());
        templateGroup.setType(command.getType());
        templateGroup.setCompanyId(cid);
        templateGroup.setStatus(command.getStatus());
        return repository.save(templateGroup);
    }

    public TemplateGroup changeStateTemplateGroup(Long cid, String uid, String id, String state) {
        if (state.equals(Constant.ACTIVE)) {
//            templateRepository.getListTemplateByGroupId(id);
        } else if (state.equals(Constant.STOP)) {
            templateRepository.stopTemplateByGroupId(id);
        } else if (state.equals(Constant.UPDATE)) {
            Date now = new Date();
//            templateRepository.
        }
        return new TemplateGroup();
    }

}
