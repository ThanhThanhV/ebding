package com.xdp.extern;

import com.xdp.command.PushEOfficeCommand;
import com.xdp.command.SmbFileCommand;
import com.xdp.command.SmbFolderCommand;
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
    //@@@FIXME: convert URL2 --> URL: đang fix cho bsr
    @Value("${nspace.service.storage.URL2:#{null}}")
    public String remoteURL2;
    @Value("${nspace.service.storage.URL}")
    public String remoteURL;
    @Value("${nspace.service.storage.key:nothing}")
    public String remoteKey;

    private final HttpRequestService httpRequestService;

    private String getURL() {
        return remoteURL2 == null? remoteURL: remoteURL2;
    }

    public HashMap getInfo(long companyId, SmbFileCommand requestData) {
        String uri = getURL() + "/sync/acl/bsr";
        Object data = httpRequestService.postRequest(remoteKey, companyId, "system", uri, requestData);
        if (data instanceof List<?>) {
            return MapperUtils.map(((ArrayList<?>) data).get(0), HashMap.class);
        }
        return MapperUtils.map(data, HashMap.class);
    }

    public HashMap postMoveFile(long companyId, SmbFileCommand requestData) {
        String uri = getURL() + "/sync";
        Object data = httpRequestService.postRequest(remoteKey, companyId, "system", uri, requestData);
        if (data instanceof List<?>) {
            return MapperUtils.map(((ArrayList<?>) data).get(0), HashMap.class);
        }
        return MapperUtils.map(data, HashMap.class);
    }

    public HashMap putUpdateFilePermission(long companyId, SmbFileCommand requestData) {
        String uri = getURL() + "/sync/acl/bsr";
        Object data = httpRequestService.putRequest(remoteKey, companyId, "system", uri, requestData);
        if (data instanceof List<?>) {
            return MapperUtils.map(((ArrayList<?>) data).get(0), HashMap.class);
        }
        return MapperUtils.map(data, HashMap.class);
    }

    public HashMap putUpdateFolderPermission(long companyId, SmbFolderCommand requestData) {
        String uri = getURL() + "/sync/acl/bsr";
        Object data = httpRequestService.putRequest(remoteKey, companyId, "system", uri, requestData);
        if (data instanceof List<?>) {
            return MapperUtils.map(((ArrayList<?>) data).get(0), HashMap.class);
        }
        return MapperUtils.map(data, HashMap.class);
    }
}
