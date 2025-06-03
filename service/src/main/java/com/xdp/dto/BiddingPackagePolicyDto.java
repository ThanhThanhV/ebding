package com.xdp.dto;

import com.xdp.model.BiddingPackagePolicyDetail;
import lombok.*;
import lombok.extern.log4j.Log4j2;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Log4j2
@Setter
@Getter
public class BiddingPackagePolicyDto extends BaseDto {
    private Long id;
    private String biddingId; // mã gói thầu
    private String description; // miêu tả
    private String executionTime; // thời gian thực hiện
    private String code;

    List<BiddingPackagePolicyDetail> details;
}
