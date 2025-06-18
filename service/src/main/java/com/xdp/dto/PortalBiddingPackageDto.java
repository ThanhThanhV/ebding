package com.xdp.dto;

import com.xdp.utils.StringFormat;
import com.xdp.utils.enums.BiddingPackageEnum;
import com.xdp.utils.enums.HsMethodEnum;
import com.xdp.utils.enums.SituationStateEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class PortalBiddingPackageDto {
    private String releaseBiddingDocumentDate;
    private String biddingDocumentReleaseDate;
    private Date closeBiddingDate; // thời gian phát hành
    private Date closeNewBiddingDate; // thời gian phát hành
    private Date closeTime; // thời gian phát hành
    private Date newCloseTime; // thời gian phát hành
    private String biddingPackageCode;
    private String biddingPackageName;
    private String biddingPackageState;
    private String biddingPackageVendorCode;
    private String formalName;
    private String taxIdentificationNumber;
    private String representative;
    private String phoneNumber;
    private String biddingPackageVendorState;
    private String userId;
    private String tenderNoticeId;
    private String biddingPackageId;
    private String buyerEmail;
    private String email;
    private Long biddingDocumentFee;
    private String vendorSelectionMethod;
    private String biddingDocumentFeeUnit;
    private String currencyCode;
    // for situation
    private String situation;
    private String situationState;
    private String partCodes;
    private String partNumbers;
    private String groupVersion;
    private String buyerFullName;
    private String shortName;
    private String biddingType;
    private String statusTenderNotice;
    private String type;
    private Date documentReleaseDate; // Thời điểm phát hành HSMT (2)
    private Date bidClosingTime; // Thời điểm đóng thầu (19)
    private Date bidOpeningTime; // Thời điểm mở thầu (20)
    private Long bidDocumentId;
    private String createByOfBidDocument;
    private String emailUserCreateBidDocument;


    public Integer getAllowQuotion() {
        if (biddingPackageState == null) return 0;
        if (!List.of(BiddingPackageEnum.INVITATION_BIDDING.getValue(), BiddingPackageEnum.EXTEND.getValue(),
                BiddingPackageEnum.HANDLE_SITUATION.getValue()).contains(biddingPackageState)) return 0;

        if (List.of(BiddingPackageEnum.INVITATION_BIDDING.getValue(), BiddingPackageEnum.EXTEND.getValue()).contains(biddingPackageState)) return 1;
        if (BiddingPackageEnum.HANDLE_SITUATION.getValue().equals(biddingPackageState)) {
            // nếu xử lý tình huống là chào giá lại, hoăc ko có xử lý tình huống
            // khi báo giá lần đầu, thì situation = NORMAL mặc định, groupVersion != null, = uuid
            if (Objects.equals(situation, HsMethodEnum.RE_OFFER.getValue())) {
                if (Objects.equals(situationState, SituationStateEnum.REQUEST.getValue())) {
                    return 1;
                }
            }
        }
        return 0;
    }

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

    public List<String> getPartNumbers() {
        return this.getPartCodes();
    }

}
