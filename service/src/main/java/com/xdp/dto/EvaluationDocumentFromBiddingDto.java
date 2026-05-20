package com.xdp.dto;

import com.xdp.model.BiddingPackageVendor;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class EvaluationDocumentFromBiddingDto {
    private List<BiddingPackageVendor> biddingPackageVendorList;
}
