package com.xdp.service;

import com.xdp.model.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Bổ sung lĩnh vực mua sắm cho dòng hàng đã lưu TRƯỚC khi có cột shopping_sector_id, tra theo mã hàng trong MD.
 * <p>
 * Chỉ điền dòng đang trống, không bao giờ ghi đè lĩnh vực đã lưu. Đây là chỗ DUY NHẤT tra MD; dòng lưu mới lấy theo
 * giá trị FE truyền, nên chỉ cần chạy 1 lần sau khi triển khai.
 */
@Service
@RequiredArgsConstructor
public class ShoppingSectorBackfillService {

    /** Các bảng dòng hàng hoá/dịch vụ lưu lĩnh vực mua sắm. */
    private static final List<Class<? extends ShoppingSectorAware>> TYPES = List.of(
            ProcurementRequestItem.class,      // YCMS
            PurchaseRequisitionItem.class,     // phiếu đề nghị mua sắm
            BiddingPackageItem.class,          // gói mua sắm (KHLCNCC, HSMT/HSYC, đánh giá dùng chung)
            SupplierQuotationItem.class,       // báo giá NCC
            CompetitiveQuotationItem.class,    // báo giá chào hàng cạnh tranh
            PurchaseOrderItem.class,           // PO
            DeliveryOrderItem.class,           // giao nhận
            InvoiceItem.class                  // hoá đơn
    );

    private final ItemCatalogV2Service itemCatalogV2;

    @PersistenceContext
    private EntityManager em;

    /**
     * @param dryRun true = chỉ đếm, không ghi
     * @return theo từng bảng: missing (dòng trống lĩnh vực), updated (điền được), notFound (mã MD không có/chưa gán lĩnh vực)
     */
    @Transactional
    public Map<String, Object> backfill(Long cid, boolean dryRun) {
        Map<Class<?>, List<ShoppingSectorAware>> missingByType = new LinkedHashMap<>();
        Set<String> codes = new HashSet<>();
        for (Class<? extends ShoppingSectorAware> type : TYPES) {
            String entityName = em.getMetamodel().entity(type).getName();
            List<ShoppingSectorAware> rows = new ArrayList<>(em.createQuery("select e from " + entityName
                            + " e where e.companyId = :cid and e.shoppingSectorId is null", type)
                    .setParameter("cid", cid)
                    .getResultList());
            missingByType.put(type, rows);
            rows.stream().map(ShoppingSectorAware::shoppingSectorItemCode)
                    .filter(c -> c != null && !c.isBlank())
                    .forEach(codes::add);
        }
        // 1 lượt tra MD cho mọi mã hàng của mọi bảng (chia lô 500 mã trong shoppingSectorsByCodes)
        Map<String, Long> sectors = itemCatalogV2.shoppingSectorsByCodes(cid, codes);

        Map<String, Object> tables = new LinkedHashMap<>();
        int totalUpdated = 0;
        Set<String> notFoundCodes = new TreeSet<>();
        for (var entry : missingByType.entrySet()) {
            int updated = 0;
            for (ShoppingSectorAware row : entry.getValue()) {
                String code = row.shoppingSectorItemCode();
                Long sector = code == null ? null : sectors.get(code);
                if (sector == null) {
                    if (code != null && !code.isBlank()) {
                        notFoundCodes.add(code);
                    }
                    continue;
                }
                if (!dryRun) {
                    row.setShoppingSectorId(sector); // entity managed ⇒ ghi khi commit
                }
                updated++;
            }
            totalUpdated += updated;
            tables.put(entry.getKey().getSimpleName(), Map.of(
                    "missing", entry.getValue().size(),
                    "updated", updated));
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("dryRun", dryRun);
        result.put("updated", totalUpdated);
        result.put("tables", tables);
        result.put("notFoundCodes", notFoundCodes);
        return result;
    }
}
