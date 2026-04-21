package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.xdp.cache.service.RedisCacheManager;
import com.xdp.command.*;
import com.xdp.dto.PortalUserCreateDto;
import com.xdp.dto.SystemConfigContentDto;
import com.xdp.dto.SystemConfigDto;
import com.xdp.event.AsyncCompleteCheckListEvent;
import com.xdp.extern.HttpRequestService;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.tenant.TenantManager;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.BiddingPackage;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.model.VendorMDServiceModel;
import com.xdp.model.VendorUser;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.BiddingPackageVendorRepository;
import com.xdp.repository.VendorMDServiceRepository;
import com.xdp.repository.VendorUserRepository;
import com.xdp.utils.StringFormat;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.CheckListTypeEnum;
import com.xdp.utils.enums.EventActionEnum;
import com.xdp.utils.enums.ObjectAssignStateEnum;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static com.xdp.lib.utils.Constants.ENTITY_ACTIVE;
import static com.xdp.utils.constant.Constants.EMAILS_KEY;

@Service
@Log4j2
public class VendorMDService extends BaseService<VendorMDServiceModel, String, VendorMDServiceRepository>  {

    @Autowired
    VendorUserRepository vendorUserRepository;

    public VendorMDService(VendorMDServiceRepository repository) {
        super(repository, VendorMDServiceModel.class);
    }

    public List<VendorMDServiceModel> getByCompanyId(Long cid) {
        return repository.findByCompanyId(cid);
    }
}
