package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.xdp.cache.service.RedisCacheManager;
import com.xdp.command.CheckListCompleteCommand;
import com.xdp.command.CreateUserCommand;
import com.xdp.command.PortalCreateUserCommand;
import com.xdp.command.VendorUserUpdatePassword;
import com.xdp.dto.*;
import com.xdp.event.AsyncCompleteCheckListEvent;
import com.xdp.event.PushFirebaseNoticeEvent;
import com.xdp.extern.HttpRequestService;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.tenant.TenantManager;
import com.xdp.lib.utils.Constants;

import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.BiddingPackage;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.model.PolicyAndDeploy;
import com.xdp.model.VendorUser;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.BiddingPackageVendorRepository;
import com.xdp.repository.VendorUserRepository;
import com.xdp.utils.StringFormat;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.CheckListTypeEnum;
import com.xdp.utils.enums.ObjectAssignStateEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.util.*;

import static com.xdp.lib.utils.Constants.ENTITY_ACTIVE;

@Service
@Log4j2
public class VendorUserService extends BaseService<VendorUser, String, VendorUserRepository>  {

    @Value("${nspace.service.tenantVendor:ebiding-public-tenant}")
    public String tenantVendor;
    @Value("${nspace.service.user.URL:nothing}")
    public String userUrl;
    @Value("${nspace.service.user.key:nothing}")
    public String userKey;

    @Value("${nspace.debugMode:false}")
    public Boolean debugMode;

    private final TenantManager tm;

    private final BiddingPackageVendorService biddingPackageVendorService;
    private final BiddingPackageVendorRepository biddingPackageVendorRepository;
    private final HttpRequestService httpRequestService;
    private final EventService eventService;
    private final SystemConfigService systemConfigService;
    private final BiddingPackageRepository biddingPackageRepository;

    private final ApplicationEventPublisher applicationEventPublisher;

    private RedisCacheManager redisCacheManager;
    private Map<Long, Long> cacheGroup;

    @PostConstruct
    public void init() {
        cacheGroup = new HashMap<>();
    }

    public VendorUserService(VendorUserRepository repository, BiddingPackageVendorService _biddingPackageVendorService,
                             BiddingPackageVendorRepository biddingPackageVendorRepository,
                             HttpRequestService _httpRequestService, EventService eventService,
                             SystemConfigService _systemConfigService, BiddingPackageRepository biddingPackageRepository,
                             ApplicationEventPublisher applicationEventPublisher,
                             TenantManager tm) {
        super(repository);
        this.biddingPackageVendorService = _biddingPackageVendorService;
        this.biddingPackageVendorRepository = biddingPackageVendorRepository;
        this.httpRequestService = _httpRequestService;
        this.eventService = eventService;
        this.systemConfigService = _systemConfigService;
        this.biddingPackageRepository = biddingPackageRepository;
        this.applicationEventPublisher = applicationEventPublisher;
        this.tm = tm;
    }

    public List<VendorUser> getByVendor(Long cid, String uid, String vendorCode) {
        return repository.findByVendorCode(vendorCode);
    }

    private Long getSystemConfig(Long companyId) {
        return systemConfigService.getSystemConfig(companyId, "system");
    }

    protected PortalUserCreateDto createUserLogin(Long companyId, String userId, CreateUserCommand payload) {
        switchTenant(tenantVendor);
        Long portalCompanyId = getSystemConfig(companyId);

        String uri = userUrl + "/admin";
        payload.setCompanyId(portalCompanyId);

        try {
            Object data = httpRequestService.postRequest(userKey, portalCompanyId, userId, uri, payload);
            return MapperUtils.map(data, PortalUserCreateDto.class);
//            return new PortalUserCreateDto();
        } catch (Exception ex) {
            throw new BusinessException(ValidationCode.create_user_failed_or_existed);
        }
    }

    public VendorUser updateOrCreate(Long cid, String uid, String vendorCode, PortalUserCreateDto user) {
        try {
            VendorUser vendorUser = repository.findByVendorCodeAndEmail(vendorCode, user.getEmail()).orElse(
                    VendorUser.builder()
                            .companyId(cid)
                            .createBy(uid)
                            .vendorCode(vendorCode)
                            .email(user.getEmail())
                            .phoneNumber(user.getPhone())
                            .build()
            );
            vendorUser.setName(user.getFullName());
            vendorUser.setUid(user.getId());

            return repository.save(vendorUser);
        } catch (Exception ex) {
            throw new BusinessException(ValidationCode.create_user_failed_or_existed);
        }
    }

    @Transactional
    public Object createUser(Long cid, String uid, PortalCreateUserCommand cmd) {
        // check condition vendor is sent letter
        if (cmd.getBpVendorId() != null) {
            biddingPackageVendorService.validSentLetter(cid, cmd.getBpVendorId());
        }
        String password = StringFormat.randomPassword(debugMode);

        CreateUserCommand userCommand = MapperUtils.copy(cmd, new CreateUserCommand());
        userCommand.setPhone(cmd.getPhoneNumber());
        userCommand.setPassword(password);

//        if (userCommand.getCompanyId() == null) userCommand.setCompanyId(cid);
        // a Phương chưa check null, sửa thành "" nếu null
        String fullName = cmd.getFullName() == null ? "" : cmd.getFullName();
        int idx = fullName.lastIndexOf(' ');
        if (idx == -1)
            userCommand.setLastName(fullName);
        else {
            userCommand.setFirstName(fullName.substring(0, idx));
            userCommand.setLastName(fullName.substring(idx + 1));
        }

        PortalUserCreateDto user = createUserLogin(cid, uid, userCommand);
        // create
        VendorUser vendorUser = updateOrCreate(cid, uid, cmd.getVendorcode(), user);
        // if has packageCode --> update
        if (cmd.getBpVendorId() != null) {
            BiddingPackageVendor biddingPackageVendor = biddingPackageVendorService.updateUser(cid,
                    cmd.getBpVendorId(), user.getId(), vendorUser.getVendorCode(), password);
            if (vendorUser.getName() == null) {
                vendorUser.setName(biddingPackageVendor.getRepresentative());
                repository.save(vendorUser);
            }
        }

        BiddingPackageVendor vendor = biddingPackageVendorService.getById(cmd.getBpVendorId());

        //PREPARE NOTICE
        //get template notice
        //comment by Son
//        FirebaseDataNotiDTO dataNoti = new FirebaseDataNotiDTO();
//        dataNoti.setAction("SIGN_UP");
//        dataNoti.setApplication("ebidding-bsr-service");
//        dataNoti.setCollapseKey("SIGN_UP");
//        dataNoti.setEvent("notice");
//        dataNoti.setCode("bsr.notiSignup");
//        dataNoti.setArgs("code");
//        dataNoti.setParams(List.of(vendor.getBiddingPackageCode()));

        Optional<BiddingPackageVendor> biddingPackageVendor = biddingPackageVendorRepository.findById(user.getId());
        if (biddingPackageVendor.isPresent()) {
            Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCodeAndStatus(biddingPackageVendor.get().getBiddingPackageCode(), ENTITY_ACTIVE);
            // prepare data
            if (biddingPackageOptional.isPresent()) {
                Map<String, Object> map = new HashMap<>();
                map.put("biddingPackageCode", vendor.getBiddingPackageCode());
                map.put("biddingPackageName", biddingPackageOptional.get().getName());
                map.put("vendorName", vendorUser.getName());
                //send notice
//                eventService.prepareNotice(cid, uid, dataNoti, map);
//                FirebaseDto dto = new FirebaseDto();
                Long companyId = getCacheCompanyByCompanyId(cid);
//                dto.setCid(companyId);
//                dto.setUid(biddingPackageOptional.get().getCreateBy());
//                dto.setDataNoti(dataNoti);
//                dto.setMap(map);
//                applicationEventPublisher.publishEvent(new PushFirebaseNoticeEvent(new Object(), companyId, 1, null, dto));

                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_150.getValue())
                        .refType(BiddingPackageVendor.class.getSimpleName())
                        .refId(biddingPackageVendor.get().getBiddingPackageCode())
                        .state(ObjectAssignStateEnum.IN_PROGRESS.getValue())
                        .userId(biddingPackageVendor.get().getCreateBy())
                        .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                        .build();
                applicationEventPublisher.publishEvent(new AsyncCompleteCheckListEvent(this, companyId, 0, null, completeCheckListDto));
            }
        }
        return vendorUser;
    }

    public VendorUser createUserAndGrant(Long cid, String uid, PortalCreateUserCommand cmd) {
        CreateUserCommand userCommand = MapperUtils.copy(cmd, new CreateUserCommand());
        userCommand.setPhone(cmd.getPhoneNumber());
        userCommand.setPassword("123456@");

        String fullName = cmd.getFullName() == null ? "" : cmd.getFullName();
        int idx = fullName.lastIndexOf(' ');
        if (idx == -1)
            userCommand.setLastName(fullName);
        else {
            userCommand.setFirstName(fullName.substring(0, idx));
            userCommand.setLastName(fullName.substring(idx + 1));
        }
        PortalUserCreateDto user = createUserLogin(cid, uid, userCommand);
        // create
        VendorUser vendorUser = updateOrCreate(cid, uid, cmd.getVendorcode(), user);
        return vendorUser;
    }

    //@Transactional(readOnly = true)
    public VendorUser getByUser(Long cid, String uid, String portalUserId) {
        Optional<VendorUser> vendorUsers = repository.findByUidAndStatus(portalUserId, Constants.ENTITY_ACTIVE);
        if (vendorUsers.isEmpty()) {
            return null;
        }
        return vendorUsers.get();
    }

    @Transactional
    public Object updatePassword(Long companyId, String userId, VendorUserUpdatePassword command) {
        Long portalCompanyId = getSystemConfig(companyId);
        String uri = userUrl + "/user/updatePassword";
        Object data = httpRequestService.putRequest(userKey, portalCompanyId, userId, uri, command);
        return MapperUtils.map(data, PortalUserCreateDto.class);
    }

    public Long getCacheCompanyByCompanyId(Long companyId) {
        //set cache
        if (!cacheGroup.containsKey(companyId)) {
            try {
                Long response = switchCompany(companyId);
                if (response != null) {
                    cacheGroup.put(companyId, response);
                }
            } catch (Exception ex) {
                Log.error(ex.getMessage());
            }
        }
        return cacheGroup.get(companyId);
    }
    public Long switchCompany(Long cid) {
        // nếu chưa có cached:
        SystemConfigContentDto config = MapperUtils.map(getConfig(cid), SystemConfigContentDto.class);
        if (Objects.equals(config.getSource(), cid)) {
            return config.getDestination();
        } else {
            return config.getSource();
        }
    }

    private Object getConfig(Long cid) {
        SystemConfigDto config = StaticContextAccessor.getBean(SystemConfigService.class).getData(cid, "system", com.xdp.utils.constant.Constants.SYSTEM_CONFIG_COMPANY);
        return config.getContent();
    }

    private void switchTenant(String tenant) {
        for(Object t: tm.getTenantList()) {
            if (t.toString().equals(tenantVendor)) {
                tm.getCurrentTenant().set(tenantVendor);
                break;
            }
        }
    }


}
