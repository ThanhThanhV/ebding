package com.xdp.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.dto.OrgDto;
import com.xdp.lib.dto.BaseResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Transactional
@Slf4j
public class HcmService {
    @Value("${nspace.service.hcm.URL}")
    public String hcmServiceURL;
    @Value("${nspace.service.hcm.key}")
    public String hcmServiceKey;

    protected HttpHeaders createHeader(String userId, Long companyId) {
        final HttpHeaders headers = new HttpHeaders();
        headers.set("uid", userId);
        headers.set("cid", String.valueOf(companyId));
        headers.set("key", hcmServiceKey);
        return headers;
    }

    public List<OrgDto> getAllOrg(Long cid, String uid) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = createHeader(uid, cid);
        HttpEntity<Map<String, Object>> requestHttp = new HttpEntity<>(null, headers);
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(hcmServiceURL + "/generic/org/all");

        try {
            var response = restTemplate.exchange(builder.build().toUri(), HttpMethod.GET, requestHttp, String.class);
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            BaseResponse<List<OrgDto>> result = objectMapper.readValue(response.getBody(),
                    new TypeReference<BaseResponse<List<OrgDto>>>() {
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
