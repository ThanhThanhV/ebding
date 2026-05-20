package com.xdp.command;

import com.xdp.dto.BiddingPackageVendorDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class HsCreateUpdateCommand implements Serializable {
    @NotNull
    private String biddingPackageCode;

    private String biddingPackageName;

    //    giá trị gói thầu
    private BigDecimal totalAmount;

    private String vendorSelectionMethod;

    //    hinh thuc lua chon nha thau
    private String biddingType;

    private Integer partNumber;

    //    nguồn vốn
    private String fundResource;

    //    gia du toan tung phan
    private List<BigDecimal> partialEstimateAmount;

    //    tieu de
    private String title;

    //    can cu phap ly
//    convert json to string
    private List<DecisionCommand> legalBase;

    //    can cu bo sung
    private String additionalGrounds;

    //    phuong thuc phat hanh ho so
    private String documentReleaseMethod;

    //    moi chao lai gia
    //    thoi diem het han chao lai gia
    private Instant reOfferExpirationTime;

    //    ke hoach chao lai gia
    //    cac field cac buoc tien hanh, thoi gian dụ kien, ngay thu
    private List<ReOfferPlanCommand> reOfferPlan;

    private List<HsDetailCreateUpdateCommand> hsDetails;

    private List<BiddingPackageVendorDto> biddingPackageVendorDtoList;

    private String purchasePlanDetails;
}
