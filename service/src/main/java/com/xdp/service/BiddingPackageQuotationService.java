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

    //@Transactional(readOnly = true)
    public List<VendorAdjustQuotation> determineAdjustPrice(Long companyId, String biddingPackageCode, String reOffer, String biddingVersion) {
//        function lay thong tin bao gia cua cac nha thau
//        cau truc bao gia chi tiet: vendor code => List<Thông tin bao gia> theo phan
//        cau truc bao gia chung tai bien ban mo ho so tai chinh/ ho so du thau: vendor code => List<Thong tin bao gia chung> theo phan
//        neu cho chenh lech giưa bao gia chung va bao gia chi tiet thi tra ve vendor code => danh sach phan can dieu chịnh du toan
        List<BidsBaseInfoDto> bidsBaseInfoDtos = bidsOpenReportService.findQuotationOfVendor(companyId, biddingPackageCode, reOffer);
        Map<String, List<VspPartQuotationDto>> quotationInfoOfVendor = vspPartService.findQuotationOfVendor
                (companyId, biddingPackageCode, List.of(QuotationTypeEnum.VENDOR_DOC.getValue(),
                        QuotationTypeEnum.ADJUST.getValue()), QUOTED, reOffer);
        Map<String, List<String>> map = new HashMap<>();

        Map<String, List<BidsBaseInfoDto>> mapBids = new HashMap<>();
        for(BidsBaseInfoDto item : bidsBaseInfoDtos){
            if(!mapBids.containsKey(item.getVendorCode())){
                mapBids.put(item.getVendorCode(), new ArrayList<>());
            }
            mapBids.get(item.getVendorCode()).add(item);
        }

        for (Map.Entry<String, List<VspPartQuotationDto>> entry : quotationInfoOfVendor.entrySet()) {
            for (Map.Entry<String, List<BidsBaseInfoDto>>  entryBids : mapBids.entrySet()) {
                if (!map.containsKey(entry.getKey())) {
                    map.put(entry.getKey(), new ArrayList<>());
                }
                for (VspPartQuotationDto quotationDto : entry.getValue()) {
                    for(BidsBaseInfoDto itemBids : entryBids.getValue()){
                        BigDecimal generalTotalAmount = quotationDto.getGeneralTotalAmount() == null ?
                                BigDecimal.ZERO :
                                quotationDto.getGeneralTotalAmount();
                        BigDecimal actualAmount = itemBids.getActualAmount() == null ? BigDecimal.ZERO :
                                itemBids.getActualAmount();
                        if (CompareUtil.compare(itemBids.getPartCode(), quotationDto.getPartCode())
                                && CompareUtil.compare(entryBids.getKey(), quotationDto.getVendorCode())
                                && actualAmount.compareTo(generalTotalAmount) != 0) {
                            if (!map.get(entry.getKey()).contains(quotationDto.getPartCode())) {
                                map.get(entry.getKey()).add(quotationDto.getPartCode());
                            }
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

    //@Transactional(readOnly = true)
    public Map<String, List<VspPartQuotationDto>> findQuotationOfItems(Long companyId, String biddingPackageCode, String type, String reOffer) {
        Map<String, List<VspPartQuotationDto>> quotationOfVendors = vspPartService.findQuotationOfVendor
                (companyId, biddingPackageCode, List.of(type), QUOTED, reOffer);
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

