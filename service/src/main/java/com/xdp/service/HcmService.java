package com.xdp.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.dto.EmployeeDto;
import com.xdp.dto.OrgDto;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.utils.AppConstants;
import com.xdp.utils.Constants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
public class HcmService {
    @Value("${nspace.service.hcm.URL}")
    public String hcmServiceURL;
    @Value("${nspace.service.hcm.key}")
    public String hcmServiceKey;
    @Value("${nspace.service.hcm-1.URL}")
    public String hcmServiceURL1;
    @Value("${nspace.service.hcm-1.key}")
    public String hcmServiceKey1;

    protected HttpHeaders createHeader(String userId, Long companyId) {
        final HttpHeaders headers = new HttpHeaders();
        headers.set("uid", userId);
        headers.set("cid", String.valueOf(companyId));
        headers.set("key", hcmServiceKey);
        return headers;
    }
    protected HttpHeaders createHeader1(String userId, Long companyId) {
        final HttpHeaders headers = new HttpHeaders();
        headers.set("uid", userId);
        headers.set("cid", String.valueOf(companyId));
        headers.set("key", hcmServiceKey1);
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
    public List<EmployeeDto> getListEmployeeEmpCode(Long cid, String uid, List<String> empCodes) {
        try {
            if (!CollectionUtils.isEmpty(empCodes)) {
                URI uri = new URI(hcmServiceURL1 + "/employee-profile/get-list-empCode");
                HttpMethod method = HttpMethod.POST;
                RestTemplate restTemplate = new RestTemplate();
                HttpHeaders headers = createHeader1(uid, cid);
                var request = new HttpEntity<>(empCodes, headers);

                ParameterizedTypeReference<BaseResponse<List<EmployeeDto>>> responseType = new ParameterizedTypeReference<>() {
                };
                var response = restTemplate.exchange(uri, method, request, responseType);
                var resp = response.getBody();
                assert resp != null;
                return resp.getData();
            }
            return new ArrayList<>();
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
    public List<EmployeeDto> findEmployeeDTOByOrgIdsAndIds(Long cid, String uid, List<Long> orgIds, List<Long> empIds, List<String> states, String search) {
        try {
            URI uri = new URI(hcmServiceURL1 + "/employee-profile/find-lst-emp-by-list-org-id-name");
            HttpMethod method = HttpMethod.POST;
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = createHeader1(uid, cid);
            Map<String, Object> setMap = new HashMap<>();
            setMap.put("orgIds", orgIds);
            setMap.put("ids", empIds);
            setMap.put("states", states);
            setMap.put("search", search);
            var request = new HttpEntity<>(setMap, headers);
            ParameterizedTypeReference<BaseResponse<List<Map<String, Object>>>> responseType = new ParameterizedTypeReference<>() {
            };
            var response = restTemplate.exchange(uri, method, request, responseType);
            if (response.getBody() == null) {
                throw new BusinessException("can-not-find-employees-by-orgIds-and-ids");
            }
            List<EmployeeDto> employeeDTOS = new ArrayList<>();
            List<Map<String, Object>> data = MapperUtils.underscoreToCamelcase(response.getBody().getData());
            data.forEach(
                    d -> {
                        employeeDTOS.add(MapperUtils.map(d, EmployeeDto.class));
                    }
            );

            return employeeDTOS;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public List<EmployeeDto> findEmployeesByIds(long cid, String uid, Collection<Long> ids) {
        try {
            if (!CollectionUtils.isEmpty(ids)) {
                URI uri = new URI(hcmServiceURL1 + "/employee-profile/byIds");
                HttpMethod method = HttpMethod.POST;
                RestTemplate restTemplate = new RestTemplate();
                HttpHeaders headers = createHeader1(uid, cid);
                Map<String, Collection<Long>> setMap = new HashMap<>();
                setMap.put("ids", ids);
                var request = new HttpEntity<>(setMap, headers);


                ParameterizedTypeReference<BaseResponse<List<Map<String,Object>>>> responseType = new ParameterizedTypeReference<>() {
                };
                var response = restTemplate.exchange(uri, method, request, responseType);
                var resp = response.getBody();
                assert resp != null;
                List<Map<String,Object>> data =  resp.getData().stream().filter(x-> AppConstants.STATUS_ACTIVE.equals(x.get("status"))).collect(Collectors.toList());
//                ParameterizedTypeReference<BaseResponse<List<EmployeeDTO>>> responseType = new ParameterizedTypeReference<>() {
//                };
//                var response = restTemplate.exchange(uri, method, request, responseType);
//                var resp = response.getBody();
//                assert resp != null;
//                return resp.getData().stream().filter(dto -> Constants.STATUS_ACTIVE.equals(dto.getStatus())).collect(Collectors.toList());
                return  MapperUtils.map(data,EmployeeDto.class);
            }
            return new ArrayList<>();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
