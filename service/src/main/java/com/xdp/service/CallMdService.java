package com.xdp.service;

import com.xdp.dto.*;
import com.xdp.dto.dto_mapping_api.OriginDto;
import com.xdp.dto.dto_mapping_api.PlaceOfOriginDto;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.tenant.TenantManager;
import com.xdp.lib.utils.HttpUtils;
import io.vertx.core.json.JsonObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Optional;


@Service
public class CallMdService {

    @Value("${nspace.service.bsrSyncData.headers:{\"key\":\"test\",\"cid\":0,\"uid\":\"system\"}}")
    public String headers;

    @Value("${nspace.service.bsrSyncData.URL:http://api.gateway.svc.cluster.local:8082/nspace/bsr}")
    public String uri;

    @Value("${nspace.service.bsrMasterData.URL}")
    public String uriMd;

    @Value("${nspace.service.tenantVendor:ebiding-public-tenant}")
    public String tenantVendor;

    public TenantManager tm;
    public SystemConfigService systemConfigService;

    public CallMdService(TenantManager tm, SystemConfigService systemConfigService) {
        this.tm = tm;
        this.systemConfigService = systemConfigService;
    }

    public Page<ItemGroupDto> filterItemGroup(Long companyId, String uid, String search, Integer status, Pageable pageable) {
        switchTenant(tenantVendor);
        Long cid = systemConfigService.getSystemConfig(companyId,uid);

        String url = "/item-group/filter";
        RestTemplate restTemplate = new RestTemplate();
        JsonObject headers = new JsonObject(this.headers);
        headers.put("cid", cid);


        HttpHeaders httpHeaders = HttpUtils.of(headers);
        HttpEntity<ResponseEntity> request = new HttpEntity<>(httpHeaders);
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(this.uriMd + url);

        if (search != null && !search.isEmpty()) {
            uriBuilder.queryParam("search", search);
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
        ParameterizedTypeReference<BaseResponse<List<ItemGroupDto>>> responseType = new ParameterizedTypeReference<BaseResponse<List<ItemGroupDto>>>() {};

        try {
            ResponseEntity<BaseResponse<List<ItemGroupDto>>> response = restTemplate.exchange(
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

    public Page<BusinessSectorDto> filterBusinessSector(Long companyId, String uid, String search, Integer status, Pageable pageable) {
        switchTenant(tenantVendor);
        Long cid = systemConfigService.getSystemConfig(companyId,uid);

        String url = "/business-sector/filter";
        RestTemplate restTemplate = new RestTemplate();
        JsonObject headers = new JsonObject(this.headers);
        headers.put("cid", cid);


        HttpHeaders httpHeaders = HttpUtils.of(headers);
        HttpEntity<ResponseEntity> request = new HttpEntity<>(httpHeaders);
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(this.uriMd + url);

        if (search != null && !search.isEmpty()) {
            uriBuilder.queryParam("search", search);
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
        ParameterizedTypeReference<BaseResponse<List<BusinessSectorDto>>> responseType = new ParameterizedTypeReference<BaseResponse<List<BusinessSectorDto>>>() {};

        try {
            ResponseEntity<BaseResponse<List<BusinessSectorDto>>> response = restTemplate.exchange(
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

    public void switchTenant(String tenant) {
        for (Object t : tm.getTenantList()) {
            if (t.toString().equals(tenantVendor)) {
                tm.getCurrentTenant().set(tenantVendor);
                break;
            }
        }
    }

    public List<ItemDto> getAllItem(Long companyId) {
        String url = "/item/all";
        RestTemplate restTemplate = new RestTemplate();

        // Thiết lập headers
        JsonObject headers = new JsonObject(this.headers);
        headers.put("cid", companyId);
        HttpHeaders httpHeaders = HttpUtils.of(headers);

        // Thêm tham số status=1 vào URL
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(this.uriMd + url)
                .queryParam("status", 1);

        String uriFinal = uriBuilder.toUriString();

        // Định nghĩa kiểu dữ liệu trả về
        ParameterizedTypeReference<BaseResponse<List<ItemDto>>> responseType =
                new ParameterizedTypeReference<BaseResponse<List<ItemDto>>>() {};

        try {
            ResponseEntity<BaseResponse<List<ItemDto>>> response = restTemplate.exchange(
                    uriFinal, HttpMethod.GET, new HttpEntity<>(httpHeaders), responseType
            );

            if (response != null && response.getBody() != null &&
                    ("200".equals(response.getBody().getCode()) || "0".equals(response.getBody().getCode()))) {
                return response.getBody().getData();  // Trả về danh sách ItemDto
            }

            throw new RuntimeException("Failed to retrieve items");
        } catch (Exception e) {
            throw new RuntimeException("Error retrieving items: " + e.getMessage(), e);
        }
    }

    /**
     * Lấy danh sách xuất xứ
     * */
    public List<OriginDto> getAllOrigin(Long companyId) {
        String url = "/origin/list-all";
        RestTemplate restTemplate = new RestTemplate();

        // Thiết lập headers
        JsonObject headers = new JsonObject(this.headers);
        headers.put("cid", companyId);
        HttpHeaders httpHeaders = HttpUtils.of(headers);

        // Thêm tham số status=1 vào URL
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(this.uriMd + url)
                .queryParam("status", 1);

        String uriFinal = uriBuilder.toUriString();

        // Định nghĩa kiểu dữ liệu trả về
        ParameterizedTypeReference<BaseResponse<List<OriginDto>>> responseType =
                new ParameterizedTypeReference<BaseResponse<List<OriginDto>>>() {};

        try {
            ResponseEntity<BaseResponse<List<OriginDto>>> response = restTemplate.exchange(
                    uriFinal, HttpMethod.GET, new HttpEntity<>(httpHeaders), responseType
            );

            if (response != null && response.getBody() != null &&
                    ("200".equals(response.getBody().getCode()) || "0".equals(response.getBody().getCode()))) {
                return response.getBody().getData();  // Trả về danh sách ItemDto
            }

            throw new RuntimeException("Failed to retrieve items");
        } catch (Exception e) {
            throw new RuntimeException("Error retrieving items: " + e.getMessage(), e);
        }
    }
    /**
     * Lấy danh sách thương hiệu
     * */
    public List<PlaceOfOriginDto> getAllPlaceOfOrigin(Long companyId) {
        String url = "/place-of-origin/list-all";
        RestTemplate restTemplate = new RestTemplate();

        // Thiết lập headers
        JsonObject headers = new JsonObject(this.headers);
        headers.put("cid", companyId);
        HttpHeaders httpHeaders = HttpUtils.of(headers);

        // Thêm tham số status=1 vào URL
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(this.uriMd + url);

        String uriFinal = uriBuilder.toUriString();

        // Định nghĩa kiểu dữ liệu trả về
        ParameterizedTypeReference<BaseResponse<List<PlaceOfOriginDto>>> responseType =
                new ParameterizedTypeReference<BaseResponse<List<PlaceOfOriginDto>>>() {};

        try {
            ResponseEntity<BaseResponse<List<PlaceOfOriginDto>>> response = restTemplate.exchange(
                    uriFinal, HttpMethod.GET, new HttpEntity<>(httpHeaders), responseType
            );

            if (response != null && response.getBody() != null &&
                    ("200".equals(response.getBody().getCode()) || "0".equals(response.getBody().getCode()))) {
                return response.getBody().getData();  // Trả về danh sách ItemDto
            }

            throw new RuntimeException("Failed to retrieve items");
        } catch (Exception e) {
            throw new RuntimeException("Error retrieving items: " + e.getMessage(), e);
        }
    }

    public List<VendorDto> getAllVendor(Long companyId) {
        String url = "/vendor/all";
        RestTemplate restTemplate = new RestTemplate();

        // Thiết lập headers
        JsonObject headers = new JsonObject(this.headers);
        headers.put("cid", companyId);
        HttpHeaders httpHeaders = HttpUtils.of(headers);

        // Thêm tham số status=1 vào URL
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(this.uriMd + url)
                .queryParam("status", Integer.valueOf(-1));

        String uriFinal = uriBuilder.toUriString();

        // Định nghĩa kiểu dữ liệu trả về
        ParameterizedTypeReference<BaseResponse<List<VendorDto>>> responseType =
                new ParameterizedTypeReference<BaseResponse<List<VendorDto>>>() {};

        try {
            ResponseEntity<BaseResponse<List<VendorDto>>> response = restTemplate.exchange(
                    uriFinal, HttpMethod.GET, new HttpEntity<>(httpHeaders), responseType
            );

            if (response != null && response.getBody() != null &&
                    ("200".equals(response.getBody().getCode()) || "0".equals(response.getBody().getCode()))) {
                return response.getBody().getData();  // Trả về danh sách ItemDto
            }

            throw new RuntimeException("Failed to retrieve items");
        } catch (Exception e) {
            throw new RuntimeException("Error retrieving items: " + e.getMessage(), e);
        }
    }

    public List<UnitDto> getAllUnit(Long companyId) {
        String url = "/unit/get-all";
        RestTemplate restTemplate = new RestTemplate();

        // Thiết lập headers
        JsonObject headers = new JsonObject(this.headers);
        headers.put("cid", companyId);
        HttpHeaders httpHeaders = HttpUtils.of(headers);

        // Thêm tham số status=1 vào URL
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(this.uriMd + url)
                .queryParam("status", 1);

        String uriFinal = uriBuilder.toUriString();

        // Định nghĩa kiểu dữ liệu trả về
        ParameterizedTypeReference<BaseResponse<List<UnitDto>>> responseType =
                new ParameterizedTypeReference<BaseResponse<List<UnitDto>>>() {};

        try {
            ResponseEntity<BaseResponse<List<UnitDto>>> response = restTemplate.exchange(
                    uriFinal, HttpMethod.GET, new HttpEntity<>(httpHeaders), responseType
            );

            if (response != null && response.getBody() != null &&
                    ("200".equals(response.getBody().getCode()) || "0".equals(response.getBody().getCode()))) {
                return response.getBody().getData();  // Trả về danh sách ItemDto
            }

            throw new RuntimeException("Failed to retrieve items");
        } catch (Exception e) {
            throw new RuntimeException("Error retrieving items: " + e.getMessage(), e);
        }
    }

    public List<CurrencyDto> getAllCurrency(Long companyId) {
        String url = "/currency/all";
        RestTemplate restTemplate = new RestTemplate();

        // Thiết lập headers
        JsonObject headers = new JsonObject(this.headers);
        headers.put("cid", companyId);
        HttpHeaders httpHeaders = HttpUtils.of(headers);

        // Thêm tham số status=1 vào URL
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(this.uriMd + url)
                .queryParam("status", 1);

        String uriFinal = uriBuilder.toUriString();

        // Định nghĩa kiểu dữ liệu trả về
        ParameterizedTypeReference<BaseResponse<List<CurrencyDto>>> responseType =
                new ParameterizedTypeReference<BaseResponse<List<CurrencyDto>>>() {};

        try {
            ResponseEntity<BaseResponse<List<CurrencyDto>>> response = restTemplate.exchange(
                    uriFinal, HttpMethod.GET, new HttpEntity<>(httpHeaders), responseType
            );

            if (response != null && response.getBody() != null &&
                    ("200".equals(response.getBody().getCode()) || "0".equals(response.getBody().getCode()))) {
                return response.getBody().getData();  // Trả về danh sách ItemDto
            }

            throw new RuntimeException("Failed to retrieve items");
        } catch (Exception e) {
            throw new RuntimeException("Error retrieving items: " + e.getMessage(), e);
        }
    }

    public List<BusinessSectorDto> getAllBusinessSector(Long cid, String uid) {
        String url = "/business-sector/all";
        RestTemplate restTemplate = new RestTemplate();

        // Thiết lập headers
        JsonObject headers = new JsonObject(this.headers);
        headers.put("cid", cid);
        HttpHeaders httpHeaders = HttpUtils.of(headers);

        // Thêm tham số status=1 vào URL
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(this.uriMd + url)
                .queryParam("status", 1);

        String uriFinal = uriBuilder.toUriString();

        // Định nghĩa kiểu dữ liệu trả về
        ParameterizedTypeReference<BaseResponse<List<BusinessSectorDto>>> responseType =
                new ParameterizedTypeReference<BaseResponse<List<BusinessSectorDto>>>() {};

        try {
            ResponseEntity<BaseResponse<List<BusinessSectorDto>>> response = restTemplate.exchange(
                    uriFinal, HttpMethod.GET, new HttpEntity<>(httpHeaders), responseType
            );

            if (response != null && response.getBody() != null &&
                    ("200".equals(response.getBody().getCode()) || "0".equals(response.getBody().getCode()))) {
                return response.getBody().getData();  // Trả về danh sách
            }

            throw new RuntimeException("Failed to retrieve items");
        } catch (Exception e) {
            throw new RuntimeException("Error retrieving items: " + e.getMessage(), e);
        }
    }

    public List<VendorRatingDto> getAllVendorRating(Long cid, String uid) {
        String url = "/vendor-rating/all";
        RestTemplate restTemplate = new RestTemplate();

        // Thiết lập headers
        JsonObject headers = new JsonObject(this.headers);
        headers.put("cid", cid);
        HttpHeaders httpHeaders = HttpUtils.of(headers);

        // Thêm tham số status=1 vào URL
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(this.uriMd + url)
                .queryParam("status", 1);

        String uriFinal = uriBuilder.toUriString();

        // Định nghĩa kiểu dữ liệu trả về
        ParameterizedTypeReference<BaseResponse<List<VendorRatingDto>>> responseType =
                new ParameterizedTypeReference<BaseResponse<List<VendorRatingDto>>>() {};

        try {
            ResponseEntity<BaseResponse<List<VendorRatingDto>>> response = restTemplate.exchange(
                    uriFinal, HttpMethod.GET, new HttpEntity<>(httpHeaders), responseType
            );

            if (response != null && response.getBody() != null &&
                    ("200".equals(response.getBody().getCode()) || "0".equals(response.getBody().getCode()))) {
                return response.getBody().getData();  // Trả về danh sách
            }

            throw new RuntimeException("Failed to retrieve items");
        } catch (Exception e) {
            throw new RuntimeException("Error retrieving items: " + e.getMessage(), e);
        }
    }

    public Page<VendorDto> filterVendors(Long companyId, String userId, String query, Integer status,
                                         Boolean isBlacklisted, String supplierType, String businessArea,
                                         Boolean isInternal, Pageable pageable) {
        String url = "/vendor/filter";
        RestTemplate restTemplate = new RestTemplate();

        // Thiết lập headers
        JsonObject headers = new JsonObject(this.headers);
        headers.put("cid", companyId);
        headers.put("uid", userId);
        HttpHeaders httpHeaders = HttpUtils.of(headers);

        // Xây dựng URL với các tham số
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(this.uriMd + url)
                .queryParamIfPresent("query", Optional.ofNullable(query))
                .queryParamIfPresent("status", Optional.ofNullable(status))
                .queryParamIfPresent("isBlacklisted", Optional.ofNullable(isBlacklisted))
                .queryParamIfPresent("supplierType", Optional.ofNullable(supplierType))
                .queryParamIfPresent("businessArea", Optional.ofNullable(businessArea))
                .queryParamIfPresent("isInternal", Optional.ofNullable(isInternal))
                .queryParam("page", pageable.getPageNumber())
                .queryParam("size", pageable.getPageSize())
                .queryParam("sort", pageable.getSort().toString());

        String uriFinal = uriBuilder.toUriString();

        // Định nghĩa kiểu dữ liệu trả về
        ParameterizedTypeReference<BaseResponse<Page<VendorDto>>> responseType =
                new ParameterizedTypeReference<BaseResponse<Page<VendorDto>>>() {};

        try {
            ResponseEntity<BaseResponse<Page<VendorDto>>> response = restTemplate.exchange(
                    uriFinal, HttpMethod.GET, new HttpEntity<>(httpHeaders), responseType
            );

            if (response != null && response.getBody() != null &&
                    ("200".equals(response.getBody().getCode()) || "0".equals(response.getBody().getCode()))) {
                return response.getBody().getData();
            }

            throw new RuntimeException("Failed to retrieve vendors");
        } catch (Exception e) {
            throw new RuntimeException("Error retrieving vendors: " + e.getMessage(), e);
        }
    }

}
