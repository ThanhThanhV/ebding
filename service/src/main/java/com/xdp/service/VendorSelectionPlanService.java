package com.xdp.service;

import com.xdp.command.*;
import com.xdp.dto.*;
import com.xdp.ebiddinglib.utils.enums.TimeUnitEnum;
import com.xdp.event.AsyncChangeStateEvent;
import com.xdp.event.AsyncCompleteAndCreateCheckListEvent;
import com.xdp.event.AsyncCreateCheckListEvent;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.*;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.xdp.lib.utils.Constants.ENTITY_ACTIVE;


@Service
@RequiredArgsConstructor
public class VendorSelectionPlanService {
    private static final Logger LOGGER = LoggerFactory.getLogger(VendorSelectionPlanService.class);
    private final VendorSelectionPlanRepository vendorSelectionPlanRepository;
    private final BiddingPackageRepository biddingPackageRepository;
    private final BiddingPackageService biddingPackageService;
    private final BpPartService bpPartService;
    private final VendorSelectionPlanDecisionRepository vendorSelectionPlanDecisionRepository;
    private final VspPartService vspPartService;
    private final VspDecisionService vspDecisionService;
    private final StateService stateService;
    private final PermissionService permissionService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final BiddingPackageItemRepository biddingPackageItemRepository;
    private final WorkflowService workflowService;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;
    private final AppraisalRepository appraisalRepository;
    private final BiddingPackageVendorService biddingPackageVendorService;
    private final MdService mdService;

    public Page<VendorSelectionPlanDto> search(Long companyId, String userId, Map<String, Object> req, Pageable pageable) {
        Boolean assignedToMe = req.containsKey("assignedToMe") && req.get("assignedToMe") instanceof Boolean ? (Boolean) req.get("assignedToMe") : null;
        List<String> states = req.get("states") instanceof List ? (List<String>) req.get("states") : null;
        List<String> biddingTypes = req.get("biddingTypes") instanceof List ? (List<String>) req.get("biddingTypes") : null;
        List<String> filterPackageCodes = req.get("filterPackageCodes") instanceof List ? (List<String>) req.get("filterPackageCodes") : null;
        List<String> filterCreatedByIds = req.get("filterCreatedByIds") instanceof List ? (List<String>) req.get("filterCreatedByIds") : null;
        String search = req.containsKey("search") ? (String) req.get("search") : null;
        Instant fromDate = null;
        Instant toDate = null;
        try { fromDate = com.xdp.utils.DateFormatter.formatDate((String) req.get("fromDate")); } catch (Exception ignored) {}
        try { toDate = com.xdp.utils.DateFormatter.formatDate((String) req.get("toDate")); } catch (Exception ignored) {}
        Long amountFrom = req.get("amountFrom") != null ? Long.parseLong(req.get("amountFrom").toString()) : null;
        Long amountTo = req.get("amountTo") != null ? Long.parseLong(req.get("amountTo").toString()) : null;

        List<String> biddingCodes = null;
        if (assignedToMe != null && assignedToMe) {
            UserInfoDto userInfoDto = mdService.getEmployee(companyId).stream().filter(u -> u.getUserId() != null && u.getUserId().equals(userId))
                    .findFirst().orElse(null);
            if (userInfoDto != null) {
                biddingCodes = biddingPackageRepository.getBiddingAssignedToMe(userInfoDto.getId());
            }
        }
        // Lĩnh vực mua sắm: KHLCNCC của gói có ít nhất 1 dòng hàng thuộc lĩnh vực đã chọn
        List<Long> shoppingSectorIds = req.get("shoppingSectorIds") instanceof List<?> l
                ? l.stream().filter(java.util.Objects::nonNull).map(v -> Long.valueOf(v.toString())).toList() : null;
        com.xdp.utils.ShoppingSectorFilter sector = com.xdp.utils.ShoppingSectorFilter.of(shoppingSectorIds);
        PermissionResultDto perm = permissionService.checkPermission(companyId, userId, VendorSelectionPlan.class.getSimpleName());
        return vendorSelectionPlanRepository.search(companyId, states, biddingCodes, biddingTypes, search,
                perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(), perm.getBiddingPackages(),
                filterPackageCodes, filterCreatedByIds, fromDate, toDate, amountFrom, amountTo,
                sector.flag(), sector.ids(), pageable)
                .map(this::convertToDto);
    }

    private VendorSelectionPlanDto convertToDto(Object[] row) {
        try {
            VendorSelectionPlan vsp = (VendorSelectionPlan) row[0];
            String avspState = row[1] != null ? (String) row[1] : null;
            String biddingState = row[2] != null ? (String) row[2] : null;
            VendorSelectionPlanDto vendorSelectionPlanDto = MapperUtils.map(vsp, VendorSelectionPlanDto.class);
            vendorSelectionPlanDto.setAvspState(avspState);
            vendorSelectionPlanDto.setBidPackageState(biddingState);
            return vendorSelectionPlanDto;
        }catch (Exception e) {
        }
        return new VendorSelectionPlanDto();
    }

    //@Transactional(readOnly = true)
    public Page<VendorSelectionPlanDto> filter(Long companyId, String userId, String query, List<String> state,
                                               List<String> biddingType, List<String> vendorSelectionMethod,
                                               List<String> contractType, String from, String to, Pageable pageable) {

        // Kiểm tra quyền hạn
        PermissionResultDto perm = permissionService.checkPermission(companyId, userId, VendorSelectionPlan.class.getSimpleName());

        Page<VendorSelectionPlan> page = vendorSelectionPlanRepository.filter(
                companyId, query, state, biddingType, vendorSelectionMethod, contractType,
                perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(), pageable);

        List<VendorSelectionPlanDto> dtoList = MapperUtils.map(page.getContent(), VendorSelectionPlanDto.class);

        Map<Long, String> aprraisalVendorMap = appraisalRepository.findAll()
                .stream()
                .filter(apr -> apr.getVendorSelectionPlanId() != null && apr.getAvspState() != null)  // Loại bỏ các phần tử có giá trị null
                .collect(Collectors.toMap(
                        AprraisalVendorSelectionPlan::getVendorSelectionPlanId,
                        apr -> Optional.ofNullable(apr.getAvspState()).orElse("DEFAULT_STATE"),  // Giá trị mặc định nếu AvspState là null
                        (existing, replacement) -> existing  // Giữ lại giá trị đầu tiên nếu có trùng lặp
                ));

        Map<String, String> safeStateBidPackageMap = biddingPackageRepository.findAll()
                .stream()
                .collect(Collectors.toMap(
                        BiddingPackage::getCode,
                        BiddingPackage::getState,
                        (existing, replacement) -> existing  // Keep existing value if duplicate key
                ));


        dtoList.forEach(dto -> {
            dto.setAvspState(aprraisalVendorMap.get(dto.getId()));
            if (safeStateBidPackageMap.containsKey(dto.getBiddingPackageCode())) {
                dto.setBidPackageState(safeStateBidPackageMap.get(dto.getBiddingPackageCode()));
            }
        });

        return new PageImpl<>(dtoList, pageable, page.getTotalElements());
    }


    public VendorSelectionPlanDetailDto getDetailFromBidding(Long companyId, String biddingCode, String level) {
//        BiddingPackage biddingPackage = biddingPackageRepository.findByCode(biddingCode)
//                .orElseThrow(()->new BusinessException("BiddingPackage not found with code:" + biddingCode));
//        if(com.xdp.utils.constant.Constants.PURCHASE_REGULAR.equalsIgnoreCase(biddingPackage.getType())){
//            return null;
//        }
        Optional<VendorSelectionPlan> vendorSelectionPlanOpt = vendorSelectionPlanRepository.findByCompanyIdAndBiddingPackageCodeAndStatusAndVspStateNot(
                companyId, biddingCode, Constants.ENTITY_ACTIVE, com.xdp.utils.constant.Constants.CANCELED);

        if (vendorSelectionPlanOpt.isEmpty()) {
            throw new BusinessException(BusinessCode.bidding_do_not_have_vendor_selection);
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

    public VendorSelectionPlanDetailDto detail(Long companyId, String uid, Long id) {

//        Map<String, Object> getUserDataPermission = userService.getUserDataPermission(companyId, uid);

        Optional<VendorSelectionPlan> vendorSelectionPlanOpt = vendorSelectionPlanRepository.findByCompanyIdAndIdAndStatus(
                companyId, id, Constants.ENTITY_ACTIVE);

        if (vendorSelectionPlanOpt.isEmpty()) {
            throw new BusinessException(ValidationCode.not_found);
        }

        VendorSelectionPlan vendorSelectionPlan = vendorSelectionPlanOpt.get();

        VendorSelectionPlanDetailDto result = MapperUtils.map(vendorSelectionPlan, VendorSelectionPlanDetailDto.class);

        List<VendorSelectionPlanDecision> decides = vendorSelectionPlanDecisionRepository.findByCompanyIdAndVendorSelectionPlanIdAndStatus(
                companyId, vendorSelectionPlan.getId(), Constants.ENTITY_ACTIVE
        );

        result.setDecisions(Arrays.asList(decides.toArray()));
        result.buildConfigWorkflow(id);
        return result;
    }

    @Transactional
    public VendorSelectionPlanDto createOrUpdate(Long companyId, String actor, VspCreateUpdateCommand vspCreateUpdateCommand) {
        LOGGER.info("Create or update vendor selection plan");
        VendorSelectionPlan vendorSelectionPlan;
        if (vspCreateUpdateCommand.getId() == null) {
            vendorSelectionPlan = create(companyId, actor, vspCreateUpdateCommand);
            String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                    VendorSelectionPlan.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
            Map<String, Object> variables = com.xdp.utils.MapUtils.processMapperData(JsonObject.mapFrom(vendorSelectionPlan).getMap());

            workflowService.startRequest(RequestContext.of(companyId, actor), vendorSelectionPlan.getId(), entityName, entityName, vendorSelectionPlan.getBiddingPackageCode(), variables);
            //----------------
        } else {
//            update vendor selection plan
            vendorSelectionPlan = update(companyId, actor, vspCreateUpdateCommand.getId(), vspCreateUpdateCommand);
        }
        if (vspCreateUpdateCommand.getParts() == null || vspCreateUpdateCommand.getParts().isEmpty()) {
            throw new BusinessException(ValidationCode.vendor_selection_plan_part_not_empty);
        }
//        create part of vendor selection plan
        Long id = vendorSelectionPlan.getId();
        if (vspCreateUpdateCommand.getParts() == null || vspCreateUpdateCommand.getParts().isEmpty()) {
            throw new BusinessException(ValidationCode.vsp_part_not_empty);
        }
        vspPartService.create(companyId, actor, id, vspCreateUpdateCommand.getBiddingPackageCode(), vspCreateUpdateCommand.getParts());
        vspDecisionService.create(companyId, actor, id, vspCreateUpdateCommand.getDecisions());
        return MapperUtils.map(vendorSelectionPlan, VendorSelectionPlanDto.class);
    }

    @Transactional
    public VendorSelectionPlanDto updatePart(Long companyId, String actor, List<VspPartCreateCommand> vspCreateUpdateCommand,
                                             String biddingId, String vendorId, String reOffer, String type) {
        LOGGER.info("Create or update vendor selection plan");
        Optional<VendorSelectionPlan> vendorSelectionPlan;

        BiddingPackage biddingPackage = biddingPackageRepository.findByCode(biddingId)
                .orElseThrow(() -> new BusinessException("BiddingPackage code not found with code: " + biddingId));

        //neu la goi mua sam thi bo qua
//        if(biddingPackage.getType()!=null
//                && com.xdp.utils.constant.Constants.PURCHASE_REGULAR.equalsIgnoreCase(biddingPackage.getType())){
//            return null;
//        }else {
        if (StringUtils.isEmpty(biddingId)) {
            throw new BusinessException(ValidationCode.cannot_update_because_bidding_package_not_existed);
        } else {
//            update vendor selection plan
            vendorSelectionPlan = vendorSelectionPlanRepository.findByBiddingPackageCodeAndStatus(biddingId, Constants.ENTITY_ACTIVE);
        }
        if (vendorSelectionPlan.isEmpty()) {
            throw new BusinessException(BusinessCode.vendor_selection_plan_part_not_empty);
        }
        if (vspCreateUpdateCommand.size() == 0) {
            throw new BusinessException(BusinessCode.vendor_selection_plan_part_not_empty);
        }
//        create part of vendor selection plan
        if (org.apache.commons.lang3.StringUtils.isEmpty(type)) {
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

        return MapperUtils.map(vendorSelectionPlan.get(), VendorSelectionPlanDto.class);
//        }
    }


    @Transactional
    public void delete(Long companyId, String actor, Long id) {
        LOGGER.info("Delete vendor selection plan '{}' in company '{}'", id, companyId);
        Optional<VendorSelectionPlan> vspOptional = vendorSelectionPlanRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if (vspOptional.isEmpty()) {
            throw new BusinessException(BusinessCode.vendor_selection_plan_not_found);
        }
        VendorSelectionPlan vendorSelectionPlan = vspOptional.get();
        if (!VspStateEnum.NEW.getValue().equals(vendorSelectionPlan.getVspState())) {
            throw new BusinessException(BusinessCode.vsp_state_invalid);
        }
        vendorSelectionPlan.setStatus(Constants.ENTITY_INACTIVE);
        vendorSelectionPlan.setUpdateBy(actor);
        vendorSelectionPlan.setModifiedDate(Instant.now());
        vendorSelectionPlanRepository.save(vendorSelectionPlan);
    }

    @Transactional
    public VendorSelectionPlan changeState(Long companyId, String userId, Long id, String nextState, String reason, ReceiveEOfficeCommand documentAction) {
        Optional<VendorSelectionPlan> vspOptional = vendorSelectionPlanRepository.findByIdAndStatusAndVspStateIn(id, Constants.ENTITY_ACTIVE,
                List.of(VspStateEnum.NEW.getValue(),
                        VspStateEnum.CONFIRMED.getValue(),
                        VspStateEnum.PENDING.getValue(),
                        VspStateEnum.CANCEL.getValue(),
                        VspStateEnum.RECALL.getValue(),
                        VspStateEnum.REJECTED.getValue()));
        if (vspOptional.isEmpty()) {
            throw new BusinessException("vendor_selection_plan_not_found");
        }
        VendorSelectionPlan vsp = vspOptional.get();
        boolean isExistNextState = stateService.checkNextState(com.xdp.utils.constant.Constants.VENDOR_SELECTION_PLAN,
                com.xdp.utils.constant.Constants.VENDOR_SELECTION_PLAN, nextState, vsp.getVspState());
        if (!isExistNextState) {
            throw new BusinessException("vsp_state_invalid");
        }

        vsp.setVspState(nextState);
        if (nextState.equals("APPROVED") && documentAction != null) {
            vsp.setSignDay(documentAction.getApprovedDate());
        }
        if (List.of(VspStateEnum.REJECTED.getValue(),
                        VspStateEnum.RECALL.getValue(),
                        VspStateEnum.CANCEL.getValue())
                .contains(nextState)) {
            vsp.setReply(reason);
        }
        vsp = vendorSelectionPlanRepository.save(vsp);

        if (VspStateEnum.CONFIRMED.getValue().equals(vsp.getVspState())) {
            Integer partTotal = vsp.getPartNumber();
            List<Integer> partCodes = IntStream.range(1, partTotal + 1).boxed().collect(Collectors.toList());
            List<String> strPartCodes = partCodes.stream().map(Object::toString).collect(Collectors.toList());
            // save to package
            StaticContextAccessor.getBean(BiddingPackageService.class).updatePartCode(
                    vsp.getBiddingPackageCode(), strPartCodes, vsp.getDurationOfContract(), vsp.getDeliveryTerm(),
                    vsp.getWarrantyPeriod());

            List<VspPartDto> vspPartDtos = vspPartService.filterItemsByParts
                    (companyId, id, null, com.xdp.utils.constant.Constants.PART_LEVEL);

            List<BpPartCreateUpdateCommand> commands = new ArrayList<>();

            for (VspPartDto item : vspPartDtos) {
                BpPartCreateUpdateCommand command = BpPartCreateUpdateCommand.builder()
                        .partCode(item.getPartCode())
                        .state(BiddingPackageEnum.VENDOR_SELECTION_PLAN.getValue())
                        .build();
                commands.add(command);
            }

            bpPartService.create(companyId, vsp.getBiddingPackageCode(), commands);
            // Check list
            CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_80.getValue())
                    .refType(VendorSelectionPlan.class.getSimpleName())
                    .refId(vsp.getBiddingPackageCode())
                    .state(ObjectAssignStateEnum.COMPLETED.getValue())
                    .userId(vsp.getCreateBy())
                    .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                    .build();

            CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
                    .biddingPackageCode(vsp.getBiddingPackageCode())
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_100.getValue())
                    .refType(BiddingDocument.class.getSimpleName())
                    .refId(vsp.getBiddingPackageCode())
                    .payload(CheckListPayloadDto.builder()
                            .type(BiddingPackage.class.getSimpleName())
                            .code(vsp.getBiddingPackageCode())
                            .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(companyId, vsp.getBiddingPackageCode()))
                            .build()
                    )
                    .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                    .masterUid(vsp.getCreateBy())
                    .title("Tạo HSMT/HSYC")
                    .involve(List.of(vsp.getCreateBy()))
                    .build();

            CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                    .completeCommand(completeCheckListDto)
                    .createCommand(createCheckListDto)
                    .build();

            applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));

        }

        // save part to package
        if (Objects.equals(vsp.getVspState(), VspStateEnum.APPROVED.getValue())) {
            Integer partTotal = vsp.getPartNumber();
            List<Integer> partCodes = IntStream.range(1, partTotal + 1).boxed().collect(Collectors.toList());
            List<String> strPartCodes = partCodes.stream().map(Object::toString).collect(Collectors.toList());
            // save to package
            StaticContextAccessor.getBean(BiddingPackageService.class).updatePartCode
                    (vsp.getBiddingPackageCode(), strPartCodes, vsp.getDurationOfContract(),
                            vsp.getDeliveryTerm(), vsp.getWarrantyPeriod());

            List<String> someBiddingType = List.of(
//                    BiddingTypeEnum.DIRECT_NEGOTIATE.name(),
//                    BiddingTypeEnum.DIRECT_PURCHASE.name(),
//                    BiddingTypeEnum.EXTENSION_AND_ADDITIONAL_CONTRACT.name()
            );
            if (someBiddingType.contains(vsp.getBiddingType())) {
                biddingPackageService.updateEstimateCost(vsp.getBiddingPackageCode(), "OVER_ESTIMATE_COST");
                biddingPackageService.changeState(companyId, userId, vsp.getBiddingPackageCode(), "NEGOTIATE_CONTRACTOR_SELECTION", "");
                bpPartService.changeStateByBiddingPackage(companyId, vsp.getBiddingPackageCode(), "INVITE_NEGOTIATE");
            }
        }

        VendorSelectionPlan finalVsp = vsp;
        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", VendorSelectionPlan.class.getSimpleName());
            put("refId", id);
            put("state", nextState);
            put("executedPerson", finalVsp.getCreateBy());
            put("executedAt", Instant.now());
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, companyId, 0, "AsyncChangeStateEvent", changeCmd));

        return vsp;
    }

    //@Transactional(readOnly = true)
    public List<VspPartDto> filterPartItemsByBiddingPackage(Long companyId, String biddingPackageCode) {
        Optional<VendorSelectionPlan> vendorSelectionPlanOptional = vendorSelectionPlanRepository.findActiveOne
                (companyId, biddingPackageCode, VspStateEnum.CANCELED.getValue(), Constants.ENTITY_ACTIVE);
        if (vendorSelectionPlanOptional.isEmpty()) {
            return new ArrayList<>();
        }
        VendorSelectionPlan vsp = vendorSelectionPlanOptional.get();
        return vspPartService.filterItemsByParts(companyId, vsp.getId(), null, null);
    }

    //@Transactional(readOnly = true)
    public List<VspPartQuotationDto> getItemsByBiddingPackage(Long companyId, String biddingPackageCode, String vendorCode,
                                                              String partCode, List<String> partCodes, List<String> type) {
        if (type == null || type.size() == 0) {
            type = List.of("COMMON");
        }
        List<VspPartQuotationDto> vspPartQuotationDtos = calculateQuotationItemsByPart(companyId, biddingPackageCode, List.of(vendorCode), type);

        List<VspPartQuotationDto> result = new ArrayList<>();
        if (partCodes != null && partCodes.size() > 0) {
            for (VspPartQuotationDto item : vspPartQuotationDtos) {
                for (String i : partCodes) {
                    if (item.getPartCode().equals(i)) {
                        result.add(item);
                    }
                }
            }
            return result;
        } else if (!partCode.equals("0")) {
            for (VspPartQuotationDto item : vspPartQuotationDtos) {
                if (CompareUtil.compare(item.getPartCode(), partCode)) {
                    result.add(item);
                }
            }
            return result;
        }
        return vspPartQuotationDtos;
    }

    //@Transactional(readOnly = true)
    public List<VspPartQuotationDto> getQuotationItemsForNegotiation(Long companyId, String biddingPackageCode, String reOffer, List<String> type) {
//    api lấy thông tin báo giá của nhà thầu từ biên bản đàm phán để tạo báo cáo đàm phán => lấy từ hồ sơ nhà thầu hoặc hiệu chỉnh báo giá
//    type = VENDOR_DOC
        if (type == null || type.isEmpty()) {
            type = List.of(QuotationTypeEnum.VENDOR_DOC.getValue(),
                    QuotationTypeEnum.ADJUST.getValue(),
                    QuotationTypeEnum.NEGOTIATION_PROTOCOL.getValue());
        }
        List<VendorEvaluationDto> vendorEvaluationDtos = StaticContextAccessor.getBean(EvaluationDocumentService.class)
                .getAllResultByBiddingCode(companyId, null, biddingPackageCode,
                        com.xdp.utils.constant.Constants.FINANCE_TYPE, com.xdp.utils.constant.Constants.FINANCE_EVALUATION, reOffer, "PASS", null, true);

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

    //@Transactional(readOnly = true)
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

    private VendorSelectionPlan update(Long companyId, String actor, Long id, VspCreateUpdateCommand vspCreateUpdateCommand) {
        Optional<VendorSelectionPlan> vspOptional = vendorSelectionPlanRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if (vspOptional.isEmpty()) {
            throw new BusinessException(BusinessCode.vendor_selection_plan_not_found);
        }
        VendorSelectionPlan vsp = vspOptional.get();
        List<String> validState = List.of(VspStateEnum.NEW.getValue(),
                VspStateEnum.RECALL.getValue(),
                VspStateEnum.REJECTED.getValue(),
                VspStateEnum.INIT.getValue()
        );
        if (!validState.contains(vsp.getVspState())) {
            throw new BusinessException(BusinessCode.vsp_state_invalid);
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
        vsp.setOtherContent(vspCreateUpdateCommand.getOtherContent());
        //bổ sung thêm 4 trường
        vsp.setExpectedReleaseTime(vspCreateUpdateCommand.getExpectedReleaseTime());
        vsp.setExpectedExpireTime(vspCreateUpdateCommand.getExpectedExpireTime());
        vsp.setExpectedApproveTime(vspCreateUpdateCommand.getExpectedApproveTime());
        vsp.setExpectedContractTime(vspCreateUpdateCommand.getExpectedContractTime());
        //8969
        vsp.setVendorSelectionMethod(vspCreateUpdateCommand.getVendorSelectionMethod());
        vsp.setBiddingType(vspCreateUpdateCommand.getBiddingType());
        vsp.setContractType(vspCreateUpdateCommand.getContractType());
        vsp.setEvaluateTime(vspCreateUpdateCommand.getEvaluateTime());
        vsp.setStartDate(vspCreateUpdateCommand.getStartDate());
        vsp.setEndDate(vspCreateUpdateCommand.getEndDate());

        vsp.setUpdateBy(actor);
        vsp.setModifiedDate(Instant.now());
        vsp.setVspState(vspCreateUpdateCommand.getState());

        //ticket 8969
        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCodeAndStatus(vspCreateUpdateCommand.getBiddingPackageCode(), Constants.ENTITY_ACTIVE);
        if (biddingPackageOptional.isPresent()) {
            BiddingPackage biddingPackage = biddingPackageOptional.get();
            biddingPackage.setVendorSelectionMethod(vspCreateUpdateCommand.getVendorSelectionMethod());
            biddingPackage.setBiddingType(vspCreateUpdateCommand.getBiddingType());
            biddingPackage.setContractType(vspCreateUpdateCommand.getContractType());
            biddingPackageRepository.save(biddingPackage);

            if (vspCreateUpdateCommand.getShortList() != null && !vspCreateUpdateCommand.getShortList().isEmpty()) {
                biddingPackageVendorService.bulkUpdateOrCreateByBpCode(
                        biddingPackage.getCode(), vspCreateUpdateCommand.getShortList(), actor, companyId);
            }
        }

        return vendorSelectionPlanRepository.save(vsp);
    }


    private VendorSelectionPlan create(Long companyId, String actor, VspCreateUpdateCommand vspCreateUpdateCommand) {
        boolean isExists = vendorSelectionPlanRepository.existsByCompanyIdAndBiddingPackageCodeAndVspStateAndStatus
                (companyId, vspCreateUpdateCommand.getBiddingPackageCode(), VspStateEnum.APPROVED.getValue(), Constants.ENTITY_ACTIVE);
        if (isExists) {
            throw new BusinessException("bidding_package_belong_to_vendor_selection_plan");
        }
        VendorSelectionPlan vsp = build(companyId, actor, vspCreateUpdateCommand);

        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCodeAndStatus(vspCreateUpdateCommand.getBiddingPackageCode(), Constants.ENTITY_ACTIVE);

        if (biddingPackageOptional.isPresent()) {
            BiddingPackage biddingPackage = biddingPackageOptional.get();
            // start update for ticket 8969
            biddingPackage.setVendorSelectionMethod(vspCreateUpdateCommand.getVendorSelectionMethod());
            biddingPackage.setBiddingType(vspCreateUpdateCommand.getBiddingType());
            biddingPackage.setContractType(vspCreateUpdateCommand.getContractType());
            biddingPackageRepository.save(biddingPackage);

            if (vspCreateUpdateCommand.getShortList() != null && !vspCreateUpdateCommand.getShortList().isEmpty()) {
                biddingPackageVendorService.bulkUpdateOrCreateByBpCode(
                        biddingPackage.getCode(), vspCreateUpdateCommand.getShortList(), actor, companyId);
            }
            // end update for ticket 8969
            CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_70.getValue())
                    .refType(VendorSelectionPlan.class.getSimpleName())
                    .refId(biddingPackage.getCode())
                    .state(ObjectAssignStateEnum.COMPLETED.getValue())
                    .userId(biddingPackage.getCreateBy())
                    .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                    .build();

            CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
                    .biddingPackageCode(vsp.getBiddingPackageCode())
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_80.getValue())
                    .refType(VendorSelectionPlan.class.getSimpleName())
                    .refId(vsp.getBiddingPackageCode())
                    .payload(CheckListPayloadDto.builder()
                            .type(BiddingPackage.class.getSimpleName())
                            .code(vsp.getBiddingPackageCode())
                            .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(companyId, vsp.getBiddingPackageCode()))
                            .build()
                    )
                    .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                    .masterUid(vsp.getCreateBy())
                    .title("Xác nhận Kế hoạch LCNT")
                    .involve(List.of(vsp.getCreateBy()))
                    .build();
            System.out.println("log ==>:" + CheckListTypeEnum.CHECK_LIST_TYPE_80.getValue());
            CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                    .completeCommand(completeCheckListDto)
                    .createCommand(createCheckListDto)
                    .build();

            applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));

            // create check list for buyer
            CheckListCreateCommand createCheckListDto2 = CheckListCreateCommand.builder()
                    .biddingPackageCode(biddingPackage.getCode())
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_90.getValue())
                    .refType(EvaluationForm.class.getSimpleName())
                    .refId(biddingPackage.getCode())
                    .payload(CheckListPayloadDto.builder()
                            .type(BiddingPackage.class.getSimpleName())
                            .code(biddingPackage.getCode())
                            .name(biddingPackage.getName())
                            .build()
                    )
                    .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                    .masterUid(biddingPackage.getCreateBy())
                    .title("Tạo bộ tiêu chí đánh giá")
                    .involve(List.of(biddingPackage.getCreateBy()))
                    .priority(biddingPackage.getPriority())
                    .build();
            applicationEventPublisher.publishEvent(new AsyncCreateCheckListEvent(this, companyId, 0, null, createCheckListDto2));
        }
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
                .vspState(VspStateEnum.NEW.getValue())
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
                .otherContent(command.getOtherContent())
                .expectedReleaseTime(command.getExpectedReleaseTime())
                .expectedExpireTime(command.getExpectedExpireTime())
                .expectedApproveTime(command.getExpectedApproveTime())
                .expectedContractTime(command.getExpectedContractTime())
                .startDate(command.getStartDate())
                .endDate(command.getEndDate())
                .createBy(actor)
                .evaluateTime(command.getEvaluateTime())
                .supplierAllocation(command.getSupplierAllocation())
                .build();
    }


    public List<VspPartQuotationDto> calculateQuotationItemsByPart(Long companyId, String biddingPackageCode,
                                                                   List<String> vendorCodes, List<String> type) {
        List<VspPartQuotationDto> vspPartQuotationDtos = vspPartService.filterItemsByBiddingCodeAndVendorIds
                (companyId, biddingPackageCode, vendorCodes, type);
        return vspPartService.reCalculateAmount(vspPartQuotationDtos);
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

    public void handleEOffice(Long companyId, Long id, EOStateEnum state, String reason, ReceiveEOfficeCommand documentAction) {
        VendorSelectionPlan vendorSelectionPlans = vendorSelectionPlanRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ValidationCode.not_found));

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
            nexState = VspStateEnum.REJECTED.getValue();

        } else if (state == EOStateEnum.DRAFT) {
            nexState = VspStateEnum.RECALL.getValue();

        } else {
            // policyState = null;
        }
        if (nexState != null) {
            changeState(companyId, null, vendorSelectionPlans.getId(), nexState, null, documentAction);
        }
    }

    public Object changeBuyer(Long companyId, String code, EmployeesCommand employee) {
        List<VendorSelectionPlan> vendorSelectionPlans = vendorSelectionPlanRepository.findByCompanyIdAndBiddingPackageCode(companyId, code);

        if (vendorSelectionPlans.isEmpty()) return null;

        vendorSelectionPlans.forEach(vendorSelectionPlan -> {
            vendorSelectionPlan.setCreateBy(employee.getUserId());
        });

        return vendorSelectionPlanRepository.saveAll(vendorSelectionPlans);
    }

    @Transactional
    public VendorSelectionPlanDto manualCreate(Long companyId, String uid, VspCreateUpdateDirectFromPackageCommand vspCommand) {

        VendorSelectionPlan vendorSelectionPlan;

        VspCreateUpdateCommand vspCreateUpdateCommand = MapperUtils.map(vspCommand, VspCreateUpdateCommand.class);

        if (vspCreateUpdateCommand.getId() == null) {
            vendorSelectionPlan = create(companyId, uid, vspCreateUpdateCommand);
        } else {
            // update vendor selection plan
            vendorSelectionPlan = update(companyId, uid, vspCreateUpdateCommand.getId(), vspCreateUpdateCommand);
        }

        if (vspCreateUpdateCommand.getParts() == null || vspCreateUpdateCommand.getParts().isEmpty()) {
            throw new BusinessException(ValidationCode.vendor_selection_plan_part_not_empty);
        }

        // create part of vendor selection plan
        Long id = vendorSelectionPlan.getId();
        if (vspCreateUpdateCommand.getParts() == null || vspCreateUpdateCommand.getParts().isEmpty()) {
            throw new BusinessException(ValidationCode.vsp_part_not_empty);
        }

        vspPartService.create(companyId, uid, id, vspCreateUpdateCommand.getBiddingPackageCode(), vspCreateUpdateCommand.getParts());

        return MapperUtils.map(vendorSelectionPlan, VendorSelectionPlanDto.class);
    }

    @Transactional
    public VendorSelectionPlanDto createVirtualPlanDirectFromPackage(Long companyId, String uid, String biddingPackageCode) {

        BiddingPackage biddingPackage = biddingPackageRepository.findByCompanyIdAndCode(companyId, biddingPackageCode)
                .orElseThrow(() -> new BusinessException(BusinessCode.bidding_package_not_found));

        if (!biddingPackage.getBiddingType().equals(
//                BiddingTypeEnum.DIRECT_NEGOTIATE_LESS_50.name()
                ""
        )) return null;

        List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCode(
                companyId, biddingPackageCode);

        List<VspPartCreateCommand.VspItemCreateCommand> items = biddingPackageItems.stream().map(
                item -> VspPartCreateCommand.VspItemCreateCommand.builder()
                        .id(item.getId())
                        .materialCode(item.getMaterialCode())
                        .itemNumber(item.getItemNumber())
                        .build()
        ).collect(Collectors.toList());

        VspPartCreateCommand part = VspPartCreateCommand.builder()
                .partCode("1")
                .generalNetPrice(biddingPackage.getEstimatedCost())
                .generalTaxAmount(biddingPackage.getTaxAmount())
                .generalTotalAmount(biddingPackage.getTotalAmount())
                .items(items)
                .build();

        VspCreateUpdateDirectFromPackageCommand vspCommand = VspCreateUpdateDirectFromPackageCommand.builder()
                .biddingPackageCode(biddingPackageCode)
                .biddingPackageName(biddingPackage.getName())
                .totalAmount(biddingPackage.getTotalAmount())
                .estimateCost(biddingPackage.getEstimatedCost())
                .vendorSelectionMethod(biddingPackage.getVendorSelectionMethod())
                .biddingType(biddingPackage.getBiddingType())
                .fundResource(biddingPackage.getFundResource())
                .prNumbers(biddingPackage.getPrNumbers())
                .publishTimeUnit(TimeUnitEnum.TIME_UNIT_DAY.name())
                .partNumber(1)
                .parts(List.of(part))
                .build();

        VendorSelectionPlanDto vendorSelectionPlanDto = manualCreate(companyId, uid, vspCommand);

        this.changeState(companyId, uid, vendorSelectionPlanDto.getId(), VspStateEnum.CONFIRMED.getValue(),
                null, null);
        vendorSelectionPlanDto.setState(VspStateEnum.CONFIRMED.getValue());

        biddingPackage.setState(BiddingPackageEnum.VENDOR_SELECTION_PLAN.getValue());
        biddingPackage.setUpdateBy(uid);
        biddingPackageRepository.save(biddingPackage);
//        biddingPackageService.changeState(companyId, uid, biddingPackage.getCode(), BiddingPackageEnum.VENDOR_SELECTION_PLAN.getValue(), null);

        return vendorSelectionPlanDto;
    }

    public Map<String, Object> checkApprovedStateByBpCode(Long cid, String bpCode) {
        Integer count = vendorSelectionPlanRepository.countByBothStateVspAndAvspState(cid, bpCode, VspStateEnum.APPROVED.getValue(), ENTITY_ACTIVE);
        if (count > 0) {
            return Map.of("approved", true);
        } else {
            return Map.of("approved", false);
        }
    }

    //WorkFlowProcess
    public void syncWaiting(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, ProcurementPlanStateEnum.PENDING.getValue(), req); // 2 chờ phê duyệt
    }

    public void syncReject(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, ProcurementPlanStateEnum.REJECT.getValue(), req); // từ chối
    }

    public void syncApprove(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, ProcurementPlanStateEnum.APPROVED.getValue(), req); // 3 phê duyệt
    }

    public void syncStage(Long cid, String uid, String stage, Map<String, Object> req) {
        if (req.get("rootId") == null) {
            throw new BusinessException("RootId không tồn tại");
        }
        var pr = vendorSelectionPlanRepository.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("rootId").toString())).orElse(new VendorSelectionPlan());
        if (pr.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu");
        }

        if (com.xdp.utils.constant.Constants.APPROVED.equalsIgnoreCase(stage)) {
            BiddingPackage biddingPackage = biddingPackageRepository.findByCode(pr.getBiddingPackageCode())
                    .orElseThrow(() -> new BusinessException("Bidding Package not found with code: " + pr.getBiddingPackageCode()));

            biddingPackage.setDurationOfContract(pr.getDurationOfContract());

            biddingPackageRepository.save(biddingPackage);
        }
        pr.setVspState(stage);
        vendorSelectionPlanRepository.save(pr);
    }

    public void syncCancel(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, com.xdp.utils.constant.Constants.CANCELED, req); // 3 phê duyệt
    }

    public void checkLogError(String data, String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }
}
