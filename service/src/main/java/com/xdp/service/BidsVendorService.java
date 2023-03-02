package com.xdp.service;

import com.xdp.dto.BidsBaseInfoDto;
import com.xdp.dto.BidsVendorDto;
import com.xdp.dto.BidsVendorRelatedDto;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BidsVendor;
import com.xdp.repository.BidsVendorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BidsVendorService implements Loggable {
    private final BidsVendorRepository bidsVendorRepository;
    private final BidsBaseInfoService bidsBaseInfoService;

    @Transactional(readOnly = true)
    public List<BidsVendorDto> filterByBidsOpenReport(Long companyId, String bidsOpenReportId){
        List<BidsVendor> bidsVendors = bidsVendorRepository.findAllByCompanyIdAndBidsOpenReportIdAndStatus
                (companyId, bidsOpenReportId, Constants.ENTITY_ACTIVE);
        return MapperUtils.map(bidsVendors, BidsVendorDto.class);
    }

    @Transactional(readOnly = true)
    public BidsVendorRelatedDto filterInfoRelatedVendors(Long companyId, String actorId, String bidsOpenReportId){
        List<BidsBaseInfoDto> bidsBaseInfos = bidsBaseInfoService.filterByBidsOpenReport(companyId, bidsOpenReportId);
        List<BidsVendorDto> bidsVendors = filterByBidsOpenReport(companyId, bidsOpenReportId);
        BidsVendorRelatedDto dto = BidsVendorRelatedDto.builder()
                .bidsVendors(bidsVendors)
                .bidsBaseInfos(bidsBaseInfos)
                .build();
        return dto;
    }
}
