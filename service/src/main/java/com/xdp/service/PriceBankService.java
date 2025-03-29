package com.xdp.service;

import camundajar.impl.scala.Int;
import com.aspose.cells.*;
import com.xdp.dto.*;
import com.xdp.import_excel.ImportExcelPriceBank;
import com.xdp.import_excel.ValidateImportExcel;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.HttpUtils;
import com.xdp.model.BiddingPackage;
import com.xdp.model.SingleContract;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.SingleContractRepository;
import io.vertx.core.json.JsonObject;
import org.camunda.feel.syntaxtree.In;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import com.xdp.command.PriceBankCreateCommand;
import com.xdp.command.PriceBankUpdateCommand;
import com.xdp.dto.PriceBankDto;
import com.xdp.dto.PriceBankFilterDto;
import com.xdp.extern.HttpRequestService;
import com.xdp.model.PriceBank;
import com.xdp.repository.PriceBankRepository;
import com.xdp.utils.PageableUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static com.xdp.utils.excel_helper.ImportExcelUtils.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class PriceBankService {

    private final PriceBankRepository priceBankRepository;
    private final HttpRequestService httpRequestService;
    private final BiddingPackageRepository biddingPackageRepository;
    private final SingleContractRepository singleContractRepository;

    @Value("${nspace.service.bsrMasterData.headers}")
    private String headers;

    @Value("${nspace.service.bsrMasterData.URL}")
    private String masterDataUrl;

    @Value("${nspace.service.bsrMasterData.key}")
    private String masterDataKey;
    private final CallMdService callMdService;

    /**
     * Tìm kiếm trong ngân hàng giá với các điều kiện
     */
    public Page<PriceBankDto> search(Long companyId, PriceBankFilterDto filter, Pageable pageable) {
        // If there's a search term that might be item or vendor related
        if (filter.getSearch() != null && !filter.getSearch().trim().isEmpty()) {
            try {
                // Find matching items by code or name
                List<Long> matchedItemIds = findItemIdsBySearchTerm(companyId, filter.getSearch());
                if (!matchedItemIds.isEmpty()) {
                    if (filter.getItemIds() == null) {
                        filter.setItemIds(matchedItemIds);
                    } else {
                        filter.getItemIds().addAll(matchedItemIds);
                    }
                    log.info("Found {} matching items for search term: {}", matchedItemIds.size(), filter.getSearch());
                }

                // Find matching vendors by code or name
                List<String> matchedVendorIds = findVendorIdsBySearchTerm(companyId, filter.getSearch());
                if (!matchedVendorIds.isEmpty()) {
                    if (filter.getVendorIds() == null) {
                        filter.setVendorIds(matchedVendorIds);
                    } else {
                        filter.getVendorIds().addAll(matchedVendorIds);
                    }
                    log.info("Found {} matching vendors for search term: {}", matchedVendorIds.size(), filter.getSearch());
                }
            } catch (Exception e) {
                log.error("Error while searching for items/vendors: " + e.getMessage(), e);
                // Continue with original search if entity lookup fails
            }
        }

        Pageable adjustedPageable = pageable;
        if (filter.getSortType() != null) {
            switch (filter.getSortType()) {
                case 1: // Đơn giá giảm dần
                    adjustedPageable = PageableUtil.withSort(pageable, "unitPrice,desc", "createDate,desc");
                    break;
                case 2: // Đơn giá tăng dần
                    adjustedPageable = PageableUtil.withSort(pageable, "unitPrice,asc", "createDate,desc");
                    break;
                case 3: // Mốc thời gian giảm dần
                    adjustedPageable = PageableUtil.withSort(pageable, "effectiveDate,desc", "createDate,desc");
                    break;
                case 4: // Mốc thời gian tăng dần
                    adjustedPageable = PageableUtil.withSort(pageable, "effectiveDate,asc", "createDate,desc");
                    break;
                default:
                    // Giữ nguyên pageable
                    break;
            }
        }

        // Xử lý các tham số filter
        List<Integer> priceSources = filter.getPriceSources();
        List<String> vendorIds = filter.getVendorIds();
        List<Long> itemIds = filter.getItemIds();
        List<String> currencyIds = filter.getCurrencyIds();

        if (priceSources != null && priceSources.isEmpty()) {
            priceSources = null;
        }
        if (vendorIds != null && vendorIds.isEmpty()) {
            vendorIds = null;
        }
        if (itemIds != null && itemIds.isEmpty()) {
            itemIds = null;
        }
        if (currencyIds != null && currencyIds.isEmpty()) {
            currencyIds = null;
        }

        Date fromDate = filter.getFromDate();
        Date toDate = filter.getToDate();

        Page<PriceBank> priceBanks = priceBankRepository.search(
                companyId,
                priceSources,
                vendorIds,
                itemIds,
                currencyIds,
                fromDate,
                toDate,
                adjustedPageable);

        return priceBanks.map(this::convertToDto);
    }

    /**
     * Lấy thông tin chi tiết
     */
    public PriceBankDto getById(Long companyId, Long id) {
        PriceBank priceBank = priceBankRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy thông tin giá với ID: " + id));

        if (!priceBank.getCompanyId().equals(companyId)) {
            throw new BusinessException("Không tìm thấy thông tin giá với ID: " + id);
        }

        return convertToDto(priceBank);
    }

    /**
     * Tạo mới
     */
    @Transactional
    public PriceBankDto create(Long companyId, String userId, PriceBankCreateCommand command) {
        log.info("Tạo mới ngân hàng giá với nguồn giá: {}, hàng hóa: {}", command.getPriceSource(), command.getItemId());


        // Tạo entity từ command
        PriceBank priceBank = PriceBank.builder()
                .companyId(companyId)
                .createBy(userId)
                .createDate(new Date())
                .status(1)
                .priceSource(command.getPriceSource())
                .vendorId(command.getVendorId())
                .itemId(command.getItemId())
                .unitId(command.getUnitId())
                .unitPrice(command.getUnitPrice())
                .currencyId(command.getCurrencyId())
                .taxRate(command.getTaxRate())
                .biddingPackageId(command.getBiddingPackageId())
                .contractId(command.getContractId())
                .effectiveDate(command.getEffectiveDate())
                .notes(command.getNotes())
                .isActive(command.getIsActive() != null ? command.getIsActive() : true)
                .build();

        // Lưu vào database
        PriceBank savedPriceBank = priceBankRepository.save(priceBank);
        log.info("Đã tạo mới ngân hàng giá với ID: {}", savedPriceBank.getId());

        return convertToDto(savedPriceBank);
    }

    /**
     * Cập nhật
     */
    @Transactional
    public PriceBankDto update(Long companyId, String userId, PriceBankUpdateCommand command) {
        log.info("Cập nhật ngân hàng giá với ID: {}", command.getId());


        // Kiểm tra tồn tại
        PriceBank existingPriceBank = priceBankRepository.findById(command.getId())
                .orElseThrow(() -> new BusinessException("Không tìm thấy thông tin giá với ID: " + command.getId()));

        if (!existingPriceBank.getCompanyId().equals(companyId)) {
            throw new BusinessException("Không tìm thấy thông tin giá với ID: " + command.getId());
        }

        // Cập nhật lại các thông tin
        existingPriceBank.setPriceSource(command.getPriceSource());
        existingPriceBank.setVendorId(command.getVendorId());
        existingPriceBank.setItemId(command.getItemId());
        existingPriceBank.setUnitId(command.getUnitId());
        existingPriceBank.setUnitPrice(command.getUnitPrice());
        existingPriceBank.setCurrencyId(command.getCurrencyId());
        existingPriceBank.setTaxRate(command.getTaxRate());
        existingPriceBank.setBiddingPackageId(command.getBiddingPackageId());
        existingPriceBank.setContractId(command.getContractId());
        existingPriceBank.setEffectiveDate(command.getEffectiveDate());
        existingPriceBank.setNotes(command.getNotes());
        existingPriceBank.setIsActive(command.getIsActive());
        existingPriceBank.setUpdateBy(userId);
        existingPriceBank.setModifiedDate(new Date());

        // Lưu vào database
        PriceBank savedPriceBank = priceBankRepository.save(existingPriceBank);
        log.info("Đã cập nhật ngân hàng giá với ID: {}", savedPriceBank.getId());

        return convertToDto(savedPriceBank);
    }

    /**
     * Xóa
     */
    @Transactional
    public void delete(Long companyId, Long id) {
        PriceBank priceBank = priceBankRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy thông tin giá với ID: " + id));

        if (!priceBank.getCompanyId().equals(companyId)) {
            throw new BusinessException("Không tìm thấy thông tin giá với ID: " + id);
        }

        priceBank.setStatus(0); // Soft delete
        priceBankRepository.save(priceBank);
        log.info("Đã xóa ngân hàng giá với ID: {}", id);
    }

    /**
     * Lấy lịch sử giá của một mặt hàng
     */
    public List<PriceBankDto> getPriceHistoryByItem(Long companyId, Long itemId) {
        List<PriceBank> priceBanks = priceBankRepository
                .findByItemIdAndStatusAndCompanyIdOrderByEffectiveDateDesc(itemId, 1, companyId);

        return priceBanks.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Lấy lịch sử giá của một mặt hàng từ một nhà cung cấp cụ thể
     */
    public List<PriceBankDto> getPriceHistoryByVendorAndItem(Long companyId, String vendorId, Long itemId) {
        List<PriceBank> priceBanks = priceBankRepository
                .findByVendorIdAndItemIdAndStatusAndCompanyIdOrderByEffectiveDateDesc(vendorId, itemId, 1, companyId);

        return priceBanks.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Chuyển đổi từ Entity sang DTO
     */
    private PriceBankDto convertToDto(PriceBank priceBank) {
        if (priceBank == null) {
            return null;
        }

        PriceBankDto dto = new PriceBankDto();
        dto.setId(priceBank.getId());
        dto.setCompanyId(priceBank.getCompanyId());
        dto.setStatus(priceBank.getStatus());
        dto.setCreateBy(priceBank.getCreateBy());
        dto.setCreateDate(priceBank.getCreateDate());
        dto.setUpdateBy(priceBank.getUpdateBy());
        dto.setModifiedDate(priceBank.getModifiedDate());
        dto.setVersion(priceBank.getVersion());

        dto.setPriceSource(priceBank.getPriceSource());
        dto.setVendorId(priceBank.getVendorId());
        dto.setItemId(priceBank.getItemId());
        dto.setUnitId(priceBank.getUnitId());
        dto.setUnitPrice(priceBank.getUnitPrice());
        dto.setCurrencyId(priceBank.getCurrencyId());
        dto.setTaxRate(priceBank.getTaxRate());
        dto.setBiddingPackageId(priceBank.getBiddingPackageId());
        dto.setContractId(priceBank.getContractId());
        dto.setEffectiveDate(priceBank.getEffectiveDate());
        dto.setNotes(priceBank.getNotes());
        dto.setIsActive(priceBank.getIsActive());


        return dto;
    }

    /**
     * Tìm kiếm các item IDs dựa vào search term
     */
    private List<Long> findItemIdsBySearchTerm(Long companyId, String searchTerm) {
        try {
            // Set up the request
            RestTemplate restTemplate = new RestTemplate();
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<ResponseEntity> request = new HttpEntity<>(httpHeaders);

            // Build the URL
            UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(this.masterDataUrl + "/item");
            uriBuilder.queryParam("query", searchTerm);
            uriBuilder.queryParam("status", 1); // Active items only
            String uriFinal = uriBuilder.toUriString();

            // Define the response type
            ParameterizedTypeReference<BaseResponse<Map<String, Object>>> responseType =
                    new ParameterizedTypeReference<BaseResponse<Map<String, Object>>>() {
                    };

            // Make the request
            ResponseEntity<BaseResponse<Map<String, Object>>> response =
                    restTemplate.exchange(uriFinal, HttpMethod.GET, request, responseType);

            List<Long> itemIds = new ArrayList<>();
            if (response.getBody() != null &&
                    ("200".equals(response.getBody().getCode()) || "0".equals(response.getBody().getCode()))) {

                Map<String, Object> data = response.getBody().getData();
                if (data != null && data.containsKey("content")) {
                    List<Map<String, Object>> content = (List<Map<String, Object>>) data.get("content");

                    for (Map<String, Object> item : content) {
                        if (item.containsKey("id")) {
                            itemIds.add(Long.valueOf(item.get("id").toString()));
                        }
                    }
                }
            }

            return itemIds;
        } catch (Exception e) {
            log.error("Error searching for items by term: " + searchTerm, e);
            return Collections.emptyList();
        }
    }

    /**
     * Tìm kiếm các vendor IDs dựa vào search term
     */
    private List<String> findVendorIdsBySearchTerm(Long companyId, String searchTerm) {
        try {
            // Set up the request
            RestTemplate restTemplate = new RestTemplate();
            JsonObject headerObj = new JsonObject(this.headers);
            headerObj.put("cid", companyId);
            headerObj.put("uid", "system");
            HttpHeaders httpHeaders = HttpUtils.of(headerObj);
            HttpEntity<ResponseEntity> request = new HttpEntity<>(httpHeaders);

            // Build the URL
            UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(this.masterDataUrl + "/vendor");
            uriBuilder.queryParam("query", searchTerm);
            uriBuilder.queryParam("status", 1); // Active vendors only
            String uriFinal = uriBuilder.toUriString();

            // Define the response type
            ParameterizedTypeReference<BaseResponse<Map<String, Object>>> responseType =
                    new ParameterizedTypeReference<BaseResponse<Map<String, Object>>>() {
                    };

            // Make the request
            ResponseEntity<BaseResponse<Map<String, Object>>> response =
                    restTemplate.exchange(uriFinal, HttpMethod.GET, request, responseType);

            List<String> vendorIds = new ArrayList<>();
            if (response.getBody() != null &&
                    ("200".equals(response.getBody().getCode()) || "0".equals(response.getBody().getCode()))) {

                Map<String, Object> data = response.getBody().getData();
                if (data != null && data.containsKey("content")) {
                    List<Map<String, Object>> content = (List<Map<String, Object>>) data.get("content");

                    for (Map<String, Object> vendor : content) {
                        if (vendor.containsKey("id")) {
                            vendorIds.add(vendor.get("id").toString());
                        }
                    }
                }
            }

            return vendorIds;
        } catch (Exception e) {
            log.error("Error searching for vendors by term: " + searchTerm, e);
            return Collections.emptyList();
        }
    }

    public static BigDecimal parseBigDecimal(String value) {
        if (value == null || value.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    public static String formatDate(DateTime dateTime) {
        if (dateTime == null) return "";
        Date date = dateTime.toDate(); // Chuyển DateTime của Aspose thành java.util.Date
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ");
        return dateFormat.format(date);
    }

    public static Date parseDate(String dateStr) throws ParseException {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ");
        return dateFormat.parse(dateStr);
    }

    public Integer parsePriceSource(String data) {
        Integer priceSource = 0;
        switch (data) {
            case "Giá thị trường":
                priceSource = 1;
                break;
            case "Giá chọn thầu":
                priceSource = 2;
                break;
            case "Giá quyết toán hợp đồng":
                priceSource = 3;
                break;
            case "Giá hợp đồng":
                priceSource = 4;
                break;
        }
        return priceSource;
    }

    private Map<String, Object> getItemId(Long cid, String uid) {
        //hang hoa dich vu
        List<ItemDto> listItemDto = callMdService.getAllItem(cid);

        return listItemDto.stream()
                .collect(Collectors.toMap(ItemDto::getCode, ItemDto::getId));
    }

    private Map<String, Object> getVendorId(Long cid, String uid) {
        //hang hoa dich vu
        List<VendorDto> vendorDtos = callMdService.getAllVendor(cid);

        return vendorDtos.stream()
                .collect(Collectors.toMap(VendorDto::getCode, VendorDto::getId));
    }

    private Map<String, Object> getUnitId(Long cid, String uid) {
        //hang hoa dich vu
        List<UnitDto> unitDtos = callMdService.getAllUnit(cid);

        return unitDtos.stream()
                .collect(Collectors.toMap(UnitDto::getUnitCode, UnitDto::getId));
    }

    private Map<String, Object> getItem(Long cid, String uid) {
        List<ItemDto> listItemDto = callMdService.getAllItem(cid);

        return listItemDto.stream()
                .collect(Collectors.toMap(ItemDto::getCode, i -> i));
    }


    private Map<String, Object> getCurrencyId(Long cid, String uid) {
        //hang hoa dich vu
        List<CurrencyDto> currencyDtos = callMdService.getAllCurrency(cid);

        return currencyDtos.stream()
                .collect(Collectors.toMap(CurrencyDto::getCode, CurrencyDto::getId));
    }

//    private Map<String, String> getBiddingPackageId(Long cid, String uid) {
//        //gói thầu liên quan
//        List<BiddingPackage> biddingPackages = biddingPackageRepository.findByCompanyIdAndStatus(cid, Constants.ENTITY_ACTIVE);
//
//        return biddingPackages.stream()
//                .collect(Collectors.toMap(BiddingPackage::getCode, BiddingPackage::getId));
//    }
//
//    private Map<String, Long> getContractId(Long cid, String uid) {
//        //hợp đồng liên quan
//        List<SingleContract> singleContracts = singleContractRepository.findByCompanyIdAndStatus(cid, Constants.ENTITY_ACTIVE);
//
//        return singleContracts.stream()
//                .collect(Collectors.toMap(SingleContract::getContractNumber, SingleContract::getId));
//    }


    public ValidateImportExcel<ImportExcelPriceBank> validate(Long cid, String uid, List<ImportExcelPriceBank> request) {
        List<PriceBank> inserts = new ArrayList<>();

        ValidateImportExcel<ImportExcelPriceBank> validatedList = new ValidateImportExcel<>();
        List<ImportExcelPriceBank> validList = new ArrayList<>();
        List<ImportExcelPriceBank> invalidList = new ArrayList<>();

        validatedList.setValidList(validList);
        validatedList.setInValidList(invalidList);

        if (!request.isEmpty()) {
            Map<String, Object> mapVendorCodeId = getVendorId(cid, uid);
            Map<String, Object> mapItemCodeId = getItemId(cid, uid);
            Map<String, Object> mapUnitCodeId = getUnitId(cid, uid);
            Map<String, Object> mapCurrencyCodeId = getCurrencyId(cid, uid);
            Map<String, Object> mapItem = getItem(cid, uid);

            for (int j = 0; j < request.size(); j++) {
                ImportExcelPriceBank i = request.get(j);
                List<String> fieldErrors = new ArrayList<>();
                List<String> errorMessages = new ArrayList<>();

                i.setFieldErrors(fieldErrors);
                i.setErrorMessages(errorMessages);

                Map<String, String> mapErrorNull = new LinkedHashMap<>();
                mapErrorNull.put("priceSource", "Không được để trống Nguồn giá.");
                mapErrorNull.put("vendorCode", "Không được để trống Nhà cung cấp.");
                mapErrorNull.put("itemCode", "Không được để trống Hàng hóa dịch vụ.");
//                mapErrorNull.put("unitCode", "Không được để trống Đơn vị tính.");
                mapErrorNull.put("currencyCode", "Không được để trống Loại tiền tệ.");
                mapErrorNull.put("effectiveDate", "Không được để trống Mốc thời gian.");

                validateFieldsNulls(i, fieldErrors, errorMessages, mapErrorNull);

                Map<String, String> mapErrorMess = new LinkedHashMap<>();
                mapErrorMess.put("priceSource", "Nguồn giá không hợp lệ.");
                mapErrorMess.put("vendorCode", "Không tồn tại Mã nhà cung cấp " + i.getVendorCode() + ".");
                mapErrorMess.put("itemCode", "Không tồn tại Mã hàng hóa dịch vụ " + i.getItemCode() + ".");
                mapErrorMess.put("currencyCode", "Không tồn tại Mã loại tiền tệ " + i.getCurrencyCode() + ".");

                Map<String, Object> mapCodeId = new LinkedHashMap<>();
                mapCodeId.put("vendorCode", mapVendorCodeId);
                mapCodeId.put("itemCode", mapItemCodeId);
//                mapCodeId.put("unitCode",mapUnitCodeId);
                mapCodeId.put("currencyCode", mapCurrencyCodeId);

                validateFieldsError(i, fieldErrors, errorMessages, mapErrorMess, mapCodeId);

                List<Integer> priceSource = List.of(1, 2, 3, 4);
                if (!priceSource.contains(i.getPriceSource())) {
                    addFieldAndMessageError("priceSource", "Nguồn giá không hợp lệ.", fieldErrors, errorMessages);
                }


//                if(!mapVendorCodeId.containsKey(i.getVendorCode())) {
//                    addFieldAndMessageError("vendorCode", "Không tồn tại Mã nhà cung cấp " + i.getVendorCode() + ".", fieldErrors, errorMessages);
//                }
//                if(!mapItemCodeId.containsKey(i.getItemCode())) {
//                    addFieldAndMessageError("itemCode", "Không tồn tại Mã hàng hóa dịch vụ " + i.getItemCode() + ".", fieldErrors, errorMessages);
//                }
//                if(!mapUnitCodeId.containsKey(i.getUnitCode())) {
//                    addFieldAndMessageError("unitCode", "Không tồn tại Mã Đơn vị tính " + i.getUnitCode() + ".", fieldErrors, errorMessages);
//                }
//                if(!mapCurrencyCodeId.containsKey(i.getCurrencyCode())) {
//                    addFieldError("currencyCode", fieldErrors);
//                    errorMessages.add("Không tồn tại Mã loại tiền tệ " + i.getCurrencyCode() + ".");
//                    addFieldAndMessageError("currencyCode", "Không tồn tại Mã loại tiền tệ " + i.getCurrencyCode() + ".", fieldErrors, errorMessages);
//                }

//                if(i.getBiddingPackageCode() != null && !i.getBiddingPackageCode().isEmpty()) {
//                    Map<String, String> biddingPackageCodeId = getBiddingPackageId(cid, uid);
//                    if(!biddingPackageCodeId.containsKey(i.getBiddingPackageCode())) {
//                        addFieldError("biddingPackageCode", fieldErrors);
//                        errorMessages.add("Không tồn tại Mã Gói thầu " + i.getBiddingPackageCode() + ".");
//                        addFieldAndMessageError("biddingPackageCode", "Nguồn giá không hợp lệ.", fieldErrors, errorMessages);
//                    }
//                }
//                if(i.getContractCode() != null && !i.getContractCode().isEmpty()) {
//                    Map<String, Long> contractCodeId = getContractId(cid, uid);
//                    if(!contractCodeId.containsKey(i.getContractCode())) {
//                        addFieldError("contractCode", fieldErrors);
//                        errorMessages.add("Không tồn tại Mã Hợp đồng " + i.getContractCode() + ".");
//                        addFieldAndMessageError("contractCode", "Nguồn giá không hợp lệ.", fieldErrors, errorMessages);
//                    }
//                }
                ItemDto dto = (ItemDto) mapItem.get(i.getItemCode());
                i.setUnitCode(dto.getUnitId());

                if (errorMessages.isEmpty()) {
                    validList.add(i);
                } else {
                    invalidList.add(i);
                    validatedList.setValid(false);
                }
            }
        }
        if (invalidList.isEmpty()) {
            validatedList.setValid(true);
        }

        return validatedList;
    }

    public ValidateImportExcel<ImportExcelPriceBank> importData(Long cid, String uid, List<ImportExcelPriceBank> request) {
        List<PriceBank> inserts = new ArrayList<>();

        ValidateImportExcel<ImportExcelPriceBank> validatedList = new ValidateImportExcel<>();
        List<ImportExcelPriceBank> validList = new ArrayList<>();
        List<ImportExcelPriceBank> invalidList = new ArrayList<>();

        validatedList.setValidList(validList);
        validatedList.setInValidList(invalidList);

        if (!request.isEmpty()) {
            Map<String, Object> mapVendorCodeId = getVendorId(cid, uid);
            Map<String, Object> mapItemCodeId = getItemId(cid, uid);
            Map<String, Object> mapUnitCodeId = getUnitId(cid, uid);
            Map<String, Object> mapCurrencyCodeId = getCurrencyId(cid, uid);
//            Map<String, String> biddingPackageCodeId = getBiddingPackageId(cid, uid);
//            Map<String, Long> contractCodeId = getContractId(cid, uid);
            Map<String, Object> mapItem = getItem(cid, uid);

            for (ImportExcelPriceBank i : request) {
                List<String> fieldErrors = new ArrayList<>();
                List<String> errorMessages = new ArrayList<>();

                i.setFieldErrors(fieldErrors);
                i.setErrorMessages(errorMessages);

                Map<String, String> mapErrorNull = new LinkedHashMap<>();
                mapErrorNull.put("priceSource", "Không được để trống Nguồn giá.");
                mapErrorNull.put("vendorCode", "Không được để trống Nhà cung cấp.");
                mapErrorNull.put("itemCode", "Không được để trống Hàng hóa dịch vụ.");
//                mapErrorNull.put("unitCode", "Không được để trống Đơn vị tính.");
                mapErrorNull.put("currencyCode", "Không được để trống Loại tiền tệ.");
                mapErrorNull.put("effectiveDate", "Không được để trống Mốc thời gian.");

                validateFieldsNulls(i, fieldErrors, errorMessages, mapErrorNull);

                Map<String, String> mapErrorMess = new LinkedHashMap<>();
                mapErrorMess.put("priceSource", "Nguồn giá không hợp lệ.");
                mapErrorMess.put("vendorCode", "Không tồn tại Mã nhà cung cấp " + i.getVendorCode() + ".");
                mapErrorMess.put("itemCode", "Không tồn tại Mã hàng hóa dịch vụ " + i.getItemCode() + ".");
                mapErrorMess.put("currencyCode", "Không tồn tại Mã loại tiền tệ " + i.getCurrencyCode() + ".");

                Map<String, Object> mapCodeId = new LinkedHashMap<>();
                mapCodeId.put("vendorCode", mapVendorCodeId);
                mapCodeId.put("itemCode", mapItemCodeId);
//                mapCodeId.put("unitCode",mapUnitCodeId);
                mapCodeId.put("currencyCode", mapCurrencyCodeId);

                validateFieldsError(i, fieldErrors, errorMessages, mapErrorMess, mapCodeId);

                List<Integer> priceSource = List.of(1, 2, 3, 4);
                if (!priceSource.contains(i.getPriceSource())) {
                    addFieldAndMessageError("priceSource", "Nguồn giá không hợp lệ.", fieldErrors, errorMessages);
                }


//                if(!mapVendorCodeId.containsKey(i.getVendorCode())) {
//                    addFieldAndMessageError("vendorCode", "Không tồn tại Mã nhà cung cấp " + i.getVendorCode() + ".", fieldErrors, errorMessages);
//                }
//                if(!mapItemCodeId.containsKey(i.getItemCode())) {
//                    addFieldAndMessageError("itemCode", "Không tồn tại Mã hàng hóa dịch vụ " + i.getItemCode() + ".", fieldErrors, errorMessages);
//                }
//                if(!mapUnitCodeId.containsKey(i.getUnitCode())) {
//                    addFieldAndMessageError("unitCode", "Không tồn tại Mã Đơn vị tính " + i.getUnitCode() + ".", fieldErrors, errorMessages);
//                }
//                if(!mapCurrencyCodeId.containsKey(i.getCurrencyCode())) {
//                    addFieldError("currencyCode", fieldErrors);
//                    errorMessages.add("Không tồn tại Mã loại tiền tệ " + i.getCurrencyCode() + ".");
//                    addFieldAndMessageError("currencyCode", "Không tồn tại Mã loại tiền tệ " + i.getCurrencyCode() + ".", fieldErrors, errorMessages);
//                }

//                if(i.getBiddingPackageCode() != null && !i.getBiddingPackageCode().isEmpty()) {
//                    Map<String, String> biddingPackageCodeId = getBiddingPackageId(cid, uid);
//                    if(!biddingPackageCodeId.containsKey(i.getBiddingPackageCode())) {
//                        addFieldError("biddingPackageCode", fieldErrors);
//                        errorMessages.add("Không tồn tại Mã Gói thầu " + i.getBiddingPackageCode() + ".");
//                        addFieldAndMessageError("biddingPackageCode", "Nguồn giá không hợp lệ.", fieldErrors, errorMessages);
//                    }
//                }
//                if(i.getContractCode() != null && !i.getContractCode().isEmpty()) {
//                    Map<String, Long> contractCodeId = getContractId(cid, uid);
//                    if(!contractCodeId.containsKey(i.getContractCode())) {
//                        addFieldError("contractCode", fieldErrors);
//                        errorMessages.add("Không tồn tại Mã Hợp đồng " + i.getContractCode() + ".");
//                        addFieldAndMessageError("contractCode", "Nguồn giá không hợp lệ.", fieldErrors, errorMessages);
//                    }
//                }
                ItemDto dto = (ItemDto) mapItem.get(i.getItemCode());
                i.setUnitCode(dto.getUnitId());

                PriceBank insert = PriceBank.of(cid, uid, i);
                insert.setVendorId((String) mapVendorCodeId.get(i.getVendorCode()));
                insert.setItemId((Long) mapItemCodeId.get(i.getItemCode()));
                insert.setUnitId(dto.getUnitId());
                insert.setCurrencyId((String) mapCurrencyCodeId.get(i.getCurrencyCode()));
//                if(i.getBiddingPackageCode() != null && !i.getBiddingPackageCode().isEmpty()) {
//                    insert.setBiddingPackageId(biddingPackageCodeId.get(i.getBiddingPackageCode()));
//                }
//                if(i.getContractCode() != null && !i.getContractCode().isEmpty()) {
//                    insert.setContractId(contractCodeId.get(i.getContractCode()));
//                }

                inserts.add(insert);
                if (errorMessages.isEmpty()) {
                    validList.add(i);
                } else {
                    invalidList.add(i);
                    validatedList.setValid(false);
                }
            }
        }
        if (invalidList.isEmpty()) {
            priceBankRepository.saveAll(inserts);
            validatedList.setValid(true);
        }

        return validatedList;
    }

    public List<PriceBank> getAll(Long cid, String uid) {
        //hang hoa dich vu
        return priceBankRepository.findAllByCompanyId(cid);

    }
}