package com.xdp.service;

import com.xdp.dto.*;
import com.xdp.dto.dto_mapping_api.ItemOrginDto;
import com.xdp.dto.dto_mapping_api.OriginDto;
import com.xdp.dto.dto_mapping_api.PlaceOfOriginDto;
import com.xdp.dto.externalapi.ProjectDto;
import com.xdp.dto.externalapi.ZoneDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.tenant.TenantManager;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.*;
import com.xdp.process.ExcelHeader;
import com.xdp.process.ExcelRow;
import com.xdp.repository.*;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.excel_helper.ExcelUtils;
import com.xdp.utils.excel_helper.dto.ExcelHeaderChildDTO;
import com.xdp.utils.excel_helper.dto.ExcelHeaderDTO;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {
    @Value("${nspace.service.tenantVendor:ebiding-public-tenant}")
    public String tenantVendor;
    final BiddingPackageVendorRepository vendorRepository;
    final ProcurementRequestRepo procurementRequestRepo;
    final BiddingPackageRepository biddingPackageRepository;
    final MdService mdService;
    final CallMdService callMdService;
    final BiddingPackageService biddingPackageService;
    final BiddingEvaluationRepository biddingEvaluationRepository;
    final PurchaseRequisitionItemRepository purchaseRequisitionItemRepository;
    private final TenantManager tm;
    private final SystemConfigService systemConfigService;
    final BiddingPackageItemRepository biddingPackageItemRepository;
    final BiddingEvaluationItemRepository biddingEvaluationItemRepository;
    final PriceBankRepository priceBankRepository;
    final ProcurementPlanRepository procurementPlanRepository;
    final ProcurementPlanItemRepository procurementPlanItemRepository;
    final BudgetRepository budgetRepository;
    final ProcurementRequestItemRepo procurementRequestItemRepo;
     final BiddingPackageApprovalRepository biddingPackageApprovalRepository;
     final BiddingPackageApprovalItemRepo biddingPackageApprovalItemRepo;
     final BpApprovalProposeService bpApprovalProposeService;
    final BpApprovalVendorReportService bpApprovalVendorReportService;

    public ResponseEntity<?> exportVendorReport(Long cid, String uid, String biddingPackageCode, String type) throws Exception {
        List<BiddingPackageItem> packageItems = biddingPackageItemRepository.findByBiddingPackageCodeAndStatusOrderByItemNumberAsc(biddingPackageCode, Constants.ENTITY_ACTIVE);

        BiddingPackage biddingPackage = biddingPackageRepository.findByCodeAndCompanyId(biddingPackageCode, cid).orElse(null);

        assert biddingPackage != null;

        ProcurementRequest exist = procurementRequestRepo.findByPrCode(biddingPackage.getDivisionRefNos()).orElseThrow(() -> new BusinessException("procurement-request-not-found"));
        List<ProjectDto> projects = mdService.getAllProject(cid);
        List<VendorRatingDto> vendorRatings = callMdService.getAllVendorRating(cid, uid);

        Map<Long, ProjectDto> projectMap = projects.stream()
                .collect(Collectors.toMap(ProjectDto::getId, project -> project));

        Map<Long, VendorRatingDto> ratingMap = vendorRatings.stream()
                .collect(Collectors.toMap(VendorRatingDto::getId, Function.identity()));

        List<BiddingPackageVendor> vendors = vendorRepository.getVendorReport(biddingPackage.getDivisionRefNos());
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("export_/exportVendor.xlsx");
        if (inputStream == null) {
            throw new FileNotFoundException("File not found: print_/exportVendor.xlsx");
        }
        AtomicInteger rowIndex = new AtomicInteger(1);
        List<ExcelRow> excelRows = new ArrayList<>();
        if(vendors != null && vendors.size() > 0){
           excelRows = vendors
                    .stream()
                    .map(dto -> {
                        //Truyền data vào từng dòng
                        Map<String, Object> rowData = new LinkedHashMap<>();
                        rowData.put("stt", rowIndex.getAndIncrement());
                        rowData.put("name", dto.getFormalName() == null ? "" : dto.getFormalName());
                        rowData.put("address", dto.getAddress() == null ? "" : dto.getAddress());
                        rowData.put("representative", dto.getRepresentative() == null ? "" : dto.getRepresentative());
                        rowData.put("phoneNumber", dto.getPhoneNumber() == null ? "" : dto.getPhoneNumber());
                        rowData.put("email", dto.getEmail() == null ? "" : dto.getEmail());
                        if (dto.getVendorRatingId() != null) {
                            VendorRatingDto ratingDto = ratingMap.get(dto.getVendorRatingId());
                            rowData.put("rating", ratingDto.getCode() == null ? "" : ratingDto.getCode());

                        }
                        rowData.put("selectionReason", dto.getSelectionReason() == null ? "" : dto.getSelectionReason());
                        ExcelRow excelRow = new ExcelRow();
                        excelRow.setData(rowData);
                        return excelRow;
                    })
                    .collect(Collectors.toList());
        }
        Map<String, Object> rowData = new LinkedHashMap<>();
        ExcelRow excelLastRow = new ExcelRow();
        excelLastRow.setData(rowData);
        excelRows.add(excelLastRow);

        List<ExcelHeader> excelHeaders = renderExcelHeaderReportDetail();

        Map<String, Object> listDataFieldsTemplate = new HashMap<>();
        if (exist != null) {
            listDataFieldsTemplate.put("projectName", projectMap.get(exist.getProjectId()) == null ? "" : projectMap.get(exist.getProjectId()).getName());
            listDataFieldsTemplate.put("phase", exist.getPhase() == null ? "" : exist.getPhase());
            listDataFieldsTemplate.put("product", exist.getProduct() == null ? "" : exist.getProduct());
            listDataFieldsTemplate.put("projectCategory", exist.getProjectCategory() == null ? "" : exist.getProjectCategory());
            listDataFieldsTemplate.put("goodsAndServices", "");
        }

        return ExcelUtils.processExportData(inputStream, listDataFieldsTemplate, excelHeaders, excelRows, type);
    }

    protected List<ExcelHeader> renderExcelHeaderReportDetail() {
        Map<String, ExcelHeaderDTO> renderHeaderExcel = new LinkedHashMap<>();

        Map<String, Object> styleAlignCenter = new HashMap<>();
        styleAlignCenter.put("align", "center");

        renderHeaderExcel.put("stt", new ExcelHeaderDTO("STT", styleAlignCenter));
        renderHeaderExcel.put("name", new ExcelHeaderDTO("Tên nhà thầu", styleAlignCenter));
        renderHeaderExcel.put("address", new ExcelHeaderDTO("Điạ chỉ", styleAlignCenter));
        renderHeaderExcel.put("representative", new ExcelHeaderDTO("Người liên hệ", styleAlignCenter));
        renderHeaderExcel.put("role", new ExcelHeaderDTO("Chức vụ", styleAlignCenter));
        renderHeaderExcel.put("phoneNumber", new ExcelHeaderDTO("Số điện thoại", styleAlignCenter));
        renderHeaderExcel.put("email", new ExcelHeaderDTO("Email", styleAlignCenter));
        renderHeaderExcel.put("rating", new ExcelHeaderDTO("Đánh giá", styleAlignCenter));
        renderHeaderExcel.put("selectionReason", new ExcelHeaderDTO("Lí do lựa chọn thầu", styleAlignCenter));

        return ExcelUtils.convertToHeaders(renderHeaderExcel);
    }

    public Map<String, Object> exportBiddingPackageComparePrice(Long cid, String uid, String biddingPackageCode) throws Exception {
        BiddingPackageDto exist = biddingPackageService.findOneDetail(cid, biddingPackageCode, null);

        List<BiddingPackageItem> packageItems = biddingPackageItemRepository.findByBiddingPackageCodeAndStatusOrderByItemNumberAsc
                (biddingPackageCode, com.xdp.lib.utils.Constants.ENTITY_ACTIVE);

        var mdItems = mdService.getAllItems(cid);
        List<BiddingPackageItemDto> biddingPackageItemDtos = MapperUtils.map(packageItems,
                BiddingPackageItemDto.class);

        //        Pageable _pageable = PageRequest.of(0, 1000);
        List<String> prItemIds = packageItems.stream().map(BiddingPackageItem::getPrItemId).collect(Collectors.toList());

        List<PurchaseRequisitionItemInterface> prItemPage = purchaseRequisitionItemRepository.findAvailablePrItemLimit(
                cid, prItemIds);

        HashMap<String, BigDecimal> prItemKeyQuantitys = new HashMap<>();
        prItemPage.forEach(map -> {
            prItemKeyQuantitys.put(String.valueOf(map.getId()), map.getQuantity());
        });
        var itemIds = new ArrayList<Long>();
        for (BiddingPackageItemDto item : biddingPackageItemDtos) {
            var mdItem = mdItems.stream().filter(o -> o.getCode().equals(item.getMaterialCode())).findFirst().orElse(null);
            if (mdItem != null) {
                itemIds.add(mdItem.getId());
            }
        }

        var priceBanks = priceBankRepository.findAllByCompanyIdAndItemIdInAndStatus(cid, itemIds, Constants.ENTITY_ACTIVE);
        biddingPackageItemDtos.forEach(item -> {
            if (prItemKeyQuantitys.containsKey(item.getPrItemId())) {
                item.setMaxQuantity(prItemKeyQuantitys.get(item.getPrItemId()).add(item.getQuantity()));
            }
        });


//        List<PurchaseRequisitionItem> existItems = purchaseRequisitionItemRepository.findByCompanyIdAndPurchaseRequisitionIdAndStatusOrderByItemNumberAsc
//                (cid, biddingPackageCode, Constants.ENTITY_ACTIVE);
//        List<PurchaseRequisitionItemDto> dtos = MapperUtils.map(existItems, PurchaseRequisitionItemDto.class);
//        List<PurchaseRequisitionItemDto> items = new ArrayList<>();
//        for (PurchaseRequisitionItemDto dto : dtos){
//            dto.setMaterialCode(dto.getMaterialCode().replaceFirst("^0+(?!$)", ""));
//            items.add(dto);
//        }

        List<String> prs = Arrays.stream(exist.getPrNumbers().split(",")).toList();
        List<ProcurementRequest> proRequests = procurementRequestRepo.findByCompanyIdAndPrCodeInAndStatus(cid, prs, Constants.ENTITY_ACTIVE);
        List<Long> zoneIds = proRequests.stream().map(o -> o.getProjectZone()).collect(Collectors.toList());
        zoneIds.removeIf(Objects::isNull);
        var projects = mdService.getAllProject(cid);
        List<ZoneDto> projectZones = mdService.getAllZone(cid, zoneIds);
        List<ProcurementRequestDto> procurementRequestDto = new ArrayList<>();
        for (ProcurementRequest item : proRequests) {
            var dto = item.toDto(ProcurementRequestDto.class);
            if (item.getProjectId() != null) {
                var project = projects.stream().filter(o -> o.getId().equals(item.getProjectId())).findFirst().orElse(null);
                dto.setProject(project);
            }
            if (item.getProjectZone() != null) {
                var zone = projectZones.stream().filter(o -> o.getId().equals(item.getProjectZone())).findFirst().orElse(null);
                dto.setZone(zone);
            }
            procurementRequestDto.add(dto);
        }

        switchTenant(tenantVendor);
        cid = systemConfigService.getSourceCompanyConfig(cid, "system");

        List<BiddingEvaluation> biddingEvaluations = biddingEvaluationRepository.findByCompanyIdAndBiddingPackageCodeAndStatus(cid, biddingPackageCode, Constants.ENTITY_ACTIVE);
        List<BiddingEvaluationDto> _biddingEvaluations = new ArrayList<>();
        var vendors = mdService.listVendor(cid);

        var biddingEvaluationIds = biddingEvaluations.stream().map(o -> o.getId()).collect(Collectors.toList());
        var biddingEvaluationItems = biddingEvaluationItemRepository.findByCompanyIdAndBiddingEvaluationIdInAndStatus(cid, biddingEvaluationIds, Constants.ENTITY_ACTIVE);
        for (BiddingEvaluation item : biddingEvaluations) {
            var dto = item.toDto(BiddingEvaluationDto.class);
            if (item.getVendorCode() != null) {
                var vendor = vendors.stream().filter(o ->o.getCode() != null && o.getCode().equals(item.getVendorCode())).findFirst().orElse(null);
                dto.setVendor(vendor);
            }
            var bidEvItems = biddingEvaluationItems.stream().filter(o -> o.getBiddingEvaluationId().equals(item.getId())).collect(Collectors.toList());
            dto.setItems(bidEvItems.stream().map(o -> o.toDto(BiddingEvaluationItemDto.class)).collect(Collectors.toList()));
            _biddingEvaluations.add(dto);
        }

        var priceBankDtos = priceBanks.stream().map(o -> o.toDto(PriceBankDto.class)).collect(Collectors.toList());
        priceBankDtos.forEach(item -> {
            var mdItem = mdItems.stream().filter(o -> o.getId().equals(item.getItemId())).findFirst().orElse(null);
            if (mdItem != null) {
                item.setItemCode(mdItem.getCode());
            }
        });


        Map<String, Object> rowData = new LinkedHashMap<>();
        rowData.put("biddingPackage", exist);
        rowData.put("items", biddingPackageItemDtos);
        rowData.put("procurementRequests", procurementRequestDto);
        rowData.put("biddingEvaluations", _biddingEvaluations);
        rowData.put("priceBanks", priceBankDtos);
        return rowData;
    }

    public void switchTenant(String tenant) {
        for (Object t : tm.getTenantList()) {
            if (t.toString().equals(tenantVendor)) {
                tm.getCurrentTenant().set(tenantVendor);
                break;
            }
        }
    }

    public ProcurementPlanDto exportProcurementPlan(Long cid, String uid, Long id) {
        ProcurementPlan entity = procurementPlanRepository.findByIdAndCompanyId(id, cid)
                .orElseThrow(() -> new ResourceNotFoundException("ProcurementPlan not found with id: " + id));

        List<ProcurementPlanItem> listProcurementPlanItem = procurementPlanItemRepository.findAllByProcurementPlanId(entity.getId());

        List<Budget> listBudget = budgetRepository.findAllByTransactionTimeContainingAndVendorCode(entity.getYear() + "", entity.getDepartmentCode());
        var items = listProcurementPlanItem.stream().map(o -> o.toDto(ProcurementPlanItemDto.class)).collect(Collectors.toList());

        var mdItems = mdService.getAllItems(cid);
        List<Long> orgIds = new ArrayList<>();
        orgIds.add(entity.getOrganizationId());
        var mdOrgs = mdService.listOrg(cid, orgIds);
        var org = mdOrgs.stream().filter(o -> o.getId().equals(entity.getOrganizationId())).findFirst().orElse(null);

        var mdUnits = mdService.listUnit(cid);
        var mdItemGroups = mdService.listItemGroup(cid);

        var itemIds = items.stream().map(o -> o.getItemId()).collect(Collectors.toList());
        var priceBanks = priceBankRepository.findAllByCompanyIdAndItemIdInAndStatus(cid, itemIds, Constants.ENTITY_ACTIVE);

        items.forEach(item -> {
            if (item.getItemId() != null) {
                var itemDto = mdItems.stream().filter(o -> o.getId().equals(item.getItemId())).findFirst().orElse(null);
                if (itemDto.getUnitId() != null) {
                    var unit = mdUnits.stream().filter(o -> o.getId().equals(itemDto.getUnitId())).findFirst().orElse(null);
                    if (unit != null) {
                        itemDto.setUnitName(unit.getUnitName());
                    }
                }

                if (itemDto.getItemGroupId() != null) {
                    var itemGroup = mdItemGroups.stream().filter(o -> o.getId().equals(itemDto.getItemGroupId())).findFirst().orElse(null);
                    if (itemGroup != null) {
                        itemDto.setUnitName(itemGroup.getName());
                    }
                }

                var priceBank = priceBanks.stream().filter(o -> o.getItemId().equals(item.getItemId())).findFirst().orElse(null);
                if (priceBank != null) {
                    item.setUnitPrice(priceBank.getUnitPrice());
                    item.setMaterialPrice(priceBank.getMaterialPrice());
                }

                item.setItem(itemDto);
            }

        });

        var rs = entity.toDto(entity, items, listBudget);
        if (org != null) {
            rs.setOrganizationName(rs.getOrganizationName());
        }

        return rs;
    }


    public ProcurementRequestDto exportProcurementRequest(Long cid, String uid, Long id) {
        var entity = procurementRequestRepo.findById(id).orElseThrow(
                () -> new RuntimeException("Procurement Request not found with id: " + id)
        );
        var listItem = procurementRequestItemRepo.findAllByProcurementRequestId(id);
        var items = listItem.stream().map(o -> o.toDto(ProcurementRequestItemDto.class)).collect(Collectors.toList());

        var mdItems = mdService.getAllItems(cid);
        var mdUnits = mdService.listUnit(cid);
        var mdItemGroups = mdService.listItemGroup(cid);

        List<Long> zoneIds = new ArrayList<>();
        if (entity.getProjectZone() != null) {
            zoneIds.add(entity.getProjectZone());
        }
        var projects = mdService.getAllProject(cid);
        List<ZoneDto> projectZones = mdService.getAllZone(cid, zoneIds);

        List<Long> itemIds = new ArrayList<>();
        items.forEach(item -> {

            var mdItem = mdItems.stream().filter(o -> o.getCode().equals(item.getItemCode())).findFirst().orElse(null);
            if (mdItem != null) {
                itemIds.add(mdItem.getId());
                item.setItemId(mdItem.getId());
            }
        });

        var priceBanks = priceBankRepository.findAllByCompanyIdAndItemIdInAndStatus(cid, itemIds, Constants.ENTITY_ACTIVE);

        items.forEach(item -> {
            if (item.getItemId() != null) {
                var itemDto = mdItems.stream().filter(o -> o.getId().equals(item.getItemId())).findFirst().orElse(null);
                if (itemDto.getUnitId() != null) {
                    var unit = mdUnits.stream().filter(o -> o.getId().equals(itemDto.getUnitId())).findFirst().orElse(null);
                    if (unit != null) {
                        itemDto.setUnitName(unit.getUnitName());
                    }
                }

                if (itemDto.getItemGroupId() != null) {
                    var itemGroup = mdItemGroups.stream().filter(o -> o.getId().equals(itemDto.getItemGroupId())).findFirst().orElse(null);
                    if (itemGroup != null) {
                        itemDto.setUnitName(itemGroup.getName());
                    }
                }

                var priceBank = priceBanks.stream().filter(o -> o.getItemId().equals(item.getItemId())).findFirst().orElse(null);
                if (priceBank != null) {
                    item.setPriceBank(priceBank.toDto(PriceBankDto.class));
                }

                item.setItem(itemDto);
            }

        });

        var rs = entity.toDto(entity, items, null);
        if (rs.getProjectId() != null) {
            var project = projects.stream().filter(o -> o.getId().equals(rs.getProjectId())).findFirst().orElse(null);
            rs.setProject(project);
        }
        if (rs.getProjectZone() != null) {
            var zone = projectZones.stream().filter(o -> o.getId().equals(rs.getProjectZone())).findFirst().orElse(null);
            rs.setZone(zone);
        }
        return rs;
    }

    public BpApprovalDto exportBiddingPackageApproval(Long cid, String uid, Long id) {
        Optional<BiddingPackageApproval> biddingPackageApproval = biddingPackageApprovalRepository.findByCompanyIdAndIdAndStatus
                (cid, id, Constants.ENTITY_ACTIVE);
        if (biddingPackageApproval.isEmpty()) {
            throw new BusinessException("bidding_package_approval_not_found");
        }
        BpApprovalDto dto = biddingPackageApproval.get().toDto(BpApprovalDto.class);
        List<BiddingPackageItem> packageItems = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCodeAndStatus
                (cid, dto.getBiddingPackageCode(), com.xdp.lib.utils.Constants.ENTITY_ACTIVE);
        var packageItemsDto = packageItems.stream().map(o -> o.toDto(BiddingPackageItemDto.class)).collect(Collectors.toList());
        dto.setBiddingPackageItems(packageItemsDto);
        var vendors = mdService.listVendor(cid);
        VendorDto vendor = null;
        BiddingEvaluation biddingEvaluation = null;
        if (dto.getVendorId() != null) {
            vendor = vendors.stream().filter(o -> o.getId().equals(dto.getVendorId())).findFirst().orElse(null);
            if (vendor != null) {
                biddingEvaluation = biddingEvaluationRepository.findByCompanyIdAndBiddingPackageCodeAndVendorCodeAndStatus(cid, dto.getBiddingPackageCode(), vendor.getCode(), Constants.ENTITY_ACTIVE).orElse(null);
            }
        }

        BiddingEvaluationDto biddingEvaluationDto = null;
        if (biddingEvaluation != null) {
            biddingEvaluationDto = biddingEvaluation.toDto(BiddingEvaluationDto.class);
            var biddingEvaluationItems = biddingEvaluationItemRepository.findByCompanyIdAndBiddingEvaluationIdAndStatus(cid, biddingEvaluationDto.getId(), Constants.ENTITY_ACTIVE);
            biddingEvaluationDto.setItems(biddingEvaluationItems.stream().map(o -> o.toDto(BiddingEvaluationItemDto.class)).collect(Collectors.toList()));
        }
        List<BpApprovalPropose> proposes = bpApprovalProposeService.findByBpApproval(cid, id);
        if (proposes != null && proposes.size() > 0) {
            dto.setProposes(proposes);
        }
//        List<BpApprovalVendorReportDto> vendorReportDtos = bpApprovalVendorReportService.filterByBpApproval(cid, id);
//        dto.setVendorReports(vendorReportDtos);
        List<BiddingPackageApprovalItem> items = biddingPackageApprovalItemRepo.findByBiddingPackageApprovalId(id);
        var itemDtos = items.stream().map(o -> o.toDto(BiddingPackageApprovalItemDto.class)).collect(Collectors.toList());
        var mdItems = mdService.getAllItems(cid);
        var mdUnits = mdService.listUnit(cid);
        itemDtos.forEach(item -> {
            var mdItem = mdItems.stream().filter(o -> o.getId().equals(item.getItemId())).findFirst().orElse(null);
            if (mdItem != null) {

                var unit = mdUnits.stream().filter(o -> o.getId().equals(mdItem.getUnitId())).findFirst().orElse(null);
                if (unit != null) {
                    mdItem.setUnitName(unit.getUnitCode());
                }
                item.setItem(mdItem);
            }
        });
        dto.setItems(items);
        var request = procurementRequestRepo.findByCompanyIdAndPrCode(cid, dto.getPrCode()).orElse(null);


        if (request != null) {
            var listItem = procurementRequestItemRepo.findAllByProcurementRequestId(request.getId());
            var requestItem = listItem.stream().map(o -> o.toDto(ProcurementRequestItemDto.class)).collect(Collectors.toList());
            requestItem.forEach(item -> {

                var mdItem = mdItems.stream().filter(o -> o.getCode().equals(item.getItemCode())).findFirst().orElse(null);
                if (mdItem != null) {
                    item.setItem(mdItem);
                }
            });

            var requestDto = request.toDto(ProcurementRequestDto.class);
            requestDto.setListProcurementRequestItem(requestItem);

            List<Long> zoneIds = new ArrayList<>();
            if (requestDto.getProjectZone() != null) {
                zoneIds.add(requestDto.getProjectZone());
            }
            var projects = mdService.getAllProject(cid);
            List<ZoneDto> projectZones = mdService.getAllZone(cid, zoneIds);
            if (requestDto.getProjectId() != null) {
                var project = projects.stream().filter(o -> o.getId().equals(requestDto.getProjectId())).findFirst().orElse(null);
                requestDto.setProject(project);
            }
            if (requestDto.getProjectZone() != null) {
                var zone = projectZones.stream().filter(o -> o.getId().equals(requestDto.getProjectZone())).findFirst().orElse(null);
                requestDto.setZone(zone);
            }
            dto.setProcurementRequest(requestDto);
        }

        dto.setBiddingEvaluation(biddingEvaluationDto);
        return dto;
    }
    /**
     * Báo cáo dự toán khối lượng - BOQ mời thầu / gói thầu
     */

    public ResponseEntity<?> exportBOQBiddingPackage(Long cid, String biddingPackageCode, String type) throws Exception {
        List<BiddingPackageItem> packageItems = biddingPackageItemRepository.findByBiddingPackageCodeAndStatusOrderByItemNumberAsc(biddingPackageCode, Constants.ENTITY_ACTIVE);

        BiddingPackage biddingPackage = biddingPackageRepository.findByCodeAndCompanyId(biddingPackageCode, cid).orElseThrow(
                ()-> new BusinessException("Can-not-find-bidding-package"));

        assert biddingPackage != null;

        ProcurementRequest procurementRequest = procurementRequestRepo.findByPrCode(biddingPackage.getDivisionRefNos()).orElseThrow(
                ()-> new BusinessException("Can-not-find-procurement-request"));

        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("export_/boq_bidding_package.xlsx");
        if (inputStream == null) {
            throw new FileNotFoundException("File not found: print_/boq_bidding_package.xlsx");
        }

        // lấy danh sách hàng hoá dịch vụ bên md
        List<ItemDto> itemMD = callMdService.getAllItem(cid);
        List<ProjectDto> projects = mdService.getAllProject(cid);
        List<OriginDto> originMd = callMdService.getAllOrigin(cid);
        List<PlaceOfOriginDto> placeOfOriginMd = callMdService.getAllPlaceOfOrigin(cid);

        Map<Long, ProjectDto> projectMap = projects.stream()
                .collect(Collectors.toMap(ProjectDto::getId, project -> project));

        Map<Long, OriginDto> originMap = originMd.stream()
                .collect(Collectors.toMap(OriginDto::getId, Function.identity()));

        Map<Long, PlaceOfOriginDto> placeOfOriginMap = placeOfOriginMd.stream()
                .collect(Collectors.toMap(PlaceOfOriginDto::getId, Function.identity()));

        Set<String> materialCodes = packageItems.stream().map(BiddingPackageItem::getMaterialCode).collect(Collectors.toSet());

        //Lọc ra hàng hoá dịch vụ ứng với gói thầu (BiddingPackageItem)
        List<ItemDto> itemInBiddingPackage = itemMD.stream().filter(ele -> materialCodes.contains(ele.getCode())).toList();

        // taạo map có key là itemCode
        Map<String, ItemDto> itemMap = itemInBiddingPackage.stream().collect(Collectors.toMap(ItemDto::getCode, Function.identity()));

        AtomicInteger rowIndex = new AtomicInteger(1);
        List<ExcelRow> excelRows = packageItems
                .stream()
                .map(pi -> {
                    Map<String, Object> rowData = new LinkedHashMap<>();

                    ItemDto info = itemMap.get(pi.getMaterialCode());
                    if(info != null) {
                        //Truyền data vào từng dòng
                        rowData.put("stt", rowIndex.getAndIncrement());
                        rowData.put("materialCode", info.getCode() == null ? "" : info.getCode());
                        rowData.put("materialName", info.getName() == null ? "" : info.getName());
                        //Lấy ra list thông số kĩ thuật
                        if (!(info.getItemDetails() == null) && !info.getItemDetails().isEmpty()) {
                            List<ItemDetailDto> specifications = info.getItemDetails();
                            rowData.put("specifications", (specifications.get(0).getIndicator() == null ? "" : specifications.get(0).getIndicator())
                                    + ": " + (specifications.get(0).getValue() == null ? "" : specifications.get(0).getValue()));
                        } else {
                            rowData.put("specifications", "");
                        }
                        rowData.put("unit", pi.getUnit() == null ? "" : pi.getUnit());
                        rowData.put("weight", pi.getQuantity() == null ? "" : pi.getQuantity());
                        //Lấy ra danh sách nguồn gốc xuất xứ
                        if (!(info.getItemOrginDtos() == null) && !info.getItemOrginDtos().isEmpty()) {
                            List<ItemOrginDto> madeIn = info.getItemOrginDtos();

                            // lấy giá trị đầu tiên
                            ItemOrginDto itemOrginDto = madeIn.get(0);
                            if (itemOrginDto.getOriginId() == null) {
                                rowData.put("madeIn1", "");
                            } else {
                                OriginDto origin = originMap.get(itemOrginDto.getOriginId());
                                rowData.put("madeIn1", origin.getName() == null ? "" : origin.getName());
                            }

                            if (itemOrginDto.getPlaceOfOriginId() == null) {
                                rowData.put("brand", "");
                                rowData.put("brandGroup", "");
                            } else {
                                PlaceOfOriginDto placeOfOrigin = placeOfOriginMap.get(itemOrginDto.getPlaceOfOriginId());
                                rowData.put("brand", placeOfOrigin.getName() == null ? "" : placeOfOrigin.getName());
                                rowData.put("brandGroup", placeOfOrigin.getName() == null ? "" : placeOfOrigin.getName());
                            }
                        } else {
                            rowData.put("brand", "");
                            rowData.put("madeIn1", "");
                            rowData.put("model", "");
                            rowData.put("brandGroup", "");
                        }
                    }

                    ExcelRow excelRow = new ExcelRow();
                    excelRow.setData(rowData);
                    return excelRow;
                })
                .collect(Collectors.toList());
        List<ExcelHeader> excelHeaders = renderExcelHeaderReportDetailBOQBiddingPackage();

        Map<String, Object> rowData = new LinkedHashMap<>();
        ExcelRow excelLastRow = new ExcelRow();
        excelLastRow.setData(rowData);
        excelRows.add(excelLastRow);
        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
        String openDate = "";
        if (biddingPackage.getOpenTime() != null) {
            openDate = format.format(biddingPackage.getOpenTime());
        }

        String closeDate = "";
        if (biddingPackage.getOpenTime() != null) {
            closeDate = format.format(biddingPackage.getCloseTime());
        }

        Map<String, Object> listDataFieldsTemplate = new HashMap<>();
        listDataFieldsTemplate.put("prCode", procurementRequest.getPrCode() == null ? "" : procurementRequest.getPrCode());
        listDataFieldsTemplate.put("projectName", projectMap.get(procurementRequest.getProjectId()) == null ? "" : projectMap.get(procurementRequest.getProjectId()).getName());
        listDataFieldsTemplate.put("product", procurementRequest.getProduct() == null ? "" : procurementRequest.getProduct());
        listDataFieldsTemplate.put("projectCategory", procurementRequest.getProjectCategory() == null ? "" : procurementRequest.getProjectCategory());
        listDataFieldsTemplate.put("bpCode", biddingPackage.getCode() == null ? "" : biddingPackage.getCode());
        listDataFieldsTemplate.put("bpName", biddingPackage.getName() == null ? "" : biddingPackage.getName());
        listDataFieldsTemplate.put("openDate", openDate);
        listDataFieldsTemplate.put("closeDate", closeDate);
        return ExcelUtils.processExportData(inputStream, listDataFieldsTemplate, excelHeaders, excelRows, type);
    }

    protected List<ExcelHeader> renderExcelHeaderReportDetailBOQBiddingPackage() {
        Map<String, ExcelHeaderDTO> renderHeaderExcel = new LinkedHashMap<>();

        Map<String, Object> styleAlignCenter = new HashMap<>();
        styleAlignCenter.put("align", "center");

        renderHeaderExcel.put("STT", new ExcelHeaderDTO("STT", styleAlignCenter));
        renderHeaderExcel.put("taskItem", new ExcelHeaderDTO("HẠNG MỤC CÔNG VIỆC", styleAlignCenter));
        renderHeaderExcel.put("zone", new ExcelHeaderDTO("KHU VỰC", styleAlignCenter));
        renderHeaderExcel.put("materialCode", new ExcelHeaderDTO("MÃ HÀNG", styleAlignCenter));
        renderHeaderExcel.put("materialName", new ExcelHeaderDTO("TÊN HÀNG", styleAlignCenter));
        renderHeaderExcel.put("specifications", new ExcelHeaderDTO("THÔNG SỐ KĨ THUẬT", styleAlignCenter));
        renderHeaderExcel.put("brandGroup", new ExcelHeaderDTO("NHÓM THƯƠNG HIỆU TƯƠNG ĐƯƠNG", styleAlignCenter));
        renderHeaderExcel.put("madeIn1", new ExcelHeaderDTO("XUẤT XỨ", styleAlignCenter));
        renderHeaderExcel.put("unit", new ExcelHeaderDTO("ĐƠN VỊ TÍNH", styleAlignCenter));
        renderHeaderExcel.put("weight", new ExcelHeaderDTO("KHỐI LƯỢNG", styleAlignCenter));

        renderHeaderExcel.put("brand", new ExcelHeaderDTO("THƯƠNG HIỆU", styleAlignCenter));
        renderHeaderExcel.put("madeIn2", new ExcelHeaderDTO("XUẤT XỨ", styleAlignCenter));
        renderHeaderExcel.put("model", new ExcelHeaderDTO("MODEL SẢN PHẨM", styleAlignCenter));

        List<ExcelHeaderChildDTO> childrenOfRate = List.of(new ExcelHeaderChildDTO("materialOfRate", "Vật tư", styleAlignCenter),
                new ExcelHeaderChildDTO("serviceOfRate", "THI CÔNG / DỊCH VỤ", styleAlignCenter),
                new ExcelHeaderChildDTO("cost", "Đơn giá", styleAlignCenter));
        renderHeaderExcel.put("rate ", new ExcelHeaderDTO("ĐƠN GIÁ", childrenOfRate, styleAlignCenter));

        List<ExcelHeaderChildDTO> childrenOfTotal = List.of(new ExcelHeaderChildDTO("materialOfTotal", "Vật tư", styleAlignCenter),
                new ExcelHeaderChildDTO("serviceOfTotal", "THI CÔNG / DỊCH VỤ", styleAlignCenter),
                new ExcelHeaderChildDTO("costOfTotal", "THÀNH TIỀN", styleAlignCenter));
        renderHeaderExcel.put("total", new ExcelHeaderDTO("THÀNH TIỀN", childrenOfTotal, styleAlignCenter));

        renderHeaderExcel.put("note", new ExcelHeaderDTO("GHI CHÚ", styleAlignCenter));

        return ExcelUtils.convertToHeaders(renderHeaderExcel);
    }
}

