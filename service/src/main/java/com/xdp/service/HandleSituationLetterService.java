package com.xdp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.xdp.command.*;
import com.xdp.dto.*;
import com.xdp.ebiddinglib.utils.enums.BiddingTypeEnum;
import com.xdp.event.AsyncChangeStateEvent;
import com.xdp.event.AsyncCompleteAndCreateCheckListEvent;
import com.xdp.event.AsyncCompleteCheckListEvent;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.*;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.*;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class HandleSituationLetterService {
    private final HandleSituationLetterRepository handleSituationLetterRepository;
    private final HandleSituationDetailRepository handleSituationDetailRepository;
    private final HandleSituationVendorRepository handleSituationVendorRepository;
    private final HandleSituationDetailService handleSituationDetailService;
    private final ObjectMapper objectMapper;
    private final BiddingPackageVendorService biddingPackageVendorService;
    private final BiddingPackageService biddingPackageService;
    private final ApplicationEventPublisher applicationEventPublisher;

    private final WorkflowService workflowService;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;
    private final BiddingPackageRepository biddingPackageRepository;
    private final BiddingPackageVendorRepository biddingPackageVendorRepository;
    private final EvaluationDocumentRepository evaluationDocumentRepository;
    private final VendorSelectionPlanRepository vendorSelectionPlanRepository;
    private final BiddingPackageItemRepository biddingPackageItemRepository;
    private final VspPartRepository vspPartRepository;
    private final NegotiationContractReportRepository negotiationContractReportRepository;
    private final NegotiationContractReportDetailRepository negotiationContractReportDetailRepository;

    @Transactional
    public HandleSituationLetter create(Long companyId, String actorId, HsCreateUpdateCommand command) throws JsonProcessingException {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCode(command.getBiddingPackageCode())
                .orElseThrow(() -> new BusinessException("BiddingPackage not found with code: " + command.getBiddingPackageCode()));
        if (!com.xdp.utils.constant.Constants.PURCHASE_REGULAR.equalsIgnoreCase(biddingPackage.getType())) {
            validateDecision(command.getLegalBase());
        }
        String legalBase = null;
        String reOfferPlan = null;
        String partialEstimateAmount = null;
        if (command.getLegalBase() != null && command.getLegalBase().size() > 0) {
            legalBase = objectMapper.writeValueAsString(command.getLegalBase());
        }
        if (command.getReOfferPlan() != null && command.getReOfferPlan().size() > 0) {
            reOfferPlan = objectMapper.writeValueAsString(command.getReOfferPlan());
        }
        if (command.getPartialEstimateAmount() != null && command.getPartialEstimateAmount().size() > 0) {
            partialEstimateAmount = StringUtils.join(command.getPartialEstimateAmount(), ";");
        }

        HandleSituationLetter handleSituationLetter = HandleSituationLetter.builder()
                .companyId(companyId)
                .title(command.getTitle())
                .biddingPackageCode(command.getBiddingPackageCode())
                .biddingPackageName(command.getBiddingPackageName())
                .vendorSelectionMethod(command.getVendorSelectionMethod())
                .biddingType(command.getBiddingType())
                .fundResource(command.getFundResource())
                .totalAmount(command.getTotalAmount())
                .partNumber(command.getPartNumber())
                .partialEstimateAmount(partialEstimateAmount)
                .legalBase(legalBase)
                .additionalGrounds(command.getAdditionalGrounds())
                .documentReleaseMethod(command.getDocumentReleaseMethod())
                .reOfferExpirationTime(command.getReOfferExpirationTime())
                .reOfferPlan(reOfferPlan)
                .state(HsStateEnum.NEW.getValue())
                .hslState(HsStateEnum.NEW.getValue())
                .createBy(actorId)
                .purchasePlanDetails(null)
                .build();

        if (command.getPurchasePlanDetails() != null) {
            handleSituationLetter.setPurchasePlanDetails(new Gson().toJson(command.getPurchasePlanDetails()));
        }

        HandleSituationLetter hsLetter = handleSituationLetterRepository.save(handleSituationLetter);
        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                HandleSituationLetter.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = com.xdp.utils.MapUtils.processMapperData(JsonObject.mapFrom(hsLetter).getMap());
        workflowService.startRequest(RequestContext.of(companyId,actorId), handleSituationLetter.getId(), entityName, entityName, handleSituationLetter.getBiddingPackageName(), variables);

//        create or update detail of handle situation letter
        handleSituationDetailService.createOrUpdate(companyId, actorId, hsLetter.getId(), command.getHsDetails(), false);

        CheckListCompleteCommand completeCheckListDto0 = CheckListCompleteCommand.builder()
                .type(CheckListTypeEnum.CHECK_LIST_TYPE_430_X.getValue())
                .refType(DocumentAppraisalReport.class.getSimpleName())
                .refId(handleSituationLetter.getBiddingPackageCode())
                .state(ObjectAssignStateEnum.IN_PROGRESS.getValue())
                .userId(handleSituationLetter.getCreateBy())
                .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                .build();
        applicationEventPublisher.publishEvent(new AsyncCompleteCheckListEvent(this, companyId, 0, null, completeCheckListDto0));

        // Check list
        CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                .type(CheckListTypeEnum.CHECK_LIST_TYPE_440_X.getValue())
                .refType(DocumentAppraisalReport.class.getSimpleName())
                .refId(handleSituationLetter.getBiddingPackageCode())
                .state(ObjectAssignStateEnum.COMPLETED.getValue())
                .userId(handleSituationLetter.getCreateBy())
                .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                .build();
        CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();

        createCheckListDto = CheckListCreateCommand.builder()
                .biddingPackageCode(handleSituationLetter.getBiddingPackageCode())
                .type(CheckListTypeEnum.CHECK_LIST_TYPE_450.getValue())
                .refType(HandleSituationLetter.class.getSimpleName())
                .refId(handleSituationLetter.getBiddingPackageCode())
                .payload(CheckListPayloadDto.builder()
                        .type(BiddingPackage.class.getSimpleName())
                        .code(handleSituationLetter.getBiddingPackageCode())
                        .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(companyId, handleSituationLetter.getBiddingPackageCode()))
                        .build()
                )
                .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                .masterUid(handleSituationLetter.getCreateBy())
                .title("Trình ký Báo cáo thẩm định Đánh giá HSĐXKT")
                .involve(List.of(handleSituationLetter.getCreateBy()))
                .build();


        CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                .completeCommand(completeCheckListDto)
                .createCommand(createCheckListDto)
                .build();

        applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));

        //phan code nay danh rieng cho goi mua sam
        if (command.getBiddingPackageVendorDtoList() != null && !command.getBiddingPackageVendorDtoList().isEmpty()) {
            BiddingPackageVendor bpvTop1 = new BiddingPackageVendor();
            Map<String, BiddingPackageVendor> biddingPackageVendorMap = biddingPackageVendorRepository
                    .findAllByBiddingPackageCode(command.getBiddingPackageCode())
                    .stream()
                    .collect(Collectors.toMap(BiddingPackageVendor::getCode, vendor -> vendor));

            // Sắp xếp danh sách vendors theo giá và thời gian tạo, sau đó gán thứ hạng
            int rank = 1;
            for (BiddingPackageVendorDto vendorDto : command.getBiddingPackageVendorDtoList().stream()
                    .sorted(Comparator
                            .comparing(BiddingPackageVendorDto::getQuotedPriceWithVAT) // Sắp xếp theo giá
                            .thenComparing(BiddingPackageVendorDto::getSubmitDate)) // Sắp xếp getSubmitdate, để null cuối cùng
                    .toList()) {

                vendorDto.setVendorRank(rank++);

                // Cập nhật trực tiếp vào BiddingPackageVendor tương ứng trong Map
                BiddingPackageVendor biddingPackageVendor = biddingPackageVendorMap.get(vendorDto.getVendorCode());
                if (biddingPackageVendor != null) {
                    biddingPackageVendor.setVendorRank(vendorDto.getVendorRank());
                    biddingPackageVendor.setQuotedPriceWithVAT(vendorDto.getQuotedPriceWithVAT());
                    if (biddingPackageVendor.getVendorRank() == 1) {
                        bpvTop1 = biddingPackageVendor;
                    }
                }
            }


            List<HsDetailCreateUpdateCommand> hslList = new ArrayList<>();
            List<HsVendorCommand> hsvcList = new ArrayList<>();
            HsDetailCreateUpdateCommand hsl = new HsDetailCreateUpdateCommand();
            hsl.setHandleSituationMethod("INVITE_NEGOTIATE");
            hsl.setCategoryCode("PROPOSE");
            hsl.setPartCode("1");
            HsVendorCommand hsv = new HsVendorCommand();
            hsv.setRank(bpvTop1.getVendorRank() + "");
            hsv.setPartCode("1");
            hsv.setEmail(bpvTop1.getEmail());
            hsv.setVendorCode(bpvTop1.getCode());
            hsv.setVendorName(bpvTop1.getFormalName());
            hsv.setEmail(bpvTop1.getEmail());
            hsv.setRank("1");
            hsv.setNegotiateInvitation(true);
            hsv.setCategoryCode("PROPOSE");
            hsv.setBidAmount(bpvTop1.getQuotedPriceWithVAT());
            hsvcList.add(hsv);
            hsl.setVendors(hsvcList);
            hslList.add(hsl);

            command.setHsDetails(hslList);
            revokeVendorSelectionPlanAndPartAndEvaluationDocument(command.getBiddingPackageCode(), companyId);
            //Tao evaluationDocument cho Dam Phan hop dong
            EvaluationDocument evaluationDocument = new EvaluationDocument();
            evaluationDocument.setBiddingCode(command.getBiddingPackageCode());
            evaluationDocument.setVendorCode(bpvTop1.getCode());
            evaluationDocument.setVendorName(bpvTop1.getFormalName());
            evaluationDocument.setPartCode("1");
            evaluationDocument.setResult("PASS");
            evaluationDocument.setType("MS");
            evaluationDocument.setRank("1");
            evaluationDocument.setState(com.xdp.utils.constant.Constants.APPROVED);
            evaluationDocument.setCompanyId(companyId);
            evaluationDocument.setCreateBy(actorId);
            evaluationDocument.setStatus(Constants.ENTITY_ACTIVE);
            evaluationDocument.setState("NEW");
            evaluationDocumentRepository.save(evaluationDocument);

            //vi goi mua sam skip ke hoach lua chon nha thau nen phai tao sau khi XLTH
            //tao VendorSelectionPlan(Ke hoach lua chon nha thau)
            VendorSelectionPlan vendorSelectionPlan = new VendorSelectionPlan();
            vendorSelectionPlan.setBiddingPackageCode(biddingPackage.getCode());
            vendorSelectionPlan.setBiddingPackageName(biddingPackage.getName());
            vendorSelectionPlan.setCurrencyCode(biddingPackage.getCurrencyCode());
            vendorSelectionPlan.setEstimateCost(biddingPackage.getEstimatedCost());
            vendorSelectionPlan.setFundResource(biddingPackage.getFundResource());
            vendorSelectionPlan.setTotalAmount(biddingPackage.getTotalAmount());
            vendorSelectionPlan.setVspState("APPROVED");
            vendorSelectionPlan.setState("APPROVED");
            vendorSelectionPlan.setCompanyId(companyId);
            vendorSelectionPlan.setPrNumbers(biddingPackage.getPrNumbers());
            vendorSelectionPlan.setStatus(Constants.ENTITY_ACTIVE);

            var vendorSelectionPlanEntity = vendorSelectionPlanRepository.save(vendorSelectionPlan);

            //tao VendorSelectionPlanPart(Ke hoach lua chon nha thau item)
            List<BiddingPackageItem> biddingPackageItemList = biddingPackageItemRepository.findByBiddingPackageCodeAndStatus(command.getBiddingPackageCode(), Constants.ENTITY_ACTIVE);
            VendorSelectionPlanPart vendorSelectionPlanPart = new VendorSelectionPlanPart();
            vendorSelectionPlanPart.setPartCode("1");
            vendorSelectionPlanPart.setVendorSelectionPlanId(vendorSelectionPlanEntity.getId());
            vendorSelectionPlanPart.setBiddingPackageCode(command.getBiddingPackageCode());
            vendorSelectionPlanPart.setStatus(Constants.ENTITY_ACTIVE);
            vendorSelectionPlanPart.setCompanyId(companyId);
            vendorSelectionPlanPart.setCreateBy(actorId);
            for (BiddingPackageItem item : biddingPackageItemList) {
                item.setVendorSelectionPlanId(vendorSelectionPlanEntity.getId());
                item.setPartCode("1");
            }

            biddingPackageItemRepository.saveAll(biddingPackageItemList);
            vspPartRepository.save(vendorSelectionPlanPart);

            handleSituationDetailService.createOrUpdate(companyId, actorId, hsLetter.getId(), command.getHsDetails(), false);

        }

        return hsLetter;
    }

    public void revokeVendorSelectionPlanAndPartAndEvaluationDocument(String biddingPackageCode, Long companyId) {
        // Lấy danh sách VendorSelectionPlan và VendorSelectionPlanPart có status ACTIVE
        List<VendorSelectionPlan> vendorSelectionPlanList = vendorSelectionPlanRepository
                .findByBiddingPackageCodeAndStatusAndCompanyId(biddingPackageCode, Constants.ENTITY_ACTIVE, companyId);

        List<VendorSelectionPlanPart> vendorSelectionPlanPartList = vspPartRepository
                .findByBiddingPackageCodeAndCompanyIdAndStatus(biddingPackageCode, companyId, Constants.ENTITY_ACTIVE);
        List<EvaluationDocument> evaluationDocumentList = evaluationDocumentRepository.findByCompanyIdAndBiddingCodeAndStatus(companyId, biddingPackageCode, Constants.ENTITY_ACTIVE);
        // Cập nhật status = 0 cho tất cả các bản ghi
        vendorSelectionPlanList.forEach(plan -> plan.setStatus(Constants.ENTITY_INACTIVE));
        vendorSelectionPlanPartList.forEach(part -> part.setStatus(Constants.ENTITY_INACTIVE));
        evaluationDocumentList.forEach(part -> part.setStatus(Constants.ENTITY_INACTIVE));
        // Lưu tất cả các thay đổi vào cơ sở dữ liệu
        evaluationDocumentRepository.saveAll(evaluationDocumentList);
        vendorSelectionPlanRepository.saveAll(vendorSelectionPlanList);
        vspPartRepository.saveAll(vendorSelectionPlanPartList);
    }


    @Transactional
    public HandleSituationLetter update(Long companyId, String actorId, Long id, HsCreateUpdateCommand command)
            throws JsonProcessingException {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCode(command.getBiddingPackageCode())
                .orElseThrow(() -> new BusinessException("BiddingPackage not found with code: " + command.getBiddingPackageCode()));
        Optional<HandleSituationLetter> handleSituationLetterOptional = handleSituationLetterRepository
                .findByCompanyIdAndIdAndStatus(companyId, id, Constants.ENTITY_ACTIVE);
        if (handleSituationLetterOptional.isEmpty()) {
            throw new BusinessException("handle_situation_letter_not_found");
        }
        if (!com.xdp.utils.constant.Constants.PURCHASE_REGULAR.equalsIgnoreCase(biddingPackage.getType())) {
            validateDecision(command.getLegalBase());
        }
        String legalBase = null;
        String reOfferPlan = null;
        if (command.getLegalBase() != null && command.getLegalBase().size() > 0) {
            legalBase = objectMapper.writeValueAsString(command.getLegalBase());
        }
        if (command.getReOfferPlan() != null && command.getReOfferPlan().size() > 0) {
            reOfferPlan = objectMapper.writeValueAsString(command.getReOfferPlan());
        }
        HandleSituationLetter handleSituationLetter = handleSituationLetterOptional.get();
        handleSituationLetter.setTitle(command.getTitle());
        handleSituationLetter.setLegalBase(legalBase);
        handleSituationLetter.setDocumentReleaseMethod(command.getDocumentReleaseMethod());
        handleSituationLetter.setAdditionalGrounds(command.getAdditionalGrounds());
        handleSituationLetter.setReOfferPlan(reOfferPlan);
        handleSituationLetter.setReOfferExpirationTime(command.getReOfferExpirationTime());
        handleSituationLetter.setUpdateBy(actorId);
        handleSituationLetter.setModifiedDate(Instant.now());

        if (command.getPurchasePlanDetails() != null) {
            handleSituationLetter.setPurchasePlanDetails(new Gson().toJson(command.getPurchasePlanDetails()));
        }
        HandleSituationLetter letter = handleSituationLetterRepository.save(handleSituationLetter);



//        create or update detail of handle situation letter
        handleSituationDetailService.createOrUpdate(companyId, actorId, letter.getId(), command.getHsDetails(), true);

        // update expire at
        if (handleSituationLetter.getReOfferExpirationTime() != null) {
            biddingPackageService.updateStateByHandleSituationLetter(companyId, letter.getBiddingPackageCode(),
                    null, letter.getReOfferExpirationTime());
        }

        if (command.getBiddingPackageVendorDtoList() != null && !command.getBiddingPackageVendorDtoList().isEmpty()) {
            Map<String, BiddingPackageVendor> biddingPackageVendorMap = biddingPackageVendorRepository.findAllByBiddingPackageCode(command.getBiddingPackageCode())
                    .stream()
                    .collect(Collectors.toMap(BiddingPackageVendor::getCode, vendor -> vendor));

            // Sắp xếp danh sách vendors theo giá và gán thứ hạng
            int rank = 1;
            for (BiddingPackageVendorDto vendorDto : command.getBiddingPackageVendorDtoList().stream()
                    .sorted(Comparator.comparing(BiddingPackageVendorDto::getQuotedPriceWithVAT))
                    .toList()) {
                vendorDto.setVendorRank(rank++);

                // Cập nhật trực tiếp vào BiddingPackageVendor tương ứng trong Map
                BiddingPackageVendor biddingPackageVendor = biddingPackageVendorMap.get(vendorDto.getVendorCode());
                if (biddingPackageVendor != null) {
                    biddingPackageVendor.setVendorRank(vendorDto.getVendorRank());
                    biddingPackageVendor.setQuotedPriceWithVAT(vendorDto.getQuotedPriceWithVAT());
                }
            }

            // Lưu các thay đổi vào database
            biddingPackageVendorRepository.saveAll(biddingPackageVendorMap.values());
        }

        return letter;
    }

    //@Transactional(readOnly = true)
    public HandleSituationLetterDto findOne(Long companyId, String actorId, Long id) {
        Optional<HandleSituationLetter> handleSituationLetterOptional = handleSituationLetterRepository
                .findByCompanyIdAndIdAndStatus(companyId, id, Constants.ENTITY_ACTIVE);
        if (handleSituationLetterOptional.isEmpty()) {
            throw new BusinessException("handle_situation_letter_not_found");
        }
        HandleSituationLetter handleSituationLetter = handleSituationLetterOptional.get();
        HandleSituationLetterDto dto = MapperUtils.map(handleSituationLetter, HandleSituationLetterDto.class);
        List<HandleSituationDetailDto> detailDtos = handleSituationDetailService.findByHsLetter(companyId, handleSituationLetter.getId());
        if (detailDtos.size() > 0) {
            dto.setHsDetails(detailDtos);
        }
        dto.buildConfigWorkflow();
        return dto;
    }

    @Transactional(readOnly = true)
    public List<HandleSituationLetterDto> filterByBiddingPackageV2(Long companyId, String biddingPackageCode,
                                                                   Set<String> methods, String categoryCode,
                                                                   Boolean negotiateInvitation, List<String> state) {

        BiddingPackage biddingPackage = StaticContextAccessor.getBean(BiddingPackageRepository.class)
                .findByCompanyIdAndCode(companyId, biddingPackageCode).orElseThrow(() -> new BusinessException(BusinessCode.bidding_package_not_found));
        if (BiddingTypeEnum.SHORT_TENDER.getValue().equalsIgnoreCase(biddingPackage.getBiddingType())) {
            return null;
        } else {
            List<HandleSituationLetterDto> dto;

            if (BiddingTypeEnum.negoOrPurchaseDirect().contains(biddingPackage.getBiddingType())) {
//            List<HandleSituationVendor> vendor = List.of(HandleSituationVendor.builder()
//                    .partCode(biddingPackage.getListOfPartCodes(biddingPackage.getCurrentPartCodes()))
//                    .build());
//            List<HandleSituationDetailDto> hsDetails = List.of(HandleSituationDetailDto.builder()
//                    .vendors(vendor).build());
//            dto = List.of(HandleSituationLetterDto.builder().hsDetails(hsDetails).build());
                dto = List.of(HandleSituationLetterDto.builder().build());
            } else {
                if (state != null && state.isEmpty()) {
                    state = null;
                }

                List<HandleSituationLetter> handleSituationLetters = handleSituationLetterRepository.filter(
                        biddingPackageCode, Constants.ENTITY_ACTIVE, state);

//                if (handleSituationLetters.isEmpty()) {
//                    throw new BusinessException("handle_situation_letter_not_send");
//                }
                if (methods.isEmpty()) {
                    methods = Set.of("RE_OFFER");
                }
                if (StringUtils.isEmpty(categoryCode)) {
                    categoryCode = "PROPOSE";
                }
                if (negotiateInvitation == null) {
                    negotiateInvitation = true;
                }
                List<Long> ids = handleSituationLetters.stream().map(HandleSituationLetter::getId).collect(Collectors.toList());
                dto = MapperUtils.map(handleSituationLetters, HandleSituationLetterDto.class);

                Map<String, List<HandleSituationDetailDto>> details = handleSituationDetailService.findByHsLetterV2
                        (companyId, ids, categoryCode, methods, negotiateInvitation);

                for (HandleSituationLetterDto item : dto) {
                    for (Map.Entry<String, List<HandleSituationDetailDto>> detailItem : details.entrySet()) {
                        if (CompareUtil.compare(item.getId(), detailItem.getKey())) {
                            item.setHsDetails(detailItem.getValue());
                        }
                    }
                }
            }

            return dto;
        }
    }

    @Transactional(readOnly = true)
    public List<HsLetterShortDto> filterVendorsByBiddingPackage(Long companyId, String biddingPackageCode,
                                                                String method, String categoryCode, Boolean negotiateInvitation,
                                                                List<String> states, String order, String groupVersion) {
        if (StringUtils.isEmpty(order)) {
            order = "desc";
        }
        if (StringUtils.isEmpty(groupVersion)) {
            groupVersion = null;
        }
        Set<String> methods = new HashSet<>();
        if (method.equals("INVITE_NEGOTIATE") || method.equals("RE_OFFER")) {
            methods = Set.of("INVITE_NEGOTIATE", "RE_OFFER");
        } else {
            methods = Set.of(method);
        }

        List<HandleSituationLetterDto> dto = filterByBiddingPackageV2(companyId, biddingPackageCode, methods,
                categoryCode, negotiateInvitation, states);

        List<HandleSituationVendor> vendors = new ArrayList<>();
        for (HandleSituationLetterDto item : dto) {
            if (item.getHsDetails() == null || item.getHsDetails().isEmpty()) {
                break;
            }
            for (HandleSituationDetailDto detailItem : item.getHsDetails()) {
                if (detailItem.getVendors() == null || detailItem.getVendors().isEmpty()) {
                    break;
                }
                vendors.addAll(detailItem.getVendors());
            }
        }
        Map<String, List<HandleSituationVendor>> map = new HashMap<>();
        for (HandleSituationVendor item : vendors) {
            if (item.getGroupVersion() == null) {
                break;
            }
            if (!map.containsKey(item.getGroupVersion())) {
                map.put(item.getGroupVersion(), new ArrayList<>());
            }
            map.get(item.getGroupVersion()).add(item);
        }

        List<HsLetterShortDto> shortDtos = new ArrayList<>();
        List<String> vendorCodes = new ArrayList<>();
        for (Map.Entry<String, List<HandleSituationVendor>> item : map.entrySet()) {
            for (HandleSituationVendor vendor : item.getValue()) {
                vendorCodes.add(vendor.getVendorCode());
            }
        }
        List<BiddingPackageVendor> biddingPackageVendors = biddingPackageVendorService.findVendors(companyId, biddingPackageCode, vendorCodes);

        for (Map.Entry<String, List<HandleSituationVendor>> item : map.entrySet()) {
            List<HandleSituationVendorDto> vendorDto = MapperUtils.map(item.getValue(), HandleSituationVendorDto.class);
            HsLetterShortDto shortDto = HsLetterShortDto.builder()
                    .groupVersion(item.getKey())
                    .vendors(vendorDto)
                    .build();
            shortDtos.add(shortDto);
        }

        for (HsLetterShortDto item : shortDtos) {
            for (HandleSituationVendorDto hsVendor : item.getVendors()) {
                for (BiddingPackageVendor bpVendor : biddingPackageVendors) {
                    if (CompareUtil.compare(hsVendor.getVendorCode(), bpVendor.getCode())) {
                        hsVendor.setRepresentative(bpVendor.getRepresentative());
                        hsVendor.setSituationSubmitDate(bpVendor.getSituationSubmitDate());
                    }
                }
            }
        }

        if ("asc".equalsIgnoreCase(order)) {
            Collections.reverse(shortDtos);
        }
        if (!StringUtils.isEmpty(groupVersion)) {
            String finalGroupVersion = groupVersion;
            return shortDtos.stream().filter(o -> o.getGroupVersion().equals(finalGroupVersion)).collect(Collectors.toList());
        }
        return shortDtos;
    }

    @Transactional(readOnly = true)
    public List<HsLetterShortDto> filterVendorsByBiddingPackage(Long companyId, String biddingPackageCode,
                                                                String method, String categoryCode, Boolean negotiateInvitation,
                                                                String state, String order, String groupVersion) {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCode(biddingPackageCode).orElseThrow(() -> new BusinessException("Bidding package not found with code: " + biddingPackageCode));
        //neu goi thau type=short_tender thi bo qua
        if (BiddingTypeEnum.SHORT_TENDER.getValue().equalsIgnoreCase(biddingPackage.getBiddingType())) {
            return null;
        } else {
            List<String> states = state == null ? null : List.of(state);
            return filterVendorsByBiddingPackage(companyId, biddingPackageCode, method, categoryCode, negotiateInvitation,
                    states, order, groupVersion);
        }
    }

    @Transactional
    public HandleSituationLetterDto changeState(Long companyId, String actorId, Long id, HsStateCommand command) {
        HandleSituationLetter handleSituationLetter = handleSituationLetterRepository.findByCompanyIdAndIdAndStatus(
                        companyId, id, Constants.ENTITY_ACTIVE)
                .orElseThrow(() -> new BusinessException("handle_situation_letter_not_found"));

        handleSituationLetter.setState(command.getNextState());
        handleSituationLetter.setUpdateBy(actorId);
        handleSituationLetter.setModifiedDate(Instant.now());
        handleSituationLetterRepository.save(handleSituationLetter);
        HandleSituationLetterDto handleSituationLetterDto = MapperUtils.map(handleSituationLetter, HandleSituationLetterDto.class);

        // update to package-vendor
        if (Objects.equals(command.getNextState(), HsStateEnum.APPROVED.getValue())) {
            String biddingPackageCode = handleSituationLetter.getBiddingPackageCode();
            HandleSituationLetterDto hsLetter = findOne(companyId, actorId, id);

            List<HandleSituationDetailDto> details = hsLetter.getHsDetails();

//            cap nhat trang thai state cua tung phan cua goi thau
            List<BpPartCreateUpdateCommand> bpCommands = new ArrayList<>();
            for (HandleSituationDetailDto item : details) {
                BpPartCreateUpdateCommand bpPartCreateUpdateCommand = BpPartCreateUpdateCommand.builder()
                        .partCode(item.getPartCode())
                        .state(mappingMethodWithState(item.getHandleSituationMethod()))
                        .reOfferExpirationTime(handleSituationLetter.getReOfferExpirationTime())
                        .build();
                bpCommands.add(bpPartCreateUpdateCommand);
            }
            biddingPackageService.updateStateByHandleSituationLetter(companyId, biddingPackageCode, bpCommands,
                    handleSituationLetter.getReOfferExpirationTime());

            // Check list
            CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_450.getValue())
                    .refType(HandleSituationLetter.class.getSimpleName())
                    .refId(handleSituationLetter.getBiddingPackageCode())
                    .state(ObjectAssignStateEnum.COMPLETED.getValue())
                    .userId(handleSituationLetter.getCreateBy())
                    .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                    .build();
            CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();

            createCheckListDto = CheckListCreateCommand.builder()
                    .biddingPackageCode(handleSituationLetter.getBiddingPackageCode())
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_460.getValue())
                    .refType(HandleSituationLetter.class.getSimpleName())
                    .refId(handleSituationLetter.getBiddingPackageCode())
                    .payload(CheckListPayloadDto.builder()
                            .type(BiddingPackage.class.getSimpleName())
                            .code(handleSituationLetter.getBiddingPackageCode())
                            .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(companyId, handleSituationLetter.getBiddingPackageCode()))
                            .build()
                    )
                    .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                    .masterUid(handleSituationLetter.getCreateBy())
                    .title("(Vượt dự toán) trình ký E-O: 1.- 1 túi: Báo cáo đánh giá HSDT/ HSĐX - 2 túi: Báo cáo ĐG HSĐX TC ; 2. Báo cáo XLTH sau đánh giá")
                    .involve(List.of(handleSituationLetter.getCreateBy()))
                    .build();


            CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                    .completeCommand(completeCheckListDto)
                    .createCommand(createCheckListDto)
                    .build();

            applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));

//            cap nhat thong tin cho cac nha thau khi duoc yeu cau chao lai gia
            updateVendorsInBiddingPackage(biddingPackageCode, details);
        }

        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", HandleSituationLetter.class.getSimpleName());
            put("refId", id);
            put("state", handleSituationLetter.getState());
            put("executedPerson", handleSituationLetter.getCreateBy());
            put("executedAt", Instant.now());
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, companyId, 0, "AsyncChangeStateEvent", changeCmd));

        return handleSituationLetterDto;
    }

    private void updateVendorsInBiddingPackage(String biddingPackageCode, List<HandleSituationDetailDto> details) {
        List<HandleSituationDetailDto> reOfferHsLetters = details.stream()
                .filter(o -> CompareUtil.compare("PROPOSE", o.getCategoryCode())
                        && CompareUtil.compare(HsMethodEnum.RE_OFFER.getValue(), o.getHandleSituationMethod()))
                .collect(Collectors.toList());

        if (reOfferHsLetters.isEmpty()) {
            return;
        }
        List<HandleSituationVendor> vendors = new ArrayList<>();
        for (HandleSituationDetailDto item : reOfferHsLetters) {
            for (HandleSituationVendor itemVendor : item.getVendors()) {
                if (itemVendor.getNegotiateInvitation()) {
                    vendors.add(itemVendor);
                }
            }
        }

        if (vendors.isEmpty()) {
            return;
        }
        String groupVersion = vendors.get(0).getGroupVersion();

        List<String> vendorCodes = new ArrayList<>();
        HashMap<String, List<String>> partCodes = new HashMap<>();
        for (HandleSituationVendor vendor : vendors) {
//                if (!Objects.equals(lastShortDto.getGroupVersion(), vendor.getGroupVersion())) continue;
            if (!partCodes.containsKey(vendor.getVendorCode())) {
                partCodes.put(vendor.getVendorCode(), List.of(vendor.getPartCode()));
                vendorCodes.add(vendor.getVendorCode());
            } else {
                partCodes.get(vendor.getVendorCode()).add(vendor.getPartCode());
            }
        }
        StaticContextAccessor.getBean(BiddingPackageVendorService.class).updateSituation(biddingPackageCode,
                vendorCodes, groupVersion, HsMethodEnum.RE_OFFER.getValue(),
                SituationStateEnum.REQUEST.getValue(), partCodes);
    }

    private String mappingMethodWithState(String method) {
        if (HsMethodEnum.RE_OFFER.getValue().equals(method)) {
            return "RE_OFFER";
        } else if (HsMethodEnum.INVITE_NEGOTIATE.getValue().equals(method)) {
            return "INVITE_NEGOTIATE";
        } else if (HsMethodEnum.CANCEL.getValue().equals(method)) {
            return "CANCEL";
        } else if (HsMethodEnum.CANCEL_RE_BIDDING.getValue().equals(method)) {
            return "CANCEL_RE_BIDDING";
        } else if (HsMethodEnum.ADJUST_BUDGET.getValue().equals(method)) {
            return "BUDGET_ADJUSTMENT";
        }
        return null;
    }

    private void validateDecision(List<DecisionCommand> decisions) {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        if (decisions != null) {
            for (DecisionCommand letter : decisions) {
                Set<ConstraintViolation<DecisionCommand>> violations = validator.validate(letter);
                if (violations.size() > 0) throw new BusinessException(ValidationCode.validate_error);
            }
        }
    }

    public HashMap<String, Object> getByBiddingPackageCode(Long companyId, String userId, String biddingPackageCode,
                                                           String cateGory, String method, Boolean negotiateInvitation) {
        HashMap<String, Object> result = new HashMap<>();

        HandleSituationLetter handleSituationLetters = handleSituationLetterRepository.findTopByCompanyIdAndBiddingPackageCodeAndStatusOrderByCreateDateDesc(
                companyId, biddingPackageCode, Constants.ENTITY_ACTIVE);

        if (handleSituationLetters == null) {
            return new HashMap<>();
        }

        if (Objects.equals(cateGory, "ALL") || Objects.equals(cateGory, "")) {
            cateGory = null;
        }
        if (Objects.equals(method, "ALL") || Objects.equals(method, "")) {
            method = null;
        }

        // lấy giá trị cuối cùng
        result.put("reOfferExpirationTime", handleSituationLetters.getReOfferExpirationTime());
        result.put("approvedTime", handleSituationLetters.getApprovedTime());
        result.put("reOfferPlan", Arrays.asList(new Gson().fromJson(handleSituationLetters.getReOfferPlan(), ReOfferPlanDto[].class)));

        List<Long> handleSituationLetterIds = List.of(handleSituationLetters.getId());

        List<HandleSituationVendor> handleSituationVendors;
        if (negotiateInvitation != null && negotiateInvitation) {
            handleSituationVendors = handleSituationVendorRepository.findByLetterAndCategoryAndNegotiateInvitation(
                    companyId, handleSituationLetterIds, cateGory, Constants.ENTITY_ACTIVE);
        } else {
            handleSituationVendors = handleSituationVendorRepository.findByLetterAndCategory(
                    companyId, handleSituationLetterIds, cateGory, Constants.ENTITY_ACTIVE);
        }

        List<HandleSituationDetail> handleSituationDetails = handleSituationDetailRepository.findByLetterAndCategoryAndMethods(handleSituationLetterIds,
                cateGory, Set.of(method), Constants.ENTITY_ACTIVE);

        HashMap<String, HashMap<String, Object>> vendors = new HashMap<>();
        HashMap<String, HashMap<String, Object>> vendorsInPart = new HashMap<>();
        HashMap<String, String> partTypes = new HashMap<>();

        handleSituationDetails.forEach(item -> partTypes.put(item.getPartCode(), item.getHandleSituationMethod()));

        handleSituationVendors.forEach(item -> {
            if (!partTypes.containsKey(item.getPartCode())) return;

            if (vendors.containsKey(item.getVendorCode())) {
                List vendorPartCodes = MapperUtils.map(vendors.get(item.getVendorCode()).get("partCodes"), List.class);
                if (!vendorPartCodes.contains(item.getPartCode())) {
                    vendorPartCodes.add(item.getPartCode());
                }
                vendors.get(item.getVendorCode()).put("partCodes", vendorPartCodes);

            } else {
                HashMap<String, Object> content = new HashMap<>();
                content.put("vendorName", item.getVendorName());
                content.put("vendorCode", item.getVendorCode());
                content.put("partCodes", List.of(item.getPartCode()));
                content.put("bidAmount", item.getBidAmount());

                vendors.put(item.getVendorCode(), content);
            }

            // ghép partCode___vendor_123
            String partVendorKey = String.format("%s___%s", item.getPartCode(), item.getVendorCode());
            if (!vendorsInPart.containsKey(partVendorKey)) {
                HashMap<String, Object> content = new HashMap<>();
                content.put("vendorName", item.getVendorName());
                content.put("vendorCode", item.getVendorCode());
                content.put("rank", item.getRank());
                content.put("handleSituationMethod", partTypes.get(item.getPartCode()));
                content.put("bidAmount", item.getBidAmount());
                content.put("reQuotationBidAmount", 0); // @@@FIXME: cần lấy giá báo giá lại
                content.put("groupVersion", item.getGroupVersion());

                vendorsInPart.put(partVendorKey, content);
            }
        });

        List<HashMap<String, Object>> proposeVendors = new ArrayList<>();
        HashMap<String, List<Object>> proposePartVendors = new HashMap<>();

        if (!vendors.isEmpty()) {
            for (Map.Entry<String, HashMap<String, Object>> entry : vendors.entrySet()) {
                proposeVendors.add(entry.getValue());
            }
        }

        if (!vendorsInPart.isEmpty()) {
            for (Map.Entry<String, HashMap<String, Object>> entry : vendorsInPart.entrySet()) {
                String[] temp = entry.getKey().split("___");
                if (!proposePartVendors.containsKey(temp[0])) {
                    proposePartVendors.put(temp[0], new ArrayList<>());
                }
                proposePartVendors.get(temp[0]).add(entry.getValue());
            }
        }

        result.put("proposeVendors", proposeVendors);
        result.put("proposePartVendors", proposePartVendors);

        return result;
    }

    @Transactional(readOnly = true)
    public List<BiddingPackageVendorDto> filterSubmitVendors(Long companyId, String userId, String biddingPackageCode) {
        Map<String, Object> map = new HashMap<>();
        map.put("biddingPackageCode", biddingPackageCode);
        map.put("situation", "RE_OFFER");
        map.put("situationState", List.of("FEED_BACK"));
        map.put("hasFeedBack", 1);
        List<BiddingPackageVendorDto> vendorDtos = biddingPackageVendorService.filterRelateQuotationDoc(companyId, userId, map);
        if (vendorDtos.isEmpty()) {
            throw new BusinessException("vendor_submit_quotation_doc_empty");
        }
        List<HsLetterShortDto> shortDtos = filterVendorsByBiddingPackage
                (companyId, biddingPackageCode, "RE_OFFER",
                        "PROPOSE", null, HsStateEnum.SENT.getValue(), null, null);
        if (shortDtos.isEmpty()) {
            throw new BusinessException("negotate_vendor_empty");
        }
        List<BiddingPackageVendorDto> result = new ArrayList<>();
        String latestGroupVersion = shortDtos.get(0).getGroupVersion();
        for (BiddingPackageVendorDto item : vendorDtos) {
            if (CompareUtil.compare(latestGroupVersion, item.getGroupVersion())) {
                result.add(item);
            }
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<HsLetterShortDto> filterSubmitVendorHistory(Long companyId, String userId, String biddingPackageCode, String groupVersion) {
        if (StringUtils.isEmpty(groupVersion)) {
            groupVersion = null;
        }
        Map<String, Object> map = new HashMap<>();
        map.put("biddingPackageCode", biddingPackageCode);
        map.put("situation", "RE_OFFER");
        map.put("situationState", List.of("CONFIRMED", "FEED_BACK"));
        map.put("hasFeedBack", 1);

        List<BiddingPackageVendorDto> vendorDtos = biddingPackageVendorService.filterRelateQuotationDoc(companyId, userId, map);
        if (vendorDtos.isEmpty()) {
            throw new BusinessException("vendor_submit_quotation_doc_empty");
        }

        List<HsLetterShortDto> shortDtos = filterVendorsByBiddingPackage(companyId, biddingPackageCode, "RE_OFFER",
                "PROPOSE", null, List.of(HsStateEnum.SENT.getValue(), HsStateEnum.APPROVED.getValue()),
                "asc", groupVersion);

        if (shortDtos.isEmpty()) {
            throw new BusinessException("negotate_vendor_empty");
        }

        if (vendorDtos.isEmpty()) {
            return new ArrayList<>();
        }

        for (HsLetterShortDto item : shortDtos) {
            item.setReOfferVendors(new ArrayList<>());
        }

        for (BiddingPackageVendorDto item : vendorDtos) {
            for (HsLetterShortDto shortItem : shortDtos) {
                if (CompareUtil.compare(item.getGroupVersion(), shortItem.getGroupVersion())) {
                    shortItem.getReOfferVendors().add(item);
                }
            }
        }

        return shortDtos.stream()
                .filter(o -> !o.getReOfferVendors().isEmpty())
                .collect(Collectors.toList());
    }

    @Transactional
    public void changeStateAfterCancelBiddingPackage(Long companyId, String biddingPackageCode, String task) {
        List<HandleSituationLetter> hsLetters = handleSituationLetterRepository.findByCompanyIdAndBiddingPackageCodeAndStatus
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE);
        Instant now = Instant.now();
        for (HandleSituationLetter item : hsLetters) {
            if (!HsStateEnum.CANCELED.getValue().equals(item.getState())) {
                item.setState(HsStateEnum.CANCELED.getValue());
                item.setTask(task);
                item.setModifiedDate(now);
            }
        }
        handleSituationLetterRepository.saveAll(hsLetters);
    }

    public void handleEOffice(Long companyId, Long id, EOStateEnum state, String reason) {
        String nexState = null;
        if (state == EOStateEnum.APPROVED) {
            nexState = HsStateEnum.APPROVED.getValue();

        } else if (state == EOStateEnum.REJECTED) {
            nexState = HsStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.CANCELED) {
            nexState = HsStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.SIGNING) {
            nexState = HsStateEnum.PENDING.getValue();

        } else if (state == EOStateEnum.RETURNED) {
            nexState = HsStateEnum.REJECTED.getValue();

        } else if (state == EOStateEnum.DRAFT) {
            nexState = HsStateEnum.RECALL.getValue();

        } else {
            // nexState = null;
        }
        if (nexState != null) {
            HsStateCommand nextState = HsStateCommand.builder().nextState(nexState).build();
            changeState(companyId, null, id, nextState);
        }
    }

    public void checkLogError(String data, String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }

    public void syncWaiting(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, com.xdp.utils.constant.Constants.PENDING, req); // 2 chờ phê duyệt
    }

    public void syncReject(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, com.xdp.utils.constant.Constants.REJECT, req); // từ chối
    }

    public void syncApprove(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, com.xdp.utils.constant.Constants.APPROVED, req); // 3 phê duyệt
    }

    public void syncCancel(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, com.xdp.utils.constant.Constants.CANCELED, req); // 3 phê duyệt
    }

    public void syncStage(Long cid, String uid, String stage, Map<String, Object> req) {
        if (req.get("processInstanceId") == null) {
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        var pr = handleSituationLetterRepository.findByCompanyIdAndStatusAndId(cid, com.xdp.utils.constant.Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new HandleSituationLetter());
        if (pr.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setState(stage);
        pr.setHslState(stage);
        handleSituationLetterRepository.save(pr);
    }

    public Boolean allowCreateXlth(String biddingPackageCode, Long companyId, String userId) {
//        "accept": "SUCCESS",
//        List<NegotiationContractReport> negotiationContractReport = negotiationContractReportRepository.findByBiddingCodeAndCompanyId(biddingPackageCode, companyId);
//
//        if (!negotiationContractReport.isEmpty()) {
//            return false;
//        }
//        BiddingPackage biddingPackage = biddingPackageRepository.findByCode(biddingPackageCode)
//                .orElseThrow(() -> new BusinessException("BiddingPackage not found with code: " + biddingPackageCode));
//        List<NegotiationContractReportDetail> negotiationContractReportDetails = negotiationContractReportDetailRepository.findByNegotiationContractReportIdAndStatus(negotiationContractReport.get().getId(), Constants.ENTITY_ACTIVE);
//        if (negotiationContractReportDetails.isEmpty()) {
//            return false;
//        }
//        NegotiationContractReportDetail detail = negotiationContractReportDetails.get(0);
//
//        if (BiddingPackageEnum.NEGOTIATE_CONTRACTOR_SELECTION.getValue().equalsIgnoreCase(biddingPackage.getState())
//                && negotiationContractReport.get().getBiddingState().equalsIgnoreCase("APPROVED")
//                && "SUCCESS".equalsIgnoreCase(detail.getAccept())) {
//            return true;
//        }
        return true;
    }

}
