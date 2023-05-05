package com.xdp.extern;

import com.xdp.dto.BookingRoomEOfficeDto;
import com.xdp.dto.BookingRoomEOfficeRequestDto;
import com.xdp.dto.DecideCreateDto;
import com.xdp.lib.utils.Loggable;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Log4j2
@RequiredArgsConstructor
public class EofficeService implements Loggable {
    @Value("${nspace.service.bsrSyncData.URL:nothing}")
    public String remoteURL;
    @Value("${nspace.service.bsrSyncData.key:nothing}")
    public String remoteKey;

    private final HttpRequestService httpRequestService;

    public Object postRequestBookingRoom(long companyId, BookingRoomEOfficeRequestDto requestData) {
        String uri = remoteURL + "/eoffice/request-booking-room";
        Object data = httpRequestService.postRequest(remoteKey, companyId, "system", uri, requestData);
        return data;
    }
}
