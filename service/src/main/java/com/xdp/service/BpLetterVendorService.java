package com.xdp.service;


import com.xdp.dto.BiddingPackageLetterVendorDto;
import com.xdp.lib.utils.Constants;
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
    public List<BiddingPackageLetterVendor> create(Long companyId, String biddingPackageLetterId, List<String> biddingPackageIds){
        List<BiddingPackageLetterVendor> biddingPackageLetterVendors = new ArrayList<>();
        for(String item : biddingPackageIds){
            BiddingPackageLetterVendor bplv = BiddingPackageLetterVendor.builder()
                    .companyId(companyId)
                    .biddingPackageLetterId(biddingPackageLetterId)
                    .biddingPackageVendorId(item)
                    .build();
            biddingPackageLetterVendors.add(bplv);
        }
        return bpLetterVendorRepository.saveAll(biddingPackageLetterVendors);
    }

//    @Transactional(readOnly = true)
//    public List<BiddingPackageLetterVendorDto> filterByBpLetter(Long companyId, String biddingPackageLetterId){
//        List<BiddingPackageLetterVendor> vendors = bpLetterVendorRepository.findAllByCompanyIdAndBiddingPackageLetterIdAndStatus
//                (companyId, biddingPackageLetterId, Constants.ENTITY_ACTIVE);
//        return BiddingPackageLetterVendorDto.convert(vendors);
//    }
}
