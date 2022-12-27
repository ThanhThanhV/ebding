package com.xdp.service;

import com.xdp.dto.BiddingPackageItemDto;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingPackageItem;
import com.xdp.repository.BiddingPackageItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BiddingPackageItemService implements Loggable {
    private final BiddingPackageItemRepository biddingPackageItemRepository;

    @Transactional(readOnly = true)
    public Page<BiddingPackageItemDto> findByBiddingPackage(Long companyId, String biddingPackageCode, Pageable pageable){
        Page<BiddingPackageItem> packageItems = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCode
                (companyId, biddingPackageCode, pageable);
        List<BiddingPackageItemDto> biddingPackageItemDtos = MapperUtils.map(packageItems.getContent(),
                BiddingPackageItemDto.class);
        return new PageImpl<>(biddingPackageItemDtos, pageable, packageItems.getTotalElements());
    }
}
