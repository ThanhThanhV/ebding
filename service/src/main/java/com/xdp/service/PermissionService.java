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

import java.util.*;

import com.xdp.user.share.UserService;

import javax.mail.internet.InternetAddress;

@Log4j2
@Service
@RequiredArgsConstructor
public class PermissionService implements Loggable {

    @Value("${nspace.ebidding.application:ebidding_bsr}")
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

    public HashMap<String, List<String>> getScopeByRef(Long cid, String uid, String refType) {
        HashMap<String, List<String>> res = new HashMap<>();

        Map<String, Object> userDataPermission = userService.getUserDataPermission(cid, uid, application, refType, "");

        List<HashMap<String, Object>> policyData = MapperUtils.map(userDataPermission.get("policyData"), List.class);

        if (policyData.isEmpty()) return res;

        policyData.forEach(policy -> {
            if (refType != null && !policy.get("refType").equals(refType)) return;

            String scope = (String) policy.get("scope");
            List<String> parts = Arrays.asList(scope.split("\\."));
            if (parts.size() == 1) {
                res.put(parts.get(0), new ArrayList<>());
            }
            else {
                res.put(parts.get(0), parts.subList(1, parts.size()));
            }
        });

        return res;
    }
}
