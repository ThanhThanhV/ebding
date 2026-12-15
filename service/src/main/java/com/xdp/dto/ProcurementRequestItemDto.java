package com.xdp.dto;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProcurementRequestItemDto {
    private Long id;
    private Long companyId;
    //thông tin chung ycms:
    private Long procurementPlanId; // Kế hoạch mua sắm
    private Integer prType; // Loại yêu cầu mua sắm
    private String prCode; // Mã yêu cầu mua sắm
    private Instant startDate; // Ngày yêu cầu mua sắm
    private String prName; // Tên yêu cầu mua sắm
    private String receivingLocation; // dia diem nhan hang
    private String priorityId; // Mức độ khẩn cấp
    private String necessity; // Lý do cần cấp

    //Thong tin chi tiết ycms
    private String requester; // Người yêu cầu
    private String requestUnitId; // Đơn vị yêu cầu
    private String budget; //ngan sach mua sam
    private String capitalSourceId; // Nguồn vốn
    private String capitalSourceCode; // Nguồn vốn
    private String signingVendorId; // Pháp nhân ký hợp đồng mua sắm
    private Instant receivingDate; //ngay giao/nhan

    //THong tin du an lien quan ycms
    private Long projectId; // Dự án liên quan
    private Long projectZone; // Dự án liên quan

    private String prState; // Trạng thái yêu cầu mua sắm
    private String masterTimeline; // Kế hoạch tổng thể (Master timeline) // thêm mới
    private String projectPosition;

    //quy trinh
    private Long processInstanceId; // ID quy trình xử lý

    private String state; // Trạng thái xử lý

    //khac--------------------------------------------------------
    private String orderTypeId; // Loại đơn hàng

    private String description; // Mô tả chi tiết yêu cầu

    private String currencyCode; // Loại tiền tệ

    private Long fundId; // ID quỹ tài chính

    private Long initiatingUnitId; // Đơn vị phát sinh yêu cầu
    private String originatingUnit; // Đơn vị phát sinh yêu cầu mua sắm // thêm mới
    private String product; //San pham hinh thanh
    private String projectCategory;  //Hang muc cong trình
    private String phase; // phase
    private String itemName;
    private String itemCode;
    private String explain;
    private String itemUnit;
    private String itemSpec;
    private BigDecimal itemQuantity;
    private BigDecimal itemTotal;
    private BigDecimal tax;
    private String costEstimationBasis;
    private String orgCode;
    private Long orgId;

    private Long itemId;
    private BigDecimal itemPrice; // Đơn giá dự kiến
    private PriceBankDto priceBank;
    private ItemDto item;

    //tich hop FM

    private String commitmentItemCode;
    private String integrationKey;
    private Long budgetTransactionId; // ID giao dịch ngân sách liên quan
    private Long refId; // id yêu cầu
    private Integer purchasePurpose; // Mục đích mua: 1 - Mua mới, 2 - Dự phòng, 3 - Thay thế
    private Instant requestDate; // Thời gian yêu cầu hàng về
    private Long warehouseId; // Kho
    private String warehouseCode;
    private String warehouseName;
    private Long siteId; // Nhà máy của kho
    private String siteCode;
    private String siteName;
    private BigDecimal stockQuantity; // Tồn kho tại thời điểm lập yêu cầu
    private Long shoppingSectorId; // Lĩnh vực mua sắm (lưu theo giá trị FE truyền)
}
