package com.xdp.extern;

import com.xdp.dto.DecideCreateDto;
import com.xdp.dto.UserInfoDto;
import com.xdp.lib.dto.BaseResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
@RequiredArgsConstructor
public class DecideService  {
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
