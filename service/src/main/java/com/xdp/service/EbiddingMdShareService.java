package com.xdp.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.dto.CurrencyDto;
import com.xdp.dto.FundDto;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    public List<FundDto> getFundAll(Long cid, String uid) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = createHeader(uid, cid);
        HttpEntity<Map<String, Object>> requestHttp = new HttpEntity<>(null, headers);
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(EbiddingMDServiceURL + "/fund/all");

        try {
            var response = restTemplate.exchange(builder.build().toUri(), HttpMethod.GET, requestHttp, String.class);
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            BaseResponse<List<FundDto>> result = objectMapper.readValue(response.getBody(),
                    new TypeReference<BaseResponse<List<FundDto>>>() {
                    });
            if (result != null && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("Error while fetching all organizations from HCM Service: {}", e.getMessage(), e);
        }
        return new ArrayList<>();
    }

}

