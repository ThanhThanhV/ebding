package com.xdp.service;

import com.xdp.dto.DepartmentDto;
import com.xdp.ebidding.exception.EBiddingException;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.HttpUtils;
import io.vertx.core.json.JsonObject;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.List;

@Service
public class PushToSap {

    @Value("${nspace.service.bsrSyncData.headers:{\"key\":\"test\",\"cid\":0,\"uid\":\"system\"}}")
    public String headers;

    @Value("${nspace.service.bsrSyncData.URL:http://api.gateway.svc.cluster.local:8082/nspace/bsr}")
    public String uri;

    @Value("${nspace.service.bsrMasterData.URL:http://api.gateway.svc.cluster.local:8082/nspace/bsr}")
    public String uriMd;

    public void pushData(Long cid, String uid, String locale, JsonObject payload, String url) {
        String fullUrl = this.uri + url;
        this.pushDataRaw(cid, uid, locale, payload, fullUrl);
    }

//    public void pushDataRaw(Long cid, String uid, String locale, JsonObject payload, String url) {
//        String fullUrl;
//        try {
//            JsonObject headers = new JsonObject(this.headers);
//            headers.put("cid", cid);
//            headers.put("uid", uid);
//            headers.put("Accept-Language", locale);
//            HttpHeaders httpHeaders = HttpUtils.of(headers);
//
//            HttpEntity httpEntity = HttpUtils.createRequestEntity(HttpMethod.POST, httpHeaders, payload);
//
//            RestTemplate restTemplate = new RestTemplate();
//            System.out.println("--> fullURL:" + url);
//            ResponseEntity<String> responseEntity = restTemplate.exchange(
//                    url,
//                    HttpMethod.POST,
//                    httpEntity,
//                    String.class);
//
//        } catch (Exception var11) {
//            String responseBody = ((HttpClientErrorException) var11).getResponseBodyAsString();
//            JsonObject response = new JsonObject(responseBody);
//            fullUrl = response.getString("message");
//            if (!StringUtils.isEmpty(fullUrl) & fullUrl.contains("BusinessException") && fullUrl.indexOf(":") > 0) {
//                fullUrl = fullUrl.substring(fullUrl.indexOf(":") + 1).trim();
//            }
//
//            throw new BusinessException(fullUrl);
//
//        }
//    }

    public Object pushDataRaw(Long cid, String uid, String locale, Object payload, String url) {
        RestTemplate restTemplate = new RestTemplate();
        JsonObject headers = new JsonObject(this.headers);
        headers.put("cid", cid);
        headers.put("uid", uid);
        headers.put("Accept-Language", locale);
        headers.put("Content-Type", "application/json;charset=UTF-8");
        HttpHeaders httpHeaders = HttpUtils.of(headers);
        HttpEntity request = new HttpEntity<>(payload.toString(), httpHeaders);

        ParameterizedTypeReference<BaseResponse<Object>> responseType = new ParameterizedTypeReference<BaseResponse<Object>>(){};
        try {
            ResponseEntity res = restTemplate.exchange(new URI(url), HttpMethod.POST, request, responseType);
            BaseResponse<Object> response = (BaseResponse<Object>) res.getBody();
            if (!response.getCode().equals("0")) {
                throw new EBiddingException(response.getCode(), "request error");
            }
            return response.getData();
        } catch (Exception e) {

            throw new EBiddingException(500, e.getMessage());
        }
    }

    public List<DepartmentDto> getDepartment(String uid, long cid, String buyerUnit, String url) {
        RestTemplate restTemplate = new RestTemplate();
        JsonObject headers = new JsonObject(this.headers);
        headers.put("cid", cid);
        headers.put("uid", uid);

        HttpHeaders httpHeaders = HttpUtils.of(headers);
        HttpEntity<ResponseEntity> request = new HttpEntity<>(httpHeaders);
        String uri = this.uriMd + url + "?codes=" + buyerUnit + ",";

        ParameterizedTypeReference<BaseResponse<List<DepartmentDto>>> responseType = new ParameterizedTypeReference<BaseResponse<List<DepartmentDto>>>() {
        };

        try {
            ResponseEntity res = restTemplate.exchange(new URI(uri), HttpMethod.GET, request, responseType);
            BaseResponse<List<DepartmentDto>> response = (BaseResponse<List<DepartmentDto>>) res.getBody();
            if (response.getData().size() > 0) {
                return response.getData();
            }
            throw new RuntimeException("template not found");
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}
