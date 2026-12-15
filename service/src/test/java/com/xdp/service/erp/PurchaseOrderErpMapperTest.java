package com.xdp.service.erp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.model.PurchaseOrder;
import com.xdp.model.PurchaseOrderItem;
import com.xdp.scm_po.sdk.dto.PoHeaderDTO;
import com.xdp.scm_po.sdk.dto.PoTransactionDTO;
import com.xdp.scm_po.sdk.dto.request.PoCreateRequest;
import com.xdp.scm_po.sdk.dto.response.PoCreateResponse;
import com.xdp.scm_po.sdk.dto.response.PoInfoMessageDTO;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** PO Mua sắm → PO mua hàng ERP (scm-po-sdk 4.0.19). */
class PurchaseOrderErpMapperTest {

    private static final Instant ORDER_DATE = Instant.parse("2026-11-09T02:00:00Z");
    private static final Instant EXPECT_DATE = Instant.parse("2026-11-20T02:00:00Z");
    private static final Map<String, String> UNITS = Map.of("u1", "CHIEC");

    private static PurchaseOrder po() {
        PurchaseOrder po = PurchaseOrder.builder()
                .id(100L)
                .purchaseOrderCode("PO-2026-001")
                .purchaseOrderName("Mua máy chủ")
                .description("Theo HĐ 01")
                .vendorCode(" NCC01 ")
                .term("Thanh toán 30 ngày")
                .paymentTerm("Z030")
                .requester("req@x.vn")
                .inChargeUserId("Trong vòng 07 ngày kể từ ngày ký đơn đặt hàng")
                .createBy("u-create")
                .orderDate(ORDER_DATE)
                .expectTransactionDate(EXPECT_DATE)
                .type(" PO_NVL ")
                .purOrgId(11L)
                .purGroupId(22L)
                .toleranceType("limited")
                .orgId(33L)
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

    private static PurchaseOrderItem oneLine() {
        return item(1L, "HH01", 1, "10", null, null, null);
    }

    @Test
    void mapsHeaderAndLinesWithPurchaseOrderMoneyConvention() {
        PoCreateRequest req = PurchaseOrderErpMapper.toCreateRequest(po(),
                List.of(item(1L, "HH01", 2, "1000", "2000", "10", "2200"),
                        item(2L, "HH02", 3, "500", "1500", "8", "1620")),
                UNITS, "HD-01", BigDecimal.ONE);

        PoHeaderDTO h = req.getHeader();
        assertThat(h.getCompanyId()).isEqualTo(7L);
        assertThat(h.getCode()).as("gửi mã PO Mua sắm sang ERP").isEqualTo("PO-2026-001");
        assertThat(h.getStatus()).as("sang ERP là bản nháp (SCM status 5 = Mới)").isEqualTo(5);
        assertThat(h.getName()).isEqualTo("Mua máy chủ");
        assertThat(h.getSupplier()).isEqualTo("NCC01");
        assertThat(h.getContractNo()).isEqualTo("HD-01");
        assertThat(h.getCurrency()).isEqualTo("VND");
        assertThat(h.getExchangeRate()).isEqualByComparingTo("1");
        assertThat(h.getPaymentTerm()).isEqualTo("Z030");
        assertThat(h.getRequester()).isEqualTo("req@x.vn");
        assertThat(h.getBaseAmount()).isEqualByComparingTo("3500");
        assertThat(h.getTotalAmount()).isEqualByComparingTo("3820");
        assertThat(h.getType()).isEqualTo("PO_NVL");
        assertThat(h.getPurOrgId()).isEqualTo(11L);
        assertThat(h.getPurGroupId()).isEqualTo(22L);
        assertThat(h.getToleranceType()).isEqualTo("limited");
        assertThat(h.getToleranceRate()).as("PO để trống → không gửi").isNull();
        assertThat(h.getPurchaseType()).as("PO để trống → không gửi").isNull();

        assertThat(req.getItem().isShowError()).as("bật thì scm-po che lỗi dòng bằng 'không tìm thấy header'").isFalse();
        List<PoTransactionDTO> txs = req.getItem().getTransactions();
        assertThat(txs).hasSize(2);
        PoTransactionDTO t = txs.get(0);
        assertThat(t.getCheckId()).isEqualTo(1L);
        assertThat(t.getOrgId()).as("scm-po bắt buộc đơn vị yêu cầu ở mọi dòng").isEqualTo(33L);
        assertThat(txs.get(1).getOrgId()).isEqualTo(33L);
        assertThat(t.getItemCode()).isEqualTo("HH01");
        assertThat(t.getUnit()).isEqualTo("CHIEC");
        assertThat(t.getQuantity()).isEqualByComparingTo("2");
        assertThat(t.getUnitCost()).isEqualByComparingTo("1000");
        assertThat(t.getFinalUnitCost()).isEqualByComparingTo("1000");
        assertThat(t.getTaxRate()).isEqualByComparingTo("10");
        assertThat(t.getTaxAmount()).isEqualByComparingTo("200");
        assertThat(t.getTotalAmount()).isEqualByComparingTo("2000");
        assertThat(t.getTotalAmountAfterTax()).isEqualByComparingTo("2200");
        assertThat(t.getRefId()).as("PR của ebidding không phải PR của scm-po").isNull();
    }

    /** CRM không có người phụ trách (inChargeUserId là thời gian giao hàng dạng chữ), SCM không bắt buộc: để trống. */
    @Test
    void responsibleIsLeftBlank() {
        PoCreateRequest req = PurchaseOrderErpMapper.toCreateRequest(po(), List.of(oneLine()), UNITS, null, BigDecimal.ONE);

        assertThat(req.getHeader().getResponsibleId()).isNull();
    }

    /** SDK 4.0.19 không có 3 trường ngày scm-po bắt buộc: phải thật sự nằm trong JSON gửi đi. */
    @Test
    void requiredDatesAreSerializedAlthoughSdkDtoLacksThem() {
        PoCreateRequest req = PurchaseOrderErpMapper.toCreateRequest(po(), List.of(oneLine()), UNITS, null, BigDecimal.ONE);

        @SuppressWarnings("unchecked")
        Map<String, Object> json = new ObjectMapper().convertValue(req.getHeader(), Map.class);

        assertThat(json).containsEntry("orderDate", "2026-11-09T02:00:00Z")
                .containsEntry("orderRequestDate", "2026-11-09T02:00:00Z")
                .containsEntry("deliveryDate", "2026-11-20T02:00:00Z");
    }

    @Test
    void deliveryDateFallsBackToOrderDate() {
        PurchaseOrder po = po();
        po.setExpectTransactionDate(null);

        ErpPoHeaderRequest h = (ErpPoHeaderRequest) PurchaseOrderErpMapper
                .toCreateRequest(po, List.of(oneLine()), UNITS, null, BigDecimal.ONE).getHeader();

        assertThat(h.getDeliveryDate()).isEqualTo("2026-11-09T02:00:00Z");
    }

    @Test
    void reportsMissingErpFieldsByName() {
        PurchaseOrder po = po();
        po.setType(" ");
        po.setPurOrgId(null);
        po.setPurGroupId(null);
        po.setToleranceType(null);
        po.setOrgId(null);

        assertThatThrownBy(() -> PurchaseOrderErpMapper.toCreateRequest(po, List.of(oneLine()), UNITS, null, BigDecimal.ONE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("(type)")
                .hasMessageContaining("(purOrgId)")
                .hasMessageContaining("(purGroupId)")
                .hasMessageContaining("(toleranceType)")
                .hasMessageContaining("(orgId)");
    }

    @Test
    void mapsOptionalErpFieldsFromPo() {
        PurchaseOrder po = po();
        po.setTransType(" PURCHASE_ORDER ");
        po.setPurchaseType("STANDARD");
        po.setOrderStatus("NEW");
        po.setToleranceRate(new BigDecimal("5"));

        PoCreateRequest req = PurchaseOrderErpMapper.toCreateRequest(po, List.of(oneLine()), UNITS, null, BigDecimal.ONE);
        ErpPoHeaderRequest h = (ErpPoHeaderRequest) req.getHeader();

        assertThat(h.getType()).isEqualTo("PO_NVL");
        assertThat(h.getTransType()).isEqualTo("PURCHASE_ORDER");
        assertThat(h.getPurchaseType()).isEqualTo("STANDARD");
        assertThat(h.getOrderStatus()).isEqualTo("NEW");
        assertThat(h.getToleranceRate()).isEqualByComparingTo("5");
        assertThat(req.getItem().getTransactions()).extracting(PoTransactionDTO::getOrgId).containsOnly(33L);
    }

    @Test
    void rejectsMissingOrderDateOrExchangeRate() {
        PurchaseOrder noDate = po();
        noDate.setOrderDate(null);
        assertThatThrownBy(() -> PurchaseOrderErpMapper.toCreateRequest(noDate, List.of(oneLine()), UNITS, null, BigDecimal.ONE))
                .hasMessageContaining("ngày đặt hàng");

        assertThatThrownBy(() -> PurchaseOrderErpMapper.toCreateRequest(po(), List.of(oneLine()), UNITS, null, null))
                .hasMessageContaining("tỷ giá");
    }

    @Test
    void rejectsUnknownUnitInsteadOfSendingEmpty() {
        assertThatThrownBy(() -> PurchaseOrderErpMapper.toCreateRequest(po(), List.of(oneLine()), Map.of(), null, BigDecimal.ONE))
                .hasMessageContaining("HH01").hasMessageContaining("đơn vị tính");
    }

    @Test
    void derivesAmountsWhenLineTotalsMissing() {
        PurchaseOrderItem i = item(1L, "HH01", 4, "250", null, "10", null);
        i.setDiscountAmount(new BigDecimal("100"));
        PoTransactionDTO t = PurchaseOrderErpMapper.toCreateRequest(po(), List.of(i), UNITS, null, BigDecimal.ONE)
                .getItem().getTransactions().get(0);

        assertThat(t.getTotalAmount()).isEqualByComparingTo("900");          // 4*250 - 100
        assertThat(t.getTotalAmountAfterTax()).isEqualByComparingTo("990");  // + 10%
        assertThat(t.getFinalUnitCost()).isEqualByComparingTo("225");
    }

    @Test
    void rejectsMixedOrMissingCurrency() {
        PurchaseOrderItem usd = item(2L, "HH02", 1, "10", "10", "0", "10");
        usd.setCurrencyCode("USD");
        assertThatThrownBy(() -> PurchaseOrderErpMapper.toCreateRequest(po(),
                List.of(item(1L, "HH01", 1, "10", "10", "0", "10"), usd), UNITS, null, BigDecimal.ONE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("nhiều loại tiền");

        PurchaseOrderItem noCurrency = oneLine();
        noCurrency.setCurrencyCode(" ");
        assertThatThrownBy(() -> PurchaseOrderErpMapper.toCreateRequest(po(), List.of(noCurrency), UNITS, null, BigDecimal.ONE))
                .hasMessageContaining("loại tiền");
    }

    @Test
    void rejectsMissingVendorItemsOrQuantity() {
        PurchaseOrder noVendor = po();
        noVendor.setVendorCode(" ");
        assertThatThrownBy(() -> PurchaseOrderErpMapper.toCreateRequest(noVendor, List.of(oneLine()), UNITS, null, BigDecimal.ONE))
                .hasMessageContaining("nhà cung cấp");

        assertThatThrownBy(() -> PurchaseOrderErpMapper.toCreateRequest(po(), List.of(), UNITS, null, BigDecimal.ONE))
                .hasMessageContaining("không có dòng hàng");

        assertThatThrownBy(() -> PurchaseOrderErpMapper.toCreateRequest(po(),
                List.of(item(1L, "HH01", 0, "10", null, null, null)), UNITS, null, BigDecimal.ONE))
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
