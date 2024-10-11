package com.xdp.utils.enums;

import lombok.Getter;

import java.util.List;
import java.util.Objects;
import java.util.Set;

@Getter
public enum BpVendorStateEnum {
    DRAFT("DRAFT"),
    NO_CONTRACTOR("NO_CONTRACTOR"), // chưa có nhà thầu, trong TH nhà thầu đăng ký quan tâm nhập mã số thuế sai, hoặc ko đc tạo trước trong hệ thống
    NO_ACCOUNT("NO_ACCOUNT"), // nhà thầu đã có, chưa có tài khoản
    PENDING("PENDING"), // đã có tài khoản, chờ xác nhận
    IN_PROGRESS("IN_PROGRESS"), // đang nộp hồ sơ, đã xác nhận tham gia gói thầu
    CANCELED("CANCELED"), // hủy
    REJECTED("REJECTED"), // từ chối
    RECALL("RECALL"), // Thu hồi
    APPROVED("APPROVED"),// Xác nhận, đã nộp xong hồ sơ
    PASS_TECHNICAL("PASS_TECHNICAL"); //đạt kỹ thuật

    private final String value;
    BpVendorStateEnum(String value){
        this.value = value;
    }

    public static BpVendorStateEnum of(String value) {
        for(BpVendorStateEnum s : values()){
            if (Objects.equals(s.getValue(), value)) {
                return s;
            }
        }
        return null;
    }

    public static List<String> available () {
        return List.of(
                DRAFT.getValue(),
                NO_CONTRACTOR.getValue(),
                NO_ACCOUNT.getValue(),
                PENDING.getValue(),
                IN_PROGRESS.getValue(),
                RECALL.getValue(),
                APPROVED.getValue());
    }

    public static Set<String> activation () {
        return Set.of(
                IN_PROGRESS.getValue(),
                APPROVED.getValue());
    }

    public static Set<String> hasAccount () {
        return Set.of(
                PENDING.getValue(),
                IN_PROGRESS.getValue(),
                APPROVED.getValue());
    }

    public static String getLocaleKey(String value) {
        BpVendorStateEnum s = of(value);
        if (s == null) return "state_is_not_defined";
        return "vendor_state_" + s.getValue();
    }
}
