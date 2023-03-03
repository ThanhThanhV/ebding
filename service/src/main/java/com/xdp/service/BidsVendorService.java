package com.xdp.service;

import com.xdp.command.BidsOpenReportCreateUpdateCommand;
import com.xdp.dto.BidsVendorDto;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BidsVendor;
import com.xdp.repository.BidsVendorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BidsVendorService implements Loggable {
    private final BidsVendorRepository bidsVendorRepository;

    @Transactional(readOnly = true)
    public List<BidsVendorDto> filterByBidsOpenReport(Long companyId, String bidsOpenReportId){
        List<BidsVendor> bidsVendors = bidsVendorRepository.findAllByCompanyIdAndBidsOpenReportIdAndStatus
                (companyId, bidsOpenReportId, Constants.ENTITY_ACTIVE);
        return MapperUtils.map(bidsVendors, BidsVendorDto.class);
    }

    @Transactional
    public void create(Long companyId, String actorId, String bidsOpenReportId,
                       List<BidsOpenReportCreateUpdateCommand.BidsVendorCreateCommand> commands){
        removeAll(companyId, bidsOpenReportId);
        process(companyId, actorId, bidsOpenReportId, commands);
    }

    private List<BidsVendor> process(Long companyId, String actorId, String bidsOpenReportId,
                                   List<BidsOpenReportCreateUpdateCommand.BidsVendorCreateCommand> commands){
//   TODO     filter duplicate bids vendor
        List<BidsVendor> bidsVendors = new ArrayList<>();
        for(BidsOpenReportCreateUpdateCommand.BidsVendorCreateCommand item : commands){
            BidsVendor bidsVendor = BidsVendor.builder()
                    .companyId(companyId)
                    .bidsOpenReportId(bidsOpenReportId)
                    .vendorCode(item.getVendorCode())
                    .vendorShortName(item.getVendorShortName())
                    .formalName(item.getFormalName())
                    .taxIdentificationNumber(item.getTaxIdentificationNumber())
                    .representative(item.getRepresentative())
                    .position(item.getPosition())
                    .createBy(actorId)
                    .build();
            bidsVendors.add(bidsVendor);
        }
        return bidsVendorRepository.saveAll(bidsVendors);
    }

    private void removeAll(Long companyId, String bidsOpenReportId){
        List<BidsVendor> bidsVendors = bidsVendorRepository.findAllByCompanyIdAndBidsOpenReportIdAndStatus
                (companyId, bidsOpenReportId, Constants.ENTITY_ACTIVE);
        bidsVendorRepository.deleteAll(bidsVendors);
    }
}
