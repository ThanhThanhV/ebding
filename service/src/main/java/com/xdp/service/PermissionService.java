package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.xdp.command.SmbFileCommand;
import com.xdp.command.SmbFolderCommand;
import com.xdp.dto.PermissionDto;
import com.xdp.dto.SmbResponseDto;
import com.xdp.extern.StorageSmbService;
import com.xdp.lib.utils.Loggable;
import com.xdp.utils.enums.SmbActionEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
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
    }
}
