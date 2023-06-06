package com.xdp.service;

import com.xdp.command.BpPartCreateUpdateCommand;
import com.xdp.command.ReceiveEOfficeCommand;
import com.xdp.ebidding.exception.EBiddingException;
import com.xdp.command.VspCreateUpdateCommand;
import com.xdp.command.VspPartCreateCommand;
import com.xdp.dto.*;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.*;
import com.xdp.model.VendorSelectionPlan;
import com.xdp.model.VendorSelectionPlanDecision;
import com.xdp.repository.VendorSelectionPlanDecisionRepository;
import com.xdp.repository.VendorSelectionPlanRepository;
import com.xdp.utils.DateFormatter;
import com.xdp.utils.enums.BiddingPackageEnum;
import com.xdp.utils.enums.EOStateEnum;
import com.xdp.utils.enums.QuotationTypeEnum;
import com.xdp.utils.enums.VspStateEnum;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;


@Service
@RequiredArgsConstructor
public class VendorSelectionPlanService implements Loggable {
    private final VendorSelectionPlanRepository vendorSelectionPlanRepository;
    private final VendorSelectionPlanDecisionRepository vendorSelectionPlanDecisionRepository;
    private final VspPartService vspPartService;
    private final VspDecisionService vspDecisionService;
    private final StateService stateService;
    private final BpPartService bpPartService;

    @Transactional(readOnly = true)
    public Page<VendorSelectionPlanDto> filter(Long companyId, String actor, String query, List<String> state,
                                               List<String> biddingType, List<String> vendorSelectionMethod,
                                               List<String> contractType, String from, String to, Pageable pageable) {

        Date fromDate = null, toDate = null;

        try {
            if (from != null) {
                fromDate = DateFormatter.formatDate(from);
            }
            if (to != null) {
                toDate = DateFormatter.formatDate(to);
            }
        } catch (Exception ex) {
            throw new EBiddingException(500, ex.getMessage());
        }

        Page<VendorSelectionPlan> page = vendorSelectionPlanRepository.filter
                (companyId, query, state, biddingType, vendorSelectionMethod, contractType, pageable);
        List<VendorSelectionPlanDto> dto = MapperUtils.map(page.getContent(), VendorSelectionPlanDto.class);
        return new PageImpl<>(dto, pageable, page.getTotalElements());
    }

    public VendorSelectionPlanDetailDto getDetailFromBidding(Long companyId, String biddingCode, String level) {

        Optional<VendorSelectionPlan> vendorSelectionPlanOpt = vendorSelectionPlanRepository.findByCompanyIdAndBiddingPackageCodeAndStatus(
                companyId, biddingCode, Constants.ENTITY_ACTIVE);

        if (vendorSelectionPlanOpt.isEmpty()) {
            throw new EBiddingException(400, "bidding_do_not_have_vendor_selection");
        }

        VendorSelectionPlan vendorSelectionPlan = vendorSelectionPlanOpt.get();

        VendorSelectionPlanDetailDto result = MapperUtils.map(vendorSelectionPlan, VendorSelectionPlanDetailDto.class);

        if (StringUtils.isEmpty(level)) {
            List<VendorSelectionPlanDecision> decides = vendorSelectionPlanDecisionRepository.findByCompanyIdAndVendorSelectionPlanIdAndStatus(
                    companyId, vendorSelectionPlan.getId(), Constants.ENTITY_ACTIVE
            );

            result.setDecisions(Arrays.asList(decides.toArray()));
        }
        if (com.xdp.utils.constant.Constants.PART_LEVEL.equals(level)) {
            List<VspPartDto> partDtos = vspPartService.filterItemsByParts
                    (companyId, vendorSelectionPlan.getId(), null, com.xdp.utils.constant.Constants.PART_LEVEL);
            result.setVspParts(partDtos);
        }

        return result;
    }

    public VendorSelectionPlanDetailDto detail(Long companyId, String id) {

        Optional<VendorSelectionPlan> vendorSelectionPlanOpt = vendorSelectionPlanRepository.findByCompanyIdAndIdAndStatus(
                companyId, id, Constants.ENTITY_ACTIVE);

        if (vendorSelectionPlanOpt.isEmpty()) {
            throw new EBiddingException(400, "not-found");
        }

        VendorSelectionPlan vendorSelectionPlan = vendorSelectionPlanOpt.get();

        VendorSelectionPlanDetailDto result = MapperUtils.map(vendorSelectionPlan, VendorSelectionPlanDetailDto.class);

        List<VendorSelectionPlanDecision> decides = vendorSelectionPlanDecisionRepository.findByCompanyIdAndVendorSelectionPlanIdAndStatus(
                companyId, vendorSelectionPlan.getId(), Constants.ENTITY_ACTIVE
        );

        result.setDecisions(Arrays.asList(decides.toArray()));

        return result;
    }

    @Transactional
    public VendorSelectionPlanDto createOrUpdate(Long companyId, String actor, VspCreateUpdateCommand vspCreateUpdateCommand) {
        getLogger().info("Create or update vendor selection plan");
        VendorSelectionPlan vendorSelectionPlan;
        if (StringUtils.isEmpty(vspCreateUpdateCommand.getId())) {
            vendorSelectionPlan = create(companyId, actor, vspCreateUpdateCommand);
        } else {
//            update vendor selection plan
            vendorSelectionPlan = update(companyId, actor, vspCreateUpdateCommand.getId(), vspCreateUpdateCommand);
        }
        if (vspCreateUpdateCommand.getParts() == null || vspCreateUpdateCommand.getParts().isEmpty()) {
            throw new EBiddingException(400, "vendor_selection_plan_part_not_empty");
        }
//        create part of vendor selection plan
        String id = vendorSelectionPlan.getId();
        if (vspCreateUpdateCommand.getParts() == null || vspCreateUpdateCommand.getParts().isEmpty()) {
            throw new BusinessException("vsp_part_not_empty");
        }
        vspPartService.create(companyId, actor, id, vspCreateUpdateCommand.getBiddingPackageCode(), vspCreateUpdateCommand.getParts());
        vspDecisionService.create(companyId, actor, id, vspCreateUpdateCommand.getDecisions());
        return MapperUtils.map(vendorSelectionPlan, VendorSelectionPlanDto.class);
    }

    @Transactional
    public VendorSelectionPlanDto updatePart(Long companyId, String actor, List<VspPartCreateCommand> vspCreateUpdateCommand,
                                             String biddingId, String vendorId, String reOffer, String type) {
        getLogger().info("Create or update vendor selection plan");
        Optional<VendorSelectionPlan> vendorSelectionPlan;
//        BiddingPackageDto checkBidding = biddingPackageService.findOne(companyId, biddingId);
//        TODO temp comment conditions
//        if (!(checkBidding.getState().equals("INVITATION_BIDDING") || checkBidding.getState().equals("EXTEND") || checkBidding.getState().equals("INVITE_RE_OFFER") || checkBidding.getState().equals("EVALUATE_RE_OFFER"))) {
//            throw new EBiddingException(400, "cannot_update_because_vendor_cannot_quoted");
//        }
        if (StringUtils.isEmpty(biddingId)) {
            throw new EBiddingException(400, "cannot_update_because_vendor_selection_not_existed");
        } else {
//            update vendor selection plan
            vendorSelectionPlan = vendorSelectionPlanRepository.findByBiddingPackageCodeAndStatus(biddingId, Constants.ENTITY_ACTIVE);
        }
        if (vendorSelectionPlan.isEmpty()) {
            throw new EBiddingException(400, "vendor_selection_plan_part_not_empty");
        }
        if (vspCreateUpdateCommand.size() == 0) {
            throw new EBiddingException(400, "vendor_selection_plan_part_not_empty");
        }
//        create part of vendor selection plan
        if(org.apache.commons.lang3.StringUtils.isEmpty(type)){
            type = "PORTAL";
        }

        List<VspPartCreateCommand.VspItemCreateCommand> listItem = new ArrayList<>();
        for (VspPartCreateCommand item : vspCreateUpdateCommand) {
            for (VspPartCreateCommand.VspItemCreateCommand i : item.getItems()) {
                i.setCurrencyUnit(item.getCurrencyUnit());
                i.setPackCost(item.getPackCost());
                i.setOtherCost(item.getOtherCost());
                i.setPartCode(item.getPartCode());
            }
            listItem.addAll(item.getItems());
        }
        vspPartService.createQuotation(companyId, actor, vendorSelectionPlan.get().getId(),
                vendorSelectionPlan.get().getBiddingPackageCode(), listItem, vendorId, reOffer, type);

        return MapperUtils.map(vendorSelectionPlan, VendorSelectionPlanDto.class);
    }


    @Transactional
    public void delete(Long companyId, String actor, String id) {
        getLogger().info("Delete vendor selection plan '{}' in company '{}'", id, companyId);
        Optional<VendorSelectionPlan> vspOptional = vendorSelectionPlanRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if (vspOptional.isEmpty()) {
            throw new EBiddingException(400, "vendor_selection_plan_not_found");
        }
        VendorSelectionPlan vendorSelectionPlan = vspOptional.get();
        if (!VspStateEnum.NEW.getValue().equals(vendorSelectionPlan.getState())) {
            throw new EBiddingException(400, "vsp_state_invalid");
        }
        vendorSelectionPlan.setStatus(Constants.ENTITY_INACTIVE);
        vendorSelectionPlan.setUpdateBy(actor);
        vendorSelectionPlan.setModifiedDate(Date.from(Instant.now()));
        vendorSelectionPlanRepository.save(vendorSelectionPlan);
    }

    @Transactional
    public VendorSelectionPlan changeState(Long companyId, String userId, String id, String nextState, String reason, Date signDay) {
        Optional<VendorSelectionPlan> vspOptional = vendorSelectionPlanRepository.findByIdAndStatusAndStateIn(id, Constants.ENTITY_ACTIVE,
                List.of(VspStateEnum.NEW.getValue(),
                        VspStateEnum.CONFIRMED.getValue(),
                        VspStateEnum.PENDING.getValue(),
                        VspStateEnum.CANCEL.getValue(),
                        VspStateEnum.RECALL.getValue(),
                        VspStateEnum.REJECTED.getValue()));
        if (vspOptional.isEmpty()) {
            throw new BusinessException("vendor_selection_plan_not_found");
        }
        boolean isExistNextState = stateService.checkNextState(com.xdp.utils.constant.Constants.VENDOR_SELECTION_PLAN,
                com.xdp.utils.constant.Constants.VENDOR_SELECTION_PLAN, nextState);
        if (!isExistNextState) {
            throw new BusinessException("vsp_state_invalid");
        }
        VendorSelectionPlan vsp = vspOptional.get();
        vsp.setState(nextState);
        if (nextState.equals("APPROVED")) {
            vsp.setSignDay(signDay);
        }
        if (List.of(VspStateEnum.REJECTED.getValue(),
                        VspStateEnum.RECALL.getValue(),
                        VspStateEnum.CANCEL.getValue())
                .contains(nextState)) {
            vsp.setReply(reason);
        }
        vsp = vendorSelectionPlanRepository.save(vsp);

        if(VspStateEnum.CONFIRMED.getValue().equals(vsp.getState())){
            List<VspPartDto> vspPartDtos = vspPartService.filterItemsByParts
                    (companyId, id, null, com.xdp.utils.constant.Constants.PART_LEVEL);
            List<BpPartCreateUpdateCommand> commands = new ArrayList<>();
            for(VspPartDto item : vspPartDtos){
                BpPartCreateUpdateCommand command = BpPartCreateUpdateCommand.builder()
                        .partCode(item.getPartCode())
                        .state(BiddingPackageEnum.VENDOR_SELECTION_PLAN.getValue())
                        .build();
                commands.add(command);
            }
            bpPartService.create(companyId, vsp.getBiddingPackageCode(), commands);
        }

        // save part to package
        if (Objects.equals(vsp.getState(), VspStateEnum.APPROVED.getValue())) {
            Integer partTotal = vsp.getPartNumber();
            List<Integer> partCodes = IntStream.range(1, partTotal + 1).boxed().collect(Collectors.toList());
            List<String> strPartCodes = partCodes.stream().map(Object::toString).collect(Collectors.toList());
            // save to package
            StaticContextAccessor.getBean(BiddingPackageService.class).updatePartCode
                    (vsp.getBiddingPackageCode(), strPartCodes, vsp.getDurationOfContract(),
                            vsp.getDeliveryTerm(), vsp.getWarrantyPeriod());
        }

        return vsp;
    }

    @Transactional(readOnly = true)
    public List<VspPartDto> filterPartItemsByBiddingPackage(Long companyId, String biddingPackageCode) {
        Optional<VendorSelectionPlan> vendorSelectionPlanOptional = vendorSelectionPlanRepository.findActiveOne
                (companyId, biddingPackageCode, VspStateEnum.CANCEL.getValue(), Constants.ENTITY_ACTIVE);
        if (vendorSelectionPlanOptional.isEmpty()) {
            return new ArrayList<>();
        }
        VendorSelectionPlan vsp = vendorSelectionPlanOptional.get();
        return vspPartService.filterItemsByParts(companyId, vsp.getId(), null, null);
    }

    @Transactional(readOnly = true)
    public List<VspPartQuotationDto> getItemsByBiddingPackage(Long companyId, String biddingPackageCode, String vendorCode, String partCode, List<String> partCodes, List<String> type) {
        if(type == null || type.size() == 0){
            type = List.of("COMMON");
        }
       List<VspPartQuotationDto> vspPartQuotationDtos = calculateQuotationItemsByPart(companyId, biddingPackageCode, List.of(vendorCode), type);

        List<VspPartQuotationDto> result = new ArrayList<>();
        if (partCodes != null && partCodes.size() > 0){
            for (VspPartQuotationDto item : vspPartQuotationDtos) {
                for (String i : partCodes){
                    if (item.getPartCode().equals(i)){
                        result.add(item);
                    }
                }
            }
            return result;
        }
        else if (!partCode.equals("0")) {
            for (VspPartQuotationDto item : vspPartQuotationDtos) {
                if (CompareUtil.compare(item.getPartCode(), partCode)){
                    result.add(item);
                }
            }
            return result;
        }
        return vspPartQuotationDtos;
    }

    @Transactional(readOnly = true)
    public List<VspPartQuotationDto> getQuotationItemsForNegotiation(Long companyId, String biddingPackageCode, String reOffer, List<String> type) {
//    api lấy thông tin báo giá của nhà thầu từ biên bản đàm phán để tạo báo cáo đàm phán => lấy từ hồ sơ nhà thầu hoặc hiệu chỉnh báo giá
//    type = VENDOR_DOC
        if(type == null || type.isEmpty()){
            type = List.of(QuotationTypeEnum.VENDOR_DOC.getValue(),
                    QuotationTypeEnum.ADJUST.getValue(),
                    QuotationTypeEnum.NEGOTIATION_PROTOCOL.getValue());
        }
        List<VendorEvaluationDto> vendorEvaluationDtos = StaticContextAccessor.getBean(EvaluationDocumentService.class)
                .getAllResultByBiddingCode(companyId, null, biddingPackageCode,
                        com.xdp.utils.constant.Constants.FINANCE_TYPE, com.xdp.utils.constant.Constants.FINANCE_EVALUATION, reOffer, "PASS", null);

        Map<String, VendorEvaluationDto> negotiatingVendor = new HashMap<>();
        for (VendorEvaluationDto item : vendorEvaluationDtos) {
            if ("YES".equalsIgnoreCase(item.getStatusNegotiation())) {
                if (!negotiatingVendor.containsKey(item.getPartCode())) {
                    negotiatingVendor.put(item.getPartCode(), item);
                } else {
                    if (Long.valueOf(item.getRank()) > Long.valueOf(negotiatingVendor.get(item.getPartCode()).getRank())) {
                        negotiatingVendor.put(item.getPartCode(), item);
                    }
                }
            }
        }
        List<String> vendorCodes = new ArrayList<>();
        for (Map.Entry<String, VendorEvaluationDto> entry : negotiatingVendor.entrySet()) {
            vendorCodes.add(entry.getValue().getVendorCode());
        }
        if (vendorCodes.isEmpty()) {
            throw new BusinessException("list_negotiation_vendors_empty");
        }
        return calculateQuotationItemsByPart(companyId, biddingPackageCode, vendorCodes, type);
    }

    @Transactional(readOnly = true)
    public Integer getAllPart(Long companyId, String biddingPackageCode) {
        Optional<VendorSelectionPlan> vendorSelectionPlanOptional = vendorSelectionPlanRepository.findActiveOne
                (companyId, biddingPackageCode, VspStateEnum.CANCEL.getValue(), Constants.ENTITY_ACTIVE);
        if (vendorSelectionPlanOptional.isEmpty()) {
            return 1;
        }
        VendorSelectionPlan vsp = vendorSelectionPlanOptional.get();
        List<VspPartDto> filterItemsByParts = vspPartService.filterItemsByParts(companyId, vsp.getId(), null, null);
        return filterItemsByParts.size();
    }

    private VendorSelectionPlan update(Long companyId, String actor, String id, VspCreateUpdateCommand vspCreateUpdateCommand) {
        Optional<VendorSelectionPlan> vspOptional = vendorSelectionPlanRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if (vspOptional.isEmpty()) {
            throw new EBiddingException(400, "vendor_selection_plan_not_found");
        }
        VendorSelectionPlan vsp = vspOptional.get();
        List<String> validState = List.of(VspStateEnum.NEW.getValue(),
                VspStateEnum.RECALL.getValue(),
                VspStateEnum.REJECTED.getValue());
        if (!validState.contains(vsp.getState())) {
            throw new EBiddingException(400, "state_vsp_not_valid");
        }
        vsp.setDurationOfContract(vspCreateUpdateCommand.getDurationOfContract());
        vsp.setEstimateStartTime(vspCreateUpdateCommand.getEstimateStartTime());
        vsp.setPublishTimeNo(vspCreateUpdateCommand.getPublishTimeNo());
        vsp.setPublishTimeUnit(vspCreateUpdateCommand.getPublishTimeUnit());
        vsp.setPartNumber(vspCreateUpdateCommand.getPartNumber());
        vsp.setAuthorizationLevel(vspCreateUpdateCommand.getAuthorizationLevel());
        vsp.setRequiredProfile(vspCreateUpdateCommand.getRequiredProfile());
        vsp.setDeliveryTerm(vspCreateUpdateCommand.getDeliveryTerm());
        vsp.setWarrantyPeriod(vspCreateUpdateCommand.getWarrantyPeriod());
        vsp.setUpdateBy(actor);
        vsp.setModifiedDate(Date.from(Instant.now()));
        return vendorSelectionPlanRepository.save(vsp);
    }


    private VendorSelectionPlan create(Long companyId, String actor, VspCreateUpdateCommand vspCreateUpdateCommand) {
        boolean isExists = vendorSelectionPlanRepository.existsByCompanyIdAndBiddingPackageCodeAndStateNotAndStatus
                (companyId, vspCreateUpdateCommand.getBiddingPackageCode(), VspStateEnum.CANCEL.getValue(), Constants.ENTITY_ACTIVE);
        if (isExists) {
            throw new BusinessException("bidding_package_belong_to_vendor_selection_plan");
        }
        VendorSelectionPlan vsp = build(companyId, actor, vspCreateUpdateCommand);
        return vendorSelectionPlanRepository.save(vsp);
    }

    private VendorSelectionPlan build(Long companyId, String actor, VspCreateUpdateCommand command) {
        return VendorSelectionPlan.builder()
                .companyId(companyId)
                .biddingPackageCode(command.getBiddingPackageCode())
                .biddingPackageName(command.getBiddingPackageName())
                .biddingType(command.getBiddingType())
                .contractType(command.getContractType())
                .totalAmount(command.getTotalAmount())
                .estimateCost(command.getEstimateCost())
                .vendorSelectionMethod(command.getVendorSelectionMethod())
                .authorizationLevel(command.getAuthorizationLevel())
                .state(VspStateEnum.NEW.getValue())
                .biddingType(command.getBiddingType())
                .fundResource(command.getFundResource())
                .prNumbers(command.getPrNumbers())
                .divisionRefNos(command.getDivisionRefNos())
                .durationOfContract(command.getDurationOfContract())
                .estimateStartTime(command.getEstimateStartTime())
                .publishTimeNo(command.getPublishTimeNo())
                .publishTimeUnit(command.getPublishTimeUnit())
                .partNumber(command.getPartNumber())
                .currencyCode(command.getCurrencyCode())
                .requiredProfile(command.getRequiredProfile())
                .deliveryTerm(command.getDeliveryTerm())
                .warrantyPeriod(command.getWarrantyPeriod())
                .createBy(actor)
                .build();
    }


    public List<VspPartQuotationDto> calculateQuotationItemsByPart(Long companyId, String biddingPackageCode,
                                                                    List<String> vendorCodes, List<String> type) {
        List<VspPartQuotationDto> vspPartQuotationDtos = vspPartService.filterItemsByBiddingCodeAndVendorIds
                (companyId, biddingPackageCode, vendorCodes, type);
        for (VspPartQuotationDto item : vspPartQuotationDtos) {
            BigDecimal generalNetPrice = BigDecimal.ZERO;
            BigDecimal generalTaxAmount = BigDecimal.ZERO;
            BigDecimal generalTotalAmount = BigDecimal.ZERO;
            for (BiddingPackageItemQuotationDto itemDto : item.getItems()) {
                BigDecimal tax = itemDto.getTax() == null ? BigDecimal.ZERO :
                        itemDto.getTax();
                BigDecimal tempNetPrice = itemDto.getNewPriceQuotation() == null ?
                        itemDto.getPriceQuotation()
                        : itemDto.getNewPriceQuotation();
                tempNetPrice = tempNetPrice == null ? BigDecimal.ZERO : tempNetPrice;
                BigDecimal tempTaxAmount = (tempNetPrice.multiply(tax))
                        .divide(BigDecimal.valueOf(100L));
                generalNetPrice = generalNetPrice.add(tempNetPrice);
                generalTaxAmount = generalTaxAmount.add(tempTaxAmount);
                generalTotalAmount = generalTotalAmount.add(tempNetPrice.add(tempNetPrice));
            }
            item.setGeneralNetPrice(generalNetPrice);
            item.setGeneralTaxAmount(generalTaxAmount);
            item.setGeneralTotalAmount(generalTotalAmount);
        }
        return vspPartQuotationDtos;
    }

//    function lay thong tin bao gia cua cac phan cua goi thau cua tat ca cac nha thau
    public List<VspPartQuotationDto> calculateQuotationItemsByPartV2(Long companyId, String biddingPackageCode) {
        List<VspPartQuotationDto> vspPartQuotationDtos = vspPartService.findQuotationItemsByBiddingPackage
                (companyId, biddingPackageCode, null);
        for (VspPartQuotationDto item : vspPartQuotationDtos) {
            BigDecimal generalNetPrice = BigDecimal.ZERO;
            BigDecimal generalTaxAmount = BigDecimal.ZERO;
            BigDecimal generalTotalAmount = BigDecimal.ZERO;
            for (BiddingPackageItemQuotationDto itemDto : item.getItems()) {
                BigDecimal tax = itemDto.getTax() == null ? BigDecimal.ZERO :
                        itemDto.getTax();
                BigDecimal tempNetPrice = itemDto.getNewPriceQuotation() == null ?
                        itemDto.getPriceQuotation()
                        : itemDto.getNewPriceQuotation();
                tempNetPrice = tempNetPrice == null ? BigDecimal.ZERO : tempNetPrice;
                BigDecimal tempTaxAmount = (tempNetPrice.multiply(tax))
                        .divide(BigDecimal.valueOf(100L));
                generalNetPrice = generalNetPrice.add(tempNetPrice);
                generalTaxAmount = generalTaxAmount.add(tempTaxAmount);
                generalTotalAmount = generalTotalAmount.add(tempNetPrice.add(tempNetPrice));
            }
            item.setGeneralNetPrice(generalNetPrice);
            item.setGeneralTaxAmount(generalTaxAmount);
            item.setGeneralTotalAmount(generalTotalAmount);
        }
        return vspPartQuotationDtos;
    }

    public void handleEOffice(Long companyId, String id, EOStateEnum state, String reason, ReceiveEOfficeCommand documentAction) {
        VendorSelectionPlan vendorSelectionPlans = vendorSelectionPlanRepository.findById(id)
                .orElseThrow(() -> new EBiddingException(400, "not-found"));

        String nexState = null;
        if (state == EOStateEnum.APPROVED) {
            nexState = VspStateEnum.APPROVED.getValue();

        } else if (state == EOStateEnum.REJECTED) {
            nexState = VspStateEnum.REJECTED.getValue();

        } else if (state == EOStateEnum.CANCELED) {
            nexState = VspStateEnum.CANCEL.getValue();

        } else if (state == EOStateEnum.SIGNING) {
            nexState = VspStateEnum.PENDING.getValue();

        } else if (state == EOStateEnum.RETURNED) {
            nexState = VspStateEnum.RECALL.getValue();

        } else {
            // policyState = null;
        }
        if (nexState != null) {
            changeState(companyId, null, vendorSelectionPlans.getId(), nexState, null, documentAction.getApprovedDate());
        }
    }
}
