package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum CheckListTypeEnum {
    CHECK_LIST_TYPE_10("CHECK_LIST_TYPE_10"), // Tạo Thẩm định dự toán (Đơn hàng > 5 tỷ)
    CHECK_LIST_TYPE_20("CHECK_LIST_TYPE_20"), // Tạo gói thầu
    CHECK_LIST_TYPE_30("CHECK_LIST_TYPE_30"), // Trình ký Thẩm định dự toán
    CHECK_LIST_TYPE_40("CHECK_LIST_TYPE_40"), // Tạo Chủ trương và Tổ triển khai
    CHECK_LIST_TYPE_50("CHECK_LIST_TYPE_50"), // Trình ký Chủ trương và Tổ triển khai
    CHECK_LIST_TYPE_60("CHECK_LIST_TYPE_60"), // Chuyển Kế hoạch LCNT
    CHECK_LIST_TYPE_70("CHECK_LIST_TYPE_70"), // Tạo kế hoạch LCNT
    CHECK_LIST_TYPE_80("CHECK_LIST_TYPE_80"), // Xác nhận Kế hoạch LCNT
    CHECK_LIST_TYPE_90("CHECK_LIST_TYPE_90"), // Tạo bộ tiêu chí đánh giá
    CHECK_LIST_TYPE_100("CHECK_LIST_TYPE_100"), // Tạo HSMT/HSYC
    CHECK_LIST_TYPE_110("CHECK_LIST_TYPE_110"), // Trình ký KH LCNT, HSMT/HSYC, Thẩm định dự toán (nếu có)
    CHECK_LIST_TYPE_120("CHECK_LIST_TYPE_120"), // Tạo Thông báo mời thầu
    CHECK_LIST_TYPE_130("CHECK_LIST_TYPE_130"), // Đăng tải Thông báo mời thầu
    CHECK_LIST_TYPE_140("CHECK_LIST_TYPE_140"), // Tạo nhà thầu bên SAP
    CHECK_LIST_TYPE_150("CHECK_LIST_TYPE_150"), // Tạo tài khoản cho nhà thầu
    CHECK_LIST_TYPE_160("CHECK_LIST_TYPE_160"), // Thêm nhà thầu vào gói thầu
    CHECK_LIST_TYPE_170("CHECK_LIST_TYPE_170"), // Xử lý tình huống
    CHECK_LIST_TYPE_180("CHECK_LIST_TYPE_180"), // Mở thầu
    CHECK_LIST_TYPE_190("CHECK_LIST_TYPE_190"), // 1 túi: Tạo Biên bản mở HSDT
    CHECK_LIST_TYPE_200("CHECK_LIST_TYPE_200"), // 2 túi: Tạo Biên bản mở HSĐXKT
    CHECK_LIST_TYPE_210("CHECK_LIST_TYPE_210"), // Trình ký Biên bản mở HSDT
    CHECK_LIST_TYPE_220("CHECK_LIST_TYPE_220"), // Trình ký Biên bản mở HSĐXKT
    CHECK_LIST_TYPE_230("CHECK_LIST_TYPE_230"), // 1 túi: Đánh giá tổng hợp
    CHECK_LIST_TYPE_240("CHECK_LIST_TYPE_240"), // 2 túi: Tạo Biên bản mở HSĐXKT
    CHECK_LIST_TYPE_250("CHECK_LIST_TYPE_250"), // 2 túi:+ Đánh giá tổng hợp /+ Tạo Báo cáo đánh giá HSĐXKT
    CHECK_LIST_TYPE_260("CHECK_LIST_TYPE_260"), // Trình ký "ĐG Tổng hợp" và "Báo cáo ĐG HSĐXKT
    CHECK_LIST_TYPE_270("CHECK_LIST_TYPE_270"), // Tạo Báo cáo thẩm định Đánh giá HSĐXKT (nếu có)
    CHECK_LIST_TYPE_280("CHECK_LIST_TYPE_280"), // Trình ký Báo cáo thẩm định Đánh giá HSĐXKT
    CHECK_LIST_TYPE_290("CHECK_LIST_TYPE_290"), // Tạo TT/QĐ KQ Đánh giá kỹ thuật
    CHECK_LIST_TYPE_300("CHECK_LIST_TYPE_300"), // Trình ký TT/QĐ KQ Đánh giá kỹ thuật
    CHECK_LIST_TYPE_310("CHECK_LIST_TYPE_310"), // Tạo Biên bản tiếp nhận và mở HSĐXTC
    CHECK_LIST_TYPE_320("CHECK_LIST_TYPE_320"), // Trình ký Biên bản tiếp nhận và mở HSĐXTC
    CHECK_LIST_TYPE_330("CHECK_LIST_TYPE_330"), // Đánh giá tài chính
    CHECK_LIST_TYPE_340("CHECK_LIST_TYPE_340"), // Tạo biên bản đàm phán
    CHECK_LIST_TYPE_350("CHECK_LIST_TYPE_350"), // Tạo hợp đồng
    CHECK_LIST_TYPE_360("CHECK_LIST_TYPE_360"), // 1 túi: Tạo Báo cáo đánh giá HSDT/ HSĐX
    CHECK_LIST_TYPE_370("CHECK_LIST_TYPE_370"), // 2 túi: Tạo Báo cáo ĐG HSĐXTC
    CHECK_LIST_TYPE_380("CHECK_LIST_TYPE_380"), // Tạo TT/QĐ Kết quả LCNT
    CHECK_LIST_TYPE_390("CHECK_LIST_TYPE_390"), // Trình ký nhà thầu BBĐP và HĐ
    CHECK_LIST_TYPE_400("CHECK_LIST_TYPE_400"), // Tạo báo cáo thẩm định KQLCNT (nếu có)
    CHECK_LIST_TYPE_410("CHECK_LIST_TYPE_410"), // Trình ký Báo cáo thẩm định KQ LCNT
    CHECK_LIST_TYPE_420("CHECK_LIST_TYPE_420"), // (Không vượt dự toán) Trình ký E-O: Biên bản đàm phán, Hợp đồng ..
    CHECK_LIST_TYPE_430("CHECK_LIST_TYPE_430"), // (Vượt dự toán) 1 túi: Tạo Báo cáo đánh giá HSDT/HSĐX
    CHECK_LIST_TYPE_430_X("CHECK_LIST_TYPE_430_X"), // (Vượt dự toán) 1 túi: xác nhận Báo cáo đánh giá HSDT/HSĐX
    CHECK_LIST_TYPE_440("CHECK_LIST_TYPE_440"), // (Vượt dự toán) 2 túi: Tạo Báo cáo ĐG HSĐXTC
    CHECK_LIST_TYPE_440_X("CHECK_LIST_TYPE_440_X"), // (Vượt dự toán) 2 túi: xác nhận Báo cáo ĐG HSĐXTC
    CHECK_LIST_TYPE_450("CHECK_LIST_TYPE_450"), // (Vượt dự toán) Tạo XLTH sau đánh giá
    CHECK_LIST_TYPE_460("CHECK_LIST_TYPE_460"), // (Vượt dự toán) trình ký E-O: 1.- 1 túi: Báo cáo đánh giá HSDT/ HSĐX - 2 túi: Báo cáo ĐG HSĐX TC ; 2. Báo cáo XLTH sau đánh giá
    CHECK_LIST_TYPE_470("CHECK_LIST_TYPE_470"), // (Vượt dự toán) Tạo Công văn mời đàm phán
    CHECK_LIST_TYPE_480("CHECK_LIST_TYPE_480"), // (Vượt dự toán) Tạo Biên bản đàm phán
    CHECK_LIST_TYPE_490("CHECK_LIST_TYPE_490"), // (Vượt dự toán) Tạo Hợp đồng
    CHECK_LIST_TYPE_500("CHECK_LIST_TYPE_500"), // (Vượt dự toán) Tạo Báo cáo kết quả Đàm phán
    CHECK_LIST_TYPE_510("CHECK_LIST_TYPE_510"), // (Vượt dự toán) Tạo TT/QĐ Kết quả LCNT
    CHECK_LIST_TYPE_520("CHECK_LIST_TYPE_520"), // Trình ký nhà thầu BBĐP và HĐ
    CHECK_LIST_TYPE_530("CHECK_LIST_TYPE_530"), // (Vượt dự toán) Tạo báo cáo thẩm định KQLCNT (nếu có)
    CHECK_LIST_TYPE_540("CHECK_LIST_TYPE_540"), // (Vượt dự toán) Trình ký Báo cáo thẩm định KQ LCNT
    CHECK_LIST_TYPE_550("CHECK_LIST_TYPE_550"), // (Vượt dự toán) Trình ký E-O: Công văn đàm phán, Biên bản đàm phán, ..
    CHECK_LIST_TYPE_10000("CHECK_LIST_TYPE_10000");

    private final String value;
    CheckListTypeEnum(String value){
        this.value = value;
    }
}
