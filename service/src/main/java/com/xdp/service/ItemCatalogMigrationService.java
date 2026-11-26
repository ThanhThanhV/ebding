package com.xdp.service;

import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.PriceBank;
import com.xdp.model.PriceStandardDetail;
import com.xdp.model.ProcurementPlanItem;
import com.xdp.model.QuotationItem;
import com.xdp.repository.PriceStandardDetailRepository;
import com.xdp.repository.ProcurementPlanItemRepository;
import com.xdp.repository.QuotationItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Chuyển id hàng đã lưu từ danh mục cũ ebidding-md-v2 sang danh mục hàng MD mới (/v2/item), khớp theo MÃ hàng.
 *
 * <p>Bảng xử lý: price_bank (qua {@link PriceBankService#migrateItemIds}), procurement_plan_item (KHMS),
 * price_standard_detail (giá chuẩn). item_group_id của hai bảng sau vốn lấy từ nhóm của chính hàng đó ⇒ gán lại bằng
 * goodsGroupId của hàng mới. Mỗi dòng đánh dấu itemCatalog = V2 ⇒ chạy lại nhiều lần an toàn.
 *
 * quotation_item (chào hàng từ cổng nhà cung cấp — portal chọn hàng qua GET /public/quotation/item-catalog): chuyển id,
 * bỏ itemDedailsId (id thông số danh mục cũ).
 *
 * <p>Không xử lý: single_contract_item / bidding_package_approval_item / bidding_package_item_quotation (lưu id DÒNG hàng, không phải
 * id danh mục); cost_estimating_detail (không màn nào ghi item_id).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ItemCatalogMigrationService {

    private final PriceBankService priceBankService;
    private final ProcurementPlanItemRepository procurementPlanItemRepository;
    private final PriceStandardDetailRepository priceStandardDetailRepository;
    private final QuotationItemRepository quotationItemRepository;
    private final CallMdService callMdService;
    private final ItemCatalogV2Service itemCatalogV2;
    private final MdService mdService;
    private final com.xdp.repository.NegotiationContractReportRepository negotiationContractReportRepository;

    private final com.xdp.repository.SupplierPreQualificationFormRepo supplierPreQualificationFormRepo;

    private static final com.fasterxml.jackson.databind.ObjectMapper JSON = new com.fasterxml.jackson.databind.ObjectMapper();

    /**
     * Hồ sơ sơ tuyển NCC (cổng nhà cung cấp): itemId nằm TRONG các cột JSON (operationalExperience — các bảng kinh nghiệm
     * expForeign / expService / expInsurance / expConstruction ...). Đổi mọi trường "itemId" là id danh mục cũ sang id
     * MD mới theo mã; hồ sơ đánh dấu itemCatalog = V2 sau khi chuyển ⇒ chạy lại an toàn.
     */
    Map<String, Object> migratePrequalificationForms(Long companyId, boolean dryRun, Map<Long, String> oldCodeById,
                                                     Map<String, ItemCatalogV2Service.Item> newByCode) {
        List<com.xdp.model.SupplierPreQualificationForm> changed = new ArrayList<>();
        List<Map<String, Object>> unmatched = new ArrayList<>();
        int pending = 0;
        int values = 0;
        for (com.xdp.model.SupplierPreQualificationForm form : supplierPreQualificationFormRepo.findAllByCompanyId(companyId)) {
            if (PriceBank.ITEM_CATALOG_V2.equals(form.getItemCatalog())) continue;
            pending++;
            int[] count = {0};
            boolean[] failed = {false};
            java.util.function.UnaryOperator<String> convert = json -> {
                if (json == null || json.isBlank() || !json.contains("itemId")) return json;
                try {
                    com.fasterxml.jackson.databind.JsonNode root = JSON.readTree(json);
                    boolean touched = replaceItemIds(root, oldCodeById, newByCode, form.getId(), unmatched, count);
                    return touched ? JSON.writeValueAsString(root) : json;
                } catch (Exception e) {
                    failed[0] = true;
                    log.warn("Bỏ qua JSON hồ sơ sơ tuyển {}: {}", form.getId(), e.getMessage());
                    return json;
                }
            };
            form.setOperationalExperience(convert.apply(form.getOperationalExperience()));
            form.setEmployeeCompetency(convert.apply(form.getEmployeeCompetency()));
            form.setTechnicalCompetency(convert.apply(form.getTechnicalCompetency()));
            form.setSafetyEvaluation(convert.apply(form.getSafetyEvaluation()));
            form.setOthers(convert.apply(form.getOthers()));
            form.setCertificates(convert.apply(form.getCertificates()));
            form.setAwards(convert.apply(form.getAwards()));
            form.setFinancialStatement(convert.apply(form.getFinancialStatement()));
            if (failed[0]) continue; // JSON hỏng: không đánh dấu để lần sau xem lại
            values += count[0];
            form.setItemCatalog(PriceBank.ITEM_CATALOG_V2);
            changed.add(form);
        }
        if (!dryRun && !changed.isEmpty()) {
            supplierPreQualificationFormRepo.saveAll(changed);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("pending", pending);
        out.put("migrated", changed.size());
        out.put("itemIdValues", values);
        out.put("unmatched", unmatched);
        return out;
    }

    /** Duyệt đệ quy, đổi trường "itemId" (số hoặc chuỗi số) theo mã; trả true nếu có đổi. */
    static boolean replaceItemIds(com.fasterxml.jackson.databind.JsonNode node, Map<Long, String> oldCodeById,
                                  Map<String, ItemCatalogV2Service.Item> newByCode, Long formId,
                                  List<Map<String, Object>> unmatched, int[] count) {
        boolean touched = false;
        if (node.isObject()) {
            com.fasterxml.jackson.databind.node.ObjectNode obj = (com.fasterxml.jackson.databind.node.ObjectNode) node;
            com.fasterxml.jackson.databind.JsonNode idNode = obj.get("itemId");
            if (idNode != null && !idNode.isNull() && idNode.asText().trim().matches("\\d+")) {
                Long oldId = Long.valueOf(idNode.asText().trim());
                String code = oldCodeById.get(oldId);
                ItemCatalogV2Service.Item target = code == null ? null : newByCode.get(code);
                if (target != null) {
                    obj.put("itemId", target.getId());
                    count[0]++;
                    touched = true;
                } else {
                    Map<String, Object> u = new LinkedHashMap<>();
                    u.put("formId", formId);
                    u.put("itemId", oldId);
                    u.put("itemCode", code);
                    unmatched.add(u);
                }
            }
            for (Iterator<Map.Entry<String, com.fasterxml.jackson.databind.JsonNode>> it = obj.fields(); it.hasNext(); ) {
                Map.Entry<String, com.fasterxml.jackson.databind.JsonNode> e = it.next();
                if (!"itemId".equals(e.getKey())) {
                    touched |= replaceItemIds(e.getValue(), oldCodeById, newByCode, formId, unmatched, count);
                }
            }
        } else if (node.isArray()) {
            for (com.fasterxml.jackson.databind.JsonNode child : node) {
                touched |= replaceItemIds(child, oldCodeById, newByCode, formId, unmatched, count);
            }
        }
        return touched;
    }

    /**
     * Biên bản đàm phán: part (JSON) → totalPrice[].origin trước lưu id danh mục xuất xứ ebidding-md (/origin); nay lưu
     * TÊN xuất xứ (goods-origin MD mới / chữ nhà thầu nhập). Đổi id cũ sang tên; giá trị không phải id cũ giữ nguyên ⇒
     * chạy lại an toàn.
     */
    Map<String, Object> migrateNegotiationOrigins(Long companyId, boolean dryRun) {
        Map<String, String> oldOriginNameById = new HashMap<>();
        Optional.ofNullable(mdService.listOriginDto(companyId)).orElse(List.of()).stream()
                .filter(o -> o.getId() != null && o.getName() != null)
                .forEach(o -> oldOriginNameById.putIfAbsent(String.valueOf(o.getId()), o.getName()));
        List<com.xdp.model.NegotiationContractReport> changed = new ArrayList<>();
        int values = 0;
        List<Map<String, Object>> unmatched = new ArrayList<>();
        for (com.xdp.model.NegotiationContractReport report : negotiationContractReportRepository.findAllByCompanyId(companyId)) {
            if (report.getPart() == null || report.getPart().isBlank()) continue;
            try {
                com.fasterxml.jackson.databind.JsonNode parts = JSON.readTree(report.getPart());
                boolean touched = false;
                for (com.fasterxml.jackson.databind.JsonNode part : parts) {
                    com.fasterxml.jackson.databind.JsonNode rows = part.path("totalPrice");
                    for (com.fasterxml.jackson.databind.JsonNode row : rows) {
                        com.fasterxml.jackson.databind.JsonNode origin = row.get("origin");
                        if (origin == null || origin.isNull()) continue;
                        String raw = origin.asText().trim();
                        if (!raw.matches("\\d+")) continue; // đã là tên
                        String name = oldOriginNameById.get(raw);
                        if (name == null) {
                            unmatched.add(Map.of("reportId", report.getId(), "origin", raw));
                            continue;
                        }
                        ((com.fasterxml.jackson.databind.node.ObjectNode) row).put("origin", name);
                        touched = true;
                        values++;
                    }
                }
                if (touched) {
                    report.setPart(JSON.writeValueAsString(parts));
                    changed.add(report);
                }
            } catch (Exception e) {
                log.warn("Bỏ qua biên bản {}: part không đọc được ({})", report.getId(), e.getMessage());
            }
        }
        if (!dryRun && !changed.isEmpty()) {
            negotiationContractReportRepository.saveAll(changed);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("reports", changed.size());
        out.put("originValues", values);
        out.put("unmatched", unmatched);
        return out;
    }

    @Transactional
    public Map<String, Object> migrate(Long companyId, boolean dryRun) {
        // id cũ → mã (ebidding-md /item/all chỉ trả hàng đang dùng) ; mã → hàng mới (mọi trạng thái)
        Map<Long, String> oldCodeById = new HashMap<>();
        callMdService.getAllItem(companyId).stream()
                .filter(i -> i.getId() != null && i.getCode() != null)
                .forEach(i -> oldCodeById.putIfAbsent(i.getId(), i.getCode()));
        Map<String, ItemCatalogV2Service.Item> newByCode = itemCatalogV2.itemsByCode(companyId);
        if (oldCodeById.isEmpty() || newByCode.isEmpty()) {
            throw new BusinessException("Không đọc được danh mục hàng "
                    + (oldCodeById.isEmpty() ? "cũ (ebidding-md /item/all)" : "mới (md /v2/item/list)")
                    + ", dừng chuyển dữ liệu");
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("dryRun", dryRun);
        result.put("priceBank", priceBankService.migrateItemIds(companyId, dryRun));

        List<ProcurementPlanItem> planItems = procurementPlanItemRepository.findAllByCompanyId(companyId);
        result.put("procurementPlanItem", migrateRows(planItems,
                ProcurementPlanItem::getId, ProcurementPlanItem::getItemId, ProcurementPlanItem::getItemCatalog,
                (row, item) -> {
                    row.setItemId(item.getId());
                    row.setItemGroupId(item.getGoodsGroupId());
                    row.setItemCatalog(PriceBank.ITEM_CATALOG_V2);
                },
                oldCodeById, newByCode, changed -> {
                    if (!dryRun) procurementPlanItemRepository.saveAll(changed);
                }));

        List<PriceStandardDetail> standardDetails = priceStandardDetailRepository.findAllByCompanyId(companyId);
        result.put("priceStandardDetail", migrateRows(standardDetails,
                PriceStandardDetail::getId, PriceStandardDetail::getItemId, PriceStandardDetail::getItemCatalog,
                (row, item) -> {
                    row.setItemId(item.getId());
                    row.setItemGroupId(item.getGoodsGroupId());
                    row.setItemCatalog(PriceBank.ITEM_CATALOG_V2);
                },
                oldCodeById, newByCode, changed -> {
                    if (!dryRun) priceStandardDetailRepository.saveAll(changed);
                }));

        // Chào hàng (cổng nhà cung cấp): itemDedailsId là id thông số danh mục cũ — danh mục mới không có tương ứng ⇒ bỏ
        List<QuotationItem> quotationItems = quotationItemRepository.findAllByCompanyId(companyId);
        result.put("quotationItem", migrateRows(quotationItems,
                QuotationItem::getId, QuotationItem::getItemId, QuotationItem::getItemCatalog,
                (row, item) -> {
                    row.setItemId(item.getId());
                    row.setItemDedailsId(null);
                    row.setItemCatalog(PriceBank.ITEM_CATALOG_V2);
                },
                oldCodeById, newByCode, changed -> {
                    if (!dryRun) quotationItemRepository.saveAll(changed);
                }));

        result.put("negotiationReportOrigin", migrateNegotiationOrigins(companyId, dryRun));
        result.put("supplierPrequalificationForm", migratePrequalificationForms(companyId, dryRun, oldCodeById, newByCode));

        // Các bước trên sửa thẳng entity đang được JPA quản lý — chạy thử thì phải rollback, không thì dirty checking
        // vẫn ghi khi commit dù không gọi saveAll.
        if (dryRun) {
            markRollbackOnly();
        }
        log.info("item-catalog migrate cid={} dryRun={}: {}", companyId, dryRun, result);
        return result;
    }

    /** Đánh dấu transaction hiện tại chỉ rollback (chạy thử); ngoài transaction (unit test) thì bỏ qua. */
    static void markRollbackOnly() {
        try {
            org.springframework.transaction.interceptor.TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        } catch (org.springframework.transaction.NoTransactionException ignored) {
            // không có transaction ⇒ không có gì để rollback
        }
    }

    /** Chuyển các dòng chưa đánh dấu V2; dòng không khớp giữ nguyên và được liệt kê. */
    static <T> Map<String, Object> migrateRows(List<T> rows,
                                               Function<T, Long> idOf,
                                               Function<T, Long> itemIdOf,
                                               Function<T, String> catalogOf,
                                               BiConsumer<T, ItemCatalogV2Service.Item> apply,
                                               Map<Long, String> oldCodeById,
                                               Map<String, ItemCatalogV2Service.Item> newByCode,
                                               java.util.function.Consumer<List<T>> save) {
        List<T> pending = rows.stream()
                .filter(r -> itemIdOf.apply(r) != null && !PriceBank.ITEM_CATALOG_V2.equals(catalogOf.apply(r)))
                .toList();
        List<T> changed = new ArrayList<>();
        List<Map<String, Object>> unmatched = new ArrayList<>();
        for (T r : pending) {
            Long oldId = itemIdOf.apply(r);
            String code = oldCodeById.get(oldId);
            ItemCatalogV2Service.Item target = code == null ? null : newByCode.get(code);
            if (target == null) {
                Map<String, Object> u = new LinkedHashMap<>();
                u.put("id", idOf.apply(r));
                u.put("itemId", oldId);
                u.put("itemCode", code);
                u.put("reason", code == null
                        ? "Không có trong danh mục cũ (hàng đã ngừng dùng hoặc đã xoá)"
                        : "Mã " + code + " không có trong danh mục mới");
                unmatched.add(u);
                continue;
            }
            apply.accept(r, target);
            changed.add(r);
        }
        if (!changed.isEmpty()) {
            save.accept(changed);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("pending", pending.size());
        out.put("migrated", changed.size());
        out.put("unmatched", unmatched);
        return out;
    }
}
