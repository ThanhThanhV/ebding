package com.xdp.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.xdp.bsr.exception.BsrException;
import com.xdp.bsrlib.utils.enums.DocumentTypeEnum;
import com.xdp.command.*;
import com.xdp.dto.DocumentDto;
import com.xdp.dto.PolicyAndDeployNoticeDto;
import com.xdp.event.PolicyAnDeployEvent;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StringGeneratorUtils;
import com.xdp.model.Document;
import com.xdp.model.PolicyAndDeploy;
import com.xdp.model.VendorSelectionPlan;
import com.xdp.repository.DocumentRepository;
import com.xdp.repository.PolicyAndDeployRepository;
import com.xdp.repository.VendorSelectionPlanRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.DocumentStatusEnum;
import com.xdp.utils.enums.EOStateEnum;
import com.xdp.utils.enums.VspStateEnum;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.util.*;
import java.util.stream.Collectors;


public abstract class BasePortalService<E extends PersistableEntity, ID extends Serializable, R extends BaseRepo<E, ID>> extends BaseService {
    private final Long masterCompanyId;
    public BasePortalService(R repository) {
        super(repository);
        this.masterCompanyId = null;
    }

    public BasePortalService(R repository, Class<E> entityClass) {
        super(repository, entityClass);
        this.masterCompanyId = null;
    }
}

