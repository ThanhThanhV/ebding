package com.xdp.service;

import com.xdp.command.BoRequestReportCreateUpdateCommand;
import com.xdp.dto.BoRequestReportVendorDto;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.BoRequestReportVendor;
import com.xdp.repository.BoRequestReportVendorRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BoRequestReportVendorService implements Loggable {
    private final BoRequestReportVendorRepository boRequestReportVendorRepository;

    //@Transactional(readOnly = true)
    public List<BoRequestReportVendorDto> filterByBoRequestReport(Long companyId, String bidOpenRequestReportId){
        List<BoRequestReportVendor> boRequestReportVendors = boRequestReportVendorRepository.findAllByCompanyIdAndBidOpenRequestReportIdAndStatus
                (companyId, bidOpenRequestReportId, Constants.ENTITY_ACTIVE);
        return BoRequestReportVendorDto.convert(boRequestReportVendors);
    }

    @Transactional
    public void create(Long companyId, String actorId, String bidOpenRequestReportId,
                               List<BoRequestReportCreateUpdateCommand.BoRequestReportVendorCommand> commands){
//        TODO filter duplicate vendor by code, extension time
        Date now = Date.from(Instant.now());
        List<BoRequestReportVendor> boRequestReportVendors = new ArrayList<>();

        for(BoRequestReportCreateUpdateCommand.BoRequestReportVendorCommand item : commands){
            String vendorId = StringUtils.join(item.getBiddingPackageVendorIds(), ",");
            BoRequestReportVendor boRequestReportVendor = BoRequestReportVendor.builder()
                    .companyId(companyId)
                    .bidOpenRequestReportId(bidOpenRequestReportId)
                    .biddingPackageVendorIds(vendorId)
                    .extensionTime(item.getExtensionTime())
                    .state(item.getState())
                    .type(item.getType())
                    .createBy(actorId)
                    .createDate(now)
                    .build();
            boRequestReportVendors.add(boRequestReportVendor);
        }

        boRequestReportVendorRepository.saveAll(boRequestReportVendors);
    }
}
