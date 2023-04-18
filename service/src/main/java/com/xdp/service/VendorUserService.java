package com.xdp.service;

import com.xdp.bsr.exception.BsrException;
import com.xdp.command.CreateUserCommand;
import com.xdp.command.PortalCreateUserCommand;
import com.xdp.command.VendorUserUpdatePassword;
import com.xdp.dto.PortalUserCreateDto;
import com.xdp.dto.SystemConfigContentDto;
import com.xdp.dto.SystemConfigDto;
import com.xdp.extern.HttpRequestService;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.model.VendorUser;
import com.xdp.repository.VendorUserRepository;
import com.xdp.utils.StringFormat;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@Log4j2
public class VendorUserService extends BaseService<VendorUser, String, VendorUserRepository> implements Loggable {
    @Value("${nspace.service.user.URL:nothing}")
    public String userUrl;
    @Value("${nspace.service.user.key:nothing}")
    public String userKey;
    private final BiddingPackageVendorService biddingPackageVendorService;
    private final HttpRequestService httpRequestService;
    private final SystemConfigService systemConfigService;
    public VendorUserService(VendorUserRepository repository, BiddingPackageVendorService _biddingPackageVendorService,
                             HttpRequestService _httpRequestService, SystemConfigService _systemConfigService) {
        super(repository);
        this.biddingPackageVendorService = _biddingPackageVendorService;
        this.httpRequestService = _httpRequestService;
        this.systemConfigService = _systemConfigService;
    }

    public List<VendorUser> getByVendor(Long cid, String uid, String vendorCode) {
        return repository.findByVendorCode(vendorCode);
    }

    private Long getSystemConfig(Long companyId) {
        return systemConfigService.getSystemConfig(companyId, "system");
    }

    protected PortalUserCreateDto createUserLogin(Long companyId, String userId, CreateUserCommand payload) {
        Long portalCompanyId = getSystemConfig(companyId);

        String uri = userUrl + "/user";
        payload.setCompanyId(portalCompanyId);

        try {
            Object data = httpRequestService.postRequest(userKey, portalCompanyId, userId, uri, payload);
            return MapperUtils.map(data, PortalUserCreateDto.class);
        } catch (Exception ex) {
            throw new BsrException(400, "create-user-failed-or-existed");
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
            throw new BsrException(400, "create-user-failed-or-existed");
        }
    }
//    public String SplittingFullName(String fullName) {
//        String firstName = null;
//        String lastName = null;
//        String middleName = null;
//        //String fullName = "John Erich Daws Black";
//        int idx = fullName.lastIndexOf(' ');
//        if (idx == -1)
//            lastName = fullName;
//        else {
//            firstName = fullName.substring(0, idx);
//            lastName  = fullName.substring(idx + 1);
//        }
//    }

//    @Transactional
    public Object createUser(Long cid, String uid, PortalCreateUserCommand cmd) {
        CreateUserCommand userCommand = MapperUtils.copy(cmd, new CreateUserCommand());
        userCommand.setPhone(cmd.getPhoneNumber());
        userCommand.setPassword(StringFormat.randomPassword());
        // map fullName to firstName, lastName, middleName
//        FIXME no check null for fullName
        String fullName = cmd.getFullName();
        int idx = fullName.lastIndexOf(' ');
        if (idx == -1)
            userCommand.setLastName(fullName);
        else {
            userCommand.setFirstName(fullName.substring(0, idx));
            userCommand.setLastName(fullName.substring(idx + 1));
        }

        PortalUserCreateDto user = createUserLogin(cid, uid, userCommand);
        // create
        VendorUser vendorUser = updateOrCreate(cid, uid, cmd.getVendorCode(), user);
        // if has packageCode --> update
        if (cmd.getBpVendorId() != null) {
            BiddingPackageVendor biddingPackageVendor = biddingPackageVendorService.updateUser(cid,
                    cmd.getBpVendorId(), user.getId(), vendorUser.getVendorCode());
            if (vendorUser.getName() == null) {
                vendorUser.setName(biddingPackageVendor.getRepresentative());
                repository.save(vendorUser);
            }
        }
        return vendorUser;
    }

    @Transactional(readOnly = true)
    public VendorUser getByUser(Long cid, String uid, String portalUserId) {
        Optional<VendorUser> vendorUsers = repository.findByUidAndStatus(portalUserId, Constants.ENTITY_ACTIVE);
        if (vendorUsers.isEmpty()) {
            return null;
        }
        return vendorUsers.get();
    }

    @Transactional
    public Object updatePassword(Long companyId, String userId, VendorUserUpdatePassword command){
        Long portalCompanyId = getSystemConfig(companyId);
        String uri = userUrl + "/user/updatePassword";
        Object data = httpRequestService.putRequest(userKey, portalCompanyId, userId, uri, command);
        return MapperUtils.map(data, PortalUserCreateDto.class);
    }
}
