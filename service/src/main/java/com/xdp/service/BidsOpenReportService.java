package com.xdp.service;

import com.xdp.command.BidsOpenReportCreateUpdateCommand;
import com.xdp.command.BidsOpenReportStateCommand;
import com.xdp.dto.BidsBaseInfoDto;
import com.xdp.dto.BidsOpenReportDto;
import com.xdp.dto.BidsVendorDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BidsOpenReport;
import com.xdp.repository.BidsOpenReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BidsOpenReportService implements Loggable {
    private final BidsOpenReportRepository bidsOpenReportRepository;
    private final BidsVendorService bidsVendorService;
    private final BidsBaseInfoService bidsBaseInfoService;

    @Transactional(readOnly = true)
    public BidsOpenReportDto findOne(Long companyId, String actorId, String id) {
        Optional<BidsOpenReport> bidsOpenReportOptional = bidsOpenReportRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if (bidsOpenReportOptional.isEmpty()) {
            throw new BusinessException("bids_open_report_not_found");
        }
        BidsOpenReportDto dto = MapperUtils.map(bidsOpenReportOptional.get(), BidsOpenReportDto.class);
        List<BidsVendorDto> bidsVendorDtos = bidsVendorService.filterByBidsOpenReport(companyId, id);
        List<BidsBaseInfoDto> bidsBaseInfoDtos = bidsBaseInfoService.filterByBidsOpenReport(companyId, id);
        dto.setBidsVendors(bidsVendorDtos);
        dto.setBidsBaseInfos(bidsBaseInfoDtos);
        return dto;
    }

    @Transactional
    public BidsOpenReportDto create(Long companyId, String actorId, BidsOpenReportCreateUpdateCommand command){
        return null;
    }

    @Transactional
    public BidsOpenReportDto update(Long companyId, String actorId, String id, BidsOpenReportCreateUpdateCommand command){
        return null;
    }

    @Transactional
    public BidsOpenReportDto changeState(Long companyId, String actorId, String id, BidsOpenReportStateCommand command){
        return null;
    }
}
