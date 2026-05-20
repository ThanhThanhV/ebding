package com.xdp.service;

import com.xdp.dto.fm.request.IntegratedTransactionRequest;
import com.xdp.dto.fm.response.BudgetTransactionResponse;
import com.xdp.dto.fm.response.IntegratedTransactionResponse;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.utils.XCommonUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Collections;
import java.util.Locale;

@RequiredArgsConstructor
@Service
public class FmService {

    static final Logger LOGGER = LoggerFactory.getLogger(FmService.class);

    @Value("${nspace.service.fm-service.URL:nothing}")
    public String fmServiceURL;

    @Value("${nspace.service.fm-service.key:nothing}")
    public String fmServiceKey;

    private final static String SOURCE = "ebidding-service-v2";

    private HttpHeaders createHeader(Long cid, String uid) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.set("cid", String.valueOf(cid));
        httpHeaders.set("uid", ObjectUtils.isEmpty(uid) ? "system" : uid);
        httpHeaders.set("key", fmServiceKey);

        Locale currentLocale = LocaleContextHolder.getLocale();
        httpHeaders.setAcceptLanguageAsLocales(Collections.singletonList(currentLocale));

        return httpHeaders;
    }

    public <T> T fetchDataFromAPI(
            Long cid,
            String uid,
            String URI,
            HttpMethod method,
            Object payload,
            ParameterizedTypeReference<BaseResponse<T>> responseType
    ) {
        try {
            HttpHeaders headers = createHeader(cid, uid);
            HttpEntity<?> request = (ObjectUtils.isNotEmpty(payload))
                    ? new HttpEntity<>(payload, headers)
                    : new HttpEntity<>(headers);

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<BaseResponse<T>> response = restTemplate.exchange(URI, method, request, responseType);

            if (ObjectUtils.isEmpty(response.getBody()) || ObjectUtils.isEmpty(response.getBody().getData())) {
                return null;
            }

            return response.getBody().getData();
        } catch (Exception e) {
            LOGGER.error("---> FM-Service ---> Call API: [{}], Message Error: [{}]", URI, e.getMessage());
            throw new RuntimeException(XCommonUtils.getErrorMessage(e.getMessage()), e);
        }
    }

    public IntegratedTransactionResponse create(Long cid, String uid, IntegratedTransactionRequest request) {
        String URI = UriComponentsBuilder
                .fromUriString(this.fmServiceURL)
                .pathSegment("integrated-transaction", "create")
                .toUriString();

        return fetchDataFromAPI(cid, uid, URI, HttpMethod.POST, request,
                new ParameterizedTypeReference<>() {
                });
    }

    public IntegratedTransactionResponse getById(Long cid, String uid, Long id) {
        String URI = UriComponentsBuilder
                .fromUriString(this.fmServiceURL)
                .pathSegment("integrated-transaction", "get-by-id", String.valueOf(id))
                .toUriString();

        return fetchDataFromAPI(cid, uid, URI, HttpMethod.GET, null,
                new ParameterizedTypeReference<>() {
                });
    }

    // Thêm phương thức getBy với source và documentCode
    public IntegratedTransactionResponse getBy(Long cid, String uid, String source, String documentCode) {
        String URI = UriComponentsBuilder
                .fromUriString(this.fmServiceURL)
                .pathSegment("integrated-transaction", "get-by", source, documentCode)
                .toUriString();

        return fetchDataFromAPI(cid, uid, URI, HttpMethod.GET, null,
                new ParameterizedTypeReference<>() {
                });
    }

    public IntegratedTransactionResponse update(Long cid, String uid, Long id, IntegratedTransactionRequest request) {
        String URI = UriComponentsBuilder
                .fromUriString(this.fmServiceURL)
                .pathSegment("integrated-transaction", "update", String.valueOf(id))
                .toUriString();

        return fetchDataFromAPI(cid, uid, URI, HttpMethod.PUT, request,
                new ParameterizedTypeReference<>() {
                });
    }

    // Thêm phương thức updateBy với source và documentCode
    public IntegratedTransactionResponse updateBy(Long cid, String uid, IntegratedTransactionRequest request) {
        String URI = UriComponentsBuilder
                .fromUriString(this.fmServiceURL)
                .pathSegment("integrated-transaction", "update-by")
                .toUriString();

        return fetchDataFromAPI(cid, uid, URI, HttpMethod.PUT, request,
                new ParameterizedTypeReference<>() {
                });
    }

    public IntegratedTransactionResponse changeStatus(Long cid, String uid, Long id, Integer status) {
        String URI = UriComponentsBuilder
                .fromUriString(this.fmServiceURL)
                .pathSegment("integrated-transaction", "change-status", String.valueOf(id), status.toString())
                .toUriString();

        return fetchDataFromAPI(cid, uid, URI, HttpMethod.PUT, null,
                new ParameterizedTypeReference<>() {
                });
    }

    // Thêm phương thức changeStatusBy với source và documentCode
    public IntegratedTransactionResponse changeStatusBy(Long cid, String uid, String source, String documentCode, Integer status) {
        String URI = UriComponentsBuilder
                .fromUriString(this.fmServiceURL)
                .pathSegment("integrated-transaction", "change-status-by", source, documentCode, status.toString())
                .toUriString();

        return fetchDataFromAPI(cid, uid, URI, HttpMethod.PUT, null,
                new ParameterizedTypeReference<>() {
                });
    }

    public IntegratedTransactionResponse cancel(Long cid, String uid, Long id) {
        String URI = UriComponentsBuilder
                .fromUriString(this.fmServiceURL)
                .pathSegment("integrated-transaction", "cancel", String.valueOf(id))
                .toUriString();

        return fetchDataFromAPI(cid, uid, URI, HttpMethod.PUT, null,
                new ParameterizedTypeReference<>() {
                });
    }

    // Thêm phương thức cancelBy với source và documentCode
    public IntegratedTransactionResponse cancelBy(Long cid, String uid, String source, String documentCode) {
        String URI = UriComponentsBuilder
                .fromUriString(this.fmServiceURL)
                .pathSegment("integrated-transaction", "cancel-by", source, documentCode)
                .toUriString();

        return fetchDataFromAPI(cid, uid, URI, HttpMethod.PUT, null,
                new ParameterizedTypeReference<>() {
                });
    }

    public BudgetTransactionResponse checkData(Long cid, String uid, IntegratedTransactionRequest request) {
        String URI = UriComponentsBuilder
                .fromUriString(this.fmServiceURL)
                .pathSegment("integrated-transaction", "check-data")
                .toUriString();

        return fetchDataFromAPI(cid, uid, URI, HttpMethod.POST, request,
                new ParameterizedTypeReference<>() {
                });
    }

    public BudgetTransactionResponse processSave(Long cid, String uid, IntegratedTransactionRequest request) {
        String URI = UriComponentsBuilder
                .fromUriString(this.fmServiceURL)
                .pathSegment("integrated-transaction", "process-save")
                .toUriString();

        return fetchDataFromAPI(cid, uid, URI, HttpMethod.PUT, request,
                new ParameterizedTypeReference<>() {
                });
    }
}
