package com.xdp.extern;

import com.esotericsoftware.minlog.Log;
import com.xdp.command.CreateUserCommand;
import com.xdp.dto.PortalUserCreateDto;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.utils.constant.BusinessCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URI;

@Service
@Log4j2
@RequiredArgsConstructor
public class HttpRequestService implements Loggable {
    protected HttpHeaders getHeader(String apiKey, String requestUserId, long companyId) {
        final HttpHeaders headers = new HttpHeaders();
        headers.set("key", apiKey);
        headers.set("uid", requestUserId);
        headers.set("cid", String.valueOf(companyId));
        headers.set("Content-Type","application/json;charset=UTF-8");
        return headers;
    }

    public Object postRequest(String apiKey, Long companyId, String userId, String uri, Object payload) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = getHeader(apiKey, userId, companyId);
        HttpEntity request = new HttpEntity<>(payload, headers);
        ParameterizedTypeReference<BaseResponse<Object>> responseType = new ParameterizedTypeReference<BaseResponse<Object>>(){};
        try {
            ResponseEntity res = restTemplate.exchange(new URI(uri), HttpMethod.POST, request, responseType);
            BaseResponse<Object> response = (BaseResponse<Object>) res.getBody();
            if (!response.getCode().equals("0")) {
                Log.error("request error");
                throw new BusinessException(BusinessCode.request_error);
            }
            return response.getData();
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new BusinessException(BusinessCode.request_error);
        }
    }

    public Object putRequest(String apiKey, Long companyId, String userId, String uri, Object payload) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = getHeader(apiKey, userId, companyId);
        HttpEntity request = new HttpEntity<>(payload, headers);
        ParameterizedTypeReference<BaseResponse<Object>> responseType = new ParameterizedTypeReference<>(){};
        try {
            ResponseEntity res = restTemplate.exchange(new URI(uri), HttpMethod.PUT, request, responseType);
            BaseResponse<Object> response = (BaseResponse<Object>) res.getBody();
            if (!response.getCode().equals("0")) {
                Log.error("request error");
                throw new BusinessException(BusinessCode.request_error);
            }
            return response.getData();
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new BusinessException(BusinessCode.request_error);
        }
    }

    public Object getRequest(String apiKey, Long companyId, String userId, String uri) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = getHeader(apiKey, userId, companyId);
        HttpEntity request = new HttpEntity<>(headers);
        ParameterizedTypeReference<BaseResponse<Object>> responseType = new ParameterizedTypeReference<BaseResponse<Object>>(){};
        try {
            ResponseEntity res = restTemplate.exchange(new URI(uri), HttpMethod.GET, request, responseType);
            BaseResponse<Object> response = (BaseResponse<Object>) res.getBody();
            if (!response.getCode().equals("0")) {
                Log.error("request error");
                throw new BusinessException(BusinessCode.request_error);
            }
            return response.getData();
        } catch (Exception e) {
            log.error(e.getMessage());
            return null;
        }
    }
}
