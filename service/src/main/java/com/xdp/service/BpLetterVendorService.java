package com.xdp.service;


import com.xdp.command.BpLetterVendorCommand;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.BiddingPackageLetterVendor;
import com.xdp.repository.BpLetterVendorRepository;
import lombok.RequiredArgsConstructor;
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
            BiddingPackageLetterVendor bplv = BiddingPackageLetterVendor.builder()
                    .companyId(companyId)
                    .biddingPackageLetterId(biddingPackageLetterId)
                    .nthExtensionTime(item.getNthExtensionTime())
                    .biddingPackageVendorIds(item.getBiddingPackageVendorIds())
                    .build();
            biddingPackageLetterVendors.add(bplv);
        }
        return bpLetterVendorRepository.saveAll(biddingPackageLetterVendors);
    }
}
