package com.xdp.service;

import com.xdp.command.VspPartCreateCommand;
import com.xdp.dto.VspPartCreateDto;
import com.xdp.event.VspPartCreateUpdateEvent;
import com.xdp.model.VendorSelectionPlanPart;
import com.xdp.repository.VspPartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VspPartService {
    private final VspPartRepository vspPartRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Transactional
    public void create(Long companyId, String actor, String vendorSelectionPlanId, String biddingPackageCode, List<VspPartCreateCommand> commands){
        List<VendorSelectionPlanPart> vspPart = new ArrayList<>();
        for(VspPartCreateCommand item : commands) {
            VendorSelectionPlanPart vendorSelectionPlanPart = VendorSelectionPlanPart.builder()
                    .companyId(companyId)
                    .partCode(item.getPartCode())
                    .generalNetPrice(item.getGeneralNetPrice())
                    .generalTaxAmount(item.getGeneralTaxAmount())
                    .generalTotalAmount(item.getGeneralTotalAmount())
                    .vendorSelectionPlanId(vendorSelectionPlanId)
                    .createBy(actor)
                    .build();
            vspPart.add(vendorSelectionPlanPart);
        }
       vspPartRepository.saveAll(vspPart);

//        update vendor selection plan info for bidding package item
        for(VspPartCreateCommand item : commands){
            VspPartCreateDto createDto = VspPartCreateDto.builder()
                    .actor(actor)
                    .partCode(item.getPartCode())
                    .vendorSelectionPlanId(vendorSelectionPlanId)
                    .items(item.getItems())
                    .biddingPackageCode(biddingPackageCode)
                    .build();
            applicationEventPublisher.publishEvent(new VspPartCreateUpdateEvent(companyId, createDto));
        }
    }
}
