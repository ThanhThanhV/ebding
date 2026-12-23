package com.xdp.command;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PoGrIntegrationConfigCommand implements Serializable {
    @NotNull
    @Min(0)
    @Max(1)
    private Integer integratePoGr; // 1: tích hợp PO-GR, 0: E-Bidding độc lập

    @Size(max = 500)
    private String note;           // Ghi chú / Lý do thay đổi

    @Size(max = 50)
    private String defaultScmType;         // Loại mua hàng scm-po (mã PurType) cho PR đồng bộ sang; null = giữ nguyên

    @Size(max = 30)
    private String defaultScmPurchaseType; // centralized / decentralized; null = giữ nguyên

    @Min(0)
    @Max(1)
    private Integer allowDirectPo; // 1: cho phép tạo PO trực tiếp, 0: không cho phép; null = giữ nguyên. Chỉ áp dụng khi integratePoGr = 1
}
