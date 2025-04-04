package com.xdp.utils.constant;

import lombok.Getter;

import java.util.Objects;

/**
 * Loại Hoạt động tham gia đấu thầu
 * */
@Getter
public enum BiddingActivities {
    TC("TC"),//Thi Công     TVTK((short) 1),
    TVTK("TVTK"),//Tư vấn thiết kế    TVTK((short) 1),
    TVKLQS("TVKLQS"),//Tư vấn khối lượng QA( Quantity Surveyor- Dự án, quản lí chi phí)
    TVGSQLDA("TVGSQLDA"),//Tư vấn giám sát và quản lí dự án
    NCCNN("NCCNN"),// Nhà cung cấp nước ngoài,
    HHDVPVDADB("HHDVPVDADB"),//PRO HH-DV Phục vụ dự án,D&B(Design and Build), Hoạt động, MKT
    DVQLVH("DVQLVH"), //Pro-Đơn vụ quản lí vận hành toà nhà, chung cư,
    NCCBH("NCCBH");//Nhà cung cấp bảo hiểm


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
