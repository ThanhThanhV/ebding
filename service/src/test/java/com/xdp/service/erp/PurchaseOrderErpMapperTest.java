package com.xdp.service.erp;

import com.xdp.model.PurchaseOrder;
import com.xdp.model.PurchaseOrderItem;
import com.xdp.scm_po.sdk.dto.PoHeaderDTO;
import com.xdp.scm_po.sdk.dto.PoTransactionDTO;
import com.xdp.scm_po.sdk.dto.request.PoCreateRequest;
import com.xdp.scm_po.sdk.dto.response.PoCreateResponse;
import com.xdp.scm_po.sdk.dto.response.PoInfoMessageDTO;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** PO Mua sắm → PO mua hàng ERP (scm-po-sdk 4.0.19). */
class PurchaseOrderErpMapperTest {

    private static PurchaseOrder po() {
        PurchaseOrder po = PurchaseOrder.builder()
                .id(100L)
                .purchaseOrderCode("PO-2026-001")
                .purchaseOrderName("Mua máy chủ")
                .description("Theo HĐ 01")
                .vendorCode(" NCC01 ")
                .term("Z030")
                .requester("u-req")
                .inChargeUserId("u-pic")
                .exchangeRate(BigDecimal.ONE)
                .build();
        po.setCompanyId(7L);
        return po;
    }

    /** Màn ui-ebidding: preTaxPrice = thành tiền trước thuế cả dòng, tax = %, totalAmount = sau thuế. */
    private static PurchaseOrderItem item(Long id, String code, int qty, String unitPrice,
                                          String preTax, String tax, String afterTax) {
        return PurchaseOrderItem.builder()
                .id(id)
                .purchaseOrderItemCode(code)
                .unitId("u1")
                .quantity(qty)
                .unitPrice(new BigDecimal(unitPrice))
                .preTaxPrice(preTax == null ? null : new BigDecimal(preTax))
                .tax(tax == null ? null : new BigDecimal(tax))
                .totalAmount(afterTax == null ? null : new BigDecimal(afterTax))
                .currencyCode("VND")
                .description("ghi chú " + code)
                .build();
    }

    @Test
    void mapsHeaderAndLinesWithPurchaseOrderMoneyConvention() {
        ErpPoConfig cfg = ErpPoConfig.builder().purchaseType(" NB ").purOrgId(11L).purGroupId(22L).build();
        PoCreateRequest req = PurchaseOrderErpMapper.toCreateRequest(po(),
                List.of(item(1L, "HH01", 2, "1000", "2000", "10", "2200"),
                        item(2L, "HH02", 3, "500", "1500", "8", "1620")),
                Map.of("u1", "CAI"), "HD-01", cfg);

        PoHeaderDTO h = req.getHeader();
        assertThat(h.getCompanyId()).isEqualTo(7L);
        assertThat(h.getCode()).as("mã do scm-po sinh").isNull();
        assertThat(h.getStatus()).as("sang ERP là bản nháp (SCM status 5 = Mới)").isEqualTo(5);
        assertThat(h.getName()).isEqualTo("Mua máy chủ");
        assertThat(h.getSupplier()).isEqualTo("NCC01");
        assertThat(h.getContractNo()).isEqualTo("HD-01");
        assertThat(h.getCurrency()).isEqualTo("VND");
        assertThat(h.getPaymentTerm()).isEqualTo("Z030");
        assertThat(h.getRequester()).isEqualTo("u-req");
        assertThat(h.getResponsibleId()).isEqualTo("u-pic");
        assertThat(h.getBaseAmount()).isEqualByComparingTo("3500");
        assertThat(h.getTotalAmount()).isEqualByComparingTo("3820");
        assertThat(h.getPurchaseType()).isEqualTo("NB");
        assertThat(h.getPurOrgId()).isEqualTo(11L);
        assertThat(h.getPurGroupId()).isEqualTo(22L);
        assertThat(h.getType()).as("cấu hình trống → không gửi").isNull();

        assertThat(req.getItem().isShowError()).isTrue();
        List<PoTransactionDTO> txs = req.getItem().getTransactions();
        assertThat(txs).hasSize(2);
        PoTransactionDTO t = txs.get(0);
        assertThat(t.getCheckId()).isEqualTo(1L);
        assertThat(t.getItemCode()).isEqualTo("HH01");
        assertThat(t.getUnit()).isEqualTo("CAI");
        assertThat(t.getQuantity()).isEqualByComparingTo("2");
        assertThat(t.getUnitCost()).isEqualByComparingTo("1000");
        assertThat(t.getFinalUnitCost()).isEqualByComparingTo("1000");
        assertThat(t.getTaxRate()).isEqualByComparingTo("10");
        assertThat(t.getTaxAmount()).isEqualByComparingTo("200");
        assertThat(t.getTotalAmount()).isEqualByComparingTo("2000");
        assertThat(t.getTotalAmountAfterTax()).isEqualByComparingTo("2200");
        assertThat(t.getRefId()).as("PR của ebidding không phải PR của scm-po").isNull();
    }

    @Test
    void derivesAmountsWhenLineTotalsMissing() {
        PurchaseOrderItem i = item(1L, "HH01", 4, "250", null, "10", null);
        i.setDiscountAmount(new BigDecimal("100"));
        PoTransactionDTO t = PurchaseOrderErpMapper.toCreateRequest(po(), List.of(i), Map.of(), null, null)
                .getItem().getTransactions().get(0);

        assertThat(t.getTotalAmount()).isEqualByComparingTo("900");          // 4*250 - 100
        assertThat(t.getTotalAmountAfterTax()).isEqualByComparingTo("990");  // + 10%
        assertThat(t.getFinalUnitCost()).isEqualByComparingTo("225");
        assertThat(t.getUnit()).as("không có mã đơn vị tương ứng").isNull();
    }

    @Test
    void rejectsMixedCurrencies() {
        PurchaseOrderItem usd = item(2L, "HH02", 1, "10", "10", "0", "10");
        usd.setCurrencyCode("USD");
        assertThatThrownBy(() -> PurchaseOrderErpMapper.toCreateRequest(po(),
                List.of(item(1L, "HH01", 1, "10", "10", "0", "10"), usd), Map.of(), null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("nhiều loại tiền");
    }

    @Test
    void rejectsMissingVendorItemsOrQuantity() {
        PurchaseOrder noVendor = po();
        noVendor.setVendorCode(" ");
        assertThatThrownBy(() -> PurchaseOrderErpMapper.toCreateRequest(noVendor,
                List.of(item(1L, "HH01", 1, "10", null, null, null)), Map.of(), null, null))
                .hasMessageContaining("nhà cung cấp");

        assertThatThrownBy(() -> PurchaseOrderErpMapper.toCreateRequest(po(), List.of(), Map.of(), null, null))
                .hasMessageContaining("không có dòng hàng");

        assertThatThrownBy(() -> PurchaseOrderErpMapper.toCreateRequest(po(),
                List.of(item(1L, "HH01", 0, "10", null, null, null)), Map.of(), null, null))
                .hasMessageContaining("HH01").hasMessageContaining("số lượng");
    }

    @Test
    void describesLineErrorsByItemCode() {
        PoCreateResponse res = new PoCreateResponse(null, new PoCreateResponse.Item(true,
                Map.of(1L, List.of(new PoInfoMessageDTO("unit", "Đơn vị tính không tồn tại")))));

        String msg = PurchaseOrderErpSyncService.describeErrors(res,
                List.of(item(1L, "HH01", 1, "10", null, null, null)));

        assertThat(msg).isEqualTo("Dòng HH01 [unit]: Đơn vị tính không tồn tại");
        assertThat(PurchaseOrderErpSyncService.describeErrors(null, List.of())).contains("không trả kết quả");
        assertThat(PurchaseOrderErpSyncService.describeErrors(new PoCreateResponse(), List.of()))
                .contains("không trả mã");
    }
}
