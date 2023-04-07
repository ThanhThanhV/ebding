package com.xdp.service;

import com.xdp.command.VspPartCreateCommand;
import com.xdp.dto.*;
import com.xdp.event.VspPartCreateUpdateEvent;
import com.xdp.event.VspPartQuotationCreateUpdateEvent;
import com.xdp.lib.dto.PageResponse;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingPackageItem;
import com.xdp.model.BiddingPackageItemQuotation;
import com.xdp.model.VendorSelectionPlan;
import com.xdp.model.VendorSelectionPlanPart;
import com.xdp.repository.BiddingPackageItemQuotationRepository;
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

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VspPartService implements Loggable {
    private final VendorSelectionPlanRepository vendorSelectionPlanRepository;
    private final VspPartRepository vspPartRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final BiddingPackageItemRepository biddingPackageItemRepository;

    private final BiddingPackageItemQuotationRepository biddingPackageItemQuotationRepository;
    private final EvaluationDocumentService evaluationDocumentService;

    @Transactional(readOnly = true)
    public void findDemo(Long companyId, String biddingPackageCode){
//        determine vendor send quotation
        List<VendorEvaluationDto> vendorEvaluationDtos = evaluationDocumentService.getAllResultByBiddingCode
                (companyId, null, biddingPackageCode, "TC", "DGTC");
        Map<String, VendorEvaluationDto> map = new HashMap<>();
        for(VendorEvaluationDto vendor : vendorEvaluationDtos){
            if("YES".equalsIgnoreCase(vendor.getStatusNegotiation())){
                if(!map.containsKey(vendor.getPartCode())){
                    map.put(vendor.getPartCode(), vendor);
                }else{
                    if(Integer.valueOf(vendor.getRank()) > Integer.valueOf(map.get(vendor.getPartCode()).getRank()))
                        map.put(vendor.getVendorCode(), vendor);
                }
            }
        }

    }

    @Transactional
    public void create(Long companyId, String actor, String vendorSelectionPlanId, String biddingPackageCode,
                       List<VspPartCreateCommand> commands) { // create or update
        getLogger().info("Create vendor selection plan part with id '{}'", vendorSelectionPlanId);
//        remove part of vendor selection plan
        removeByVendorSelectionPlan(companyId, vendorSelectionPlanId);

//        create new list parts
        List<VendorSelectionPlanPart> vspPart = new ArrayList<>();
        for (VspPartCreateCommand item : commands) {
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
        for (VspPartCreateCommand item : commands) {
            if (item.getItems() == null || item.getItems().isEmpty()) {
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

    @Transactional
    public List<BiddingPackageItem> updateNewPricePerUnit(Long companyId, String actor, String biddingPackageCode,
                                                          List<VspPartCreateCommand> commands) { // update
        List<BiddingPackageItem> result = new ArrayList<>();
        for (VspPartCreateCommand item : commands) {
            if (item.getItems() == null || item.getItems().isEmpty()) {
                throw new BusinessException("item_part_vsp_not_empty");
            }

            List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCodeAndStatus
                    (companyId, biddingPackageCode, com.xdp.lib.utils.Constants.ENTITY_ACTIVE);
            List<BiddingPackageItem> updatedItems = new ArrayList<>();

            for (VspPartCreateCommand.VspItemCreateCommand i : item.getItems()) {
                for (BiddingPackageItem bpItem : biddingPackageItems) {
                    if (i.getId().equals(bpItem.getId())) {
                        bpItem.setPricePerUnitNew(i.getPricePerUnitNew());
                        updatedItems.add(bpItem);
                    }
                }
            }
            if (updatedItems.isEmpty()) {
                getLogger().info("No bidding package item is updated");
            }
            result = biddingPackageItemRepository.saveAll(updatedItems);
        }
        return result;
    }

    @Transactional
    public List<BiddingPackageItemQuotation> updatePriceAfterNegotiate(Long companyId, String actor, String biddingPackageCode,
                                                                       String vendorCode,
                                                                       List<VspPartCreateCommand> commands) {
        if(commands == null || commands.isEmpty()){
            throw new BusinessException("part_vsp_empty");
        }
        List<BiddingPackageItemQuotation> biddingPackageItemQuotations =
                biddingPackageItemQuotationRepository.findByVendorIdAndBiddingCode(vendorCode, biddingPackageCode);

        List<BiddingPackageItemQuotation> itemQuotations = new ArrayList<>();

        for(VspPartCreateCommand item : commands){
            if (item.getItems() == null || item.getItems().isEmpty()) {
                throw new BusinessException("item_part_vsp_not_empty");
            }
            for(VspPartCreateCommand.VspItemCreateCommand itemCommand : item.getItems()){
                for(BiddingPackageItemQuotation itemQuotation : biddingPackageItemQuotations){
                    if(CompareUtil.compare(itemCommand.getId(), itemQuotation.getItemId())){
                        itemQuotation.setNewPriceQuotation(itemCommand.getNewPriceQuotation());
                        itemQuotations.add(itemQuotation);
                    }
                }
            }
        }
        return biddingPackageItemQuotationRepository.saveAll(itemQuotations);
    }

    @Transactional
    public void createQuotation(Long companyId, String actor, String vendorSelectionPlanId, String biddingPackageCode,
                                List<VspPartCreateCommand.VspItemCreateCommand> commands, String vendorId) { // create or update
//        update vendor selection plan info for bidding package item
        for (VspPartCreateCommand.VspItemCreateCommand item : commands) {
            VspPartCreateDto createDto = VspPartCreateDto.builder()
                    .actor(actor)
                    .vendorSelectionPlanId(vendorSelectionPlanId)
                    .biddingPackageCode(biddingPackageCode)
                    .items(commands)
                    .vendorId(vendorId)
                    .build();
            applicationEventPublisher.publishEvent(new VspPartQuotationCreateUpdateEvent(companyId, createDto));
        }
    }

    @Transactional(readOnly = true)
    public List<VspPartDto> filterItemsByParts(Long companyId, String vendorSelectionPlanId, String query, String level) {
        if (StringUtils.isEmpty(query)) {
            query = null;
        }
        List<VendorSelectionPlanPart> vspParts = vspPartRepository.findByCompanyIdAndVendorSelectionPlanId
                (companyId, vendorSelectionPlanId);
        List<VspPartDto> vspPartDtos = MapperUtils.map(vspParts, VspPartDto.class);

        if(Constants.PART_LEVEL.equals(level)){
            return vspPartDtos;
        }
        List<BiddingPackageItem> bpItems = biddingPackageItemRepository.findByCompanyIdAndVendorSelectionPlanId
                (companyId, vendorSelectionPlanId, query);

        for (VspPartDto part : vspPartDtos) {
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
                                                Pageable pageable) {
        if (StringUtils.isEmpty(query)) {
            query = "#";
        }
        if (StringUtils.isEmpty(part)) {
            part = Constants.DEFAULT_PART;
        }
        Optional<VendorSelectionPlanPart> vspPartOptional = vspPartRepository.findByCompanyIdAndVendorSelectionPlanIdAndPartCode
                (companyId, vendorSelectionPlanId, part);
        if (vspPartOptional.isEmpty()) {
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

    private void removeByVendorSelectionPlan(Long companyId, String vendorSelectionPlanId) {
        List<VendorSelectionPlanPart> vspParts = vspPartRepository.findByCompanyIdAndVendorSelectionPlanId
                (companyId, vendorSelectionPlanId);
        vspPartRepository.deleteAll(vspParts);
    }

    @Transactional(readOnly = true)
    public List<VspPartQuotationDto> filterItemsByBiddingCodeAndVendorIds(Long companyId, String biddingPackageCode, List<String> vendorIds) {

        List<BiddingPackageItemQuotation> checkQuotation = biddingPackageItemQuotationRepository.findByVendorIdInAndBiddingCode(vendorIds, biddingPackageCode);

        Optional<VendorSelectionPlan> check = vendorSelectionPlanRepository.findByBiddingPackageCodeAndStatus(biddingPackageCode, Constants.ENTITY_ACTIVE);

        if (check.isEmpty()) {
            throw new BusinessException("vsp_part_not_found");
        }

        String vendorSelectionPlanId = check.get().getId();

//        if (StringUtils.isEmpty(vendorId)) {
//            throw new BusinessException("vsp_part_not_found");
//        }
        List<VendorSelectionPlanPart> vspParts = vspPartRepository.findByVendorSelectionPlanId
                (vendorSelectionPlanId);
        List<VspPartQuotationDto> vspPartDtos = MapperUtils.map(vspParts, VspPartQuotationDto.class);

        List<BiddingPackageItem> bpItems = biddingPackageItemRepository.findVendorSelectionPlanId
                (vendorSelectionPlanId);

        for (VspPartQuotationDto part : vspPartDtos) {
            List<BiddingPackageItemQuotationDto> list = new ArrayList<>();

            part.setItems(new ArrayList<>());
            List<BiddingPackageItem> items = bpItems.stream()
                    .filter(item -> part.getPartCode().equals(item.getPartCode()))
                    .collect(Collectors.toList());

            for (BiddingPackageItem item : items) {

                if (checkQuotation.size() == 0) {
                    BiddingPackageItemQuotationDto biddingPackageItemQuotationDto = MapperUtils.map(item, BiddingPackageItemQuotationDto.class);
                    biddingPackageItemQuotationDto.setPriceQuotation(null);
                    list.add(biddingPackageItemQuotationDto);
                } else {
                    for (BiddingPackageItemQuotation quo : checkQuotation) {
                        if (item.getId().equals(quo.getItemId())) {
                            BiddingPackageItemQuotationDto biddingPackageItemQuotationDto = MapperUtils.map(item, BiddingPackageItemQuotationDto.class);
                            part.setTax(quo.getTax());
                            biddingPackageItemQuotationDto.setPriceQuotation(quo.getPriceQuotation());
                            biddingPackageItemQuotationDto.setPricePerItem(quo.getPricePerItem());
                            biddingPackageItemQuotationDto.setProducer(quo.getProducer());
                            biddingPackageItemQuotationDto.setState(quo.getState());
                            biddingPackageItemQuotationDto.setVendorId(quo.getVendorId());
                            biddingPackageItemQuotationDto.setTax(quo.getTax());
                            biddingPackageItemQuotationDto.setNewPriceQuotation(quo.getNewPriceQuotation());
                            if(quo.getState().equals("QUOTED")){
                                list.add(biddingPackageItemQuotationDto);
                            }
                        }
                    }
                }

            }
            part.getItems().addAll(list);
        }
        List<VspPartQuotationDto> result = vspPartDtos.stream()
                .filter(o -> !o.getItems().isEmpty())
                .collect(Collectors.toList());
        return result;

    }

    @Transactional(readOnly = true)
    public List<VspPartQuotationDto> filterItemsByBiddingCode(Long companyId, String biddingPackageCode, String vendorId) {

        List<BiddingPackageItemQuotation> checkQuotation = biddingPackageItemQuotationRepository.findByVendorIdAndBiddingCode(vendorId, biddingPackageCode);

        Optional<VendorSelectionPlan> check = vendorSelectionPlanRepository.findByBiddingPackageCodeAndStatus(biddingPackageCode, Constants.ENTITY_ACTIVE);

        if (check.isEmpty()) {
            throw new BusinessException("vsp_part_not_found");
        }

        String vendorSelectionPlanId = check.get().getId();

        List<VendorSelectionPlanPart> vspParts = vspPartRepository.findByVendorSelectionPlanId
                (vendorSelectionPlanId);
        List<VspPartQuotationDto> vspPartDtos = MapperUtils.map(vspParts, VspPartQuotationDto.class);

        List<BiddingPackageItem> bpItems = biddingPackageItemRepository.findVendorSelectionPlanId
                (vendorSelectionPlanId);

        for (VspPartQuotationDto part : vspPartDtos) {
            List<BiddingPackageItemQuotationDto> list = new ArrayList<>();

            part.setItems(new ArrayList<>());
            List<BiddingPackageItem> items = bpItems.stream()
                    .filter(item -> part.getPartCode().equals(item.getPartCode()))
                    .collect(Collectors.toList());

            for (BiddingPackageItem item : items) {
                BiddingPackageItemQuotationDto biddingPackageItemQuotationDto = MapperUtils.map(item, BiddingPackageItemQuotationDto.class);
                if (checkQuotation.size() == 0) {
                    biddingPackageItemQuotationDto.setPriceQuotation(null);
                } else {
                    for (BiddingPackageItemQuotation quo : checkQuotation) {
                        if (item.getId().equals(quo.getItemId())) {
                            part.setTax(quo.getTax());
                            biddingPackageItemQuotationDto.setPriceQuotation(quo.getPriceQuotation());
                            biddingPackageItemQuotationDto.setPricePerItem(quo.getPricePerItem());
                            biddingPackageItemQuotationDto.setProducer(quo.getProducer());
                            biddingPackageItemQuotationDto.setState(quo.getState());
                        }
                    }
                }
                list.add(biddingPackageItemQuotationDto);
            }
            part.getItems().addAll(list);
        }
        return vspPartDtos;

    }

    @Transactional(readOnly = true)
    public List<PartQuotationDto> getPart(Long companyId, String biddingPackageCode) {
        List<PartQuotationDto> result = new ArrayList<>();
        List<BiddingPackageItemQuotation> checkQuotation = biddingPackageItemQuotationRepository.findByStateAndBiddingCode("QUOTED", biddingPackageCode);

        Optional<VendorSelectionPlan> check = vendorSelectionPlanRepository.findByBiddingPackageCodeAndStatus(biddingPackageCode, Constants.ENTITY_ACTIVE);

        if (check.isEmpty()) {
            return new ArrayList<>();
        }

        String vendorSelectionPlanId = check.get().getId();
        List<VendorSelectionPlanPart> vspParts = vspPartRepository.findByVendorSelectionPlanId
                (vendorSelectionPlanId);

        List<BiddingPackageItem> bpItems = biddingPackageItemRepository.findVendorSelectionPlanId
                (vendorSelectionPlanId);

        for (VendorSelectionPlanPart part : vspParts) {

            Map<String, Long> totalPrice = new HashMap<>();
            Map<String, String> vendorName = new HashMap<>();
            List<BiddingPackageItem> items = bpItems.stream()
                    .filter(item -> part.getPartCode().equals(item.getPartCode()))
                    .collect(Collectors.toList());

            for (BiddingPackageItem item : items) {
                BiddingPackageItemQuotationDto biddingPackageItemQuotationDto = MapperUtils.map(item, BiddingPackageItemQuotationDto.class);
                if (checkQuotation.size() == 0) {
                    biddingPackageItemQuotationDto.setPriceQuotation(null);
                } else {
                    for (BiddingPackageItemQuotation quo : checkQuotation) {
                        if (item.getId().equals(quo.getItemId())) {
                            vendorName.put(quo.getVendorId(), quo.getVendorName());
                            if (!totalPrice.containsKey(quo.getVendorId())){
                                totalPrice.put(quo.getVendorId(), quo.getPriceQuotation());
                            }
                            else {
                                Long price = totalPrice.get(quo.getVendorId());
//                               TODO use priceQuotation or newPriceQuotation
                                totalPrice.put(quo.getVendorId(), price + quo.getPriceQuotation());
                            }
                        }
                    }
                }
            }

            for (String vendorId : totalPrice.keySet()){
                PartQuotationDto dto = new PartQuotationDto();
                dto.setPartCode(part.getPartCode());
                dto.setVendorCode(vendorId);
                dto.setVendorName(vendorName.get(vendorId));
                dto.setTotalPrice(totalPrice.get(vendorId));
                result.add(dto);
            }
        }
        return result;
    }
}
