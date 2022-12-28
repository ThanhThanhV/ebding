package com.xdp.service;

import com.xdp.dto.BiddingPackageDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingPackage;
import com.xdp.repository.BiddingPackageRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BiddingPackageService implements Loggable {
    private final BiddingPackageRepository biddingPackageRepository;

    @Transactional(readOnly = true)
    public Page<BiddingPackageDto> filter(Long companyId, String query, List<String> state, List<String> biddingType,
                                          List<String> vendorSelectionMethod,
                                          List<String> contractType, List<String> biddingPackageType, Pageable pageable){
        if(StringUtils.isEmpty(query)){
            query = "#";
        }
        if(state == null || state.isEmpty()){
            state = null;
        }
        if(biddingType == null || biddingType.isEmpty()){
            biddingType = null;
        }
        if(vendorSelectionMethod == null || vendorSelectionMethod.isEmpty()){
            vendorSelectionMethod = null;
        }
        if(contractType == null || contractType.isEmpty()){
            contractType = null;
        }
        if(biddingPackageType == null || biddingPackageType.isEmpty()){
            biddingPackageType = null;
        }
        Page<BiddingPackage> pagedBiddingPackage = biddingPackageRepository.filter
                (companyId, query, state, biddingType, vendorSelectionMethod, contractType, biddingPackageType, pageable);
        List<BiddingPackageDto> content = MapperUtils.map(pagedBiddingPackage.getContent(), BiddingPackageDto.class);
        return new PageImpl<>(content, pageable, pagedBiddingPackage.getTotalElements());
    }

    @Transactional(readOnly = true)
    public BiddingPackageDto findOne(Long companyId, String code){
        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCompanyIdAndCode(companyId, code);
        if(biddingPackageOptional.isEmpty()){
            throw new BusinessException("bidding_package_not_found");
        }
        return MapperUtils.map(biddingPackageOptional.get(), BiddingPackageDto.class);
    }
}
