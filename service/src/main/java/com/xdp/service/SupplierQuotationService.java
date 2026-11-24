package com.xdp.service;

import com.xdp.dto.SupplierQuotationDto;
import com.xdp.dto.SupplierQuotationItemDto;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.Invoice;
import com.xdp.model.SupplierQuotation;
import com.xdp.model.SupplierQuotationItem;
import com.xdp.repository.SupplierQuotationItemRepository;
import com.xdp.repository.SupplierQuotationRepository;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.xdp.lib.utils.Constants.ENTITY_ACTIVE;

@Service
@RequiredArgsConstructor
public class SupplierQuotationService {

    private final SupplierQuotationRepository repository;
    private final SupplierQuotationItemRepository itemRepository;
    private final WorkflowService workflowService;

    public Page<SupplierQuotation> filter(Long cid, String query, List<String> states, String vendorCode,
                                          List<String> createdBys, String fromDate, String toDate, Pageable pageable) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        query = (query == null || query.isBlank()) ? null : query.trim();
        vendorCode = (vendorCode == null || vendorCode.isBlank()) ? null : vendorCode.trim();
        List<String> stateParam = (states == null || states.isEmpty()) ? null : states;
        List<String> createdByParam = (createdBys == null || createdBys.isEmpty()) ? null : createdBys;
        Instant from = fromDate != null ? LocalDate.parse(fromDate.substring(0, 10)).atStartOfDay(ZoneId.systemDefault()).toInstant() : null;
        Instant to = toDate != null ? LocalDate.parse(toDate.substring(0, 10)).atStartOfDay(ZoneId.systemDefault()).toInstant() : null;
        return repository.filter(cid, query, stateParam, vendorCode, createdByParam, from, to, pageable);
    }

    /**
     * Báo giá NCC ĐÃ PHÊ DUYỆT của 1 gói mua sắm — dùng cho Hồ sơ chào giá chỉ định (mua sắm trực tiếp).
     * Mỗi NCC chỉ lấy phiên bản mới nhất trong số các phiên bản đã duyệt; kèm danh sách hàng hoá.
     */
    public List<SupplierQuotationDto> findApprovedByPackage(Long cid, String biddingPackageCode) {
        Map<String, SupplierQuotation> latestByVendor = new java.util.LinkedHashMap<>();
        repository.findAllByCompanyIdAndBiddingPackageCodeAndStateAndStatus(cid, biddingPackageCode, "APPROVED", ENTITY_ACTIVE)
                .forEach(q -> latestByVendor.merge(q.getVendorCode(), q, (a, b) ->
                        (b.getQuoteVersion() == null ? 0 : b.getQuoteVersion()) > (a.getQuoteVersion() == null ? 0 : a.getQuoteVersion()) ? b : a));
        return latestByVendor.values().stream().map(q -> toDto(cid, q)).toList();
    }

    public SupplierQuotationDto findOne(Long cid, Long id) {
        SupplierQuotation entity = repository.findByIdAndCompanyId(id, cid)
                .orElseThrow(() -> new BusinessException("Không tìm thấy báo giá id: " + id));
        SupplierQuotationDto dto = toDto(cid, entity);
        dto.buildConfigWorkflow();
        return dto;
    }

    @Transactional
    public SupplierQuotationDto create(Long cid, String uid, SupplierQuotationDto dto) {
        if (repository.existsByQuotationCodeAndCompanyId(dto.getQuotationCode(), cid)) {
            throw new BusinessException("Mã báo giá đã tồn tại: " + dto.getQuotationCode());
        }

        // Auto-increment version
        int nextVersion = repository.findMaxVersion(cid, dto.getBiddingPackageCode(), dto.getVendorCode()) + 1;

        SupplierQuotation entity = MapperUtils.map(dto, SupplierQuotation.class);
        entity.setQuoteVersion(nextVersion);
        entity.setCompanyId(cid);
        entity.setCreateBy(uid);
        entity.setState("PENDING");
        entity = repository.save(entity);

        // Lưu items
        saveItems(cid, uid, entity.getQuotationCode(), dto.getItems());
        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                SupplierQuotation.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = com.xdp.utils.MapUtils.processMapperData(JsonObject.mapFrom(entity).getMap());

        // Start workflow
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
    public SupplierQuotationDto update(Long cid, String uid, Long id, SupplierQuotationDto dto) {
        SupplierQuotation entity = repository.findByIdAndCompanyId(id, cid)
                .orElseThrow(() -> new BusinessException("Không tìm thấy báo giá id: " + id));

        entity.setTitle(dto.getTitle());
        entity.setPaymentTermCode(dto.getPaymentTermCode());
        entity.setPaymentMethodCode(dto.getPaymentMethodCode());
        entity.setCommercialTermCode(dto.getCommercialTermCode());
        entity.setEffectiveDate(dto.getEffectiveDate());
        entity.setExpiredDate(dto.getExpiredDate());
        entity.setUpdateBy(uid);
        entity = repository.save(entity);

        // Xóa items cũ, lưu mới
        List<SupplierQuotationItem> oldItems = itemRepository.findAllByQuotationCodeAndCompanyId(entity.getQuotationCode(), cid);
        oldItems.forEach(i -> i.setStatus(0));
        itemRepository.saveAll(oldItems);
        saveItems(cid, uid, entity.getQuotationCode(), dto.getItems());

        return toDto(cid, entity);
    }

    private void saveItems(Long cid, String uid, String quotationCode, List<SupplierQuotationItemDto> itemDtos) {
        if (itemDtos == null || itemDtos.isEmpty()) return;
        List<SupplierQuotationItem> items = new ArrayList<>();
        for (SupplierQuotationItemDto itemDto : itemDtos) {
            SupplierQuotationItem item = MapperUtils.map(itemDto, SupplierQuotationItem.class);
            item.setQuotationCode(quotationCode);
            item.setCompanyId(cid);
            item.setCreateBy(uid);
            items.add(item);
        }
        itemRepository.saveAll(items);
    }

    private SupplierQuotationDto toDto(Long cid, SupplierQuotation entity) {
        List<SupplierQuotationItem> items = itemRepository.findAllByQuotationCodeAndCompanyId(entity.getQuotationCode(), cid);
        List<SupplierQuotationItemDto> itemDtos = items.stream()
                .map(i -> MapperUtils.map(i, SupplierQuotationItemDto.class))
                .toList();
        SupplierQuotationDto dto = MapperUtils.map(entity, SupplierQuotationDto.class);
        dto.setItems(itemDtos);
        Integer maxVersion = repository.findMaxVersion(cid, entity.getBiddingPackageCode(), entity.getVendorCode());
        dto.setIsLatestVersion(entity.getQuoteVersion() != null && entity.getQuoteVersion().equals(maxVersion));
        return dto;
    }

    // ===== Workflow callbacks =====

    public void syncApprove(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, "APPROVED", req);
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
        SupplierQuotation entity = repository.findByCompanyIdAndStatusAndId(cid, ENTITY_ACTIVE, processInstanceId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy báo giá với processInstanceId: " + processInstanceId));
        entity.setState(stage);
        if ("CANCELED".equals(stage)) {
            entity.setProcessInstanceId(null);
        }
        repository.save(entity);
    }
}
