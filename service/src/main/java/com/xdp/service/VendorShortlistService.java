package com.xdp.service;

import com.xdp.dto.VendorShortlistDto;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.VendorShortlist;
import com.xdp.repository.VendorShortlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VendorShortlistService implements Loggable {
    private final VendorShortlistRepository vendorShortlistRepository;

    //@Transactional(readOnly = true)
    public Page<VendorShortlistDto> findByBiddingPackage(Long companyId, String biddingPackageCode, Pageable pageable){
        Page<VendorShortlist> page = vendorShortlistRepository.findByCompanyIdAndBiddingPackageCode
                (companyId, biddingPackageCode, pageable);
        List<VendorShortlistDto> vendorShortlistDtoList = MapperUtils.map(page.getContent(), VendorShortlistDto.class);
        return new PageImpl<>(vendorShortlistDtoList, pageable, page.getTotalElements());
    }
}
