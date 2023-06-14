package com.xdp.service;

import com.xdp.dto.*;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.Loggable;
import com.xdp.utils.enums.QuotationTypeEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.xdp.utils.constant.Constants.QUOTED;

@Service
@RequiredArgsConstructor
public class BiddingPackageQuotationService implements Loggable {
    private final BidsOpenReportService bidsOpenReportService;
    private final VspPartService vspPartService;
    private final EvaluationDocumentService evaluationDocumentService;

    @Transactional(readOnly = true)
    public List<VendorAdjustQuotation> determineAdjustPrice(Long companyId, String biddingPackageCode, String reOffer, String biddingVersion) {
        List<BidsBaseInfoDto> bidsBaseInfoDtos = bidsOpenReportService.findQuotationOfVendor(companyId, biddingPackageCode);
        Map<String, List<VspPartQuotationDto>> quotationInfoOfVendor = vspPartService.findQuotationOfVendor
                (companyId, biddingPackageCode, QuotationTypeEnum.VENDOR_DOC.getValue(), QUOTED);
        Map<String, List<String>> map = new HashMap<>();
        for (Map.Entry<String, List<VspPartQuotationDto>> entry : quotationInfoOfVendor.entrySet()) {
            for (BidsBaseInfoDto bidsBaseInfo : bidsBaseInfoDtos) {
                if (!map.containsKey(entry.getKey())) {
                    map.put(entry.getKey(), new ArrayList<>());
                }
                BigDecimal actualAmount = bidsBaseInfo.getActualAmount() == null ? BigDecimal.ZERO : bidsBaseInfo.getActualAmount();
                for (VspPartQuotationDto quotationDto : entry.getValue()) {
                    BigDecimal generalTotalAmount = quotationDto.getGeneralTotalAmount() == null ?
                            BigDecimal.ZERO :
                            quotationDto.getGeneralTotalAmount();
                    if (CompareUtil.compare(bidsBaseInfo.getPartCode(), quotationDto.getPartCode())
                            && actualAmount.compareTo(generalTotalAmount) != 0
                            && CompareUtil.compare(entry.getKey(), quotationDto.getVendorCode())) {
                        if(!map.get(entry.getKey()).contains(quotationDto.getPartCode())){
                            map.get(entry.getKey()).add(quotationDto.getPartCode());
                        }
                    }
                }
            }
        }
        List<VendorAdjustQuotation> result = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : map.entrySet()) {
            if (entry.getValue().size() > 0) {
                VendorAdjustQuotation vendor = VendorAdjustQuotation.builder()
                        .vendorCode(entry.getKey())
                        .part(entry.getValue())
                        .build();
                result.add(vendor);
            }
        }
        List<VendorEvaluationDto> technicalPassedVendors = evaluationDocumentService.findAllResultGeneral
                (companyId, null, biddingPackageCode, "KT", "DGKT", reOffer, "PASS", biddingVersion);
        List<String> technicalPassedVendorCodes = technicalPassedVendors.stream().map(VendorEvaluationDto::getVendorCode).collect(Collectors.toList());
        if(technicalPassedVendorCodes.isEmpty()){
            return new ArrayList<>();
        }
        List<VendorAdjustQuotation> finalResult = result
                .stream()
                .filter(o -> technicalPassedVendorCodes.contains(o.getVendorCode()))
                .collect(Collectors.toList());
        return finalResult;
    }

    @Transactional(readOnly = true)
    public Map<String, List<VspPartQuotationDto>> findQuotationOfItems(Long companyId, String biddingPackageCode, String type) {
        Map<String, List<VspPartQuotationDto>> quotationOfVendors = vspPartService.findQuotationOfVendor
                (companyId, biddingPackageCode, type, QUOTED);
        Map<String, List<VspPartQuotationDto>> quotationOfPart = new HashMap<>();
        for (Map.Entry<String, List<VspPartQuotationDto>> entry : quotationOfVendors.entrySet()) {
            for (VspPartQuotationDto vspPartQuotationDto : entry.getValue()) {
                if(vspPartQuotationDto.getItems().isEmpty()){
                    continue;
                }
                String vendorName = vspPartQuotationDto.getItems().get(0).getVendorName();
                vspPartQuotationDto.setVendorName(vendorName);
                if (!quotationOfPart.containsKey(vspPartQuotationDto.getPartCode())) {
                    quotationOfPart.put(vspPartQuotationDto.getPartCode(), new ArrayList<>());
                }
                quotationOfPart.get(vspPartQuotationDto.getPartCode()).add(vspPartQuotationDto);
            }
        }
        return quotationOfPart;
    }
}

