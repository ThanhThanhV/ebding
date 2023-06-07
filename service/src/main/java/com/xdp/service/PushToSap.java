package com.xdp.service;

import com.xdp.command.PoReceiveCommand;
import com.xdp.dto.DepartmentDto;
import com.xdp.ebidding.exception.EBiddingException;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.HttpUtils;
import io.vertx.core.json.JsonObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Service
public class PushToSap {

    @Value("${nspace.service.bsrSyncData.headers:{\"key\":\"test\",\"cid\":0,\"uid\":\"system\"}}")
    public String headers;

    @Value("${nspace.service.bsrSyncData.URL:http://api.gateway.svc.cluster.local:8082/nspace/bsr}")
    public String uri;

    @Value("${nspace.service.bsrMasterData.URL:http://api.gateway.svc.cluster.local:8082/nspace/bsr}")
    public String uriMd;

    private SingleContractService singleContractService;

    public PushToSap(SingleContractService singleContractService) {
        this.singleContractService = singleContractService;
    }


    public void pushData(Long cid, String uid, String locale, JsonObject payload, String url, String poCode) {
        String fullUrl = this.uri + url;
        this.pushDataRaw(cid, uid, locale, payload, fullUrl, poCode);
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

    public void pushDataRaw(Long cid, String uid, String locale, Object payload, String url, String poCode) {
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
            BaseResponse<Object> response = (BaseResponse<Object>) res.getBody();
            Map<String, Object> data = (Map<String, Object>) response.getData();
            List<Map<String, Object>> list = (List<Map<String, Object>>) data.get("content");
            Integer statuscode = (Integer) list.get(0).get("statuscode");
            String poNumber = "";
            if (statuscode == 1) {

                List<Map<String, Object>> listData = (List) list.get(0).get("data");
                if (listData.size() > 1) {
                    poNumber = String.valueOf(listData.get(0).get("ponumber"));
                }
            }

            PoReceiveCommand body = PoReceiveCommand.builder().poCode(poCode).poNumber(poNumber).build();

            if (statuscode == 1) {
                body.setStatus("SYNCED");
                singleContractService.recievePONumber(cid, uid, body);
            } else if (statuscode == 2) {
                body.setStatus("NOT_SYNC");
                singleContractService.recievePONumber(cid, uid, body);
            }

            if (!(res.getStatusCode() == HttpStatus.OK)) {
                throw new BusinessException(response.getCode(), "request error");

            }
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
