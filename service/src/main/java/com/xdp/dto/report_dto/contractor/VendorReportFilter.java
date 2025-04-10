package com.xdp.dto.report_dto.contractor;

import lombok.*;
import lombok.experimental.FieldDefaults;

@NoArgsConstructor
@AllArgsConstructor
@Getter@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class VendorReportFilter {
    String divisionRefNos;//--> ref tới PurchaseRequisition
    String type;
}
