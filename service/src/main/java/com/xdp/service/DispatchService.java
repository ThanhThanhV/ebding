package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.xdp.command.PushDocumentManagementCommand;
import com.xdp.dto.CurrencyDto;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.HttpUtils;
import com.xdp.storage.share.dto.AttachmentActionResponse;
import com.xdp.storage.share.dto.AttachmentResponse;
import com.xdp.storage.share.external.AttachmentShareV2Api;
import com.xdp.utils.constant.BusinessCode;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.http.converter.FormHttpMessageConverter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
@Slf4j
public class DispatchService {
    @Value("${nspace.service.dispatchService.url}")
    public String DispatchServiceURL;
    @Value("${nspace.service.dispatchService.key}")
    public String DispatchServiceKey;

    @Value("${nspace.service.storage.url}")
    public String storageServiceURL;
    @Value("${nspace.service.storage.key}")
    public String storageServiceKey;
    @Autowired
    private AttachmentShareV2Api attachmentShareV2Api;

    @Value("${nspace.service.bsrSyncData.headers:{\"key\":\"test\",\"cid\":0,\"uid\":\"system\"}}")
    public String headers;

    protected HttpHeaders createHeader(String userId, Long companyId) {
        final HttpHeaders headers = new HttpHeaders();
        headers.set("uid", userId);
        headers.set("cid", String.valueOf(companyId));
        headers.set("key", DispatchServiceKey);
        return headers;
    }

    public Map<String, Object> submitDocument(Long cid, String uid, PushDocumentManagementCommand payload) {
        RestTemplate restTemplate = new RestTemplate();

        final HttpHeaders headers = new HttpHeaders();
        headers.set("cid", String.valueOf(cid));
        headers.set("key", DispatchServiceKey);
        headers.set("uid", uid);

        Map<String, Object> map = new HashMap<>();


        HttpEntity requestHttp = new HttpEntity<>(payload, headers);

        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(DispatchServiceURL + "/document/internal");
        var responseType = new ParameterizedTypeReference<BaseResponse<Map<String, Object>>>() {
        };

        Map<String, Object> result = null;

        var response = restTemplate.exchange(builder.buildAndExpand().toUri(), HttpMethod.POST, requestHttp, responseType);
        var body = response.getBody();
        result = body.getData();

        return result;
    }

    public Map<String, Object> getDetailDocument(Long cid, String uid, Long id) {
        RestTemplate restTemplate = new RestTemplate();

        final HttpHeaders headers = new HttpHeaders();
        headers.set("cid", String.valueOf(cid));
        headers.set("key", DispatchServiceKey);
        headers.set("uid", uid);

        Map<String, Object> map = new HashMap<>();


        HttpEntity requestHttp = new HttpEntity<>(map, headers);

        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(DispatchServiceURL + "/document/" + id);
        var responseType = new ParameterizedTypeReference<BaseResponse<Map<String, Object>>>() {
        };

        Map<String, Object> result = null;

        var response = restTemplate.exchange(builder.buildAndExpand().toUri(), HttpMethod.GET, requestHttp, responseType);
        var body = response.getBody();
        result = body.getData();

        return result;
    }

    ResponseEntity cloneFile(Long cid, String uid, String locale, JsonObject payload, String url) {
        RestTemplate restTemplate = new RestTemplate();
        JsonObject headers = new JsonObject(this.headers);
        headers.put("cid", cid);
        headers.put("uid", uid);
        headers.put("Accept-Language", locale);
        headers.put("Content-Type", "application/json;charset=UTF-8");
        HttpHeaders httpHeaders = HttpUtils.of(headers);
        HttpEntity request = new HttpEntity<>(payload.toString(), httpHeaders);

        ParameterizedTypeReference<BaseResponse<Object>> responseType = new ParameterizedTypeReference<BaseResponse<Object>>() {
        };
        try {
            ResponseEntity res = restTemplate.exchange(new URI(url), HttpMethod.POST, request, responseType);
            if (!(res.getStatusCode() == HttpStatus.OK)) {
//                throw new BusinessException(String.valueOf(res.getStatusCode()), "request error");
                throw new BusinessException(BusinessCode.request_error);
            }
            return res;
        } catch (Exception ex) {
            Log.error(ex.getMessage());
            throw new BusinessException(BusinessCode.request_error);
        }
    }

    public List<AttachmentActionResponse> getListAttachByDocumentId(Long cid, String uid, Long id) {
        return attachmentShareV2Api.getByRefId(cid, uid, "dispatch-service", "document", id.toString());
//        RestTemplate restTemplate = new RestTemplate();
//
//        final HttpHeaders headers = new HttpHeaders();
//        headers.set("cid", String.valueOf(cid));
//        headers.set("key", storageServiceKey);
//        headers.set("uid", uid);
//
//        Map<String, Object> map = new HashMap<>();
//
//
//        HttpEntity requestHttp = new HttpEntity<>(map, headers);
//
//        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(storageServiceURL + "/v2/attachment/dispatch-service/document/" + id);
//        var responseType = new ParameterizedTypeReference<BaseResponse<Map<String, Object>>>() {
//        };
//
//        Map<String, Object> result = null;
//
//        var response = restTemplate.exchange(builder.buildAndExpand().toUri(), HttpMethod.GET, requestHttp, responseType);
//        var body = response.getBody();
//        result = body.getData();
//
//        return result;
    }

    public AttachmentActionResponse getDetailAttachByAttachmentId(Long cid, String uid, Long attachmentId) {
        return attachmentShareV2Api.getByAttachmentId(cid, uid, attachmentId);
//        RestTemplate restTemplate = new RestTemplate();
//
//        final HttpHeaders headers = new HttpHeaders();
//        headers.set("cid", String.valueOf(cid));
//        headers.set("key", storageServiceKey);
//        headers.set("uid", uid);
//
//        Map<String, Object> map = new HashMap<>();
//
//
//        HttpEntity requestHttp = new HttpEntity<>(map, headers);
//
//        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(storageServiceURL + "/v2/attachment/dispatch-service/document/" + id);
//        var responseType = new ParameterizedTypeReference<BaseResponse<Map<String, Object>>>() {
//        };
//
//        Map<String, Object> result = null;
//
//        var response = restTemplate.exchange(builder.buildAndExpand().toUri(), HttpMethod.GET, requestHttp, responseType);
//        var body = response.getBody();
//        result = body.getData();
//
//        return result;
    }

    public void updateAttachmentById(Long cid, String uid, Long id, String titleName,
                                     String refId, String application, String refType) {
        RestTemplate restTemplate = new RestTemplate();

        final HttpHeaders headers = new HttpHeaders();
        headers.set("cid", String.valueOf(cid));
        headers.set("key", DispatchServiceKey);
        headers.set("uid", uid);
        headers.set("content-type", "multipart/form-data");

        JsonObject jsonObject = new JsonObject();
        jsonObject.put("application", application);
        jsonObject.put("refType", refType);
        jsonObject.put("refId", refId);
        jsonObject.put("name", titleName);

        restTemplate.getMessageConverters().add(new FormHttpMessageConverter());

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("attachment",  jsonObject.toString());

        HttpEntity requestHttp = new HttpEntity<>(body, headers);

        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(storageServiceURL + "/v2/attachment/upload/" + id);
        var responseType = new ParameterizedTypeReference<BaseResponse<Map<String, Object>>>() {
        };

        restTemplate.exchange(builder.buildAndExpand().toUri(), HttpMethod.PUT, requestHttp, responseType);
    }
}

