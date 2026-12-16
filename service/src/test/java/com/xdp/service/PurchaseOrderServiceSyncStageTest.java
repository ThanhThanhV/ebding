package com.xdp.service;

import com.xdp.dto.PurchaseOrderDTO;
import com.xdp.fm.sdk.api.SharedTransactionAPI;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Constants;
import com.xdp.model.PurchaseOrder;
import com.xdp.repository.PurchaseOrderItemRepository;
import com.xdp.repository.PurchaseOrderRepository;
import com.xdp.service.erp.PurchaseOrderApprovedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Callback duyệt của quy trình. Tái hiện lỗi beta 09/11/2026: PO không có budgetSpendingId mà vẫn gọi
 * FM {@code change-status/null/1} → 400 FM-4008 → rollback việc duyệt, PO kẹt NEW và không sang ERP.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PurchaseOrderServiceSyncStageTest {

    private static final Long CID = 7L;
    private static final Long PO_ID = 100L;
    private static final Map<String, Object> REQ = Map.of("rootId", PO_ID);

    @Mock
    PurchaseOrderRepository purchaseOrderRepository;
    @Mock
    PurchaseOrderItemRepository purchaseOrderItemRepository;
    @Mock
    SharedTransactionAPI shareTransactionAPI;
    @Mock
    ApplicationEventPublisher eventPublisher;
    @Mock
    FmGateService fmGateService;

    @InjectMocks
    PurchaseOrderService service;

    private PurchaseOrder po;

    @BeforeEach
    void setUp() {
        po = new PurchaseOrder() {
            @Override
            public boolean isNew() {
                return false; // bản ghi đã có trong DB
            }
        };
        po.setId(PO_ID);
        when(purchaseOrderRepository.findByCompanyIdAndStatusAndId(CID, Constants.ENTITY_ACTIVE, PO_ID))
                .thenReturn(Optional.of(po));
    }

    @Test
    void approveWithoutBudgetSkipsFmAndDoesNotTriggerErpSync() {
        service.syncApprove(CID, "u1", REQ);

        assertThat(po.getPoState()).isEqualTo("APPROVED");
        verifyNoInteractions(shareTransactionAPI);
        // Đã ngắt đồng bộ scm-po sau khi duyệt (16/12/2026).
        verify(eventPublisher, never()).publishEvent(any(Object.class));
    }

    @Test
    void approveSkipsFmWhenTenantDisabledFm() {
        po.setBudgetSpendingId(55L);
        when(fmGateService.isFmEnabled(CID, "u1")).thenReturn(false);

        service.syncApprove(CID, "u1", REQ);

        verifyNoInteractions(shareTransactionAPI);
        // Đã ngắt đồng bộ scm-po sau khi duyệt (16/12/2026).
        verify(eventPublisher, never()).publishEvent(any(Object.class));
    }

    @Test
    void approveWithBudgetStillSyncsFm() {
        po.setBudgetSpendingId(55L);
        when(fmGateService.isFmEnabled(CID, "u1")).thenReturn(true);

        service.syncApprove(CID, "u1", REQ);

        verify(shareTransactionAPI).changeStatus(any(), eq(55L), eq(1));
        // Đã ngắt đồng bộ scm-po sau khi duyệt (16/12/2026).
        verify(eventPublisher, never()).publishEvent(any(Object.class));
    }

    /** FM lỗi thật khi PO có ngân sách: vẫn phải chặn duyệt và không được sang ERP. */
    @Test
    void realFmFailureBlocksApprovalAndErpSync() {
        po.setBudgetSpendingId(55L);
        when(fmGateService.isFmEnabled(CID, "u1")).thenReturn(true);
        when(shareTransactionAPI.changeStatus(any(), anyLong(), any())).thenThrow(new RuntimeException("fm down"));

        assertThatThrownBy(() -> service.syncApprove(CID, "u1", REQ)).hasMessageContaining("fm down");

        verify(eventPublisher, never()).publishEvent(any(Object.class));
    }

    @Test
    void cancelWithoutBudgetDoesNotCallFm() {
        service.synCancel(CID, "u1", REQ);

        assertThat(po.getPoState()).isEqualTo("CANCELLED");
        verifyNoInteractions(shareTransactionAPI);
        verify(eventPublisher, never()).publishEvent(any(Object.class));
    }

    // ---- TASK-999001: callback "trả lại" (sync-return) → poState = RETURNED ----

    @Test
    void returnSetsStateReturnedAndSaves() {
        service.syncReturn(CID, "u1", REQ);

        assertThat(po.getPoState()).isEqualTo("RETURNED");
        verify(purchaseOrderRepository).save(po);
    }

    @Test
    void returnWithBudgetSyncsFmAsReturnedState6() {
        po.setBudgetSpendingId(55L);
        when(fmGateService.isFmEnabled(CID, "u1")).thenReturn(true);

        service.syncReturn(CID, "u1", REQ);

        verify(shareTransactionAPI, times(1)).changeStatus(any(), eq(55L), eq(6));
    }

    @Test
    void returnWithoutRootIdIsRejected() {
        assertThatThrownBy(() -> service.syncReturn(CID, "u1", Map.of()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("RootId không tồn tại");
        verify(purchaseOrderRepository, never()).save(any());
    }

    @Test
    void returnForUnknownPoIsRejected() {
        assertThatThrownBy(() -> service.syncReturn(CID, "u1", Map.of("rootId", 999L)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Không tìm thấy yêu cầu");
        verify(purchaseOrderRepository, never()).save(any());
    }

    @Test
    void returnWithoutBudgetOrWithFmDisabledSkipsFmButStillSaves() {
        service.syncReturn(CID, "u1", REQ); // không có budgetSpendingId
        assertThat(po.getPoState()).isEqualTo("RETURNED");

        po.setBudgetSpendingId(55L);
        when(fmGateService.isFmEnabled(CID, "u1")).thenReturn(false); // có ngân sách nhưng tenant tắt FM
        service.syncReturn(CID, "u1", REQ);

        verifyNoInteractions(shareTransactionAPI);
        verify(purchaseOrderRepository, times(2)).save(po);
    }

    @Test
    void returnFailsWhenFmFails() {
        po.setBudgetSpendingId(55L);
        when(fmGateService.isFmEnabled(CID, "u1")).thenReturn(true);
        when(shareTransactionAPI.changeStatus(any(), anyLong(), any())).thenThrow(new RuntimeException("fm down"));

        assertThatThrownBy(() -> service.syncReturn(CID, "u1", REQ))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("fm down");
    }

    @Test
    void returnDoesNotPublishErpApprovedEvent() {
        service.syncReturn(CID, "u1", REQ);

        verify(eventPublisher, never()).publishEvent(any(Object.class));
    }

    /** Không chặn sửa theo poState: PO đang RETURNED vẫn update được (khóa chỉ nằm ở FE). */
    @Test
    void updateIsNotBlockedWhenPoStateIsReturned() {
        po.setPoState("RETURNED");
        when(purchaseOrderRepository.findById(PO_ID)).thenReturn(Optional.of(po));
        PurchaseOrderDTO payload = PurchaseOrderDTO.builder().id(PO_ID).purchaseOrderItemList(List.of()).build();

        assertThat(service.update(payload, "u1", CID)).isEqualTo("Success");
        verify(purchaseOrderRepository, atLeastOnce()).save(po);
    }

    /** Hủy PO ở RETURNED vẫn bị từ chối (hủy chỉ cho NEW) — hành vi không đổi. */
    @Test
    void cancelIsStillRejectedWhenPoStateIsReturned() {
        po.setPoState("RETURNED");
        when(purchaseOrderRepository.findById(PO_ID)).thenReturn(Optional.of(po));

        assertThatThrownBy(() -> service.cancelIntegration(CID, "u1", PO_ID))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Không thể huỷ");
        verifyNoInteractions(shareTransactionAPI);
    }
}
