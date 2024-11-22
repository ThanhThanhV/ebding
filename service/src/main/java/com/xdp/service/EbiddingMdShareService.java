package com.xdp.service;

import com.xdp.dto.CurrencyDto;
import com.xdp.lib.dto.BaseResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.*;

@Service
@Transactional
@Slf4j
public class EbiddingMdShareService {
    @Value("${nspace.service.bsrMasterData.URL}")
    public String EbiddingMDServiceURL;
    @Value("${nspace.service.bsrMasterData.key}")
    public String EbiddingMDServiceKey;

    protected HttpHeaders createHeader(String userId, Long companyId) {
        final HttpHeaders headers = new HttpHeaders();
        headers.set("uid", userId);
        headers.set("cid", String.valueOf(companyId));
        headers.set("key", EbiddingMDServiceKey);
        return headers;
    }

    public CurrencyDto getCurrencyByCode(Long cid, String uid, String code) {
        RestTemplate restTemplate = new RestTemplate();

        final HttpHeaders headers = new HttpHeaders();
        headers.set("cid", String.valueOf(cid));
        headers.set("key", EbiddingMDServiceKey);
        headers.set("uid", uid);

        Map<String, Object> map = new HashMap<>();

        HttpEntity requestHttp = new HttpEntity<>(map, headers);

        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(EbiddingMDServiceURL + "/currency/code/" + code);
        var responseType = new ParameterizedTypeReference<BaseResponse<CurrencyDto>>() {
        };

        CurrencyDto result = null;

        var response = restTemplate.exchange(builder.buildAndExpand().toUri(), HttpMethod.GET, requestHttp, responseType);
        var body = response.getBody();
        result = body.getData();

        return result;
    }

}

