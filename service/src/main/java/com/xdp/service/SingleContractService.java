package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.google.gson.Gson;
import com.xdp.command.*;
import com.xdp.dto.*;
import com.xdp.ebiddinglib.utils.enums.BiddingTypeCodeEnum;
import com.xdp.event.*;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.CompareUtil;

import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.MapUtils;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.*;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;

import java.math.BigDecimal;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class SingleContractService extends BaseService<SingleContract, Long, SingleContractRepository> {
    private static final Logger LOGGER = LoggerFactory.getLogger(SingleContractService.class);
    @Value("${nspace.application:bidding-service}")
    public String applicationName;
    private final PushToSap push;
    private final SingleContractItemRepository singleContractItemRepository;
    private final SingleContractDecisionRepository singleContractDecisionRepository;

    private final StateService stateService;
    private final BiddingPackageService biddingPackageService;
    private final BiddingPackageItemService biddingPackageItemService;
    private final PurchaseRequisitionService pr;
    private final ProcurementRequestService procurementRequestService;
    private final VendorSelectionPlanService vendorSelectionPlanService;
    private final BiddingPackageItemRepository biddingPackageItemRepository;
    private final BiddingPackageRepository biddingPackageRepository;
    private final NegotiationContractReportService nego;
    private final PushToSap request;
    private final ObjectMapper mapper;
    private final PermissionService permissionService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final EventService eventService;
    private final DeploymentTeamRepository deploymentTeamRepository;
    private final WorkflowService workflowService;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;

    @Autowired
    ApplicationEventPublisher publisher;

    @Value("${nspace.database:ebidding_service}")
    public String database;

    @Value("${nspace.schema:ebidding_service}")
    public String schema;

    @Value("${spring.datasource.url:ebidding_service}")
    public String url;

    @Value("${spring.datasource.username:ebidding_service}")
    public String username;

    @Value("${spring.datasource.password:ebidding_service}")
    public String password;

    @Value("${nspace.syncErrorPoMails:{}}")
    public String syncErrorPoMails;

    private List<String> syncPoMails;

    public SingleContractService(SingleContractRepository repository, PushToSap push,
                                 SingleContractItemRepository singleContractItemRepository, SingleContractDecisionRepository singleContractDecisionRepository, StateService stateService,
                                 BiddingPackageService biddingPackageService,
                                 BiddingPackageItemService biddingPackageItemService, PurchaseRequisitionService pr,
                                 VendorSelectionPlanService vendorSelectionPlanService,
                                 BiddingPackageItemRepository biddingPackageItemRepository,
                                 BiddingPackageRepository biddingPackageRepository, NegotiationContractReportService nego,
                                 PushToSap request, ObjectMapper mapper, PermissionService permissionService,
                                 ApplicationEventPublisher applicationEventPublisher, EventService eventService,
                                 ProcurementRequestService procurementRequestService,
                                 DeploymentTeamRepository deploymentTeamRepository, WorkflowService workflowService, DataProcessAutoCallRepo dataProcessAutoCallRepo, List<String> syncPoMails) {
        super(repository);
        this.push = push;
        this.singleContractItemRepository = singleContractItemRepository;
        this.singleContractDecisionRepository = singleContractDecisionRepository;
        this.stateService = stateService;
        this.biddingPackageService = biddingPackageService;
        this.biddingPackageItemService = biddingPackageItemService;
        this.pr = pr;
        this.vendorSelectionPlanService = vendorSelectionPlanService;
        this.biddingPackageItemRepository = biddingPackageItemRepository;
        this.biddingPackageRepository = biddingPackageRepository;
        this.nego = nego;
        this.request = request;
        this.mapper = mapper;
        this.permissionService = permissionService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.eventService = eventService;
        this.deploymentTeamRepository = deploymentTeamRepository;
        this.workflowService = workflowService;
        this.dataProcessAutoCallRepo = dataProcessAutoCallRepo;
        this.procurementRequestService = procurementRequestService;
        this.syncPoMails = syncPoMails;
    }

    @PostConstruct
    public void init() {
        JsonObject _syncErrorPoMails = new JsonObject(this.syncErrorPoMails);
        if (_syncErrorPoMails.containsKey("monitor")) {
            syncPoMails = Arrays.asList(_syncErrorPoMails.getString("monitor").split(","));
        } else syncPoMails = new ArrayList<>();
    }

    public SingleContract createContract(Long cid, String uid, SingleContractCommand command) {
        int count = 0;
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            Connection con = DriverManager.getConnection(url, username, password);
            Statement stmt = con.createStatement();
            String sql0 = "SELECT count(*) as total ";
            String sql1 = "from " + database + "." + schema + ".single_contract d " +
                    "where d.contract_number = '" + command.getContractNumber() + "' " +
                    "and d.company_id = '" + cid + "' " +
                    "and d.active = '" + true + "' ";
            String sql = sql0.concat(sql1);
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                count = rs.getInt("total");
            }
            con.close();
        } catch (Exception e) {
            System.out.println(e);
        }
        if (count > 0) {
            throw new BusinessException(BusinessCode.cannot_create_because_contract_number_existed);
        }
        List<SingleContract> check = repository.findByCompanyIdAndBiddingCodeAndActive(cid, command.getBiddingCode(), true);

        if (check.size() > 0) {
            if (!CompareUtil.compare(check.get(0).getOrderType(), command.getOrderType()) && !CompareUtil.compare(check.get(0).getContractType(), command.getContractType())) {
                throw new BusinessException(BusinessCode.cannot_create_because_contract_number_existed);
            }
        }

        StringBuilder partCode = new StringBuilder();
        if (!(command.getPartCode() == null || command.getPartCode().size() == 0)) {
            for (String a : command.getPartCode()) {
                partCode.append(a).append(";");
            }
        }

        SingleContract singleContract = SingleContract.builder()
                .companyId(cid)
                .createBy(uid)
                .contractNumber(command.getContractNumber())
                .contractName(command.getContractName())
                .biddingCode(command.getBiddingCode())
                .biddingName(command.getBiddingName())
                .biddingType(command.getBiddingType())
                .vendorSelectionMethod(command.getVendorSelectionMethod())
                .requestUnit(command.getRequestUnit())
                .biddingPrice(command.getBiddingPrice())
                .biddingCurrency(command.getBiddingCurrency())
                .orderType(command.getOrderType())
                .contractType(SingleContractTypeEnum.fromString(command.getContractType()).getValue())
                .warrantyPeriod(command.getWarrantyPeriod())
                .warrantyPeriodUnit(command.getWarrantyPeriodUnit())
                .effectiveDate(command.getEffectiveDate())
                .expirationDate(command.getExpirationDate())
                .note(command.getNote())

                .partCode(String.valueOf(partCode))
                .companyNameA(command.getCompanyNameA())
                .addressA(command.getAddressA())
                .pronounceA(command.getPronounceA())
                .representA(command.getRepresentA())
                .userNameA(command.getUserNameA())
                .roleA(command.getRoleA())
                .authorNumberA(command.getAuthorNumberA())
                .authorDateA(command.getAuthorDateA())
                .phoneNumberA(command.getPhoneNumberA())
                .faxA(command.getFaxA())
                .bankNumberA(command.getBankNumberA())
                .bankA(command.getBankA())
                .bankBranchA(command.getBankBranchA())
                .taxCodeA(command.getTaxCodeA())

                .companyNameB(command.getCompanyNameB())
                .companyCodeB(command.getCompanyCodeB())
                .addressB(command.getAddressB())
                .representB(command.getRepresentB())
                .roleB(command.getRoleB())
                .phoneNumberB(command.getPhoneNumberB())
                .faxB(command.getFaxB())
                .bankNumberB(command.getBankNumberB())
                .bankB(command.getBankB())
                .bankBranchB(command.getBankBranchB())
                .bankOwner(command.getBankOwner())
                .taxCodeB(command.getTaxCodeB())
                .bankAddressB(command.getBankAddressB())

                .jointName(command.getJointName())
                .companyNameJoint(command.getCompanyNameJoint())
                .addressJoint(command.getAddressJoint())
                .representJoint(command.getRepresentJoint())
                .roleJoint(command.getRoleJoint())
                .phoneNumberJoint(command.getPhoneNumberJoint())
                .faxJoint(command.getFaxJoint())
                .bankNumberJoint(command.getBankNumberJoint())
                .bankJoint(command.getBankJoint())
                .bankBranchJoint(command.getBankBranchJoint())
                .taxCodeJoint(command.getTaxCodeJoint())
                .bankAddressJoint(command.getBankAddressJoint())

                .guaranteeValidity(command.getGuaranteeValidity())
                .bidCoverValue(command.getBidCoverValue())
                .provisionalValue(command.getProvisionalValue())
                .processTime(command.getProcessTime())
                .processTimeUnit(command.getProcessTimeUnit())
                .currencyPay(command.getCurrencyPay())
                .paymentMethod(command.getPaymentMethod())
                .deliveryTime(command.getDeliveryTime())
                .deliveryUnit(command.getDeliveryUnit())
                .mileStone(command.getMileStone())
                .validContract(command.getValidContract())
                .validContractUnit(command.getValidContractUnit())
                .paymentTime(command.getPaymentTime())
                .warehouse(command.getWarehouse())
                .incontermType(command.getIncontermType())
                .incontermVersion(command.getIncontermVersion())
                .locationRecieve(command.getLocationRecieve())
                .contactWareHouse(command.getContactWareHouse())
                .needDocument(command.getNeedDocument())
                .vendorCode(command.getVendorCode())
                .relatedContractsId(command.getRelatedContractsId()) //new 20241030
                .referenceId(command.getReferenceId()) //new 20241030
                .purchaseRequestId(command.getPurchaseRequestId()) //new 20241030
                .contractState("NEW")
                .syncStatus("NOT_SYNC")
                .active(true)
                .emailA(command.getEmailA())
                .emailB(command.getEmailB())
                .authorNumberB(command.getAuthorNumberB())
                .authorDateB(command.getAuthorDateB())
                .deadlineSubmitContract(command.getDeadlineSubmitContract())
                .formContractPerformanceGuarantee(command.getFormContractPerformanceGuarantee())
                .validity(command.getValidity())
                .repaymentPeriod(command.getRepaymentPeriod())
                .requiredInspection(command.getRequiredInspection())
                .requiredInsurance(command.getRequiredInsurance())
                .requiredWarranty(command.getRequiredWarranty())
                .timeResolveDisputes(command.getTimeResolveDisputes())
                .disputeResolutionMechanism(command.getDisputeResolutionMechanism())
                .otherContent(command.getOtherContent())
                .build();
        if (command.getPaymentDetail() != null) {
            singleContract.setPaymentDetail(new Gson().toJson(command.getPaymentDetail()));
        }
        SingleContract result = repository.save(singleContract);

        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                SingleContract.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(result).getMap());
        workflowService.startRequest(RequestContext.of(cid, uid), result.getId(), entityName, entityName, result.getContractName(), variables);
        List<SingleContractItem> itemList = new ArrayList<>();
        for (SingleContractItem detail : command.getItems()) {
            SingleContractItem itemSave = MapperUtils.map(detail, SingleContractItem.class);
            itemSave.setWOdescription(detail.getWOdescription());
            itemSave.setCompanyId(cid);
            itemSave.setWOCode(detail.getWOCode());
            itemSave.setSingleContractId(result.getId());
            itemSave.setId(null);
            itemList.add(itemSave);
        }

        List<SingleContractDecision> decisionList = new ArrayList<>();
        for (SingleContractDecision detail : command.getDecisions()) {
            SingleContractDecision itemSave = MapperUtils.map(detail, SingleContractDecision.class);
            itemSave.setDecision(detail.getDecision());
            itemSave.setReleaseDate(detail.getReleaseDate());
            itemSave.setReleaseOffice(detail.getReleaseOffice());
            itemSave.setDecision(detail.getDecision());
            itemSave.setNumber(detail.getNumber());
            itemSave.setType(detail.getType());
            itemSave.setSingleContractId(result.getId());
            itemSave.setId(null);
            itemSave.setCompanyId(cid);
            itemSave.setStatus(Constants.ENTITY_ACTIVE);
            decisionList.add(itemSave);
        }

        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCodeAndStatus(singleContract.getBiddingCode(), Constants.ENTITY_ACTIVE);
        // Check list
        if (biddingPackageOptional.isPresent()) {
            CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                    .type(Objects.equals(biddingPackageOptional.get().getOverCostEstimate(), "UNDER_ESTIMATE_COST")
                            ? CheckListTypeEnum.CHECK_LIST_TYPE_350.getValue() : CheckListTypeEnum.CHECK_LIST_TYPE_490.getValue())
                    .refType(SingleContract.class.getSimpleName())
                    .refId(result.getBiddingCode())
                    .state(ObjectAssignStateEnum.COMPLETED.getValue())
                    .userId(result.getCreateBy())
                    .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                    .build();
            CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();

            createCheckListDto = CheckListCreateCommand.builder()
                    .biddingPackageCode(result.getBiddingCode())
                    .type(Objects.equals(biddingPackageOptional.get().getOverCostEstimate(), "UNDER_ESTIMATE_COST")
                            ? CheckListTypeEnum.CHECK_LIST_TYPE_390.getValue() : CheckListTypeEnum.CHECK_LIST_TYPE_520.getValue())
                    .refType(SingleContract.class.getSimpleName())
                    .refId(result.getBiddingCode())
                    .payload(CheckListPayloadDto.builder()
                            .type(BiddingPackage.class.getSimpleName())
                            .code(result.getBiddingCode())
                            .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(cid, singleContract.getBiddingCode()))
                            .build()
                    )
                    .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                    .masterUid(result.getCreateBy())
                    .title("Trình ký nhà thầu BBĐP và HĐ")
                    .involve(List.of(result.getCreateBy()))
                    .build();


            CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                    .completeCommand(completeCheckListDto)
                    .createCommand(createCheckListDto)
                    .build();

            applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, cid, 0, null, checkListCompleteAndCreateCommand));

        }
        singleContractItemRepository.saveAll(itemList);
        singleContractDecisionRepository.saveAll(decisionList);
        return result;
    }

    public SingleContract updateContract(Long cid, String uid, Long id, SingleContractCommand command) {

        Optional<SingleContract> check = repository.findById(id);
        SingleContract singleContract = check.get();

        StringBuilder partCode = new StringBuilder();
        if (!(command.getPartCode() == null || command.getPartCode().size() == 0)) {
            for (String a : command.getPartCode()) {
                partCode.append(a).append(";");
            }
        }

        singleContract.setUpdateBy(uid);
        singleContract.setContractNumber(command.getContractNumber());
        singleContract.setContractName(command.getContractName());
        singleContract.setBiddingCode(command.getBiddingCode());
        singleContract.setBiddingName(command.getBiddingName());
        singleContract.setBiddingPrice(command.getBiddingPrice());
        singleContract.setWarrantyPeriod(command.getWarrantyPeriod());
        singleContract.setWarrantyPeriodUnit(command.getWarrantyPeriodUnit());
        singleContract.setEffectiveDate(command.getEffectiveDate());
        singleContract.setExpirationDate(command.getExpirationDate());
        singleContract.setNote(command.getNote());
        singleContract.setRequestUnit(command.getRequestUnit());

        singleContract.setPartCode(String.valueOf(partCode));
        singleContract.setCompanyNameA(command.getCompanyNameA());
        singleContract.setAddressA(command.getAddressA());
        singleContract.setPronounceA(command.getPronounceA());
        singleContract.setRepresentA(command.getRepresentA());
        singleContract.setRoleA(command.getRoleA());
        singleContract.setAuthorNumberA(command.getAuthorNumberA());
        singleContract.setAuthorDateA(command.getAuthorDateA());
        singleContract.setPhoneNumberA(command.getPhoneNumberA());
        singleContract.setUserNameA(command.getUserNameA());
        singleContract.setFaxA(command.getFaxA());
        singleContract.setBankNumberA(command.getBankNumberA());
        singleContract.setBankA(command.getBankA());
        singleContract.setBankBranchA(command.getBankBranchA());
        singleContract.setTaxCodeA(command.getTaxCodeA());

        singleContract.setCompanyNameB(command.getCompanyNameB());
        singleContract.setCompanyCodeB(command.getCompanyCodeB());
        singleContract.setAddressB(command.getAddressB());
        singleContract.setRepresentB(command.getRepresentB());
        singleContract.setRoleB(command.getRoleB());
        singleContract.setPhoneNumberB(command.getPhoneNumberB());
        singleContract.setFaxB(command.getFaxB());
        singleContract.setBankNumberB(command.getBankNumberB());
        singleContract.setBankB(command.getBankB());
        singleContract.setBankBranchB(command.getBankBranchB());
        singleContract.setBankBranchB(command.getBankOwner());
        singleContract.setTaxCodeB(command.getTaxCodeB());

        singleContract.setJointName(command.getJointName());
        singleContract.setCompanyNameJoint(command.getCompanyNameJoint());
        singleContract.setAddressJoint(command.getAddressJoint());
        singleContract.setRepresentJoint(command.getRepresentJoint());
        singleContract.setRoleJoint(command.getRoleJoint());
        singleContract.setPhoneNumberJoint(command.getPhoneNumberJoint());
        singleContract.setFaxJoint(command.getFaxJoint());
        singleContract.setBankNumberJoint(command.getBankNumberJoint());
        singleContract.setBankJoint(command.getBankJoint());
        singleContract.setBankBranchJoint(command.getBankBranchJoint());
        singleContract.setTaxCodeJoint(command.getTaxCodeJoint());

        singleContract.setGuaranteeValidity(command.getGuaranteeValidity());
        singleContract.setBidCoverValue(command.getBidCoverValue());
        singleContract.setProvisionalValue(command.getProvisionalValue());
        singleContract.setProcessTime(command.getProcessTime());
        singleContract.setProcessTimeUnit(command.getProcessTimeUnit());
        singleContract.setCurrencyPay(command.getCurrencyPay());
        singleContract.setPaymentMethod(command.getPaymentMethod());
        singleContract.setDeliveryTime(command.getDeliveryTime());
        singleContract.setDeliveryUnit(command.getDeliveryUnit());
        singleContract.setMileStone(command.getMileStone());
        singleContract.setValidContract(command.getValidContract());
        singleContract.setValidContractUnit(command.getValidContractUnit());
        singleContract.setPaymentTime(command.getPaymentTime());
        singleContract.setWarehouse(command.getWarehouse());
        singleContract.setIncontermType(command.getIncontermType());
        singleContract.setIncontermVersion(command.getIncontermVersion());
        singleContract.setLocationRecieve(command.getLocationRecieve());
        singleContract.setContactWareHouse(command.getContactWareHouse());
        singleContract.setNeedDocument(command.getNeedDocument());
        singleContract.setContractType(SingleContractTypeEnum.fromString(command.getContractType()).getValue());
        //new 20241030
        singleContract.setRelatedContractsId(command.getRelatedContractsId());
        singleContract.setReferenceId(command.getReferenceId());
        singleContract.setPurchaseRequestId(command.getPurchaseRequestId());

        //bo sung truong
        singleContract.setEmailA(command.getEmailA());
        singleContract.setEmailB(command.getEmailB());
        singleContract.setAuthorNumberB(command.getAuthorNumberB());
        singleContract.setAuthorDateB(command.getAuthorDateB());
        singleContract.setDeadlineSubmitContract(command.getDeadlineSubmitContract());
        singleContract.setFormContractPerformanceGuarantee(command.getFormContractPerformanceGuarantee());
        singleContract.setValidity(command.getValidity());
        singleContract.setRepaymentPeriod(command.getRepaymentPeriod());
        singleContract.setRequiredInspection(command.getRequiredInspection());
        singleContract.setRequiredInsurance(command.getRequiredInsurance());
        singleContract.setRequiredWarranty(command.getRequiredWarranty());
        singleContract.setTimeResolveDisputes(command.getTimeResolveDisputes());
        singleContract.setDisputeResolutionMechanism(command.getDisputeResolutionMechanism());
        singleContract.setOtherContent(command.getOtherContent());

        if (command.getPaymentDetail() != null) {
            singleContract.setPaymentDetail(new Gson().toJson(command.getPaymentDetail()));
        }

        repository.save(singleContract);

        List<SingleContractItem> listItem = singleContractItemRepository.findByCompanyIdAndSingleContractIdAndStatusOrderByPartCode(cid, id, Constants.ENTITY_ACTIVE);

        for (SingleContractItem detail : command.getItems()) {
            for (SingleContractItem item : listItem) {
                if (detail.getId().equals(item.getId())) {
                    item.setProducer(detail.getProducer());
                    item.setEquipmentCode(detail.getEquipmentCode());
                    item.setTagCode(item.getTagCode());
                    item.setWOCode(item.getWOCode());
                    item.setSalePrice(detail.getSalePrice());
                    item.setTax(detail.getTax());
                    item.setOtherCost(detail.getOtherCost());
                    item.setPackCost(detail.getPackCost());
                    item.setWOdescription(item.getWOdescription());

                }
            }
        }

        singleContractItemRepository.saveAll(listItem);

        List<SingleContractDecision> listDecision = singleContractDecisionRepository.findByCompanyIdAndSingleContractId(cid, id);

        for (SingleContractDecision detail : command.getDecisions()) {
            for (SingleContractDecision item : listDecision) {
                if (detail.getId().equals(item.getId())) {
                    item.setDecision(detail.getDecision());
                    item.setReleaseDate(detail.getReleaseDate());
                    item.setReleaseOffice(item.getReleaseOffice());
                    item.setDecision(item.getDecision());
                    item.setNumber(detail.getNumber());
                    item.setType(detail.getType());
                }
            }
        }

        singleContractDecisionRepository.saveAll(listDecision);

        return singleContract;
    }


    public SingleContractCheckBiddingDto checkBiddingDto(Long cid, String uid, String biddingCode, String vendorCode) {
        List<SingleContract> list = repository.findByCompanyIdAndBiddingCodeAndContractStateInAndVendorCodeAndActive(cid, biddingCode, Set.of(SingleContractStateEnum.NEW.getValue(),
                SingleContractStateEnum.PENDING.getValue(), SingleContractStateEnum.APPROVED.getValue(),
                SingleContractStateEnum.PENDING_VENDOR.getValue(), SingleContractStateEnum.APPROVED_VENDOR.getValue(), SingleContractStateEnum.REJECT_VENDOR.getValue(),
                SingleContractStateEnum.REJECT.getValue(), SingleContractStateEnum.RETRIEVE.getValue()), vendorCode, true);
        SingleContractCheckBiddingDto dto = new SingleContractCheckBiddingDto();
        Set<String> partRemain = new HashSet<>();
        Set<String> partNego = new HashSet<>();
        for (SingleContract item : list) {
            dto.setBiddingCode(biddingCode);
            dto.setContractType(item.getContractType());
            dto.setOrderType(item.getOrderType());
            dto.setVendorCode(item.getVendorCode());
            partRemain.addAll(Arrays.asList(item.getPartCode().split(";")));
        }
        Integer vendorSelectionPlanDetailDto = vendorSelectionPlanService.getAllPart(cid, biddingCode);
        List<NegotiationContractReportDetailDto> listVendor = nego.getListVendorSuccessInPart(cid, uid, biddingCode, null);
        for (NegotiationContractReportDetailDto vendor : listVendor) {
            if (vendor.getVendorCode().equals(vendorCode)) {
                partNego.add(vendor.getPartCode());
            }
        }

        Set<String> partAll = new HashSet<>();
        for (int i = 1; i <= vendorSelectionPlanDetailDto; i++) {
            partAll.add(String.valueOf(i));
        }
        dto.setPartAll(partAll);

        Set<String> differences = new HashSet<>(partNego.stream()
                .filter(element -> !partRemain.contains(element))
                .collect(Collectors.toList()));
        dto.setPartRemain(differences);

        return dto;
    }

    public Page findAll(Long cid, String uid, SingleContractFilterCommand command, Pageable pageable) {

        if (command.getBiddingCode() == null || command.getBiddingCode().isEmpty()) {
            command.setBiddingCode(null);
        }
        if (command.getLetter() == null) {
            command.setLetter("");
        }
        if (command.getState() == null || command.getState().isEmpty()) {
            command.setState(null);
        }
        Set<String> sync = new HashSet<>();
        Set<String> syncPO = new HashSet<>();
        if (command.getSyncStatus() == null || command.getSyncStatus().isEmpty()) {
            command.setSyncStatus(null);
        } else if (command.getSyncStatus() != null && !command.getSyncStatus().isEmpty()) {
            if (command.getSyncStatus().equals("NOT_SYNC")) {
                sync.add("NOT_SYNC");
                syncPO = null;
            }
            if (command.getSyncStatus().equals("NOT_SYNC_PO")) {
                syncPO.add("NOT_SYNC_PO");
                sync = null;
            }
            if (command.getSyncStatus().equals("SYNCED")) {
                syncPO.add("SYNCED");
                sync.add("SYNCED");
            }
        }
        ZoneId zone = ZoneId.of("Asia/Ho_Chi_Minh");
        Instant start;
        Instant end;

        if (command.getStart() == null) {
            start = LocalDate.of(1980, 12, 12)
                    .atStartOfDay(zone)
                    .toInstant();
        } else {
            start = command.getStart()
                    .atZone(zone)
                    .toLocalDate()
                    .atStartOfDay(zone)
                    .toInstant();
        }

        if (command.getEnd() == null) {
            end = LocalDate.of(4000, 12, 12)
                    .atStartOfDay(zone)
                    .toInstant();
        } else {
            end = command.getEnd()
                    .atZone(zone)
                    .toLocalDate()
                    .plusDays(1)
                    .atStartOfDay(zone)
                    .toInstant();
        }
        Page list;

        PermissionResultDto perm = permissionService.checkPermission(cid, uid, SingleContract.class.getSimpleName());

        if (command.getSyncStatus() == null) {
            sync = null;
            syncPO = null;
            list = repository.filterAndFindSuccess(cid, command.getBiddingCode(), start, end, command.getState(),
                    command.getLetter(), command.getVersionBidding(), sync, syncPO,
                    perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(),
                    perm.getBiddingPackages(),
                    pageable);
        } else
            list = repository.filterAndFindSuccess(cid, command.getBiddingCode(), start, end, command.getState(),
                    command.getLetter(), command.getVersionBidding(), sync, syncPO,
                    perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(),
                    perm.getBiddingPackages(),
                    pageable);

        //bind dtos
        return new PageImpl(bindDTOs(cid, MapperUtils.map(list.getContent(), SingleContractDto.class)), pageable, list.getTotalElements());

    }

    public ProcurementRequestDto getProcurementRequestById(Long cid, Long id) {
        return procurementRequestService.getDetail(cid, id);
    }

    public SingleContractDto bindDTO(Long cid, SingleContractDto singleContractDto) {
        if (singleContractDto.getPurchaseRequestId() != null) {
            ProcurementRequestDto procurementRequestDto = getProcurementRequestById(cid, singleContractDto.getPurchaseRequestId());
            singleContractDto.setPrCode(procurementRequestDto.getPrCode());
            singleContractDto.setPrName(procurementRequestDto.getPrName());
        }
        return singleContractDto;
    }

        public List<SingleContractDto> bindDTOs(Long cid, List<SingleContractDto> singleContractDtos) {
            List<Long> prIds = singleContractDtos.stream()
                    .map(SingleContractDto::getPurchaseRequestId)
                    .filter(Objects::nonNull) // Loại bỏ các giá trị null
                    .toList();
            if (!prIds.isEmpty()) {
                List<ProcurementRequestDto> procurementRequestDtos = procurementRequestService.getListDetail(cid, prIds);
                Map<Long, ProcurementRequestDto> prMap = procurementRequestDtos.stream().collect(Collectors.toMap(ProcurementRequestDto::getId, pr -> pr));
                for (SingleContractDto dto : singleContractDtos) {
                    ProcurementRequestDto procurementRequestDto = prMap.get(dto.getPurchaseRequestId());
                    if (procurementRequestDto != null) {
                        dto.setPrCode(procurementRequestDto.getPrCode());
                        dto.setPrName(procurementRequestDto.getPrName());
                    }
                }
            }
            return singleContractDtos;
        }

    public SingleContractDto findById(Long cid, String uid, Long id) {
        Optional<SingleContract> list = repository.findById(id);
        SingleContractDto result = MapperUtils.map(list.get(), SingleContractDto.class);
        result.setSyncStatusPO(list.get().getSyncEPOStatus());
        List<SingleContractItem> items = singleContractItemRepository.findByCompanyIdAndSingleContractIdAndStatusOrderByPartCode(cid, id, Constants.ENTITY_ACTIVE);
        result.setItems(items);
        BigDecimal plus = new BigDecimal(0);
        BigDecimal tax = new BigDecimal(0);
        BigDecimal total = new BigDecimal(0);
        for (SingleContractItem item : items) {
            plus = plus.add((item.getPricePerItem() == null ? new BigDecimal(1) : item.getPricePerItem()
                    .multiply(item.getQuantity() == null ? new BigDecimal(0) : item.getQuantity()))
                    .add(item.getPackCost() == null ? new BigDecimal(0) : item.getPackCost())
                    .add(item.getOtherCost() == null ? new BigDecimal(0) : item.getOtherCost())
                    .subtract(item.getSalePrice() == null ? new BigDecimal(0) : item.getSalePrice()));

            tax = tax.add((item.getPricePerItem() == null ? new BigDecimal(1) : item.getPricePerItem()).
                            multiply(item.getQuantity() == null ? new BigDecimal(0) : item.getQuantity()))
                    .multiply(new BigDecimal(100).add(item.getTax() == null ? new BigDecimal(0) : item.getTax()))
                    .divide(new BigDecimal(100));
        }
        total = plus.add(tax);
        result.setPlus(plus);
        result.setVat(tax);
        result.setTotal(total);

        List<SingleContractDecision> listDecision = singleContractDecisionRepository.findByCompanyIdAndSingleContractId(cid, id);
        result.setDecisions(listDecision);

        SingleContractDto dto = bindDTO(cid, result);
        dto.buildConfigWorkflow();
        return dto;
    }

    public JsonNode getListContractType(Long cid, String uid, String biddingCode) {
        BiddingPackageDto biddingPackageDto = biddingPackageService.findOne(cid, biddingCode);
        List<SingleContract> singleContract = repository.findByCompanyIdAndBiddingCodeAndActive(cid, biddingCode, true);
        if (singleContract.size() == 0) {
            String orderType = biddingPackageDto.getBiddingPackageType();
            return stateService.getNextOrder(Constants.ORDER_TYPE, Constants.ORDER_TYPE, orderType);
        } else {

            JsonNode rootNode = null;
            try {
                String json;
                try {
                    ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
                    json = ow.writeValueAsString(new ArrayList<>(Collections.singleton(singleContract.get(0).getContractType())));
                } catch (JsonProcessingException ex) {
                    Log.error(ex.getMessage());
                    throw new BusinessException(BusinessCode.request_error);
                }

                rootNode = mapper.readTree(json);

            } catch (JsonProcessingException ex) {
//                System.out.println(ex.getMessage());
                Log.error(ex.getMessage());
                throw new BusinessException(BusinessCode.request_error);
            }

            return rootNode;
        }

    }

    private void sendEmailSyncPO(Long cid, String uid, String state, String message, HashMap map, String code) {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCompanyIdAndCode(cid, code)
                .orElseThrow(() -> new BusinessException("bidding_package_not_found"));
        List<PolicyDeployAndTeam> deployAndTeam = deploymentTeamRepository.findByCompanyIdAndBiddingId(biddingPackage.getCode());
        List<String> deployEmails = deployAndTeam.stream()
                .filter(deployAndTeams -> !("TEAM_TYPE_EXPERT".equals(deployAndTeams.getEmail())))
                .map(PolicyDeployAndTeam::getEmail)
                .collect(Collectors.toList());

        Map<String, Object> mapper = new HashMap<>();
        mapper.put("biddingPackageCode", biddingPackage.getCode());
        mapper.put("biddingPackageName", biddingPackage.getName());

        HashMap<String, List<String>> emails = new HashMap<>();
        emails.put(Constants.CC_EMAILS_KEY, deployEmails);
        if (state.equals("SYNCED")) {
            // Gửi mail đồng bộ thành công
            emails.put(Constants.EMAILS_KEY, List.of(biddingPackage.getEmail()));

            SingleEventSentByTemplateCommand command = SingleEventSentByTemplateCommand.builder()
                    .userId("system")
                    .application(applicationName)
                    .code(EventCodeEnum.SYNC_SUCCESS_BIDDING.getValue())
                    .locale("vi")
                    .actions(Set.of(EventActionEnum.SYNC_SUCCESS_BIDDING.getValue()))
                    .channels(Set.of(Constants.EMAIL))
                    .mappers(mapper)
                    //.attachments(fileLinks)
                    .to(emails)
                    .build();
            eventService.sendByTemplates(cid, "system", command);
        } else {
            //Gửi mail đồng bộ thất bại
            emails.put(Constants.EMAILS_KEY, syncPoMails);
            List<String> listEmail = Stream.concat(syncPoMails.stream(), Stream.of(biddingPackage.getEmail())).collect(Collectors.toList());
            emails.put(Constants.EMAILS_KEY, listEmail);
            if (state.equals("NOT_SYNC")) {

                SingleEventSentByTemplateCommand command = SingleEventSentByTemplateCommand.builder()
                        .userId("system")
                        .application(applicationName)
                        .code(EventCodeEnum.SYNC_FAIL_BIDDING.getValue())
                        .locale("vi")
                        .actions(Set.of(EventActionEnum.SYNC_FAIL_BIDDING.getValue()))
                        .channels(Set.of(Constants.EMAIL))
                        .mappers(mapper)
                        //.attachments(fileLinks)
                        .to(emails)
                        .build();
                eventService.sendByTemplates(cid, "system", command);
            }
//            else if(false){} NOT_SYNC_PO
            else {// exception
                //Gửi mail báo lỗi
                mapper.put("exception", message);

                SingleEventSentByTemplateCommand command = SingleEventSentByTemplateCommand.builder()
                        .userId("system")
                        .application(applicationName)
                        .code(EventCodeEnum.SYNC_ERROR_BIDDING.getValue())
                        .locale("vi")
                        .actions(Set.of(EventActionEnum.SYNC_ERROR_BIDDING.getValue()))
                        .channels(Set.of(Constants.EMAIL))
                        .mappers(mapper)
                        //.attachments(fileLinks)
                        .to(emails)
                        .build();
                eventService.sendByTemplates(cid, "system", command);
            }
        }
    }

    // push PO to SAP
    @Transactional
    public String integratePO(Long cid, String uid, Long id) {
        Optional<SingleContract> singleContractOptional = repository.findById(id);
        if (singleContractOptional.isEmpty()) {
            throw new BusinessException(ValidationCode.not_found);
        }
        if (!singleContractOptional.get().getContractState().equals(SingleContractStateEnum.APPROVED.getValue())) {
            throw new BusinessException(BusinessCode.cannot_sync_because_po_not_approved);
        }
        SingleContract singleContract = singleContractOptional.get();
        BiddingPackageDto biddingPackage = biddingPackageService.findOne(cid, singleContract.getBiddingCode());
        try {
            String statusSync = "SYNCED";
            POPushCommand pushCommand = new POPushCommand();
            POHeaderCommand poHeader = new POHeaderCommand();
            List<POItemCommand> poItems = new ArrayList<>();
            List<AttachmentsDto> poAttachment = new ArrayList<>();
            List<ErrorDto> poError = new ArrayList<>();
            String prNumberFirst = "";

            // lấy thông tin departmentCode
            List<DepartmentDto> listDepartment = request.getDepartment(uid, cid, biddingPackage.getBuyerUnit(), "/department/filter");
            String departmentCode = "";
            String departmentCodeEPO = "";
            if (listDepartment.size() > 0) {
                departmentCode = listDepartment.get(0).getCenter();
                departmentCodeEPO = listDepartment.get(0).getCode();
            }

            // lấy thông tin về giá của item
            List<SingleContractItem> items = singleContractItemRepository.findByCompanyIdAndSingleContractIdAndStatusOrderByPartCode(cid, id, Constants.ENTITY_ACTIVE);
            BigDecimal totalPriceItem = new BigDecimal(0);
            for (SingleContractItem item : items) {
                Optional<BiddingPackageItem> biddingPackageItem = biddingPackageItemRepository.findByIdAndStatus(item.getItemId(), Constants.ENTITY_ACTIVE);
                String prLine = "";
                if (biddingPackageItem.isPresent()) {
                    prLine = biddingPackageItem.get().getItemNumber();
                    totalPriceItem = totalPriceItem.add(biddingPackageItem.get().getTotalAmount());
                }
            }

            // lấy thông tin về file
            List<ReceiveEOfficeItemCommand> listFiles;
            listFiles = Arrays.asList(new Gson().fromJson(singleContract.getAttachments(), ReceiveEOfficeItemCommand[].class));


            // đồng bộ hợp đồng sang SAP
            if (singleContract.getSyncStatus() == null || singleContract.getSyncStatus().equals("NOT_SYNC")) {

                String biddingTypeCode = BiddingTypeCodeEnum.findByAbbr(biddingPackage.getBiddingType());

                Set<String> ids = new HashSet<>();
                Map<String, String> mappingRequester = new HashMap<>();
                Map<String, String> mappingRequesterUnit = new HashMap<>();
                Map<String, String> mappingPR = new HashMap<>();
                String buyer = "";
                buyer = biddingPackage.getBuyer();
                for (SingleContractItem item : items) {
                    ids.add(item.getItemId());
                }

                List<PurchaseRequisitionDto> prs = pr.filterByPrNumbers(cid, uid, new HashSet<>(Arrays.asList(biddingPackage.getPrNumbers().split(","))));
                String potext = "";
                String porefnum = "";
                for (PurchaseRequisitionDto i : prs) {
                    mappingRequester.put(i.getPrNumber(), i.getRequester());
                    mappingRequesterUnit.put(i.getPrNumber(), i.getRequesterUnit());
                }

                List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.findByCompanyIdAndIdInAndStatus(cid, ids, Constants.ENTITY_ACTIVE);

                for (BiddingPackageItem biddingPackageItem : biddingPackageItems) {
                    mappingRequester.put(biddingPackageItem.getId(), biddingPackageItem.getPrNumber());
                }

                StringBuilder requester = new StringBuilder();
                StringBuilder requestUnit = new StringBuilder();
                for (PurchaseRequisitionDto prNumber : prs) {
                    requester.append(prNumber.getRequester()).append(",");
                    requestUnit.append(prNumber.getRequesterUnit()).append(",");
                }
                String requesterString = String.valueOf(requester);
                String requestUnitString = String.valueOf(requestUnit);
                requesterString = requesterString.substring(0, requesterString.length() - 1);
                requestUnitString = requestUnitString.substring(0, requestUnitString.length() - 1);

                VendorSelectionPlanDetailDto vendorSelectionPlanDetailDto = vendorSelectionPlanService.getDetailFromBidding(cid, singleContract.getBiddingCode(), Constants.PART_LEVEL);

                Instant now = Instant.now();
                String POCode = "";
                if (singleContract.getPoCode() == null) {
                    POCode = String.valueOf(now.toEpochMilli()).substring(3, 13);
                } else POCode = singleContract.getPoCode();

                singleContract.setPoCode(POCode);

                BigDecimal totalCost = new BigDecimal(0);

                Integer countLine = 0;
                Integer number = 1;


                // ITEMS
                for (SingleContractItem item : items) {
                    Optional<BiddingPackageItem> biddingPackageItem = biddingPackageItemRepository.findByIdAndStatus(item.getItemId(), Constants.ENTITY_ACTIVE);
                    String prLine = "";
                    String prNumber = "";
                    if (biddingPackageItem.isPresent()) {
                        prLine = biddingPackageItem.get().getItemNumber();
                        prNumber = biddingPackageItem.get().getPrNumber();
                        totalPriceItem = totalPriceItem.add(biddingPackageItem.get().getTotalAmount());
                        if (number == 1) {
                            prNumberFirst = prNumber;
                        }
                    }

                    POItemCommand itemCommand = POItemCommand.builder()
                            .collectiveNumber(POCode)
                            .collectiveNumberItem(String.valueOf(number))
                            .requistion(mappingRequester.get(mappingPR.get(item.getItemId())))
                            .supplyCode(item.getSupplyCode())
                            .quantity(String.valueOf(item.getQuantity()).substring(0, String.valueOf(item.getQuantity()).length() - 3))
                            .unit(item.getBaseUnit())
                            .requestDate(singleContract.getCreateDate())
                            .price(item.getPricePerItem() == null ? "0.00" : String.valueOf(item.getPricePerItem()))
                            .currency(singleContract.getBiddingCurrency())
                            .orderUnit(mappingRequesterUnit.get(mappingPR.get(item.getItemId())))
                            .ZPLANT("1200")
                            .wareHouseInput(String.valueOf(singleContract.getWarehouse()) == null ? "" : String.valueOf(singleContract.getWarehouse()))
                            .equipmentCode(item.getEquipmentCode())
                            .tagCode(item.getTagCode())
                            .WOCode(item.getWOCode())
                            .WODescription(item.getWOdescription())
                            .refPR(prNumber)
                            .refPRLine(prLine)
                            .taxCode(String.valueOf(item.getTax()).substring(0, String.valueOf(item.getTax()).length() - 3))
                            .ZDEL("")
                            .conditionCode1("ZDL2")
                            .priceConditionCode1("0.00")

                            .itemCurrency(singleContract.getBiddingCurrency())
                            .note1(item.getDescription())
                            .note2("")
                            .build();
                    if (CompareUtil.compare(singleContract.getBiddingCurrency(), CurrencyCodeEnum.VND.getValue())) {
                        if (item.getSalePrice() == null) {
                            itemCommand.setPriceConditionCode1(String.valueOf(0));
                        } else {
                            itemCommand.setPriceConditionCode1(
                                    String.valueOf(item.getSalePrice()).substring(0, String.valueOf(item.getSalePrice() == null ? "0.00" : item.getSalePrice()).length() - 3));
                        }

                        itemCommand.setPrice(
                                String.valueOf(item.getPricePerItem()).substring(0, String.valueOf(item.getPricePerItem()).length() - 3));
                    }
                    if (item.getSalePrice() != null) {
                        itemCommand.setConditionCode1("ZDL2");
                    }

                    poItems.add(itemCommand);
                    // tính toán các phí cho HEADER
                    totalCost = totalCost.add(item.getOtherCost() == null ? new BigDecimal(0) : item.getOtherCost()).add(item.getPackCost() == null ? new BigDecimal(0) : item.getPackCost());
                    countLine++;
                    number++;
                }
                for (PurchaseRequisitionDto i : prs) {
                    if (prNumberFirst.equals(i.getPrNumber())) {
                        potext = i.getName();
                        porefnum = i.getDivisionRefNo();
                    }
                }
                poHeader = POHeaderCommand.builder()
                        .contractType(singleContract.getContractType())
                        .paymentType("")
                        .vendorCode(singleContract.getVendorCode())
                        .createDate(singleContract.getCreateDate())
                        .POCode(POCode)
                        .ZPGORG("1000")
                        .officeCode(departmentCode)
                        .description(singleContract.getNote())
                        .letterNumber(singleContract.getLetterNumber())
                        .signDay(singleContract.getSignDay())
                        .requestBy(requesterString)
                        .buyer(buyer)
                        .officeRequest(singleContract.getRequestUnit())
                        .incontermType(singleContract.getIncontermVersion())
                        .incontermVersion(singleContract.getIncontermType())

                        .surchargeHeader1(BigDecimal.valueOf(0).compareTo(totalCost) == 0 ? "" : "item") // luôn trả về string = "item"
                        .priceCondition1(String.valueOf(totalCost))
                        .surchargeHeader2("")
                        .priceCondition2("")
                        .surchargeHeader3("")
                        .priceCondition3("")
                        .surchargeHeader4("")
                        .priceCondition4("")
                        .currencyHeader(singleContract.getBiddingCurrency())
                        .lineNumber(String.valueOf(countLine))
                        .attachments(new ArrayList<>())
                        .zldb("")
                        .znqdpdkhlcnt(vendorSelectionPlanDetailDto.getSignDay())
                        .zndkkkhd(singleContract.getSignDay())
                        .ztotruong("")
                        .zlcnt(biddingTypeCode)
                        .potext(potext)
                        .porefnum(porefnum)
                        .build();
                if (poHeader.getCurrencyHeader().equals(CurrencyCodeEnum.VND.getValue())) {
                    poHeader.setPriceCondition1(String.valueOf(new BigDecimal(poHeader.getPriceCondition1()).intValue()));
                }

                if (singleContract.getLocationRecieve() != null) {
                    int locationLength = singleContract.getLocationRecieve().length();
                    if (locationLength < 70) {
                        poHeader.setLocation1(singleContract.getLocationRecieve().substring(0, locationLength));
                        poHeader.setLocation2("");
                    } else {
                        poHeader.setLocation1(singleContract.getLocationRecieve().substring(0, 70));
                        poHeader.setLocation2(singleContract.getLocationRecieve().substring(70, locationLength));
                    }
                }

                //FILES

                listFiles = Arrays.asList(new Gson().fromJson(singleContract.getAttachments(), ReceiveEOfficeItemCommand[].class));

                for (ReceiveEOfficeItemCommand file : listFiles) {
                    AttachmentsDto attachmentsDto = new AttachmentsDto();
                    attachmentsDto.setID(file.getId());
                    attachmentsDto.setFileName(file.getFileName());
                    attachmentsDto.setFileUrl(file.getFileUrl());
                    poAttachment.add(attachmentsDto);
                }
                pushCommand.setPoHeader(poHeader);
                pushCommand.setItems(poItems);
                pushCommand.setFiles(poAttachment);
                pushCommand.setError(poError);

                JsonObject payload = JsonObject.mapFrom(pushCommand);

                ResponseEntity res = push.pushData(cid, Constants.SYSTEM, "vi", payload, "/eprocure-to-sap/push-po");

                BaseResponse<Object> response = (BaseResponse<Object>) res.getBody();
                Map<String, Object> data = (Map<String, Object>) response.getData();
                Map<String, Object> dataBody = (Map<String, Object>) data.get("body");
                Map<String, Object> dataData = (Map<String, Object>) dataBody.get("data");
                List<Map<String, Object>> list = (List<Map<String, Object>>) dataData.get("content");
                Integer statuscode = (Integer) list.get(0).get("statuscode");
                String poNumber = "";
                if (statuscode == 1) {

                    List<Map<String, Object>> listData = (List) list.get(0).get("data");
                    if (listData.size() > 0) {
                        poNumber = String.valueOf(MapperUtils.map(listData.get(0), HashMap.class).get("ponumber"));
                    }
                }

                PoReceiveCommand body = PoReceiveCommand.builder()
                        .poCode(POCode)
                        .poNumber(poNumber)
                        .build();

                if (statuscode == 1) {
                    body.setStatus("SYNCED");
                    statusSync = body.getStatus();
                    recievePONumber(cid, uid, body);
                } else if (statuscode == 2) {
                    body.setStatus("NOT_SYNC");
                    statusSync = body.getStatus();
                    recievePONumber(cid, uid, body);
                }

                repository.save(singleContract);
            }

            // đồng bộ sang module trình kí điện tử
            if (singleContract.getSyncStatus() != null) {
                if (singleContract.getSyncStatus().equals("SYNCED")) {
                    if (singleContract.getSyncEPOStatus() == null || singleContract.getSyncEPOStatus().equals("NOT_SYNC_PO")) {
                        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
                        List<AttachmentsBtecDto> listFileBtecs = new ArrayList<>();
                        for (ReceiveEOfficeItemCommand file : listFiles) {
                            AttachmentsBtecDto attachmentsBtecDto = new AttachmentsBtecDto();
                            attachmentsBtecDto.setId(file.getId());
                            attachmentsBtecDto.setFileName(file.getFileName());
                            attachmentsBtecDto.setFileUrl(file.getFileUrl());
                            listFileBtecs.add(attachmentsBtecDto);
                        }

                        PaymentTermDetail[] listPaymentTermDetail = new Gson().fromJson(singleContract.getPaymentDetail(), PaymentTermDetail[].class);
                        List<PaymentTermDetailDto> paymentTermDetailDtos = new ArrayList<>();
                        for (PaymentTermDetail payment : listPaymentTermDetail) {
                            PaymentTermDetailDto dto = new PaymentTermDetailDto();
                            dto.setNote(payment.getNote());
                            dto.setAmount(payment.getPrice());
                            dto.setDescription(payment.getTimeNo());
                            paymentTermDetailDtos.add(dto);
                        }

                        PaymentTermDetailDto estimatePlan = new PaymentTermDetailDto();
                        estimatePlan.setDescription("Giá trị dự toán");
                        estimatePlan.setAmount(totalPriceItem);
                        estimatePlan.setNote("");
                        UUID uuid = UUID.randomUUID();
                        PushEPOCommand pushEPO = PushEPOCommand.builder()
                                .TransactionId(String.valueOf(uuid))
                                .Number(singleContract.getContractNumber())
                                .Code(singleContract.getPromulgateNumber() == null ? singleContract.getLetterNumber() : singleContract.getPromulgateNumber()) // số trả về từ kí
                                .PoNumber(singleContract.getPoNumber())
                                .Name(singleContract.getContractName())
                                .Type(0)
                                .DurationText(singleContract.getDeliveryTime())
                                .PartnerCode(singleContract.getTaxCodeB())
                                .DurationDate("")
                                .Signer(singleContract.getUserNameA())
                                .DepartmentCode(departmentCodeEPO)
                                .Implementer(List.of(biddingPackage.getEmail()))
                                //                            .DepartmentFollower(List.of(singleContract.getRequestUnit()))
                                .DepartmentFollower(List.of(departmentCodeEPO))
                                .Follower(new ArrayList<>())
                                .NoAmount(1)
                                .Amount(singleContract.getBiddingPrice())
                                .CurrencyType(singleContract.getBiddingCurrency())
                                .Appendix(new ArrayList<>())
                                .File(listFileBtecs)
                                .PartnerBankNumber(singleContract.getBankNumberB())
                                .PartnerBankAccount(singleContract.getBankOwner())
                                .PartnerBankName(singleContract.getBankB())
                                .PaymentPlans(paymentTermDetailDtos)
                                .EstimatePlans(List.of(estimatePlan))
                                .build();
                        if (singleContract.getSignDay() == null) {
                            pushEPO.setSignedDate(""); //ngày kí
                        } else {
                            pushEPO.setSignedDate(formatter.format(singleContract.getSignDay())); //ngày kí
                        }
                        System.out.println("promulgate ==> " + singleContract.getPromulgateNumber());
                        System.out.println("letterNumber ==> " + singleContract.getLetterNumber());

                        JsonObject btec = JsonObject.mapFrom(pushEPO);

                        ResponseEntity res = push.pushData(cid, Constants.SYSTEM, "vi", btec, "/eprocure-to-sap/push-epo");
                        BaseResponse<Object> response = (BaseResponse<Object>) res.getBody();
                        Map<String, Object> data = (Map<String, Object>) response.getData();
                        Map<String, Object> dataBody = (Map<String, Object>) data.get("body");
                        Map<String, Object> dataData = (Map<String, Object>) dataBody.get("data");
                        List<Map<String, Object>> list = (List<Map<String, Object>>) dataData.get("content");
                        Integer statuscode = (Integer) list.get(0).get("statusCode");
                        if (statuscode == 1) {
                            singleContract.setSyncEPOStatus("SYNCED");
                            statusSync = "SYNCED";
                            repository.save(singleContract);
                        } else {
                            singleContract.setSyncEPOStatus("NOT_SYNC_PO");
                            statusSync = "NOT_SYNC_PO";
                            repository.save(singleContract);
                        }
                    }

                }
            }

            sendEmailSyncPO(cid, uid, statusSync, null, null, biddingPackage.getCode());

            return statusSync;
        } catch (Exception ex) {
            sendEmailSyncPO(cid, uid, "EXCEPTION", ex.toString(), null, biddingPackage.getCode());
            throw new RuntimeException(ex);
        }
    }

    @Transactional
    public boolean delete(Long cid, String uid, Long id) {
        Optional<SingleContract> singleContract = repository.findById(id);
        if (singleContract.isEmpty()) {
            throw new BusinessException("bo_request_report_not_found");
        }
        if (singleContract.get().getContractState().equals("NEW")) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }

    @Transactional
    public void recievePONumber(Long cid, String uid, PoReceiveCommand command) {
        Optional<SingleContract> singleContract = repository.findByCompanyIdAndPoCodeAndStatus(cid, command.getPoCode(), Constants.ENTITY_ACTIVE);
        if (singleContract.isEmpty()) {
            LOGGER.info("fail");
        } else {
            if (command.getPoNumber() != null) {
                if (!command.getPoNumber().equals("")) {
                    singleContract.get().setPoNumber(command.getPoNumber());
                }
            }
            singleContract.get().setSyncStatus(command.getStatus());
            repository.save(singleContract.get());
        }

    }

    public SingleContract confirm(Long cid, String uid, Long id) {
        Optional<SingleContract> check = repository.findById(id);
        if (check.isPresent()) {
            SingleContract singleContract = check.get();
            singleContract.setContractState(SingleContractStateEnum.CONFIRM.getValue());

            return repository.save(singleContract);

        } else {
            throw new BusinessException(BusinessCode.final_evaluation_cannot_change_state);
        }

    }

    @Transactional
    public SingleContract changeState(Long cid, String uid, Long id, String nextState, ReceiveEOfficeCommand documentAction) {
        SingleContract singleContract = repository.findById(id).orElseThrow(() -> new BusinessException(BusinessCode.bo_request_report_not_found));

        boolean isExistNextState = stateService.checkNextState(com.xdp.utils.constant.Constants.SINGLE_CONTRACT,
                com.xdp.utils.constant.Constants.SINGLE_CONTRACT, nextState, singleContract.getContractState());

        if (!isExistNextState) {
            throw new BusinessException("bo_request_report_state_invalid");
        }

        singleContract.setContractState(nextState);
        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCodeAndStatus(singleContract.getBiddingCode(), Constants.ENTITY_ACTIVE);
        if (biddingPackageOptional.isPresent()) {
            if (nextState.equals("CONFIRM")) {
                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(Objects.equals(biddingPackageOptional.get().getOverCostEstimate(), "UNDER_ESTIMATE_COST")
                                ? CheckListTypeEnum.CHECK_LIST_TYPE_390.getValue() : CheckListTypeEnum.CHECK_LIST_TYPE_520.getValue())
                        .refType(SingleContract.class.getSimpleName())
                        .refId(singleContract.getBiddingCode())
                        .state(ObjectAssignStateEnum.IN_PROGRESS.getValue())
                        .userId(singleContract.getCreateBy())
                        .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                        .build();
                applicationEventPublisher.publishEvent(new AsyncUpdateCheckListEvent(this, cid, 0, null, completeCheckListDto));
            }
            if (nextState.equals("CONFIRM")) {
                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(Objects.equals(biddingPackageOptional.get().getOverCostEstimate(), "UNDER_ESTIMATE_COST")
                                ? CheckListTypeEnum.CHECK_LIST_TYPE_390.getValue() : CheckListTypeEnum.CHECK_LIST_TYPE_520.getValue())
                        .refType(SingleContract.class.getSimpleName())
                        .refId(singleContract.getBiddingCode())
                        .state(ObjectAssignStateEnum.IN_PROGRESS.getValue())
                        .userId(singleContract.getCreateBy())
                        .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                        .build();
                applicationEventPublisher.publishEvent(new AsyncCompleteCheckListEvent(this, cid, 0, null, completeCheckListDto));
            }
        }

        // decide date from eoffice
        if (nextState.equals(SingleContractStateEnum.APPROVED.getValue()) && documentAction != null) {
            if (singleContract.getLetterNumber() == null) {
                singleContract.setLetterNumber(
                        documentAction.getPromulgateNumber() == null ? documentAction.getSymbol() : documentAction.getPromulgateNumber());
            }
            if (singleContract.getSignDay() == null) {
                singleContract.setSignDay(documentAction.getApprovedDate());
            }
            if (singleContract.getPromulgateNumber() == null) {
                singleContract.setPromulgateNumber(documentAction.getPromulgateNumber());
            }
            singleContract.setAttachments(new Gson().toJson(documentAction.getFiles()));
            singleContract = repository.save(singleContract);
            // event to integrate PO
            Map<String, Object> data = new HashMap<String, Object>() {{
                put("id", id);
                put("uid", uid);
                put("cid", cid);
            }};
            publisher.publishEvent(new AsyncIntegratePOEvent(this, cid, 2, "integratePO", data));
        } else {
            singleContract = repository.save(singleContract);
        }

        SingleContract finalSingleContract = singleContract;
        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", SingleContract.class.getSimpleName());
            put("refId", id);
            put("state", nextState);
            put("executedPerson", finalSingleContract.getCreateBy());
            put("executedAt", Instant.now());
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, cid, 0, "AsyncChangeStateEvent", changeCmd));

        return singleContract;
    }

    @Transactional
    public void cancel(Long cid, String actorId, String biddingCode, String versionBidding) {
        List<SingleContract> list = repository.findByCompanyIdAndBiddingCodeAndActive(cid, biddingCode, true);
        for (SingleContract item : list) {
            item.setActive(false);
            item.setVersionBidding(versionBidding);
        }
        repository.saveAll(list);
    }

    @Transactional
    public SingleContract changeState(Long companyId, String actorId, Long id, String nextState) {
        return changeState(companyId, actorId, id, nextState, null);
    }

    public void handleEOffice(Long companyId, Long id, EOStateEnum state, String reason,
                              ReceiveEOfficeCommand documentAction, String requestType) {
        SingleContract singleContract = repository.findById(id)
                .orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        String nexState = null;
        if (state == EOStateEnum.APPROVED) {
            if (requestType.equals(RequestHistoryTypeEnum.AGREEMENT_EOFFICE.getValue())) {
                nexState = SingleContractStateEnum.APPROVED_VENDOR.getValue();
            } else {
                nexState = SingleContractStateEnum.APPROVED.getValue();
            }

        } else if (state == EOStateEnum.REJECTED) {
            nexState = SingleContractStateEnum.CANCELED_EOFFICE.getValue();

        } else if (state == EOStateEnum.CANCELED) {
            nexState = SingleContractStateEnum.CANCELED_EOFFICE.getValue();

        } else if (state == EOStateEnum.SIGNING) {
            if (requestType.equals(RequestHistoryTypeEnum.AGREEMENT_EOFFICE.getValue())) {
                nexState = SingleContractStateEnum.PENDING_VENDOR.getValue();
            } else {
                nexState = SingleContractStateEnum.PENDING.getValue();
            }

        } else if (state == EOStateEnum.RETURNED) {
            if (requestType.equals(RequestHistoryTypeEnum.AGREEMENT_EOFFICE.getValue())) {
                nexState = SingleContractStateEnum.REJECT_VENDOR.getValue();
            } else {
                nexState = SingleContractStateEnum.REJECT.getValue();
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
            changeState(companyId, null, singleContract.getId(), nexState, documentAction);
        }
    }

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
        if (req.get("processInstanceId") == null) {
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        var pr = repository.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new SingleContract());
        if (pr.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setContractState(stage);
        repository.save(pr);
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
        syncStage(cid, uid, Constants.CONTRACTOR_RETURNED, req);
    }

    public void syncContractorSign(Long cid, String uid, Map<String, Object> req) {
    }

    public void syncDraft(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, Constants.DRAFT, req);
    }

    public void syncProcess(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, Constants.PROCESS, req);
    }

    public void syncLiquidation(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, Constants.LIQUIDATION, req);
    }

    public void checkLogError(String data, String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }

}
