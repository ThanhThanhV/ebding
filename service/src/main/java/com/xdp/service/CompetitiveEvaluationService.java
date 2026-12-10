package com.xdp.service;

import com.xdp.dto.CompetitiveEvaluationDto;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.MapUtils;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.xdp.lib.utils.Constants.ENTITY_ACTIVE;

@Service
@RequiredArgsConstructor
public class CompetitiveEvaluationService {

    private final CompetitiveEvaluationRepository repository;
    private final CompetitiveEvaluationItemRepository itemRepository;
    private final CompetitiveEvaluationCriteriaRepository criteriaRepository;
    private final CompetitiveEvaluationResultRepository resultRepository;
    private final CompetitiveEvaluationSelectionRepository selectionRepository;
    private final WorkflowService workflowService;
    private final BiddingPackageRepository biddingPackageRepository;
    private final BiddingPackageItemRepository biddingPackageItemRepository;
    private final VendorSelectionPlanRepository vendorSelectionPlanRepository;
    private final CompetitiveQuotationRepository competitiveQuotationRepository;
    private final BiddingPackageVendorRepository biddingPackageVendorRepository;

    /** Lazy: tránh vòng phụ thuộc bean; chỉ dùng khi đánh giá được duyệt. */
    @org.springframework.beans.factory.annotation.Autowired
    @org.springframework.context.annotation.Lazy
    private PriceBankSyncService priceBankSyncService;

    public Page<CompetitiveEvaluation> filter(Long cid, String query, String biddingPackageCode, String fromDate, String toDate, Pageable pageable) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String q = (query == null || query.isBlank()) ? null : query.trim().toLowerCase();
            String bp = (biddingPackageCode == null || biddingPackageCode.isBlank()) ? null : biddingPackageCode.trim();
            Instant from = fromDate != null && !fromDate.isBlank() ? sdf.parse(fromDate.substring(0, 10)).toInstant() : null;
            Instant to = toDate != null && !toDate.isBlank() ? sdf.parse(toDate.substring(0, 10)).toInstant() : null;
            return repository.filter(cid, q, bp, from, to, pageable);
        } catch (Exception e) {
            return repository.filter(cid, query, biddingPackageCode, null, null, pageable);
        }
    }

    public CompetitiveEvaluationDto findOne(Long cid, Long id) {
        CompetitiveEvaluation entity = repository.findByIdAndCompanyId(id, cid)
                .orElseThrow(() -> new BusinessException("Không tìm thấy đánh giá id: " + id));
        CompetitiveEvaluationDto competitiveEvaluationDto = toDto(cid, entity);
        competitiveEvaluationDto.buildConfigWorkflow();
        return competitiveEvaluationDto;
    }

    @Transactional
    public CompetitiveEvaluationDto create(Long cid, String uid, CompetitiveEvaluationDto dto) {
        if (repository.existsByCodeAndCompanyId(dto.getCode(), cid)) {
            throw new BusinessException("Mã đánh giá đã tồn tại: " + dto.getCode());
        }
        CompetitiveEvaluation entity = CompetitiveEvaluation.builder()
                .companyId(cid)
                .createBy(uid)
                .createDate(Instant.now())
                .updateBy(uid)
                .modifiedDate(Instant.now())
                .status(1)
                .code(dto.getCode())
                .name(dto.getName())
                .biddingPackageCode(dto.getBiddingPackageCode())
                .biddingPackageName(dto.getBiddingPackageName())
                .description(dto.getDescription())
                .unitPrice(dto.getUnitPrice())
                .totalPrice(dto.getTotalPrice())
                .state("PENDING")
                .build();
        entity = repository.save(entity);
        saveChildren(cid, uid, entity.getId(), dto);

        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                CompetitiveEvaluation.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(entity).getMap());

        workflowService.startRequest(
                RequestContext.of(cid, uid),
                entity.getId(),
                entityName,
                entityName,
                entity.getName(),
                variables
        );
        return toDto(cid, entity);
    }

    @Transactional
    public CompetitiveEvaluationDto update(Long cid, String uid, Long id, CompetitiveEvaluationDto dto) {
        CompetitiveEvaluation entity = repository.findByIdAndCompanyId(id, cid)
                .orElseThrow(() -> new BusinessException("Không tìm thấy đánh giá id: " + id));
        entity.setName(dto.getName());
        entity.setBiddingPackageCode(dto.getBiddingPackageCode());
        entity.setBiddingPackageName(dto.getBiddingPackageName());
        entity.setUpdateBy(uid);
        entity.setModifiedDate(Instant.now());
        repository.save(entity);

        itemRepository.deleteAllByEvaluationIdAndCompanyId(id, cid);
        criteriaRepository.deleteAllByEvaluationIdAndCompanyId(id, cid);
        resultRepository.deleteAllByEvaluationIdAndCompanyId(id, cid);
        selectionRepository.deleteAllByEvaluationIdAndCompanyId(id, cid);
        saveChildren(cid, uid, id, dto);
        return toDto(cid, entity);
    }

    private void saveChildren(Long cid, String uid, Long evalId, CompetitiveEvaluationDto dto) {
        // priceItems: each row has step, itemCode, itemName, referencePrice, <vendorCode>→price
        if (dto.getPriceItems() != null) {
            List<CompetitiveEvaluationItem> items = new ArrayList<>();

            Set<String> nonVendorKeys = Set.of(
                    "step",
                    "itemCode",
                    "itemName",
                    "referencePrice",
                    "referenceUnitPrice",
                    "quantity"
            );

            for (Map<String, Object> row : dto.getPriceItems()) {
                Integer step = row.get("step") != null ? Integer.valueOf(row.get("step").toString()) : 1;
                String itemCode = (String) row.get("itemCode");
                String itemName = (String) row.get("itemName");

                BigDecimal referencePrice = row.get("referencePrice") != null
                        ? new BigDecimal(row.get("referencePrice").toString())
                        : null;

                BigDecimal referenceUnitPrice = row.get("referenceUnitPrice") != null
                        ? new BigDecimal(row.get("referenceUnitPrice").toString())
                        : null;

                BigDecimal itemQuantity = row.get("quantity") != null
                        ? new BigDecimal(row.get("quantity").toString())
                        : null;

                for (Map.Entry<String, Object> e : row.entrySet()) {
                    if (nonVendorKeys.contains(e.getKey())) {
                        continue;
                    }

                    String vendorCode = e.getKey();

                    if (!(e.getValue() instanceof Map<?, ?> vendorMap)) {
                        continue;
                    }

                    BigDecimal price = vendorMap.get("unitPrice") != null
                            ? new BigDecimal(vendorMap.get("unitPrice").toString())
                            : null;

                    BigDecimal vendorQuantity = vendorMap.get("quantity") != null
                            ? new BigDecimal(vendorMap.get("quantity").toString())
                            : null;

                    String itemNameReplace = vendorMap.get("itemNameReplace") != null
                            ? vendorMap.get("itemNameReplace").toString()
                            : null;

                    String itemCodeReplace = vendorMap.get("itemCodeReplace") != null
                            ? vendorMap.get("itemCodeReplace").toString()
                            : null;

                    String vendorItemCode = vendorMap.get("vendorItemCode") != null
                            ? vendorMap.get("vendorItemCode").toString()
                            : null;

                    String vendorItemSpec = vendorMap.get("vendorItemSpec") != null
                            ? vendorMap.get("vendorItemSpec").toString()
                            : null;

                    Integer highlightBestPrice = vendorMap.get("isHighlightBestPrice") != null
                            ? Integer.parseInt(vendorMap.get("isHighlightBestPrice").toString())
                            : 0;

                    items.add(CompetitiveEvaluationItem.builder()
                            .companyId(cid)
                            .createBy(uid)
                            .createDate(Instant.now())
                            .updateBy(uid)
                            .modifiedDate(Instant.now())
                            .status(1)
                            .evaluationId(evalId)
                            .step(step)
                            .itemCode(itemCode)
                            .itemName(itemName)
                            .referencePrice(referencePrice)
                            .referenceUnitPrice(referenceUnitPrice)
                            .vendorCode(vendorCode)
                            .price(price)
                            .itemCodeReplace(itemCodeReplace)
                            .itemNameReplace(itemNameReplace)
                            .vendorItemCode(vendorItemCode)
                            .vendorItemSpec(vendorItemSpec)
                            .isHighlightBestPrice(highlightBestPrice)
                            .quantity(vendorQuantity != null ? vendorQuantity : itemQuantity)
                            .build());
                }
            }

            itemRepository.saveAll(items);
        }

        // criteriaResults: each row has step, criteriaType, <vendorCode>→result
        Set<String> criteriaResultNonVendorKeys = Set.of("step", "criteriaType");
        if (dto.getCriteriaResults() != null) {
            List<CompetitiveEvaluationCriteria> criterias = new ArrayList<>();
            for (Map<String, Object> row : dto.getCriteriaResults()) {
                String criteriaType = (String) row.get("criteriaType");
                Integer step = row.get("step") != null ? Integer.valueOf(row.get("step").toString()) : 1;
                for (Map.Entry<String, Object> e : row.entrySet()) {
                    if (criteriaResultNonVendorKeys.contains(e.getKey())) continue;
                    if (e.getKey().equals("criteriaType")) continue;
                    criterias.add(CompetitiveEvaluationCriteria.builder()
                            .companyId(cid).createBy(uid).createDate(Instant.now())
                            .updateBy(uid).modifiedDate(Instant.now()).status(1)
                            .evaluationId(evalId).step(step).criteriaType(criteriaType)
                            .vendorCode(e.getKey()).result(e.getValue() != null ? e.getValue().toString() : null).build());
                }
            }
            criteriaRepository.saveAll(criterias);
        }

        // evaluationResults: each row has step, category, <vendorCode>→value
        Set<String> evaluationResultNonVendorKeys = Set.of("step", "category");
        if (dto.getEvaluationResults() != null) {
            List<CompetitiveEvaluationResult> results = new ArrayList<>();
            for (Map<String, Object> row : dto.getEvaluationResults()) {
                String category = (String) row.get("category");
                Integer step = row.get("step") != null ? Integer.valueOf(row.get("step").toString()) : 1;
                for (Map.Entry<String, Object> e : row.entrySet()) {
                    if (evaluationResultNonVendorKeys.contains(e.getKey())) continue;
                    if (e.getKey().equals("category")) continue;
                    results.add(CompetitiveEvaluationResult.builder()
                            .companyId(cid).createBy(uid).createDate(Instant.now())
                            .updateBy(uid).modifiedDate(Instant.now()).status(1)
                            .evaluationId(evalId).step(step).category(category)
                            .vendorCode(e.getKey()).value(e.getValue() != null ? e.getValue().toString() : null).build());
                }
            }
            resultRepository.saveAll(results);
        }

        // supplierSelectionItems: each item belongs to a step (vòng đánh giá 1..3)
        if (dto.getSupplierSelectionItems() != null) {
            List<CompetitiveEvaluationSelection> selections = dto.getSupplierSelectionItems().stream()
                    .map(s -> CompetitiveEvaluationSelection.builder()
                            .companyId(cid).createBy(uid).createDate(Instant.now())
                            .updateBy(uid).modifiedDate(Instant.now()).status(1)
                            .evaluationId(evalId).step(s.getStep() != null ? s.getStep() : 1)
                            .itemCode(s.getItemCode()).itemName(s.getItemName())
                            .quantity(s.getQuantity()).selectedVendorCode(s.getSelectedVendorCode())
                            .description(s.getDescription()).unitPrice(s.getUnitPrice())
                            .totalPrice(s.getTotalPrice()).biddingPackageCode(s.getBiddingPackageCode())
                            .itemCodeReplace(s.getItemCodeReplace()).itemNameReplace(s.getItemNameReplace()).build())
                    .collect(Collectors.toList());
            selectionRepository.saveAll(selections);
        }
    }

    public void syncApprove(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, "APPROVED", req);
        // Đánh giá HSCG được duyệt ⇒ ngân hàng giá: giá của NCC được chọn thành giá chọn thầu (lỗi chỉ ghi log)
        repository.findByCompanyIdAndStatusAndId(cid, ENTITY_ACTIVE, Long.parseLong(req.get("rootId").toString()))
                .ifPresent(evaluation -> priceBankSyncService.onCompetitiveEvaluationApproved(cid, evaluation));
    }

    public void syncReject(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, "REJECTED", req);
    }

    public void syncWaiting(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, "PENDING", req);
    }

    public void syncCancel(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, "CANCELED", req);
    }

    @Transactional
    protected void syncStage(Long cid, String stage, Map<String, Object> req) {
        if (req.get("rootId") == null) {
            throw new BusinessException("processInstanceId không tồn tại");
        }
        Long processInstanceId = Long.parseLong(req.get("rootId").toString());
        CompetitiveEvaluation entity = repository.findByCompanyIdAndStatusAndId(cid, ENTITY_ACTIVE, processInstanceId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy đánh giá với processInstanceId: " + processInstanceId));
        entity.setState(stage);
        if ("CANCELED".equals(stage)) {
            entity.setProcessInstanceId(null);
        }
        repository.save(entity);
    }

    private CompetitiveEvaluationDto toDto(Long cid, CompetitiveEvaluation entity) {
        List<CompetitiveEvaluationItem> dbItems = itemRepository.findAllByEvaluationIdAndCompanyId(entity.getId(), cid);
        List<CompetitiveEvaluationCriteria> dbCriterias = criteriaRepository.findAllByEvaluationIdAndCompanyId(entity.getId(), cid);
        List<CompetitiveEvaluationResult> dbResults = resultRepository.findAllByEvaluationIdAndCompanyId(entity.getId(), cid);
        List<CompetitiveEvaluationSelection> dbSelections = selectionRepository.findAllByEvaluationIdAndCompanyId(entity.getId(), cid);

        Set<String> vendorCodes = dbItems.stream().map(CompetitiveEvaluationItem::getVendorCode).collect(Collectors.toCollection(LinkedHashSet::new));
        Map<String, String> vendorNameMap = biddingPackageVendorRepository
                .findByBiddingPackageCodeIn(new HashSet<>(Collections.singletonList(entity.getBiddingPackageCode())))
                .stream().collect(Collectors.toMap(BiddingPackageVendor::getCode,
                        v -> v.getFormalName() != null ? v.getFormalName() : v.getCode(), (a, b) -> a));
        List<CompetitiveEvaluationDto.VendorRef> vendors = vendorCodes.stream()
                .map(vc -> new CompetitiveEvaluationDto.VendorRef(vc, vendorNameMap.getOrDefault(vc, vc)))
                .collect(Collectors.toList());

        // Build priceItems: group by step + itemCode (mỗi vòng đánh giá 1..3 có dữ liệu riêng)
        Map<String, Map<String, Object>> priceMap = new LinkedHashMap<>();
        for (CompetitiveEvaluationItem item : dbItems) {
            Integer step = item.getStep() != null ? item.getStep() : 1;
            String key = step + "|" + item.getItemCode();

            Map<String, Object> row = priceMap.computeIfAbsent(
                    key,
                    k -> {
                        Map<String, Object> map = new LinkedHashMap<>();

                        map.put("step", step);
                        map.put("itemCode", item.getItemCode());
                        map.put("itemName", item.getItemName());
                        map.put("quantity", item.getQuantity());
                        map.put("referencePrice", item.getReferencePrice());
                        map.put("referenceUnitPrice", item.getReferenceUnitPrice());

                        return map;
                    }
            );
            Map<String, Object> vendorInfo = new LinkedHashMap<>();
            vendorInfo.put("unitPrice", item.getPrice());
            vendorInfo.put("quantity", item.getQuantity());
            vendorInfo.put("itemCodeReplace", item.getItemCodeReplace());
            vendorInfo.put("itemNameReplace", item.getItemNameReplace());
            vendorInfo.put("vendorItemCode", item.getVendorItemCode());
            vendorInfo.put("vendorItemSpec", item.getVendorItemSpec());
            vendorInfo.put("isHighlightBestPrice", item.getIsHighlightBestPrice());
            row.put(item.getVendorCode(), vendorInfo);
        }

        // Build criteriaResults: group by step + criteriaType (mỗi vòng đánh giá 1..3 có dữ liệu riêng)
        Map<String, Map<String, Object>> criteriaMap = new LinkedHashMap<>();
        for (CompetitiveEvaluationCriteria c : dbCriterias) {
            Integer step = c.getStep() != null ? c.getStep() : 1;
            String key = step + "|" + c.getCriteriaType();
            criteriaMap.computeIfAbsent(key, k -> {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("step", step);
                row.put("criteriaType", c.getCriteriaType());
                return row;
            }).put(c.getVendorCode(), c.getResult());
        }

        // Build evaluationResults: group by step + category (mỗi vòng đánh giá 1..3 có dữ liệu riêng)
        Map<String, Map<String, Object>> resultMap = new LinkedHashMap<>();
        for (CompetitiveEvaluationResult r : dbResults) {
            Integer step = r.getStep() != null ? r.getStep() : 1;
            String key = step + "|" + r.getCategory();
            resultMap.computeIfAbsent(key, k -> {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("step", step);
                row.put("category", r.getCategory());
                return row;
            }).put(r.getVendorCode(), r.getValue());
        }

        List<CompetitiveEvaluationDto.SelectionItem> selections = dbSelections.stream()
                .map(s -> new CompetitiveEvaluationDto.SelectionItem(s.getStep() != null ? s.getStep() : 1, s.getItemCode(), s.getItemName(), s.getQuantity(), s.getSelectedVendorCode(), s.getDescription(), s.getUnitPrice(), s.getTotalPrice(), s.getBiddingPackageCode(), s.getItemCodeReplace(), s.getItemNameReplace()))
                .collect(Collectors.toList());

        return CompetitiveEvaluationDto.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .biddingPackageCode(entity.getBiddingPackageCode())
                .biddingPackageName(entity.getBiddingPackageName())
                .state(entity.getState())
                .processInstanceId(entity.getProcessInstanceId())
                .description(entity.getDescription())
                .unitPrice(entity.getUnitPrice())
                .totalPrice(entity.getTotalPrice())
                .vendors(vendors)
                .priceItems(new ArrayList<>(priceMap.values()))
                .criteriaResults(new ArrayList<>(criteriaMap.values()))
                .evaluationResults(new ArrayList<>(resultMap.values()))
                .supplierSelectionItems(selections)
                .build();
    }

    // ──────────────────────────────────────────────
    // Biểu mẫu: Bảng so sánh báo giá + Tờ trình Báo cáo lựa chọn
    // ──────────────────────────────────────────────
    public Map<String, Object> getFormData(Long cid, Long rootId, Long processInstanceId) {
        if (rootId == 0L && processInstanceId == 0L) {
            throw new BusinessException("rootId hoặc processInstanceId không được để trống");
        }
        CompetitiveEvaluation evaluation = repository.findById(rootId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy đánh giá: " + rootId));

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        String bpCode = evaluation.getBiddingPackageCode();

        // shared lookups
        BiddingPackage bp = biddingPackageRepository.findByCode(bpCode).orElse(null);
        VendorSelectionPlan vsp = vendorSelectionPlanRepository
                .findByBiddingPackageCodeAndStatus(bpCode, ENTITY_ACTIVE).orElse(null);
        Map<String, String> vendorNameMap = biddingPackageVendorRepository
                .findByBiddingPackageCodeIn(new HashSet<>(Collections.singletonList(bpCode)))
                .stream().collect(Collectors.toMap(BiddingPackageVendor::getCode,
                        v -> v.getFormalName() != null ? v.getFormalName() : v.getCode(), (a, b) -> a));

        List<CompetitiveEvaluationSelection> selections = selectionRepository
                .findAllByEvaluationIdAndCompanyId(rootId, cid);
        List<CompetitiveEvaluationItem> evalItems = itemRepository
                .findAllByEvaluationIdAndCompanyId(rootId, cid);

        // unit lookup
        Map<String, String> unitMap = biddingPackageItemRepository
                .findByCompanyIdAndBiddingPackageCode(cid, bpCode).stream()
                .filter(i -> i.getMaterialCode() != null)
                .collect(Collectors.toMap(BiddingPackageItem::getMaterialCode, i -> i.getUnit() != null ? i.getUnit() : "", (a, b) -> a));

        // vendor list from evalItems (for comparison table)
        List<String> comparisonVendors = evalItems.stream()
                .map(CompetitiveEvaluationItem::getVendorCode).distinct().collect(Collectors.toList());

        // price index: vendorCode -> itemCode -> price
        Map<String, Map<String, BigDecimal>> vendorItemPrice = new LinkedHashMap<>();
        for (CompetitiveEvaluationItem ei : evalItems) {
            Integer step = ei.getStep() != null ? ei.getStep() : 1;
            vendorItemPrice.computeIfAbsent(ei.getVendorCode(), k -> new LinkedHashMap<>())
                    .put(step + "|" + ei.getItemCode(), ei.getPrice() != null ? ei.getPrice() : BigDecimal.ZERO);
        }

        // comparison table
        Map<String, BigDecimal> vendorTotal = new LinkedHashMap<>();
        List<Map<String, Object>> table = new ArrayList<>();
        int stt = 1;
        for (CompetitiveEvaluationSelection sel : selections) {
            Integer selStep = sel.getStep() != null ? sel.getStep() : 1;
            String priceKey = selStep + "|" + sel.getItemCode();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("stt", stt++);
            row.put("step", selStep);
            row.put("itemName", sel.getItemName());
            row.put("unit", unitMap.getOrDefault(sel.getItemCode(), ""));
            row.put("quantity", sel.getQuantity() != null ? String.format("%,.2f", sel.getQuantity()) : "");
            List<Map<String, Object>> prices = new ArrayList<>();
            for (String vc : comparisonVendors) {
                BigDecimal unitPrice = vendorItemPrice.getOrDefault(vc, Collections.emptyMap())
                        .getOrDefault(priceKey, BigDecimal.ZERO);
                BigDecimal qty = sel.getQuantity() != null ? sel.getQuantity() : BigDecimal.ZERO;
                BigDecimal total = unitPrice.multiply(qty);
                vendorTotal.merge(vc, total, BigDecimal::add);
                Map<String, Object> p = new LinkedHashMap<>();
                p.put("vendorCode", vc);
                p.put("vendorName", vendorNameMap.getOrDefault(vc, vc));
                p.put("unitPrice", String.format("%,.0f", unitPrice));
                p.put("total", String.format("%,.0f", total));
                prices.add(p);
            }
            row.put("prices", prices);
            table.add(row);
        }
        List<Map<String, Object>> totalByVendor = comparisonVendors.stream().map(vc -> {
            Map<String, Object> t = new LinkedHashMap<>();
            t.put("vendorCode", vc);
            t.put("vendorName", vendorNameMap.getOrDefault(vc, vc));
            t.put("total", String.format("%,.0f", vendorTotal.getOrDefault(vc, BigDecimal.ZERO)));
            return t;
        }).collect(Collectors.toList());

        // tableVendor (quotations)
        List<CompetitiveQuotation> quotations = competitiveQuotationRepository
                .findAllByCompanyIdAndBiddingPackageCodeAndStatusNot(cid, bpCode, 0);
        Map<String, CompetitiveQuotation> latestByVendor = new LinkedHashMap<>();
        for (CompetitiveQuotation q : quotations) {
            latestByVendor.merge(q.getVendorCode(), q, (existing, incoming) ->
                    (incoming.getQuoteVersion() != null && existing.getQuoteVersion() != null
                            && incoming.getQuoteVersion() > existing.getQuoteVersion()) ? incoming : existing);
        }
        List<Map<String, Object>> tableVendor = new ArrayList<>();
        int qi = 1;
        for (CompetitiveQuotation q : latestByVendor.values()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("stt", qi++);
            row.put("vendorName", vendorNameMap.getOrDefault(q.getVendorCode(), q.getVendorCode()));
            row.put("receivedDate", q.getEffectiveDate() != null ? sdf.format(q.getEffectiveDate()) : "");
            tableVendor.add(row);
        }

        // tableResult (criteria) - group by step + criteriaType (mỗi vòng đánh giá 1..3 có dữ liệu riêng)
        List<CompetitiveEvaluationCriteria> criteriaList = criteriaRepository
                .findAllByEvaluationIdAndCompanyId(rootId, cid);
        List<String> criteriaVendors = criteriaList.stream()
                .map(CompetitiveEvaluationCriteria::getVendorCode).distinct().collect(Collectors.toList());
        record CriteriaGroup(Integer step, String criteriaType, Map<String, String> results) {}
        Map<String, CriteriaGroup> criteriaMap = new LinkedHashMap<>();
        for (CompetitiveEvaluationCriteria c : criteriaList) {
            Integer step = c.getStep() != null ? c.getStep() : 1;
            String key = step + "|" + c.getCriteriaType();
            criteriaMap.computeIfAbsent(key, k -> new CriteriaGroup(step, c.getCriteriaType(), new LinkedHashMap<>()))
                    .results().put(c.getVendorCode(), c.getResult());
        }
        List<Map<String, Object>> tableResult = new ArrayList<>();
        int ci = 1;
        for (CriteriaGroup group : criteriaMap.values()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("stt", ci++);
            row.put("step", group.step());
            row.put("criteriaName", group.criteriaType());
            row.put("results", criteriaVendors.stream().map(vc -> {
                Map<String, Object> r = new LinkedHashMap<>();
                r.put("vendorCode", vc);
                r.put("vendorName", vendorNameMap.getOrDefault(vc, vc));
                r.put("result", group.results().getOrDefault(vc, ""));
                return r;
            }).collect(Collectors.toList()));
            tableResult.add(row);
        }

        // tableSelection
        List<Map<String, Object>> tableSelection = new ArrayList<>();
        int si = 1;
        for (CompetitiveEvaluationSelection sel : selections) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("stt", si++);
            row.put("step", sel.getStep() != null ? sel.getStep() : 1);
            row.put("itemCode", sel.getItemCode());
            row.put("itemName", sel.getItemName());
            row.put("quantity", sel.getQuantity() != null ? String.format("%,.2f", sel.getQuantity()) : "");
            row.put("selectedVendorName", vendorNameMap.getOrDefault(sel.getSelectedVendorCode(), sel.getSelectedVendorCode()));
            tableSelection.add(row);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("evaluationCode", evaluation.getCode());
        result.put("createdDate", evaluation.getCreateDate() != null ? sdf.format(evaluation.getCreateDate()) : "");
        result.put("biddingPackageCode", bpCode);
        result.put("biddingPackageDate", bp != null && bp.getCreateDate() != null ? sdf.format(bp.getCreateDate()) : "");
        result.put("vspCode", vsp != null ? vsp.getBiddingPackageCode() : "");
        result.put("vspDate", vsp != null && vsp.getCreateDate() != null ? sdf.format(vsp.getCreateDate()) : "");
        result.put("vendors", comparisonVendors);
        result.put("table", table);
        result.put("totalByVendor", totalByVendor);
        result.put("tableVendor", tableVendor);
        result.put("tableResult", tableResult);
        result.put("tableSelection", tableSelection);
        return result;
    }
}
