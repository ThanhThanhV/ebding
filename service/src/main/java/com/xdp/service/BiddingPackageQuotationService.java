package com.xdp.service;

import com.xdp.dto.BidsBaseInfoDto;
import com.xdp.dto.VendorAdjustQuotation;
import com.xdp.dto.VendorEvaluationDto;
import com.xdp.dto.VspPartQuotationDto;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.Loggable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BiddingPackageQuotationService implements Loggable {
    private final BidsOpenReportService bidsOpenReportService;
    private final VspPartService vspPartService;

    @Transactional(readOnly = true)
    public  List<VendorAdjustQuotation> determineAdjustPrice(Long companyId, String biddingPackageCode) {
        List<BidsBaseInfoDto> bidsBaseInfoDtos = bidsOpenReportService.findQuotationOfVendor(companyId, biddingPackageCode);
        Map<String, List<VspPartQuotationDto>> quotationInfoOfVendor = vspPartService.findQuotationOfVendor(companyId, biddingPackageCode);
        Map<String, List<String>> map = new HashMap<>();
        for (Map.Entry<String, List<VspPartQuotationDto>> entry : quotationInfoOfVendor.entrySet()) {
            for (BidsBaseInfoDto bidsBaseInfo : bidsBaseInfoDtos) {
                if (!map.containsKey(entry.getKey())) {
                    map.put(entry.getKey(), new ArrayList<>());
                }
                for (VspPartQuotationDto quotationDto : entry.getValue()) {
                    if (CompareUtil.compare(bidsBaseInfo.getPartCode(), quotationDto.getPartCode())
                            && bidsBaseInfo.getActualAmount().compareTo(quotationDto.getGeneralTotalAmount()) != 0
                            && CompareUtil.compare(entry.getKey(), quotationDto.getVendorCode())) {
                        map.get(entry.getKey()).add(quotationDto.getPartCode());
                    }
                }
            }
        }
        List<VendorAdjustQuotation> result = new ArrayList<>();
        for(Map.Entry<String, List<String>> entry : map.entrySet()){
            if(entry.getValue().size() > 0){
                VendorAdjustQuotation vendor = VendorAdjustQuotation.builder()
                        .vendorCode(entry.getKey())
                        .part(entry.getValue())
                        .build();
                result.add(vendor);
            }
        }
        return result;
    }
}

