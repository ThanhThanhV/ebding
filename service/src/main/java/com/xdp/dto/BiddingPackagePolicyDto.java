package com.xdp.dto;

import com.xdp.model.BiddingPackagePolicyDetail;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Slf4j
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
