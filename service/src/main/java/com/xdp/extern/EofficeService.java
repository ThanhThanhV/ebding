package com.xdp.extern;

import com.xdp.command.PushEOfficeCommand;
import com.xdp.dto.BookingRoomEOfficeDto;
import com.xdp.dto.BookingRoomEOfficeRequestDto;
import com.xdp.dto.BookingRoomResponseDto;
import com.xdp.dto.DecideCreateDto;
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
public class EofficeService implements Loggable {
    @Value("${nspace.service.bsrSyncData.URL:nothing}")
    public String remoteURL;
    @Value("${nspace.service.bsrSyncData.key:nothing}")
    public String remoteKey;

    private final HttpRequestService httpRequestService;

    public BookingRoomResponseDto postRequestBookingRoom(long companyId, BookingRoomEOfficeRequestDto requestData) {
        String uri = remoteURL + "/eoffice/request-booking-room";
        Object data = httpRequestService.postRequest(remoteKey, companyId, "system", uri, requestData);
        if (data instanceof List<?>) {
            return MapperUtils.map(((ArrayList<?>) data).get(0), BookingRoomResponseDto.class);
        }
        return MapperUtils.map(data, BookingRoomResponseDto.class);
    }

    public HashMap postSigning(long companyId, PushEOfficeCommand requestData) {
        String uri = remoteURL + "/eoffice/signing";
        Object data = httpRequestService.postRequest(remoteKey, companyId, "system", uri, requestData);
        if (data instanceof List<?>) {
            return MapperUtils.map(((ArrayList<?>) data).get(0), HashMap.class);
        }
        return MapperUtils.map(data, HashMap.class);
    }

    public HashMap postDownLoad(long companyId, HashMap requestData) {
        String uri = remoteURL + "/eoffice/download";
        Object data = httpRequestService.postRequest(remoteKey, companyId, "system", uri, requestData);
        if (data instanceof List<?>) {
            return MapperUtils.map(((ArrayList<?>) data).get(0), HashMap.class);
        }
        return MapperUtils.map(data, HashMap.class);
    }
}
