package com.xdp.dto;

import com.xdp.model.BiddingPackageVendor;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

import java.util.List;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EvaluationDocumentFromBiddingDto {
    private List<BiddingPackageVendor> biddingPackageVendorList;
}
