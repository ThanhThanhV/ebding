package com.xdp.service;

import com.xdp.dto.CompetitiveEvaluationDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.workflow.sdk.service.WorkflowService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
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

    public Page<CompetitiveEvaluation> filter(Long cid, String query, String biddingPackageCode, String fromDate, String toDate, Pageable pageable) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String q = (query == null || query.isBlank()) ? null : query.trim().toLowerCase();
            String bp = (biddingPackageCode == null || biddingPackageCode.isBlank()) ? null : biddingPackageCode.trim();
            Date from = fromDate != null && !fromDate.isBlank() ? sdf.parse(fromDate.substring(0, 10)) : null;
            Date to = toDate != null && !toDate.isBlank() ? sdf.parse(toDate.substring(0, 10)) : null;
            return repository.filter(cid, q, bp, from, to, pageable);
        } catch (Exception e) {
            return repository.filter(cid, query, biddingPackageCode, null, null, pageable);
        }
    }

    public CompetitiveEvaluationDto findOne(Long cid, Long id) {
        CompetitiveEvaluation entity = repository.findByIdAndCompanyId(id, cid)
                .orElseThrow(() -> new BusinessException("Không tìm thấy đánh giá id: " + id));
        return toDto(cid, entity);
    }

    @Transactional
    public CompetitiveEvaluationDto create(Long cid, String uid, CompetitiveEvaluationDto dto) {
        if (repository.existsByCodeAndCompanyId(dto.getCode(), cid)) {
            throw new BusinessException("Mã đánh giá đã tồn tại: " + dto.getCode());
        }
        CompetitiveEvaluation entity = CompetitiveEvaluation.builder()
                .companyId(cid)
                .createBy(uid)
                .createDate(new Date())
                .updateBy(uid)
                .modifiedDate(new Date())
                .status(1)
                .code(dto.getCode())
                .name(dto.getName())
                .biddingPackageCode(dto.getBiddingPackageCode())
                .biddingPackageName(dto.getBiddingPackageName())
                .state("INIT")
                .build();
        entity = repository.save(entity);
        saveChildren(cid, uid, entity.getId(), dto);

        CompetitiveEvaluation withWorkflow = (CompetitiveEvaluation) workflowService.start(
                entity, cid, uid,
                CompetitiveEvaluation.class.getSimpleName(),
                null,
                "competitive_evaluation",
                entity.getName(),
                entity.getName(),
                "vi"
        );
        withWorkflow.setState("PENDING");
        entity = repository.save(withWorkflow);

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
        entity.setModifiedDate(new Date());
        repository.save(entity);

        itemRepository.deleteAllByEvaluationIdAndCompanyId(id, cid);
        criteriaRepository.deleteAllByEvaluationIdAndCompanyId(id, cid);
        resultRepository.deleteAllByEvaluationIdAndCompanyId(id, cid);
        selectionRepository.deleteAllByEvaluationIdAndCompanyId(id, cid);
        saveChildren(cid, uid, id, dto);
        return toDto(cid, entity);
    }

    private void saveChildren(Long cid, String uid, Long evalId, CompetitiveEvaluationDto dto) {
        // priceItems: each row has itemCode, itemName, referencePrice, <vendorCode>→price
        if (dto.getPriceItems() != null) {
            List<CompetitiveEvaluationItem> items = new ArrayList<>();
            for (Map<String, Object> row : dto.getPriceItems()) {
                String itemCode = (String) row.get("itemCode");
                String itemName = (String) row.get("itemName");
                BigDecimal referencePrice = row.get("referencePrice") != null
                        ? new BigDecimal(row.get("referencePrice").toString()) : null;
                for (Map.Entry<String, Object> e : row.entrySet()) {
                    if (e.getKey().equals("itemCode") || e.getKey().equals("itemName")
                            || e.getKey().equals("referencePrice")) continue;
                    BigDecimal price = e.getValue() != null ? new BigDecimal(e.getValue().toString()) : null;
                    items.add(CompetitiveEvaluationItem.builder()
                            .companyId(cid).createBy(uid).createDate(new Date())
                            .updateBy(uid).modifiedDate(new Date()).status(1)
                            .evaluationId(evalId).itemCode(itemCode).itemName(itemName)
                            .referencePrice(referencePrice).vendorCode(e.getKey()).price(price).build());
                }
            }
            itemRepository.saveAll(items);
        }

        // criteriaResults: each row has criteriaType, <vendorCode>→result
        if (dto.getCriteriaResults() != null) {
            List<CompetitiveEvaluationCriteria> criterias = new ArrayList<>();
            for (Map<String, Object> row : dto.getCriteriaResults()) {
                String criteriaType = (String) row.get("criteriaType");
                for (Map.Entry<String, Object> e : row.entrySet()) {
                    if (e.getKey().equals("criteriaType")) continue;
                    criterias.add(CompetitiveEvaluationCriteria.builder()
                            .companyId(cid).createBy(uid).createDate(new Date())
                            .updateBy(uid).modifiedDate(new Date()).status(1)
                            .evaluationId(evalId).criteriaType(criteriaType)
                            .vendorCode(e.getKey()).result(e.getValue() != null ? e.getValue().toString() : null).build());
                }
            }
            criteriaRepository.saveAll(criterias);
        }

        // evaluationResults: each row has category, <vendorCode>→value
        if (dto.getEvaluationResults() != null) {
            List<CompetitiveEvaluationResult> results = new ArrayList<>();
            for (Map<String, Object> row : dto.getEvaluationResults()) {
                String category = (String) row.get("category");
                for (Map.Entry<String, Object> e : row.entrySet()) {
                    if (e.getKey().equals("category")) continue;
                    results.add(CompetitiveEvaluationResult.builder()
                            .companyId(cid).createBy(uid).createDate(new Date())
                            .updateBy(uid).modifiedDate(new Date()).status(1)
                            .evaluationId(evalId).category(category)
                            .vendorCode(e.getKey()).value(e.getValue() != null ? e.getValue().toString() : null).build());
                }
            }
            resultRepository.saveAll(results);
        }

        // supplierSelectionItems
        if (dto.getSupplierSelectionItems() != null) {
            List<CompetitiveEvaluationSelection> selections = dto.getSupplierSelectionItems().stream()
                    .map(s -> CompetitiveEvaluationSelection.builder()
                            .companyId(cid).createBy(uid).createDate(new Date())
                            .updateBy(uid).modifiedDate(new Date()).status(1)
                            .evaluationId(evalId).itemCode(s.getItemCode()).itemName(s.getItemName())
                            .quantity(s.getQuantity()).selectedVendorCode(s.getSelectedVendorCode()).build())
                    .collect(Collectors.toList());
            selectionRepository.saveAll(selections);
        }
    }

    public void syncApprove(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, "APPROVED", req);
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
    private void syncStage(Long cid, String stage, Map<String, Object> req) {
        if (req.get("processInstanceId") == null) {
            throw new BusinessException("processInstanceId không tồn tại");
        }
        Long processInstanceId = Long.parseLong(req.get("processInstanceId").toString());
        CompetitiveEvaluation entity = repository.findByCompanyIdAndStatusAndProcessInstanceId(cid, ENTITY_ACTIVE, processInstanceId)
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
        List<CompetitiveEvaluationDto.VendorRef> vendors = vendorCodes.stream()
                .map(vc -> new CompetitiveEvaluationDto.VendorRef(vc, vc))
                .collect(Collectors.toList());

        // Build priceItems: group by itemCode
        Map<String, Map<String, Object>> priceMap = new LinkedHashMap<>();
        for (CompetitiveEvaluationItem item : dbItems) {
            priceMap.computeIfAbsent(item.getItemCode(), k -> {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("itemCode", item.getItemCode());
                row.put("itemName", item.getItemName());
                row.put("referencePrice", item.getReferencePrice());
                return row;
            }).put(item.getVendorCode(), item.getPrice());
        }

        // Build criteriaResults: group by criteriaType
        Map<String, Map<String, Object>> criteriaMap = new LinkedHashMap<>();
        for (CompetitiveEvaluationCriteria c : dbCriterias) {
            criteriaMap.computeIfAbsent(c.getCriteriaType(), k -> {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("criteriaType", c.getCriteriaType());
                return row;
            }).put(c.getVendorCode(), c.getResult());
        }

        // Build evaluationResults: group by category
        Map<String, Map<String, Object>> resultMap = new LinkedHashMap<>();
        for (CompetitiveEvaluationResult r : dbResults) {
            resultMap.computeIfAbsent(r.getCategory(), k -> {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("category", r.getCategory());
                return row;
            }).put(r.getVendorCode(), r.getValue());
        }

        List<CompetitiveEvaluationDto.SelectionItem> selections = dbSelections.stream()
                .map(s -> new CompetitiveEvaluationDto.SelectionItem(s.getItemCode(), s.getItemName(), s.getQuantity(), s.getSelectedVendorCode()))
                .collect(Collectors.toList());

        return CompetitiveEvaluationDto.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .biddingPackageCode(entity.getBiddingPackageCode())
                .biddingPackageName(entity.getBiddingPackageName())
                .state(entity.getState())
                .processInstanceId(entity.getProcessInstanceId())
                .vendors(vendors)
                .priceItems(new ArrayList<>(priceMap.values()))
                .criteriaResults(new ArrayList<>(criteriaMap.values()))
                .evaluationResults(new ArrayList<>(resultMap.values()))
                .supplierSelectionItems(selections)
                .build();
    }
}
