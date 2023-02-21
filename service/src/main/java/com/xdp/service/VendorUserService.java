package com.xdp.service;

import com.xdp.bsr.exception.BsrException;
import com.xdp.command.CreateUserCommand;
import com.xdp.command.PortalCreateUserCommand;
import com.xdp.dto.PortalUserCreateDto;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.model.VendorUser;
import com.xdp.repository.VendorUserRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@Service
@Log4j2
public class VendorUserService extends BaseService<VendorUser, String, VendorUserRepository> implements Loggable {
    @Value("${nspace.service.user.URL:nothing}")
    public String userUrl;
    @Value("${nspace.service.user.key:nothing}")
    public String userKey;
    private final BiddingPackageVendorService biddingPackageVendorService;
    public VendorUserService(VendorUserRepository repository, BiddingPackageVendorService _biddingPackageVendorService) {
        super(repository);
        this.biddingPackageVendorService = _biddingPackageVendorService;
    }

    public List<VendorUser> getByVendor(Long cid, String uid, String vendorCode) {
        return repository.findByVendorCode(vendorCode);
    }

    protected HttpHeaders getRequest(String requestUserId, long companyId) {
        final HttpHeaders headers = new HttpHeaders();
        headers.set("key", userKey);
        headers.set("uid", requestUserId);
        headers.set("cid", String.valueOf(companyId));
        headers.set("Content-Type","application/json;charset=UTF-8");
        return headers;
    }

    protected PortalUserCreateDto createUserLogin(Long companyId, String userId, CreateUserCommand payload) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = getRequest(userId, companyId);
        HttpEntity request = new HttpEntity<>(payload, headers);
        String uri = userUrl + "/user";
        ParameterizedTypeReference<BaseResponse<Object>> responseType = new ParameterizedTypeReference<BaseResponse<Object>>(){};
        try {
            ResponseEntity res = restTemplate.exchange(new URI(uri), HttpMethod.POST, request, responseType);
            BaseResponse<Object> response = (BaseResponse<Object>) res.getBody();
            if (!response.getCode().equals("0")) {
                throw new BsrException(500, "create user error");
            }
            return MapperUtils.map(response.getData(), PortalUserCreateDto.class);
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new BsrException(500, e.getMessage());
        }
    }

    public VendorUser getOrCreate(String vendorCode, PortalUserCreateDto user) {
        VendorUser vendorUser = VendorUser.builder()
                .vendorCode(vendorCode)
                .email(user.getEmail())
                .phoneNumber(null)
                .uid(user.getId())
                .name(user.getFullName())
                .build();
        return repository.save(vendorUser);
    }

    @Transactional
    public VendorUser createUser(Long cid, String uid, PortalCreateUserCommand cmd) {
        CreateUserCommand userCommand = MapperUtils.copy(cmd, new CreateUserCommand());
        PortalUserCreateDto user = createUserLogin(cid, uid, userCommand);
        // create
        VendorUser vendorUser = getOrCreate(cmd.getVendorCode(), user);
        // if has packageCode --> update
        if (cmd.getBpVendorId() != null) {
            biddingPackageVendorService.updateUser(cmd.getBpVendorId(), user.getId(), vendorUser.getVendorCode());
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
}
