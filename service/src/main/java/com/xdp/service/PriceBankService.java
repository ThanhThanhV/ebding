package com.xdp.service;

import com.aspose.cells.*;
import com.xdp.dto.*;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.HttpUtils;
import io.vertx.core.json.JsonObject;
import org.apache.commons.lang3.ObjectUtils;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PriceBankService {

    private final PriceBankRepository priceBankRepository;
    private final HttpRequestService httpRequestService;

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

//    public void importExcel(Long cid, String uid, MultipartFile file) {
//        try (InputStream inputStream = file.getInputStream()) {
//            Workbook workbook = new Workbook(inputStream); // Mở workbook
//            Worksheet sheet = workbook.getWorksheets().get(0); // Lấy sheet đầu tiên
//            Cells cells = sheet.getCells();
//
//            List<PriceBank> priceBankList = new ArrayList<>();
//            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
//
//
//            //nha cung cap
//            List<VendorDto> listVendorDto = callMdService.getAllVendor(cid);
//            Map<String, String> vendorNameToIdMap = listVendorDto.stream()
//                    .collect(Collectors.toMap(
//                            VendorDto::getFormalName,
//                            VendorDto::getId,
//                            (existing, duplicate) -> existing  // Giữ lại giá trị đầu tiên
//                    ));
//
//            //Don vi tinh
//            List<UnitDto> unitDtoList = callMdService.getAllUnit(cid);
//            Map<String, String> unitIdToMap = unitDtoList.stream()
//                    .collect(Collectors.toMap(
//                            UnitDto::getUnitName,
//                            UnitDto::getId,
//                            (existing, duplicate) -> existing  // Giữ lại giá trị đầu tiên
//                    ));
//
//            //tien te
//            List<CurrencyDto> currencyDtoList = callMdService.getAllCurrency(cid);
//            Map<String, String> currencyIdToMap = currencyDtoList.stream()
//                    .collect(Collectors.toMap(
//                            CurrencyDto::getCode,
//                            CurrencyDto::getId,
//                            (existing, duplicate) -> existing  // Giữ lại giá trị đầu tiên
//                    ));
//
//            for (int i = 3; i <= cells.getMaxDataRow(); i++) {
//                String itemCode = getCellValue(cells.get(i, 2)); // Lấy mã từ Excel
//                Long itemId = itemCodeToIdMap.get(itemCode); // Tìm ID tương ứng
//                String vendorId = vendorNameToIdMap.get(getCellValue(cells.get(i, 7)));
//                String unitId = unitIdToMap.get(getCellValue(cells.get(i, 4)));
//                String currencyId = currencyIdToMap.get(getCellValue(cells.get(i, 5)));
//                Date effectiveDate = parseDate(getCellValue(cells.get(i, 9)));
//                BigDecimal unitPrice = parseBigDecimal(getCellValue(cells.get(i, 6)));
//                PriceBank priceBank = PriceBank.builder()
//                        .priceSource(parsePriceSource(getCellValue(cells.get(i, 0))))
//                        .itemId(itemId)
//                        .vendorId(vendorId)
//                        .unitId(unitId)
//                        .currencyId(currencyId)
//                        .effectiveDate(effectiveDate)
//                        .isActive(true)
//                        .unitPrice(unitPrice)
//                        .companyId(cid)
//                        .createBy(uid)
//                        .status(1)
//                        .build();
//                priceBankList.add(priceBank);
//
//            }
//            priceBankRepository.saveAll(priceBankList);
//        } catch (Exception e) {
//            throw new RuntimeException("Lỗi khi import file Excel: " + e.getMessage());
//        }
//    }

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

    private Map<String, Long> getItemId(Long cid, String uid) {
        //hang hoa dich vu
        List<ItemDto> listItemDto = callMdService.getAllItem(cid);

        return listItemDto.stream()
                .collect(Collectors.toMap(ItemDto::getCode, ItemDto::getId));
    }

    private Map<String, String> getVendorId(Long cid, String uid) {
        //hang hoa dich vu
        List<VendorDto> vendorDtos = callMdService.getAllVendor(cid);

        return vendorDtos.stream()
                .collect(Collectors.toMap(VendorDto::getFormalName, VendorDto::getId));
    }

    private Map<String, String> getUnitId(Long cid, String uid) {
        //hang hoa dich vu
        List<UnitDto> unitDtos = callMdService.getAllUnit(cid);

        return unitDtos.stream()
                .collect(Collectors.toMap(UnitDto::getUnitName, UnitDto::getId));
    }

    private Map<String, String> getCurrencyId(Long cid, String uid) {
        //hang hoa dich vu
        List<CurrencyDto> currencyDtos = callMdService.getAllCurrency(cid);

        return currencyDtos.stream()
                .collect(Collectors.toMap(CurrencyDto::getCode, CurrencyDto::getId));
    }

//    public ValidateImportExcelDto checkValidateImport(Long cid, String uid, List<PriceBankExcelDto> excels) {
//        List<PriceBank> inserts = new ArrayList<>();
//        ValidateImportExcelDto validateList = new ValidateImportExcelDto();
//        List<PriceBankExcelDto> validExcels = new ArrayList<>();
//        List<PriceBankExcelDto> invalidExcels = new ArrayList<>();
//        validateList.setValidList(validExcels);
//        validateList.setInvalidList(invalidExcels);
//
//        if (!excels.isEmpty()) {
//
//            Map<String, Long> itemId = getItemId(cid, uid); // Tìm ID tương ứng
//            Map<String, String> vendorId = getVendorId(cid,uid);
//            Map<String, String> unitId = getUnitId(cid, uid);
//            Map<String, String> currencyId = getCurrencyId(cid, uid);
//
//            for (int i = 0; i < excels.size(); i++) {
//                List<String> errorMessages = new ArrayList<>();
//                List<String> fieldErrors = new ArrayList<>();
//                PriceBankExcelDto excel = excels.get(i);
//                excel.setNo(i);
//                excel.setErrorMessages(errorMessages);
//                excel.setFieldErrors(fieldErrors);
//
//                validateFieldsNulls(excel, fieldErrors, errorMessages, "companyCode", "itemCode", "yearCode", "periodCode");
//
//                Map<String, Long> periodFiltersMap = collectToMap(periodFilters, PeriodDTO::getPeriodName, PeriodDTO::getId);
//                PriceBank insert = new PriceBank();
//                if (Objects.equals(companyMap.get(excel.getCompanyCode()), null)) {
//                    addFieldError("companyCode", fieldErrors);
//                    errorMessages.add("Không tìm thấy mã đơn vị cơ sở.");
//                }
//                if (Objects.equals(periodFiltersMap.get(excel.getPeriodCode()), null)) {
//                    addFieldError("periodCode", fieldErrors);
//                    errorMessages.add("Không tồn tại kì " + excel.getPeriodCode() + " thuộc năm được chọn.");
//                }
//                //  nếu itemCode thêm mới nằm trong danh mục
//                if (itemInCategory.containsKey(excel.getItemCode())) {
//                    // Ki ểm tra ItemId theo ItemCode đã tồn tại trong db chưa
//                    if (itemIdsExist.contains(itemInCategory.get(excel.getItemCode()))) {
//                        addFieldError("itemCode", fieldErrors);
//                        errorMessages.add("Mã hàng hoá đã tồn tại.");
//                    }
//                } else {
//                    // nếu itemCode thêm mới không nằm trong danh mục
//                    addFieldError("itemCode", fieldErrors);
//                    errorMessages.add("Mã hàng hoá không đúng.");
//                }
//                insert.setCompanyId(cid);
//                insert.setCompanyCodeId(companyMap.get(excel.getCompanyCode()));
//                insert.setPeriodId(periodFiltersMap.get(excel.getPeriodCode()));
//                insert.setItemId(itemInCategory.get(excel.getItemCode()));
//                insert.setWipQty(excel.getWipQty());
//                insert.setWipPercent(excel.getWipPercent());
//                inserts.add(insert);
//                if (errorMessages.isEmpty()) {
//                    validExcels.add(excel);
//                } else {
//                    invalidExcels.add(excel);
//                    validateList.setValid(false);
//                }
//            }
//            ;
//        }
//        return validateList;
//    }

    public void validateFieldsNulls(Object obj, List<String> fieldErrors, List<String> errorMessages, String... fieldNames) {
        for (String fieldName : fieldNames) {
            try {
                Field field = obj.getClass().getDeclaredField(fieldName);
                field.setAccessible(true);
                Object value = field.get(obj);

                if (value == null || (value instanceof String && ((String) value).trim().isEmpty())) {
                    fieldErrors.add(fieldName);
                    if (fieldName.equals("companyCode")) {
                        errorMessages.add("Không để trống đơn vị sản xuất.");
                    }
                    if (fieldName.equals("yearCode")) {
                        errorMessages.add("Không để trống năm.");
                    }
                    if (fieldName.equals("periodCode")) {
                        errorMessages.add("Không để trống kì tính giá.");
                    }
                    if (fieldName.equals("itemCode")) {
                        errorMessages.add("Không để trống mã hàng hoá");
                    }
                }
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new IllegalArgumentException("Lỗi khi truy cập trường: " + fieldName);
            }

//
        }

//        public static <T, K, V> Map<K, V> collectToMap(List<T> items,
//                    Function<T, K> keyMapper,
//                    Function<T, V> valueMapper) {
//                if (ObjectUtils.isEmpty(items)) {
//                    return new HashMap<>();
//                }
//                return items.stream()
//                        .collect(Collectors.toMap(
//                                keyMapper,
//                                valueMapper
//                        ));
//            }
    }
}