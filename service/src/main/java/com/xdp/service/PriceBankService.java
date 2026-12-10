package com.xdp.service;

import camundajar.impl.scala.Int;
import com.aspose.cells.*;
import com.xdp.dto.*;
import com.xdp.dto.dto_mapping_api.ItemOrginDto;
import com.xdp.dto.dto_mapping_api.OriginDto;
import com.xdp.dto.dto_mapping_api.PlaceOfOriginDto;
import com.xdp.import_excel.ImportExcelPriceBank;
import com.xdp.import_excel.ValidateImportExcel;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.HttpUtils;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.SingleContract;
import com.xdp.process.ExcelHeader;
import com.xdp.process.ExcelRow;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.SingleContractRepository;
import com.xdp.utils.excel_helper.ExcelUtils;
import com.xdp.utils.excel_helper.dto.ExcelHeaderDTO;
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

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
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
    private final MdService mdService;
    private final UnitNameResolver unitNameResolver;
    private final ItemCatalogV2Service itemCatalogV2;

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

        Instant fromDate = filter.getFromDate();
        Instant toDate = filter.getToDate();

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

    public Map<String, List<PriceBankDto>> getMapItemVendor(Long companyId, List<Long> itemIds) {

        Pageable pageable = Pageable.unpaged();

        // xử lý list rỗng
        if (itemIds != null && itemIds.isEmpty()) {
            itemIds = null;
        }

        Page<PriceBank> page = priceBankRepository.searchByItems(
                companyId,
                itemIds,
                pageable
        );

        List<PriceBankDto> data = page.map(this::convertToDto).getContent();

        // group theo vendorId
        return data.stream()
                .collect(Collectors.groupingBy(PriceBankDto::getVendorId));
    }

    /**
     * Xuất danh sách báo cáo ngân hàng giá theo các điều kiện ( giống search)
     */
    public ResponseEntity<?> exportReportBySearch(Long companyId, PriceBankFilterDto filter, String type) throws Exception {

        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("export_/price_bank_report.xlsx");
        if (inputStream == null) {
            throw new FileNotFoundException("File not found: print_/price_bank_report.xlsx");
        }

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

        Instant fromDate = filter.getFromDate();
        Instant toDate = filter.getToDate();

        List<PriceBank> priceBanks = priceBankRepository.exportReportBySearch(
                companyId,
                priceSources,
                vendorIds,
                itemIds,
                currencyIds,
                fromDate,
                toDate);
        //Nhóm danh sách ngân hàng giá theo itemId
        Map<Long, List<PriceBank>> priceBanksGroupedByItemId = priceBanks.stream()
                .collect(Collectors.groupingBy(PriceBank::getItemId));

        //ứng với mỗi itemId thì có 1 danh sach list ngân hàng giá --> lấy ra list có size lớn nhât
        int maxSize = priceBanksGroupedByItemId.values().stream()
                .mapToInt(List::size)
                .max()
                .orElse(0); // Trả về 0 nếu map rỗng

        // Call api-MD -> map dữ liệu
        // danh sách hàng hoá dịch vụ
        // Danh mục hàng MD mới (price_bank.item_id = id bảng item): nhóm = cây goods-group, xuất xứ = goods-origin,
        // thông số = thuộc tính hàng; thương hiệu/model = thuộc tính có mã/tên tương ứng (không có thì để trống).
        Map<Long, ItemCatalogV2Service.Item> itemMdMap = itemCatalogV2.itemsById(companyId);
        Map<Long, ItemCatalogV2Service.Category> goodsGroups = itemCatalogV2.categories(companyId, ItemCatalogV2Service.GOODS_GROUP);
        Map<Long, ItemCatalogV2Service.Category> goodsOrigins = itemCatalogV2.categories(companyId, ItemCatalogV2Service.GOODS_ORIGIN);
        Map<Long, List<ItemCatalogV2Service.Attribute>> itemAttributes =
                itemCatalogV2.attributes(companyId, priceBanksGroupedByItemId.keySet());

        // danh sách nhà cung câp
        List<VendorDto> vendorMd = callMdService.getAllVendor(companyId);
        Map<String, VendorDto> vendorMap = vendorMd.stream().collect(Collectors.toMap(VendorDto::getId, Function.identity()));

        List<SingleContract> singleContracts = singleContractRepository.findAll();
        Map<Long, SingleContract> singleContractMap = singleContracts.stream().collect(Collectors.toMap(SingleContract::getId, Function.identity()));

        // ĐVT: hàng hóa lưu unitId theo danh mục ĐVT md dùng chung; danh mục ĐVT riêng ebidding-md giữ cho dữ liệu cũ
        UnitNames unitNames = unitNameResolver.forCompany(companyId);

        AtomicInteger rowIndex = new AtomicInteger(1);
        List<ExcelRow> excelRows = new ArrayList<>();

        for (Map.Entry<Long, List<PriceBank>> entry : priceBanksGroupedByItemId.entrySet()) {
            Long itemId = entry.getKey();
            List<PriceBank> itemPriceBanks = entry.getValue();
            ItemCatalogV2Service.Item info = itemMdMap.get(itemId);
            List<ItemCatalogV2Service.Attribute> attrs = itemAttributes.get(itemId);

            // Truyền data vào từng dòng
            List<String> groupNames = ItemCatalogV2Service.groupHierarchyNames(
                    info == null ? null : info.getGoodsGroupId(), goodsGroups);



            Map<String, Object> rowData = new LinkedHashMap<>();
            rowData.put("stt", rowIndex.getAndIncrement());
            rowData.put("category", groupNames.size() > 0 ? groupNames.get(0) : "");
            rowData.put("group1", groupNames.size() > 1 ? groupNames.get(1) : "");
            rowData.put("group2", groupNames.size() > 2 ? groupNames.get(2) : "");
            rowData.put("group3", groupNames.size() > 3 ? groupNames.get(3) : "");
            rowData.put("group4", groupNames.size() > 4 ? groupNames.get(4) : "");
//            rowData.put("category", "category");
            if (info != null) {


                rowData.put("primaryItemCode", info.getCode() == null ? "" : info.getCode());
                rowData.put("itemName", info.getName() == null ? "" : info.getName());
                rowData.put("specifications", ItemCatalogV2Service.formatAttributes(attrs));
                // Hàng MD mới lưu MÃ ĐVT (unit), không lưu unitId → tên theo danh mục ĐVT, không có thì in mã
                String unitName = unitNames.nameOf(unitNames.idOfCode(info.getUnit()));
                rowData.put("unit", !unitName.isBlank() ? unitName : (info.getUnit() == null ? "" : info.getUnit()));
                ItemCatalogV2Service.Category origin = info.getGoodsOriginId() == null ? null : goodsOrigins.get(info.getGoodsOriginId());
                rowData.put("madeIn", origin == null || origin.getName() == null ? "" : origin.getName());
                rowData.put("brand", ItemCatalogV2Service.attributeValue(attrs, "BRAND", "THUONG_HIEU", "Thương hiệu"));
                rowData.put("model", ItemCatalogV2Service.attributeValue(attrs, "MODEL", "Model"));
            }
            BigDecimal totalMaterialPrice = BigDecimal.ZERO;
            BigDecimal totalServicePrice = BigDecimal.ZERO;
            BigDecimal averageMaterialPrice = BigDecimal.ZERO;
            BigDecimal averageServicePrice = BigDecimal.ZERO;
            BigDecimal averageTotalPrice = BigDecimal.ZERO;
            if (itemPriceBanks != null && !itemPriceBanks.isEmpty()) {
                for (int i = 1; i <= itemPriceBanks.size(); i++) {
                    PriceBank priceBank = itemPriceBanks.get(i - 1);
                    VendorDto vendor = vendorMap.get(priceBank.getVendorId());

                    SingleContract contract = singleContractMap.get(priceBank.getContractId());
                    if (vendor != null) {
                        rowData.put("contractorName-" + i, vendor.getFormalName() == null ? "" : vendor.getFormalName());
                    }
                    rowData.put("materialPrice-" + i, safe(priceBank.getMaterialPrice()));
                    rowData.put("servicePrice-" + i, safe(priceBank.getServicePrice()));
                    rowData.put("totalPrice-" + i, safe(priceBank.getMaterialPrice()).add(safe(priceBank.getServicePrice())));
                    totalMaterialPrice = totalMaterialPrice.add(safe(priceBank.getMaterialPrice()));
                    totalServicePrice = totalServicePrice.add(safe(priceBank.getServicePrice()));
                    if (contract != null) {
                        rowData.put("contractNumber-" + i, contract.getContractNumber() == null ? "" : contract.getContractNumber());
                        SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy");
                        rowData.put("contractEffectiveDate-" + i, contract.getEffectiveDate() == null ? "" : format.format(contract.getEffectiveDate()));
                    }
                }
                BigDecimal count = new BigDecimal(itemPriceBanks.size());
                averageMaterialPrice = totalMaterialPrice.divide(count, 2, RoundingMode.HALF_UP);
                averageServicePrice = totalServicePrice.divide(count, 2, RoundingMode.HALF_UP);
                averageTotalPrice = averageMaterialPrice.add(averageServicePrice);
            }
            rowData.put("averageMaterialPrice", averageMaterialPrice);
            rowData.put("averageServicePrice", averageServicePrice);
            rowData.put("averageTotalPrice", averageTotalPrice);

            ExcelRow excelRow = new ExcelRow();
            excelRow.setData(rowData);
            excelRows.add(excelRow);
        }

        Map<String, Object> rowData = new LinkedHashMap<>();

        ExcelRow excelLastRow = new ExcelRow();
        excelLastRow.setData(rowData);
        excelRows.add(excelLastRow);

        List<ExcelHeader> excelHeaders = renderExcelHeaderReportDetail(maxSize);

        Map<String, Object> listDataFieldsTemplate = new HashMap<>();
        return ExcelUtils.processExportData(inputStream, listDataFieldsTemplate, excelHeaders, excelRows, type);
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }


    protected List<ExcelHeader> renderExcelHeaderReportDetail(int size) {
        Map<String, ExcelHeaderDTO> renderHeaderExcel = new LinkedHashMap<>();

        Map<String, Object> styleAlignCenter = new HashMap<>();
        styleAlignCenter.put("align", "center");

        renderHeaderExcel.put("stt", new ExcelHeaderDTO("STT", styleAlignCenter));
        renderHeaderExcel.put("category", new ExcelHeaderDTO("Ngành Hàng", styleAlignCenter));
        renderHeaderExcel.put("group1", new ExcelHeaderDTO("Nhóm 1", styleAlignCenter));
        renderHeaderExcel.put("group2", new ExcelHeaderDTO("Nhóm 2", styleAlignCenter));
        renderHeaderExcel.put("group3", new ExcelHeaderDTO("Nhóm 3", styleAlignCenter));
        renderHeaderExcel.put("group4", new ExcelHeaderDTO("Nhóm 4 (Mặt hàng)", styleAlignCenter));
        renderHeaderExcel.put("primaryItemCode", new ExcelHeaderDTO("Mã hàng chính", styleAlignCenter));
        renderHeaderExcel.put("itemName", new ExcelHeaderDTO("Tên hàng", styleAlignCenter));
        renderHeaderExcel.put("specifications", new ExcelHeaderDTO("Thông số kĩ thuật", styleAlignCenter));
        renderHeaderExcel.put("secondaryItemCode", new ExcelHeaderDTO("Mã phụ", styleAlignCenter));
        renderHeaderExcel.put("brand", new ExcelHeaderDTO("Thương hiệu", styleAlignCenter));
        renderHeaderExcel.put("madeIn", new ExcelHeaderDTO("Xuất xứ", styleAlignCenter));
        renderHeaderExcel.put("model", new ExcelHeaderDTO("Model sản phẩm", styleAlignCenter));
        renderHeaderExcel.put("hierarchyCode", new ExcelHeaderDTO("Mã phân cấp", styleAlignCenter));
        renderHeaderExcel.put("hierarchy", new ExcelHeaderDTO("Phân cấp", styleAlignCenter));
        renderHeaderExcel.put("unit", new ExcelHeaderDTO("Đơn vị tính", styleAlignCenter));
        for (int i = 1; i <= size; i++) {
            renderHeaderExcel.put("contractorName-" + i, new ExcelHeaderDTO("NT/NCC" + i, styleAlignCenter));
            renderHeaderExcel.put("materialPrice-" + i, new ExcelHeaderDTO("Đơn giá vật tư", styleAlignCenter));
            renderHeaderExcel.put("servicePrice-" + i, new ExcelHeaderDTO("Đơn giá thi công/Dịch vụ", styleAlignCenter));
            renderHeaderExcel.put("totalPrice-" + i, new ExcelHeaderDTO("Đơn giá tổng", styleAlignCenter));
            renderHeaderExcel.put("contractNumber-" + i, new ExcelHeaderDTO("Số HĐ/ PLHĐ", styleAlignCenter));
            renderHeaderExcel.put("contractEffectiveDate-" + i, new ExcelHeaderDTO("Ngày HĐ hiệu lực", styleAlignCenter));
        }
        renderHeaderExcel.put("averageMaterialPrice", new ExcelHeaderDTO("Đơn giá vật tư bình quân", styleAlignCenter));
        renderHeaderExcel.put("averageServicePrice", new ExcelHeaderDTO("Đơn giá thi công/Dịch vụ bình quân", styleAlignCenter));
        renderHeaderExcel.put("averageTotalPrice", new ExcelHeaderDTO("Đơn giá tổng bình quân", styleAlignCenter));
        renderHeaderExcel.put("note", new ExcelHeaderDTO("Ghi chú", styleAlignCenter));

        return ExcelUtils.convertToHeaders(renderHeaderExcel);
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
    public PriceBank create(Long companyId, String userId, PriceBankCreateCommand command) {
        log.info("Tạo mới ngân hàng giá với nguồn giá: {}, hàng hóa: {}", command.getPriceSource(), command.getItemId());


        // Tạo entity từ command
        PriceBank priceBank = new PriceBank();
        MapperUtils.mapIgnoreNull(command, priceBank);
        priceBank.setCompanyId(companyId);
        priceBank.setUpdateBy(userId);
        // Màn ngân hàng giá chọn hàng từ danh mục MD mới
        priceBank.setItemCatalog(PriceBank.ITEM_CATALOG_V2);
        log.info("Đã tạo mới ngân hàng giá với ID: {}", priceBank.getId());

        // Lưu vào database
        return priceBankRepository.save(priceBank);
    }

    /**
     * Cập nhật
     */
    @Transactional
    public PriceBank update(Long companyId, String userId, PriceBankUpdateCommand command) {
        log.info("Cập nhật ngân hàng giá với ID: {}", command.getId());


        // Kiểm tra tồn tại
        PriceBank existingPriceBank = priceBankRepository.findById(command.getId())
                .orElseThrow(() -> new BusinessException("Không tìm thấy thông tin giá với ID: " + command.getId()));

        if (!existingPriceBank.getCompanyId().equals(companyId)) {
            throw new BusinessException("Không tìm thấy thông tin giá với ID: " + command.getId());
        }

        // Đổi hàng (chọn lại từ danh mục MD mới) ⇒ id mới. Giữ nguyên hàng của dòng cũ chưa chuyển thì vẫn là id cũ,
        // không đánh dấu — để migrate-item-ids còn chuyển được.
        Long previousItemId = existingPriceBank.getItemId();

        // Cập nhật lại các thông tin
        MapperUtils.mapIgnoreNull(command, existingPriceBank);
        if (existingPriceBank.getItemId() != null && !existingPriceBank.getItemId().equals(previousItemId)) {
            existingPriceBank.setItemCatalog(PriceBank.ITEM_CATALOG_V2);
        }
        existingPriceBank.setCompanyId(companyId);
        existingPriceBank.setUpdateBy(userId);
        log.info("Đã cập nhật ngân hàng giá với ID: {}", existingPriceBank.getId());

        // Lưu vào database
        return priceBankRepository.save(existingPriceBank);

    }

    /**
     * Chuyển {@code price_bank.item_id} của dữ liệu cũ (danh mục ebidding-md-v2) sang id danh mục hàng MD mới, khớp
     * theo MÃ hàng. Chỉ xử lý dòng chưa đánh dấu {@link PriceBank#ITEM_CATALOG_V2} ⇒ chạy lại nhiều lần an toàn.
     *
     * <p>Dòng không khớp (id không có trong danh mục cũ — vd hàng đã ngừng dùng, /item/all chỉ trả hàng đang dùng —
     * hoặc mã không có trong danh mục mới) giữ nguyên và được liệt kê để xử lý tay.
     *
     * @param dryRun true = chỉ báo cáo, không ghi
     */
    @Transactional
    public Map<String, Object> migrateItemIds(Long companyId, boolean dryRun) {
        List<PriceBank> pending = priceBankRepository.findAllByCompanyId(companyId).stream()
                .filter(p -> p.getItemId() != null && !PriceBank.ITEM_CATALOG_V2.equals(p.getItemCatalog()))
                .toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("dryRun", dryRun);
        result.put("pending", pending.size());
        if (pending.isEmpty()) {
            result.put("migrated", 0);
            result.put("unmatched", List.of());
            return result;
        }

        // Không đọc được một trong hai danh mục thì dừng — tránh coi mọi dòng là "không khớp"
        Map<Long, String> oldCodeById = new HashMap<>();
        callMdService.getAllItem(companyId).stream()
                .filter(i -> i.getId() != null && i.getCode() != null)
                .forEach(i -> oldCodeById.putIfAbsent(i.getId(), i.getCode()));
        Map<String, ItemCatalogV2Service.Item> newByCode = itemCatalogV2.itemsByCode(companyId);
        if (oldCodeById.isEmpty() || newByCode.isEmpty()) {
            throw new BusinessException("Không đọc được danh mục hàng "
                    + (oldCodeById.isEmpty() ? "cũ (ebidding-md /item/all)" : "mới (md /v2/item/list)")
                    + ", dừng chuyển dữ liệu ngân hàng giá");
        }

        List<PriceBank> changed = new ArrayList<>();
        List<Map<String, Object>> unmatched = new ArrayList<>();
        for (PriceBank p : pending) {
            String code = oldCodeById.get(p.getItemId());
            ItemCatalogV2Service.Item target = code == null ? null : newByCode.get(code);
            if (target == null) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", p.getId());
                row.put("itemId", p.getItemId());
                row.put("itemCode", code);
                row.put("reason", code == null
                        ? "Không có trong danh mục cũ (hàng đã ngừng dùng hoặc đã xoá)"
                        : "Mã " + code + " không có trong danh mục mới");
                unmatched.add(row);
                continue;
            }
            p.setItemId(target.getId());
            p.setItemCatalog(PriceBank.ITEM_CATALOG_V2);
            changed.add(p);
        }
        if (!dryRun && !changed.isEmpty()) {
            priceBankRepository.saveAll(changed);
        }
        // Dòng đã bị sửa trên entity đang quản lý — chạy thử thì rollback, không thì dirty checking vẫn ghi khi commit
        if (dryRun) {
            ItemCatalogMigrationService.markRollbackOnly();
        }
        log.info("migrateItemIds cid={} dryRun={}: {} dòng chờ, {} chuyển, {} không khớp",
                companyId, dryRun, pending.size(), changed.size(), unmatched.size());
        result.put("migrated", changed.size());
        result.put("unmatched", unmatched);
        return result;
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
        dto.setMaterialPrice(priceBank.getMaterialPrice()); // Đơn giá vật tư
        dto.setMaterialTaxRate(priceBank.getMaterialTaxRate()); // Thuế suất vật tư %

        dto.setServicePrice(priceBank.getServicePrice()); // Đơn giá thi công/dịch vụ
        dto.setServiceTaxRate(priceBank.getServiceTaxRate()); // Thuế suất thi công/dịch vụ %
        dto.setZone(priceBank.getZone());
        dto.setSubCode(priceBank.getSubCode());
        return dto;
    }

    /**
     * Tìm kiếm các item IDs dựa vào search term
     */
    private List<Long> findItemIdsBySearchTerm(Long companyId, String searchTerm) {
        // price_bank.item_id theo danh mục hàng MD mới (bảng item) — xem ItemCatalogV2Service
        return new ArrayList<>(itemCatalogV2.searchIds(companyId, searchTerm));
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
            UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(this.masterDataUrl + "/vendor");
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
        Instant date = dateTime.toDate().toInstant(); // Chuyển DateTime của Aspose thành java.util.Date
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
            // Khớp enum_price_bank_source ở FE: 3 = contract (Giá hợp đồng), 4 = finalizedContract (Giá quyết toán HĐ)
            case "Giá hợp đồng":
                priceSource = 3;
                break;
            case "Giá quyết toán hợp đồng":
                priceSource = 4;
                break;
            case "Giá nhập kho":
                priceSource = 5;
                break;
        }
        return priceSource;
    }

    /** Mã hàng → id hàng MD mới (bảng item), chỉ hàng đang dùng. */
    private Map<String, Object> getItemId(Long cid, String uid) {
        Map<String, Object> out = new LinkedHashMap<>();
        getItem(cid, uid).forEach((code, item) -> out.put(code, ((ItemCatalogV2Service.Item) item).getId()));
        return out;
    }

    private Map<String, Object> getVendorId(Long cid, String uid) {
        //hang hoa dich vu
        List<VendorDto> vendorDtos = callMdService.getAllVendor(cid);

        return vendorDtos.stream()
                .collect(Collectors.toMap(
                        VendorDto::getCode,
                        VendorDto::getId,
                        (existing, replacement) -> existing // giữ lại bản ghi đầu tiên
                ));
    }

    private Map<String, Object> getUnitId(Long cid, String uid) {
        //hang hoa dich vu
        List<UnitDto> unitDtos = callMdService.getAllUnit(cid);

        return unitDtos.stream()
                .collect(Collectors.toMap(UnitDto::getUnitCode, UnitDto::getId));
    }

    /** Mã hàng → hàng MD mới (ItemCatalogV2Service.Item), chỉ hàng đang dùng. */
    private Map<String, Object> getItem(Long cid, String uid) {
        Map<String, Object> out = new LinkedHashMap<>();
        itemCatalogV2.listItems(cid, 1).stream()
                .filter(i -> i.getCode() != null && i.getId() != null)
                .forEach(i -> out.putIfAbsent(i.getCode(), i));
        return out;
    }



    private Map<String, Object> getCurrencyId(Long cid, String uid) {
        List<CurrencyDto> currencyDtos = callMdService.getAllCurrency(cid);

        return currencyDtos.stream()
                .filter(c -> c.getCode() != null) // loại bỏ currency có code null
                .collect(Collectors.toMap(
                        CurrencyDto::getCode,
                        CurrencyDto::getId,
                        (existing, replacement) -> existing // giữ giá trị đầu tiên nếu trùng key
                ));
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


    public ValidateImportExcel<ImportExcelPriceBank> validate(Long cid, String
            uid, List<ImportExcelPriceBank> request) {
        ValidateImportExcel<ImportExcelPriceBank> validatedList = new ValidateImportExcel<>();
        List<ImportExcelPriceBank> validList = new ArrayList<>();
        List<ImportExcelPriceBank> invalidList = new ArrayList<>();

        validatedList.setValidList(validList);
        validatedList.setInValidList(invalidList);

        if (!request.isEmpty()) {
            Map<String, Object> mapVendorCodeId = getVendorId(cid, uid);
            Map<String, Object> mapItemCodeId = getItemId(cid, uid);
//            Map<String, Object> mapUnitCodeId = getUnitId(cid, uid);
            Map<String, Object> mapCurrencyCodeId = getCurrencyId(cid, uid);
            Map<String, Object> mapItem = getItem(cid, uid);
            UnitNames unitNames = unitNameResolver.forCompany(cid);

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

                List<Integer> priceSource = List.of(1, 2, 3, 4, 5);
                if (!priceSource.contains(i.getPriceSource())) {
                    addFieldAndMessageError("priceSource", "Nguồn giá không hợp lệ.", fieldErrors, errorMessages);
                }

                ItemCatalogV2Service.Item dto = (ItemCatalogV2Service.Item) mapItem.get(i.getItemCode());
                if (dto != null) {
                    // unitCode của dòng import giữ id ĐVT như trước (hàng MD mới chỉ có mã ĐVT → tra id)
                    i.setUnitCode(unitNames.idOfCode(dto.getUnit()));
                }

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

    public ValidateImportExcel<ImportExcelPriceBank> importData(Long cid, String
            uid, List<ImportExcelPriceBank> request) {
        List<PriceBank> inserts = new ArrayList<>();

        ValidateImportExcel<ImportExcelPriceBank> validatedList = new ValidateImportExcel<>();
        List<ImportExcelPriceBank> validList = new ArrayList<>();
        List<ImportExcelPriceBank> invalidList = new ArrayList<>();

        validatedList.setValidList(validList);
        validatedList.setInValidList(invalidList);

        if (!request.isEmpty()) {
            Map<String, Object> mapVendorCodeId = getVendorId(cid, uid);
            Map<String, Object> mapItemCodeId = getItemId(cid, uid);
//            Map<String, Object> mapUnitCodeId = getUnitId(cid, uid);
            Map<String, Object> mapCurrencyCodeId = getCurrencyId(cid, uid);
//            Map<String, String> biddingPackageCodeId = getBiddingPackageId(cid, uid);
//            Map<String, Long> contractCodeId = getContractId(cid, uid);
            Map<String, Object> mapItem = getItem(cid, uid);
            UnitNames unitNames = unitNameResolver.forCompany(cid);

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

                List<Integer> priceSource = List.of(1, 2, 3, 4, 5);
                if (!priceSource.contains(i.getPriceSource())) {
                    addFieldAndMessageError("priceSource", "Nguồn giá không hợp lệ.", fieldErrors, errorMessages);
                }

                PriceBank insert = PriceBank.of(cid, uid, i);

                ItemCatalogV2Service.Item dto = (ItemCatalogV2Service.Item) mapItem.get(i.getItemCode());
                if (dto != null) {
                    String unitId = unitNames.idOfCode(dto.getUnit());
                    i.setUnitCode(unitId);
                    insert.setUnitId(unitId);
                }

                insert.setVendorId((String) mapVendorCodeId.get(i.getVendorCode()));
                insert.setItemId((Long) mapItemCodeId.get(i.getItemCode()));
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

    public CompareResponse buildCompareTableFull(CompareRequest compareRequest) {
        List<PriceBankDto> data = compareRequest.getData();
        Map<Long, BigDecimal> quantityMap = compareRequest.getQuantityMap();

        // =========================
        // 1. Lấy giá mới nhất theo item + vendor
        // =========================
        Map<String, PriceBankDto> latestMap = data.stream()
                .collect(Collectors.toMap(
                        p -> p.getItemId() + "_" + p.getVendorId(),
                        Function.identity(),
                        (p1, p2) -> p1.getEffectiveDate().isAfter(p2.getEffectiveDate()) ? p1 : p2
                ));

        List<PriceBankDto> latestData = new ArrayList<>(latestMap.values());

        // =========================
        // 2. Group theo item + build bảng
        // =========================
        Map<Long, List<PriceBankDto>> itemMap = latestData.stream()
                .collect(Collectors.groupingBy(PriceBankDto::getItemId));

        List<ItemCompareDto> items = new ArrayList<>();

        for (Map.Entry<Long, List<PriceBankDto>> entry : itemMap.entrySet()) {

            Long itemId = entry.getKey();
            List<PriceBankDto> prices = entry.getValue();

            BigDecimal quantity = quantityMap.getOrDefault(itemId, BigDecimal.ONE);

            ItemCompareDto itemDto = new ItemCompareDto();
            itemDto.setItemId(itemId);
            itemDto.setItemCode(prices.get(0).getItemCode());
            itemDto.setQuantity(quantity);

            List<VendorPriceDto> vendorPrices = new ArrayList<>();

            BigDecimal minPrice = null;
            String bestVendor = null;

            for (PriceBankDto p : prices) {

                VendorPriceDto v = new VendorPriceDto();
                v.setVendorId(p.getVendorId());
                v.setUnitPrice(p.getUnitPrice());

                BigDecimal total = p.getMaterialPrice().multiply(quantity);
                v.setTotalPrice(total);

                vendorPrices.add(v);

                // tìm giá tốt nhất
                if (minPrice == null || p.getMaterialPrice().compareTo(minPrice) < 0) {
                    minPrice = p.getMaterialPrice();
                    bestVendor = p.getVendorId();
                }
            }

            itemDto.setVendorPrices(vendorPrices);
            itemDto.setBestPrice(minPrice);
            itemDto.setBestVendor(bestVendor);

            items.add(itemDto);
        }

        // =========================
        // 3. Tính tổng theo vendor
        // =========================
        Map<String, BigDecimal> totalByVendor = new HashMap<>();

        for (ItemCompareDto item : items) {
            for (VendorPriceDto v : item.getVendorPrices()) {
                totalByVendor.merge(
                        v.getVendorId(),
                        v.getTotalPrice(),
                        BigDecimal::add
                );
            }
        }

        // =========================
        // Response
        // =========================
        CompareResponse response = new CompareResponse();
        response.setItems(items);
        response.setTotalByVendor(totalByVendor);

        return response;
    }
}