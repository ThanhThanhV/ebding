package com.xdp.service.erp;

import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Constants;
import com.xdp.md.sdk.dto.UnitInfo;
import com.xdp.md.sdk.shared.ExchangeSharedService;
import com.xdp.md.sdk.shared.UnitSharedService;
import com.xdp.model.PurchaseOrder;
import com.xdp.model.PurchaseOrderItem;
import com.xdp.repository.ContractRepo;
import com.xdp.repository.PurchaseOrderItemRepository;
import com.xdp.repository.PurchaseOrderRepository;
import com.xdp.scm_po.sdk.api.SharedPoHeaderAPI;
import com.xdp.scm_po.sdk.dto.PoHeaderDTO;
import com.xdp.scm_po.sdk.dto.request.PoCreateRequest;
import com.xdp.scm_po.sdk.dto.response.PoCreateResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Luồng đồng bộ PO Mua sắm đã duyệt sang scm-po: ghi đúng kết quả, không tạo trùng, lỗi không bị nuốt. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PurchaseOrderErpSyncServiceTest {

    private static final Long CID = 7L;
    private static final Long ID = 100L;
    private static final Instant ORDER_DATE = Instant.parse("2026-11-09T02:00:00Z");

    @Mock
    PurchaseOrderRepository orderRepo;
    @Mock
    PurchaseOrderItemRepository itemRepo;
    @Mock
    ContractRepo contractRepo;
    @Mock
    UnitSharedService unitSharedService;
    @Mock
    ExchangeSharedService exchangeSharedService;
    @Mock
    SharedPoHeaderAPI api;

    private PurchaseOrderErpSyncService service;
    private PurchaseOrder po;

    @BeforeEach
    void setUp() {
        service = new PurchaseOrderErpSyncService(orderRepo, itemRepo, contractRepo,
                unitSharedService, exchangeSharedService, api);
        po = PurchaseOrder.builder().id(ID).purchaseOrderCode("PO-2026-024").purchaseOrderName("Thử").vendorCode("NCC")
                .poState("APPROVED").createBy("u-create").orderDate(ORDER_DATE)
                .type("PO_NVL").purOrgId(11L).purGroupId(22L).toleranceType("limited").orgId(33L)
                .build();
        po.setCompanyId(CID);
        po.setStatus(Constants.ENTITY_ACTIVE);

        PurchaseOrderItem item = PurchaseOrderItem.builder().id(1L).purchaseOrderItemCode("HH01").unitId("7266")
                .quantity(2).unitPrice(new BigDecimal("100")).currencyCode("USD").build();
        item.setStatus(Constants.ENTITY_ACTIVE);

        UnitInfo unit = new UnitInfo();
        unit.setId(7266L);
        unit.setCode("CHIEC");

        when(orderRepo.findByIdAndCompanyId(ID, CID)).thenReturn(Optional.of(po));
        when(orderRepo.claimErpSync(eq(CID), eq(ID), anyString(), any(), any())).thenReturn(1);
        when(itemRepo.findAllByPurchaseOrderId(ID)).thenReturn(List.of(item));
        when(unitSharedService.getAllUnitInfoByCompany(eq(CID), isNull(), eq(Constants.ENTITY_ACTIVE))).thenReturn(List.of(unit));
        when(exchangeSharedService.exchangeFromToBaseCurrency(eq(CID), eq("USD"), eq(BigDecimal.ONE), eq(ORDER_DATE), eq(true)))
                .thenReturn(new BigDecimal("26000"));
    }

    private static PoCreateResponse created(String code, Long id) {
        PoHeaderDTO header = new PoHeaderDTO();
        header.setCode(code);
        header.setId(id);
        return new PoCreateResponse(header, new PoCreateResponse.Item(false, null));
    }

    @Test
    void validatesThenCreatesAndRecordsErpCode() {
        when(api.createPo(any(), any())).thenReturn(created("ERP-PO-1", 9L));

        service.syncAfterApproval(CID, "u1", ID);

        InOrder order = inOrder(api);
        order.verify(api).validatePo(any(), any());
        ArgumentCaptor<PoCreateRequest> req = ArgumentCaptor.forClass(PoCreateRequest.class);
        order.verify(api).createPo(any(), req.capture());
        assertThat(req.getValue().getHeader().getExchangeRate()).isEqualByComparingTo("26000");
        assertThat(req.getValue().getHeader().getToleranceType()).isEqualTo("limited");
        assertThat(req.getValue().getItem().getTransactions().get(0).getOrgId()).isEqualTo(33L);
        assertThat(req.getValue().getItem().getTransactions().get(0).getUnit()).isEqualTo("CHIEC");
        verify(orderRepo).markErpSyncResult(eq(CID), eq(ID), eq("SYNCED"), eq("ERP-PO-1"), eq(9L), isNull(), any());
    }

    /** PO mua nhỏ lẻ chỉ có mã gói thầu, không có hợp đồng: Số hợp đồng bên ERP phải để trống. */
    @Test
    void smallPurchaseSendsNoContractNo() {
        po.setObjectType("UNDER50");
        po.setReferenceItemId("GT-2026-0030");
        when(api.createPo(any(), any())).thenReturn(created("ERP-PO-1", 9L));

        service.syncAfterApproval(CID, "u1", ID);

        ArgumentCaptor<PoCreateRequest> req = ArgumentCaptor.forClass(PoCreateRequest.class);
        verify(api).createPo(any(), req.capture());
        assertThat(req.getValue().getHeader().getContractNo()).isNull();
    }

    @Test
    void validateFailureIsRecordedAndCreatesNothing() {
        org.mockito.Mockito.doThrow(new BusinessException("Loại là bắt buộc")).when(api).validatePo(any(), any());

        service.syncAfterApproval(CID, "u1", ID);

        verify(api, never()).createPo(any(), any());
        verify(orderRepo).markErpSyncResult(eq(CID), eq(ID), eq("FAILED"), isNull(), isNull(), contains("Loại là bắt buộc"), any());
    }

    /** Lỗi tra đơn vị phải hiện ra, không được biến thành "không tra được mã" gây hiểu nhầm như listUnitMDM. */
    @Test
    void unitLookupErrorIsRecordedNotSwallowed() {
        when(unitSharedService.getAllUnitInfoByCompany(anyLong(), any(), any())).thenThrow(new BusinessException("Error get org: md down"));

        service.syncAfterApproval(CID, "u1", ID);

        verify(api, never()).validatePo(any(), any());
        verify(orderRepo).markErpSyncResult(eq(CID), eq(ID), eq("FAILED"), isNull(), isNull(), contains("md down"), any());
    }

    @Test
    void manualSyncReportsFailureToCaller() {
        when(exchangeSharedService.exchangeFromToBaseCurrency(anyLong(), anyString(), any(), any(), eq(true)))
                .thenThrow(new BusinessException("Không có tỷ giá USD"));

        assertThatThrownBy(() -> service.syncManual(CID, "u1", ID)).hasMessageContaining("Không có tỷ giá USD");

        verify(api, never()).createPo(any(), any());
    }

    @Test
    void notApprovedIsSkippedWithoutClaiming() {
        po.setPoState("NEW");

        service.syncAfterApproval(CID, "u1", ID);

        verify(orderRepo, never()).claimErpSync(any(), any(), any(), any(), any());
        assertThatThrownBy(() -> service.syncManual(CID, "u1", ID)).hasMessageContaining("chưa được phê duyệt");
    }

    @Test
    void alreadySyncedOrConcurrentRunCreatesNothing() {
        when(orderRepo.claimErpSync(eq(CID), eq(ID), anyString(), any(), any())).thenReturn(0);
        service.syncAfterApproval(CID, "u1", ID);
        verify(api, never()).createPo(any(), any());

        po.setErpPoCode("ERP-PO-1");
        assertThatThrownBy(() -> service.syncManual(CID, "u1", ID)).hasMessageContaining("ERP-PO-1");
        verify(api, never()).createPo(any(), any());
    }
}
