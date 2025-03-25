package com.xdp.utils.constant;

import lombok.Getter;

/**
 * Loại Hoạt động tham gia đấu thầu
 * */
@Getter
public enum BiddingActivities {
    TC((short) 0),//Thi Công     TVTK((short) 1),
    TVTK((short) 1),//Tư vấn thiết kế    TVTK((short) 1),
    TVKLQS((short) 2),//Tư vấn khối lượng QA( Quantity Surveyor- Dự án, quản lí chi phí)
    TVGSQLDA((short) 3),//Tư vấn giám sát và quản lí dự án
    NCCNN((short) 4),// Nhà cung cấp nước ngoài,
    HHDVPVDADB((short) 5),//PRO HH-DV Phục vụ dự án,D&B(Design and Build), Hoạt động, MKT
    DVQLVH((short) 6), //Pro-Đơn vụ quản lí vận hành toà nhà, chung cư,
    BCCGH((short) 7);//Nhà cung cấp bảo hiểm


    private final short code;

    BiddingActivities(short code) {
        this.code = code;
    }


    public static BiddingActivities fromCodeToValue(short code) {
        for (BiddingActivities biddingActivities : BiddingActivities.values()) {
            if (biddingActivities.getCode() == code) {
                return biddingActivities;
            }
        }
        throw new IllegalArgumentException("Unexpected code: " + code);
    }

    public static Short fromValueToCode(BiddingActivities value) {
        for (BiddingActivities biddingActivities : BiddingActivities.values()) {
            if (biddingActivities == value) {
                return biddingActivities.getCode();
            }
        }
        throw new IllegalArgumentException("Unexpected value: " + value);
    }
}
