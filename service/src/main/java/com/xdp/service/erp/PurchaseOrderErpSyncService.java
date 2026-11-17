package com.xdp.service.erp;

import com.xdp.extern.EContractClient;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Constants;
import com.xdp.md.sdk.dto.UnitInfo;
import com.xdp.md.sdk.shared.ExchangeSharedService;
import com.xdp.md.sdk.shared.UnitSharedService;
import com.xdp.model.Contract;
import com.xdp.model.PurchaseOrder;
import com.xdp.model.PurchaseOrderItem;
import com.xdp.repository.ContractRepo;
import com.xdp.repository.PurchaseOrderItemRepository;
import com.xdp.repository.PurchaseOrderRepository;
import com.xdp.scm_po.sdk.api.SharedPoHeaderAPI;
import com.xdp.scm_po.sdk.dto.PoHeaderDTO;
import com.xdp.scm_po.sdk.dto.request.PoCreateRequest;
import com.xdp.scm_po.sdk.dto.response.PoCreateResponse;
import com.xdp.scm_po.sdk.dto.response.PoInfoMessageDTO;
import com.xdp.utils.enums.ErpSyncStateEnum;
import com.xdp.utils.enums.PurchaseOrderStateEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Đồng bộ PO Mua sắm đã duyệt sang PO mua hàng ERP qua scm-po-sdk
 * ({@code /po-header/validate} rồi {@code /po-header/create}).
 *
 * <p>Hai đường vào:
 * <ul>
 *   <li><b>Tự động</b> — workflow duyệt PO xong ({@code /purchase-order/sync-approve}) thì
 *       {@link PurchaseOrderErpSyncListener} gọi {@link #syncAfterApproval} SAU KHI giao dịch duyệt đã
 *       commit. Lỗi ERP không làm hỏng việc duyệt — chỉ ghi lại để đồng bộ tay.</li>
 *   <li><b>Bằng tay</b> — {@code POST /purchase-order/{id}/sync-erp} gọi {@link #syncManual}, dùng khi lần
 *       tự động lỗi.</li>
 * </ul>
 *
 * <p>KHÔNG {@code @Transactional}: trạng thái đồng bộ được ghi bằng các câu UPDATE riêng
 * ({@link PurchaseOrderRepository#claimErpSync}, {@link PurchaseOrderRepository#markErpSyncResult}), mỗi câu tự
 * commit. Bọc chung một giao dịch thì lúc scm-po lỗi, cả trạng thái FAILED cũng bị rollback và người
 * dùng không biết vì sao PO chưa sang ERP.
 */
@Service
@Slf4j
public class PurchaseOrderErpSyncService {

    /** Lần đồng bộ treo quá lâu (service chết giữa chừng) thì cho giành lại. */
    static final Duration STALE_SYNCING = Duration.ofMinutes(10);
    private static final int MAX_MESSAGE = 5000;

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final ContractRepo contractRepo;
    private final UnitSharedService unitSharedService;
    private final ExchangeSharedService exchangeSharedService;
    private final SharedPoHeaderAPI sharedPoHeaderAPI;
    private final ErpPoConfig erpPoConfig;

    /** Số HĐ của PO theo hợp đồng eContract. Inject qua field để không đổi chữ ký constructor. */
    @Autowired(required = false)
    private EContractClient eContractClient;

    public PurchaseOrderErpSyncService(PurchaseOrderRepository purchaseOrderRepository,
                                       PurchaseOrderItemRepository purchaseOrderItemRepository,
                                       ContractRepo contractRepo,
                                       UnitSharedService unitSharedService,
                                       ExchangeSharedService exchangeSharedService,
                                       SharedPoHeaderAPI sharedPoHeaderAPI,
                                       @Value("${nspace.erp-po.type:}") String type,
                                       @Value("${nspace.erp-po.trans-type:}") String transType,
                                       @Value("${nspace.erp-po.purchase-type:}") String purchaseType,
                                       @Value("${nspace.erp-po.pur-org-id:#{null}}") Long purOrgId,
                                       @Value("${nspace.erp-po.pur-group-id:#{null}}") Long purGroupId,
                                       @Value("${nspace.erp-po.order-status:}") String orderStatus,
                                       @Value("${nspace.erp-po.tolerance-type:}") String toleranceType,
                                       @Value("${nspace.erp-po.tolerance-rate:#{null}}") BigDecimal toleranceRate,
                                       @Value("${nspace.erp-po.org-id:#{null}}") Long orgId) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.purchaseOrderItemRepository = purchaseOrderItemRepository;
        this.contractRepo = contractRepo;
        this.unitSharedService = unitSharedService;
        this.exchangeSharedService = exchangeSharedService;
        this.sharedPoHeaderAPI = sharedPoHeaderAPI;
        this.erpPoConfig = ErpPoConfig.builder()
                .type(type).transType(transType).purchaseType(purchaseType)
                .purOrgId(purOrgId).purGroupId(purGroupId).orderStatus(orderStatus)
                .toleranceType(toleranceType).toleranceRate(toleranceRate).orgId(orgId)
                .build();
    }

    /** Kết quả trả cho API đồng bộ tay. */
    public record ErpSyncResult(Long id, String purchaseOrderCode, String erpSyncState,
                                String erpPoCode, Long erpPoId, String erpSyncMessage, Instant erpSyncedAt) {
        static ErpSyncResult of(PurchaseOrder po) {
            return new ErpSyncResult(po.getId(), po.getPurchaseOrderCode(), po.getErpSyncState(),
                    po.getErpPoCode(), po.getErpPoId(), po.getErpSyncMessage(), po.getErpSyncedAt());
        }
    }

    /**
     * Gọi sau khi PO được duyệt. Không ném lỗi: PO đã đồng bộ hoặc đang đồng bộ thì bỏ qua, lỗi ERP thì
     * ghi FAILED.
     */
    public void syncAfterApproval(Long cid, String uid, Long id) {
        try {
            sync(cid, uid, id, false);
        } catch (Exception ex) {
            log.error("erp-po: tự đồng bộ PO {} (tenant {}) thất bại: {}", id, cid, ex.getMessage(), ex);
        }
    }

    /** Đồng bộ tay. Ném {@link BusinessException} khi không đồng bộ được để người dùng thấy lý do. */
    public ErpSyncResult syncManual(Long cid, String uid, Long id) {
        return sync(cid, uid, id, true);
    }

    ErpSyncResult sync(Long cid, String uid, Long id, boolean manual) {
        PurchaseOrder po = load(cid, id);
        if (!PurchaseOrderStateEnum.APPROVED.getValue().equals(po.getPoState())) {
            return reject(manual, po, "PO " + po.getPurchaseOrderCode()
                    + " chưa được phê duyệt, chưa đồng bộ được sang PO mua hàng ERP");
        }
        if (po.getErpPoCode() != null) {
            return reject(manual, po, "PO " + po.getPurchaseOrderCode()
                    + " đã đồng bộ sang PO mua hàng ERP " + po.getErpPoCode());
        }

        Instant now = Instant.now();
        int claimed = purchaseOrderRepository.claimErpSync(cid, id, ErpSyncStateEnum.SYNCING.getValue(),
                now, now.minus(STALE_SYNCING));
        if (claimed == 0) {
            // Một lần khác vừa giành trước, hoặc vừa đồng bộ xong giữa lúc load và lúc giành.
            return reject(manual, load(cid, id), "PO " + po.getPurchaseOrderCode()
                    + " đang được đồng bộ sang ERP, thử lại sau ít phút");
        }

        String erpPoCode = null;
        Long erpPoId = null;
        String state;
        String message;
        try {
            List<PurchaseOrderItem> items = activeItems(id);
            PoCreateRequest request = PurchaseOrderErpMapper.toCreateRequest(po, items,
                    unitCodes(cid, items), contractNo(cid, uid, po), exchangeRate(cid, po, items), erpPoConfig);
            RequestContext ctx = RequestContext.of(cid, uid);

            // validate trước: lỗi dữ liệu trả về đủ thông điệp mà chưa sinh chứng từ nào bên ERP.
            sharedPoHeaderAPI.validatePo(ctx, request);
            PoCreateResponse response = sharedPoHeaderAPI.createPo(ctx, request);

            PoHeaderDTO created = response == null ? null : response.getHeader();
            if (response == null || response.isError() || created == null || created.getCode() == null) {
                state = ErpSyncStateEnum.FAILED.getValue();
                message = describeErrors(response, items);
            } else {
                state = ErpSyncStateEnum.SYNCED.getValue();
                erpPoCode = created.getCode();
                erpPoId = created.getId();
                message = null;
                log.info("erp-po: PO {} (tenant {}) đã tạo PO mua hàng ERP {}",
                        po.getPurchaseOrderCode(), cid, erpPoCode);
            }
        } catch (Exception ex) {
            state = ErpSyncStateEnum.FAILED.getValue();
            message = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
            log.warn("erp-po: PO {} (tenant {}) đồng bộ ERP lỗi: {}", po.getPurchaseOrderCode(), cid, message, ex);
        }

        purchaseOrderRepository.markErpSyncResult(cid, id, state, erpPoCode, erpPoId,
                truncate(message), Instant.now());
        PurchaseOrder result = load(cid, id);
        if (manual && ErpSyncStateEnum.FAILED.getValue().equals(state)) {
            throw new BusinessException("Đồng bộ PO mua hàng ERP thất bại: " + truncate(message));
        }
        return ErpSyncResult.of(result);
    }

    private ErpSyncResult reject(boolean manual, PurchaseOrder po, String reason) {
        if (manual) {
            throw new BusinessException(reason);
        }
        log.info("erp-po: bỏ qua tự đồng bộ — {}", reason);
        return ErpSyncResult.of(po);
    }

    private PurchaseOrder load(Long cid, Long id) {
        return purchaseOrderRepository.findByIdAndCompanyId(id, cid)
                .filter(po -> Objects.equals(po.getStatus(), Constants.ENTITY_ACTIVE))
                .orElseThrow(() -> new BusinessException("Không tìm thấy PO Mua sắm id " + id));
    }

    /** findAllByPurchaseOrderId trả cả dòng đã xoá mềm — dòng xoá rồi không được sang ERP. */
    private List<PurchaseOrderItem> activeItems(Long poId) {
        return purchaseOrderItemRepository.findAllByPurchaseOrderId(poId).stream()
                .filter(i -> Objects.equals(i.getStatus(), Constants.ENTITY_ACTIVE))
                .toList();
    }

    /**
     * PO Mua sắm lưu id đơn vị tính, PO mua hàng ERP nhận mã.
     *
     * <p>Tra qua SDK {@code /unit/list?type=all}, đúng nguồn màn PO dùng. KHÔNG dùng {@code MdService.listUnit} (danh
     * mục riêng của ebidding-md, không có các đơn vị này) hay {@code MdService.listUnitMDM} (trên beta 09/11/2026 trả
     * rỗng dù MD trả 200 vì hàm đó nuốt mọi exception). SDK có lỗi thì ném ra, được ghi vào {@code erpSyncMessage}.
     */
    private Map<String, String> unitCodes(Long cid, List<PurchaseOrderItem> items) {
        if (items.stream().allMatch(i -> i.getUnitId() == null)) {
            return Collections.emptyMap();
        }
        return unitSharedService.getAllUnitInfoByCompany(cid, null, Constants.ENTITY_ACTIVE).stream()
                .filter(u -> u.getId() != null && u.getCode() != null)
                .collect(Collectors.toMap(u -> String.valueOf(u.getId()), UnitInfo::getCode, (x, y) -> x, HashMap::new));
    }

    /**
     * Tỷ giá về tiền cơ sở: scm-po bắt buộc nhưng PO Mua sắm thường để trống. Tra theo ngày đặt hàng;
     * {@code isThrow = true} để thiếu tỷ giá thì ghi lỗi rõ thay vì gửi sang ERP một con số sai.
     */
    private BigDecimal exchangeRate(Long cid, PurchaseOrder po, List<PurchaseOrderItem> items) {
        if (po.getExchangeRate() != null) {
            return po.getExchangeRate();
        }
        if (items.isEmpty() || po.getOrderDate() == null) {
            return null; // mapper báo đúng lý do thiếu dữ liệu
        }
        String currency = PurchaseOrderErpMapper.resolveCurrency(po, items);
        return exchangeSharedService.exchangeFromToBaseCurrency(cid, currency, BigDecimal.ONE, po.getOrderDate(), true);
    }

    /** Số hợp đồng khi PO tham chiếu hợp đồng. PO mua nhỏ lẻ không có hợp đồng thì để trống, không gửi mã gói thầu. */
    private String contractNo(Long cid, String uid, PurchaseOrder po) {
        if (po.getReferenceItemId() == null) {
            return null;
        }
        boolean legacy = "CONTRACT".equalsIgnoreCase(po.getObjectType());
        boolean econtract = "ECONTRACT".equalsIgnoreCase(po.getObjectType());
        if (!legacy && !econtract) {
            return null;
        }
        try {
            Long contractId = Long.valueOf(po.getReferenceItemId());
            if (econtract) {
                // HĐ quản lý ở eContract: không lấy được số HĐ thì vẫn đẩy PO, chỉ thiếu số HĐ.
                return eContractClient == null ? null : eContractClient.getContractNumber(cid, uid, contractId);
            }
            return contractRepo.findById(contractId)
                    .map(Contract::getContractNumber).orElse(null);
        } catch (NumberFormatException ex) {
            log.warn("erp-po: PO {} có referenceItemId không hợp lệ: {}", po.getPurchaseOrderCode(), po.getReferenceItemId());
            return null;
        }
    }

    /** Gom lỗi từng dòng scm-po trả về (khoá theo checkId = id dòng PO Mua sắm) thành một thông điệp. */
    static String describeErrors(PoCreateResponse response, List<PurchaseOrderItem> items) {
        if (response == null) {
            return "scm-po không trả kết quả";
        }
        Map<Long, String> codeById = items.stream()
                .filter(i -> i.getId() != null)
                .collect(Collectors.toMap(PurchaseOrderItem::getId,
                        i -> i.getPurchaseOrderItemCode() == null ? String.valueOf(i.getId()) : i.getPurchaseOrderItemCode(),
                        (a, b) -> a));
        List<String> parts = new ArrayList<>();
        Map<Long, List<PoInfoMessageDTO>> info = response.getItem() == null ? null : response.getItem().getInfoMessages();
        if (info != null) {
            info.forEach((checkId, messages) -> {
                if (messages == null) {
                    return;
                }
                String line = codeById.getOrDefault(checkId, String.valueOf(checkId));
                for (PoInfoMessageDTO m : messages) {
                    if (m == null || m.getMessage() == null) {
                        continue;
                    }
                    parts.add("Dòng " + line + (m.getField() == null ? "" : " [" + m.getField() + "]")
                            + ": " + m.getMessage());
                }
            });
        }
        if (parts.isEmpty()) {
            return response.getHeader() == null || response.getHeader().getCode() == null
                    ? "scm-po không trả mã PO mua hàng"
                    : "scm-po báo lỗi nhưng không kèm chi tiết";
        }
        return String.join("; ", parts);
    }

    private static String truncate(String s) {
        if (s == null) {
            return null;
        }
        return s.length() <= MAX_MESSAGE ? s : s.substring(0, MAX_MESSAGE - 1) + "…";
    }
}
