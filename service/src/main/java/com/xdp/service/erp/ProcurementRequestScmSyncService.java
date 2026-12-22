package com.xdp.service.erp;

import com.xdp.dto.ProcurementRequestItemDto;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Constants;
import com.xdp.md.sdk.shared.ExchangeSharedService;
import com.xdp.md.sdk.shared.UnitSharedService;
import com.xdp.model.PoGrIntegrationConfig;
import com.xdp.model.ProcurementRequest;
import com.xdp.model.ProcurementRequestItem;
import com.xdp.repository.ProcurementRequestItemRepo;
import com.xdp.repository.ProcurementRequestRepo;
import com.xdp.service.PoGrIntegrationConfigService;
import com.xdp.utils.enums.ErpSyncStateEnum;
import com.xdp.utils.enums.ProcurementRequestStateEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Đồng bộ YCMS (PR ebidding) sang PR đã duyệt của scm-po khi công ty bật tích hợp PO-GR
 * ({@code PoGrIntegrationConfig.integratePoGr = 1}). Từ PO trở đi chạy hoàn toàn theo luồng scm-po.
 *
 * <ul>
 *   <li>{@link #validateForSubmit}: gọi lúc tạo / sửa (gửi duyệt) YCMS, chặn ngay những gì scm-po sẽ từ chối,
 *       lỗi hiện qua thông báo sẵn có của màn YCMS.</li>
 *   <li>{@link #syncAfterApproval}: sau khi YCMS được duyệt ({@link ProcurementRequestScmSyncListener}).</li>
 *   <li>{@link #syncManual}: đồng bộ lại bằng tay ({@code POST /procurement-request/{id}/sync-scm}).</li>
 * </ul>
 *
 * <p>scm-po khoá PR theo {@code referType = EBID} + {@code referNo = mã YCMS}, nên đồng bộ lại nhiều lần không
 * sinh PR trùng. Trường scm-po bắt buộc mà YCMS không có ({@code type}, {@code purchaseType}) lấy từ cấu hình
 * tích hợp; tỷ giá và mã đơn vị tính tra lúc đồng bộ.
 *
 * <p>KHÔNG {@code @Transactional}: trạng thái đồng bộ ghi bằng các câu UPDATE riêng, mỗi câu tự commit, để lúc
 * scm-po lỗi trạng thái FAILED vẫn được lưu.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ProcurementRequestScmSyncService {

    /** Nguồn PR bên scm-po (pr_header.refer_type). */
    public static final String REFER_TYPE = "EBID";
    /** Độ dài cột pr_header.contract_no bên scm-po. */
    static final int SCM_CONTRACT_NO_MAX = 30;

    static final Duration STALE_SYNCING = Duration.ofMinutes(10);
    private static final int MAX_MESSAGE = 5000;

    private final ProcurementRequestRepo procurementRequestRepo;
    private final ProcurementRequestItemRepo procurementRequestItemRepo;
    private final PoGrIntegrationConfigService configService;
    private final UnitSharedService unitSharedService;
    private final ExchangeSharedService exchangeSharedService;
    private final ScmPoPrClient scmPoPrClient;

    /** Kết quả trả cho API đồng bộ tay. */
    public record ScmSyncResult(Long id, String prCode, String scmSyncState, String scmPrCode, Long scmPrId,
                                String scmSyncMessage, Instant scmSyncedAt) {
        static ScmSyncResult of(ProcurementRequest pr) {
            return new ScmSyncResult(pr.getId(), pr.getPrCode(), pr.getScmSyncState(), pr.getScmPrCode(),
                    pr.getScmPrId(), pr.getScmSyncMessage(), pr.getScmSyncedAt());
        }
    }

    /** Một dòng YCMS ở dạng chung, dùng được cho cả payload (DTO) lẫn bản ghi đã lưu. */
    private record Line(String label, String itemCode, String unit, BigDecimal quantity, BigDecimal price,
                        Long orgId, String currency, Long siteId, Long warehouseId) {
    }

    /**
     * Bật cùng cờ {@code nspace.validation.duplicate-item-storage.enabled} của scm-po: scm-po khi đó từ chối PR có hai
     * dòng cùng hàng + nhà máy + kho, nên chặn luôn ở bước gửi duyệt YCMS.
     */
    @Value("${nspace.scm-pr-sync.block-duplicate-item-storage:false}")
    private boolean blockDuplicateItemStorage;

    public boolean isEnabled(Long cid) {
        return configService.isIntegratePoGr(cid);
    }

    /**
     * Kiểm tra lúc tạo / sửa YCMS: thiếu gì để sang được PR scm-po thì ném lỗi, gom đủ mọi dòng trong một thông báo.
     * Công ty không bật tích hợp thì bỏ qua.
     */
    public void validateForSubmit(Long cid, String currencyCode, Instant requestDate,
                                  List<ProcurementRequestItemDto> items) {
        validateForSubmit(cid, currencyCode, requestDate, null, null, null, items);
    }

    public void validateForSubmit(Long cid, String currencyCode, Instant requestDate, String contractNumber,
                                  List<ProcurementRequestItemDto> items) {
        validateForSubmit(cid, currencyCode, requestDate, contractNumber, null, null, items);
    }

    /**
     * Như trên, kèm Số hợp đồng (scm-po chỉ nhận tối đa {@value #SCM_CONTRACT_NO_MAX} ký tự) và Loại mua hàng /
     * Hình thức mua nhập trên YCMS (trống thì lấy mặc định trong cấu hình).
     */
    public void validateForSubmit(Long cid, String currencyCode, Instant requestDate, String contractNumber,
                                  String scmType, String scmPurchaseType,
                                  List<ProcurementRequestItemDto> items) {
        if (!isEnabled(cid)) {
            return;
        }
        List<Line> lines = new ArrayList<>();
        if (items != null) {
            int no = 1;
            for (ProcurementRequestItemDto i : items) {
                lines.add(new Line(label(no++, i.getItemCode()), i.getItemCode(), i.getItemUnit(),
                        i.getItemQuantity(), i.getItemPrice(), i.getOrgId(), i.getCurrencyCode(),
                        i.getSiteId(), i.getWarehouseId()));
            }
        }
        List<String> errors = new ArrayList<>();
        resolveScmTypes(cid, scmType, scmPurchaseType, errors);
        checkContractNo(contractNumber, errors);
        checkLines(cid, currencyCode, requestDate, lines, errors);
        if (!errors.isEmpty()) {
            throw new BusinessException("Yêu cầu mua sắm chưa đủ dữ liệu để chuyển sang PR mua hàng (scm-po): "
                    + String.join("; ", errors));
        }
    }

    /** Gọi sau khi YCMS được duyệt. Không ném lỗi: lỗi ghi FAILED để đồng bộ tay. */
    public void syncAfterApproval(Long cid, String uid, Long id) {
        try {
            if (!isEnabled(cid)) {
                return;
            }
            sync(cid, uid, id, false);
        } catch (Exception ex) {
            log.error("scm-pr: tự đồng bộ YCMS {} (tenant {}) thất bại: {}", id, cid, ex.getMessage(), ex);
        }
    }

    /** Đồng bộ tay. Ném {@link BusinessException} khi không đồng bộ được để người dùng thấy lý do. */
    public ScmSyncResult syncManual(Long cid, String uid, Long id) {
        if (!isEnabled(cid)) {
            throw new BusinessException("Công ty chưa bật tích hợp PO-GR, không đồng bộ YCMS sang scm-po");
        }
        return sync(cid, uid, id, true);
    }

    /**
     * Gọi TRƯỚC khi ghi trạng thái huỷ YCMS. YCMS đã từng đồng bộ thì huỷ PR scm-po tương ứng để không lập PO từ nó
     * được nữa. scm-po từ chối (PR đã có PO) hoặc không gọi được scm-po thì ném lỗi để chặn huỷ YCMS — thà chưa huỷ
     * được còn hơn để PR bên scm-po vẫn mở. Không xét cấu hình hiện tại: đã đồng bộ thì vẫn phải huỷ.
     */
    public void cancelInScm(Long cid, String uid, ProcurementRequest pr) {
        if (pr.getScmPrCode() == null && pr.getScmSyncState() == null) {
            return; // chưa từng đồng bộ
        }
        String cancelled;
        try {
            cancelled = scmPoPrClient.cancelExternal(RequestContext.of(cid, uid), REFER_TYPE, pr.getPrCode());
        } catch (Exception ex) {
            log.warn("scm-pr: không huỷ được PR scm-po của YCMS {} (tenant {}): {}", pr.getPrCode(), cid,
                    ex.getMessage(), ex);
            throw new BusinessException("Không huỷ được yêu cầu mua sắm " + pr.getPrCode()
                    + " vì chưa huỷ được PR mua hàng bên scm-po: " + ex.getMessage());
        }
        // Ghi lên entity: người gọi (syncStage) lưu YCMS ngay sau đó cùng trạng thái huỷ.
        pr.setScmSyncMessage(cancelled == null ? null : "Đã huỷ PR scm-po " + cancelled);
        pr.setScmSyncedAt(Instant.now());
        log.info("scm-pr: YCMS {} (tenant {}) huỷ -> PR scm-po {}", pr.getPrCode(), cid, cancelled);
    }

    ScmSyncResult sync(Long cid, String uid, Long id, boolean manual) {
        ProcurementRequest pr = load(cid, id);
        String state = pr.getPrState();
        if (!ProcurementRequestStateEnum.APPROVED.getValue().equals(state)
                && !ProcurementRequestStateEnum.COMPLETED.getValue().equals(state)) {
            return reject(manual, pr, "YCMS " + pr.getPrCode() + " chưa được phê duyệt, chưa đồng bộ sang scm-po");
        }

        Instant now = Instant.now();
        int claimed = procurementRequestRepo.claimScmSync(cid, id, ErpSyncStateEnum.SYNCING.getValue(),
                now, now.minus(STALE_SYNCING));
        if (claimed == 0) {
            return reject(manual, load(cid, id), "YCMS " + pr.getPrCode()
                    + " đang được đồng bộ sang scm-po, thử lại sau ít phút");
        }

        String syncState;
        String message = null;
        String scmPrCode = null;
        Long scmPrId = null;
        try {
            List<ProcurementRequestItem> items = activeItems(cid, id);
            Map<String, Object> request = buildRequest(cid, pr, items);
            Map<String, Object> data = scmPoPrClient.syncExternal(RequestContext.of(cid, uid), request);
            Object header = data == null ? null : data.get("header");
            if (header instanceof Map<?, ?> h && h.get("code") != null) {
                syncState = ErpSyncStateEnum.SYNCED.getValue();
                scmPrCode = String.valueOf(h.get("code"));
                scmPrId = h.get("id") == null ? null : Long.valueOf(String.valueOf(h.get("id")));
                log.info("scm-pr: YCMS {} (tenant {}) -> PR scm-po {}", pr.getPrCode(), cid, scmPrCode);
                // Nối dòng YCMS -> dòng PR scm-po (dùng khi lập PO theo gói mua sắm). Không nối đủ thì ghi FAILED
                // để đồng bộ lại; PR bên scm-po đã có nên lần sau chỉ cập nhật.
                String linkError = linkScmLines(cid, uid, scmPrId, items);
                if (linkError != null) {
                    syncState = ErpSyncStateEnum.FAILED.getValue();
                    message = "Đã đồng bộ PR scm-po " + scmPrCode + " nhưng chưa nối được dòng: " + linkError;
                }
            } else {
                syncState = ErpSyncStateEnum.FAILED.getValue();
                message = "scm-po không trả mã PR";
            }
        } catch (Exception ex) {
            syncState = ErpSyncStateEnum.FAILED.getValue();
            message = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
            log.warn("scm-pr: YCMS {} (tenant {}) đồng bộ scm-po lỗi: {}", pr.getPrCode(), cid, message, ex);
        }

        procurementRequestRepo.markScmSyncResult(cid, id, syncState, scmPrCode, scmPrId, truncate(message),
                Instant.now());
        if (manual && ErpSyncStateEnum.FAILED.getValue().equals(syncState)) {
            throw new BusinessException("Đồng bộ YCMS sang PR scm-po thất bại: " + truncate(message));
        }
        return ScmSyncResult.of(load(cid, id));
    }

    /** Body cho {@code POST /pr-header/sync-external} theo shape PrRequest của scm-po. */
    Map<String, Object> buildRequest(Long cid, ProcurementRequest pr, List<ProcurementRequestItem> items) {
        List<Line> lines = new ArrayList<>();
        int no = 1;
        for (ProcurementRequestItem i : items) {
            lines.add(new Line(label(no++, i.getItemCode()), i.getItemCode(), i.getItemUnit(),
                    i.getItemQuantity(), i.getItemPrice(), i.getOrgId(), null, i.getSiteId(), i.getWarehouseId()));
        }
        Instant requestDate = pr.getStartDate() != null ? pr.getStartDate() : pr.getCreateDate();
        List<String> errors = new ArrayList<>();
        ScmTypes scmTypes = resolveScmTypes(cid, pr.getDefaultScmType(), pr.getDefaultScmPurchaseType(), errors);
        checkContractNo(pr.getContractNumber(), errors);
        Checked checked = checkLines(cid, pr.getCurrencyCode(), requestDate, lines, errors);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", errors));
        }

        Map<String, Object> header = new LinkedHashMap<>();
        header.put("name", pr.getPrName());
        header.put("type", scmTypes.type());
        header.put("purchaseType", scmTypes.purchaseType());
        header.put("currency", pr.getCurrencyCode().trim());
        header.put("exchangeRate", checked.exchangeRate());
        header.put("requestDate", requestDate.toString());
        if (pr.getReceivingDate() != null) {
            header.put("promiseDate", pr.getReceivingDate().toString());
        }
        header.put("requester", pr.getRequester());
        header.put("orgId", checked.orgId());
        header.put("description", pr.getDescription());
        header.put("referType", REFER_TYPE);
        header.put("referNo", pr.getPrCode());
        // Số hợp đồng chỉ để tham chiếu / in ấn bên PR scm-po; các thông tin hợp đồng khác ở lại YCMS
        header.put("contractNo", trimToNull(pr.getContractNumber()));

        List<Map<String, Object>> transactions = new ArrayList<>();
        for (ProcurementRequestItem i : items) {
            Map<String, Object> tx = new LinkedHashMap<>();
            // Giữ id dòng YCMS làm id dòng PR scm-po: lần đồng bộ sau khớp đúng dòng, PO tham chiếu (refId) = id dòng YCMS.
            tx.put("id", i.getId());
            tx.put("itemCode", i.getItemCode().trim());
            tx.put("itemName", i.getItemName());
            tx.put("unit", checked.unitCodes().get(i.getItemUnit()));
            tx.put("quantity", i.getItemQuantity());
            tx.put("unitCost", i.getItemPrice());
            // scm-po không tự tính thành tiền dòng PR, lấy nguyên giá trị gửi lên: trước thuế = SL x đơn giá.
            tx.put("totalAmount", i.getItemQuantity().multiply(i.getItemPrice()));
            tx.put("siteId", i.getSiteId());
            tx.put("siteCode", i.getSiteCode());
            tx.put("warehouseId", i.getWarehouseId());
            tx.put("warehouseCode", i.getWarehouseCode());
            if (i.getRequestDate() != null) {
                tx.put("promiseDate", i.getRequestDate().toString());
            }
            tx.put("description", joinNonBlank(i.getExplain(), i.getItemSpec()));
            Map<String, Object> source = new HashMap<>();
            source.put("ebidPrItemId", i.getId());
            source.put("ebidPrCode", pr.getPrCode());
            source.put("integrationKey", i.getIntegrationKey());
            source.put("commitmentItemCode", i.getCommitmentItemCode());
            tx.put("data", source);
            transactions.add(tx);
        }
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("showError", true); // scm-po gom lỗi mọi dòng (server cũng tự đặt)
        item.put("transactions", transactions);

        Map<String, Object> request = new LinkedHashMap<>();
        request.put("header", header);
        request.put("item", item);
        return request;
    }

    private record Checked(Long orgId, BigDecimal exchangeRate, Map<String, String> unitCodes) {
    }

    private static String trimToNull(String s) {
        return isBlank(s) ? null : s.trim();
    }

    private static void checkContractNo(String contractNumber, List<String> errors) {
        String v = trimToNull(contractNumber);
        if (v != null && v.length() > SCM_CONTRACT_NO_MAX) {
            errors.add("số hợp đồng dài " + v.length() + " ký tự, PR mua hàng chỉ nhận tối đa "
                    + SCM_CONTRACT_NO_MAX + " ký tự");
        }
    }

    record ScmTypes(String type, String purchaseType) {
    }

    /** Ưu tiên giá trị trên YCMS; trống thì lấy mặc định trong cấu hình tích hợp. */
    private ScmTypes resolveScmTypes(Long cid, String prScmType, String prScmPurchaseType, List<String> errors) {
        String type = trimToNull(prScmType);
        String purchaseType = trimToNull(prScmPurchaseType);
        if (type == null || purchaseType == null) {
            PoGrIntegrationConfig config = configService.findConfig(cid).orElse(null);
            if (type == null && config != null) {
                type = trimToNull(config.getDefaultScmType());
            }
            if (purchaseType == null && config != null) {
                purchaseType = trimToNull(config.getDefaultScmPurchaseType());
            }
        }
        if (type == null) {
            errors.add("chưa có Loại mua hàng scm-po (trên YCMS hoặc mặc định trong cấu hình tích hợp)");
        }
        if (purchaseType == null) {
            errors.add("chưa có Hình thức mua scm-po (trên YCMS hoặc mặc định trong cấu hình tích hợp)");
        } else if (!PoGrIntegrationConfigService.SCM_PURCHASE_TYPES.contains(purchaseType)) {
            errors.add("Hình thức mua scm-po " + purchaseType + " không hợp lệ (centralized / decentralized)");
        }
        return new ScmTypes(type, purchaseType);
    }

    /** Kiểm tra chung cho lúc gửi duyệt và lúc đồng bộ; đồng thời tính sẵn đơn vị yêu cầu, tỷ giá, mã đơn vị tính. */
    private Checked checkLines(Long cid, String currencyCode, Instant requestDate, List<Line> lines,
                               List<String> errors) {
        if (lines.isEmpty()) {
            errors.add("chưa có dòng hàng nào");
            return new Checked(null, null, Map.of());
        }
        String currency = isBlank(currencyCode) ? null : currencyCode.trim();
        if (currency == null) {
            errors.add("chưa có loại tiền");
        }

        Set<Long> orgIds = new LinkedHashSet<>();
        Set<String> otherCurrencies = new LinkedHashSet<>();
        for (Line l : lines) {
            if (isBlank(l.itemCode())) {
                errors.add(l.label() + ": chưa chọn hàng hoá");
            }
            if (l.quantity() == null || l.quantity().signum() <= 0) {
                errors.add(l.label() + ": số lượng phải lớn hơn 0");
            }
            if (l.price() == null || l.price().signum() < 0) {
                errors.add(l.label() + ": chưa có đơn giá dự kiến");
            }
            if (l.orgId() == null) {
                errors.add(l.label() + ": chưa có đơn vị yêu cầu");
            } else {
                orgIds.add(l.orgId());
            }
            if (currency != null && !isBlank(l.currency()) && !currency.equals(l.currency().trim())) {
                otherCurrencies.add(l.currency().trim());
            }
        }
        // PR scm-po chỉ có một đơn vị yêu cầu và một loại tiền ở đầu phiếu; PO lấy đơn vị theo đầu PR cho mọi dòng.
        if (orgIds.size() > 1) {
            errors.add("các dòng thuộc nhiều đơn vị yêu cầu, PR mua hàng chỉ nhận một đơn vị — tách thành nhiều YCMS");
        }
        if (!otherCurrencies.isEmpty()) {
            errors.add("có dòng khác loại tiền " + currency + " (" + String.join(", ", otherCurrencies) + ")");
        }
        if (blockDuplicateItemStorage) {
            Map<String, String> seen = new HashMap<>();
            for (Line l : lines) {
                if (isBlank(l.itemCode())) {
                    continue;
                }
                String key = l.itemCode().trim() + "|" + l.siteId() + "|" + l.warehouseId();
                String first = seen.putIfAbsent(key, l.label());
                if (first != null) {
                    errors.add(l.label() + ": trùng hàng, nhà máy, kho với " + first + " — gộp thành một dòng");
                }
            }
        }

        Map<String, String> unitCodes = unitCodes(cid, lines, errors);

        BigDecimal rate = null;
        if (currency != null) {
            try {
                rate = exchangeSharedService.exchangeFromToBaseCurrency(cid, currency, BigDecimal.ONE,
                        requestDate != null ? requestDate : Instant.now(), true);
            } catch (Exception ex) {
                log.warn("scm-pr: không tra được tỷ giá {}: {}", currency, ex.getMessage());
            }
            if (rate == null) {
                errors.add("không tra được tỷ giá của " + currency);
            }
        }
        return new Checked(orgIds.size() == 1 ? orgIds.iterator().next() : null, rate, unitCodes);
    }

    /**
     * Mã đơn vị tính MD theo giá trị YCMS đang lưu ({@code itemUnit} có thể là mã hoặc id). Tra qua SDK
     * {@code /unit/list?type=all}, cùng nguồn đồng bộ PO đang dùng.
     */
    private Map<String, String> unitCodes(Long cid, List<Line> lines, List<String> errors) {
        Map<String, String> byValue = new HashMap<>();
        try {
            unitSharedService.getAllUnitInfoByCompany(cid, null, Constants.ENTITY_ACTIVE).forEach(u -> {
                if (u.getCode() == null) {
                    return;
                }
                byValue.put(u.getCode(), u.getCode());
                if (u.getId() != null) {
                    byValue.putIfAbsent(String.valueOf(u.getId()), u.getCode());
                }
            });
        } catch (Exception ex) {
            errors.add("không tải được danh mục đơn vị tính: " + ex.getMessage());
            return byValue;
        }
        Map<String, String> result = new HashMap<>();
        for (Line l : lines) {
            if (isBlank(l.unit())) {
                errors.add(l.label() + ": chưa có đơn vị tính");
                continue;
            }
            String code = byValue.get(l.unit().trim());
            if (code == null) {
                errors.add(l.label() + ": đơn vị tính " + l.unit() + " không có trong danh mục");
            } else {
                result.put(l.unit(), code);
            }
        }
        return result;
    }

    private ScmSyncResult reject(boolean manual, ProcurementRequest pr, String reason) {
        if (manual) {
            throw new BusinessException(reason);
        }
        log.info("scm-pr: bỏ qua tự đồng bộ — {}", reason);
        return ScmSyncResult.of(pr);
    }

    /**
     * Lấy các dòng PR scm-po vừa đồng bộ và ghi id từng dòng vào dòng YCMS tương ứng (cột scm_pr_line_id).
     * Ghép theo {@code data.ebidPrItemId} mà chính ebidding gửi sang (xem buildRequest), không giả định id hai bên
     * trùng nhau.
     *
     * @return null nếu nối đủ mọi dòng, ngược lại là mô tả lỗi
     */
    String linkScmLines(Long cid, String uid, Long scmPrId, List<ProcurementRequestItem> items) {
        if (scmPrId == null) {
            return "scm-po không trả id PR";
        }
        Map<Long, Long> lineByItem = new HashMap<>();
        for (Map<String, Object> line : scmPoPrClient.prLinesByHeader(RequestContext.of(cid, uid), scmPrId)) {
            Object lineId = line.get("id");
            Object source = line.get("data");
            Object itemId = source instanceof Map<?, ?> d ? d.get("ebidPrItemId") : null;
            if (lineId != null && itemId != null) {
                lineByItem.put(Long.valueOf(String.valueOf(itemId)), Long.valueOf(String.valueOf(lineId)));
            }
        }
        List<String> missing = new ArrayList<>();
        for (ProcurementRequestItem item : items) {
            Long lineId = lineByItem.get(item.getId());
            if (lineId == null) {
                missing.add(isBlank(item.getItemCode()) ? String.valueOf(item.getId()) : item.getItemCode().trim());
                continue;
            }
            if (!lineId.equals(item.getScmPrLineId())) {
                procurementRequestItemRepo.updateScmPrLineId(cid, item.getId(), lineId);
            }
        }
        return missing.isEmpty() ? null : "không thấy dòng PR scm-po cho " + String.join(", ", missing);
    }

    private ProcurementRequest load(Long cid, Long id) {
        return procurementRequestRepo.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy yêu cầu mua sắm id " + id));
    }

    private List<ProcurementRequestItem> activeItems(Long cid, Long prId) {
        return procurementRequestItemRepo.findByCompanyIdAndProcurementRequestIdAndStatus(cid, prId,
                Constants.ENTITY_ACTIVE);
    }

    private static String label(int no, String itemCode) {
        return "dòng " + no + (isBlank(itemCode) ? "" : " (" + itemCode.trim() + ")");
    }

    private static String joinNonBlank(String a, String b) {
        List<String> parts = new ArrayList<>();
        if (!isBlank(a)) {
            parts.add(a.trim());
        }
        if (!isBlank(b) && !Objects.equals(a, b)) {
            parts.add(b.trim());
        }
        return parts.isEmpty() ? null : String.join(" - ", parts);
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static String truncate(String s) {
        if (s == null) {
            return null;
        }
        return s.length() <= MAX_MESSAGE ? s : s.substring(0, MAX_MESSAGE - 1) + "…";
    }
}
