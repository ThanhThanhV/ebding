package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.xdp.dto.*;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.HttpUtils;
import com.xdp.utils.constant.BusinessCode;
import io.vertx.core.json.JsonObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@Service
public class PushToSap {

    @Value("${nspace.service.bsrSyncData.headers:{\"key\":\"test\",\"cid\":0,\"uid\":\"system\"}}")
    public String headers;

    @Value("${nspace.service.bsrSyncData.URL:http://api.gateway.svc.cluster.local:8082/nspace/bsr}")
    public String uri;

    @Value("${nspace.service.bsrMasterData.URL}")
    public String uriMd;

//    @Value("${nspace.service.bpc.URL}")
//    public String uriBpc;


    public ResponseEntity pushData(Long cid, String uid, String locale, JsonObject payload, String url) {
        String fullUrl = this.uri + url;
        return this.pushDataRaw(cid, uid, locale, payload, fullUrl);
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

    public ResponseEntity pushDataRaw(Long cid, String uid, String locale, Object payload, String url) {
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
            //throw new RuntimeException("template not found");
            return new ArrayList<>();
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public EmployeeDto getEmployee(String uid, long cid, String url) {
        RestTemplate restTemplate = new RestTemplate();
        JsonObject headers = new JsonObject(this.headers);
        headers.put("cid", cid);
        headers.put("uid", uid);

        HttpHeaders httpHeaders = HttpUtils.of(headers);
        HttpEntity<ResponseEntity> request = new HttpEntity<>(httpHeaders);
        String uri = this.uriMd + url;

        ParameterizedTypeReference<BaseResponse<EmployeeDto>> responseType = new ParameterizedTypeReference<BaseResponse<EmployeeDto>>() {
        };

        try {
            ResponseEntity res = restTemplate.exchange(new URI(uri), HttpMethod.GET, request, responseType);
            BaseResponse<EmployeeDto> response = (BaseResponse<EmployeeDto>) res.getBody();
            if (response != null && (response.getCode().equals("200") || response.getCode().equals("0"))) {
                return response.getData();
            }
            throw new RuntimeException("template not found");
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public CurrencyDto getCurrency(String uid, long cid, String code, String url) {
        RestTemplate restTemplate = new RestTemplate();
        JsonObject headers = new JsonObject(this.headers);
        headers.put("cid", cid);
        headers.put("uid", uid);

        HttpHeaders httpHeaders = HttpUtils.of(headers);
        HttpEntity<ResponseEntity> request = new HttpEntity<>(httpHeaders);
//        String uri = this.uriMd + url + "/" + code;

        ParameterizedTypeReference<BaseResponse<CurrencyDto>> responseType = new ParameterizedTypeReference<BaseResponse<CurrencyDto>>() {
        };

        try {
            ResponseEntity res = restTemplate.exchange(new URI(uri), HttpMethod.GET, request, responseType);
            BaseResponse<CurrencyDto> response = (BaseResponse<CurrencyDto>) res.getBody();
            if (!response.getCode().equals("400")) {
                return response.getData();
            }
            throw new RuntimeException("template not found");
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public List<EmployeeDto> getListEmployee(String uid, long cid, List<String> code) {
        String url = "/employee/filter";
        RestTemplate restTemplate = new RestTemplate();
        JsonObject headers = new JsonObject(this.headers);
        headers.put("cid", cid);
        headers.put("uid", uid);

        HttpHeaders httpHeaders = HttpUtils.of(headers);
        HttpEntity<ResponseEntity> request = new HttpEntity<>(httpHeaders);
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(this.uriMd + url);
        String uri = this.uriMd + url;
        if (code != null && !code.isEmpty()) {
            for (String c : code) {
                uriBuilder.queryParam("codes", c);
            }
        }
        String uriFinal = uriBuilder.toUriString();
        ParameterizedTypeReference<BaseResponse<List<EmployeeDto>>> responseType = new ParameterizedTypeReference<>() {};

        try {
            ResponseEntity<BaseResponse<List<EmployeeDto>>> response = restTemplate.exchange(
                    uriFinal, HttpMethod.GET, request, responseType
            );
            if (response != null && (response.getBody().getCode().equals("200") || response.getBody().getCode().equals("0"))) {
                return response.getBody().getData();
            }
            throw new RuntimeException("template not found");
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public Page<CurrencyDto> filterCurrency(Long companyId, String userId, String query, Integer status, Pageable pageable) {
        String url = "/currency/filter";
        RestTemplate restTemplate = new RestTemplate();
        JsonObject headers = new JsonObject(this.headers);
        headers.put("cid", companyId);
        headers.put("uid", userId);

        HttpHeaders httpHeaders = HttpUtils.of(headers);
        HttpEntity<ResponseEntity> request = new HttpEntity<>(httpHeaders);
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(this.uriMd + url);

        if (query != null && !query.isEmpty()) {
            uriBuilder.queryParam("query", query);
        }
        if (status != null) {
            uriBuilder.queryParam("status", status);
        }

        if (pageable != null) {
            uriBuilder.queryParam("page", pageable.getPageNumber())  // Trang (0-based index)
                    .queryParam("size", pageable.getPageSize());    // Kích thước trang
            if (pageable.getSort() != null && pageable.getSort().isSorted()) {
                String sort = pageable.getSort().toString().replace(":", ","); // Chuyển đổi để phù hợp với tham số sort trong query
                uriBuilder.queryParam("sort", sort);  // Thứ tự sắp xếp
            }
        }

        String uriFinal = uriBuilder.toUriString();

        // Sử dụng ParameterizedTypeReference để ánh xạ Page<CurrencyDto>
        ParameterizedTypeReference<BaseResponse<List<CurrencyDto>>> responseType = new ParameterizedTypeReference<BaseResponse<List<CurrencyDto>>>() {};

        try {
            ResponseEntity<BaseResponse<List<CurrencyDto>>> response = restTemplate.exchange(
                    uriFinal, HttpMethod.GET, request, responseType
            );

            if (response != null && (response.getBody().getCode().equals("200") || response.getBody().getCode().equals("0"))) {
                return new PageImpl(response.getBody().getData(), pageable, 1);  // Trả về Page<CurrencyDto>
            }
            throw new RuntimeException("template not found");
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public void createVendor(Long companyId, String userId, VendorDto dto) {
        String url = "/vendor/create-after-process";
        RestTemplate restTemplate = new RestTemplate();

        // Tạo headers với thông tin cần thiết
        JsonObject headers = new JsonObject(this.headers);
        headers.put("cid", companyId);
        headers.put("uid", userId);

        // Tạo request body chứa VendorDto
        HttpHeaders httpHeaders = HttpUtils.of(headers);
        HttpEntity<VendorDto> request = new HttpEntity<>(dto, httpHeaders);
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(this.uriMd + url);
        // Xây dựng URI
        String uriFinal = uriBuilder.toUriString();

        try {
            ResponseEntity<BaseResponse<Object>> response = restTemplate.exchange(
                    uriFinal, HttpMethod.POST, request,
                    new ParameterizedTypeReference<BaseResponse<Object>>() {}
            );

            if (response.getBody() != null && ("200".equals(response.getBody().getCode()) || "0".equals(response.getBody().getCode()))) {
                System.out.println("Vendor created successfully");
            } else {
                throw new RuntimeException("Vendor creation failed");
            }
        } catch (Exception e) {
            throw new RuntimeException("Error creating vendor: " + e.getMessage());
        }
    }

    public Boolean checkVendorExist(Long companyId, String userId, String taxCode) {
        String url = "/vendor/check-exist";
        RestTemplate restTemplate = new RestTemplate();

        // Tạo headers với thông tin cần thiết
        JsonObject headers = new JsonObject(this.headers);
        headers.put("cid", companyId);
        headers.put("uid", userId);


        // Tạo request body chứa VendorDto
        HttpHeaders httpHeaders = HttpUtils.of(headers);
        HttpEntity<VendorDto> request = new HttpEntity<>(httpHeaders);
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(this.uriMd + url);
        if (taxCode != null) {
            uriBuilder.queryParam("taxCode", taxCode);
        }

        // Xây dựng URI
        String uriFinal = uriBuilder.toUriString();

        try {
            ResponseEntity<BaseResponse<Object>> response = restTemplate.exchange(
                    uriFinal, HttpMethod.GET, request,
                    new ParameterizedTypeReference<BaseResponse<Object>>() {}
            );

            if (response.getBody() != null && ("200".equals(response.getBody().getCode()) || "0".equals(response.getBody().getCode()))) {
                if(response.getBody().getMessage().equalsIgnoreCase("exist")){
                    return false;
                }else{
                    return true;
                }
            } else {
                throw new RuntimeException("failed");
            }
        } catch (Exception e) {
            throw new RuntimeException("Error: " + e.getMessage());
        }
    }


}
