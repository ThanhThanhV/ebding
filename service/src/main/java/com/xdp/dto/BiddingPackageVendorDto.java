package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.xdp.utils.StringFormat;
import com.xdp.utils.enums.SituationStateEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BiddingPackageVendorDto {
    private String id;
    private String biddingPackageCode;
    private String code;
    private String formalName;
    private String taxIdentificationNumber;
    private String representative; // người đại diện
    private String email;
    private String address;
    private String phoneNumber;
    private String state; //CONFIRMED, REJECTED, PENDING, DRAFT - default
    private String userId;
    // for policy deploy
    private String policyDeployId;
    private Instant submitDate;
    private String submitMethod; // Trực tuyến / Chuyển phát
    private String pushLetterState; // PUBLISHED - đã gửi công văn, WAITING - chưa gửi công văn
    private Instant boughtDate; // thời điểm nhà thầu mua hồ sơ mời thầu/hồ sơ yêu cầu
    // nguồn tạo
    private String createSource; // nguồn tạo eg: SHORT_LIST, MANUAL, REGISTRY
    private String evaluationState; // trạng thái đánh giá -> BpVendorEvaluationStateEnum

    private String situation; // tình huống, null là thông thường: mời đàm phán, chào lại giá: HsMethodEnum
    private String situationState; // trạng thái tình huống: SituationStateEnum
    private Instant situationSubmitDate; // trạng thái tình huống: SituationStateEnum
    private String partCodes; // Số phần dạng ;1;2;3;4 là số phần theo xử lý tình huống
    private String hasFeedBack; // đã nộp hồ sơ
    private String groupVersion;
    private String vendorCode;
    private String shortName;
    private String rejectReason;
    @JsonFormat(shape=JsonFormat.Shape.STRING, pattern="yyyy-MM-dd'T'HH:mm:ssZ", timezone="Asia/Ho_Chi_Minh")
    private Instant createDate;
    //su dung trong goi mua sam
    private Integer vendorRank;
    private BigDecimal quotedPriceWithVAT;

    private Long vendorRatingId; // ASL or BSL
    private Integer contractedGoodsServices; // Hàng hoá dịch vụ có hợp đồng nguyên tắc không?
    private String selectionReason;//Lí do lựa chọn nhà cung cấp;

    public List<String> getPartCodes() {
        try {
            if (this.partCodes == null) {
                return null;
            }
            return StringFormat.parsToList(this.partCodes, ";");
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
    public Integer getHasFeedBack() {
        if (this.situationState == null) return 0;
        if (SituationStateEnum.getFeedBack().contains(this.situationState)) {
            return 1;
        }
        return 0;
    }
    public String getVendorCode(){
        return this.code;
    }
}
