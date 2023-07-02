package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.xdp.command.SmbFileCommand;
import com.xdp.command.SmbFolderCommand;
import com.xdp.dto.PermissionDto;
import com.xdp.dto.SmbResponseDto;
import com.xdp.extern.StorageSmbService;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.MessageContext;
import com.xdp.model.PermissionDefine;
import com.xdp.repository.PermissionDefineRepository;
import com.xdp.utils.enums.SmbActionEnum;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.redisson.misc.Hash;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.xdp.user.share.UserService;

import javax.mail.internet.InternetAddress;

@Log4j2
@Service
@RequiredArgsConstructor
public class PermissionService implements Loggable {

    @Value("${nspace.application}")
    public String application;

    final private UserService userService;
    private final PermissionDefineRepository permissionDefineRepository;

    /**
     * {
     *         "application": "ebidding_bsr",
     *         "refType": "BiddingPackageVendor",
     *         "refId": "398",
     *         "scope": "onlyMeView",
     *         "typeData": true,
     *         "status": 1
     * }
     * @param cid
     * @param uid
     * @return
     */
    public HashMap check(Long cid, String uid) {
        HashMap res = new HashMap<>();

        String refType = "";
        String refId = "";

//        Map<String, Object> userDataPermission = userService.getUserDataPermission(cid, uid, application, refType, refId);
//        Map<String, Object> userDataPermission = userService.getUserDataPermission(cid, uid, "", "", "");
        Map<String, Object> userDataPermission = userService.getUserDataPermission(cid, uid, "ebidding_bsr", refType, refId);
        // sử dụng policyData, phần phân quyền này là do FE add do cách tổ chức hệ thống.
        // Map<String, Object> userApiPermission = userService.getUserApiPermission(cid, uid,  application, refType, refId);

        return res;
    }

    /*
    public List<PermissionDto> list(Long cid, String uid) {
        List<PermissionDto> childs = new ArrayList<>(){{
            add(
                    PermissionDto.builder()
                            .refType("BiddingPackage")
                            .refId("GT-0002")
                            .name("Tên gói thầu con")
                            .childs(new ArrayList<>())
                            .scopes(List.of(
                                    PermissionDto.Scope.builder().code("SELF_DATA").name("Chỉ dữ liệu của mình").build(),
                                    PermissionDto.Scope.builder().code("ALL_DATA").name("Tất cả dữ liệu").build()
                            ))
                            .build()
            );
        }};

        List<PermissionDto> permissionDtos = new ArrayList<>(){{
            add(
                    PermissionDto.builder()
                            .refType("BiddingPackage")
                            .refId("GT-0001")
                            .name("Tên gói thầu")
                            .childs(childs)
                            .scopes(List.of(
                                    PermissionDto.Scope.builder().code("SELF_DATA").name("Chỉ dữ liệu của mình").build(),
                                    PermissionDto.Scope.builder().code("ALL_DATA").name("Tất cả dữ liệu").build()
                            ))
                            .build()
            );
        }};

        return permissionDtos;
    }*/
    public List<PermissionDto> list(Long cid, String uid) {
        List<PermissionDefine> permissionDefines = permissionDefineRepository.findAll();

        if (permissionDefines.isEmpty()) return new ArrayList<>();

        Map<String, PermissionDto> content = new HashMap<>();

        permissionDefines.forEach(item -> {
            String key = item.getRefType() + "." + (item.getRefId() == null ? "" : item.getRefId());
            if (!content.containsKey(key)) {
                content.put(key,
                        PermissionDto.builder()
                                .refType(item.getRefType())
                                .refId(item.getRefId())
                                .name(MessageContext.getMessage(item.getRefName(), LocaleContextHolder.getLocale()))
                                .scopes(List.of(
                                        PermissionDto.Scope.builder()
                                                .code(item.getScope())
                                                .name(MessageContext.getMessage(item.getScopeName(), LocaleContextHolder.getLocale()))
                                                .actions(item.getActionList())
                                                .build()
                                        ))
                                .build());
            }
            else {
                List<PermissionDto.Scope> scopes = new ArrayList<>(content.get(key).getScopes());
                scopes.add(
                        PermissionDto.Scope.builder()
                        .code(item.getScope())
                        .name(MessageContext.getMessage(item.getScopeName(), LocaleContextHolder.getLocale()))
                        .actions(item.getActionList())
                        .build()
                );

                content.get(key).setScopes(scopes);
            }
        });

        return new ArrayList<>(content.values());
    }

    public PermissionDefine create(Long cid, String uid, byte[] payload) {
        JsonObject data = Buffer.buffer(payload).toJsonObject();
        PermissionDefine entity = (PermissionDefine) data.mapTo(PermissionDefine.class);
        entity.setCreateBy(uid);
        entity.setUpdateBy(uid);
        entity.setCompanyId(cid);
        return permissionDefineRepository.save(entity);
    }

    public List<HashMap<String, Object>> grandForMe(Long cid, String uid, Map<String, String> condition) {
        String application = "";
        String refType = condition.getOrDefault("refType", null);
        String refId = condition.getOrDefault("refType", null);
        Map<String, Object> userDataPermission = userService.getUserDataPermission(cid, uid, application, refType, refId);
        List<HashMap<String, Object>> policyData = MapperUtils.map(userDataPermission.get("policyData"), List.class);
        return policyData;
    }
}
