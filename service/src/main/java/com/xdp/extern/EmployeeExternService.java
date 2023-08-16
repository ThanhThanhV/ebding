package com.xdp.extern;

import com.xdp.command.SmbFileCommand;
import com.xdp.dto.UserInfoDto;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.user.share.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Log4j2
@RequiredArgsConstructor
public class EmployeeExternService implements Loggable {
    @Value("${nspace.service.bsrMasterData.URL}")
    public String remoteURL;
    @Value("${nspace.service.bsrMasterData.key:nothing}")
    public String remoteKey;

    private final HttpRequestService httpRequestService;

    public HashMap getDetailByCode(long companyId, String code) {
        String uri = remoteURL + "/employee/" + code + "/detail";
        Object data = httpRequestService.getRequest(remoteKey, companyId, "system", uri);
        if (data instanceof List<?>) {
            return MapperUtils.map(((ArrayList<?>) data).get(0), HashMap.class);
        }
        if (data == null) return null;
        return MapperUtils.map(data, HashMap.class);
    }

    public HashMap findByEmail(long companyId, String email) {
        String uri = remoteURL + "/employee/find-by-email/" + email;
        Object data = httpRequestService.getRequest(remoteKey, companyId, "system", uri);
        if (data instanceof List<?>) {
            return MapperUtils.map(((ArrayList<?>) data).get(0), HashMap.class);
        }
        if (data == null) return null;
        return MapperUtils.map(data, HashMap.class);
    }
}
