package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.xdp.command.SmbFileCommand;
import com.xdp.command.SmbFolderCommand;
import com.xdp.dto.SmbResponseDto;
import com.xdp.extern.StorageSmbService;
import com.xdp.lib.utils.Loggable;
import com.xdp.utils.enums.SmbActionEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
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
    public HashMap permission(Long cid, String uid) {
        HashMap res = new HashMap<>();

        String refType = "";
        String refId = "";

        Map<String, Object> userDataPermission = userService.getUserDataPermission(cid, uid, application, refType, refId);
        // sử dụng policyData, phần phân quyền này là do FE add do cách tổ chức hệ thống.
        // Map<String, Object> userApiPermission = userService.getUserApiPermission(cid, uid,  application, refType, refId);

        try {
            InternetAddress emailAddr = new InternetAddress("phuongtt@ngs.com.vn");
            emailAddr.validate();
            log.info("test");
        } catch (Exception ex) {
            log.error(ex.getMessage());
        }

        return res;
    }
}
