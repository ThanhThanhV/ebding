package com.xdp.service;

import com.xdp.command.VspPartCreateCommand;
import com.xdp.dto.VspPartCreateDto;
import com.xdp.dto.VspPartDto;
import com.xdp.dto.VspPartItemsDto;
import com.xdp.event.VspPartCreateUpdateEvent;
import com.xdp.lib.dto.PageResponse;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingPackageItem;
import com.xdp.model.VendorSelectionPlan;
import com.xdp.model.VendorSelectionPlanPart;
import com.xdp.repository.BiddingPackageItemRepository;
import com.xdp.repository.VendorSelectionPlanRepository;
import com.xdp.repository.VspPartRepository;
import com.xdp.utils.constant.Constants;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VspPartService implements Loggable {
    private final VendorSelectionPlanRepository vendorSelectionPlanRepository;
    private final VspPartRepository vspPartRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final BiddingPackageItemRepository biddingPackageItemRepository;

    @Transactional
    public void create(Long companyId, String actor, String vendorSelectionPlanId, String biddingPackageCode,
                       List<VspPartCreateCommand> commands){ // create or update
        getLogger().info("Create vendor selection plan part with id '{}'", vendorSelectionPlanId);
//        remove part of vendor selection plan
        removeByVendorSelectionPlan(companyId, vendorSelectionPlanId);

//        create new list parts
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
            if(item.getItems() == null || item.getItems().isEmpty()){
                throw new BusinessException("item_part_vsp_not_empty");
            }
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

    @Transactional(readOnly = true)
    public List<VspPartDto> filterItemsByParts(Long companyId, String vendorSelectionPlanId, String query){
        if(StringUtils.isEmpty(query)){
            query = null;
        }
        List<VendorSelectionPlanPart> vspParts = vspPartRepository.findByCompanyIdAndVendorSelectionPlanId
                (companyId, vendorSelectionPlanId);
        List<VspPartDto> vspPartDtos = MapperUtils.map(vspParts, VspPartDto.class);

        List<BiddingPackageItem> bpItems = biddingPackageItemRepository.findByCompanyIdAndVendorSelectionPlanId
                (companyId, vendorSelectionPlanId, query);

        for(VspPartDto part : vspPartDtos){
            part.setItems(new ArrayList<>());
            List<BiddingPackageItem> items = bpItems.stream()
                    .filter(item -> part.getPartCode().equals(item.getPartCode()))
                    .collect(Collectors.toList());
            part.getItems().addAll(items);
        }
        return vspPartDtos;
    }

    @Transactional(readOnly = true)
    public VspPartItemsDto filterItemsByPartsV2(Long companyId, String vendorSelectionPlanId, String query, String part,
                                                Pageable pageable){
        if(StringUtils.isEmpty(query)){
            query = "#";
        }
        if(StringUtils.isEmpty(part)){
            part = Constants.DEFAULT_PART;
        }
        Optional<VendorSelectionPlanPart> vspPartOptional = vspPartRepository.findByCompanyIdAndVendorSelectionPlanIdAndPartCode
                (companyId, vendorSelectionPlanId, part);
        if(vspPartOptional.isEmpty()){
            throw new BusinessException("vsp_part_not_found");
        }
        VendorSelectionPlanPart vendorSelectionPlanPart = vspPartOptional.get();
        VspPartItemsDto dto = MapperUtils.map(vendorSelectionPlanPart, VspPartItemsDto.class);
        Page<BiddingPackageItem> paged = biddingPackageItemRepository.findByItemsByPart(
                companyId, vendorSelectionPlanId, query, part, pageable);
        Page items = new PageImpl<>(paged.getContent(), pageable, paged.getTotalElements());
        PageResponse result = new PageResponse(items);
        dto.setItems(result);
        return dto;
    }

    private void removeByVendorSelectionPlan(Long companyId, String vendorSelectionPlanId){
        List<VendorSelectionPlanPart> vspParts = vspPartRepository.findByCompanyIdAndVendorSelectionPlanId
                (companyId, vendorSelectionPlanId);
        vspPartRepository.deleteAll(vspParts);
    }

    @Transactional(readOnly = true)
    public List<VspPartDto> filterItemsByBiddingCode(Long companyId, String biddingId, String query){
        Optional<VendorSelectionPlan> check = vendorSelectionPlanRepository.findByBiddingPackageCodeAndStatus(biddingId, Constants.ENTITY_ACTIVE);

        if (check.isEmpty()){
            throw new BusinessException("vsp_part_not_found");
        }

        String vendorSelectionPlanId = check.get().getId();

        if(StringUtils.isEmpty(query)){
            query = null;
        }
        List<VendorSelectionPlanPart> vspParts = vspPartRepository.findByVendorSelectionPlanId
                (vendorSelectionPlanId);
        List<VspPartDto> vspPartDtos = MapperUtils.map(vspParts, VspPartDto.class);

        List<BiddingPackageItem> bpItems = biddingPackageItemRepository.findVendorSelectionPlanId
                (vendorSelectionPlanId, query);

        for(VspPartDto part : vspPartDtos){
            part.setItems(new ArrayList<>());
            List<BiddingPackageItem> items = bpItems.stream()
                    .filter(item -> part.getPartCode().equals(item.getPartCode()))
                    .collect(Collectors.toList());
            part.getItems().addAll(items);
        }
        return vspPartDtos;
    }
}
