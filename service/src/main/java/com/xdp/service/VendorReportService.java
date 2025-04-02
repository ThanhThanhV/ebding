package com.xdp.service;

import com.xdp.dto.VendorDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VendorReportService {
    private final CallMdService mdService;

    public VendorDto findOne(Long cid, String uid, String id) {
        Map<String, VendorDto> mapVendorDto = mdService.getAllVendor(cid).stream()
                .collect(Collectors.toMap(VendorDto::getId, v -> v));

        return mapVendorDto.get(id);
    }

    public Page<VendorDto> filter(Long cid, String uid, Map<String, Object> search, Pageable pageable) {

        List<VendorDto> listVendorDto = mdService.getAllVendor(cid);

        String query = (search.get("query") == null) ? null : (String) search.get("query");
        Integer status = (search.get("status") == null) ? null : (Integer) search.get("status");
        Boolean isBlacklisted = (search.get("isBlacklisted") == null) ? null : (Boolean) search.get("isBlacklisted");
        Long vendorRatingId = (search.get("vendorRatingId") == null) ? null : (Long) search.get("vendorRatingId");
        List<Long> businessArea = (search.get("businessArea") == null) ? null : (List<Long>) search.get("businessArea");
        Boolean isInternal = (search.get("isInternal") == null) ? null : (Boolean) search.get("isInternal");

        List<VendorDto> filteredList = listVendorDto.stream()
                .filter(v ->
                        (query != null && (v.getFormalName().contains(query) ||
                        v.getCode().contains(query) || v.getTaxIdentificationNumber().contains(query))) ||
                        (status != null && v.getStatus().equals(status)) ||
                        (isBlacklisted != null && v.getIsBlacklisted() != null && v.getIsBlacklisted().equals(isBlacklisted)) ||
                        (vendorRatingId != null && v.getVendorRatingId().equals(vendorRatingId)) ||
                        (businessArea != null && v.getBusinessArea().stream().anyMatch(businessArea::contains)) ||
                        (isInternal != null && v.getIsInternal() != null && v.getIsInternal().equals(isInternal))
                )
                .collect(Collectors.toList());

        return new PageImpl<>(filteredList, pageable, filteredList.size());
    }

//    public ResponseEntity<?> exportData(Long cid, String uid, Map<String, Object> search) {
//        Pageable pageable = Pageable.unpaged();
//
//        List<VendorDto> data = filter(cid, uid, search, pageable).getContent();
//
//
//    }

}