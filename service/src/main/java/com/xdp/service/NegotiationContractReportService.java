package com.xdp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.xdp.command.*;
import com.xdp.dto.*;
import com.xdp.ebiddinglib.utils.enums.BiddingTypeEnum;
import com.xdp.ebiddinglib.utils.enums.VendorSelectionMethodEnum;
import com.xdp.event.AsyncAdjustAmountEvent;
import com.xdp.event.AsyncChangeStateEvent;
import com.xdp.event.AsyncCompleteAndCreateCheckListEvent;
import com.xdp.event.AsyncCreateCheckListEvent;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.CommonState;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.*;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.text.ParseException;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class NegotiationContractReportService {

    private final NegotiationContractReportRepository negotiationContractReportRepository;
    private final NegotiationContractReportDetailRepository negotiationContractReportDetailRepository;
    private final NegopartContentRepository negopartContentRepository;
    private final NegopartRepository negopartRepository;
    private final NegopartItemRepository negopartItemRepository;
    private final EvaluationDocumentService evaluationDocumentService;
    private final BiddingPackageService biddingPackageService;
    private final BiddingPackageRepository biddingPackageRepository;

    private final StateService stateService;
    private final BpPartService bpPartService;
    private final VendorSelectionPlanService vendorSelectionPlanService;
    private final VspPartService vspPartService;
    private final ObjectMapper objectMapper;
    private final BiddingPackageVendorService biddingPackageVendorService;
    private final HandleSituationLetterService handleSituationLetterService;
    private final PermissionService permissionService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final WorkflowService workflowService;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;
    @Autowired
    ApplicationEventPublisher publisher;
    private final BiddingPackageVendorRepository biddingPackageVendorRepository;

    //@Transactional(readOnly = true)
    public Page<NegotiationContractReport> filter(Long companyId, String userId, String letter,
                                                  String biddingPackageCode,
                                                  List<String> state,
                                                  List<String> vendorSelectionMethod,
                                                  List<String> vendorSelectionType,
                                                  String type,
                                                  String biddingPackageType,
                                                  Pageable pageable) throws ParseException {
        Page<NegotiationContractReport> paged;

        if (StringUtils.isEmpty(letter)) {
            letter = "";
        }
        if (StringUtils.isEmpty(type)) {
            type = null;
        }
        if (StringUtils.isEmpty(biddingPackageCode)) {
            biddingPackageCode = null;
        }
        if (state == null || state.isEmpty()) {
            state = null;
        }
        if (vendorSelectionMethod == null || vendorSelectionMethod.isEmpty()) {
            vendorSelectionMethod = null;
        }
        if (vendorSelectionType == null || vendorSelectionType.isEmpty()) {
            vendorSelectionType = null;
        }

        PermissionResultDto perm = permissionService.checkPermission(companyId, userId, NegotiationContractReport.class.getSimpleName());

        if (biddingPackageType != null
                && Constants.PURCHASE_REGULAR.equalsIgnoreCase(biddingPackageType)) {
            paged = negotiationContractReportRepository.filterForPurchaseRegular(
                    companyId, letter, biddingPackageCode, state, type, vendorSelectionMethod, vendorSelectionType,
//                    perm.getFull(),
//                    perm.getAllowItems(),
//                    perm.getGroups(),
//                    perm.getFollow(),
//                    perm.getOrg(),
                    pageable);
        } else {
            paged = negotiationContractReportRepository.filter(
                    companyId, letter, biddingPackageCode, state, type, vendorSelectionMethod, vendorSelectionType,
                    perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(),
                    perm.getBiddingPackages(),
                    pageable);
        }
        return paged;
    }

//    @Transactional
//    public NegoCreateUpdateCommand createNego(Long companyId, String actorId, NegoCreateUpdateCommand commands) {
//
////        List<>
//
//        NegotiationContractReport report = NegotiationContractReport.builder()
//                .companyId(companyId)
//                .biddingCode(commands.getBiddingCode())
//                .biddingName(commands.getBiddingName())
//                .vendorSelectionType(commands.getVendorSelectionType()) //hình thức lựa chọn nhà thầu
//                .vendorSelectionMethod(commands.getVendorSelectionMethod()) // phương thức lựa chọn nhà thầu
//                .priceBidding(commands.getPriceBidding())
//                .typeContract(commands.getTypeContract())
//                .timeExecute(commands.getTimeExecute())
//                .expertTeam(null)
//                .decision(null)
//                .biddingState(NegotiationStateEnum.NEW.getValue())
//                .type(commands.getType())
//                .reportNumber(commands.getReportNumber())
//                .supplement(commands.getSupplement())
//                .build();
//        if (commands.getExpertTeam() != null) {
//            report.setExpertTeam(new Gson().toJson(commands.getExpertTeam()));
//        }
//        if (commands.getDecision() != null) {
//            report.setDecision(new Gson().toJson(commands.getDecision()));
//        }
//        if (commands.getTeamSign() != null) {
//            report.setTeamSign(new Gson().toJson(commands.getTeamSign()));
//        }
//        if (commands.getParts() != null) {
//            report.setPart(new Gson().toJson(commands.getParts()));
//        }
//
//        report.setCreateBy(actorId);
//        report.setUpdateBy(actorId);
//        report = negotiationContractReportRepository.save(report);
//        NegotiationContractReport ncr = (NegotiationContractReport) workflowService.startRequest(report, companyId, actorId, NegotiationContractReport.class.getSimpleName(), null, "eprocure_contract_negotiation_v2", report.getBiddingName(), "vi");
//
//        NegotiationContractReport negotiationContractReport = negotiationContractReportRepository.save(report);
//
//        List<NegotiationContractReportDetail> details = new ArrayList<>();
//        for (NegoDetailCreateUpdateCommand command : commands.getDetails()) {
//            NegotiationContractReportDetail detail = NegotiationContractReportDetail.builder()
//                    .biddingCode(commands.getBiddingCode())
//                    .negotiationContractReportId(negotiationContractReport.getId())
//                    .partCode(command.getPartCode())
//                    .relateContent(command.getRelateContent())
//                    .tenderNoticeContent(command.getTenderNoticeContent())
//                    .negotiationBuyer(null)
//                    .negotiationVendor(null)
//                    .contact(null)
//                    .selectionPlanId(command.getSelectionPlanId())
//                    .reportContent(null)
//                    .negotiationDecision(null)
//                    .clarifyContent(command.getClarifyContent())
//                    .clarifyContentDetail(null)
//                    .situationReport(command.getSituationReport())
//                    .requestComment(command.getRequestComment())
//                    .requestContent(command.getRequestContent())
//                    .negoRequest(null)
//                    .budgetAdjustVendor(null)
//                    .checkBudgetAdjust(command.getCheckBudgetAdjust())
//                    .budgetAdjustComment(null)
//                    .budgetAdjustContent(null)
//                    .budgetAdjustDecision(null)
//                    .estimateBudgetAdjustValue(null)
//                    .estimateBudgetAdjustUnit(null)
//                    .evaluationId(command.getEvaluationId())
//                    .vendorCode(command.getVendorCode())
//                    .handleSituation(command.getHandleSituation())
//                    .success(command.getSuccess())
//                    .negotiationDate(command.getNegotiationDate())
//                    .isUse(false)
//                    .build();
//            if (command.getBudgetAdjust() != null) {
//                detail.setBudgetAdjustComment(command.getBudgetAdjust().getBudgetAdjustComment());

    ////                detail.setCheckBudgetAdjust(command.getBudgetAdjust().getCheckBudgetAdjust());
//                detail.setBudgetAdjustContent(command.getBudgetAdjust().getBudgetAdjustContent());
//                detail.setEstimateBudgetAdjustValue(command.getBudgetAdjust().getEstimateBudgetAdjustValue());
//                detail.setEstimateBudgetAdjustUnit(command.getBudgetAdjust().getEstimateBudgetAdjustUnit());
//                if (command.getBudgetAdjust().getBudgetAdjustVendor() != null) {
//                    detail.setBudgetAdjustVendor(new Gson().toJson(command.getBudgetAdjust().getBudgetAdjustVendor()));
//                }
//                if (command.getBudgetAdjust().getBudgetAdjustDecision() != null) {
//                    detail.setBudgetAdjustDecision(new Gson().toJson(command.getBudgetAdjust().getBudgetAdjustDecision()));
//                }
//            }
//            if (command.getNegotiationBuyer() != null) {
//                detail.setNegotiationBuyer(new Gson().toJson(command.getNegotiationBuyer()));
//            }
//            if (command.getNegotiationVendor() != null) {
//                detail.setNegotiationVendor(new Gson().toJson(command.getNegotiationVendor()));
//            }
//
//            if (command.getContact() != null) {
//                detail.setContact(new Gson().toJson(command.getContact()));
//            }
//            if (command.getNegotiationDecision() != null) {
//                detail.setNegotiationDecision(new Gson().toJson(command.getNegotiationDecision()));
//            }
//            if (command.getClarifyContentDetail() != null) {
//                detail.setClarifyContentDetail(new Gson().toJson(command.getClarifyContentDetail()));
//            }
//            if (command.getNegoRequest() != null) {
//                detail.setNegoRequest(new Gson().toJson(command.getNegoRequest()));
//            }
//            if (command.getReportContent() != null) {
//                detail.setReportContent(new Gson().toJson(command.getReportContent()));
//            }
//
//            if (command.getAllVendorQuote() != null) {
//                detail.setAllVendorQuote(new Gson().toJson(command.getAllVendorQuote()));
//            }
//            if (command.getPrDecision() != null) {
//                detail.setPrDecision(new Gson().toJson(command.getPrDecision()));
//            }
//            details.add(detail);
//        }
//        negotiationContractReportDetailRepository.saveAll(details);
//        commands.setId(negotiationContractReport.getId());
//        commands.setState(NegotiationStateEnum.NEW.getValue());
//
//        return commands;
//    }
    private void validateNegotiationSuccess(String packgeCode, AtomicBoolean createWorkFlow, List<NegoPartDto> partDtos, Long cid, Long currentId) {
        // check xem hợp đồng đàm phán có thành công hay ko.... 1 gói thầu chỉ cho phép có 1 bản nghi thành  công
        if (partDtos != null && partDtos.stream()
                .anyMatch(part -> part.getAccept() != null && "SUCCESS".equals(part.getAccept()))) {
            createWorkFlow.set(true);
            negotiationContractReportRepository.findByBiddingCodeAndCompanyIdAndType(packgeCode, cid,"BBDPHD")
                    .forEach(negotiationContractReport -> {
                        if (negotiationContractReport.getPart() == null) return;
                        if (currentId != null && negotiationContractReport.getId().equals(currentId)) return;
                        if (Objects.equals(negotiationContractReport.getBiddingState(), NegotiationStateEnum.CANCELED.getValue())){
                            return;
                        }
                        List<NegoPartDto> negoPartDtos = Arrays.asList(new Gson().fromJson(negotiationContractReport.getPart(), NegoPartDto[].class));
                        if (negoPartDtos.size() > 0) {
                            if (negoPartDtos.stream().anyMatch(part -> part.getAccept() != null && "SUCCESS".equals(part.getAccept()))) {
                                throw new BusinessException("negotiation-report-success-exists");
                            }
                        }

                    });
        }
    }
    private void validateDirectPurchaseNegoReport(Long companyId, String biddingCode, String type) {
        List<NegotiationContractReport> reports =
                negotiationContractReportRepository
                        .findByBiddingCodeAndCompanyIdAndType(biddingCode, companyId, type);

        for (NegotiationContractReport report : reports) {
            String state = report.getBiddingState();
            // Nếu là CANCEL thì bỏ qua, cho tạo tiếp
            if (NegotiationStateEnum.CANCELED.getValue().equals(state)) {
                continue;
            }
            // 1. MỚI
            if (NegotiationStateEnum.NEW.getValue().equals(state)) {
                throw new BusinessException("negotiation-report-exists-new");
            }

            // 2. ĐANG PHÊ DUYỆT
            if (NegotiationStateEnum.PENDING.getValue().equals(state)) {
                throw new BusinessException("negotiation-report-exists-pending");
            }

            // 3. ĐÃ PHÊ DUYỆT + SUCCESS
            if (NegotiationStateEnum.APPROVED.getValue().equals(state)) {
                if (report.getPart() != null) {
                    List<NegoPartDto> parts = Arrays.asList(
                            new Gson().fromJson(report.getPart(), NegoPartDto[].class)
                    );

                    boolean success = parts.stream()
                            .anyMatch(p -> "SUCCESS".equalsIgnoreCase(p.getAccept()));

                    if (success) {
                        throw new BusinessException("negotiation-report-exists-approved");
                    }
                }
            }
        }
    }


    @Transactional
    public NegoReportCreateCommand createNegoReport(Long companyId, String actorId, NegoReportCreateCommand commands, String reOffer) {
        //        TODO validate condition to create
        BiddingPackageDto biddingPackage = biddingPackageService.findOne(companyId, commands.getBiddingCode());
        //thêm điều kiện kiểm tra nếu báo giá vượt giá dự toán nhưng mà do biddingType = "short_tendor" nên thêm điều kiệnn != null
        if (biddingPackage.getBiddingType() != null
                && !biddingPackage.getBiddingType().equals(BiddingTypeEnum.SHORT_TENDER.getValue().toUpperCase())
                && biddingPackage.getOverCostEstimate() != null
                && biddingPackage.getOverCostEstimate().equals("OVER_ESTIMATE_COST")) {
            Set<PartNegoDto> check = checkPartPending(companyId, actorId, commands.getBiddingCode(), reOffer);
            int count = 0;
            for (PartNegoDto dto : check) {
                for (NegoReportDetailCreateUpdateCommand cmd : commands.getDetails()) {
                    if (!dto.getPartCode().equals(cmd.getPartCode())) {
                        count++;
                    }
                }
            }
            if (count == check.size()) {
                return new NegoReportCreateCommand();
            }
        }

        AtomicBoolean createWorkFlow = new AtomicBoolean(false);
        if (BiddingTypeEnum.DIRECT_PURCHASE.name().equals(commands.getVendorSelectionType())
                || BiddingTypeEnum.JOINT_VENTURE.name().equals(commands.getVendorSelectionType())
                || BiddingTypeEnum.FRAMEWORK_AGREEMENT.name().equals(commands.getVendorSelectionType())
                || BiddingTypeEnum.PRE_BID_AGREEMENT.name().equals(commands.getVendorSelectionType())
                || BiddingTypeEnum.SIMILAR_SUPPLY_WITHIN_6_MONTHS.name().equals(commands.getVendorSelectionType())
                || BiddingTypeEnum.INVITE_THREE_SUPPLIERS.name().equals(commands.getVendorSelectionType())
                || BiddingTypeEnum.INVITE_ONE_SUPPLIER_UNDER_100M_OR_DIRECT_NEGOTIATION.name()
                .equals(commands.getVendorSelectionType())) {
            validateDirectPurchaseNegoReport(companyId, commands.getBiddingCode(), commands.getType());
        }
        validateNegotiationSuccess(commands.getBiddingCode(), createWorkFlow, commands.getParts(), companyId, null);

        Set<String> partCode = new HashSet<>();
        NegotiationContractReport report = NegotiationContractReport.builder()
                .companyId(companyId)
                .biddingCode(commands.getBiddingCode())
                .biddingName(commands.getBiddingName())
                .priceBidding(commands.getPriceBidding())
                .vendorSelectionType(commands.getVendorSelectionType()) //hình thức lựa chọn nhà thầu
                .vendorSelectionMethod(commands.getVendorSelectionMethod()) // phương thức lựa chọn nhà thầu
                .typeContract(commands.getTypeContract())
                .vendorCode(commands.getVendorCode())
                .negotiationDate(commands.getNegotiationDate())
                .biddingState(NegotiationStateEnum.NEW.getValue())
                .type(commands.getType())
                .reportNumber(commands.getReportNumber())
                .supplement(commands.getSupplement())
                .build();

        report.setCreateBy(actorId);
        report.setUpdateBy(actorId);

        if (commands.getNegotiationBuyer() != null) {
            report.setNegotiationBuyer(new Gson().toJson(commands.getNegotiationBuyer()));
        }
        if (commands.getNegotiationVendorName() != null) {
            report.setNegotiationVendorName(new Gson().toJson(commands.getNegotiationVendorName()));
        }
        if (commands.getNegotiationVendor() != null) {
            report.setNegotiationVendor(new Gson().toJson(commands.getNegotiationVendor()));
        }

        if (commands.getDecision() != null) {
            report.setDecision(new Gson().toJson(commands.getDecision()));
        }
        if (commands.getParts() != null) {
            report.setPart(new Gson().toJson(commands.getParts()));
        }

        report = negotiationContractReportRepository.save(report);
        if (createWorkFlow.get()) {
            String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                    NegotiationContractReport.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
            Map<String, Object> variables = com.xdp.utils.MapUtils.processMapperData(JsonObject.mapFrom(report).getMap());
            workflowService.startRequest(RequestContext.of(companyId, actorId), report.getId(), entityName, entityName, report.getBiddingCode(), variables);
        }


        List<NegotiationContractReportDetail> details = new ArrayList<>();
        for (NegoReportDetailCreateUpdateCommand item : commands.getDetails()) {

            NegotiationContractReportDetail detail = NegotiationContractReportDetail.builder()
                    .biddingCode(commands.getBiddingCode())
                    .negotiationContractReportId(report.getId())
                    .selectionPlanId(item.getSelectionPlanId())
                    .partCode(item.getPartCode())
                    .executedContract(item.getExecutedContract())
                    .warrantyPeriod(item.getWarrantyPeriod())
                    .accept(item.getAccept())
                    .vendorCode(item.getVendorCode())
                    .totalSale(item.getTotalSale())
                    .build();
            partCode.add(item.getPartCode());
            if (item.getReportContent() != null) {
                detail.setReportContent(new Gson().toJson(item.getReportContent()));
            }
            if (item.getTotalPrice() != null) {
                detail.setTotalPrice(new Gson().toJson(item.getTotalPrice()));
            }
            details.add(detail);
        }

        negotiationContractReportDetailRepository.saveAll(details);
        commands.setId(report.getId());
        commands.setState(NegotiationStateEnum.NEW.getValue());
        return commands;
    }

    public void changeUseCVDP(Long cid, String uid, String biddingCode, Set<String> partCodes) {
        List<NegotiationContractReport> listCVDP = negotiationContractReportRepository.findByTypeAndBiddingCodeAndBiddingStateNotInAndStatusAndTaskIsNull("CVDP", biddingCode, Set.of("CANCELED_EOFFICE", "CANCELED_USER"), Constants.ENTITY_ACTIVE);

        Set<Long> ids = new HashSet<>();
        for (NegotiationContractReport report : listCVDP) {
            ids.add(report.getId());
        }

        List<NegotiationContractReportDetail> details = negotiationContractReportDetailRepository.findByNegotiationContractReportIdInAndStatusAndIsUseAndPartCodeIn(ids, Constants.ENTITY_ACTIVE, false, partCodes);
        for (NegotiationContractReportDetail detail : details) {
            detail.setIsUse(true);
        }
        negotiationContractReportDetailRepository.saveAll(details);
    }

    @Transactional
    public NegotiationContractReportDetail updateNegoPart(Long companyId, String actorId, Long negotiationContractReportId,
                                                          NegoUpdateCommand commands) {
        List<NegotiationContractReportDetail> check =
                negotiationContractReportDetailRepository.findByNegotiationContractReportId(negotiationContractReportId);

        NegotiationContractReportDetail response = new NegotiationContractReportDetail();
        for (NegotiationContractReportDetail detail : check) {
            if (commands.getDetails().getPartCode().equals(detail.getPartCode())) {
                NegoDetailCreateUpdateCommand command = commands.getDetails();

                detail.setCompanyId(companyId);
                detail.setBiddingCode(commands.getBiddingCode());
                detail.setPartCode(command.getPartCode());
                detail.setRelateContent(command.getRelateContent());
                detail.setTenderNoticeContent(command.getTenderNoticeContent());
                detail.setSelectionPlanId(command.getSelectionPlanId());
                detail.setClarifyContent(command.getClarifyContent());
                detail.setSituationReport(command.getSituationReport());
                detail.setRequestComment(command.getRequestComment());
                detail.setRequestContent(command.getRequestContent());
                detail.setVendorCode(command.getVendorCode());
                detail.setBudgetAdjustComment(command.getBudgetAdjust() == null ? null : command.getBudgetAdjust().getBudgetAdjustComment());
                detail.setBudgetAdjustContent(command.getBudgetAdjust() == null ? null : command.getBudgetAdjust().getBudgetAdjustContent());
                detail.setEstimateBudgetAdjustValue(command.getBudgetAdjust() == null ? null : command.getBudgetAdjust().getEstimateBudgetAdjustValue());
                detail.setEstimateBudgetAdjustUnit(command.getBudgetAdjust() == null ? null : command.getBudgetAdjust().getEstimateBudgetAdjustUnit());
                detail.setHandleSituation(command.getHandleSituation());
                detail.setContent(command.getContent());
                detail.setCheckBudgetAdjust(command.getCheckBudgetAdjust());
                detail.setSuccess(command.getSuccess());
                if (command.getNegotiationBuyer() != null) {
                    detail.setNegotiationBuyer(new Gson().toJson(command.getNegotiationBuyer()));
                }
                if (command.getNegotiationVendor() != null) {
                    detail.setNegotiationVendor(new Gson().toJson(command.getNegotiationVendor()));
                }

                if (command.getNegotiationDecision() != null) {
                    detail.setNegotiationDecision(new Gson().toJson(command.getNegotiationDecision()));
                }
                if (command.getClarifyContentDetail() != null) {
                    detail.setClarifyContentDetail(new Gson().toJson(command.getClarifyContentDetail()));
                }
                if (command.getNegoRequest() != null) {
                    detail.setNegoRequest(new Gson().toJson(command.getNegoRequest()));
                }
                if (command.getContact() != null) {
                    detail.setContact(new Gson().toJson(command.getContact()));
                }

                if (command.getBudgetAdjust() != null) {
                    detail.setBudgetAdjustVendor(new Gson().toJson(command.getBudgetAdjust().getBudgetAdjustVendor()));
                }
                if (command.getBudgetAdjust() != null && (command.getBudgetAdjust().getBudgetAdjustDecision() != null)) {
                    detail.setBudgetAdjustDecision(new Gson().toJson(command.getBudgetAdjust().getBudgetAdjustDecision()));
                }

                if (command.getReportContent() != null) {
                    detail.setReportContent(new Gson().toJson(command.getReportContent()));
                }
                if (command.getAllVendorQuote() != null) {
                    detail.setAllVendorQuote(new Gson().toJson(command.getAllVendorQuote()));
                }
                if (command.getPrDecision() != null) {
                    detail.setPrDecision(new Gson().toJson(command.getPrDecision()));
                }
                response = detail;
                negotiationContractReportDetailRepository.save(detail);
            }

        }

        return response;
    }

    @Transactional
    public List<NegoUpdateCommand> updateAllPart(Long companyId, String actorId, Long id,
                                                 List<NegoUpdateCommand> commands) {
        Optional<NegotiationContractReport> negotiationContractReport = negotiationContractReportRepository.findById(id);
        if (negotiationContractReport.isEmpty()) {
            return new ArrayList<>();
        }
        List<NegotiationContractReportDetail> check =
                negotiationContractReportDetailRepository.findByNegotiationContractReportId(id);

        negotiationContractReportDetailRepository.deleteAll(check);

        List<NegotiationContractReportDetail> details = new ArrayList<>();
        for (NegoUpdateCommand update : commands) {
            NegoDetailCreateUpdateCommand command = update.getDetails();
            NegotiationContractReportDetail detail = NegotiationContractReportDetail.builder()
                    .biddingCode(negotiationContractReport.get().getBiddingCode())
                    .negotiationContractReportId(id)
                    .partCode(command.getPartCode())
                    .relateContent(command.getRelateContent())
                    .tenderNoticeContent(command.getTenderNoticeContent())
                    .negotiationBuyer(null)
                    .negotiationVendor(null)
                    .negotiationDate(command.getNegotiationDate())
                    .contact(null)
                    .selectionPlanId(command.getSelectionPlanId())
                    .reportContent(null)
                    .negotiationDecision(null)
                    .clarifyContent(command.getClarifyContent())
                    .clarifyContentDetail(null)
                    .situationReport(command.getSituationReport())
                    .requestComment(command.getRequestComment())
                    .requestContent(command.getRequestContent())
                    .negoRequest(null)
                    .budgetAdjustVendor(null)
                    .checkBudgetAdjust(null)
                    .budgetAdjustComment(null)
                    .budgetAdjustContent(null)
                    .budgetAdjustDecision(null)
                    .estimateBudgetAdjustValue(null)
                    .estimateBudgetAdjustUnit(null)
                    .evaluationId(command.getEvaluationId())
                    .vendorCode(command.getVendorCode())
                    .handleSituation(command.getHandleSituation())
                    .success(command.getSuccess())
                    .isUse(false)
                    .build();
            if (command.getBudgetAdjust() != null) {
                detail.setBudgetAdjustComment(command.getBudgetAdjust().getBudgetAdjustComment());
                detail.setCheckBudgetAdjust(command.getBudgetAdjust().getCheckBudgetAdjust());
                detail.setBudgetAdjustContent(command.getBudgetAdjust().getBudgetAdjustContent());
                detail.setEstimateBudgetAdjustValue(command.getBudgetAdjust().getEstimateBudgetAdjustValue());
                detail.setEstimateBudgetAdjustUnit(command.getBudgetAdjust().getEstimateBudgetAdjustUnit());
                if (command.getBudgetAdjust().getBudgetAdjustVendor() != null) {
                    detail.setBudgetAdjustVendor(new Gson().toJson(command.getBudgetAdjust().getBudgetAdjustVendor()));
                }
                if (command.getBudgetAdjust().getBudgetAdjustDecision() != null) {
                    detail.setBudgetAdjustDecision(new Gson().toJson(command.getBudgetAdjust().getBudgetAdjustDecision()));
                }
            }
            if (command.getNegotiationBuyer() != null) {
                detail.setNegotiationBuyer(new Gson().toJson(command.getNegotiationBuyer()));
            }
            if (command.getNegotiationVendor() != null) {
                detail.setNegotiationVendor(new Gson().toJson(command.getNegotiationVendor()));
            }

            if (command.getContact() != null) {
                detail.setContact(new Gson().toJson(command.getContact()));
            }
            if (command.getNegotiationDecision() != null) {
                detail.setNegotiationDecision(new Gson().toJson(command.getNegotiationDecision()));
            }
            if (command.getClarifyContentDetail() != null) {
                detail.setClarifyContentDetail(new Gson().toJson(command.getClarifyContentDetail()));
            }
            if (command.getNegoRequest() != null) {
                detail.setNegoRequest(new Gson().toJson(command.getNegoRequest()));
            }
            if (command.getReportContent() != null) {
                detail.setReportContent(new Gson().toJson(command.getReportContent()));
            }
            details.add(detail);

        }
        negotiationContractReportDetailRepository.saveAll(details);
        return commands;
    }


    @Transactional
    public NegotiationContractReportDetail updateNegoReportPart(Long companyId, String actorId, Long id,
                                                                NegoReportDetailFormUpdateCommand commands) {
        Optional<NegotiationContractReport> report = negotiationContractReportRepository.findById(id);
        if (report.isEmpty()) {
            return new NegotiationContractReportDetail();
        }
        List<NegotiationContractReportDetail> check =
                negotiationContractReportDetailRepository.findByNegotiationContractReportId(id);

        negotiationContractReportDetailRepository.deleteAll(check);

        NegotiationContractReportDetail response = new NegotiationContractReportDetail();
        for (NegoReportDetailCreateUpdateCommand command : commands.getDetails()) {
            NegotiationContractReportDetail detail = new NegotiationContractReportDetail();

            detail.setNegotiationContractReportId(report.get().getId());
            detail.setCompanyId(companyId);
            detail.setVendorCode(command.getVendorCode());
            detail.setPartCode(command.getPartCode());
            detail.setAccept(command.getAccept());
            detail.setNegotiationDate(command.getNegotiationDate());
            detail.setSelectionPlanId(command.getSelectionPlanId());
            detail.setWarrantyPeriod(command.getWarrantyPeriod());
            detail.setExecutedContract(command.getExecutedContract());
            detail.setTotalSale(command.getTotalSale());

            if (command.getTotalPrice() != null) {
                detail.setTotalPrice(new Gson().toJson(command.getTotalPrice()));
            }
            if (command.getReportContent() != null) {
                detail.setReportContent(new Gson().toJson(command.getReportContent()));
            }
            response = detail;
            negotiationContractReportDetailRepository.save(detail);
        }
        return response;
    }

    @Transactional
    public NegotiationContractReport updateNego(Long companyId, String actorId, Long id,
                                                NegoCreateUpdateCommand command) {
        Optional<NegotiationContractReport> check = negotiationContractReportRepository.findById(id);
        if (check.isEmpty()) {
            throw new BusinessException(ValidationCode.not_found);
        }

        validateNegotiationSuccess(check.get().getBiddingCode(), new AtomicBoolean(false), command.getParts(), companyId, id);

        NegotiationContractReport negotiationContractReport = check.get();
        negotiationContractReport.setNegotiationDate(command.getNegotiationDate());
        negotiationContractReport.setReportNumber(command.getReportNumber());
        negotiationContractReport.setSupplement(command.getSupplement());
        if (command.getExpertTeam() != null) {
            negotiationContractReport.setExpertTeam(new Gson().toJson(command.getExpertTeam()));
        }
        if (command.getDecision() != null) {
            negotiationContractReport.setDecision(new Gson().toJson(command.getDecision()));
        }
        if (command.getNegotiationBuyer() != null) {
            negotiationContractReport.setNegotiationBuyer(new Gson().toJson(command.getNegotiationBuyer()));
        }
        if (command.getNegotiationVendor() != null) {
            negotiationContractReport.setNegotiationVendor(new Gson().toJson(command.getNegotiationVendor()));
        }
        if (command.getParts() != null) {
            negotiationContractReport.setPart(new Gson().toJson(command.getParts()));
        }
        return negotiationContractReportRepository.save(negotiationContractReport);
    }

    //@Transactional(readOnly = true)
    public NegotiationContractReportDto findOneNego(Long companyId, String actorId, Long id) {
        Optional<NegotiationContractReport> check =
                negotiationContractReportRepository.findById(id);

        if (check.isEmpty()) {
            throw new BusinessException("appraisal_report_not_found");
        }

        NegotiationContractReport negotiationContractReport = check.get();
        NegotiationContractReportDto response = MapperUtils.map(negotiationContractReport, NegotiationContractReportDto.class);
        List<NegotiationContractReportDetail> list =
                negotiationContractReportDetailRepository.findByNegotiationContractReportId(id);
        List<NegotiationContractReportDetailDto> detailDtos = MapperUtils.map(list, NegotiationContractReportDetailDto.class);
        List<BudgetAdjustDto> detailAdjustDtos = MapperUtils.map(list, BudgetAdjustDto.class);
        for (NegotiationContractReportDetailDto i : detailDtos) {
            for (BudgetAdjustDto j : detailAdjustDtos) {
                if (i.getPartCode().equals(j.getPartCode())) {
                    i.setBudgetAdjust(j);
                }
            }
        }
        response.setDetails(detailDtos);
        response.buildConfigWorkflow();
        return response;
    }

    //@Transactional(readOnly = true)
    public NegotiationReportDto findOneNegoReport(Long companyId, String actorId, Long id) {
        Optional<NegotiationContractReport> check =
                negotiationContractReportRepository.findById(id);

        if (check.isEmpty()) {
            throw new BusinessException(BusinessCode.not_found);
        }

        NegotiationContractReport negotiationContractReport = check.get();
        NegotiationReportDto response = MapperUtils.map(negotiationContractReport, NegotiationReportDto.class);
        response.setNegotiationDate(negotiationContractReport.getNegotiationDate());
        List<NegotiationContractReportDetail> list =
                negotiationContractReportDetailRepository.findByNegotiationContractReportIdAndStatus(id, Constants.ENTITY_ACTIVE);
        List<NegotiationReportDetailDto> detailDtos = MapperUtils.map(list, NegotiationReportDetailDto.class);
        response.setDetails(detailDtos);

        return response;
    }

    //@Transactional(readOnly = true)
    public List<NegotiationContractReportResponseDto> getDetailOneNego(Long companyId, String actorId, String biddingCode) {
        List<NegotiationContractReport> check =
                negotiationContractReportRepository.findByTypeAndBiddingCodeAndStatus("BBDPHD", biddingCode, Constants.ENTITY_ACTIVE);

        if (check.isEmpty()) {
            throw new BusinessException("appraisal_report_not_found");
        }
        List<Long> ids = new ArrayList<>();
        for (NegotiationContractReport item : check) {
            ids.add(item.getId());
        }

        List<NegotiationContractReportDetail> list =
                negotiationContractReportDetailRepository.findByNegotiationContractReportIdInAndStatus(ids, Constants.ENTITY_ACTIVE);
        List<NegotiationContractReportResponseDto> response = MapperUtils.map(check, NegotiationContractReportResponseDto.class);
        for (NegotiationContractReportResponseDto item : response) {
            for (NegotiationContractReportDetail detail : list) {
                if (item.getId().equals(detail.getNegotiationContractReportId())) {
                    NegotiationContractReportDetailDto detailDtos = MapperUtils.map(detail, NegotiationContractReportDetailDto.class);
                    item.setDetails(detailDtos);
                }
            }
        }


        return response;
    }

    //Lấy thông tin cua phần để lấy part dựa vào xem bị vượt hay k vượt dự toán
    //@Transactional(readOnly = true)
    public Set<String> getAllPartForBCKQDP(Long cid, String uid, String biddingCode) {
        Set<String> parts = new HashSet<>();

        BiddingPackageDto biddingPackageDto = biddingPackageService.findOne(cid, biddingCode);
        if (biddingPackageDto.getOverCostEstimate() == null) {
            return new HashSet<>();
        } else if (biddingPackageDto.getOverCostEstimate().equals("OVER_ESTIMATE_COST")
                || biddingPackageDto.getState().equals("HANDLE_SITUATION")
        ) {
            List<BiddingPackagePart> listPart = bpPartService.findByCompanyIdAndBiddingPackageCodeAndStateIn(cid, uid, biddingCode);

            for (BiddingPackagePart part : listPart) {
                parts.add(part.getPartCode());
            }
        } else if (biddingPackageDto.getOverCostEstimate().equals("UNDER_ESTIMATE_COST")) {
            parts.addAll(biddingPackageDto.getCurrentPartCodes());
        }

        return parts;
    }

    //Lấy thông tin cho biên bản đàm phán: dựa vào có vượt dự toán hay k để check
    // nếu k vượt dự toán thì lấy từ đánh giá tài chính
    // nếu XLTH lần 1: Tạo XLTH là mời đàm phán, công văn sẽ lấy các phần có tragnj thái phần là Mời đàm phán
    // nếu XLTH chào lại giá ->  đánh giá lại tài chính (k cần check vượt dự toán) -> tạo luôn công văn (Thông tin công văn thì lại láy từ đánh giá tài chính)
    //@Transactional(readOnly = true)
    public List<NegotiationDateDto> getNewestNegoDate(Long cid, String uid, String biddingCode, String vendorCode, String reportId, String reOffer) {
        List<NegotiationDateDto> result = new ArrayList<>();
        BiddingPackageDto biddingPackageDto = biddingPackageService.findOne(cid, biddingCode);
//        if (biddingPackageDto.getType() != null
//                && Constants.PURCHASE_REGULAR.equalsIgnoreCase(biddingPackageDto.getType())
//                || biddingPackageDto.getBiddingType().equals(BiddingTypeEnum.SHORT_TENDER.getValue().toUpperCase())) {
//            return result;
//        }
        //xử lý trường hợp case mới là short tendor, trả về cho vui chứ chả biết phải làm sao chỗ này vì BA cũng chả biết o.0
        if (biddingPackageDto.getOverCostEstimate() == null && biddingPackageDto.getBiddingType() != null && biddingPackageDto.getBiddingType().equals(BiddingTypeEnum.SHORT_TENDER.getValue().toUpperCase())) {
            List<VspPartQuotationDto> check = vspPartService.filterItemsByBiddingCode(cid, uid, biddingCode, vendorCode, reOffer, "NEGOTIATION_PROTOCOL", null);

            if (check.isEmpty()) {
                throw new BusinessException("appraisal_report_not_found");
            }

            //lấy thông tin biên bản khác đã được tạo với trạng thái khác hủy
            List<NegotiationContractReport> checkReport =
                    negotiationContractReportRepository.findByTypeAndBiddingCodeAndBiddingStateNotInAndStatusAndTaskIsNullOrderByCreateDateDesc("BBDPHD", biddingCode, Set.of("CANCELED_EOFFICE", "CANCELED_VENDOR", NegotiationStateEnum.CANCELED_USER.getValue(), "APPROVED"), Constants.ENTITY_ACTIVE);

            //lấy thông tin biên bản khác đã được tạo với trạng thái đã phê duyệt nhưng thành công
            List<NegotiationContractReport> checkReportPass =
                    negotiationContractReportRepository.findByTypeAndBiddingCodeAndBiddingStateNotInAndStatusAndTaskIsNullOrderByCreateDateDesc("BBDPHD", biddingCode, Set.of("CANCELED_EOFFICE", "CANCELED_VENDOR", NegotiationStateEnum.CANCELED_USER.getValue()), Constants.ENTITY_ACTIVE);

            if (check.isEmpty()) {
                throw new BusinessException("appraisal_report_not_found");
            }
            Set<Long> idsReportPass = new HashSet<>();
            for (NegotiationContractReport report : checkReportPass) {
                if (reportId != null && Objects.equals(report.getId(), reportId)) {
                    continue;
                }
                idsReportPass.add(report.getId());
            }
            Set<Long> idsReport = new HashSet<>();
            for (NegotiationContractReport report : checkReport) {
                if (reportId != null && Objects.equals(report.getId(), reportId)) {
                    continue;
                }
                idsReport.add(report.getId());
            }

            List<NegotiationContractReportDetail> listReportDetail = negotiationContractReportDetailRepository.findByNegotiationContractReportIdInAndStatus(idsReport, Constants.ENTITY_ACTIVE);
            List<NegotiationContractReportDetail> listReportDetailPass = negotiationContractReportDetailRepository.findByNegotiationContractReportIdInAndStatusAndAccept(idsReportPass, Constants.ENTITY_ACTIVE, "SUCCESS");

            // check xem các part nào đang ở biên bản khác
            Set<String> partCreating = new HashSet<>();
            for (NegotiationContractReportDetail detail : listReportDetail) {
                partCreating.add(detail.getPartCode());
            }

            for (NegotiationContractReportDetail detail : listReportDetailPass) {
                partCreating.add(detail.getPartCode());
            }

            for (VspPartQuotationDto detail : check) {
                if (partCreating.contains(detail.getPartCode())) {
                    continue;
                }
                NegotiationDateDto dto = new NegotiationDateDto();

                dto.setPartCode(detail.getPartCode());

                result.add(dto);
            }
        } else if ((biddingPackageDto.getOverCostEstimate() != null && biddingPackageDto.getOverCostEstimate().equals("OVER_ESTIMATE_COST"))
                || biddingPackageDto.getState().equals("HANDLE_SITUATION")
        ) {

            List<NegotiationContractReport> check =
                    negotiationContractReportRepository.findByTypeAndBiddingCodeAndBiddingStateInAndStatusAndTaskIsNullOrderByCreateDateDesc("CVDP", biddingCode, Set.of("APPROVED", "CONFIRM"), Constants.ENTITY_ACTIVE);

            if (check.isEmpty()) {
                throw new BusinessException("appraisal_report_not_found");
            }
            Set<Long> ids = new HashSet<>();
            for (NegotiationContractReport report : check) {
                ids.add(report.getId());
            }

            //lấy thông tin biên bản khác đã được tạo với trạng thái khác hủy
            List<NegotiationContractReport> checkReport =
                    negotiationContractReportRepository.findByTypeAndBiddingCodeAndBiddingStateNotInAndStatusAndTaskIsNullOrderByCreateDateDesc("BBDPHD", biddingCode, Set.of("CANCELED_EOFFICE", "CANCELED_VENDOR", "APPROVED", "CONFIRM"), Constants.ENTITY_ACTIVE);

            if (check.isEmpty()) {
                throw new BusinessException("appraisal_report_not_found");
            }
            Set<Long> idsReport = new HashSet<>();
            for (NegotiationContractReport report : checkReport) {
                if (reportId != null && Objects.equals(report.getId(), reportId)) {
                    continue;
                }
                idsReport.add(report.getId());
            }

            //lấy thông tin biên bản khác đã được tạo với trạng thái đã phê duyệt nhưng thành công
            List<NegotiationContractReport> checkReportPass =
                    negotiationContractReportRepository.findByTypeAndBiddingCodeAndBiddingStateInAndStatusAndTaskIsNullOrderByCreateDateDesc("BBDPHD", biddingCode, Set.of("APPROVED", "CONFIRM"), Constants.ENTITY_ACTIVE);

            if (check.isEmpty()) {
                throw new BusinessException("appraisal_report_not_found");
            }
            Set<Long> idsReportPass = new HashSet<>();
            for (NegotiationContractReport report : checkReportPass) {
                if (reportId != null && Objects.equals(report.getId(), reportId)) {
                    continue;
                }
                idsReportPass.add(report.getId());
            }

            List<NegotiationContractReportDetail> list = negotiationContractReportDetailRepository.findByNegotiationContractReportIdInAndStatusAndIsUse(ids, Constants.ENTITY_ACTIVE, false);
            List<NegotiationContractReportDetail> listReportDetail = negotiationContractReportDetailRepository.findByNegotiationContractReportIdInAndStatus(idsReport, Constants.ENTITY_ACTIVE);
            List<NegotiationContractReportDetail> listReportDetailPass = negotiationContractReportDetailRepository.findByNegotiationContractReportIdInAndStatusAndAccept(idsReportPass, Constants.ENTITY_ACTIVE, "SUCCESS");

            // check xem các part nào đang ở biên bản khác
            Set<String> partCreating = new HashSet<>();
            for (NegotiationContractReportDetail detail : listReportDetail) {
                partCreating.add(detail.getPartCode());
            }

            for (NegotiationContractReportDetail detail : listReportDetailPass) {
                partCreating.add(detail.getPartCode());
            }

            for (NegotiationContractReportDetail detail : list) {
                if (partCreating.contains(detail.getPartCode())) {
                    continue;
                }
                NegotiationDateDto dto = new NegotiationDateDto();
                if (CompareUtil.compare(detail.getVendorCode(), vendorCode)) {
                    dto.setPartCode(detail.getPartCode());
                    result.add(dto);
                }
            }
        } else if ((biddingPackageDto.getOverCostEstimate() != null && biddingPackageDto.getOverCostEstimate().equals("UNDER_ESTIMATE_COST"))) {
            List<VspPartQuotationDto> check = vspPartService.filterItemsByBiddingCode(cid, uid, biddingCode, vendorCode, reOffer, "NEGOTIATION_PROTOCOL", null);

            if (check.isEmpty()) {
                throw new BusinessException("appraisal_report_not_found");
            }

            //lấy thông tin biên bản khác đã được tạo với trạng thái khác hủy
            List<NegotiationContractReport> checkReport =
                    negotiationContractReportRepository.findByTypeAndBiddingCodeAndBiddingStateNotInAndStatusAndTaskIsNullOrderByCreateDateDesc("BBDPHD", biddingCode, Set.of("CANCELED_EOFFICE", "CANCELED_VENDOR", NegotiationStateEnum.CANCELED_USER.getValue(), "APPROVED"), Constants.ENTITY_ACTIVE);

            //lấy thông tin biên bản khác đã được tạo với trạng thái đã phê duyệt nhưng thành công
            List<NegotiationContractReport> checkReportPass =
                    negotiationContractReportRepository.findByTypeAndBiddingCodeAndBiddingStateNotInAndStatusAndTaskIsNullOrderByCreateDateDesc("BBDPHD", biddingCode, Set.of("CANCELED_EOFFICE", "CANCELED_VENDOR", NegotiationStateEnum.CANCELED_USER.getValue()), Constants.ENTITY_ACTIVE);

            if (check.isEmpty()) {
                throw new BusinessException("appraisal_report_not_found");
            }
            Set<Long> idsReportPass = new HashSet<>();
            for (NegotiationContractReport report : checkReportPass) {
                if (reportId != null && Objects.equals(report.getId(), reportId)) {
                    continue;
                }
                idsReportPass.add(report.getId());
            }
            Set<Long> idsReport = new HashSet<>();
            for (NegotiationContractReport report : checkReport) {
                if (reportId != null && Objects.equals(report.getId(), reportId)) {
                    continue;
                }
                idsReport.add(report.getId());
            }

            List<NegotiationContractReportDetail> listReportDetail = negotiationContractReportDetailRepository.findByNegotiationContractReportIdInAndStatus(idsReport, Constants.ENTITY_ACTIVE);
            List<NegotiationContractReportDetail> listReportDetailPass = negotiationContractReportDetailRepository.findByNegotiationContractReportIdInAndStatusAndAccept(idsReportPass, Constants.ENTITY_ACTIVE, "SUCCESS");

            // check xem các part nào đang ở biên bản khác
            Set<String> partCreating = new HashSet<>();
            for (NegotiationContractReportDetail detail : listReportDetail) {
                partCreating.add(detail.getPartCode());
            }

            for (NegotiationContractReportDetail detail : listReportDetailPass) {
                partCreating.add(detail.getPartCode());
            }

            for (VspPartQuotationDto detail : check) {
                if (partCreating.contains(detail.getPartCode())) {
                    continue;
                }
                NegotiationDateDto dto = new NegotiationDateDto();

                dto.setPartCode(detail.getPartCode());

                result.add(dto);
            }
        } else return new ArrayList<>();
        return result;
    }

    @Transactional
    public NegotiationContractReport changeState(Long cid, String uid, Long id, String state) {

        Optional<NegotiationContractReport> check = negotiationContractReportRepository.findByIdAndBiddingStateInAndStatus(id,
                Set.of(NegotiationStateEnum.NEW.getValue(),
                        NegotiationStateEnum.PENDING.getValue(),
                        NegotiationStateEnum.APPROVED.getValue(),
                        NegotiationStateEnum.CONFIRM.getValue(),
                        NegotiationStateEnum.REJECT.getValue(),
                        NegotiationStateEnum.RETRIEVE.getValue(),
                        NegotiationStateEnum.ADJUST.getValue(),
                        NegotiationStateEnum.PENDING_VENDOR.getValue(),
                        NegotiationStateEnum.REJECT_VENDOR.getValue(),
                        NegotiationStateEnum.APPROVED_VENDOR.getValue()
                ), Constants.ENTITY_ACTIVE);
        if (check.isEmpty()) {
            throw new BusinessException(BusinessCode.negotiation_cannot_change_state);
        }
        NegotiationContractReport negotiationContractReport = check.get();

        NegotiationContractReportDto dto = findOneNego(cid, uid, negotiationContractReport.getId());

        Set<String> partCodes = new HashSet<>();

        for (NegotiationContractReportDetailDto item : dto.getDetails()) {
            partCodes.add(item.getPartCode());
        }

        Set<Long> ids = new HashSet<>();
        for (NegotiationContractReportDetailDto detailDto : dto.getDetails()) {
            ids.add(detailDto.getEvaluationId());
        }
        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCodeAndStatus(negotiationContractReport.getBiddingCode(), Constants.ENTITY_ACTIVE);

        boolean states = stateService.checkNextState(Constants.NEGOTIATION, Constants.NEGOTIATION, state, negotiationContractReport.getState());
        if (states) {
            if (state.equals("PENDING") || state.equals(NegotiationStateEnum.CONFIRM.getValue())) {
                if (negotiationContractReport.getType().equals("BBDPHD")) {
                    changeUseCVDP(cid, uid, negotiationContractReport.getBiddingCode(), partCodes);
                    if (state.equals(NegotiationStateEnum.CONFIRM.getValue()) && biddingPackageOptional.get().getOverCostEstimate().contains("UNDER")) {

                        // Check list
                        CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                                .type(CheckListTypeEnum.CHECK_LIST_TYPE_340.getValue())
                                .refType(NegotiationContractReport.class.getSimpleName())
                                .refId(negotiationContractReport.getBiddingCode())
                                .state(ObjectAssignStateEnum.COMPLETED.getValue())
                                .userId(negotiationContractReport.getCreateBy())
                                .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                                .build();
                        CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();

                        createCheckListDto = CheckListCreateCommand.builder()
                                .biddingPackageCode(negotiationContractReport.getBiddingCode())
                                .type(CheckListTypeEnum.CHECK_LIST_TYPE_350.getValue())
                                .refType(SingleContract.class.getSimpleName())
                                .refId(negotiationContractReport.getBiddingCode())
                                .payload(CheckListPayloadDto.builder()
                                        .type(BiddingPackage.class.getSimpleName())
                                        .code(negotiationContractReport.getBiddingCode())
                                        .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(cid, negotiationContractReport.getBiddingCode()))
                                        .build()
                                )
                                .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                                .masterUid(negotiationContractReport.getCreateBy())
                                .title("Tạo hợp đồng")
                                .involve(List.of(negotiationContractReport.getCreateBy()))
                                .build();


                        CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                                .completeCommand(completeCheckListDto)
                                .createCommand(createCheckListDto)
                                .build();

                        applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, cid, 0, null, checkListCompleteAndCreateCommand));
                        CheckListCreateCommand createCheckListDto1;
                        if (List.of(VendorSelectionMethodEnum.VSM_ONE_PHASE_ONE_BRIEFCASE.name()
//                                VendorSelectionMethodEnum.VSM_TWO_PHASE_ONE_BRIEFCASE.name()
                        ).contains(biddingPackageOptional.get().getVendorSelectionMethod())) {
                            createCheckListDto1 = CheckListCreateCommand.builder()
                                    .biddingPackageCode(negotiationContractReport.getBiddingCode())
                                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_360.getValue())
                                    .refType(BiddingReport.class.getSimpleName())
                                    .refId(negotiationContractReport.getBiddingCode())
                                    .payload(CheckListPayloadDto.builder()
                                            .type(BiddingPackage.class.getSimpleName())
                                            .code(negotiationContractReport.getBiddingCode())
                                            .build()
                                    )
                                    .requireDone(Constants.REQUIRE_ALL)
                                    .masterUid(negotiationContractReport.getCreateBy())
                                    .title("1 túi: Tạo Báo cáo đánh giá HSDT/ HSĐX")
                                    .involve(List.of(negotiationContractReport.getCreateBy()))
                                    .build();
                        } else {
                            createCheckListDto1 = CheckListCreateCommand.builder()
                                    .biddingPackageCode(negotiationContractReport.getBiddingCode())
                                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_370.getValue())
                                    .refType(BiddingReport.class.getSimpleName())
                                    .refId(negotiationContractReport.getBiddingCode())
                                    .payload(CheckListPayloadDto.builder()
                                            .type(BiddingPackage.class.getSimpleName())
                                            .code(negotiationContractReport.getBiddingCode())
                                            .build()
                                    )
                                    .requireDone(Constants.REQUIRE_ALL)
                                    .masterUid(negotiationContractReport.getCreateBy())
                                    .title("2 túi: Tạo Báo cáo ĐG HSĐXTC")
                                    .involve(List.of(negotiationContractReport.getCreateBy()))
                                    .build();
                        }

                        applicationEventPublisher.publishEvent(new AsyncCreateCheckListEvent(this, cid, 0, null, createCheckListDto1));

                        CheckListCreateCommand createCheckListDto2 = CheckListCreateCommand.builder()
                                .biddingPackageCode(negotiationContractReport.getBiddingCode())
                                .type(CheckListTypeEnum.CHECK_LIST_TYPE_370.getValue())
                                .refType(BiddingReport.class.getSimpleName())
                                .refId(negotiationContractReport.getBiddingCode())
                                .payload(CheckListPayloadDto.builder()
                                        .type(BiddingPackage.class.getSimpleName())
                                        .code(negotiationContractReport.getBiddingCode())
                                        .build()
                                )
                                .requireDone(Constants.REQUIRE_ALL)
                                .masterUid(negotiationContractReport.getCreateBy())
                                .title("Xử lý tình huống")
                                .involve(List.of(negotiationContractReport.getCreateBy()))
                                .build();
                        applicationEventPublisher.publishEvent(new AsyncCreateCheckListEvent(this, cid, 0, null, createCheckListDto2));
                    } else if (state.equals(NegotiationStateEnum.CONFIRM.getValue()) && biddingPackageOptional.get().getOverCostEstimate().contains("OVER")) {
                        CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                                .type(CheckListTypeEnum.CHECK_LIST_TYPE_480.getValue())
                                .refType(NegotiationContractReport.class.getSimpleName())
                                .refId(negotiationContractReport.getBiddingCode())
                                .state(ObjectAssignStateEnum.COMPLETED.getValue())
                                .userId(negotiationContractReport.getCreateBy())
                                .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                                .build();
                        CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();

                        createCheckListDto = CheckListCreateCommand.builder()
                                .biddingPackageCode(negotiationContractReport.getBiddingCode())
                                .type(CheckListTypeEnum.CHECK_LIST_TYPE_490.getValue())
                                .refType(SingleContract.class.getSimpleName())
                                .refId(negotiationContractReport.getBiddingCode())
                                .payload(CheckListPayloadDto.builder()
                                        .type(BiddingPackage.class.getSimpleName())
                                        .code(negotiationContractReport.getBiddingCode())
                                        .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(cid, negotiationContractReport.getBiddingCode()))
                                        .build()
                                )
                                .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                                .masterUid(negotiationContractReport.getCreateBy())
                                .title("Tạo hợp đồng(Vuot)")
                                .involve(List.of(negotiationContractReport.getCreateBy()))
                                .build();


                        CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                                .completeCommand(completeCheckListDto)
                                .createCommand(createCheckListDto)
                                .build();

                        applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, cid, 0, null, checkListCompleteAndCreateCommand));
                        CheckListCreateCommand createCheckListDto1;
                        createCheckListDto1 = CheckListCreateCommand.builder()
                                .biddingPackageCode(negotiationContractReport.getBiddingCode())
                                .type(CheckListTypeEnum.CHECK_LIST_TYPE_500.getValue())
                                .refType(BiddingReport.class.getSimpleName())
                                .refId(negotiationContractReport.getBiddingCode())
                                .payload(CheckListPayloadDto.builder()
                                        .type(BiddingPackage.class.getSimpleName())
                                        .code(negotiationContractReport.getBiddingCode())
                                        .build()
                                )
                                .requireDone(Constants.REQUIRE_ALL)
                                .masterUid(negotiationContractReport.getCreateBy())
                                .title("1 túi: Tạo Báo cáo đánh giá HSDT/ HSĐX")
                                .involve(List.of(negotiationContractReport.getCreateBy()))
                                .build();

                        applicationEventPublisher.publishEvent(new AsyncCreateCheckListEvent(this, cid, 0, null, createCheckListDto1));

                        CheckListCreateCommand createCheckListDto2 = CheckListCreateCommand.builder()
                                .biddingPackageCode(negotiationContractReport.getBiddingCode())
                                .type(CheckListTypeEnum.CHECK_LIST_TYPE_510.getValue())
                                .refType(BiddingPackageApproval.class.getSimpleName())
                                .refId(negotiationContractReport.getBiddingCode())
                                .payload(CheckListPayloadDto.builder()
                                        .type(BiddingPackage.class.getSimpleName())
                                        .code(negotiationContractReport.getBiddingCode())
                                        .build()
                                )
                                .requireDone(Constants.REQUIRE_ALL)
                                .masterUid(negotiationContractReport.getCreateBy())
                                .title("Xử lý tình huống")
                                .involve(List.of(negotiationContractReport.getCreateBy()))
                                .build();
                        applicationEventPublisher.publishEvent(new AsyncCreateCheckListEvent(this, cid, 0, null, createCheckListDto2));
                    }
                }
            }

            if (state.equals("APPROVED") || state.equals(NegotiationStateEnum.CONFIRM.getValue())) {
                if (List.of("CVDP", "BCKQDP").contains(negotiationContractReport.getType())) {
                    evaluationDocumentService.sendNegotiation(cid, uid, new ArrayList<>(ids));

                    if (negotiationContractReport.getType().equals("BCKQDP")) {
                        // kiểm tra xem có vượt dự toán ko, nếu vượt thì đồng bộ dữ liệu dự toán cho bidding-item, và part
                        HashMap<String, Object> data = new HashMap<>() {{
                            put("cid", cid);
                            put("vendorCode", negotiationContractReport.getVendorCode());
                            put("partCodes", partCodes);
                            put("biddingPackageCode", negotiationContractReport.getBiddingCode());
                        }};
                        publisher.publishEvent(new AsyncAdjustAmountEvent(this, cid, 0, "syncAdjustAmount", data));
                    }
                }

                // chot thong tin bao gia o bien ban dam phan
                if (("BBDPHD").equals(negotiationContractReport.getType())) {
                    confirmQuotationItems(negotiationContractReport);
                }
            }

            negotiationContractReport.setState(state);
            if (state.equals("CONFIRM")) {
                if (negotiationContractReport.getType().equals("CVDP")) {
                    // Check list
                    CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                            .type(CheckListTypeEnum.CHECK_LIST_TYPE_460.getValue())
                            .refType(HandleSituationLetter.class.getSimpleName())
                            .refId(negotiationContractReport.getBiddingCode())
                            .state(ObjectAssignStateEnum.COMPLETED.getValue())
                            .userId(negotiationContractReport.getCreateBy())
                            .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                            .build();
                    CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();

                    createCheckListDto = CheckListCreateCommand.builder()
                            .biddingPackageCode(negotiationContractReport.getBiddingCode())
                            .type(CheckListTypeEnum.CHECK_LIST_TYPE_480.getValue())
                            .refType(NegotiationContractReport.class.getSimpleName())
                            .refId(negotiationContractReport.getBiddingCode())
                            .payload(CheckListPayloadDto.builder()
                                    .type(BiddingPackage.class.getSimpleName())
                                    .code(negotiationContractReport.getBiddingCode())
                                    .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(cid, negotiationContractReport.getBiddingCode()))
                                    .build()
                            )
                            .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                            .masterUid(negotiationContractReport.getCreateBy())
                            .title("Tạo Biên bản đàm phán")
                            .involve(List.of(negotiationContractReport.getCreateBy()))
                            .build();


                    CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                            .completeCommand(completeCheckListDto)
                            .createCommand(createCheckListDto)
                            .build();

                    applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, cid, 0, null, checkListCompleteAndCreateCommand));

                }
            }

        } else {
            throw new BusinessException(BusinessCode.final_evaluation_cannot_change_state);
        }
        negotiationContractReportRepository.save(negotiationContractReport);

        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", NegotiationContractReport.class.getSimpleName());
            put("refId", id);
            put("state", state);
            put("executedPerson", negotiationContractReport.getCreateBy());
            put("executedAt", Instant.now());
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, cid, 0, "AsyncChangeStateEvent", changeCmd));

        return negotiationContractReport;
    }

    public NegotiationContractReport confirm(Long cid, String uid, Long id) {
        Optional<NegotiationContractReport> check = negotiationContractReportRepository.findByIdAndBiddingStateNotInAndStatus(id, Set.of("CANCELED_EOFFICE", NegotiationStateEnum.CANCELED_USER.getValue()), Constants.ENTITY_ACTIVE);
        if (check.isPresent()) {
            NegotiationContractReport negotiationContractReport = check.get();
            negotiationContractReport.setState(NegotiationStateEnum.CONFIRM.getValue());

            NegotiationContractReportDto dto = findOneNego(cid, uid, negotiationContractReport.getId());

            Set<String> partCodes = new HashSet<>();

            for (NegotiationContractReportDetailDto item : dto.getDetails()) {
                partCodes.add(item.getPartCode());
            }
            if (negotiationContractReport.getType().equals("BBDPHD")) {
                changeUseCVDP(cid, uid, check.get().getBiddingCode(), partCodes);
            }

            return negotiationContractReportRepository.save(negotiationContractReport);

        } else {
            throw new BusinessException(BusinessCode.negotiation_cannot_change_state);
        }

    }


    private void confirmQuotationItems(NegotiationContractReport negotiationContractReport) {
        try {
//            FIXME xac dinh re offer
            NegotiationVendorDto negotiationVendorDto = objectMapper.readValue(negotiationContractReport.getNegotiationVendorName(),
                    NegotiationVendorDto.class);
            QuotationItemConfirmCommand command = QuotationItemConfirmCommand.builder()
                    .reOffer("0")
                    .type(QuotationTypeEnum.NEGOTIATION_PROTOCOL.getValue())
                    .vendorCode(negotiationVendorDto.getVendorCode())
                    .build();
            vspPartService.confirmQuotationOfItems(negotiationContractReport.getCompanyId(), null,
                    negotiationContractReport.getBiddingCode(), command);
        } catch (JsonProcessingException e) {
            log.error("error in parse json: " + e.getMessage());
        }
    }

    public void handleEOffice(Long companyId, Long id, EOStateEnum state, String reason, String requestType) {
        NegotiationContractReport negotiationContractReport = negotiationContractReportRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        String nexState = null;
        if (state == EOStateEnum.APPROVED) {
            //APPROVED_VENDOR
            if (requestType.equals(RequestHistoryTypeEnum.AGREEMENT_EOFFICE.getValue())) {
                nexState = NegotiationStateEnum.APPROVED_VENDOR.getValue();
            } else {
                nexState = NegotiationStateEnum.APPROVED.getValue();
            }

        } else if (state == EOStateEnum.REJECTED) {
            if (requestType.equals(RequestHistoryTypeEnum.AGREEMENT_EOFFICE.getValue())) {
                nexState = NegotiationStateEnum.REJECT_VENDOR.getValue();
            } else {
                nexState = NegotiationStateEnum.REJECT.getValue();
            }

        } else if (state == EOStateEnum.CANCELED) {
            if (requestType.equals(RequestHistoryTypeEnum.AGREEMENT_EOFFICE.getValue())) {
                nexState = NegotiationStateEnum.REJECT_VENDOR.getValue();
            } else {
                nexState = NegotiationStateEnum.REJECT.getValue();
            }

        } else if (state == EOStateEnum.SIGNING) {
            // //APPROVED_VENDOR
            if (requestType.equals(RequestHistoryTypeEnum.AGREEMENT_EOFFICE.getValue())) {
                nexState = NegotiationStateEnum.PENDING_VENDOR.getValue();
            } else {
                nexState = NegotiationStateEnum.PENDING.getValue();
            }

        } else if (state == EOStateEnum.RETURNED) {
            // REJECTED_VENDOR
            if (requestType.equals(RequestHistoryTypeEnum.AGREEMENT_EOFFICE.getValue())) {
                nexState = NegotiationStateEnum.REJECT_VENDOR.getValue();
            } else {
                nexState = NegotiationStateEnum.REJECT.getValue();
            }

        } else if (state == EOStateEnum.DRAFT) {
            if (requestType.equals(RequestHistoryTypeEnum.AGREEMENT_EOFFICE.getValue())) {
                nexState = NegotiationStateEnum.RETRIEVE_VENDOR.getValue();
            } else {
                nexState = NegotiationStateEnum.RETRIEVE.getValue();
            }

        } else {
            // nexState = null;
        }
        if (nexState != null) {
            changeState(companyId, null, negotiationContractReport.getId(), nexState);
        }
    }


    public Boolean checkPartSuccess(Long cid, String uid, String biddingCode) {
        List<NegotiationContractReport> check =
                negotiationContractReportRepository.findByTypeAndBiddingCodeAndBiddingStateInAndStatusAndTaskIsNull("BBDPHD", biddingCode, Set.of("APPROVED", "CONFIRM"), Constants.ENTITY_ACTIVE);

        Set<Long> ids = new HashSet<>();
        for (NegotiationContractReport partDone : check) {
            ids.add(partDone.getId());
        }

        List<NegotiationContractReportDetail> list =
                negotiationContractReportDetailRepository.findByNegotiationContractReportIdInAndStatus(ids, Constants.ENTITY_ACTIVE);

        List<BiddingPackagePart> biddingPass = checkCreateCVDP(cid, uid, biddingCode);
        Map<String, Integer> partCodes = new HashMap<>();
        for (BiddingPackagePart vendorDone : biddingPass) {
            if (partCodes.get(vendorDone.getPartCode()) == null) {
                partCodes.put(vendorDone.getPartCode(), 0);
            } else {
                Integer count = partCodes.get(vendorDone.getPartCode());
                partCodes.put(vendorDone.getPartCode(), count++);
            }

        }

        Boolean checkPart = true;
        for (String partCode : partCodes.keySet()) {
            Integer count = 0;

            for (NegotiationContractReportDetail item : list) {

                if (item.getAccept().equals("FAIL") && item.getPartCode().equals(partCode)) {
                    count++;
                }
                if (count < partCodes.get(partCode)) {
                    checkPart = false;
                }
            }
            for (NegotiationContractReportDetail item : list) {
                if (item.getAccept().equals("SUCCESS") && item.getPartCode().equals(partCode)) {
                    checkPart = true;
                }
            }
        }

        return checkPart;
    }

    //validate to create công văn
    public Set<PartNegoDto> checkPartPending(Long cid, String uid, String biddingCode, String reOffer) {

        BiddingPackage biddingPackage = StaticContextAccessor.getBean(BiddingPackageRepository.class)
                .findByCompanyIdAndCode(cid, biddingCode).orElseThrow(() -> new BusinessException(BusinessCode.bidding_package_not_found));
        if (BiddingTypeEnum.SHORT_TENDER.getValue().equalsIgnoreCase(biddingPackage.getBiddingType())
        ) {
            return null;
        } else {
            List<NegotiationContractReport> check =
                    negotiationContractReportRepository.findByTypeInAndBiddingCodeAndBiddingStateInAndStatusAndTaskIsNull(List.of("BBDPHD", "CVDP"), biddingCode, Set.of(NegotiationStateEnum.APPROVED.getValue(),
                            NegotiationStateEnum.NEW.getValue(), NegotiationStateEnum.CONFIRM.getValue(), NegotiationStateEnum.PENDING_VENDOR.getValue(), NegotiationStateEnum.REJECT_VENDOR.getValue(),
                            NegotiationStateEnum.APPROVED_VENDOR.getValue(), NegotiationStateEnum.REJECT.getValue(), NegotiationStateEnum.RETRIEVE.getValue(), NegotiationStateEnum.PENDING.getValue()), Constants.ENTITY_ACTIVE);
            Set<String> vendorCreate = new HashSet<>();

            Set<Long> idsDone = new HashSet<>();
            Set<Long> idsPending = new HashSet<>();
            for (NegotiationContractReport partDone : check) {
                if (partDone.getState().equals(NegotiationStateEnum.APPROVED.getValue())) {
                    idsDone.add(partDone.getId());
                } else {
                    idsPending.add(partDone.getId());
                }
            }

            List<NegotiationContractReportDetail> list =
                    negotiationContractReportDetailRepository.findByNegotiationContractReportIdInAndAcceptAndStatus(idsDone, "SUCCESS", Constants.ENTITY_ACTIVE);

            List<NegotiationContractReportDetail> listPending =
                    negotiationContractReportDetailRepository.findByNegotiationContractReportIdInAndStatus(idsPending, Constants.ENTITY_ACTIVE);


            List<BiddingPackagePart> biddingPass = checkCreateCVDP(cid, uid, biddingCode);

            Set<PartNegoDto> result = new HashSet<>();
            Set<String> partCheck = new HashSet<>();

            for (BiddingPackagePart vendorDone : biddingPass) {
                int count = 0;
                for (NegotiationContractReportDetail partDone : list) {
                    if (partDone.getPartCode().equals(vendorDone.getPartCode()) && partDone.getAccept().equals("SUCCESS")) {
                        count++;
                    }
                }
                //check xem đã check part này chưa
                if (partCheck.contains(vendorDone.getPartCode())) {
                    continue;
                } else partCheck.add(vendorDone.getPartCode());

                //check xem đã thành công chưa
                PartNegoDto resultItem = new PartNegoDto();
                resultItem.setPartCode(vendorDone.getPartCode());


                //set
                if (count == 0) {
                    resultItem.setAccept(false);
                }
                if (count > 0) {
                    resultItem.setAccept(true);
                }
                result.add(resultItem);
            }

            for (BiddingPackagePart vendorDone : biddingPass) {
                int count = 0;
                for (NegotiationContractReportDetail partDone : listPending) {
                    if (partDone.getPartCode().equals(vendorDone.getPartCode())) {
                        count++;
                    }
                }
                //check xem đã check part này chưa
                if (partCheck.contains(vendorDone.getPartCode())) {
                    continue;
                } else partCheck.add(vendorDone.getPartCode());

                //check xem đã thành công chưa
                PartNegoDto resultItem = new PartNegoDto();
                resultItem.setPartCode(vendorDone.getPartCode());

                //set
                if (count == 0) {
                    resultItem.setAccept(false);
                }
                if (count > 0) {
                    resultItem.setAccept(true);
                }
                result.add(resultItem);
            }


            //check xem vendor còn lại chưa đc tạo

            for (NegotiationContractReportDetail partDone : list) {
                vendorCreate.add(partDone.getVendorCode() + partDone.getPartCode());
            }

//        List<VendorEvaluationDto> evaDto = evaluationDocumentService.getAllResultByBiddingCode(cid, uid, biddingCode, "TC", "DGTC", reOffer, "PASS", null);

            List<HsLetterShortDto> listHandle = handleSituationLetterService.filterVendorsByBiddingPackage
                    (cid, biddingCode, "INVITE_NEGOTIATE", "PROPOSE", true,
                            "SENT", null, reOffer);
            List<HandleSituationVendorDto> evaDto = new ArrayList<>();
            if (listHandle.size() > 0) {
                evaDto = listHandle.get(0).getVendors();
            }

            for (PartNegoDto part : result) {
                Set<VendorEvaluationDto> listVendor = new HashSet<>();

                for (HandleSituationVendorDto vendorDone : evaDto) {
                    if (vendorDone.getPartCode().equals(part.getPartCode())) {
                        VendorEvaluationDto dto = new VendorEvaluationDto();
                        String name = vendorDone.getVendorCode() + vendorDone.getPartCode();
                        if (vendorCreate.contains(name)) {
                            continue;
                        }
                        dto.setRank(vendorDone.getRank());
                        dto.setVendorName(vendorDone.getVendorName());
                        dto.setVendorCode(vendorDone.getVendorCode());
                        listVendor.add(dto);
                    }
                }
                part.setVendor(listVendor);
            }
            return result;
        }
    }

    public List<BiddingPackagePart> checkCreateCVDP(Long cid, String uid, String biddingCode) {

        List<BiddingPackagePart> result = new ArrayList<>();
        List<BiddingPackagePart> listPart = bpPartService.findByCompanyIdAndStateIn(cid, uid);

        for (BiddingPackagePart part : listPart) {
            if (part.getBiddingPackageCode().equals(biddingCode)) {
                result.add(part);
            }
        }

        return result;
    }

    public Page canCreateCVDP(Long cid, String uid, String query, Pageable pageable) {
        Set<String> ids = new HashSet<>();
        Map<String, List<String>> partCode = new HashMap<>();
        List<BiddingPackagePart> listPart = bpPartService.findByCompanyIdAndStateIn(cid, uid);

//        if (listPart.size() == 0) {
//            return new PageImpl<>(new ArrayList<>(), pageable, 0);
//        }

        for (BiddingPackagePart part : listPart) {
            ids.add(part.getBiddingPackageCode());
            if (partCode.get(part.getBiddingPackageCode()) == null) {
                List<String> parts = new ArrayList<>();
                parts.add(part.getPartCode());
                partCode.put(part.getBiddingPackageCode(), parts);
            } else {
                List<String> parts = partCode.get(part.getBiddingPackageCode());
                parts.add(part.getPartCode());
                partCode.put(part.getBiddingPackageCode(), parts);
            }
        }
        ids.add("");


        return biddingPackageService.filterByCodesCVDP(cid, uid, new ArrayList<>(ids), null, null,
                null, null, null, query, partCode, pageable);

    }

    public Page canCreateBCKQDP(Long cid, String uid, List<String> code, String query, Pageable pageable) {
        Set<String> ids = new HashSet<>();
        List<NegotiationContractReport> listAll
                = negotiationContractReportRepository.findByCompanyIdAndTypeAndTaskIsNullAndStatus(cid, "BBDPHD", Constants.ENTITY_ACTIVE);
        Set<String> biddingCodeAll = new HashSet<>();
        for (NegotiationContractReport all : listAll) {
            biddingCodeAll.add(all.getBiddingCode());
        }
        // lọc các biên bản đàm phán đang đc tạo
        List<NegotiationContractReport> listAllNotApproved
                = negotiationContractReportRepository.findByCompanyIdAndStatusAndTypeAndTaskIsNullAndBiddingStateNotIn(cid, Constants.ENTITY_ACTIVE, "BBDPHD",
                Set.of(NegotiationStateEnum.APPROVED.getValue(), NegotiationStateEnum.CONFIRM.getValue(), "CANCELED_EOFFICE", NegotiationStateEnum.CANCELED_USER.getValue()));
        Set<String> biddingCodeNotApproved = new HashSet<>();

        for (NegotiationContractReport all : listAllNotApproved) {
            biddingCodeNotApproved.add(all.getBiddingCode());
        }
        Set<String> biddingApproved = new HashSet<>();
        for (String i : biddingCodeAll) {

            if (biddingCodeNotApproved.contains(i)) {
                continue;
            }
            biddingApproved.add(i);
        }
        // check tạo phần đã tạo xong chưa
        for (String biddingPackageCode : biddingApproved) {
            if (checkPartSuccess(cid, uid, biddingPackageCode)) {
                ids.add(biddingPackageCode);
            }
            ;
        }

        if (ids.size() == 0) {
            return new PageImpl<>(new ArrayList<>(), pageable, 0);
        }

        //check xem gói thầu có thuộc 4 hình thức đặc biệt và vượt dự toán k?
        Pageable page = PageRequest.of(0, 100000);
        Page<BiddingPackage> pagedBiddingPackage = biddingPackageService.filterByCodes(cid, uid, new ArrayList<>(ids), null, null,
                null, null, null, query, pageable);

        List<String> biddingCodes = new ArrayList<>();
        List<String> biddingType = List.of("DOMESTIC_OPEN_BIDDING", "INTERNATIONAL_OPEN_BIDDING", "DOMESTIC_LIMITED_BIDDING", "INTERNATIONAL_LIMITED_BIDDING",
                "DOMESTIC_NORMAL_COMPETITIVE_OFFER", "REGULAR_FOREIGN_COMPETITIVE_OFFER",
                "DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER", "INTERNATIONAL_SHORT_TERM_COMPETITIVE_OFFER");

        List<BiddingPackageDto> content = MapperUtils.map(pagedBiddingPackage.getContent(), BiddingPackageDto.class);

        for (BiddingPackageDto item : content) {
            if (biddingType.contains(item.getBiddingType()) &&
                    CompareUtil.compare(item.getOverCostEstimate(), "UNDER_ESTIMATE_COST")) {
                continue;
            }
            biddingCodes.add(item.getCode());
        }

        return biddingPackageService.filterByCodes(cid, uid, biddingCodes, null, null,
                null, null, null, query, pageable);

    }

    public List<VendorEvaluationDto> getListVendor(Long cid, String uid, String biddingCode, String reOffer) {

        List<VendorEvaluationDto> result = new ArrayList<>();

        List<NegotiationContractReport> check =
                negotiationContractReportRepository.findByTypeAndBiddingCodeAndBiddingStateInAndStatusAndTaskIsNull("BBDPHD", biddingCode, Set.of(NegotiationStateEnum.APPROVED.getValue(), NegotiationStateEnum.CONFIRM.getValue()), Constants.ENTITY_ACTIVE);

        Set<Long> ids = new HashSet<>();
        for (NegotiationContractReport partDone : check) {
            ids.add(partDone.getId());
        }

        List<NegotiationContractReportDetail> list =
                negotiationContractReportDetailRepository.findByNegotiationContractReportIdInAndAcceptAndStatus(ids, "FAIL", Constants.ENTITY_ACTIVE);
        Set<String> vendorFail = new HashSet<>();

        for (NegotiationContractReportDetail partDone : list) {
            vendorFail.add(partDone.getVendorCode() + partDone.getPartCode());
        }
        //@@TODO cần check xem reOffer
        List<VendorEvaluationDto> evaDto = evaluationDocumentService.getAllResultByBiddingCode(cid, uid, biddingCode, "TC", "DGTC", reOffer, "PASS", null, true);

        for (VendorEvaluationDto vendorDone : evaDto) {
            if (!vendorFail.contains(vendorDone.getVendorCode() + vendorDone.getPartCode())) {
                result.add(vendorDone);
            }
        }

        for (VendorEvaluationDto item : result) {
            item.setDetails(new ArrayList<>());
        }

        return result;
    }


    public List<NegotiationReportDto> getListVendorSuccessInPartV2(Long cid, String uid, String biddingCode, String reOffer) {
        biddingPackageRepository.findByCode(biddingCode)
                .orElseThrow(() -> new BusinessException("BiddingPackage not found with code: " + biddingCode));

        List<NegotiationContractReport> negotiationContractReports =
                negotiationContractReportRepository.findByTypeAndBiddingCodeAndBiddingStateNotInAndStatusAndTaskIsNull("BBDPHD", biddingCode, Set.of(NegotiationStateEnum.CANCELED_EOFFICE.getValue(), NegotiationStateEnum.CANCELED_USER.getValue()), Constants.ENTITY_ACTIVE);

        List<NegotiationReportDto> result = new ArrayList<>();
        negotiationContractReports.forEach(negotiationContractReport -> {
            NegotiationReportDto dto = MapperUtils.map(negotiationContractReport, NegotiationReportDto.class);
            if (dto.getParts() != null) {
                List<NegoPartDto> negoPartDtos = dto.getParts().stream()
                        .filter(negoPartDto -> negoPartDto.getAccept().equals("SUCCESS")).collect(Collectors.toList());
                if (negoPartDtos.size() > 0) {
                    dto.setNegoPartDtos(negoPartDtos);
                    dto.setPart(null);
                    result.add(dto);
                }
            }
        });
        return result;
    }


    public List<NegotiationContractReportDetailDto> getListVendorSuccessInPart(Long cid, String uid, String biddingCode, String reOffer) {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCode(biddingCode)
                .orElseThrow(() -> new BusinessException("BiddingPackage not found with code: " + biddingCode));

        List<NegotiationContractReport> check =
                negotiationContractReportRepository.findByTypeAndBiddingCodeAndBiddingStateNotInAndStatusAndTaskIsNull("BBDPHD", biddingCode, Set.of(NegotiationStateEnum.CANCELED_EOFFICE.getValue(), NegotiationStateEnum.CANCELED_USER.getValue()), Constants.ENTITY_ACTIVE);

        if (BiddingTypeEnum.SHORT_TENDER.getValue().equalsIgnoreCase(biddingPackage.getBiddingType())) {
            //dung cho goi thau rut gon, do thong tin cua vendor thieu nên bắt buộc phải thêm
            List<BiddingPackageVendor> biddingPackageVendorList = biddingPackageVendorRepository.findAllByBiddingPackageCode(biddingCode);
            for (NegotiationContractReport negotiationContractReport : check) {
                for (BiddingPackageVendor biddingPackageVendor : biddingPackageVendorList) {
                    if (negotiationContractReport.getVendorCode().equalsIgnoreCase(biddingPackageVendor.getCode())) {
                        String negotiationVendorNameClone = String.format(
                                "{\"vendorCode\":\"%s\",\"vendorName\":\"%s\",\"price\":\"%s\",\"rank\":\"%s\"}",
                                biddingPackageVendor.getCode(),
                                biddingPackageVendor.getFormalName(),
                                "", // chua ro lay o dau
                                "1"         // goi thau rut gon mac dinh chi co 1 nha thau nen rank = 1
                        );
                        negotiationContractReport.setNegotiationVendorName(negotiationVendorNameClone);
                    }
                }
            }
        }

        //goi thau thuong
        Set<Long> ids = new HashSet<>();
        Map<Long, String> negoVendorName = new HashMap<>();
        for (NegotiationContractReport partDone : check) {
            ids.add(partDone.getId());
            negoVendorName.put(partDone.getId(), partDone.getNegotiationVendorName());
        }
        List<NegotiationContractReportDetailDto> result = new ArrayList<>();
        List<NegotiationContractReportDetail> list = new ArrayList<>();
        if (!ids.isEmpty()) {
            list = negotiationContractReportDetailRepository.findByNegotiationContractReportIdInAndAcceptAndStatus(ids, "SUCCESS", Constants.ENTITY_ACTIVE);
        }


        for (NegotiationContractReportDetail detail : list) {
            NegotiationContractReportDetailDto detailDtos = MapperUtils.map(detail, NegotiationContractReportDetailDto.class);

            detailDtos.setNegotiationVendorName(negoVendorName.get(detail.getNegotiationContractReportId()));
            detailDtos.setSuccess(true);
            result.add(detailDtos);
        }
        return result;
    }

    public List<VendorEvaluationVSPDto> findVendorsForDocumentAppraisalReport(Long companyId, String actorId,
                                                                              String biddingPackageCode, String reOffer, String biddingType, List<String> type)
            throws JsonProcessingException {
        List<String> firstBiddingType = Arrays.asList(BiddingTypeEnum.DOMESTIC_OPEN_BIDDING.name(),
//                BiddingTypeEnum.INTERNATIONAL_OPEN_BIDDING.name(),
//                BiddingTypeEnum.DOMESTIC_LIMITED_BIDDING.name(),
//                BiddingTypeEnum.INTERNATIONAL_LIMITED_BIDDING.name(),
//                BiddingTypeEnum.DOMESTIC_NORMAL_COMPETITIVE_OFFER.name(),
//                BiddingTypeEnum.REGULAR_FOREIGN_COMPETITIVE_OFFER.name(),
                BiddingTypeEnum.DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER.name()
//                BiddingTypeEnum.INTERNATIONAL_SHORT_TERM_COMPETITIVE_OFFER.name()
        );

        List<String> secondBiddingType = Arrays.asList(
//                BiddingTypeEnum.COMPARE_COMPETITIVE_QUOTE.name(),
//                BiddingTypeEnum.COMPARE_COMPETITIVE_QUOTE_MACHINE.name(),
//                BiddingTypeEnum.DIRECT_NEGOTIATE_LESS_50.name()
        );

        List<String> thirdBiddingType = Arrays.asList(
//                BiddingTypeEnum.APPOINTING_FOREIGN_CONTRACTOR.name(),
                BiddingTypeEnum.APPOINTING_DOMESTIC_CONTRACTOR.name(),
//                BiddingTypeEnum.DIRECT_PURCHASE.name(),
//                BiddingTypeEnum.DIRECT_NEGOTIATE.name(),
//                BiddingTypeEnum.SIGN_CONTRACT_UNDER_FRAMEWORK_AGREEMENT.name(),
//                BiddingTypeEnum.EXTENSION_AND_ADDITIONAL_CONTRACT.name(),
                BiddingTypeEnum.SHORT_TENDER.name()
        );
        if (type == null) {
            type = List.of(QuotationTypeEnum.PORTAL.getValue(),
                    QuotationTypeEnum.VENDOR_DOC.getValue(),
                    QuotationTypeEnum.ADJUST.getValue(),
                    QuotationTypeEnum.NEGOTIATION_PROTOCOL.getValue(),
                    QuotationTypeEnum.RE_OFFER.getValue());
        }

        if (firstBiddingType.contains(biddingType)) {
            return getListVendorByFirstBiddingType(companyId, actorId, biddingPackageCode, reOffer, type);
        } else if (secondBiddingType.contains(biddingType)) {
            return findVendorsBySecondBiddingType(companyId, actorId, biddingPackageCode, reOffer, type);
        } else if (thirdBiddingType.contains(biddingType)) {
            return findVendorsByThirdBiddingType(companyId, actorId, biddingPackageCode, reOffer, type);
        } else if (biddingType == null) {
            return findVendorsByPurchaseRegular(companyId, actorId, biddingPackageCode, reOffer, type);
        }
        return null;
    }

    private List<VendorEvaluationVSPDto> findVendorsByThirdBiddingType(Long companyId, String actorId, String biddingCode, String reOffer, List<String> type)
            throws JsonProcessingException {

        List<NegotiationContractReport> negotiationContractReports =
                negotiationContractReportRepository.findByTypeAndBiddingCodeAndBiddingStateInAndStatusAndTaskIsNull("BBDPHD", biddingCode, Set.of(NegotiationStateEnum.APPROVED.getValue(), NegotiationStateEnum.CONFIRM.getValue(), NegotiationStateEnum.APPROVED_VENDOR.name()), Constants.ENTITY_ACTIVE);

        Set<Long> ids = new HashSet<>();
        Map<Long, String> negoContract = new HashMap<>();
        for (NegotiationContractReport partDone : negotiationContractReports) {
            ids.add(partDone.getId());
            negoContract.put(partDone.getId(), partDone.getNegotiationVendorName());
        }
        List<NegotiationContractReportDetail> list =
                negotiationContractReportDetailRepository.findByNegotiationContractReportIdInAndAcceptAndStatus
                        (ids, "SUCCESS", Constants.ENTITY_ACTIVE);
        List<VendorEvaluationVSPDto> result = new ArrayList<>();
        for (NegotiationContractReportDetail item : list) {
            NegotiationVendorDto negotiationVendorDto = objectMapper.readValue(item.getNegotiationVendorName() == null ? negoContract.get(item.getNegotiationContractReportId()) : item.getNegotiationVendorName(), NegotiationVendorDto.class);
            VendorEvaluationVSPDto dto = VendorEvaluationVSPDto.builder()
                    .vendorCode(item.getVendorCode())
                    .vendorName(negotiationVendorDto.getVendorName())
                    .negotiationPass(item.getAccept())
                    .partCode(item.getPartCode())
                    .build();
            List<VspPartQuotationDto> vspPartQuotationDtos = vendorSelectionPlanService.getItemsByBiddingPackage
                    (companyId, biddingCode, item.getVendorCode(), item.getPartCode(), new ArrayList<>(), type);
            if (vspPartQuotationDtos.size() > 0) {
                dto.setVspItems(vspPartQuotationDtos.get(0));
                dto.setTotalPrice(vspPartQuotationDtos.get(0).getGeneralTotalAmount());
            }
            result.add(dto);
        }
        return result;
    }

    private List<VendorEvaluationVSPDto> findVendorsByPurchaseRegular(Long companyId, String actorId, String biddingCode, String reOffer, List<String> type)
            throws JsonProcessingException {

        List<NegotiationContractReport> negotiationContractReports =
                negotiationContractReportRepository.findByBiddingCode(biddingCode);

        Set<Long> ids = new HashSet<>();
        Map<Long, String> negoContract = new HashMap<>();
        for (NegotiationContractReport partDone : negotiationContractReports) {
            ids.add(partDone.getId());
            negoContract.put(partDone.getId(), partDone.getNegotiationVendorName());
        }
        List<NegotiationContractReportDetail> list =
                negotiationContractReportDetailRepository.findByNegotiationContractReportIdIn
                        (ids);
        List<VendorEvaluationVSPDto> result = new ArrayList<>();
        for (NegotiationContractReportDetail item : list) {
            NegotiationVendorDto negotiationVendorDto = objectMapper.readValue(item.getNegotiationVendorName() == null ? negoContract.get(item.getNegotiationContractReportId()) : item.getNegotiationVendorName(), NegotiationVendorDto.class);
            VendorEvaluationVSPDto dto = VendorEvaluationVSPDto.builder()
                    .vendorCode(item.getVendorCode())
                    .vendorName(negotiationVendorDto.getVendorName())
                    .negotiationPass(item.getAccept())
                    .partCode(item.getPartCode())
                    .build();
            List<VspPartQuotationDto> vspPartQuotationDtos = vendorSelectionPlanService.getItemsByBiddingPackage
                    (companyId, biddingCode, item.getVendorCode(), item.getPartCode(), new ArrayList<>(), type);
            if (vspPartQuotationDtos.size() > 0) {
                dto.setVspItems(vspPartQuotationDtos.get(0));
                dto.setTotalPrice(vspPartQuotationDtos.get(0).getGeneralTotalAmount());
            }
            result.add(dto);
        }
        return result;
    }

    private List<VendorEvaluationVSPDto> findVendorsBySecondBiddingType(Long companyId, String uid, String biddingCode, String reOffer, List<String> type) {
        List<VendorEvaluationDto> eva = evaluationDocumentService.getAllResultByBiddingCode(companyId, uid, biddingCode, "TC", "DGTC", reOffer, "PASS", null, true);

        List<VendorEvaluationVSPDto> mappedVendor = MapperUtils.map(eva, VendorEvaluationVSPDto.class);
        List<NegotiationContractReport> negotiationContractReports =
                negotiationContractReportRepository.findByTypeAndBiddingCodeAndBiddingStateInAndStatusAndTaskIsNull("BBDPHD", biddingCode, Set.of(NegotiationStateEnum.APPROVED.getValue(), NegotiationStateEnum.CONFIRM.getValue(), NegotiationStateEnum.APPROVED_VENDOR.getValue()), Constants.ENTITY_ACTIVE);

        Set<Long> ids = new HashSet<>();
        for (NegotiationContractReport partDone : negotiationContractReports) {
            ids.add(partDone.getId());
        }
        List<NegotiationContractReportDetail> list =
                negotiationContractReportDetailRepository.findByNegotiationContractReportIdInAndAcceptAndStatus
                        (ids, "SUCCESS", Constants.ENTITY_ACTIVE);
        for (VendorEvaluationVSPDto evaluation : mappedVendor) {
            evaluation.setNegotiationPass("FAIL");
            for (NegotiationContractReportDetail detail : list) {
                if (detail.getPartCode().equals(evaluation.getPartCode()) && evaluation.getVendorCode().equals(detail.getVendorCode())) {
                    evaluation.setNegotiationPass(detail.getAccept());
//                    TODO refactor function to filter by list part code
                    List<VspPartQuotationDto> vspPartQuotationDtos = vendorSelectionPlanService.getItemsByBiddingPackage
                            (companyId, biddingCode, detail.getVendorCode(), evaluation.getPartCode(), new ArrayList<>(), type);
                    if (vspPartQuotationDtos.size() > 0) {
                        evaluation.setVspItems(vspPartQuotationDtos.get(0));
                    }
                }
            }
            return mappedVendor;
        }
        return mappedVendor;
    }

    public List<VendorEvaluationVSPDto> getListVendorByFirstBiddingType(Long cid, String uid, String biddingCode, String reOffer, List<String> type) {
        List<VendorEvaluationDto> eva = evaluationDocumentService.getAllResultByBiddingCode(cid, uid, biddingCode, "TC", "DGTC", reOffer, "PASS", null, true);
        List<VendorEvaluationVSPDto> mappedVendor = MapperUtils.map(eva, VendorEvaluationVSPDto.class);
        List<NegotiationContractReport> check =
                negotiationContractReportRepository.findByTypeAndBiddingCodeAndBiddingStateInAndStatusAndTaskIsNull("BBDPHD", biddingCode, Set.of(NegotiationStateEnum.APPROVED.getValue(), NegotiationStateEnum.CONFIRM.getValue(), NegotiationStateEnum.APPROVED_VENDOR.name()), Constants.ENTITY_ACTIVE);

        Set<Long> ids = new HashSet<>();
        for (NegotiationContractReport partDone : check) {
            ids.add(partDone.getId());
        }
        List<NegotiationContractReportDetail> list =
                negotiationContractReportDetailRepository.findByNegotiationContractReportIdInAndAcceptAndStatus(ids, "SUCCESS", Constants.ENTITY_ACTIVE);
        for (VendorEvaluationVSPDto evaluation : mappedVendor) {
            evaluation.setNegotiationPass("FAIL");
            for (NegotiationContractReportDetail detail : list) {
                if (detail.getPartCode().equals(evaluation.getPartCode()) && evaluation.getVendorCode().equals(detail.getVendorCode())) {
                    evaluation.setNegotiationPass(detail.getAccept());
//                    TODO refactor function to filter by list part code
                    List<VspPartQuotationDto> vspPartQuotationDtos = vendorSelectionPlanService.getItemsByBiddingPackage
                            (cid, biddingCode, detail.getVendorCode(), evaluation.getPartCode(), new ArrayList<>(), type);
                    if (vspPartQuotationDtos.size() > 0) {
                        evaluation.setVspItems(vspPartQuotationDtos.get(0));
                    }
                }
            }
        }
        return mappedVendor;
    }

    public List<VendorEvaluationVSPDto> findListVendorPassByPart(Long cid, String uid, String biddingCode, String reOffer,
                                                                 String partCode, List<String> type) {
        List<VendorEvaluationDto> eva = evaluationDocumentService.getAllResultByBiddingCode
                (cid, uid, biddingCode, "TC", "DGTC", reOffer, "PASS", null, true);

        List<VendorEvaluationDto> evaluationDtos = eva.stream()
                .filter(o -> CompareUtil.compare(o.getPartCode(), partCode))
                .collect(Collectors.toList());

        List<VendorEvaluationVSPDto> mappedVendor = MapperUtils.map(evaluationDtos, VendorEvaluationVSPDto.class);

        List<NegotiationContractReport> check =
                negotiationContractReportRepository.findByTypeAndBiddingCodeAndBiddingStateInAndStatusAndTaskIsNull("BBDPHD", biddingCode, Set.of(NegotiationStateEnum.APPROVED.getValue(), NegotiationStateEnum.CONFIRM.getValue()), Constants.ENTITY_ACTIVE);

        Set<Long> ids = new HashSet<>();
        for (NegotiationContractReport partDone : check) {
            ids.add(partDone.getId());
        }
        List<NegotiationContractReportDetail> list =
                negotiationContractReportDetailRepository.findByNegotiationContractReportIdInAndAcceptAndStatusAndPartCode
                        (ids, "SUCCESS", Constants.ENTITY_ACTIVE, partCode);
        for (VendorEvaluationVSPDto evaluation : mappedVendor) {
            evaluation.setNegotiationPass("FAIL");
            for (NegotiationContractReportDetail detail : list) {
                if (detail.getPartCode().equals(evaluation.getPartCode()) && evaluation.getVendorCode().equals(detail.getVendorCode())) {
                    evaluation.setNegotiationPass(detail.getAccept());
                    List<VspPartQuotationDto> vspPartQuotationDtos = vendorSelectionPlanService.getItemsByBiddingPackage
                            (cid, biddingCode, detail.getVendorCode(), partCode, new ArrayList<>(), type);
                    if (vspPartQuotationDtos.size() > 0) {
                        evaluation.setVspItems(vspPartQuotationDtos.get(0));
                    }
                }
            }

            return mappedVendor;
        }
        return mappedVendor;
    }

    //@Transactional(readOnly = true)
    public List<VspPartQuotationDto> findVendorInfos(Long companyId, String actorId, String biddingPackageCode, String reOffer) {
        List<VspPartQuotationDto> result = new ArrayList<>();
        BiddingPackageDto biddingPackage = StaticContextAccessor.getBean(BiddingPackageService.class)
                .findOne(companyId, biddingPackageCode);
//        Những hình thức Mua sắm trực tiếp dưới 50 triệu, Đàm phán trực tiếp,
//        ký hợp đồng theo thỏa thuận khung danh sách nhà thầu lấy từ danh sách ngắn xếp hạng và giá dự thầu cho ND nhập
        List<String> unusualBiddingType = List.of(
//                BiddingTypeEnum.DIRECT_NEGOTIATE_LESS_50.name(),
//                BiddingTypeEnum.SIGN_CONTRACT_UNDER_FRAMEWORK_AGREEMENT.name()
//                , BiddingTypeEnum.DIRECT_NEGOTIATE_LESS_50.name()
        );
        if (unusualBiddingType.contains(biddingPackage.getBiddingType())) {
            return filterBySpecialBiddingType(companyId, biddingPackageCode, result);
        }

        List<String> currentParts = biddingPackage.getCurrentPartCodes();

        List<NegotiationContractReport> negotiationContractReports =
                negotiationContractReportRepository.findByTypeAndBiddingCodeAndBiddingStateInAndStatusAndTaskIsNull("BBDPHD", biddingPackageCode, Set.of(NegotiationStateEnum.APPROVED.getValue(), NegotiationStateEnum.CONFIRM.getValue()), Constants.ENTITY_ACTIVE);

        Set<Long> ids = new HashSet<>();
        for (NegotiationContractReport partDone : negotiationContractReports) {
            ids.add(partDone.getId());
        }
        List<NegotiationContractReportDetail> details =
                negotiationContractReportDetailRepository.findByNegotiationContractReportIdInAndAcceptAndStatus
                        (ids, "SUCCESS", Constants.ENTITY_ACTIVE);

//        phan cua goi thau co nha thau kien nghi trung thau tai bien ban dam phan
        List<String> partHaveNegotiationReport = new ArrayList<>();
        Map<String, String> map = new HashMap<>();
        for (String partCode : currentParts) {
            for (NegotiationContractReportDetail item : details) {
                if (CompareUtil.compare(item.getPartCode(), partCode)) {
                    partHaveNegotiationReport.add(partCode);
                    map.put(partCode, item.getVendorCode());
                }
            }
        }
//        danh sach nha thau duoc kien nghi trung thau o cac phan cua goi thau
        List<String> approvalVendors = new ArrayList<>();
        for (Map.Entry<String, String> entry : map.entrySet()) {
            approvalVendors.add(entry.getValue());
        }
//        danh sach phan cua goi thau khong co bien ban dam phan hoac khong co nha thau nao
//        duoc kien nghi trung thau tai bien ban dam phan
        List<String> partHaveNoNegotiationReport;
        if (partHaveNegotiationReport.size() > 0) {
            partHaveNoNegotiationReport = currentParts.stream().filter(o -> !partHaveNegotiationReport.contains(o))
                    .collect(Collectors.toList());
        } else {
            partHaveNoNegotiationReport = currentParts;
        }

        List<VspPartQuotationDto> vspQuotations = vendorSelectionPlanService.calculateQuotationItemsByPartV2
                (companyId, biddingPackageCode);

        List<VspPartQuotationDto> vspQuotationOfApprovalVendors = new ArrayList<>();
        List<VspPartQuotationDto> vspQuotationOfApprovalNotVendors = new ArrayList<>();

//        neu 1 phan cua goi thau co nha thau kien nghi trung thau thi lay thong tin bao gia cua nha thau do
//        dong thoi danh dau phan do khong can xu ly tinh huong => needHandle = NO
//        neu 1 phan cua goi thau khong co nha thau kien nghi trung thau hay khong co nha thau nao duoc moi dam phan
//        thi danh dau phan do can xu ly tinh huong => needHandle = YES
        for (VspPartQuotationDto item : vspQuotations) {
            for (String vendorItem : approvalVendors) {
                String vendorQuotation = null;
                String vendorQuotationName = null;
                if (item.getItems() != null && item.getItems().size() > 0) {
                    vendorQuotation = item.getItems().get(0).getVendorId();
                    vendorQuotationName = item.getItems().get(0).getVendorName();
                }
                if (CompareUtil.compare(vendorQuotation, vendorItem)) {
                    item.setVendorCode(vendorItem);
                    item.setVendorName(vendorQuotationName);
                    item.setNeedHandle("NO");
                    vspQuotationOfApprovalVendors.add(item);
                }
            }
        }

        for (VspPartQuotationDto item : vspQuotations) {
            for (String partCode : partHaveNoNegotiationReport) {
                String vendorQuotationCode = null;
                String vendorQuotationName = null;
                if (item.getItems() != null && item.getItems().size() > 0) {
                    vendorQuotationCode = item.getItems().get(0).getVendorId();
                    vendorQuotationName = item.getItems().get(0).getVendorName();
                }
                if (CompareUtil.compare(item.getPartCode(), partCode)) {
                    item.setNeedHandle("YES");
                    item.setVendorCode(vendorQuotationCode);
                    item.setVendorName(vendorQuotationName);
                    vspQuotationOfApprovalNotVendors.add(item);
                }
            }
        }

        List<VendorEvaluationDto> vendorEvaluationDtos = new ArrayList<>();
        if (partHaveNoNegotiationReport.size() > 0) {
            vendorEvaluationDtos = StaticContextAccessor.getBean(EvaluationDocumentService.class)
                    .getAllResultByBiddingCode(companyId, null, biddingPackageCode,
                            com.xdp.utils.constant.Constants.FINANCE_TYPE, com.xdp.utils.constant.Constants.FINANCE_EVALUATION, reOffer, "PASS", null, true);
        }

        if (vendorEvaluationDtos.size() > 0) {
            for (VspPartQuotationDto vspQuotationItem : vspQuotationOfApprovalNotVendors) {
                for (VendorEvaluationDto item : vendorEvaluationDtos) {
                    if (CompareUtil.compare(item.getPartCode(), vspQuotationItem.getPartCode())
                            && CompareUtil.compare(item.getVendorCode(), vspQuotationItem.getVendorCode())) {
                        vspQuotationItem.setRank(item.getRank());
                    }
                }
            }
        }

        result.addAll(vspQuotationOfApprovalVendors);
        result.addAll(vspQuotationOfApprovalNotVendors);
        return result;
    }

    private List<VspPartQuotationDto> filterBySpecialBiddingType(Long companyId, String biddingPackageCode, List<VspPartQuotationDto> result) {
//        TODO xac nhan lai trang thai nha thau state = ?
        Page<BiddingPackageVendorDto> pagedVendors = biddingPackageVendorService.findByBiddingPackage(companyId, biddingPackageCode,
                null, null, null, null,
                null, null,
                PageRequest.of(0, 100000));
        List<BiddingPackageVendorDto> vendorDtos = pagedVendors.getContent();
        if (vendorDtos.size() > 0) {
            for (BiddingPackageVendorDto item : vendorDtos) {
                for (String partCode : item.getPartCodes()) {
                    VspPartQuotationDto vspPartQuotationDto = VspPartQuotationDto.builder()
                            .needHandle("YES")
                            .vendorCode(item.getVendorCode())
                            .vendorName(item.getFormalName())
                            .partCode(partCode)
                            .build();
                    result.add(vspPartQuotationDto);
                }
            }
            return result;
        }
        return result;
    }

    @Transactional
    public void cancelByBiddingPackage(Long companyId, String actorId, String biddingPackageCode, String task) {
        List<NegotiationContractReport> negotiationContractReports = negotiationContractReportRepository.findByCompanyIdAndBiddingCodeAndStatusAndBiddingStateNotIn
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE, Set.of(NegotiationStateEnum.CANCELED_EOFFICE.getValue(), NegotiationStateEnum.CANCELED_USER.getValue()));
        Instant now = Instant.now();
        for (NegotiationContractReport item : negotiationContractReports) {
            item.setState(BiddingDecisionNoteStateEnum.CANCELED.getValue());
            item.setModifiedDate(now);
            item.setUpdateBy(actorId);
            item.setTask(task);
        }
        negotiationContractReportRepository.saveAll(negotiationContractReports);
    }

    public List<NegoPartItemDto> getItemsDetail(Long companyId, String userId, String biddingCode) {
        List<NegoPartItemDto> result = new ArrayList<>();
        negotiationContractReportRepository.findByBiddingCodeAndCompanyIdAndBiddingState(biddingCode, companyId, CommonState.APPROVED.getCode())
                .forEach(negotiationContractReport -> {
                    if (negotiationContractReport.getPart() == null) return;
                    List<NegoPartDto> negoPartDtos = Arrays.asList(new Gson().fromJson(negotiationContractReport.getPart(), NegoPartDto[].class));
                    if (negoPartDtos.size() > 0) {
                        NegoPartDto negoPartDto = negoPartDtos.stream().filter(part -> part.getAccept() != null
                                        && part.getTotalPrice() != null
                                        && "SUCCESS".equals(part.getAccept()))
                                .findFirst().orElse(null);
                        if (negoPartDto != null) {
                            result.addAll(negoPartDto.getTotalPrice());
                        }
                    }
                });
        return result;
    }

    public void syncWaiting(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, NegotiationStateEnum.PENDING.getValue(), req); // 2 chờ phê duyệt
    }

    public void syncReject(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, NegotiationStateEnum.REJECT.getValue(), req); // từ chối
    }

    public void syncApprove(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, NegotiationStateEnum.APPROVED.getValue(), req); // 3 phê duyệt
    }

    public void syncCancel(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, Constants.CANCELED, req); // 3 phê duyệt
    }

    //trang thai trinh ky NCC
    public void syncAwaitingContractSignature(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, Constants.PENDING, req);
    }

    //nha tha tra lai
    public void syncContractorReturn(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, Constants.REJECTED_VENDOR, req);
    }

    public void syncContractorSign(Long cid, String uid, Map<String, Object> req) {

    }

    public void syncStage(Long cid, String uid, String stage, Map<String, Object> req) {
        if (req.get("processInstanceId") == null) {
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        var ncr = negotiationContractReportRepository.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new NegotiationContractReport());
        if (ncr.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        ncr.setBiddingState(stage);
        negotiationContractReportRepository.save(ncr);
    }

    public void checkLogError(String data, String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }

}
