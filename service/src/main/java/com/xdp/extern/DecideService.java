package com.xdp.extern;

import com.xdp.dto.DecideCreateDto;
import com.xdp.dto.UserInfoDto;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.utils.Loggable;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.Objects;

@Service
@Log4j2
@RequiredArgsConstructor
public class DecideService implements Loggable {
    @Value("${nspace.service.bsrMasterData.URL:nothing}")
    public String EbiddingMasterURL;
    @Value("${nspace.service.bsrMasterData.key:nothing}")
    public String EbiddingMasterKey;

    private final HttpRequestService httpRequestService;

    public Object postCreateDecideAfterSignOff(long companyId, DecideCreateDto decide) {
        String uri = EbiddingMasterURL + "/decision/create";
        Object data = httpRequestService.postRequest(EbiddingMasterKey, companyId, "system", uri, decide);
        return data;
    }
}
