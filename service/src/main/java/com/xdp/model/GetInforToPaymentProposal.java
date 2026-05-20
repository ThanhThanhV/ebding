package com.xdp.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
public class GetInforToPaymentProposal {
    List<VendorMDServiceModel> vendorList;
    List<ERPTermModel> erpTermModelList;
    List<CurrencyModel> unitTypeList;
}