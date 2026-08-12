package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.xdp.cache.service.LocalCache;
import com.xdp.command.*;
import com.xdp.dto.*;
import com.xdp.ebiddinglib.utils.enums.ContractTypeEnum;
import com.xdp.event.AsyncUpdateBuyerForPREvent;
import com.xdp.event.PrCreateEvent;
import com.xdp.extern.EmployeeExternService;
import com.xdp.extern.UserExternService;
import com.xdp.lib.exceptions.BusinessException;

import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.user.share.UserService;
import com.xdp.utils.DateFormatter;
import com.xdp.utils.StringFormat;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.*;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.text.ParseException;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseRequisitionService  {
    private final ProcurementRequestRepo procurementRequestRepo;
    @Value("${nspace.cache.expireAfter}")
    public String expireAfter;
    public final static String DEPARTMENT_CACHE_PREFIX = "department";
    private LocalCache<String, DepartmentDto> cacheDepartment;

    private static final Logger LOGGER = LoggerFactory.getLogger(PurchaseRequisitionService.class);
    private final PurchaseRequisitionRepository purchaseRequisitionRepository;
    private final PurchaseRequisitionItemRepository purchaseRequisitionItemRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final DeploymentTeamService deploymentTeamService;
    private final EstimateAppraisalService estimateAppraisalService;

//    private final DocumentRepository documentRepository;

    private final PushToSap request;
    private final DocumentService documentService;
    private final BiddingPackageService biddingPackageService;
    private final BiddingPackageRepository biddingPackageRepository;
    private final PermissionService permissionService;
    private final EmployeeExternService employeeExternService;
    final private UserService userService;
    private final UserExternService userExternService;
    private final RequestForQuotationRepository requestForQuotationRepository;
    private final RequestForQuotationItemRepository requestForQuotationItemRepository;
    @PostConstruct
    public void init() {
        cacheDepartment = new LocalCache(30L, expireAfter);
    }

    private DepartmentDto getDepartmentByCode(Long companyId, String userId, String departmentCode) {
        DepartmentDto department = cacheDepartment.get(departmentCode);
        if (department != null) {
            return department;
        }
        List<DepartmentDto> listDepartment = request.getDepartment(userId, companyId, departmentCode, "/department/filter");

        if (!listDepartment.isEmpty()) {
            cacheDepartment.put(departmentCode, listDepartment.get(0));
            return listDepartment.get(0);
        }

        return null;
    }

    //@Transactional(readOnly = true)
    public Page<PurchaseRequisitionDto> filter(Long companyId, String userId, String query, List<String> priority, List<String> requesterUnit,
                                               List<String> prType, List<String> requester, List<String> state, String from, String to,
                                               List<String> costEstimateProcessing, List<String> buyerCodes,
                                               Pageable pageable) throws ParseException {
//        from date of creating pr
        Instant fromDate = null;
//        to date of creating pr
        Instant toDate = null;

        if (StringUtils.isEmpty(query)) {
            query = "#";
        }
        if (priority == null || priority.isEmpty()) {
            priority = null;
        }
        if (requesterUnit == null || requesterUnit.isEmpty()) {
            requesterUnit = null;
        }
        if (buyerCodes == null || buyerCodes.isEmpty()) {
            buyerCodes = null;
        }
        if (prType == null || prType.isEmpty()) {
            prType = null;
        }
        if (requester == null || requester.isEmpty()) {
            requester = null;
        }
        if (state == null || state.isEmpty()) {
            state = null;
        }
        if (from != null) {
            fromDate = DateFormatter.formatDate(from);
        }
        if (to != null) {
            toDate = DateFormatter.formatDate(to);
        }
        if (costEstimateProcessing == null || costEstimateProcessing.isEmpty()) {
            costEstimateProcessing = null;
        }

        PermissionResultDto perm = permissionService.checkPermission(companyId, userId, PurchaseRequisition.class.getSimpleName());

        Page<PurchaseRequisition> pagedPurchaseRequisition = purchaseRequisitionRepository.filter(companyId, query,
                priority, prType, requester, requesterUnit, state, buyerCodes, fromDate, 1, toDate, 1, costEstimateProcessing,
                perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(),
                pageable);

        List<PurchaseRequisitionDto> dtos = MapperUtils.map(pagedPurchaseRequisition.getContent(), PurchaseRequisitionDto.class);
        for (PurchaseRequisitionDto item : dtos) {
            if (item.getRequesterUnit() == null || item.getRequesterUnit() == "") continue;

            DepartmentDto departmentDto = getDepartmentByCode(companyId, userId, item.getRequesterUnit());

            if (departmentDto != null) item.setRequesterUnitName(departmentDto.getName());
            else item.setRequesterUnitName("");
        }
        return new PageImpl<>(dtos, pageable, pagedPurchaseRequisition.getTotalElements());
    }

    @Transactional(readOnly = true)
    public Page<PurchaseRequisitionDto> filterForRfq(Long companyId, String userId,
                                                     String query, String from, String to,
                                                     List<String> purchaseRequisitionUserCreateId,
                                                     List<String> processState,
                                               Pageable pageable) throws ParseException {

        Instant fromDate = null;
        Instant toDate = null;

        if (from != null) {
            fromDate = DateFormatter.formatDate(from);
        }
        if (to != null) {
            toDate = DateFormatter.formatDate(to);
        }
        if (purchaseRequisitionUserCreateId == null || purchaseRequisitionUserCreateId.isEmpty()) {
            purchaseRequisitionUserCreateId = null;
        }
        if(processState == null || processState.isEmpty()){
            processState = null;
        }

        if (StringUtils.isEmpty(query)) {
            query = "#";
        }

        return purchaseRequisitionRepository.newFilter(companyId,query,fromDate,1,toDate,1,purchaseRequisitionUserCreateId,processState, pageable);
    }

    //@Transactional(readOnly = true)
    public Page<PurchaseRequisitionDto> filterPREnquireRFQ(Long companyId, String userId, String query, List<String> priority,
                                                           List<String> requesterUnit, List<String> prType, List<String> estimator,
                                                           List<String> processState,
                                                           String estimateReceivingFrom, String estimateReceivingTo,
                                                           String purchaseRequisitionUserCreateId,
                                                           Pageable pageable) throws ParseException {
        Instant costEstReceivingTo = null;
        Instant costEstReceivingFrom = null;

        if (StringUtils.isEmpty(query)) {
            query = "#";
        }
        if (priority == null || priority.isEmpty()) {
            priority = null;
        }
        if (requesterUnit == null || requesterUnit.isEmpty()) {
            requesterUnit = null;
        }
        if (prType == null || prType.isEmpty()) {
            prType = null;
        }
        if (estimator == null || estimator.isEmpty()) {
            estimator = null;
        }
        if (estimateReceivingFrom != null) {
            costEstReceivingFrom = DateFormatter.formatDate(estimateReceivingFrom);
        }
        if (estimateReceivingTo != null) {
            costEstReceivingTo = DateFormatter.formatDate(estimateReceivingTo);
        }
        purchaseRequisitionUserCreateId = purchaseRequisitionUserCreateId == null ? "#" : purchaseRequisitionUserCreateId;
        Page<PurchaseRequisition> pagedPurchaseRequisition = purchaseRequisitionRepository.filterPREnquireRFQ
                (companyId, query, priority, prType, estimator, requesterUnit, processState,
                        costEstReceivingFrom, costEstReceivingTo,purchaseRequisitionUserCreateId, pageable);
        List<PurchaseRequisitionDto> dtos = MapperUtils.map(pagedPurchaseRequisition.getContent(), PurchaseRequisitionDto.class);
        return new PageImpl<>(dtos, pageable, pagedPurchaseRequisition.getTotalElements());
    }

    //@Transactional(readOnly = true)
    public PurchaseRequisitionDto findOne(Long companyId, String userId, String id) {
        Optional<PurchaseRequisition> purchaseRequisitionOptional = purchaseRequisitionRepository.findByCompanyIdAndId(companyId, id);
        if (purchaseRequisitionOptional.isEmpty()) {
            throw new BusinessException("pr_not_found");
        }
        PurchaseRequisition pr = purchaseRequisitionOptional.get();

//        //requestor
//        String urlRequestor = "/employee/" + pr.getRequester() + "/detail";
//        EmployeeDto requestor = request.getEmployee(userId, companyId, urlRequestor);
//        String requesterName = requestor.getFullName();
//        String requesterEmail = requestor.getEmail();
//
//        DepartmentDto requesterDepartmentDto = getDepartmentByCode(companyId, userId, requestor.getDepartment());
//
//        //estimator
//        String urlEstimator = "/employee/" + pr.getEstimator() + "/detail";
//        EmployeeDto estimator = request.getEmployee(userId, companyId, urlEstimator);
//        String estimatorName = estimator.getFullName();
//        String estimatorEmail = estimator.getEmail();
//        //buyer
//        String url = "/employee/" + pr.getBuyer() + "/detail";
//        EmployeeDto buyer = request.getEmployee(userId, companyId, url);
//        String buyerName = buyer.getFullName();
//
//        DepartmentDto buyerDepartmentDto = getDepartmentByCode(companyId, userId, buyer.getDepartment());
//        Optional<BiddingPackage> biddingPackage = biddingPackageRepository.findById(pr.getBiddingPackageId());
//        if (biddingPackage.isEmpty()) {
//            throw new BusinessException("biddingPackage_not_found");
//        }
        //return result
        PurchaseRequisitionDto result = MapperUtils.map(pr, PurchaseRequisitionDto.class);
//        result.setRequesterUnitName(requesterDepartmentDto != null ? requesterDepartmentDto.getName() : "");
//        result.setRequesterName(requesterName);
//        result.setRequesterEmail(requesterEmail);
//        result.setEstimatorName(estimatorName);
//        result.setEstimatorEmail(estimatorEmail);
//        result.setBuyerName(buyerName);
//        result.setBuyerUnitName(buyerDepartmentDto != null ? buyerDepartmentDto.getName() : "");
//        result.setBiddingPackageCode(biddingPackage.get().getCode());
//        result.setBiddingPackageName(biddingPackage.get().getName());
        return result;
    }

    //@Transactional(readOnly = true)
    public PurchaseRequisitionDto findByPrNumber(Long companyId, String prNumber) {
//        temp not check company id
        Optional<PurchaseRequisition> purchaseRequisitionOptional = purchaseRequisitionRepository.findByPrNumber(prNumber);
        if (purchaseRequisitionOptional.isEmpty()) {
            throw new BusinessException("pr_not_found");
        }
        return MapperUtils.map(purchaseRequisitionOptional.get(), PurchaseRequisitionDto.class);
    }

    @Transactional
    public void updateGeneralComment(Long companyId, String prNumber, String biddingPackageId, String generalComment) {
        Optional<PurchaseRequisition> purchaseRequisitionOptional = purchaseRequisitionRepository.findByCompanyIdAndBiddingPackageId(companyId, biddingPackageId);
        if (purchaseRequisitionOptional.isEmpty()) {
            throw new BusinessException("pr_not_found");
        }
        PurchaseRequisition pr = purchaseRequisitionOptional.get();
        pr.setProcessState(PurchaseRequisitionProcessEnum.PROCESSING.getValue());
        pr.setGeneralComment(generalComment);
        purchaseRequisitionRepository.save(pr);
    }

    public Boolean checkPRInBiddingPackage(Long companyId, String prNumber, String biddingPackageCode) {
        List<BiddingPackage> check = biddingPackageRepository.findByPrNumberLike(companyId, prNumber, biddingPackageCode);
        if (check.size() > 0) {
            return true;
        } else return false;
    }

    @Transactional
    public PurchaseRequisitionDto createOrUpdate(Long companyId, String actor, PurchaseRequisitionCreateCommand command, String source) {
        PRCreateCommand prCommand = command.getPrCommand();
        BigDecimal taxPercent = BigDecimal.ZERO;
        taxPercent = prCommand.getTaxPercentage();
        String necessaryDocument = concatNecessaryDocument(command.getPrCommand().getNecessaryDocument());
        String priority = determinePriority(prCommand.getPriority());
        String contractType = determineContractType(command.getPrCommand().getContractType());

        Optional<PurchaseRequisition> purchaseRequisitionOptional = purchaseRequisitionRepository.findByCompanyIdAndBiddingPackageId
                (companyId, prCommand.getBiddingPackageId());
        PurchaseRequisition purchaseRequisition;

        // check xem PR đã được dùng ở gói thầu nào chưa, nếu đã được dùng thì ko đc cập nhật
        if (purchaseRequisitionOptional.isPresent()) {
            if (purchaseRequisitionOptional.get().getState().equals(PurchaseRequisitionStateEnum.PURCHASED.getValue()) ||
                    checkPRInBiddingPackage(companyId, purchaseRequisitionOptional.get().getBiddingPackageId(), null)) {
                return new PurchaseRequisitionDto();
            }
        }

//        if pr is not exist then create new pr
//        else pr is already exist then update pr
        if (purchaseRequisitionOptional.isEmpty()) {
            purchaseRequisition = create(companyId, prCommand, necessaryDocument, taxPercent, actor,
                    priority, source, contractType);
        } else {
            purchaseRequisition = purchaseRequisitionOptional.get();
            if (Constants.DIRECT_ACTION.equals(source)) {
                update(actor, prCommand, purchaseRequisition, taxPercent, necessaryDocument, priority, contractType, companyId);
            }
            if (Constants.INDIRECT_ACTION.equals(source)) {
                updateAfterPullRfq(purchaseRequisition);
            }
        }

        // update email, uid for buyer
        HashMap<String, String> cmd = new HashMap<>() {{
            put("prNumber", purchaseRequisition.getPrNumber());
            put("biddingPackageId", purchaseRequisition.getBiddingPackageId());
        }};
        applicationEventPublisher.publishEvent(new AsyncUpdateBuyerForPREvent(this, companyId, 2, "updateBuyerForPR", cmd));

        // save attachment to document
        List<PRAttachmentCommand> attachmentCommands = command.getPrAttachmentCommand();
        if (attachmentCommands.size() > 0) {
            List<DocumentCreateCommand> createCommands = attachmentCommands.stream().map(item ->
                            DocumentCreateCommand.builder()
                                    .companyId(companyId)
                                    .refId(purchaseRequisition.getPrNumber())
                                    .biddingPackageId(purchaseRequisition.getBiddingPackageId())
                                    .refType(PurchaseRequisition.class.getSimpleName())
                                    .contentType(Constants.DOCTYPE_LINK)
                                    .contentId(item.getUrl())
                                    .name(item.getName())
                                    .build())
                    .collect(Collectors.toList());
            documentService.mergeDocument(createCommands);
        }

//        publish event to create pr item
//        List<PRItemCreateCommand> prItemCreateCommands = command.getPrItemCommand();
//        if (prItemCreateCommands.size() > 0) {
//            PurchaseRequisitionCreateDto prCreateDto = PurchaseRequisitionCreateDto.builder()
//                    .purchaseRequisitionId(purchaseRequisition.getId())
//                    .actor(actor)
//                    .items(command.getPrItemCommand())
//                    .currencyCode(purchaseRequisition.getCurrencyCode())
//                    .prTaxPercent(purchaseRequisition.getTaxPercentage())
//                    .divisionRefNo(purchaseRequisition.getDivisionRefNo())
//                    .prNumber(purchaseRequisition.getPrNumber())
//                    .biddingPackageId(purchaseRequisition.getBiddingPackageId())
//                    .build();
//            applicationEventPublisher.publishEvent(new PrCreateEvent(companyId, prCreateDto));
//        }
        return MapperUtils.map(purchaseRequisition, PurchaseRequisitionDto.class);
    }

//    @Transactional(readOnly = true)
    public List<PurchaseRequisitionDto> findAvailablePrByType(Long companyId, String userId, String prType, int byBuyer) {
        return findAvailablePrByType(companyId, userId, prType, byBuyer, false, null);
    }

    public List<PurchaseRequisitionDto> findAvailablePrByType(Long companyId, String userId, String prType, int byBuyer,
                                                              boolean excludeAssigned, String biddingPackageCode) {

        List<PurchaseRequisition> purchaseRequisitions = purchaseRequisitionRepository.findByCompanyIdAndPrTypeAndStateNotLike
                (companyId, prType, PurchaseRequisitionStateEnum.DELETED.getValue());
        List<String> prIds = purchaseRequisitions.stream()
                .map(PurchaseRequisition::getId)
                .collect(Collectors.toList());

        if (excludeAssigned) {
            // Loại YCMS đã bị các gói mua sắm khác lấy hết số lượng; YCMS còn dư vẫn được chia tiếp
            Set<String> remaining = new HashSet<>(purchaseRequisitionRepository
                    .findPrIdsHavingRemainingQuantity(companyId, StringUtils.trimToNull(biddingPackageCode)));
            prIds = prIds.stream().filter(remaining::contains).collect(Collectors.toList());
        }

        if (prIds.isEmpty()) {
            return new ArrayList<>();
        }

        PermissionResultDto perm = permissionService.checkPermission(companyId, userId, ProcurementRequest.class.getSimpleName());

        Map<Long, ProcurementRequest> mapData = procurementRequestRepo
                .findAllByCompanyIdAndStatus(companyId, Constants.ENTITY_ACTIVE)
                .stream()
                .collect(Collectors.toMap(
                        ProcurementRequest::getId,  // key mapper - assuming ID is String
                        Function.identity()         // value mapper - the object itself
                ));

        return purchaseRequisitionRepository.findByCompanyIdAndStatusAndDivisionRefNoNotNullAndIdInAndStateIn(
                companyId,
                Constants.ENTITY_ACTIVE,
                prIds,
//                List.of(
//                        PurchaseRequisitionStateEnum.PURCHASING.getValue(),
//                        PurchaseRequisitionStateEnum.PURCHASED.getValue()
//                ),
                null,
                perm.getFull(),
                perm.getAllowItems(),
                userId,
                perm.getGroups(),
                perm.getFollow(),
                perm.getOrg(),
                byBuyer
        ).stream()
                // YCMS người dùng đã đóng thủ công thì không cho chọn khi tạo/sửa gói
                .filter(purchaseRequisition -> {
                    if (!excludeAssigned) {
                        return true;
                    }
                    ProcurementRequest source = mapData.get(purchaseRequisition.getProcurementRequestId());
                    return source == null
                            || !ProcurementRequestUsageStateEnum.CLOSED.getValue().equals(source.getUsageState());
                })
                .map(purchaseRequisition -> {
                    PurchaseRequisitionDto result = MapperUtils.map(purchaseRequisition, PurchaseRequisitionDto.class);
                    ProcurementRequest map = mapData.get(purchaseRequisition.getProcurementRequestId());
                    if(map != null) {
                        result.setFundCode(map.getFundCode());
                        result.setState(map.getPrState());
                        result.setUsageState(map.getUsageState());
                    }
                    result.setRequesterUnit(purchaseRequisition.getRequesterUid());
                    return  result;
                }).collect(Collectors.toList());

        // check danh sách logistic còn lại

    }
    //@Transactional(readOnly = true)
    public List<PurchaseRequisitionDto> filterByPrNumbers(Long companyId, String userId, Set<String> prNumbers) {

        List<PurchaseRequisition> purchaseRequisitions = purchaseRequisitionRepository.findByCompanyIdAndPrNumberIn
                (companyId, prNumbers);

        List<PurchaseRequisitionDto> dto = MapperUtils.map(purchaseRequisitions, PurchaseRequisitionDto.class);
        for (PurchaseRequisitionDto item : dto) {
            List<DepartmentDto> listDepartment = request.getDepartment(userId, companyId, item.getRequesterUnit(), "/department/filter");
            String name = "";
            if (listDepartment.size() > 0) {
                name = listDepartment.get(0).getName();
            }
            item.setRequesterUnitName(name);
        }
        return dto;
    }

    private void update(String actor, PRCreateCommand prCommand, PurchaseRequisition pr, BigDecimal taxPercent,
                        String necessaryDocument, String priority, String contractType, Long cid) {
        if (Constants.DELETED_OBJECT.equalsIgnoreCase(prCommand.getStatus())) {
//            TODO add event to notify pr which is deleted in SAP
            LOGGER.info("PR '{}' is deleted ", prCommand.getPrNumber());
        }
        if (StringUtils.isEmpty(prCommand.getState())) {
            prCommand.setState(PurchaseRequisitionStateEnum.PURCHASING.getValue());
        }
        String costEstimateProcessing = determineCostEstimateProcessing(prCommand.getTotalBaseAmount(),
                pr.getCostEstimateProcessing());

        String url = "/employee/" + prCommand.getRequester() + "/detail";
        EmployeeDto employee = request.getEmployee(actor, cid, url);
        String departmentCodeEPO = "";
        if (employee.getCode() != null) {
            departmentCodeEPO = employee.getDepartment();
        } else departmentCodeEPO = prCommand.getRequesterUnit();

        pr.setCostEstimateProcessing(costEstimateProcessing);

        pr.setDivisionRefNo(prCommand.getDivisionRefNo());
        pr.setName(prCommand.getName());
        pr.setRequestDate(prCommand.getRequestDate());
        pr.setPrType(prCommand.getPrType());
        pr.setPriority(priority);
        pr.setRequesterUnit(departmentCodeEPO);
        pr.setRequester(prCommand.getRequester());
        pr.setBuyer(prCommand.getBuyer());
        pr.setState(prCommand.getState());
        pr.setDurationOfContract(prCommand.getDurationOfContract());
        pr.setApprovedDate(prCommand.getApprovedDate());
        pr.setActor(prCommand.getActor());
        pr.setFinancialSources(prCommand.getFinancialSources());
        pr.setPurpose(prCommand.getPurpose());
        pr.setBaseProposition(prCommand.getBaseProposition());
        pr.setNecessaryDocument(necessaryDocument);
        pr.setEstimatedAmount(prCommand.getEstimatedAmount());
        pr.setEstimatedApplyPlan(prCommand.getEstimatedApplyPlan());
        pr.setEstimatedReleasedNumber(prCommand.getEstimatedReleasedNumber());
        pr.setEstimator(prCommand.getEstimator());
        pr.setCostEstStatus(prCommand.getCostEstStatus());
        pr.setCostEstRequestCompleting(prCommand.getCostEstRequestCompleting());
        pr.setCostEstRequestReceiving(prCommand.getCostEstRequestReceiving());
        pr.setCostEstUpdate(prCommand.getCostEstUpdate());
        pr.setExchangeRate(prCommand.getExchangeRate());
        pr.setExchangeRateDate(prCommand.getExchangeRateDate());
        pr.setRemark(prCommand.getRemark());
        pr.setTotalBaseAmount(prCommand.getTotalBaseAmount());
        pr.setPreTaxTotal(prCommand.getPreTaxTotal());
        pr.setLogisticTaxCode(prCommand.getLogisticTaxCode());
        pr.setLogisticCostAmount(prCommand.getLogisticCostAmount());
        pr.setTaxPercentage(taxPercent);
        pr.setTaxTotal(prCommand.getTaxTotal());
        pr.setGeneralTaxAmount(prCommand.getGeneralTaxAmount());
        pr.setContractType(contractType);
        pr.setUpdateBy(actor);
        pr.setCostEstimateRefNo(prCommand.getCostEstimateRefNo());
        pr.setCostEstimateSigning(prCommand.getCostEstimateSigning());
        pr.setExecutedDatePC(prCommand.getExecutedDatePC());
        pr.setCurrencyCode(prCommand.getCurrencyCode());
        pr.setDepartmentLeader(prCommand.getDepartmentLeader());
        pr.setBiddingPackageId(prCommand.getBiddingPackageId());
        pr.setPurchaseRequisitionCreateDate(prCommand.getPurchaseRequisitionCreateDate());
        pr.setPurchaseRequisitionUserCreateId(prCommand.getPurchaseRequisitionCreateUserId());
        purchaseRequisitionRepository.save(pr);
    }

    public String test(Long companyId, String actor, String requestUnit) {
        String url = "/employee/filter";
        EmployeeDto employee = request.getEmployee(actor, companyId, url);
        String departmentCodeEPO = "";
        departmentCodeEPO = employee.getDepartment();
        return departmentCodeEPO;
    }

    private PurchaseRequisition create(Long companyId, PRCreateCommand prCommand, String necessaryDocument,
                                       BigDecimal taxPercent, String actor, String priority, String source,
                                       String contractType) {
        List<PurchaseRequisition> listExists = purchaseRequisitionRepository.findAllByCompanyIdAndBiddingPackageId(companyId,prCommand.getBiddingPackageId());
        if(listExists.size()>0){
            throw new BusinessException("Purchase Requisition Exists with biddingPackageId: " + prCommand.getBiddingPackageId());
        }


        if (StringUtils.isEmpty(prCommand.getState())) {
            prCommand.setState(PurchaseRequisitionStateEnum.PURCHASING.getValue());
        }
        String url = "/employee/" + prCommand.getRequester() + "/detail";
        EmployeeDto employee = request.getEmployee(actor, companyId, url);
        String departmentCodeEPO = "";
        if (employee.getCode() != null) {
            departmentCodeEPO = employee.getDepartment();
        } else departmentCodeEPO = prCommand.getRequesterUnit();

        PurchaseRequisition pr = PurchaseRequisition.builder()
                .companyId(companyId)
                .prNumber(prCommand.getPrNumber())
                .divisionRefNo(prCommand.getDivisionRefNo())
                .name(prCommand.getName())
                .requestDate(prCommand.getRequestDate())
                .prType(prCommand.getPrType())
                .priority(priority)
                .requesterUnit(departmentCodeEPO)
                .requester(prCommand.getRequester())
                .buyer(prCommand.getBuyer())
                .state(prCommand.getState())
                .durationOfContract(prCommand.getDurationOfContract())
                .approvedDate(prCommand.getApprovedDate())
                .actor(prCommand.getActor())
                .financialSources(prCommand.getFinancialSources())
                .purpose(prCommand.getPurpose())
                .baseProposition(prCommand.getBaseProposition())
                .necessaryDocument(necessaryDocument)
                .estimatedAmount(prCommand.getEstimatedAmount())
                .estimatedApplyPlan(prCommand.getEstimatedApplyPlan())
                .estimatedReleasedNumber(prCommand.getEstimatedReleasedNumber())
                .estimator(prCommand.getEstimator())
                .costEstStatus(prCommand.getCostEstStatus())
                .costEstRequestCompleting(prCommand.getCostEstRequestCompleting())
                .costEstRequestReceiving(prCommand.getCostEstRequestReceiving())
                .costEstUpdate(prCommand.getCostEstUpdate())
                .exchangeRate(prCommand.getExchangeRate())
                .exchangeRateDate(prCommand.getExchangeRateDate())
                .remark(prCommand.getRemark())
                .totalBaseAmount(prCommand.getTotalBaseAmount())
                .preTaxTotal(prCommand.getPreTaxTotal())
                .logisticTaxCode(prCommand.getLogisticTaxCode())
                .logisticCostAmount(prCommand.getLogisticCostAmount())
                .taxPercentage(taxPercent)
                .taxTotal(prCommand.getTaxTotal())
                .generalTaxAmount(prCommand.getGeneralTaxAmount())
                .contractType(contractType)
                .createBy(actor)
                .costEstimateRefNo(prCommand.getCostEstimateRefNo())
                .costEstimateSigning(prCommand.getCostEstimateSigning())
                .currencyCode(prCommand.getCurrencyCode())
                .executedDatePC(prCommand.getExecutedDatePC())
                .departmentLeader(prCommand.getDepartmentLeader())
                .purchaseRequisitionCreateDate(prCommand.getPurchaseRequisitionCreateDate())
                .purchaseRequisitionUserCreateId(prCommand.getPurchaseRequisitionCreateUserId())
                .biddingPackageId(prCommand.getBiddingPackageId())
                .processState(Constants.NEW)
                .build();
        if (Constants.INDIRECT_ACTION.equals(source)) {
            pr.setProcessState(PurchaseRequisitionProcessEnum.NEW.getValue());
        }
        String costEstimateProcessing = determineCostEstimateProcessing(pr.getTotalBaseAmount(), null);
        pr.setCostEstimateProcessing(costEstimateProcessing);

        // create grantGroup
//        String groupCode = String.format("%s.%s.%s", "NULL", PurchaseRequisition.class.getSimpleName(), pr.getPrNumber());
//        HashMap<String, Object> grantGroupDto = new HashMap<>() {{
//            put("userId", actor);
//            put("code", groupCode);
//            put("type", "org");
//            put("name", pr.getPrNumber());
//        }};
//        JsonObject res = userService.createGroup(companyId, grantGroupDto);
//        if (res != null) {
//            pr.setGrantGroupId(res.getLong("id"));
//        }

        return purchaseRequisitionRepository.save(pr);
    }

    private String determineCostEstimateProcessing(BigDecimal totalBaseAmount, String currentCEProcessing) {
        if (totalBaseAmount == null) {
            return PrCostEstimateEnum.NO_NEED.getValue();
        }
        if (Constants.MIN_ESTIMATE_APPRAISAL_AMOUNT.compareTo(totalBaseAmount) > 0) {
            if (PrCostEstimateEnum.CANCEL.getValue().equals(currentCEProcessing)) {
                return currentCEProcessing;
            }
            return PrCostEstimateEnum.NO_NEED.getValue();
        } else {
            return PrCostEstimateEnum.PENDING.getValue();
        }
    }

    private String determinePriority(String priority) {
        if (PurchaseRequisitionPriorityEnum.URGENT.getValue().equals(priority)) {
            return PurchaseRequisitionPriorityEnum.URGENT.name();
        } else if (PurchaseRequisitionPriorityEnum.EMERGENCY.getValue().equals(priority)) {
            return PurchaseRequisitionPriorityEnum.EMERGENCY.name();
        } else if (PurchaseRequisitionPriorityEnum.NORMAL.getValue().equals(priority)) {
            return PurchaseRequisitionPriorityEnum.NORMAL.name();
        }
        LOGGER.info("Invalid priority: '{}'" + priority);
        return priority;
    }

    private String concatNecessaryDocument(String necessaryDocument) {
        if (StringUtils.isEmpty(necessaryDocument)) {
            return null;
        }
        JsonObject object = new JsonObject(necessaryDocument);
        String certificateOfOrigin = object.getString("certificateOfOrgin");
        String letterOfGuarantee = object.getString("letterOfGuarantee");
        String manufCertOfConformance = object.getString("manufCertOfConformance");
        String materialTestCert = object.getString("materialTestCert");
        String others = object.getString("others");
        String finalNecessaryDocument = "";
        if (Constants.CHECKED_DOCUMENT.equalsIgnoreCase(certificateOfOrigin)) {
            finalNecessaryDocument = StringUtils.isEmpty(finalNecessaryDocument)
                    ? PurchaseRequisitionDocumentEnum.CERTIFICATE_OF_ORIGIN.getValue()
                    : finalNecessaryDocument + "," + PurchaseRequisitionDocumentEnum.CERTIFICATE_OF_ORIGIN.getValue();
        }
        if (Constants.CHECKED_DOCUMENT.equalsIgnoreCase(letterOfGuarantee)) {
            finalNecessaryDocument = StringUtils.isEmpty(finalNecessaryDocument)
                    ? PurchaseRequisitionDocumentEnum.LETTER_OF_GUARANTEE.getValue()
                    : finalNecessaryDocument + "," + PurchaseRequisitionDocumentEnum.LETTER_OF_GUARANTEE.getValue();
        }
        if (Constants.CHECKED_DOCUMENT.equalsIgnoreCase(manufCertOfConformance)) {
            finalNecessaryDocument = StringUtils.isEmpty(finalNecessaryDocument) ?
                    PurchaseRequisitionDocumentEnum.MANUL_CERT_OF_CONFORMANCE.getValue()
                    : finalNecessaryDocument + "," + PurchaseRequisitionDocumentEnum.MANUL_CERT_OF_CONFORMANCE.getValue();
        }
        if (Constants.CHECKED_DOCUMENT.equalsIgnoreCase(materialTestCert)) {
            finalNecessaryDocument = StringUtils.isEmpty(finalNecessaryDocument) ?
                    PurchaseRequisitionDocumentEnum.MATERIAL_TEST_CERT.getValue()
                    : finalNecessaryDocument + "," + PurchaseRequisitionDocumentEnum.MATERIAL_TEST_CERT.getValue();
        }
        if (Constants.CHECKED_DOCUMENT.equalsIgnoreCase(others)) {
            finalNecessaryDocument = StringUtils.isEmpty(finalNecessaryDocument) ?
                    PurchaseRequisitionDocumentEnum.OTHER.getValue()
                    : finalNecessaryDocument + "," + PurchaseRequisitionDocumentEnum.OTHER.getValue();
        }
        return finalNecessaryDocument;
    }

    private String determineContractType(String contractType) {
        if (StringUtils.isEmpty(contractType)) {
            return contractType;
        }
        String result = contractType;
        switch (contractType) {
            case Constants.LUMP_SUM_CONTRACT_CODE:
                result = ContractTypeEnum.LUMP_SUM_CONTRACT.name();
                break;
            case Constants.UNIT_RATE_CONTRACT_CODE:
                result = ContractTypeEnum.UNIT_RATE_CONTRACT.name();
                break;
            case Constants.FIXED_PRICE_CONTRACT_CODE:
                result = ContractTypeEnum.FIXED_PRICE_CONTRACT.name();
                break;
            case Constants.FRAMEWORK_CONTRACT_CODE:
                result = ContractTypeEnum.FRAMEWORK_CONTRACT.name();
                break;
        }
        LOGGER.info("Invalid contract type: {}", contractType);
        return result;
    }

    private void updateAfterPullRfq(PurchaseRequisition purchaseRequisition) {
        if (purchaseRequisition.getProcessState() == null) {
            purchaseRequisition.setProcessState(PurchaseRequisitionProcessEnum.NEW.getValue());
        } else {
            if ((!PurchaseRequisitionProcessEnum.COMPLETE.getValue().equals(purchaseRequisition.getProcessState()))
            && (!PurchaseRequisitionProcessEnum.NEW.getValue().equals(purchaseRequisition.getProcessState()))) {
                return;
            }
            purchaseRequisition.setProcessState(PurchaseRequisitionProcessEnum.PROCESSING.getValue());
        }
        purchaseRequisitionRepository.save(purchaseRequisition);
    }

    @Transactional
    public void updateAfterSendRFQ(Long companyId, String prNumber) {
        Optional<PurchaseRequisition> purchaseRequisitionOptional = purchaseRequisitionRepository.findByCompanyIdAndPrNumber
                (companyId, prNumber);
        if (purchaseRequisitionOptional.isEmpty()) {
            throw new BusinessException("pr_not_found");
        }
        PurchaseRequisition pr = purchaseRequisitionOptional.get();
        pr.setProcessState(PurchaseRequisitionProcessEnum.PROCESSING.getValue());
        purchaseRequisitionRepository.save(pr);
    }

    @Transactional
    public void updateAfterReceivingQuotation(Long companyId, String biddingPackageId) {
        Optional<PurchaseRequisition> purchaseRequisitionOptional = purchaseRequisitionRepository.findByCompanyIdAndBiddingPackageId(companyId, biddingPackageId);
        if (purchaseRequisitionOptional.isEmpty()) {
            throw new BusinessException("pr_not_found");
        }
        PurchaseRequisition pr = purchaseRequisitionOptional.get();
        pr.setProcessState(PurchaseRequisitionProcessEnum.COMPLETE.getValue());
        purchaseRequisitionRepository.save(pr);
    }

    @Transactional
    public void updateStateAfterCreateUpdateBp(Long companyId, Set<String> prNumbers, Set<String> itemIdsInBP) {
        List<PurchaseRequisition> purchaseRequisitions = purchaseRequisitionRepository.findByCompanyIdAndPrNumberIn(
                companyId, prNumbers);

        Instant now = Instant.now();
        Map<String, List<PurchaseRequisitionItem>> map = new HashMap<>();

        List<String> prIds = purchaseRequisitions.stream().map(PurchaseRequisition::getId).collect(Collectors.toList());

        List<PurchaseRequisitionItem> purchaseRequisitionItems = purchaseRequisitionRepository.filterPrItemInBiddingPackage(companyId, prIds);
        if (purchaseRequisitionItems.isEmpty()) {
            if (itemIdsInBP.size() > 0) {
                purchaseRequisitionItems = purchaseRequisitionItemRepository.findByIdIn(itemIdsInBP);
            }
        }
//        case disable bidding package
        if (purchaseRequisitionItems.isEmpty()) {
            for (PurchaseRequisition pr : purchaseRequisitions) {
                pr.setState(PurchaseRequisitionStateEnum.PURCHASING.getValue());
                pr.setModifiedDate(now);
            }
            purchaseRequisitionRepository.saveAll(purchaseRequisitions);
        }

//        case update pr in bidding package
        for (PurchaseRequisitionItem item : purchaseRequisitionItems) {
            for (String prId : prIds) {
                if (item.getPurchaseRequisitionId().equals(prId)) {
                    if (!map.containsKey(prId)) {
                        map.put(prId, new ArrayList<>());
                    }
                    map.get(prId).add(item);
                }
            }
        }

//      update state of pr if pr has not pr item in active bidding package
        for (PurchaseRequisition pr : purchaseRequisitions) {
            if (!map.containsKey(pr.getId())) {
                pr.setState(PurchaseRequisitionStateEnum.PURCHASING.getValue());
                pr.setModifiedDate(now);
            }
        }

//        if pr have item line in bidding package (state != CANCEL) then update state of pr is PURCHASED
//        if pr does not have any item line in bidding package (state != CANCEL) then state of pr is PURCHASING
//        TODO need resolve case all item line in pr belong to bidding packages which they have state COMPLETE
//        TODO case pr had cancel in SAP
        for (Map.Entry<String, List<PurchaseRequisitionItem>> entry : map.entrySet()) {
            for (PurchaseRequisition pr : purchaseRequisitions) {
                if (entry.getKey().equals(pr.getId())) {
                    pr.setState(PurchaseRequisitionStateEnum.PURCHASED.getValue());
                    pr.setModifiedDate(now);
                }
            }
        }

        purchaseRequisitionRepository.saveAll(purchaseRequisitions);
    }

    @Transactional
    public void updateCostEstimateProcessV2(Long companyId, String costEstimateTeamState, Set<String> prNumbers) {
        List<PurchaseRequisition> purchaseRequisitions = purchaseRequisitionRepository.findByCompanyIdAndPrNumberIn
                (companyId, prNumbers);
        if (prNumbers.isEmpty()) {
            throw new BusinessException("all_pr_not_found");
        }
        Map<String, String> map = determineProcessByEstimateTeamV2(companyId, costEstimateTeamState, purchaseRequisitions);
        for (PurchaseRequisition pr : purchaseRequisitions) {
            for (Map.Entry<String, String> entry : map.entrySet()) {
                if (pr.getPrNumber().equals(entry.getKey()) && !StringUtils.isEmpty(entry.getValue())) {
                    pr.setCostEstimateProcessing(entry.getValue());
                    pr.setModifiedDate(Instant.now());
                }
            }
        }
        purchaseRequisitionRepository.saveAll(purchaseRequisitions);
    }

    @Transactional
    public PurchaseRequisition updateProcessByEstimateAppraisal(Long companyId, String estimateAppraisalState, String prNumber) {
        Optional<PurchaseRequisition> purchaseRequisitionOptional = purchaseRequisitionRepository.findByCompanyIdAndPrNumber
                (companyId, prNumber);
        if (purchaseRequisitionOptional.isEmpty()) {
            throw new BusinessException("pr_not_found");
        }
        PurchaseRequisition pr = purchaseRequisitionOptional.get();

        List<PolicyAndDeployDto> policyAndDeployDtos = deploymentTeamService.getNewestTeam(companyId, Set.of(prNumber));
        if (policyAndDeployDtos.isEmpty()) {
            pr.setCostEstimateProcessing(PrCostEstimateEnum.PENDING.getValue());
            pr.setModifiedDate(Instant.now());
            return purchaseRequisitionRepository.save(pr);
        }
        PolicyAndDeployDto firstPolicyAndDeploy = policyAndDeployDtos.get(0);
        String costEstProcessState = determineCostEstimateProcess(firstPolicyAndDeploy.getState(), estimateAppraisalState, pr);
        if (!StringUtils.isEmpty(costEstProcessState)) {
            pr.setCostEstimateProcessing(costEstProcessState);
            pr.setModifiedDate(Instant.now());
            return purchaseRequisitionRepository.save(pr);
        }
        return pr;
    }

    //@Transactional(readOnly = true)
    public List<PurchaseRequisitionDto> findPrRelateBiddingPackage(Long companyId, String actorId, String biddingPackageCode) {
        BiddingPackageDto biddingPackage = biddingPackageService.findOne(companyId, biddingPackageCode);
        Set<String> prNumbers = Arrays.asList(biddingPackage.getPrNumbers().split(",")).stream().collect(Collectors.toSet());
        return filterByPrNumbers(companyId, actorId, prNumbers);
    }

    private Map<String, String> determineProcessByEstimateTeamV2(Long companyId, String costEstimateTeamState,
                                                                 List<PurchaseRequisition> purchaseRequisitions) {
        Map<String, String> result = new HashMap<>();
        if (Constants.REMOVED_ESTIMATE_TEAM.equals(costEstimateTeamState)) {
            for (PurchaseRequisition pr : purchaseRequisitions) {
                result.put(pr.getPrNumber(), PrCostEstimateEnum.PENDING.getValue());
            }
            return result;
        }

//        if estimate team has state equal CANCELED_EOFFICE then retrieve state of before estimate team
//        if before one is null then default value state is PENDING
        List<String> prNumbers = purchaseRequisitions.stream()
                .map(PurchaseRequisition::getPrNumber)
                .collect(Collectors.toList());
        if (Constants.CANCELED_EOFFICE.equals(costEstimateTeamState)) {
            List<PolicyAndDeployDto> policyAndDeployDtos = deploymentTeamService.getNewestTeam
                    (companyId, new HashSet<>(prNumbers));
            if (policyAndDeployDtos.isEmpty()) {
                for (PurchaseRequisition pr : purchaseRequisitions) {
                    result.put(pr.getPrNumber(), PrCostEstimateEnum.PENDING.getValue());
                }
                return result;
            }

            for (PolicyAndDeployDto item : policyAndDeployDtos) {
                for (PurchaseRequisition pr : purchaseRequisitions) {
                    if (pr.getPrNumber().equals(item.getPrNumber())) {
                        String costEstimateProcess = determineCostEstimateProcess(item.getState(), null, pr);
                        result.put(pr.getPrNumber(), costEstimateProcess);
                    }
                }
            }
            return result;
        }

        Map<String, EstimateAppraisal> map = estimateAppraisalService.findActiveEstimateAppraisalV2
                (companyId, null, prNumbers);
        if (map.isEmpty()) {
            for (PurchaseRequisition pr : purchaseRequisitions) {
                map.put(pr.getPrNumber(), null);
            }
        }

        for (PurchaseRequisition item : purchaseRequisitions) {
            for (Map.Entry<String, EstimateAppraisal> entry : map.entrySet()) {
                if (entry.getKey().equals(item.getPrNumber())) {
                    String estimateAppraisalState = entry.getValue() != null ? entry.getValue().getState() : null;
                    String costEstimateProcess = determineCostEstimateProcess(costEstimateTeamState, estimateAppraisalState, item);
                    result.put(item.getPrNumber(), costEstimateProcess);
                }
            }
        }
        return result;
    }

    /*
     *   costEstimateTeamState cost estimate team state
     *   estimateAppraisalState estimate appraisal state
     */
    private String determineCostEstimateProcess(String costEstimateTeamState,
                                                String estimateAppraisalState,
                                                PurchaseRequisition pr) {
        List<String> estimateAppraisalTeamStates = List.of("NEW", "PENDING", "RETRIEVE", "REJECT");
        if (estimateAppraisalTeamStates.contains(costEstimateTeamState)) {
            return PrCostEstimateEnum.CREATING.getValue();
        }

        if ("APPROVED".equals(costEstimateTeamState)) {
//            if estimate appraisal of pr is not exists
            if (StringUtils.isEmpty(estimateAppraisalState)) {
                return PrCostEstimateEnum.CREATED.getValue();
            }

//            if estimate appraisal of or is already exists
            List<String> estimateAppraisalStates = List.of(
                    EstimateAppraisalEnum.NEW.getValue(),
                    EstimateAppraisalEnum.REJECTED.getValue(),
                    EstimateAppraisalEnum.PENDING.getValue(),
                    EstimateAppraisalEnum.RECALL.getValue(),
                    EstimateAppraisalEnum.CANCELED.getValue());

            if (estimateAppraisalStates.contains(estimateAppraisalState)) {
                return PrCostEstimateEnum.ESTIMATING.getValue();
            }

            if (EstimateAppraisalEnum.REWORK.getValue().equals(estimateAppraisalState)
                    && Constants.MIN_ESTIMATE_APPRAISAL_AMOUNT.compareTo(pr.getTotalBaseAmount()) <= 0) {
                return PrCostEstimateEnum.ESTIMATED_REWORK.getValue();
            } else if (Constants.MIN_ESTIMATE_APPRAISAL_AMOUNT.compareTo(pr.getTotalBaseAmount()) > 0) {
                return PrCostEstimateEnum.CANCEL.getValue();
            }

            if (EstimateAppraisalEnum.APPROVED.getValue().equals(estimateAppraisalState)) {
                return PrCostEstimateEnum.ESTIMATED_VALID.getValue();
            }
        }
        return null;
    }

    public Object updateBuyerForPR(Long companyId, Object cmd) {
        HashMap<String, Object> data = MapperUtils.map(cmd, HashMap.class);
        String prNumber = (String) data.getOrDefault("prNumber", null);

        if (prNumber == null) {
            Log.error("PurchaseRequisition prNumber not found");
            return null;
        }

        PurchaseRequisition purchaseRequisition = purchaseRequisitionRepository.findByCompanyIdAndPrNumber(companyId, prNumber).orElse(null);

        if (purchaseRequisition == null) {
            Log.error("PurchaseRequisition not found");
            return null;
        }

        Set<String> members = new HashSet<>();
        members.add(purchaseRequisition.getBuyer());
        if (purchaseRequisition.getRequester() != null)
            members.add(purchaseRequisition.getRequester());
        if (purchaseRequisition.getDepartmentLeader() != null)
            members.add(purchaseRequisition.getDepartmentLeader());

        members.forEach(empCode -> {
            HashMap res = employeeExternService.getDetailByCode(companyId, empCode);
            if (res != null) {
                String email = (String) res.getOrDefault("email", null);
                String userId = (String) res.getOrDefault("userId", null);
                if (email != null) {
                    if (empCode.equals(purchaseRequisition.getBuyer())) {
                        purchaseRequisition.setBuyerEmail(email);
                        purchaseRequisition.setBuyerUid(userId);
                    }
                    if (empCode.equals(purchaseRequisition.getRequester())) {
                        purchaseRequisition.setRequesterEmail(email);
                        purchaseRequisition.setRequesterUid(userId);
                    }
                    if (empCode.equals(purchaseRequisition.getDepartmentLeader())) {
                        purchaseRequisition.setDepartmentLeaderEmail(email);
                        purchaseRequisition.setDepartmentLeaderUid(userId);
                    }
                }
            }
        });

        PurchaseRequisition newPurchaseRequisition = purchaseRequisitionRepository.save(purchaseRequisition);

        grantUserAndOrg(companyId, null, newPurchaseRequisition.getPrNumber());

        // create check list for buyer
//        CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
//                .type(CheckListTypeEnum.CHECK_LIST_TYPE_20.getValue())
//                .refType(PurchaseRequisition.class.getSimpleName())
//                .refId(newPurchaseRequisition.getPrNumber())
//                .payload(CheckListPayloadDto.builder()
//                        .type(PurchaseRequisition.class.getSimpleName())
//                        .code(newPurchaseRequisition.getDivisionRefNo())
//                        .number(newPurchaseRequisition.getPrNumber())
//                        .name(newPurchaseRequisition.getName())
//                        .build()
//                )
//                .requireDone(Constants.REQUIRE_ALL)
//                .masterUid(newPurchaseRequisition.getBuyerUid())
//                .title("Tạo gói thầu")
//                .involve(List.of(newPurchaseRequisition.getBuyerUid()))
//                .priority(newPurchaseRequisition.getPriority())
//                .build();
//        applicationEventPublisher.publishEvent(new AsyncCreateCheckListEvent(this, companyId, 0, null, createCheckListDto));

        return newPurchaseRequisition;
    }

    public Object updateAllBuyerForPR(Long companyId) {
        List<PurchaseRequisition> purchaseRequisitions = purchaseRequisitionRepository.findByCompanyId(companyId);
        purchaseRequisitions.forEach(purchaseRequisition -> {
            if (purchaseRequisition.getBuyerUid() == null || purchaseRequisition.getRequesterUid() == null
                    || purchaseRequisition.getDepartmentLeaderUid() == null) {

                Set<String> members = new HashSet<>();

                members.add(purchaseRequisition.getBuyer());

                if (purchaseRequisition.getRequester() != null)
                    members.add(purchaseRequisition.getRequester());

                if (purchaseRequisition.getDepartmentLeader() != null)
                    members.add(purchaseRequisition.getDepartmentLeader());

                List<String> orgs = new ArrayList<>();

                members.forEach(empCode -> {
                    HashMap res = employeeExternService.getDetailByCode(companyId, empCode);
                    if (res != null) {
                        String email = (String) res.getOrDefault("email", null);
                        String userId = (String) res.getOrDefault("userId", null);
                        String orgCode = (String) res.getOrDefault("orgCode", null);
                        if (email != null) {
                            if (empCode.equals(purchaseRequisition.getBuyer())) {
                                purchaseRequisition.setBuyerEmail(email);
                                purchaseRequisition.setBuyerUid(userId);
                            }
                            if (empCode.equals(purchaseRequisition.getRequester())) {
                                purchaseRequisition.setRequesterEmail(email);
                                purchaseRequisition.setRequesterUid(userId);
                            }
                            if (empCode.equals(purchaseRequisition.getDepartmentLeader())) {
                                purchaseRequisition.setDepartmentLeaderEmail(email);
                                purchaseRequisition.setDepartmentLeaderUid(userId);
                            }
                        }
                        if (orgCode != null) {
                            orgs.add(String.format("/%s/", orgCode));
                        }
                    }
                });
                purchaseRequisitionRepository.save(purchaseRequisition);

                grantUserAndOrg(companyId, null, purchaseRequisition.getPrNumber());
            }
        });
        return null;
    }

    public void revert(Long companyId, String biddingPackageCode, List<String> prNumbers) {
        prNumbers.forEach(prNumber -> {
            Boolean exist = checkPRInBiddingPackage(companyId, prNumber, biddingPackageCode);
            if (!exist) {
                // revert PR
                PurchaseRequisition purchaseRequisition = purchaseRequisitionRepository.findByCompanyIdAndPrNumber(companyId, prNumber).orElse(null);
                if (purchaseRequisition != null) {
                    //@@@cập nhật lại trạng thái PR nếu chưa được sử dụng ở đâu hoặc gói thầu có sử dụng bị hủy hết
                    if (!purchaseRequisition.getState().equals(PurchaseRequisitionStateEnum.PURCHASING.getValue())) {
                        purchaseRequisition.setState(PurchaseRequisitionStateEnum.PURCHASING.getValue());
                        purchaseRequisitionRepository.save(purchaseRequisition);
                    }
                }
            }
        });
    }

    // grant permission
    public PurchaseRequisition grantUserAndOrg(Long companyId, String biddingPackageCode, String prNumber) {
        PurchaseRequisition purchaseRequisition = purchaseRequisitionRepository.findByCompanyIdAndPrNumber(companyId, prNumber).orElse(null);
        if (purchaseRequisition != null) {
            Set<String> members = new HashSet<>();
            members.add(purchaseRequisition.getBuyer());

            if (purchaseRequisition.getRequester() != null)
                members.add(purchaseRequisition.getRequester());

            if (purchaseRequisition.getDepartmentLeader() != null)
                members.add(purchaseRequisition.getDepartmentLeader());

            List<String> orgs = new ArrayList<>();
            members.forEach(empCode -> {
                HashMap res = employeeExternService.getDetailByCode(companyId, empCode);
                if (res != null) {
                    String userId = (String) res.getOrDefault("userId", null);
                    String orgCode = (String) res.getOrDefault("orgCode", null);
                    if (orgCode != null) {
                        orgs.add(String.format("/%s/", orgCode));
                    }
                    if (userId != null) {
                        ShareCreateCommand cmd = ShareCreateCommand.builder()
                                .refType(PurchaseRequisition.class.getSimpleName())
                                .refId(prNumber)
                                .biddingPackageCode(biddingPackageCode)
                                .grantType("User")
                                .grantId(userId)
                                .access(List.of(Constants.SHARE_ACCESS_OWNER))
                                .build();
                        StaticContextAccessor.getBean(ShareService.class).updateOrCreate(companyId, "system", cmd);
                    }
                }
            });

            // make share
            ShareCreatesCommand cmd = ShareCreatesCommand.builder()
                    .refType(PurchaseRequisition.class.getSimpleName())
                    .refId(prNumber)
                    .biddingPackageCode(biddingPackageCode)
                    .grantType("Org")
                    .grantIds(orgs)
                    .access(List.of(Constants.SHARE_ACCESS_READ))
                    .build();
            StaticContextAccessor.getBean(ShareService.class).grantData(companyId, "system", cmd);
        }

        return purchaseRequisition;
    }

    public void grantPermissionForMemberByPolicy(Long companyId, Long policyAndDeployId, String prNumber) {
        List<PolicyDeployAndTeam> teams = StaticContextAccessor.getBean(DeploymentTeamRepository.class)
                .getAllByPolicyAndPr(policyAndDeployId, Set.of(prNumber));

        if (teams.isEmpty()) return;

        List<String> userIds = new ArrayList<>();
        List<String> memberEmails = teams.stream().map(PolicyDeployAndTeam::getEmail).collect(Collectors.toList());

        List<UserInfoDto> userInfoDtos = userExternService.getUserInfoByUserNames(companyId, memberEmails);

        teams.forEach(member -> {
            userInfoDtos.forEach(userInfoDto -> {
                if (member.getEmail().equals(userInfoDto.getUsername())) {
                    userIds.add(userInfoDto.getId());
                }
            });
        });

        if (!userIds.isEmpty()) {
            ShareCreatesCommand cmd = ShareCreatesCommand.builder()
                    .refType(PurchaseRequisition.class.getSimpleName())
                    .refId(prNumber)
                    .biddingPackageCode(null)
                    .grantType("User")
                    .grantIds(new ArrayList<>(userIds))
                    .access(List.of(Constants.SHARE_ACCESS_READ))
                    .build();
            StaticContextAccessor.getBean(ShareService.class).grantData(companyId, "system", cmd);
        }
    }

    public Object updateBiddingPackageCodeToPr(Long companyId, List<String> prNumbers) {
        HashMap res = new HashMap<>();

        int maxPage = 40;
        for (int i = 0; i <= 40; i++) {
            int pageSize = 50;

            if (i >= maxPage) break;

            List<PurchaseRequisition> purchaseRequisitions;
            List<PurchaseRequisition> updatePurchaseRequisitions = new ArrayList<>();

            if (prNumbers.isEmpty()) {
                Pageable pageable = PageRequest.of(i, pageSize, Sort.by(Sort.Direction.DESC, "createDate"));

                Page<PurchaseRequisition> page = purchaseRequisitionRepository.findByCompanyId(companyId, pageable);

                maxPage = page.getTotalPages();

                purchaseRequisitions = page.getContent();
            } else {
                purchaseRequisitions = purchaseRequisitionRepository.findByCompanyIdAndPrNumberIn(companyId, new HashSet<>(prNumbers));
                maxPage = 0;
            }

            if (purchaseRequisitions.isEmpty()) {
                return res;
            }

            for (PurchaseRequisition purchaseRequisition : purchaseRequisitions) {
                List<String> biddingPackageCodes = StaticContextAccessor.getBean(BiddingPackageRepository.class).getCodeByPr(
                        companyId, purchaseRequisition.getPrNumber());
                if (biddingPackageCodes.isEmpty()) continue;
                purchaseRequisition.setBiddingPackageCodes(StringFormat.convertToString(biddingPackageCodes, ";"));
                updatePurchaseRequisitions.add(purchaseRequisition);
                res.put(purchaseRequisition.getPrNumber(), biddingPackageCodes);
            }

            if (updatePurchaseRequisitions.isEmpty()) continue;

            purchaseRequisitionRepository.saveAll(updatePurchaseRequisitions);

        }

        return res;
    }

    public Object updateCostEstimateRefNo(Long cid, String uid, String id, CostEstimateSigningCommand command) {
        Optional<PurchaseRequisition> purchaseRequisitionOptional = purchaseRequisitionRepository.findById(id);

        if (purchaseRequisitionOptional.isEmpty()) {
            throw new BusinessException("cannot update");
        }
        PurchaseRequisition pr = purchaseRequisitionOptional.get();
        pr.setCostEstimateRefNo(command.getCostEstimateRefNo());
        pr.setCostEstimateSigning(command.getCostEstimateSigning());
        purchaseRequisitionRepository.save(pr);
        return true;
    }

    public Object changeBuyer(Long companyId, String code, EmployeesCommand employee) {
        List<PurchaseRequisition> purchaseRequisitions = purchaseRequisitionRepository.findByCompanyIdAndBiddingPackageCode(
                companyId, code);

        if (purchaseRequisitions.isEmpty()) return null;

        purchaseRequisitions.forEach(item -> {
            item.setBuyer(employee.getCode());
            item.setBuyerEmail(employee.getEmail());
            item.setCreateBy(employee.getUserId());
            item.setBuyerUid(employee.getUserId());
        });

        return purchaseRequisitionRepository.saveAll(purchaseRequisitions);
    }

    //New
    public PurchaseRequisitionDto create(PurchaseRequisitionDto payload, String userId, Long companyId) throws Exception {

        boolean exists = purchaseRequisitionRepository.existsByBiddingPackageIdAndCompanyId(payload.getBiddingPackageId(), companyId);
        if (exists) {
            throw new Exception("Purchase Requisition with Package Code"+ payload.getBiddingPackageCode()+" already exists");
        }
        var purchaseRequisition = new PurchaseRequisition();
        purchaseRequisition = MapperUtils.map(payload, purchaseRequisition);
        purchaseRequisition.setStatus(Constants.ENTITY_ACTIVE);
        purchaseRequisition.setCreateBy(userId);
        purchaseRequisition.setCompanyId(companyId);
        purchaseRequisition.setUpdateBy(userId);
        purchaseRequisition.setProcessState(Constants.NEW);
        var entity = purchaseRequisitionRepository.save(purchaseRequisition);

        return purchaseRequisition.toDto(entity);
    }

    public String update(PurchaseRequisitionDto payload, String userId, Long companyId) {
        var purchaseRequisition = purchaseRequisitionRepository.findById(payload.getId()).orElseThrow(
                () -> new RuntimeException("Purchase Requisition not found with id: " + payload.getId())
        );

        // Kiểm tra xem biddingPackageId đã tồn tại chưa (trừ chính nó ra)
        if (payload.getBiddingPackageId() != null) {
            boolean exists = purchaseRequisitionRepository.existsByBiddingPackageIdAndIdNot(
                    payload.getBiddingPackageId(), payload.getId());
            if (exists) {
                throw new RuntimeException("Bidding package ID already exists: " + payload.getBiddingPackageId());
            }
        }

        String biddingPackageId = purchaseRequisition.getBiddingPackageId();

        MapperUtils.mapIgnoreNull(payload , purchaseRequisition);
        purchaseRequisition.setUpdateBy(userId);
        purchaseRequisition.setPurchaseRequisitionUserCreateId(payload.getPurchaseRequisitionCreateUserId());
        purchaseRequisitionRepository.save(purchaseRequisition);

        //if update biddingPackage
        if(!biddingPackageId.equalsIgnoreCase(purchaseRequisition.getBiddingPackageId())){
            //update rfq
            var listRfq = requestForQuotationRepository.findByBiddingPackageId(biddingPackageId);
            for (var rfq : listRfq) {
                rfq.setBiddingPackageId(purchaseRequisition.getBiddingPackageId());
                rfq.setUpdateBy(userId);
            }
            requestForQuotationRepository.saveAll(listRfq);

            //update rfqItem
            var listRfqItem = requestForQuotationItemRepository.findByBiddingPackageId(biddingPackageId);
            for (var rfqitem : listRfqItem) {
                rfqitem.setBiddingPackageId(purchaseRequisition.getBiddingPackageId());
                rfqitem.setUpdateBy(userId);
            }
            requestForQuotationItemRepository.saveAll(listRfqItem);
        }
        return "Success";
    }

    @Transactional
    public PurchaseRequisitionDto create(Long companyId, String actor, PurchaseRequisitionCreateCommand command) throws Exception {
        PRCreateCommand prCommand = command.getPrCommand();

        boolean exists = purchaseRequisitionRepository.existsByBiddingPackageIdAndCompanyId(prCommand.getBiddingPackageId(), companyId);
        if (exists) {
            throw new Exception("Gói thầu đã tồn tại yêu cầu chào giá. Vui lòng kiểm tra lại thông tin!");
        }
        PurchaseRequisition pr = new PurchaseRequisition();
//        MapperUtils.map(prCommand, pr);
        pr.setBiddingPackageId(prCommand.getBiddingPackageId());
        pr.setPurchaseRequisitionUserCreateId(prCommand.getPurchaseRequisitionCreateUserId());
        pr.setPurchaseRequisitionCreateDate(prCommand.getPurchaseRequisitionCreateDate());
        pr.setCreateBy(actor);
        pr.setUpdateBy(actor);
        pr.setStatus(Constants.ENTITY_ACTIVE);
        pr.setState(Constants.NEW);
        pr.setCompanyId(companyId);
        pr.setProcessState(Constants.NEW);
        pr.setPurchaseRequisitionUserCreateId(prCommand.getPurchaseRequisitionCreateUserId());
        purchaseRequisitionRepository.save(pr);
        return MapperUtils.map(pr, PurchaseRequisitionDto.class);
    }

}
