package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.xdp.cache.service.RedisCache;
import com.xdp.cache.service.RedisCacheManager;
import com.xdp.dto.CurrencyDto;
import com.xdp.dto.SystemConfigContentDto;
import com.xdp.dto.SystemConfigDto;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.utils.constant.Constants;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public abstract class EbiddingMdShareService {
    @Value("${nspace.service.bsrMasterData.url}")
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

        Map<String, Object> map = new HashMap<>();

        HttpEntity requestHttp = new HttpEntity<>(map, headers);

        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(EbiddingMDServiceURL + "/account/getAllByCid");
        var responseType = new ParameterizedTypeReference<BaseResponse<CurrencyDto>>() {
        };

        CurrencyDto result = null;

        var response = restTemplate.exchange(builder.buildAndExpand().toUri(), HttpMethod.GET, requestHttp, responseType);
        var body = response.getBody();
        result = body.getData();

        return result;
    }

}

