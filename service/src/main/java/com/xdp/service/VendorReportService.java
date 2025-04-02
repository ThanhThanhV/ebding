package com.xdp.service;

import com.xdp.dto.VendorDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VendorReportService {
    private final CallMdService mdService;

    public Page<VendorDto> filter(Long cid, String uid, Map<String, Object> search, Pageable pageable) {

        List<VendorDto> list = mdService.getAllVendor(cid);

        String query = (search.get("query") == null) ? null : (String) search.get("query");
        Integer status = (search.get("status") == null) ? null : (Integer) search.get("status");
        Boolean isBlacklisted = (search.get("isBlacklisted") == null) ? null : (Boolean) search.get("isBlacklisted");
        String supplierType = (search.get("supplierType") == null) ? null : (String) search.get("supplierType");
        List<Long> businessArea = (search.get("businessArea") == null) ? null : (List<Long>) search.get("businessArea");
        Boolean isInternal = (search.get("isInternal") == null) ? null : (Boolean) search.get("isInternal");

//        List<VendorDto> filteredList = list.stream()
//                .filter(v -> query == null || v.getFormalName().contains(query) ||
//                        v.getShortName().contains(query) || v.getCode().contains(query) ||
//                        v.getTaxCode().contains(query))
//                .filter(v -> status == null || v.getStatus().equals(status))
//                .filter(v -> isBlacklisted == null || v.getIsBlacklisted().equals(isBlacklisted))
//                .filter(v -> supplierType == null || v.getSupplierType().equals(supplierType))
//                .filter(v -> businessArea == null || v.getBusinessArea().stream().anyMatch(businessArea::contains)  )
//                .filter(v -> isInternal == null || v.getIsInternal().equals(isInternal))
//                .toList();
        List<VendorDto> filteredList = list.stream()
                .filter(v ->
                        (query != null && (v.getFormalName().contains(query) ||
                        v.getCode().contains(query) || v.getTaxIdentificationNumber().contains(query))) ||
                        (status != null && v.getStatus().equals(status)) ||
                        (isBlacklisted != null && v.getIsBlacklisted().equals(isBlacklisted)) ||
                        (supplierType != null && v.getSupplierType().equals(supplierType)) ||
                        (businessArea != null && v.getBusinessArea().stream().anyMatch(businessArea::contains)) ||
                        (isInternal != null && v.getIsInternal().equals(isInternal))
                )
                .collect(Collectors.toList());

        return new PageImpl<>(filteredList, pageable, filteredList.size());
    }
}