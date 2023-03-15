package com.xdp.service;


import com.xdp.command.BpLetterVendorCommand;
import com.xdp.dto.BiddingPackageLetterVendorDto;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.BiddingPackageLetterVendor;
import com.xdp.repository.BpLetterVendorRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BpLetterVendorService implements Loggable {
    private final BpLetterVendorRepository bpLetterVendorRepository;

    @Transactional
    public List<BiddingPackageLetterVendor> create(Long companyId, String biddingPackageLetterId, List<BpLetterVendorCommand> vendorCommands){
        List<BiddingPackageLetterVendor> biddingPackageLetterVendors = new ArrayList<>();
        for(BpLetterVendorCommand item : vendorCommands){
            for(BpLetterVendorCommand.BpLetterVendorItems vendorItem : item.getItems()){
                String bpVendorIds = StringUtils.join(vendorItem.getBiddingPackageVendorIds(), ",");
                BiddingPackageLetterVendor bplv = BiddingPackageLetterVendor.builder()
                        .companyId(companyId)
                        .biddingPackageLetterId(biddingPackageLetterId)
                        .nthExtensionTime(item.getNthExtensionTime())
                        .type(vendorItem.getType())
                        .biddingPackageVendorIds(bpVendorIds)
                        .build();
                biddingPackageLetterVendors.add(bplv);
            }
        }
        return bpLetterVendorRepository.saveAll(biddingPackageLetterVendors);
    }

    @Transactional(readOnly = true)
    public List<BiddingPackageLetterVendorDto> filterByBpLetter(Long companyId, String biddingPackageLetterId){
        List<BiddingPackageLetterVendor> vendors = bpLetterVendorRepository.findAllByCompanyIdAndBiddingPackageLetterIdAndStatus
                (companyId, biddingPackageLetterId, Constants.ENTITY_ACTIVE);
        return BiddingPackageLetterVendorDto.convert(vendors);
    }
}
