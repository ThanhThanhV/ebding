package com.xdp.extern;

import com.xdp.command.PushEOfficeCommand;
import com.xdp.dto.BookingRoomEOfficeRequestDto;
import com.xdp.dto.BookingRoomResponseDto;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Service
@Log4j2
@RequiredArgsConstructor
public class StorageSmbService implements Loggable {
    @Value("${nspace.service.storage.URL:nothing}")
    public String remoteURL;
    @Value("${nspace.service.storage.key:nothing}")
    public String remoteKey;

    private final HttpRequestService httpRequestService;

    public HashMap getInfo(long companyId, HashMap requestData) {
        String uri = remoteURL + "/sync/acl/bsr";
        Object data = httpRequestService.postRequest(remoteKey, companyId, "system", uri, requestData);
        if (data instanceof List<?>) {
            return MapperUtils.map(((ArrayList<?>) data).get(0), HashMap.class);
        }
        return MapperUtils.map(data, HashMap.class);
    }

    public HashMap postMoveFile(long companyId, HashMap requestData) {
        String uri = remoteURL + "/sync";
        Object data = httpRequestService.postRequest(remoteKey, companyId, "system", uri, requestData);
        if (data instanceof List<?>) {
            return MapperUtils.map(((ArrayList<?>) data).get(0), HashMap.class);
        }
        return MapperUtils.map(data, HashMap.class);
    }

    public HashMap putUpdatePermission(long companyId, HashMap requestData) {
        String uri = remoteURL + "/sync/acl/bsr";
        Object data = httpRequestService.putRequest(remoteKey, companyId, "system", uri, requestData);
        if (data instanceof List<?>) {
            return MapperUtils.map(((ArrayList<?>) data).get(0), HashMap.class);
        }
        return MapperUtils.map(data, HashMap.class);
    }
}
