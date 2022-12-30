package com.xdp.service;

import com.xdp.dto.VendorSelectionPlanDto;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.VendorSelectionPlan;
import com.xdp.repository.VendorSelectionPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VendorSelectionPlanService {
    private final VendorSelectionPlanRepository vendorSelectionPlanRepository;

    @Transactional(readOnly = true)
    public Page<VendorSelectionPlanDto> filter(Long companyId, String actor, String query, List<String> state,
                                               List<String> biddingType, List<String> vendorSelectionMethod,
                                               List<String> contractType, Pageable pageable){
        Page<VendorSelectionPlan> page = vendorSelectionPlanRepository.filter
                (companyId, query, state, biddingType, vendorSelectionMethod, contractType, pageable);
        List<VendorSelectionPlanDto> dto = MapperUtils.map(page.getContent(), VendorSelectionPlanDto.class);
        return new PageImpl<>(dto, pageable, page.getTotalElements());
    }
}
