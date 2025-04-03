package com.xdp.utils.constant;

import lombok.Getter;

import java.util.Objects;

/**
 * Loại Hoạt động tham gia đấu thầu
 * */
@Getter
public enum BiddingActivities {
    TC("SUP_RATE_01"),//Thi Công     TVTK((short) 1),
    TVTK("SUP_RATE_02"),//Tư vấn thiết kế    TVTK((short) 1),
    TVKLQS("SUP_RATE_04"),//Tư vấn khối lượng QA( Quantity Surveyor- Dự án, quản lí chi phí)
    TVGSQLDA("SUP_RATE_03"),//Tư vấn giám sát và quản lí dự án
    NCCNN("SUP_RATE_05"),// Nhà cung cấp nước ngoài,
    HHDVPVDADB("SUP_RATE_06"),//PRO HH-DV Phục vụ dự án,D&B(Design and Build), Hoạt động, MKT
    DVQLVH("SUP_RATE_07"), //Pro-Đơn vụ quản lí vận hành toà nhà, chung cư,
    BCCGH("SUP_RATE_08");//Nhà cung cấp bảo hiểm


    private final String code;

    BiddingActivities(String code) {
        this.code = code;
    }


    public static BiddingActivities fromCodeToValue(String code) {
        for (BiddingActivities biddingActivities : BiddingActivities.values()) {
            if (Objects.equals(biddingActivities.getCode(), code)) {
                return biddingActivities;
            }
        }
        throw new IllegalArgumentException("Unexpected code: " + code);
    }

    public static String fromValueToCode(BiddingActivities value) {
        for (BiddingActivities biddingActivities : BiddingActivities.values()) {
            if (biddingActivities == value) {
                return biddingActivities.getCode();
            }
        }
        throw new IllegalArgumentException("Unexpected value: " + value);
    }
}
