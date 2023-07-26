package com.xdp.api;

import com.xdp.command.SmbFileCommand;
import com.xdp.command.SmbFolderCommand;
import com.xdp.extern.UserExternService;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.ManualService;
import com.xdp.service.MoveJoinBriefService;
import com.xdp.service.PermissionService;
import com.xdp.service.TestService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/manual")
public class ManualApi {
    private final ManualService manualService;

    @PutMapping("/grant-group-users/{groupId}")
    @ActionMapping(action = {EBidPermission.SELF_CHECK})
    public ResponseEntity putGrantGroupUsers(@RequestHeader("cid") Long cid,
                                             @RequestHeader("uid") String uid,
                                             @PathVariable("groupId") Long groupId,
                                             @RequestBody List<HashMap> cmd) {
        try {
            return ResponseUtils.handlerSuccess(manualService.putGrantGroupUsers(cid, uid, groupId, cmd));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}
