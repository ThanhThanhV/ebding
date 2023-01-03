package com.xdp.service;

import com.xdp.bsr.exception.BsrException;
import com.xdp.dto.VendorSelectionPlanDetailDto;
import com.xdp.dto.VendorSelectionPlanDto;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.VendorSelectionPlan;
import com.xdp.model.VendorSelectionPlanDecision;
import com.xdp.repository.DocumentRepository;
import com.xdp.repository.VendorSelectionPlanDecisionRepository;
import com.xdp.repository.VendorSelectionPlanRepository;
import com.xdp.utils.DateFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.util.*;
import java.util.logging.Handler;

@Service
@RequiredArgsConstructor
public class VendorSelectionPlanService {
    private final VendorSelectionPlanRepository vendorSelectionPlanRepository;
    private final VendorSelectionPlanDecisionRepository vendorSelectionPlanDecisionRepository;

    @Transactional(readOnly = true)
    public Page<VendorSelectionPlanDto> filter(Long companyId, String actor, String query, List<String> state,
                                               List<String> biddingType, List<String> vendorSelectionMethod,
                                               List<String> contractType, String from, String to,Pageable pageable) {

        Date fromDate = null, toDate = null;

        try {
            if (from != null) {
                fromDate = DateFormatter.formatDate(from);
            }
            if (to != null) {
                toDate = DateFormatter.formatDate(to);
            }
        } catch (Exception ex) {
            throw new BsrException(500, ex.getMessage());
        }

        Page<VendorSelectionPlan> page = vendorSelectionPlanRepository.filter
                (companyId, query, state, biddingType, vendorSelectionMethod, contractType, fromDate, toDate, pageable);
        List<VendorSelectionPlanDto> dto = MapperUtils.map(page.getContent(), VendorSelectionPlanDto.class);
        return new PageImpl<>(dto, pageable, page.getTotalElements());
    }

    public VendorSelectionPlanDetailDto detail(Long companyId, String id) {

        Optional<VendorSelectionPlan> vendorSelectionPlanOpt= vendorSelectionPlanRepository.findByCompanyIdAndIdAndStatus(
                companyId, id, Constants.ENTITY_ACTIVE);

        if (vendorSelectionPlanOpt.isEmpty()) {
            throw new BsrException(400, "not-found");
        }

        VendorSelectionPlan vendorSelectionPlan = vendorSelectionPlanOpt.get();

        VendorSelectionPlanDetailDto result = MapperUtils.map(vendorSelectionPlan, VendorSelectionPlanDetailDto.class);

        List<VendorSelectionPlanDecision> decides = vendorSelectionPlanDecisionRepository.findByCompanyIdAndVendorSelectionPlanIdAndStatus(
                companyId, vendorSelectionPlan.getId(), Constants.ENTITY_ACTIVE
        );

        result.setDecides(Arrays.asList(decides.toArray()));

        return result;
    }
}
