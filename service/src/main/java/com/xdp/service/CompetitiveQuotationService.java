package com.xdp.service;

import com.xdp.dto.CompetitiveQuotationDto;
import com.xdp.dto.CompetitiveQuotationItemDto;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.ClarifyBiddingDocument;
import com.xdp.model.CompetitiveQuotation;
import com.xdp.model.CompetitiveQuotationItem;
import com.xdp.repository.CompetitiveQuotationItemRepository;
import com.xdp.repository.CompetitiveQuotationRepository;
import com.xdp.utils.MapUtils;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.xdp.lib.utils.Constants.ENTITY_ACTIVE;

@Service
@RequiredArgsConstructor
public class CompetitiveQuotationService {

    private final CompetitiveQuotationRepository repository;
    private final CompetitiveQuotationItemRepository itemRepository;
    private final WorkflowService workflowService;

    /** Lazy: tránh vòng phụ thuộc bean; chỉ dùng khi báo giá được duyệt. */
    @org.springframework.beans.factory.annotation.Autowired
    @org.springframework.context.annotation.Lazy
    private PriceBankSyncService priceBankSyncService;

    public Page<CompetitiveQuotation> filter(Long cid, String query, List<String> states, String vendorCode,
                                             String biddingPackageCode, List<String> createdBys,
                                             String fromDate, String toDate, List<Long> shoppingSectorIds,
                                             Pageable pageable) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        query = (query == null || query.isBlank()) ? null : query.trim();
        vendorCode = (vendorCode == null || vendorCode.isBlank()) ? null : vendorCode.trim();
        biddingPackageCode = (biddingPackageCode == null || biddingPackageCode.isBlank()) ? null : biddingPackageCode.trim();
        List<String> stateParam = (states == null || states.isEmpty()) ? null : states;
        List<String> createdByParam = (createdBys == null || createdBys.isEmpty()) ? null : createdBys;
        Instant from = fromDate != null && !fromDate.isBlank() ? sdf.parse(fromDate.substring(0, 10)).toInstant() : null;
        Instant to = toDate != null && !toDate.isBlank() ? sdf.parse(toDate.substring(0, 10)).toInstant() : null;
        com.xdp.utils.ShoppingSectorFilter sector = com.xdp.utils.ShoppingSectorFilter.of(shoppingSectorIds);
        return repository.filter(cid, query, stateParam, vendorCode, biddingPackageCode, createdByParam, from, to,
                sector.flag(), sector.ids(), pageable);
    }

    public CompetitiveQuotationDto findOne(Long cid, Long id) {
        CompetitiveQuotation entity = repository.findByIdAndCompanyId(id, cid)
                .orElseThrow(() -> new BusinessException("Không tìm thấy báo giá id: " + id));
        CompetitiveQuotationDto competitiveQuotationDto = toDto(cid, entity);
        competitiveQuotationDto.buildConfigWorkflow();
        return competitiveQuotationDto;
    }

    @Transactional
    public CompetitiveQuotationDto create(Long cid, String uid, CompetitiveQuotationDto dto) {
        if (repository.existsByQuotationCodeAndCompanyId(dto.getQuotationCode(), cid)) {
            throw new BusinessException("Mã báo giá đã tồn tại: " + dto.getQuotationCode());
        }

        int nextVersion = repository.findMaxVersion(cid, dto.getBiddingPackageCode(), dto.getVendorCode()) + 1;

        CompetitiveQuotation entity = MapperUtils.map(dto, CompetitiveQuotation.class);
        entity.setQuoteVersion(nextVersion);
        entity.setCompanyId(cid);
        entity.setCreateBy(uid);
        entity.setState("PENDING");
        entity = repository.save(entity);
        saveItems(cid, uid, entity.getQuotationCode(), dto.getItems(), Map.of());
        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                CompetitiveQuotation.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(entity).getMap());

        workflowService.startRequest(
                RequestContext.of(cid, uid),
                entity.getId(),
                entityName,
                entityName,
                entity.getQuotationCode(),
                variables
        );

        return toDto(cid, entity);
    }

    @Transactional
    public CompetitiveQuotationDto update(Long cid, String uid, Long id, CompetitiveQuotationDto dto) {
        CompetitiveQuotation entity = repository.findByIdAndCompanyId(id, cid)
                .orElseThrow(() -> new BusinessException("Không tìm thấy báo giá id: " + id));

        entity.setTitle(dto.getTitle());
        entity.setVendorCode(dto.getVendorCode());
        entity.setPaymentTermCode(dto.getPaymentTermCode());
        entity.setPaymentMethodCode(dto.getPaymentMethodCode());
        entity.setCommercialTermCode(dto.getCommercialTermCode());
        entity.setEffectiveDate(dto.getEffectiveDate());
        entity.setExpiredDate(dto.getExpiredDate());
        entity.setUpdateBy(uid);
        entity = repository.save(entity);

        List<CompetitiveQuotationItem> oldItems = itemRepository.findAllByQuotationCodeAndCompanyId(entity.getQuotationCode(), cid);
        // Lĩnh vực mua sắm đã lưu theo mã hàng: dòng mới FE không truyền lại thì giữ
        Map<String, Long> savedSectors = new java.util.HashMap<>();
        oldItems.stream().filter(i -> i.getItemCode() != null && i.getShoppingSectorId() != null)
                .forEach(i -> savedSectors.putIfAbsent(i.getItemCode(), i.getShoppingSectorId()));
        oldItems.forEach(i -> i.setStatus(0));
        itemRepository.saveAll(oldItems);
        saveItems(cid, uid, entity.getQuotationCode(), dto.getItems(), savedSectors);

        return toDto(cid, entity);
    }

    private void saveItems(Long cid, String uid, String quotationCode, List<CompetitiveQuotationItemDto> itemDtos,
                           Map<String, Long> savedSectors) {
        if (itemDtos == null || itemDtos.isEmpty()) return;
        List<CompetitiveQuotationItem> items = new ArrayList<>();
        for (CompetitiveQuotationItemDto itemDto : itemDtos) {
            CompetitiveQuotationItem item = MapperUtils.map(itemDto, CompetitiveQuotationItem.class);
            item.setId(null);
            if (item.getShoppingSectorId() == null && item.getItemCode() != null) {
                item.setShoppingSectorId(savedSectors.get(item.getItemCode()));
            }
            item.setQuotationCode(quotationCode);
            item.setCompanyId(cid);
            item.setCreateBy(uid);
            items.add(item);
        }
        itemRepository.saveAll(items);
    }

    private CompetitiveQuotationDto toDto(Long cid, CompetitiveQuotation entity) {
        List<CompetitiveQuotationItem> items = itemRepository.findAllByQuotationCodeAndCompanyId(entity.getQuotationCode(), cid);
        List<CompetitiveQuotationItemDto> itemDtos = items.stream()
                .map(i -> MapperUtils.map(i, CompetitiveQuotationItemDto.class))
                .toList();
        CompetitiveQuotationDto dto = MapperUtils.map(entity, CompetitiveQuotationDto.class);
        dto.setItems(itemDtos);
        return dto;
    }

    // ===== Workflow callbacks =====

    public void syncApprove(Long cid, String uid, Map<String, Object> req) {
//        syncStage(cid, "APPROVED", req);
        // Báo giá chào hàng cạnh tranh được duyệt ⇒ ngân hàng giá: giá thị trường (lỗi chỉ ghi log)
        priceBankSyncService.onCompetitiveQuotationApproved(cid, Long.parseLong(req.get("rootId").toString()));
    }

    public void syncReject(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, "REJECTED", req);
    }

    public void syncWaiting(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, "PENDING", req);
    }

    public void syncInit(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, "INIT", req);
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
        CompetitiveQuotation entity = repository.findByCompanyIdAndStatusAndId(cid, ENTITY_ACTIVE, processInstanceId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy báo giá với processInstanceId: " + processInstanceId));
        entity.setState(stage);
        if ("CANCELED".equals(stage)) {
            entity.setProcessInstanceId(null);
        }
        repository.save(entity);
    }
}
