package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.xdp.cache.service.LocalCache;
import com.xdp.command.*;
import com.xdp.dto.*;
import com.xdp.ebiddinglib.utils.enums.BiddingPackageTypeEnum;
import com.xdp.ebiddinglib.utils.enums.BiddingTypeEnum;
import com.xdp.event.*;
import com.xdp.extern.CurrencyService;
import com.xdp.extern.UserExternService;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.tenant.TenantNotFoundException;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.MessageContext;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.user.share.UserService;
import com.xdp.utils.DateFormatter;
import com.xdp.utils.StringFormat;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.*;
import io.vertx.core.json.JsonObject;
import jakarta.annotation.PostConstruct;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.hibernate.sql.exec.ExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.xdp.lib.utils.Constants.ENTITY_ACTIVE;

@Service
@RequiredArgsConstructor
@Slf4j
public class BiddingPackageService {

    @Value("${nspace.service.storage.SMB_PREFIX:}")
    public String SMB_PREFIX;
    @Value("${nspace.service.storage.PREVIEW_URL:nothing}")
    public String storagePreviewPublicUrl;
    @Value("${nspace.application:bidding-service}")
    public String applicationName;

    public final static String BIDDING_PACKAGE_CACHE_PREFIX = "bidding_package";

    @Value("${nspace.cache.expires}")
    public Long duration;
    @Value("${nspace.cache.expireAfter}")
    public String expireAfter;

    @Value("${nspace.receiveMails:{}}")
    public String receiveMails;
    @Value("${nspace.service.storage.SMB_BACKUP_PROVIDERS:}")
    public String moveFileBackUpProviders;

    private static final Logger LOGGER = LoggerFactory.getLogger(BiddingPackageService.class);
    private static final String TENDER_INVITATION_NOTICE = "TBMT";

    private final BiddingPackageRepository biddingPackageRepository;
    private final TenderNoticeRepository tenderNoticeRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final ActionHistoryRepository actionHistoryRepository;

    private final PolicyAndDeployRepository policyAndDeployRepository;
    private final StateService stateService;
    private final BiddingPackageItemService biddingPackageItemService;
    private final BiddingPackageItemRepository biddingPackageItemRepository;
    private final BiddingPackageVendorService biddingPackageVendorService;

    private final PurchaseRequisitionRepository purchaseRequisitionRepository;
    private final ObjectMapper objectMapper;
    private final BpPartService bpPartService;
    private final BiddingPackageItemQuotationRepository biddingPackageItemQuotationRepository;
    private final VspPartRepository vspPartRepository;
    private final BiddingPackageVendorRepository biddingPackageVendorRepository;
    private final PermissionService permissionService;
    private final MoveJoinBriefService moveJoinBriefService;
    private final EventService eventService;
    private LocalCache<String, String> biddingPackageCache;
    final private UserService userService;
    private final UserExternService userExternService;
    private final ShareService shareService;
    private final BiddingPackageLetterRepository biddingPackageLetterRepository;
    private final DeploymentTeamRepository deploymentTeamRepository;
    private final CurrencyService currencyService;
    private final BiddingCostRepository biddingCostRepository;

    private final PushToSap request;
    private HashMap<String, List<String>> itEmails = new HashMap<>();

    @PostConstruct
    public void init() {
        biddingPackageCache = new LocalCache(30L, expireAfter);

        JsonObject receiveMails = new JsonObject(this.receiveMails);
        if (receiveMails.containsKey("to") && !Objects.equals(receiveMails.getString("to"), "")) {
            itEmails.put(Constants.EMAILS_KEY, Arrays.asList(receiveMails.getString("to").split(",")));
        }
        if (receiveMails.containsKey("cc") && !Objects.equals(receiveMails.getString("cc"), "")) {
            itEmails.put(Constants.CC_EMAILS_KEY, Arrays.asList(receiveMails.getString("cc").split(",")));
        }
        if (receiveMails.containsKey("bcc") && !Objects.equals(receiveMails.getString("bcc"), "")) {
            itEmails.put(Constants.BCC_EMAILS_KEY, Arrays.asList(receiveMails.getString("bcc").split(",")));
        }
    }

    private String showLocale(String key) {
        return MessageContext.getMessage(key, new Locale("vi", "VI"));
    }

    public String getBiddingPackageNameByCode(Long companyId, String code) {
        String biddingPackageName = biddingPackageCache.get(code);
        if (biddingPackageName == null) {
            try {
                biddingPackageName = biddingPackageRepository.getNameByCode(companyId, code)
                        .orElseThrow(() -> new BusinessException(BusinessCode.not_found));
                // save cache
                biddingPackageCache.put(code, biddingPackageName);
                return biddingPackageName;
            } catch (Exception ex) {
                log.error(ex.getMessage());
                //return code;
            }
        }
        return biddingPackageName;
    }

    @Transactional
    public Page<BiddingPackageDto> filter(Long companyId, String userId, String query, List<String> state, List<String> partState,
                                          List<String> code, List<String> biddingType, List<String> vendorSelectionMethod,
                                          List<String> contractType, List<String> biddingPackageType, List<String> prNumbers,
                                          Integer isCanceled, Integer canCancel, Boolean canCreateDocumentary, Boolean hasPrOverPriceCeiling,
                                          Date closeTimeStart,
                                          Date closeTimeEnd,
                                          Integer sortRecord, List<String> buyerCodes, String taxNumber,
                                          Pageable pageable) throws TenantNotFoundException {

        if (StringUtils.isEmpty(query)) {
            query = "#";
        }
        if (state == null || state.isEmpty()) {
            state = null;
        }
        if (partState == null || partState.isEmpty()) {
            partState = null;
        } else {
            // get packageCode in PackageVendor
//            List<String> _packageCodes = biddingPackageVendorRe
        }

        if (biddingType == null || biddingType.isEmpty()) {
            biddingType = null;
        }
        if (vendorSelectionMethod == null || vendorSelectionMethod.isEmpty()) {
            vendorSelectionMethod = null;
        }
        if (contractType == null || contractType.isEmpty()) {
            contractType = null;
        }
        if (biddingPackageType == null || biddingPackageType.isEmpty()) {
            biddingPackageType = null;
        }

        if (prNumbers == null || prNumbers.isEmpty()) {
            prNumbers = null;
        }

        if (buyerCodes == null || buyerCodes.isEmpty()) {
            buyerCodes = null;
        }

        if (isCanceled != null && isCanceled != 1) isCanceled = null;
        if (canCancel != null && canCancel != 1) canCancel = null;
        String overCostEstimate;
        if (canCreateDocumentary != null && canCreateDocumentary) {
            overCostEstimate = "OVER_ESTIMATE_COST";
        } else if (canCreateDocumentary != null) {
            overCostEstimate = "UNDER_ESTIMATE_COST";
        } else overCostEstimate = null;

        Page<BiddingPackage> pagedBiddingPackage;

        PermissionResultDto perm = permissionService.checkPermission(companyId, userId, BiddingPackage.class.getSimpleName());

        // format time to filter
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        Date start;
        Date end;
        try {
            if (closeTimeStart == null) {
                start = new SimpleDateFormat("yyyy-MM-dd").parse("1980-12-12");
            } else {
                start = new SimpleDateFormat("yyyy-MM-dd").parse(formatter.format(closeTimeStart));
            }
            if (closeTimeEnd == null) {
                end = new SimpleDateFormat("yyyy-MM-dd").parse("4000-12-12");
            } else {
                Calendar c = Calendar.getInstance();
                c.setTime(closeTimeEnd);
                c.add(Calendar.DATE, 1);
                closeTimeEnd = c.getTime();
                end = new SimpleDateFormat("yyyy-MM-dd").parse(formatter.format(closeTimeEnd));
            }
        } catch (ParseException ex) {
            throw new BusinessException(ex.getMessage());
        }

        Integer filterCloseTime = 1;
        if (closeTimeEnd == null && closeTimeStart == null) {
            filterCloseTime = 0;
        }

        pagedBiddingPackage = biddingPackageRepository.customFilter(companyId, query, state, biddingType, partState,
                vendorSelectionMethod, contractType, biddingPackageType, prNumbers, buyerCodes, isCanceled, canCancel, overCostEstimate,
                perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getOrg(),
                start, end, filterCloseTime, taxNumber,
                pageable);

        //@@@FIXME: cần chỉnh lại điều kiện, vì hiện nếu đk đúng, sẽ dẫn tới 2 câu lệnh query cùng lúc
        if (hasPrOverPriceCeiling != null && hasPrOverPriceCeiling) {
            if (biddingType.stream().anyMatch(type ->
                            type.equals(BiddingTypeEnum.DOMESTIC_OPEN_BIDDING.name())
//                            type.equals(BiddingTypeEnum.INTERNATIONAL_OPEN_BIDDING.name()) ||
//                            type.equals(BiddingTypeEnum.DOMESTIC_LIMITED_BIDDING.name()) ||
//                            type.equals(BiddingTypeEnum.INTERNATIONAL_LIMITED_BIDDING.name())
            )) {
                pagedBiddingPackage = biddingPackageRepository.findByBiddingTypeIn(companyId, biddingType, pageable);
            }

        }
//        else pagedBiddingPackage = new PageImpl<>(new ArrayList<>(), pageable, 0);

        List<BiddingPackageDto> content = MapperUtils.map(pagedBiddingPackage.getContent(), BiddingPackageDto.class);

        for (BiddingPackageDto biddingPackageDto : content) {
            Integer view = actionHistoryRepository.sumview(biddingPackageDto.getCode());
            if (view == null) {
                view = 0;
            }
            biddingPackageDto.setView(view);
        }
        return new PageImpl<>(content, pageable, pagedBiddingPackage.getTotalElements());
    }

    //@Transactional(readOnly = true)
    public Page filterByCodes(Long companyId, String userId, List<String> codes, List<String> state, List<String> biddingType,
                              List<String> vendorSelectionMethod,
                              List<String> contractType, List<String> biddingPackageType, String query,
                              Pageable pageable) {
        if (codes == null || codes.isEmpty()) {
            codes = null;
        }
        if (state == null || state.isEmpty()) {
            state = null;
        }
        if (biddingType == null || biddingType.isEmpty()) {
            biddingType = null;
        }
        if (vendorSelectionMethod == null || vendorSelectionMethod.isEmpty()) {
            vendorSelectionMethod = null;
        }
        if (contractType == null || contractType.isEmpty()) {
            contractType = null;
        }
        if (biddingPackageType == null || biddingPackageType.isEmpty()) {
            biddingPackageType = null;
        }
        if (org.apache.commons.lang3.StringUtils.isEmpty(query)) {
            query = null;
        }
        PermissionResultDto perm = permissionService.checkPermission(companyId, userId, BiddingPackage.class.getSimpleName());

        Page<BiddingPackage> pagedBiddingPackage = biddingPackageRepository.filterV2(companyId, codes, state, biddingType,
                vendorSelectionMethod, contractType, biddingPackageType, query,
                perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getOrg(),
                pageable);
        List<BiddingPackageDto> content = MapperUtils.map(pagedBiddingPackage.getContent(), BiddingPackageDto.class);

        return new PageImpl<>(content, pageable, pagedBiddingPackage.getTotalElements());
    }

    //@Transactional(readOnly = true)
    public Page filterByCodesCVDP(Long companyId, String userId, List<String> codes, List<String> state, List<String> biddingType,
                                  List<String> vendorSelectionMethod,
                                  List<String> contractType, List<String> biddingPackageType, String query,
                                  Map<String, List<String>> partCode,
                                  Pageable pageable) {
        if (codes == null || codes.isEmpty()) {
            codes = null;
        }
        if (state == null || state.isEmpty()) {
            state = null;
        }
        if (biddingType == null || biddingType.isEmpty()) {
            biddingType = null;
        }
        if (vendorSelectionMethod == null || vendorSelectionMethod.isEmpty()) {
            vendorSelectionMethod = null;
        }
        if (contractType == null || contractType.isEmpty()) {
            contractType = null;
        }
        if (biddingPackageType == null || biddingPackageType.isEmpty()) {
            biddingPackageType = null;
        }
        if (org.apache.commons.lang3.StringUtils.isEmpty(query)) {
            query = null;
        }
        PermissionResultDto perm = permissionService.checkPermission(companyId, userId, BiddingPackage.class.getSimpleName());

        Page<BiddingPackage> pagedBiddingPackage = biddingPackageRepository.filterV2(companyId, codes, state,
                biddingType, vendorSelectionMethod, contractType, biddingPackageType, query,
                perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getOrg(),
                pageable);

        List<BiddingPackageDto> content = MapperUtils.map(pagedBiddingPackage.getContent(), BiddingPackageDto.class);

        Page<BiddingPackage> pagedBiddingPackageOther = biddingPackageRepository.filterV2(companyId, null,
                List.of("VENDOR_SELECTION_PLAN", "COST_ESTIMATED", "HANDLE_SITUATION"), List.of("DIRECT_PURCHASE", "DIRECT_NEGOTIATE", "SHORT_TENDER", "APPOINTING_DOMESTIC_CONTRACTOR"),
                null, null, null, query,
                perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getOrg(),
                pageable);
        List<BiddingPackageDto> contentOther = MapperUtils.map(pagedBiddingPackageOther.getContent(), BiddingPackageDto.class);

        for (BiddingPackageDto dto : content) {
            dto.setPartCodeCVDP(partCode.get(dto.getCode()));
        }
        for (BiddingPackageDto dto : contentOther) {
            dto.setPartCodeCVDP(partCode.get(dto.getCode()));
        }

        List<BiddingPackageDto> newList = new ArrayList<>();
        newList.addAll(content);
        newList.addAll(contentOther);

        return new PageImpl<>(newList, pageable, pagedBiddingPackage.getTotalElements() + pagedBiddingPackageOther.getTotalElements());
    }

    private List<PrInBiddingPackageDto> parseBiddingCostToFe(Long companyId, String biddingPackageCode) {
        List<BiddingCost> costs = biddingCostRepository.findByCompanyIdAndBiddingPackageCode(companyId, biddingPackageCode);

//        List<PrInBiddingPackageDto> prInBiddingPackageDtos = new ArrayList<>();
        HashMap<String, PrInBiddingPackageDto> prCosts = new HashMap<>();

        for (BiddingCost cost : costs) {
            if (!cost.getRefType().equals(PurchaseRequisition.class.getSimpleName())) continue;

            if (!prCosts.containsKey(cost.getRefId())) {
                prCosts.put(cost.getRefId(), PrInBiddingPackageDto.builder()
                        .prNumber(cost.getRefId())
                        .exchangeRate(cost.getExchangeRate())
                        .currency(cost.getCurrency())
                        .build());
            }

            if (cost.getType().equals(BiddingCostTypeEnum.LOGISTIC_COST.getValue())) {
                prCosts.get(cost.getRefId()).setLogisticCost(cost.getPrice());
            } else if (cost.getType().equals(BiddingCostTypeEnum.ESTIMATION_COST.getValue())) {
                prCosts.get(cost.getRefId()).setEstimatedCost(cost.getPrice());
            } else {
                prCosts.get(cost.getRefId()).setContingencyCost(cost.getPrice());
            }

        }

        return MapperUtils.map(prCosts.values(), PrInBiddingPackageDto.class);
    }

    //@Transactional(readOnly = true)
    public BiddingPackageDto findOneDetail(Long companyId, String code, String props) {
        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCompanyIdAndCodeAndStatus(companyId, code, ENTITY_ACTIVE);
        if (biddingPackageOptional.isEmpty()) {
            throw new BusinessException("bidding_package_not_found");
        }
        BiddingPackage biddingPackage = biddingPackageOptional.get();

        BiddingPackageDto biddingPackageDto = MapperUtils.map(biddingPackage, BiddingPackageDto.class);
        if (biddingPackage.getDeploymentTeamIds() != null) {
            String teamIdsStr = biddingPackage.getDeploymentTeamIds();
            List<String> teamIdList = Arrays.stream(teamIdsStr.split(","))
                    .map(String::trim)
                    .toList();
            biddingPackageDto.setDeploymentTeamIds(teamIdList);
        }

        List<DeploymentTeamDto> deploymentTeamDtos = deploymentTeamRepository.findByBiddingId(biddingPackageDto.getId())
                .stream()
                .map(policyDeployAndTeam -> {
                    return MapperUtils.map(policyDeployAndTeam, DeploymentTeamDto.class);
                }).collect(Collectors.toList());
        biddingPackageDto.setDeploymentTeam(deploymentTeamDtos);

        List<String> propList = new ArrayList<>();
        if (props != null) {
            propList = Arrays.asList(props.split(","));
        }

        List<DepartmentDto> listDepartment = request.getDepartment(biddingPackage.getCreateBy(), companyId, biddingPackage.getBuyerUnit(), "/department/filter");

        if (listDepartment.size() > 0) {
            biddingPackageDto.setBuyerUnitName(listDepartment.get(0).getName());
        }

        // get partNo of package
        List<String> partCodeList = biddingPackageRepository.getPartCodeByBiddingPackageCode(code);
        Collections.sort(partCodeList);
        biddingPackageDto.setPartCodeList(partCodeList);

        if (propList.contains("plan")) {
            Optional<VendorSelectionPlan> vendorSelectionPlan = StaticContextAccessor.getBean(VendorSelectionPlanRepository.class)
                    .findByCompanyIdAndBiddingPackageCodeAndStatus(companyId, code, ENTITY_ACTIVE);

            vendorSelectionPlan.ifPresent(selectionPlan -> biddingPackageDto.setVendorSelectionPlan(
                    MapperUtils.map(selectionPlan, VendorSelectionPlanDto.class)));
        }

        List<BpCancelProps> bpCancelProps = determineCancelProps(biddingPackage.getTask());
        biddingPackageDto.setBpCancelProps(bpCancelProps);

        List<BiddingPackagePart> parts = bpPartService.findByBiddingPackage(companyId, code);
        if (parts.size() > 0) {
            biddingPackageDto.setBpParts(parts);
        }

        // get Bidding Costs
        biddingPackageDto.setPrCosts(parseBiddingCostToFe(companyId, code));

        return biddingPackageDto;
    }

    //@Transactional(readOnly = true)
    public BiddingPackageDto findOne(Long companyId, String code) {
        return findOneDetail(companyId, code, null);
    }


    @Transactional
    public BiddingPackageDto createOrUpdate(Long companyId, String actor, BiddingPackageCreateUpdateCommand command) {
        LOGGER.info("Create or update bidding package in company '{}'", companyId);
        BiddingPackage biddingPackage;

        if (StringUtils.isEmpty(command.getCode())) {
            command.setCode(generateCode());
//            computingCost(companyId, command);
            biddingPackage = create(companyId, actor, command);
        } else {
//            computingCost(companyId, command);
            biddingPackage = update(companyId, actor, command);
        }
        return MapperUtils.map(biddingPackage, BiddingPackageDto.class);
    }

    public BiddingPackage extendBiddingPackage(Long companyId, String actor, String code, BiddingPackageExtendCommand command) {
        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCompanyIdAndCodeAndStatus
                (companyId, code, ENTITY_ACTIVE);
        if (biddingPackageOptional.isEmpty()) {
            throw new BusinessException("bidding_package_not_found");
        }
        BiddingPackage biddingPackage = biddingPackageOptional.get();
        if (!BiddingPackageEnum.CLOSE_BIDDING.getValue().equals(biddingPackage.getState())) {
            throw new BusinessException(BusinessCode.bidding_package_state_invalid);
        }
        boolean isValidNextState = stateService.validateNextState("bidding_package", "bidding_package",
                biddingPackage.getState(), command.getState());
        if (!isValidNextState) {
            throw new BusinessException(BusinessCode.next_state_not_invalid);
        }
        biddingPackage.setNewCloseTime(command.getRenewTime());
        biddingPackage.setFilterCloseTime(command.getRenewTime());
        biddingPackage.setState(command.getState());
        return biddingPackageRepository.save(biddingPackage);
    }

    public BiddingPackage updateBiddingTypeAndMethod(Long companyId, String actor, String code, BiddingTypeAndMethodUpdateCommand command) {
        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCompanyIdAndCodeAndStatus
                (companyId, code, ENTITY_ACTIVE);
        if (biddingPackageOptional.isEmpty()) {
            throw new BusinessException("bidding_package_not_found");
        }

        List<PolicyAndDeploy> checkEbidding = policyAndDeployRepository.findByBiddingIdAndPadStateInAndStatus(code,
                List.of(Constants.NEW, Constants.RETRIEVE, Constants.REJECT), ENTITY_ACTIVE);

        if (checkEbidding.size() == 0) {
            throw new BusinessException(ValidationCode.policy_deploy_is_not_existed);
        }

        BiddingPackage biddingPackage = biddingPackageOptional.get();
        biddingPackage.setBiddingType(command.getBiddingType());
        biddingPackage.setVendorSelectionMethod(command.getVendorSelectionMethod());
        return biddingPackageRepository.save(biddingPackage);
    }

    private Long grantToGroup(Long companyId, String uid, String biddingPackageCode) {
        String groupCode = String.format("%s.%s.%s", biddingPackageCode, BiddingPackage.class.getSimpleName(), biddingPackageCode);
        HashMap<String, Object> grantGroupDto = new HashMap<>() {{
            put("userId", uid);
            put("code", groupCode);
            put("type", "org");
            put("name", biddingPackageCode);
        }};
        JsonObject res = userService.createGroup(companyId, grantGroupDto);
        if (res != null) {
            Long grantGroup = res.getLong("id");

            // make share
            ShareCreateCommand cmd = ShareCreateCommand.builder()
                    .refType(BiddingPackage.class.getSimpleName())
                    .refId(biddingPackageCode)
                    .biddingPackageCode(biddingPackageCode)
                    .grantType("Group")
                    .grantId(String.valueOf(grantGroup))
                    .access(List.of(Constants.SHARE_ACCESS_READ))
                    .build();
            StaticContextAccessor.getBean(ShareService.class).updateOrCreate(companyId, uid, cmd);

            return grantGroup;
        }
        return null;
    }

    private BiddingPackageCreateUpdateCommand computingCost(Long companyId, BiddingPackageCreateUpdateCommand command) {
        List<PrInBiddingPackageCommand> prInBiddingPackageCommands = command.getPrCosts() != null
                ? command.getPrCosts() : new ArrayList<>();

        List<BiddingCostCommand> costs = new ArrayList<>();
        BigDecimal totalLogisticCost = BigDecimal.valueOf(0);
        BigDecimal totalContingencyCost = BigDecimal.valueOf(0);
        BigDecimal totalEstimationCost = BigDecimal.valueOf(0);

        for (PrInBiddingPackageCommand prInBiddingPackageCommand : prInBiddingPackageCommands) {
            BigDecimal exchangeRate = BigDecimal.valueOf(1);

            costs.add(BiddingCostCommand.builder()
                    .refId(prInBiddingPackageCommand.getPrNumber())
                    .refType(PurchaseRequisition.class.getSimpleName())
                    .biddingPackageCode(command.getCode())
                    .type(BiddingCostTypeEnum.LOGISTIC_COST.getValue())
                    .price(prInBiddingPackageCommand.getLogisticCost())
                    .exchangeRate(prInBiddingPackageCommand.getExchangeRate())
                    .currency(prInBiddingPackageCommand.getCurrency())
                    .build());

            costs.add(BiddingCostCommand.builder()
                    .refId(prInBiddingPackageCommand.getPrNumber())
                    .refType(PurchaseRequisition.class.getSimpleName())
                    .biddingPackageCode(command.getCode())
                    .type(BiddingCostTypeEnum.CONTINGENCY_COST.getValue())
                    .price(prInBiddingPackageCommand.getContingencyCost())
                    .exchangeRate(prInBiddingPackageCommand.getExchangeRate())
                    .currency(prInBiddingPackageCommand.getCurrency())
                    .build());

            costs.add(BiddingCostCommand.builder()
                    .refId(prInBiddingPackageCommand.getPrNumber())
                    .refType(PurchaseRequisition.class.getSimpleName())
                    .biddingPackageCode(command.getCode())
                    .type(BiddingCostTypeEnum.ESTIMATION_COST.getValue())
                    .price(prInBiddingPackageCommand.getEstimatedCost())
                    .exchangeRate(prInBiddingPackageCommand.getExchangeRate())
                    .currency(prInBiddingPackageCommand.getCurrency())
                    .build());

            if (!command.getCurrencyCode().equals(prInBiddingPackageCommand.getCurrency())) {
                exchangeRate = prInBiddingPackageCommand.getExchangeRate();
            }

            totalLogisticCost = totalLogisticCost.add(prInBiddingPackageCommand.getLogisticCost().multiply(exchangeRate));
            totalContingencyCost = totalContingencyCost.add(prInBiddingPackageCommand.getContingencyCost().multiply(exchangeRate));
            totalEstimationCost = totalEstimationCost.add(prInBiddingPackageCommand.getEstimatedCost().multiply(exchangeRate));
        }
        command.setCosts(costs);
//        command.setLogisticCost(totalLogisticCost); // giá trị logistic theo đơn hàng
        // giá trị dự phòng theo đơn hàng
//        if (command.getContingencyCost() == null) {
//            command.setContingencyCost(currencyService.roundUpByCode(companyId, command.getCurrencyCode(), totalContingencyCost));
//        }
//        // giá trị dự toán GT = dự toán theo ĐH + dự phòng + logistic
//        if (command.getEstimatedCost() == null) {
//            command.setEstimatedCost(currencyService.roundUpByCode(companyId, command.getCurrencyCode(),
//                    totalEstimationCost.add(command.getContingencyCost()).add(command.getLogisticCost())));
//        }
//        // giá trị GT = dự toán theo ĐH + logistic
//        if (command.getTotalAmount() == null) {
//            command.setTotalAmount(currencyService.roundUpByCode(companyId, command.getCurrencyCode(),
//                    totalEstimationCost.add(command.getLogisticCost())));
//        }
//        command.setTotalAmountInWord(NumToViet.num2String(command.getTotalAmount().longValue()));
//        command.setEstimatedCostInWord(NumToViet.num2String(command.getEstimatedCost().longValue()));

        return command;
    }

    private void updateListOfCost(Long companyId, String uid, String biddingPackageCode, List<BiddingCostCommand> costs) {
        // clean by biddingPackage
        biddingCostRepository.deleteByCompanyIdAndBiddingPackageCode(companyId, biddingPackageCode);

        biddingCostRepository.saveAll(
                costs.stream().map(item -> {
                    BiddingCost biddingCost = MapperUtils.map(item, BiddingCost.class);
                    biddingCost.setCompanyId(companyId);
                    biddingCost.setCreateBy(uid);
                    biddingCost.setUpdateBy(uid);
                    return biddingCost;
                }).collect(Collectors.toList())
        );
    }

    private BiddingPackage create(Long companyId, String actor, BiddingPackageCreateUpdateCommand command) {
        BiddingPackage biddingPackageBuilder = MapperUtils.map(command, BiddingPackage.class);
        biddingPackageBuilder.setCompanyId(companyId);
        biddingPackageBuilder.setName(command.getName().replace("\n", " "));
        biddingPackageBuilder.setCreateBy(actor);
        biddingPackageBuilder.setUpdateBy(actor);
        biddingPackageBuilder.setState(BiddingPackageEnum.NEW.getValue());
        biddingPackageBuilder.setExtensionNumber(Constants.INIT_EXTENSION_NUMBER);
        List<BiddingPackageCreateUpdateCommand.BiddingPackageItemCreateCommand> itemList = command.getItems();
        BigDecimal totalEstimateCost = itemList.stream()
                .map(BiddingPackageCreateUpdateCommand.BiddingPackageItemCreateCommand::getTotalAmount)
                .filter(totalAmount -> totalAmount != null) // loại bỏ các giá trị null nếu có
                .reduce(BigDecimal.ZERO, BigDecimal::add); // tính tổng các giá trị
        biddingPackageBuilder.setEstimatedCost(totalEstimateCost);
//        if (!command.getBuyers().isEmpty()) {
//            EmployeesCommand buyer = command.getBuyers().get(0);
//            biddingPackageBuilder.setBuyer(buyer.getCode());
//            biddingPackageBuilder.setBuyerFullName(buyer.getFullName());
//            biddingPackageBuilder.setEmail(buyer.getEmail());
//        }


        // default partCode has one part
        biddingPackageBuilder.setPartCodes(";1;");
        biddingPackageBuilder.setCurrentPartCodes(";1;");

        if (command.getDeploymentTeamIds() != null) {
            String deploymentTeamIds = String.join(",", command.getDeploymentTeamIds());
            biddingPackageBuilder.setDeploymentTeamIds(deploymentTeamIds);
        }

        //Neu la goi thau rut gon thi set trang thai
        if (biddingPackageBuilder.getBiddingType() != null && biddingPackageBuilder.getBiddingType()
                .equalsIgnoreCase(BiddingTypeEnum.SHORT_TENDER.getValue())) {
            biddingPackageBuilder.setBiddingPackageShortenState(BiddingPackageEnum.SHORT_NEW.getValue());
        }
        BiddingPackage biddingPackage = biddingPackageRepository.save(biddingPackageBuilder);

        List<PolicyDeployAndTeam> listTeam = new ArrayList<>();
        if (command.getDeploymentTeam() != null) {
            for (DeploymentTeamDto dto : command.getDeploymentTeam()) {
                PolicyDeployAndTeam policyDeployAndTeam = new PolicyDeployAndTeam();
                policyDeployAndTeam.setBiddingId(biddingPackage.getId());
                policyDeployAndTeam.setDeploymentTeamId(dto.getDeploymentTeamId());
                policyDeployAndTeam.setEmployeeId(dto.getEmployeeId());
                policyDeployAndTeam.setEmployeeName(dto.getEmployeeName());
                policyDeployAndTeam.setEmployeePart(dto.getEmployeePart());
                policyDeployAndTeam.setRole(dto.getRole());
                policyDeployAndTeam.setTime(dto.getTime());
                policyDeployAndTeam.setStatus(1);
//            policyDeployAndTeam.setPolicyDeployId(response.getId());
                policyDeployAndTeam.setDescription(dto.getDescription());
                policyDeployAndTeam.setGender(dto.getGender());
                policyDeployAndTeam.setEmail(dto.getEmail());
                policyDeployAndTeam.setHierarchyArea(dto.getHierarchyArea());
                policyDeployAndTeam.setGroupTeam(dto.getGroupTeam());
                policyDeployAndTeam.setNote(dto.getNote());
                if (dto.getDeploymentTeamId().equals("TEAM_TYPE_EXPERTISE_ESTIMATES")) {
                    policyDeployAndTeam.setPrNumber(String.valueOf(command.getPrNumbers()));
                }
                listTeam.add(policyDeployAndTeam);
            }
        }
        deploymentTeamRepository.saveAll(listTeam);
        // save cost
//        updateListOfCost(companyId, actor, biddingPackage.getCode(), command.getCosts());

        // create vendor short list
        if (command.getVendors() != null && command.getVendors().size() > 0) {
            biddingPackageVendorService.bulkUpdateOrCreateByBpCode(
                    biddingPackage.getCode(), command.getVendors(), actor, companyId);
        }

        Set<String> changedPrNumbers = new HashSet<>();
        if (!StringUtils.isEmpty(command.getPrNumbers())) {
            changedPrNumbers = Arrays.stream(command.getPrNumbers().split(",")).collect(Collectors.toSet());
        }
        // create bidding package item
        BpCreateOrUpdateDto createDto = BpCreateOrUpdateDto.builder()
                .actor(actor).items(command.getItems())
                .biddingPackageCode(biddingPackage.getCode())
                .prNumbers(command.getPrNumbers())
                .changedPrNumbers(changedPrNumbers)
                .build();
        applicationEventPublisher.publishEvent(new BpCreateOrUpdateEvent(companyId, createDto));

        //if bidding type is purchase regular, do not create cost estimating automatically
        Integer actionCostEstimate = (biddingPackage != null && biddingPackage.getType() != null &&
                biddingPackage.getType().equals(BiddingPackageTypeEnum.BP_TYPE_PURCHASE_REGULAR.getValue())) ? 0 : 1;

        // create cost estimating
        CostEstimatingDto costEstimatingDto = CostEstimatingDto.builder()
                .companyId(companyId)
                .createBy(actor)
                .createDate(new Date())
                .updateBy(actor)
                .modifiedDate(new Date())
                .status(ENTITY_ACTIVE)
                .biddingPackageId(biddingPackage.getId())
                .code(biddingPackage.getCode())
                .name(biddingPackage.getCode())
                .estimateDate(new Date())
                .estimateUserId(actor)
                .description(Constants.CREATE_COST_ESTIMATING_FROM_BP)
                .state(ProcurementPlanStateEnum.APPROVED.getValue())
                .type(actionCostEstimate) // 1 stands for creating, 2 stands for updating, 0 stands for doing nothing
                .build();
        applicationEventPublisher.publishEvent(new CostEstimatingCreateOrUpdateFromBpEvent(companyId, costEstimatingDto));

        // share to create-by
        List<String> prNumers = List.of(biddingPackage.getPrNumbers().split(","));
        //comment để bỏ phân quyền, cần thì un-commment
//        shareForOwerInPr(companyId, biddingPackage.getCode(), new HashSet<>(prNumers));

        // update package to PR
        StaticContextAccessor.getBean(PurchaseRequisitionService.class).updateBiddingPackageCodeToPr(companyId, prNumers);

        // create check list for buyer
        CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
                .biddingPackageCode(biddingPackage.getCode())
                .type(CheckListTypeEnum.CHECK_LIST_TYPE_40.getValue())
                .refType(BiddingPackage.class.getSimpleName())
                .refId(biddingPackage.getCode())
                .payload(CheckListPayloadDto.builder()
                        .type(BiddingPackage.class.getSimpleName())
                        .code(biddingPackage.getCode())
                        .name(biddingPackage.getName())
                        .build()
                )
                .requireDone(Constants.REQUIRE_ALL)
                .masterUid(biddingPackage.getCreateBy())
                .title("Tạo Chủ trương và Tổ triển khai")
                .involve(List.of(biddingPackage.getCreateBy()))
                .priority(biddingPackage.getPriority())
                .build();
        applicationEventPublisher.publishEvent(new AsyncCreateCheckListEvent(this, companyId, 0, null, createCheckListDto));

        prNumers.forEach(prNumber -> {
            //done job
            CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_20.getValue())
                    .refType(PurchaseRequisition.class.getSimpleName())
                    .refId(prNumber)
                    .state(ObjectAssignStateEnum.COMPLETED.getValue())
                    .userId(biddingPackage.getCreateBy())
                    .hardComplete(Constants.FORCE_UPDATE)
                    .build();
            applicationEventPublisher.publishEvent(new AsyncCompleteCheckListEvent(this, companyId, 0, null, completeCheckListDto));
        });

        //check neu la mua sam thong thuong thi state = new
        if (biddingPackage.getType() != null && biddingPackage.getType().equalsIgnoreCase(Constants.PURCHASE_REGULAR)) {
            biddingPackage.setState(Constants.NEW);
            biddingPackageRepository.save(biddingPackage);
        }

        return biddingPackage;
    }

    private BiddingPackage update(Long companyId, String actor, BiddingPackageCreateUpdateCommand command) {
//        computingCost(companyId, command);

        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCompanyIdAndCodeAndStatus
                (companyId, command.getCode(), ENTITY_ACTIVE);

        if (biddingPackageOptional.isEmpty()) {
            throw new BusinessException("bidding_package_not_found");
        }

        BiddingPackage biddingPackage = biddingPackageOptional.get();
        List<String> validState = Arrays.asList(BiddingPackageEnum.NEW.getValue(),
                BiddingPackageEnum.TRANSFERRING_ASSIGNMENT.getValue(),
                BiddingPackageEnum.TRANSFERRED_ASSIGNMENT.getValue()
        );
        if (!validState.contains(biddingPackage.getState())) {
            throw new BusinessException("bidding_package_state_invalid");
        }

//        collect current pr numbers, updated pr numbers to determine state of related purchase requisitions
        String originalPrNumbers = biddingPackage.getPrNumbers();

        List<String> originalPrNumberList = StringUtils.isEmpty(originalPrNumbers) ?
                new ArrayList<>() :
                Stream.of(originalPrNumbers.split(",")).collect(Collectors.toList());

        List<String> modifiedPrNumberList = StringUtils.isEmpty(command.getPrNumbers()) ?
                new ArrayList<>() :
                Stream.of(command.getPrNumbers().split(",")).collect(Collectors.toList());

        originalPrNumberList.addAll(modifiedPrNumberList);

        Set<String> changedPrNumbers = new HashSet<>(originalPrNumberList);

        if (command.getDeploymentTeamIds() != null) {
            String deploymentTeamIds = String.join(",", command.getDeploymentTeamIds());
            biddingPackage.setDeploymentTeamIds(deploymentTeamIds);
        }

        //update package
        MapperUtils.copy(command, biddingPackage, "code");
        biddingPackage.setUpdateBy(actor);
        BiddingPackage modifiedBiddingPackage = biddingPackageRepository.save(biddingPackage);
        processUpdate(command.getDeploymentTeam(), biddingPackage.getId());

        //if bidding type is purchase regular, do not create cost estimating automatically
        Integer actionCostEstimate = biddingPackage.getType().equals(BiddingPackageTypeEnum.BP_TYPE_PURCHASE_REGULAR.getValue()) ? 0 : 2;

        // update cost estimating
        CostEstimatingDto costEstimatingDto = CostEstimatingDto.builder()
                .companyId(companyId)
                .updateBy(actor)
                .modifiedDate(new Date())
                .status(biddingPackage.getStatus() != null ? biddingPackage.getStatus() : ENTITY_ACTIVE)
                .biddingPackageId(biddingPackage.getId())
                .code(biddingPackage.getCode())
                .name(biddingPackage.getCode())
                .estimateDate(new Date())
                .estimateUserId(actor)
                .description(Constants.CREATE_COST_ESTIMATING_FROM_BP)
                .state(ProcurementPlanStateEnum.APPROVED.getValue())
                .bpId(biddingPackage.getId())
                .actor(actor)
                .type(actionCostEstimate) // 1 stands for creating, 2 stands for updating, 0 stands for doing nothing
                .build();

        applicationEventPublisher.publishEvent(new CostEstimatingCreateOrUpdateFromBpEvent(companyId, costEstimatingDto));

        // save cost
        updateListOfCost(companyId, actor, biddingPackage.getCode(), command.getCosts());

        // create vendor short list
        if (command.getVendors() != null && command.getVendors().size() > 0) {
            biddingPackageVendorService.bulkUpdateOrCreateByBpCode(
                    biddingPackage.getCode(), command.getVendors(), actor, companyId);
        }

//        update bidding package item
        BpCreateOrUpdateDto createDto = BpCreateOrUpdateDto.builder()
                .actor(actor)
                .items(command.getItems())
                .biddingPackageCode(biddingPackage.getCode())
                .prNumbers(command.getPrNumbers())
                .changedPrNumbers(changedPrNumbers)
                .build();
        applicationEventPublisher.publishEvent(new BpCreateOrUpdateEvent(companyId, createDto));
        return modifiedBiddingPackage;
    }

    public void processUpdate(List<DeploymentTeamDto> deploymentTeamDtos, String biddingId) {
        if (ObjectUtils.isEmpty(deploymentTeamDtos)) return;
        // Get all existing records by biddingId
        List<PolicyDeployAndTeam> existingRecords = deploymentTeamRepository.findByBiddingId(biddingId);

        // Collect incoming IDs (those that are not null)
        Set<String> incomingIds = deploymentTeamDtos.stream()
                .map(DeploymentTeamDto::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 1. Delete records that are not in the incoming list
        for (PolicyDeployAndTeam existing : existingRecords) {
            if (!incomingIds.contains(existing.getId())) {
                deploymentTeamRepository.delete(existing);
            }
        }

        // 2. Create or update
        for (DeploymentTeamDto dto : deploymentTeamDtos) {
            if (dto.getId() == null) {
                // Create new
                PolicyDeployAndTeam newEntity = new PolicyDeployAndTeam();
                MapperUtils.copy(dto, newEntity);
                newEntity.setBiddingId(biddingId);
                newEntity.setDeploymentTeamId(dto.getDeploymentTeamId());
                // set other fields if needed
                deploymentTeamRepository.save(newEntity);
            } else {
                // Update existing
                Optional<PolicyDeployAndTeam> optional = deploymentTeamRepository.findById(dto.getId());
                if (optional.isPresent()) {
                    PolicyDeployAndTeam policyDeployAndTeam = optional.get();
                    policyDeployAndTeam.setEmail(dto.getEmail());
                    policyDeployAndTeam.setDeploymentTeamId(dto.getDeploymentTeamId());
                    policyDeployAndTeam.setEmployeeName(dto.getEmployeeName());
                    policyDeployAndTeam.setEmployeePart(dto.getEmployeePart());
                    policyDeployAndTeam.setEmployeeId(dto.getEmployeeId());
                    policyDeployAndTeam.setRole(dto.getRole());
                    policyDeployAndTeam.setTime(dto.getTime());
                    policyDeployAndTeam.setDescription(dto.getDescription());
                    policyDeployAndTeam.setGender(dto.getGender());
                    policyDeployAndTeam.setEmail(dto.getEmail());
                    policyDeployAndTeam.setHierarchyArea(dto.getHierarchyArea());
                    policyDeployAndTeam.setGroupTeam(dto.getGroupTeam());
                    policyDeployAndTeam.setNote(dto.getNote());
                    // update other fields if needed
                    deploymentTeamRepository.save(policyDeployAndTeam);
                }
            }
        }
    }

    public String generateCode() {
        List<BiddingPackage> list = biddingPackageRepository.getNewestBidding();
        int year = Year.now().getValue();
        if (list.size() == 0) {
            return "GT-" + year + "-0001";
        }
        BiddingPackage latest = list.get(0);
        String code = latest.getCode();

        List<String> arrayCode = new ArrayList<>(List.of(code.split("-")));
        if (arrayCode.size() > 2) {
            if (!arrayCode.get(1).equals(String.valueOf(year))) {
                return "GT-" + year + "-0001";
            } else {
                int dem = 4;
                String format = "%0" + dem + "d";

                return "GT-" + year + "-" + String.format(format, Integer.parseInt(arrayCode.get(2)) + 1);
            }
        } else {
            return "GT-" + year + "-0001";
        }

    }

    @Transactional
    public BiddingPackage changeState(Long companyId, String userId, String biddingPackageCode, String nextState, String reason) {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCodeAndStatus(biddingPackageCode,
                ENTITY_ACTIVE).orElseThrow(() -> new BusinessException(BusinessCode.bidding_package_not_found));

        if (biddingPackage.getState().equals(nextState)) return biddingPackage;

        if (!biddingPackage.getState().equals(BiddingPackageEnum.NEW.getValue()) &&
                nextState.equals(BiddingPackageEnum.COST_ESTIMATED.getValue())) {
            return biddingPackage;
        }

        if (Objects.equals(biddingPackage.getState(), BiddingPackageEnum.CANCEL.getValue())) {
            throw new BusinessException(BusinessCode.bidding_package_state_invalid);
        }

        boolean isExistNextState = stateService.checkNextState
                (Constants.BIDDING_PACKAGE, Constants.BIDDING_PACKAGE, nextState, biddingPackage.getState());

        if (!isExistNextState) {
            throw new BusinessException(BusinessCode.bidding_package_state_invalid);
        }

//        after tender invitation letter, price offer letter are approved, send email to shortlist vendors
//        update state of bidding package is invitation bidding
//        if state is already invitation bidding, no need to update
        if (BiddingPackageEnum.INVITATION_BIDDING.getValue().equals(biddingPackage.getState())
                && BiddingPackageEnum.INVITATION_BIDDING.getValue().equals(nextState)) {
            return biddingPackage;
        }

//        if state of bidding package is VENDOR SELECTION PLAN
//        and next state is TRANSFERRED ASSIGNMENT or TRANSFERRING ASSIGNMENT then no need to update state
//        that is related logic of policy and deploy
        if (BiddingPackageEnum.VENDOR_SELECTION_PLAN.getValue().equals(biddingPackage.getState())
                && List.of(BiddingPackageEnum.TRANSFERRING_ASSIGNMENT.getValue(),
                BiddingPackageEnum.TRANSFERRED_ASSIGNMENT.getValue()).contains(nextState)) {
            return biddingPackage;
        }

        if (BiddingPackageEnum.CLOSE_BIDDING.getValue().equals(nextState)) {
//            update evaluation
            biddingPackageItemService.changeStateQuotationByVendorSelectionPlan(companyId, null, biddingPackageCode);
            List<Long> numbersRelatedVendors = findNumbersRelatedVendor(companyId, biddingPackageCode, biddingPackage.getDocumentSentVendor(), "CLOSE_BIDDING");
            Long totalDocumentSentVendor = numbersRelatedVendors.get(0);
            Long totalVendorInShortlist = numbersRelatedVendors.get(1);
            String evaluation = determineEvaluate(nextState, totalDocumentSentVendor, biddingPackage.getBiddingType(),
                    totalVendorInShortlist);
            if (!StringUtils.isEmpty(evaluation)) {
                biddingPackage.setEvaluate(evaluation);
                if (evaluation.contains("ALLOW_OPEN")) {
                    // create check list for buyer
                    CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
                            .biddingPackageCode(biddingPackage.getCode())
                            .type(CheckListTypeEnum.CHECK_LIST_TYPE_170.getValue())
                            .refType(BiddingPackageLetter.class.getSimpleName())
                            .refId(biddingPackage.getCode())
                            .payload(CheckListPayloadDto.builder()
                                    .type(BiddingPackage.class.getSimpleName())
                                    .code(biddingPackage.getCode())
                                    .build()
                            )
                            .requireDone(Constants.REQUIRE_ALL)
                            .masterUid(biddingPackage.getCreateBy())
                            .title("Xử lý tình huống")
                            .involve(List.of(biddingPackage.getCreateBy()))
                            .build();
                    applicationEventPublisher.publishEvent(new AsyncCreateCheckListEvent(this, companyId, 0, null, createCheckListDto));
                } else {
                    // create check list for buyer
                    CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
                            .biddingPackageCode(biddingPackage.getCode())
                            .type(CheckListTypeEnum.CHECK_LIST_TYPE_180.getValue())
                            .refType(BiddingPackage.class.getSimpleName())
                            .refId(biddingPackage.getCode())
                            .payload(CheckListPayloadDto.builder()
                                    .type(BiddingPackage.class.getSimpleName())
                                    .code(biddingPackage.getCode())
                                    .build()
                            )
                            .requireDone(Constants.REQUIRE_ALL)
                            .masterUid(biddingPackage.getCreateBy())
                            .title("Mở thầu")
                            .involve(List.of(biddingPackage.getCreateBy()))
                            .build();
                    applicationEventPublisher.publishEvent(new AsyncCreateCheckListEvent(this, companyId, 0, null, createCheckListDto));
                }
            }

            // move and grant file to server
            HashMap<String, Object> fileCmd = new HashMap<>() {{
                put("biddingPackageCode", biddingPackageCode);
            }};
            //PREPARE NOTICE
            //get template notice
            FirebaseDataNotiDTO dataNoti = new FirebaseDataNotiDTO();
            dataNoti.setAction("CLOSE_TIME");
            dataNoti.setApplication("ebidding-bsr-service");
            dataNoti.setCollapseKey("CLOSE_TIME");
            dataNoti.setEvent("CLOSE_TIME");
            dataNoti.setCode("bsr.notiCloseTime");
            dataNoti.setArgs("code");
            dataNoti.setParams(List.of(biddingPackageCode));
            // prepare data
            Map<String, Object> map = new HashMap<>();
            map.put("biddingPackageCode", biddingPackage.getCode());
            map.put("biddingPackageName", biddingPackage.getName());
            map.put("closeTime", biddingPackage.getCloseTime());
            //send notice
//            eventService.prepareNotice(companyId, userId, dataNoti, map);
            FirebaseDto dto = new FirebaseDto();
            dto.setCid(companyId);
            dto.setUid(biddingPackage.getCreateBy());
            dto.setDataNoti(dataNoti);
            dto.setMap(map);
            applicationEventPublisher.publishEvent(new PushFirebaseNoticeEvent(new Object(), companyId, 1, null, dto));
            // job đóng thầu
            applicationEventPublisher.publishEvent(new AsyncMoveBidsEvent(this, companyId, 2, "AsyncMoveBidsEvent", fileCmd));
        }
//      if vendor selection method is one briefcase, approve general technical evaluation
//      then update state is NEGOTIATE_CONTRACTOR_SELECTION
//        if (BiddingPackageEnum.REPORT_TECHNICAL_PROPOSAL.getValue().equals(nextState) &&
//                (biddingPackage.getVendorSelectionMethod().equals(VendorSelectionMethodEnum.VSM_TWO_PHASE_ONE_BRIEFCASE.name()) ||
//                        biddingPackage.getVendorSelectionMethod().equals(VendorSelectionMethodEnum.VSM_ONE_PHASE_ONE_BRIEFCASE.name()))) {
//            nextState = BiddingPackageEnum.REVIEW_FINANCIAL_PROPOSAL.getValue();
//        }

        biddingPackage.setState(nextState);

        if (BiddingPackageEnum.CANCEL.getValue().equals(nextState)) {
            biddingPackage.setReason(reason);
            // disable all item
            biddingPackageItemService.changeStateByBiddingPackageCode(companyId, userId, biddingPackageCode,
                    BiddingPackageItemEnum.CANCELED.getValue());
            // check pr for change state
            HashMap<String, Object> cmd = new HashMap<>() {{
                put("prNumbers", Arrays.asList(biddingPackage.getPrNumbers().split(",")));
                put("biddingPackageCode", biddingPackage.getCode());
            }};
            applicationEventPublisher.publishEvent(new AsyncRevertPrEvent(this, companyId, 0, "revertPr", cmd));
        }
//        if open bidding package then update field evaluation is ALLOW OPEN
        if (BiddingPackageEnum.OPEN_BIDDING.getValue().equals(nextState)) {
            // Check list
            CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_180.getValue())
                    .refType(BiddingPackage.class.getSimpleName())
                    .refId(biddingPackageCode)
                    .state(ObjectAssignStateEnum.COMPLETED.getValue())
                    .userId(biddingPackage.getCreateBy())
                    .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                    .build();
            CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();
            if (biddingPackage.getVendorSelectionMethod().equals("VSM_ONE_PHASE_ONE_BRIEFCASE")
                    || biddingPackage.getVendorSelectionMethod().equals("VSM_TWO_PHASE_ONE_BRIEFCASE")) {
                createCheckListDto = CheckListCreateCommand.builder()
                        .biddingPackageCode(biddingPackageCode)
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_190.getValue())
                        .refType(BiddingDocument.class.getSimpleName())
                        .refId(biddingPackageCode)
                        .payload(CheckListPayloadDto.builder()
                                .type(BiddingPackage.class.getSimpleName())
                                .code(biddingPackageCode)
                                .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(companyId, biddingPackageCode))
                                .build()
                        )
                        .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                        .masterUid(biddingPackage.getCreateBy())
                        .title("Tao HSMT/HSYC")
                        .involve(List.of(biddingPackage.getCreateBy()))
                        .build();
            } else {
                createCheckListDto = CheckListCreateCommand.builder()
                        .biddingPackageCode(biddingPackageCode)
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_200.getValue())
                        .refType(BiddingDocument.class.getSimpleName())
                        .refId(biddingPackageCode)
                        .payload(CheckListPayloadDto.builder()
                                .type(BiddingPackage.class.getSimpleName())
                                .code(biddingPackageCode)
                                .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(companyId, biddingPackageCode))
                                .build()
                        )
                        .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                        .masterUid(biddingPackage.getCreateBy())
                        .title("Tao HSMT/HSYC")
                        .involve(List.of(biddingPackage.getCreateBy()))
                        .build();
            }


            CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                    .completeCommand(completeCheckListDto)
                    .createCommand(createCheckListDto)
                    .build();

            applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));

            biddingPackage.setEvaluate(BpEvaluateEnum.ALLOW_OPEN.getValue());
        }
        if (BiddingPackageEnum.OPEN_TECHNICAL_PROPOSAL.getValue().equals(nextState)) {
            biddingPackage.setEvaluate(BpEvaluateEnum.ALLOW_OPEN.getValue());
        }

        BpStateChangeDto data = BpStateChangeDto.builder()
                .biddingPackageCode(biddingPackageCode)
                .nextState(nextState)
                .build();
        applicationEventPublisher.publishEvent(new BpStateChangeEvent(companyId, data));

        // if invitation then update path for move bid files
        if (BiddingPackageEnum.INVITATION_BIDDING.getValue().equals(nextState)) {
            if (biddingPackage.getFolderPath() == null && biddingPackage.getCloseTime() != null) {
                String folderPath = String.format("%s/%s", biddingPackage.getCloseTime().getYear() + 1900, biddingPackage.getCode());
                biddingPackage.setFolderPath(folderPath);
            }
        }

        BiddingPackage newBiddingPackage = biddingPackageRepository.save(biddingPackage);
        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", BiddingPackage.class.getSimpleName());
            put("refId", biddingPackageCode);
            put("state", newBiddingPackage.getState());
            put("executedPerson", newBiddingPackage.getCreateBy());
            put("executedAt", new Timestamp((new Date()).getTime()));
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, companyId, 0, "AsyncChangeStateEvent", changeCmd));

        return newBiddingPackage;
    }

    @Transactional
    public void delete(Long companyId, String actor, String code) {
        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCompanyIdAndCodeAndStatus
                (companyId, code, ENTITY_ACTIVE);
        if (biddingPackageOptional.isEmpty()) {
            throw new BusinessException("bidding_package_not_found");
        }
        BiddingPackage biddingPackage = biddingPackageOptional.get();
        if (!BiddingPackageEnum.NEW.getValue().equals(biddingPackage.getState())) {
            throw new BusinessException("bidding_package_state_invalid");
        }
        biddingPackage.setStatus(Constants.ENTITY_INACTIVE);
        biddingPackage.setUpdateBy(actor);
        biddingPackage.setModifiedDate(Date.from(Instant.now()));
        biddingPackageRepository.save(biddingPackage);

//        inactive items belongs to bidding package
        biddingPackageItemService.deleteItemsByBiddingPackageCode(companyId, actor, code);

        // remove biddingCost
        updateListOfCost(companyId, actor, biddingPackage.getCode(), new ArrayList<>());

        BpDeleteDto data = BpDeleteDto.builder()
                .prNumbers(biddingPackage.getPrNumbers())
                .biddingPackageCode(code)
                .build();

//        update state of purchase requisition
        applicationEventPublisher.publishEvent(new BpDeleteEvent(companyId, data));
    }

    @Transactional(readOnly = true)
    public Page<BiddingPackageDto> filterAvailableBiddingPackages(Long companyId, String userId, String query, Pageable pageable) {
        if (StringUtils.isEmpty(query)) {
            query = "#";
        }
        Page<BiddingPackage> biddingPackages = biddingPackageRepository.filterAvailableBiddingPackages(companyId, query, pageable);
        List<BiddingPackageDto> dto = MapperUtils.map(biddingPackages.getContent(), BiddingPackageDto.class);
        return new PageImpl<>(dto, pageable, biddingPackages.getTotalElements());
    }

    @Transactional
    public BiddingPackageDto confirmItems(Long companyId, String userId, String code) {
        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCompanyIdAndCodeAndStatus
                (companyId, code, ENTITY_ACTIVE);
        if (biddingPackageOptional.isEmpty()) {
            throw new BusinessException("bidding_package_not_found");
        }
        Page<BiddingPackageItemDto> page = biddingPackageItemService.findByBiddingPackage(companyId, code, Pageable.unpaged());
        if (!page.hasContent()) {
            throw new BusinessException("bp_item_not_empty");
        }
        BiddingPackage biddingPackage = biddingPackageOptional.get();
        biddingPackage.setState(BiddingPackageEnum.VENDOR_SELECTION_PLAN.getValue());
        biddingPackage.setUpdateBy(userId);
        biddingPackage.setModifiedDate(Date.from(Instant.now()));
        BiddingPackage saved = biddingPackageRepository.save(biddingPackage);

        CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                .type(CheckListTypeEnum.CHECK_LIST_TYPE_60.getValue())
                .refType(BiddingPackage.class.getSimpleName())
                .refId(biddingPackage.getCode())
                .state(ObjectAssignStateEnum.COMPLETED.getValue())
                .userId(biddingPackage.getCreateBy())
                .hardComplete(Constants.FORCE_UPDATE)
                .build();

        CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
                .biddingPackageCode(biddingPackage.getCode())
                .type(CheckListTypeEnum.CHECK_LIST_TYPE_70.getValue())
                .refType(VendorSelectionPlan.class.getSimpleName())
                .refId(biddingPackage.getCode())
                .payload(CheckListPayloadDto.builder()
                        .type(BiddingPackage.class.getSimpleName())
                        .code(biddingPackage.getCode())
                        .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(companyId, biddingPackage.getCode()))
                        .build()
                )
                .requireDone(Constants.REQUIRE_ALL)
                .masterUid(biddingPackage.getCreateBy())
                .title("Tạo kế hoạch LCNT")
                .involve(List.of(biddingPackage.getCreateBy()))
                .build();

        CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                .completeCommand(completeCheckListDto)
                .createCommand(createCheckListDto)
                .build();

        applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));

        return MapperUtils.map(saved, BiddingPackageDto.class);
    }

    @Transactional(readOnly = true)
    public List<BpBdInterface> filterBpForLetter(Long companyId, String userId, String query) {
        if (StringUtils.isEmpty(query)) {
            query = null;
        }

        //them 2 ham rieng de loc rieng cho goi thau voi biddingType = DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER
        List<BpBdInterface> bpBdInterfaces = biddingPackageRepository.filterBpForTenderInvitationLetter(companyId, query);
        List<BpBdInterface> bpBdInterfacesForShortTender = biddingPackageRepository.filterBpForTenderInvitationLetterForShortTender(companyId, query, "DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER");
        bpBdInterfaces.addAll(bpBdInterfacesForShortTender);

        List<String> bpHadTenderInvitationLetters = biddingPackageRepository.listBpHadOnlyActiveLetter
                (companyId, Constants.TENDER_INVITATION_LETTER);

        List<String> bpHadTenderInvitationLettersForShortTender = biddingPackageRepository.listBpHadOnlyActiveLetterForShortTender
                (companyId, BiddingTypeEnum.SHORT_TENDER.getValue(), BiddingPackageEnum.VENDOR_SELECTION_PLAN.getValue(), BiddingPackageEnum.SHORT_NEW.getValue());

        bpHadTenderInvitationLetters.addAll(bpHadTenderInvitationLettersForShortTender);

        if (bpHadTenderInvitationLetters.isEmpty()) {
            return bpBdInterfaces;
        }
        return bpBdInterfaces.stream()
                .filter(item -> !bpHadTenderInvitationLetters.contains(item.getBiddingPackageCode())
                        || item.getBiddingType().toLowerCase().contains("short")) // neu la thau rut gon thi khong can HSCG
                .collect(Collectors.toList());

    }

    @Transactional(readOnly = true)
    public Page<BpBdInterface> filterGeneralBiddingPackage(Long companyId, String userId, BpGeneralCriteria criteria,
                                                           Pageable pageable) {
        Page<BpBdInterface> bpBdInterfaces;

        PermissionResultDto perm = permissionService.checkPermission(companyId, userId, BiddingPackage.class.getSimpleName());

        if (criteria == null) {
            bpBdInterfaces = biddingPackageRepository.filterByBiddingPackageAndBiddingDocument(
                    companyId, null, null, null, null,
                    null, null, null, null, null,
                    perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getOrg(),
                    pageable);
            return new PageImpl<>(bpBdInterfaces.getContent(), pageable, bpBdInterfaces.getTotalElements());
        }
        if (StringUtils.isEmpty(criteria.getQuery())) {
            criteria.setQuery(null);
        }
        if (criteria.getBiddingPackageState() == null || criteria.getBiddingPackageState().isEmpty()) {
            criteria.setBiddingPackageState(null);
        }
        if (criteria.getVendorSelectionMethod() == null || criteria.getVendorSelectionMethod().isEmpty()) {
            criteria.setVendorSelectionMethod(null);
        }
        if (criteria.getContractType() == null || criteria.getContractType().isEmpty()) {
            criteria.setContractType(null);
        }
        if (criteria.getBiddingType() == null || criteria.getBiddingType().isEmpty()) {
            criteria.setBiddingType(null);
        }
        if (criteria.getTypeDocument() == null || criteria.getTypeDocument().isEmpty()) {
            criteria.setTypeDocument(null);
        }
        if (criteria.getBiddingPackageType() == null || criteria.getBiddingPackageType().isEmpty()) {
            criteria.setBiddingPackageType(null);
        }
        if (StringUtils.isEmpty(criteria.getType())) {
            criteria.setType(null);
        }

        bpBdInterfaces = biddingPackageRepository.filterByBiddingPackageAndBiddingDocument
                (companyId, criteria.getQuery(), criteria.getBiddingDocumentState(),
                        criteria.getBiddingPackageState(), criteria.getVendorSelectionMethod(),
                        criteria.getContractType(), criteria.getBiddingType(),
                        criteria.getTypeDocument(), criteria.getBiddingPackageType(), criteria.getType(),
                        perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getOrg(),
                        pageable);
        return new PageImpl<>(bpBdInterfaces.getContent(), pageable, bpBdInterfaces.getTotalElements());
    }

    @Transactional(readOnly = true)
    public Page filterBPApplyForLetters(Long companyId, BpForLetterCriteria criteria, Pageable pageable) {
        Page<BpBdInterface> page;
        if (criteria == null) {
            return new PageImpl(List.of(), pageable, 0L);
        }

        if (StringUtils.isEmpty(criteria.getQuery())) {
            criteria.setQuery(null);
        }
        if (criteria.getBiddingPackageState() == null || criteria.getBiddingPackageState().isEmpty()) {
            criteria.setBiddingPackageState(null);
        }
        if (criteria.getBiddingDocumentState() == null || criteria.getBiddingDocumentState().isEmpty()) {
            criteria.setBiddingDocumentState(null);
        }
        if (criteria.getVendorSelectionMethod() == null || criteria.getVendorSelectionMethod().isEmpty()) {
            criteria.setVendorSelectionMethod(null);
        }
        if (criteria.getContractType() == null || criteria.getContractType().isEmpty()) {
            criteria.setContractType(null);
        }
        if (criteria.getBiddingType() == null || criteria.getBiddingType().isEmpty()) {
            criteria.setBiddingType(null);
        }

        if (criteria.getBiddingPackageType() == null || criteria.getBiddingPackageType().isEmpty()) {
            criteria.setBiddingPackageType(null);
        }
        if (StringUtils.isEmpty(criteria.getIncludeBiddingPackage())) {
            criteria.setIncludeBiddingPackage(null);
        }
        if (criteria.getBiddingPackageType() == null || criteria.getBiddingPackageType().isEmpty()) {
            criteria.setBiddingPackageType(null);
        }
        if (Constants.TENDER_INVITATION_LETTER.equals(criteria.getTypeLetter())) {
            page = biddingPackageRepository.filterForTenderInvitationLetter(companyId, criteria.getQuery(),
                    criteria.getBiddingPackageState(),
                    criteria.getBiddingDocumentState(),
                    criteria.getBiddingType(),
                    criteria.getVendorSelectionMethod(),
                    criteria.getContractType(),
                    criteria.getBiddingPackageType(),
                    criteria.getTypeLetter(), pageable);
            return new PageImpl(page.getContent(), pageable, page.getTotalElements());
        } else if (Constants.PRICE_OFFER_LETTER.equals(criteria.getTypeLetter())) {
            page = biddingPackageRepository.filterForOfferPriceLetter(companyId,
                    criteria.getQuery(),
                    criteria.getBiddingPackageState(),
                    criteria.getBiddingType(),
                    criteria.getVendorSelectionMethod(),
                    criteria.getContractType(),
                    criteria.getBiddingPackageType(),
                    criteria.getTypeLetter(),
                    criteria.getIncludeBiddingPackage(),
                    pageable);
            return new PageImpl(page.getContent(), pageable, page.getTotalElements());
        } else if (Constants.PURCHASE_REGULAR.equals(criteria.getType())) {
            page = biddingPackageRepository.filterForPurchaseRegular(companyId,
                    criteria.getQuery(),
                    criteria.getBiddingPackageState(),
                    criteria.getBiddingType(),
                    criteria.getVendorSelectionMethod(),
                    criteria.getContractType(),
                    criteria.getBiddingPackageType(),
//                    criteria.getTypeLetter(),
                    criteria.getIncludeBiddingPackage(),
                    Constants.PURCHASE_REGULAR,
                    pageable);
            return new PageImpl(page.getContent(), pageable, page.getTotalElements());
        }
        return new PageImpl(List.of(), pageable, 0L);
    }

    @Transactional
    public void changeContractType(Long companyId, @NonNull String biddingPackageCode, @NonNull String contractType) {
        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCompanyIdAndCodeAndStatus
                (companyId, biddingPackageCode, ENTITY_ACTIVE);
        if (biddingPackageOptional.isEmpty()) {
            throw new BusinessException("bidding_package_not_found");
        }
        BiddingPackage biddingPackage = biddingPackageOptional.get();
        biddingPackage.setContractType(contractType);
        biddingPackage.setModifiedDate(Date.from(Instant.now()));
        biddingPackageRepository.save(biddingPackage);
    }

    @Transactional(readOnly = true)
    public PortalBiddingPackageDto filterInterestedBiddingPackage(Long companyId, String biddingPackageCode, String vendorCode, String email) {
        List<String> availableVendorState = BpVendorStateEnum.available();
        List<PortalBiddingPackageInterface> dto = biddingPackageRepository.filterPortalBiddingPackage(biddingPackageCode, vendorCode, availableVendorState, PageRequest.of(0, 1000));
        if (dto.isEmpty()) {
            throw new BusinessException("bidding_package_not_found");
        }
        List<PortalBiddingPackageDto> mapper = MapperUtils.map(dto, PortalBiddingPackageDto.class);
        PortalBiddingPackageDto result = new PortalBiddingPackageDto();
        for (PortalBiddingPackageDto item : mapper) {
            if (item.getEmail().equals(email == null ? "" : email)) {
                result = item;
            }
            if (item.getNewCloseTime() != null) {
                item.setCloseBiddingDate(item.getNewCloseTime());
            } else {
                item.setCloseBiddingDate(item.getCloseTime());
            }
            if (item.getReleaseBiddingDocumentDate() != null) {
                item.setReleaseBiddingDocumentDate(item.getReleaseBiddingDocumentDate());
            } else {
                item.setReleaseBiddingDocumentDate(item.getBiddingDocumentReleaseDate());
            }
        }

        Optional<TenderNotice> tenderNotice = tenderNoticeRepository.findByBiddingCodeAndTypeAndStatusIn(biddingPackageCode, TENDER_INVITATION_NOTICE, Set.of(Constants.ENTITY_ACTIVE, Constants.STATE_COMPLETED));
        if (tenderNotice.isPresent()) {
            result.setStatusTenderNotice(tenderNotice.get().getStatusBidding());
        }
        return result;
    }

    public void reminderPackageExpired(Long companyId, String biddingPackageCode, Date closeBiddingDate, String cmd, String action) {
        HashMap<String, Object> content = new HashMap<>();
        content.put("companyId", companyId);
        content.put("biddingPackageCode", biddingPackageCode);
        content.put("expireDate", closeBiddingDate);

        String transactionId = String.format("%s.%s", biddingPackageCode, action);

        ScheduleJobDto payload = ScheduleJobDto.builder()
                .companyId(companyId)
                .requesterId("system")
                .transactionId(transactionId)
                .objectId(biddingPackageCode)
                .action(action)
                .dateSchedule(closeBiddingDate)
                .event(ScheduleEventEnum.SCHEDULE_EVENT_BIDDING_PACKAGE.getValue())
                .cmd(cmd)
                .payload(content)
                .build();

        StaticContextAccessor.getBean(ScheduleService.class).createReminder(payload);
    }

    public void executeReminderClosePackage(Long companyId, String biddingPackageCode, Date closeBiddingDate) {
//        reminderClosePackage(companyId, biddingPackageCode, closeBiddingDate, Constants.CMD_DELETE); // hủy trước
        reminderPackageExpired(companyId, biddingPackageCode, closeBiddingDate, Constants.CMD_UPDATE, ScheduleActionEnum.CLOSE_PACKAGE.getValue()); // tạo lại sau
    }

    public HashMap resetScheduleClosePackage(Long companyId) {
        List<BiddingPackage> biddingPackages = biddingPackageRepository.findByCompanyIdAndStatusAndStateIn(
                companyId, ENTITY_ACTIVE, BiddingPackageEnum.getStateReminderCloseBidding());
        if (biddingPackages.isEmpty()) return new HashMap<>();

        List<String> objectLists = new ArrayList<>();

        biddingPackages.forEach(biddingPackage -> {
            if (biddingPackage.getLastCloseDate() == null || biddingPackage.getLastCloseDate().compareTo(new Date()) <= 0)
                return;
            objectLists.add(biddingPackage.getCode());
            // send schedule to close package
            executeReminderClosePackage(companyId, biddingPackage.getCode(), biddingPackage.getLastCloseDate());
        });

        return new HashMap<String, Object>() {{
            put("count", objectLists.size());
            put("list", objectLists);
        }};
    }

    @Transactional
    public void updateOpenAndCloseTime(Long companyId, String biddingPackageCode, Date closeBiddingDate,
                                       Date openBiddingDate, String nextState, Date biddingDocumentPublish, Date portalOnPublishDate) {
        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCompanyIdAndCodeAndStatus
                (companyId, biddingPackageCode, ENTITY_ACTIVE);
        if (biddingPackageOptional.isEmpty()) {
            throw new BusinessException("bidding_package_not_found");
        }
        BiddingPackage biddingPackage = biddingPackageOptional.get();

        biddingPackage.setOpenTime(openBiddingDate);
        biddingPackage.setCloseTime(closeBiddingDate);
        if (biddingPackage.getNewCloseTime() == null) {
            biddingPackage.setFilterCloseTime(closeBiddingDate);
        }
        if (!StringUtils.isEmpty(nextState)) {
            if (!BiddingPackageEnum.EXTEND.getValue().equals(biddingPackage.getState())) {
                biddingPackage.setState(nextState);
            }
//            set default value for 2 field after changing state of bidding package is INVITATION BIDDING
            if (BiddingPackageEnum.INVITATION_BIDDING.getValue().equals(nextState)) {
                biddingPackage.setEvaluate(BpEvaluateEnum.ALLOW_EXTEND.getValue());
                biddingPackage.setDocumentSentVendor(0L);
            }
        }
        biddingPackage.setBiddingDocumentPublish(biddingDocumentPublish);
        biddingPackage.setPortalOnPublishDate(portalOnPublishDate);
        biddingPackageRepository.save(biddingPackage);

        // send schedule to close package
        executeReminderClosePackage(companyId, biddingPackageCode, biddingPackage.getLastCloseDate());
    }

    @Transactional
    public void updateInfoRelateExtensionLetter(Long companyId, String uid, String biddingPackageCode, Date newCloseDate,
                                                Date newOpenDate, Long latestExtensionNumber) {
        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCompanyIdAndCodeAndStatus
                (companyId, biddingPackageCode, ENTITY_ACTIVE);
        if (biddingPackageOptional.isEmpty()) {
            throw new BusinessException("bidding_package_not_found");
        }

        BiddingPackage biddingPackage = biddingPackageOptional.get();

        biddingPackage.setNewCloseTime(newCloseDate);
        biddingPackage.setFilterCloseTime(newCloseDate);
        biddingPackage.setNewOpenTime(newOpenDate);
        biddingPackage.setExtensionNumber(latestExtensionNumber);
        biddingPackage.setState(BiddingPackageEnum.EXTEND.getValue());
        biddingPackageRepository.save(biddingPackage);

//        update state of part in bidding package
        bpPartService.changeStateByBiddingPackage(companyId, biddingPackageCode, BiddingPackageEnum.EXTEND.getValue());

        // update info of tender notice
        List<String> biddingTypes = List.of("DOMESTIC_NORMAL_COMPETITIVE_OFFER", "REGULAR_FOREIGN_COMPETITIVE_OFFER",
                "INTERNATIONAL_OPEN_BIDDING", "DOMESTIC_OPEN_BIDDING");
        if (biddingTypes.contains(biddingPackage.getBiddingType())) {
            //@TODO need add type
            StaticContextAccessor.getBean(TenderNoticeService.class).updateNewOpenClosed(companyId, uid,
                    biddingPackageCode, null, newOpenDate, newCloseDate);
        }
        // send schedule to close package
        executeReminderClosePackage(companyId, biddingPackageCode, biddingPackage.getLastCloseDate());
    }

    @Transactional
    public void updateDocumentSentVendor(Long companyId, String biddingPackageCode) {
        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCompanyIdAndCodeAndStatus
                (companyId, biddingPackageCode, ENTITY_ACTIVE);
        if (biddingPackageOptional.isEmpty()) {
            throw new BusinessException("bidding_package_not_found");
        }
        BiddingPackage biddingPackage = biddingPackageOptional.get();
        List<Long> numbersRelatedVendors = findNumbersRelatedVendor(companyId, biddingPackageCode, biddingPackage.getDocumentSentVendor(), "DELIVERY");
        Long totalDocumentSentVendor = numbersRelatedVendors.get(0);
        Long totalVendorInShortlist = numbersRelatedVendors.get(1);
        String evaluate = determineEvaluate(biddingPackage.getState(), totalDocumentSentVendor, biddingPackage.getBiddingType(),
                totalVendorInShortlist);
        biddingPackage.setDocumentSentVendor(totalDocumentSentVendor + 1);
        if (!StringUtils.isEmpty(evaluate)) {
            biddingPackage.setEvaluate(evaluate);
        }

        biddingPackageRepository.save(biddingPackage);
    }

    @Transactional
    public void updateTimesRelateBiddingDocument(Long companyId, String biddingPackageCode,
                                                 Long effectiveBiddingDocumentTime,
                                                 String effectiveBiddingDocumentUnit,
                                                 Long bidEffectiveCoverTime,
                                                 String bidEffectiveCoverUnit) {
        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCompanyIdAndCodeAndStatus
                (companyId, biddingPackageCode, ENTITY_ACTIVE);
        if (biddingPackageOptional.isEmpty()) {
            throw new BusinessException("bidding_package_not_found");
        }
        BiddingPackage biddingPackage = biddingPackageOptional.get();
        biddingPackage.setEffectiveBiddingDocumentTime(effectiveBiddingDocumentTime);
        biddingPackage.setEffectiveBiddingDocumentUnit(effectiveBiddingDocumentUnit);
        biddingPackage.setBidEffectiveCoverTime(bidEffectiveCoverTime);
        biddingPackage.setBidEffectiveCoverUnit(bidEffectiveCoverUnit);
        biddingPackageRepository.save(biddingPackage);
    }

    private Date getReOfferPartExpirationTime(List<BpPartCreateUpdateCommand> bpCommands) {
        for (BpPartCreateUpdateCommand bpCommand : bpCommands) {
            if (bpCommand.getReOfferExpirationTime() != null) return bpCommand.getReOfferExpirationTime();
        }
        return null;
    }

    @Transactional
    public void updateStateByHandleSituationLetter(Long companyId, String biddingPackageCode,
                                                   List<BpPartCreateUpdateCommand> bpCommands, Date expireTime) {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCompanyIdAndCodeAndStatus(
                        companyId, biddingPackageCode, ENTITY_ACTIVE)
                .orElse(null);

        if (biddingPackage == null) return;

        if (bpCommands != null)
            bpPartService.changeState(companyId, biddingPackageCode, bpCommands);

        expireTime = expireTime == null ? getReOfferPartExpirationTime(bpCommands) : expireTime;

        if (!biddingPackage.getState().equals(BiddingPackageEnum.HANDLE_SITUATION.getValue()) || expireTime != null) {
            if (!biddingPackage.getState().equals(BiddingPackageEnum.HANDLE_SITUATION.getValue())) {
                biddingPackage.setState(BiddingPackageEnum.HANDLE_SITUATION.getValue());
            }

            if (expireTime != null) {
                biddingPackage.setReOfferExpirationTime(expireTime);
            }

            biddingPackage.setModifiedDate(Date.from(Instant.now()));
            biddingPackageRepository.save(biddingPackage);

            // create job change state of re-offer
            if (expireTime != null) {
                reminderPackageExpired(companyId, biddingPackageCode, expireTime, Constants.CMD_UPDATE,
                        ScheduleActionEnum.DEADLINE_RE_OFFER.name());
            }
        }
    }

    @Transactional
    public void expiredReOfferInPart(Long companyId, String userId, String biddingPackageCode, String nextPartState, String reason) {
        bpPartService.changeStateByStates(companyId, biddingPackageCode, List.of(BpPartStateEnum.RE_OFFER.name()),
                nextPartState);

        // @@@TODO : move file
        moveAndGrantBidsByPackage(companyId, userId, biddingPackageCode);
    }

    public List<Long> findNumbersRelatedVendor(Long companyId, String biddingPackageCode, Long currentDocumentSentVendor, String step) {
        Pageable pageable = PageRequest.of(0, 10000);

        Page<BiddingPackageVendorDto> generalBiddingPackageVendor = biddingPackageVendorService.findByBiddingPackage(companyId,
                biddingPackageCode, null, null, null, null,
                null, null, pageable);

//        total vendors in short list
        long totalVendorInShortlist = 0L;

//        total vendors sent document bidding
        long totalDocumentSentVendor = currentDocumentSentVendor == null ? 0 : currentDocumentSentVendor;
        if (generalBiddingPackageVendor.hasContent()) {
            totalVendorInShortlist = generalBiddingPackageVendor.getTotalElements();

//            find vendors sent document bidding
            List<BiddingPackageVendorDto> documentSentVendors = generalBiddingPackageVendor.getContent().stream()
                    .filter(item -> BpVendorStateEnum.APPROVED.getValue().equals(item.getState()))
                    .collect(Collectors.toList());
            totalDocumentSentVendor = documentSentVendors.size();
            if (step.equals("DELIVERY")) {
                totalDocumentSentVendor += 1;
            }
        }
        return List.of(totalDocumentSentVendor, totalVendorInShortlist);
    }

    private String determineEvaluate(String biddingPackageState, Long totalDocumentSentVendor, String biddingType,
                                     Long totalVendorInShortlist) {
        //        determine condition to open bidding, request open bidding, extension bidding
        List<String> normalBiddingType = List.of(BiddingTypeEnum.DOMESTIC_OPEN_BIDDING.name()
//                BiddingTypeEnum.INTERNATIONAL_OPEN_BIDDING.name(),
//                BiddingTypeEnum.DOMESTIC_NORMAL_COMPETITIVE_OFFER.name(),
//                BiddingTypeEnum.COMPARE_COMPETITIVE_QUOTE.name(),
//                BiddingTypeEnum.COMPARE_COMPETITIVE_QUOTE_MACHINE.name(),
//                BiddingTypeEnum.REGULAR_FOREIGN_COMPETITIVE_OFFER.name()
        );

        List<String> otherBiddingType = List.of(
//                BiddingTypeEnum.DOMESTIC_LIMITED_BIDDING.name(),
//                BiddingTypeEnum.INTERNATIONAL_LIMITED_BIDDING.name(),
                BiddingTypeEnum.DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER.name()
//                BiddingTypeEnum.INTERNATIONAL_SHORT_TERM_COMPETITIVE_OFFER.name()
        );
        List<String> appointingType = List.of(
                BiddingTypeEnum.APPOINTING_DOMESTIC_CONTRACTOR.name()
//                BiddingTypeEnum.DIRECT_NEGOTIATE_LESS_50.name(),
//                BiddingTypeEnum.APPOINTING_FOREIGN_CONTRACTOR.name()
        );

        if (BiddingPackageEnum.CLOSE_BIDDING.getValue().equals(biddingPackageState)) {
            if (totalDocumentSentVendor >= 3 || appointingType.contains(biddingType)) {
                return BpEvaluateEnum.ALLOW_OPEN.getValue();
            } else {
                if (normalBiddingType.contains(biddingType)) {
                    return BpEvaluateEnum.ALLOW_REQUEST_OPEN.getValue()
                            .concat(",")
                            .concat(BpEvaluateEnum.ALLOW_EXTEND.getValue());
                }
                if (otherBiddingType.contains(biddingType) && totalDocumentSentVendor < totalVendorInShortlist) {
                    return BpEvaluateEnum.ALLOW_REQUEST_OPEN.getValue()
                            .concat(",")
                            .concat(BpEvaluateEnum.ALLOW_EXTEND.getValue());
                }
            }
        } else if (BiddingPackageEnum.INVITATION_BIDDING.getValue().equals(biddingPackageState)
                && biddingType != null) {
            if (normalBiddingType.contains(biddingType)) {
                return BpEvaluateEnum.ALLOW_EXTEND.getValue();
            }
            if (otherBiddingType.contains(biddingType) && totalDocumentSentVendor < totalVendorInShortlist) {
                return BpEvaluateEnum.ALLOW_EXTEND.getValue();
            }
        }
        return null;
    }

    // Thực hiện hủy các phần của 1 gói thầu
    public void cancelPartOf(Long companyId, String userId, String code, List<String> partCodes) {
        if (partCodes.contains("ALL") || partCodes.contains("all")) {
            changeState(companyId, userId, code, BiddingPackageEnum.CANCEL.getValue(), "cancel part");
            // update currentCode
            updatePartCode(code, new ArrayList<>(), null, null, null);

        } else {
            // cancel each part
            biddingPackageItemService.changeStateByPartCodeAndBiddingPackageCode(companyId, userId, code, partCodes,
                    BiddingPackageItemEnum.CANCELED.getValue());

//            update state of part in bidding package
            List<BpPartCreateUpdateCommand> commands = new ArrayList<>();
            for (String part : partCodes) {
                BpPartCreateUpdateCommand bpPartCreateUpdateCommand = BpPartCreateUpdateCommand.builder()
                        .state(BiddingPackageEnum.CANCEL.getValue())
                        .partCode(part)
                        .build();
                commands.add(bpPartCreateUpdateCommand);
            }
            bpPartService.changeState(companyId, code, commands);
            // update currentPartCodes
            updateCurrentPartCodeAfterCancel(code, partCodes);
        }

    }

    // hủy toàn bộ các đối tượng liên quan gói thầu
    public void cancelObjectRelationNotCompletedYet(Long companyId, String code) {
        //TODO: liệt kê tất cả các đối tượng thuộc gói thầu
        // BiddingPackageLetterService
        StaticContextAccessor.getBean(BiddingPackageLetterService.class).cancelIfNotCompleteYetByPackage(companyId, code);
    }

    /**
     * only canncel package when have not plan for select vendor
     *
     * @param companyId
     * @param userId
     * @param code
     * @param partCodes
     */
    public void hardCancelPartOf(Long companyId, String userId, String code, List<String> partCodes) {
        // check status of package befor cancel
        BiddingPackage biddingPackage = biddingPackageRepository.findByCodeAndStatus(code, ENTITY_ACTIVE)
                .orElseThrow(() -> new BusinessException(BusinessCode.bidding_package_not_found));
        if (!BiddingPackageEnum.getStateCanHardCanceled().contains(biddingPackage.getState())) {
            throw new BusinessException(BusinessCode.bidding_package_state_invalid_for_cancel);
        }

        this.cancelPartOf(companyId, userId, code, partCodes);
        this.cancelObjectRelationNotCompletedYet(companyId, code);
    }

    // Kiểm tra gói thầu có đơn hàng > 5 tỉ
    public Boolean hasPrOverPriceCeiling(Long companyId, String userId, String code) {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCodeAndStatus(code, ENTITY_ACTIVE)
                .orElseThrow(() -> new BusinessException("bidding_package_not_found"));

        List<String> prNumbers = List.of(biddingPackage.getPrNumbers().split(","));

        PurchaseRequisition purchaseRequisition = purchaseRequisitionRepository.findTopByCompanyIdAndPrNumberInAndStatusOrderByTotalBaseAmountDesc(
                companyId, prNumbers, ENTITY_ACTIVE);

        if (purchaseRequisition.getTotalBaseAmount().compareTo(new BigDecimal("5000000000.0")) > 0) {
            return Boolean.TRUE;
        } else {
            return Boolean.FALSE;
        }
    }

    // gói thầu chưa đơn hàng thượng khẩn
    public Boolean hasPrByPriority(Long companyId, String userId, String code, List<String> priorities) {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCodeAndStatus(code, ENTITY_ACTIVE)
                .orElseThrow(() -> new BusinessException("bidding_package_not_found"));

        List<String> prNumbers = List.of(biddingPackage.getPrNumbers().split(","));

        return purchaseRequisitionRepository.existsByCompanyIdAndPrNumberInAndPriorityInAndStatus(
                companyId, prNumbers, priorities, ENTITY_ACTIVE);
    }

    public void updatePartCode(String code, List<String> partCodes, String durationOfContract, String deliveryTerm, String warrantyPeriod) {
        String currentPartCodes = StringFormat.convertToString(partCodes, ";");

        BiddingPackage biddingPackage = biddingPackageRepository.findByCodeAndStatus(code, ENTITY_ACTIVE).orElseThrow(() -> new BusinessException("bidding_package_not_found"));
        biddingPackage.setCurrentPartCodes(currentPartCodes);
        if (biddingPackage.getPartCodes() == null
                || (biddingPackage.getPartCodes().length() < currentPartCodes.length())) {
            biddingPackage.setPartCodes(currentPartCodes);
        }

        if (!StringUtils.isEmpty(durationOfContract)) {
            biddingPackage.setDurationOfContract(durationOfContract);
        }

        if (!StringUtils.isEmpty(deliveryTerm)) {
            biddingPackage.setDeliveryTerm(deliveryTerm);
        }

        if (!StringUtils.isEmpty(warrantyPeriod.toString())) {
            biddingPackage.setWarrantyPeriod(warrantyPeriod);
        }
        biddingPackageRepository.save(biddingPackage);
    }

    public void updateCurrentPartCodeAfterCancel(String code, List<String> canceledPartCodes) {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCodeAndStatus(code, ENTITY_ACTIVE)
                .orElseThrow(() -> new BusinessException("bidding_package_not_found"));

        if (biddingPackage.getCurrentPartCodes() != null) {
            List<String> currentPartCodes = new ArrayList<>(StringFormat.parsToList(biddingPackage.getCurrentPartCodes(), ";"));
            currentPartCodes.removeAll(canceledPartCodes);

            if (currentPartCodes.isEmpty()) biddingPackage.setCurrentPartCodes(null);
            else biddingPackage.setCurrentPartCodes(StringFormat.convertToString(currentPartCodes, ";"));

            biddingPackageRepository.save(biddingPackage);
        }
    }

    public void updateEstimateCost(String code, String overCostEstimate) {
        Optional<BiddingPackage> biddingPackage = biddingPackageRepository.findByCodeAndStatus(code, ENTITY_ACTIVE);

        if (biddingPackage.isPresent()) {
            biddingPackage.get().setOverCostEstimate(overCostEstimate);
        }
    }

    @Transactional
    public void cancelEvaluationInBiddingPackage(Long companyId, String actorId, String biddingPackageCode, BiddingPackageCancelCommand command, String action) {
        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCompanyIdAndCodeAndStatus
                (companyId, biddingPackageCode, ENTITY_ACTIVE);
        if (biddingPackageOptional.isEmpty()) {
            throw new BusinessException("bidding_package_not_found");
        }
        BiddingPackage biddingPackage = biddingPackageOptional.get();
        if (Constants.DIRECT_ACTION.equals(action)) {
            if (!(BiddingPackageEnum.VENDOR_SELECTION_COMPLETE.getValue().equals(biddingPackage.getState())
                    || BiddingPackageEnum.REVIEW_BIDS.getValue().equals(biddingPackage.getState())
                    || BiddingPackageEnum.REVIEW_TECHNICAL_PROPOSAL.getValue().equals(biddingPackage.getState())
            )) {
                throw new BusinessException("bidding_package_state_invalid");
            }
        }
//        List<String> oneBriefcase = List.of(VendorSelectionMethodEnum.VSM_ONE_PHASE_ONE_BRIEFCASE.name(),
//                VendorSelectionMethodEnum.VSM_TWO_PHASE_ONE_BRIEFCASE.name());
//        List<String> twoBriefcase = List.of(VendorSelectionMethodEnum.VSM_ONE_PHASE_TWO_BRIEFCASE.name(),
//                VendorSelectionMethodEnum.VSM_TWO_PHASE_TWO_BRIEFCASE.name());
//        if (oneBriefcase.contains(biddingPackage.getVendorSelectionMethod())) {
//            biddingPackage.setState(BiddingPackageEnum.REVIEW_BIDS.getValue());
//        } else if (twoBriefcase.contains(biddingPackage.getVendorSelectionMethod())) {
//            biddingPackage.setState(BiddingPackageEnum.REVIEW_TECHNICAL_PROPOSAL.getValue());
//        }
        String task = generateTask();
        command.setTask(task);
        String cancelReason = null;
        List<BiddingPackageCancelCommand> cancelCommands = new ArrayList<>();
        try {
            if (!StringUtils.isEmpty(biddingPackage.getCancelReason())) {
                cancelCommands.addAll(Arrays.asList(objectMapper.readValue(biddingPackage.getCancelReason(), BiddingPackageCancelCommand[].class)));
            }
            cancelCommands.add(command);
            if (cancelCommands.size() > 0) {
                cancelReason = objectMapper.writeValueAsString(cancelCommands);
            }
            biddingPackage.setCancelReason(cancelReason);
        } catch (JsonProcessingException exception) {
            LOGGER.error(exception.getMessage());
            throw new BusinessException("object_json_invalid");
        }
        biddingPackage.setModifiedDate(Date.from(Instant.now()));
        biddingPackage.setUpdateBy(actorId);
        if (StringUtils.isEmpty(biddingPackage.getTask())) {
            biddingPackage.setTask(task);
        } else {
            biddingPackage.setTask(biddingPackage.getTask() + "," + task);
        }
        biddingPackageRepository.save(biddingPackage);

        BpEvaluationCancelDto dto = BpEvaluationCancelDto.builder()
                .actorId(actorId)
                .biddingPackageCode(biddingPackageCode)
                .task(task)
                .vendorSelectionMethod(biddingPackage.getVendorSelectionMethod())
                .bpState(biddingPackage.getState())
                .build();

        applicationEventPublisher.publishEvent(new BpEvaluationCancelEvent(companyId, dto));
    }

    private String generateTask() {
        return UUID.randomUUID().toString();
    }

    private List<BpCancelProps> determineCancelProps(String task) {
        try {
            List<BpCancelProps> result = new ArrayList<>();
            if (!org.apache.commons.lang3.StringUtils.isEmpty(task)) {
                List<String> tasks = Arrays.stream(task.split(",")).collect(Collectors.toList());
                for (int i = 0; i < tasks.size(); i++) {
                    BpCancelProps item = BpCancelProps.builder()
                            .number(i + 1)
                            .task(tasks.get(i))
                            .build();
                    result.add(item);
                }
            }
            return result;

        } catch (Exception ex) {
            LOGGER.error(ex.getMessage());
            return new ArrayList<>();
        }
    }

    // cập nhật điều chỉnh dự toán cho phần và các item

    /**
     * * Về giá của từng item:
     * báo giá item của nhà thầu kiến nghị trúng thầu từ field newPricePerItem với type = NEGOTIATION_PROTOCOL
     * ở bảng bidding_package_item_quotation
     * Lưu thông tin vào field price_per_unit_new bảng bidding_package_item
     * * Về giá tổng chung:
     * Tại bảng vendor_selection_part, cần lưu giá tổng điều chỉnh dự toán (thêm cột mới) tương đương với
     * cột general_total_amount
     *
     * @param cid
     * @param biddingPackageCode
     * @param partCodes
     */
    public void syncAdjustAmount(Long cid, String biddingPackageCode, String vendorCode, Set<String> partCodes) {
        // lấy danh sách item báo giá theo phần
        List<BiddingPackageItemQuotation> biddingPackageItemQuotations = biddingPackageItemQuotationRepository.
                findByVendorIdAndBiddingCodeAndPartCodeInAndType(vendorCode, biddingPackageCode, partCodes, QuotationTypeEnum.NEGOTIATION_PROTOCOL.getValue());

        // apply tới biddingPackageItem
        if (biddingPackageItemQuotations.isEmpty()) throw new BusinessException(BusinessCode.not_found);

        HashMap<String, BigDecimal> newPricePerItemByItemId = new HashMap<>();
        HashMap<String, BigDecimal> totalAmountByPartCode = new HashMap<>();

        // @@@ FIXME: kiểm tra theo version, làm sao biết version nào cuối cùng ??
        biddingPackageItemQuotations.forEach(item -> {
            BigDecimal newPricePerItem = item.getNewPricePerItem() == null ? BigDecimal.ZERO : item.getNewPricePerItem();
            newPricePerItemByItemId.put(item.getItemId(), newPricePerItem);

            BigDecimal preAmount = item.getPreAmount() == null ? BigDecimal.ZERO : item.getPreAmount();
            totalAmountByPartCode.put(item.getPartCode(),
                    totalAmountByPartCode.getOrDefault(item.getPartCode(), BigDecimal.ZERO).add(preAmount));
        });

        // update price to package-item
        List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.findByCompanyIdAndIdInAndStatus(
                cid, newPricePerItemByItemId.keySet(), ENTITY_ACTIVE);
        biddingPackageItems.forEach(item -> {
            if (newPricePerItemByItemId.containsKey(item.getId())) {
                item.setPricePerUnitNew(newPricePerItemByItemId.get(item.getId()));
            }
        });
        biddingPackageItemRepository.saveAll(biddingPackageItems);

        // cập nhật tổng giá vào phần
        List<VendorSelectionPlanPart> vendorSelectionPlanParts = vspPartRepository.findByBiddingPackageCodeAndPartCodeIn(
                biddingPackageCode, totalAmountByPartCode.keySet());
        vendorSelectionPlanParts.forEach(item -> {
            if (totalAmountByPartCode.containsKey(item.getPartCode())) {
                item.setFinalTotalAmount(totalAmountByPartCode.get(item.getPartCode()));
            }
        });
        vspPartRepository.saveAll(vendorSelectionPlanParts);
    }

    public HashMap getDeploymentMembers(Long companyId, String uid, String biddingPackageCode) {
        // kiểm tra xem đã trình move 1 file nào thành công chưa, nếu có rồi thì thực hiện phân quyền
        HashMap<String, Object> res = new HashMap<>() {{
            put("memberShortNames", new ArrayList<>());
            put("memberEmails", new ArrayList<>());
            put("teams", new ArrayList<>());
        }};

        PolicyAndDeployDto policyAndDeployDto = StaticContextAccessor.getBean(PolicyAndDeployService.class).getAllByTeamCode(
                companyId, uid, biddingPackageCode, null);

        List<String> memberShortNames = new ArrayList<>();
        List<String> memberEmails = new ArrayList<>();

        if (policyAndDeployDto != null && policyAndDeployDto.getDeploymentTeam() != null && !policyAndDeployDto.getDeploymentTeam().isEmpty()) {
            res.put("teams", policyAndDeployDto.getDeploymentTeam());
            policyAndDeployDto.getDeploymentTeam().forEach(member -> {
                try {
                    InternetAddress emailAddr = new InternetAddress(member.getEmail());
                    emailAddr.validate();
                    memberEmails.add(emailAddr.getAddress());
                    memberShortNames.add(emailAddr.getAddress().split("@")[0]);
                } catch (AddressException e) {
                    log.error("error", e);
                }
            });
        }

        res.put("memberShortNames", memberShortNames);
        res.put("memberEmails", memberEmails);

        return res;
    }

    /**
     * move file to file server and set permission
     *
     * @param biddingPackageCode
     * @param files
     */
    public void moveAndGrantBids(Long companyId, String biddingPackageCode, List<SmbFileCommand.FileCommand> files) {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCodeAndStatus(biddingPackageCode, ENTITY_ACTIVE)
                .orElseThrow(() -> new BusinessException("bidding_package_not_found"));

        String folderPath = biddingPackage.getPath();
        if (folderPath == null) return;
        if (biddingPackage.getFolderPath() == null) {
            biddingPackage.setFolderPath(folderPath);
            biddingPackageRepository.save(biddingPackage);
        }

        // create acl
        HashMap<String, HashMap<String, List<String>>> acl = new HashMap<>();
        HashMap teamMembers = this.getDeploymentMembers(companyId, "system", biddingPackageCode);
        List<String> memberNames = MapperUtils.map(teamMembers.get("memberShortNames"), List.class);
        if (!memberNames.isEmpty()) {
            HashMap<String, List<String>> aclAdd = new HashMap<>();
            memberNames.forEach(member -> {
                aclAdd.put(member, List.of(Constants.ACL_PERMISSION_READ));
            });
            acl.put(Constants.ACL_ACTION_ADD, aclAdd);
        }

        files.forEach(file -> {
            file.setDest(StringFormat.cleanSpace(String.format("%s/%s", biddingPackage.getPath(), file.getDest())));
            file.setName(StringFormat.cleanSpace(file.getName()));
            file.setAcl(acl);
        });

        SmbFileCommand smbFileCommand = SmbFileCommand.builder()
                .provider(Constants.SMB_PROVIDER)
                .file(files)
                .build();

        HashMap<String, Object> fileCmd = new HashMap<>() {{
            put("biddingPackageCode", biddingPackageCode);
            put("smbContent", smbFileCommand);
        }};

        applicationEventPublisher.publishEvent(new AsyncGrantBidsEvent(
                this, companyId, 2, SmbActionEnum.MOVE_FILE.getValue(), fileCmd));


        // grant folder
        SmbFolderCommand smbFolderCommand = SmbFolderCommand.builder()
                .provider(Constants.SMB_PROVIDER)
                .folder(List.of(SmbFolderCommand.FolderCommand.builder()
                        .dest(StringFormat.cleanSpace(biddingPackage.getPath()))
                        .acl(acl)
                        .build()))
                .build();

        HashMap<String, Object> folderCmd = new HashMap<>() {{
            put("biddingPackageCode", biddingPackageCode);
            put("smbContent", smbFolderCommand);
        }};

        applicationEventPublisher.publishEvent(new AsyncGrantBidsEvent(
                this, companyId, 2, SmbActionEnum.UPDATE_GRANT_FOLDER.getValue(), folderCmd));

    }

    public void moveAndGrantBids(Long companyId, String uid, String biddingPackageCode, MoveAndGrantBidsCommand cmd) {
        BiddingPackageVendor biddingPackageVendor = biddingPackageVendorRepository.findById(cmd.getBiddingPackageVendorId())
                .orElseThrow(() -> new BusinessException(BusinessCode.not_found));

        // event move file to file server
        String dest = biddingPackageVendor.getShortName() != null ? biddingPackageVendor.getShortName() : biddingPackageVendor.getFormalName();
        List<SmbFileCommand.FileCommand> files = cmd.getFile().stream().map(file -> {
            file.setDest(dest);
            return file;
        }).collect(Collectors.toList());

        this.moveAndGrantBids(companyId, biddingPackageCode, files);
    }

    private void sendNotice(Long companyId, String uid, SmbBiddingInfoCommand smbBiddingInfoCommand, String title) {
        // send mail to IT
        StringBuilder content = new StringBuilder();

        String packageHtml = "<p><span >Gói thầu: [${biddingPackageCode}], ${biddingPackageName}</span>\n" +
                "    <br><span >Buyer: ${buyer}</span>\n" +
                "    <br><span >Thời gian đóng thầu: ${closePackageDate}</span>\n" +
                "    <br><span >Thời gian mở thầu: ${openPackageDate}</span>\n" +
                "    <br><span >Thời gian thực hiện: ${movedDate}</span>\n" +
                "    <br><span >Đường dẫn: ${rootPath}</span>\n" +
                "    <br><span >Có ${countSuccess} file thành công</span>\n" +
                "    <br><span >Có ${countFailed} file thất bại</span></p>\n" +
                "    <br><span >ACL ${acl}</span></p>\n";

        String vendorHtml = "<p><span >${stt}. Nhà thầu (${count} file): ${formalName}</span></p>\n";

        String fileHtml = "<p><span >&nbsp; &nbsp; Mã: ${fileId}</span>\n" +
                "    <br><span >&nbsp; &nbsp; Tên: ${name}</span>\n" +
                "    <br><span >&nbsp; &nbsp; Đường dẫn: ${folderPath}</span>\n" +
                "    <br><span >&nbsp; &nbsp; Trạng thái Copied: ${copiedStatus}</span>\n" +
                "    <br><span >&nbsp; &nbsp; Thời gian thực hiện: ${copiedDate}</span>\n" +
                "    <br><span >&nbsp; &nbsp; Đường dẫn gốc: ${manualUrl}</span>\n" +
                "    <br><span >&nbsp; &nbsp; ---------------------------------</span></p>\n";

        content.append(StringFormat.mapperReplace(
                packageHtml,
                new HashMap<>() {{
                    put("biddingPackageCode", smbBiddingInfoCommand.getBiddingPackageCode());
                    put("biddingPackageName", getBiddingPackageNameByCode(companyId, smbBiddingInfoCommand.getBiddingPackageCode()));
                    put("buyer", smbBiddingInfoCommand.getBuyer());
                    put("closePackageDate", DateFormatter.toFormat(smbBiddingInfoCommand.getClosePackageDate(), "dd/MM/yyyy HH:mm"));
                    put("openPackageDate", DateFormatter.toFormat(smbBiddingInfoCommand.getOpenPackageDate(), "dd/MM/yyyy HH:mm"));
                    put("movedDate", DateFormatter.toFormat(smbBiddingInfoCommand.getMovedDate(), "dd/MM/yyyy HH:mm"));
                    put("rootPath", smbBiddingInfoCommand.getRootPath());
                    put("countSuccess", smbBiddingInfoCommand.getSuccessTotal());
                    put("countFailed", smbBiddingInfoCommand.getFailedTotal());
                    put("acl", new Gson().toJson(smbBiddingInfoCommand.getAcl()));
                    put("title", title);
                }}));
        for (int i = 0; i < smbBiddingInfoCommand.getVendors().size(); i++) {
            SmbBiddingInfoCommand.VendorCommand v = smbBiddingInfoCommand.getVendors().get(i);

            int stt = i + 1;
            content.append(StringFormat.mapperReplace(
                    vendorHtml,
                    new HashMap<>() {{
                        put("stt", stt);
                        put("count", v.getFiles().size());
                        put("formalName", v.getFormalName());
                    }}));

            v.getFiles().forEach(f -> {
                content.append(StringFormat.mapperReplace(
                        fileHtml,
                        new HashMap<>() {{
                            put("fileId", f.getFileId());
                            put("name", f.getName());
                            put("folderPath", v.getFolderPath());
                            put("copiedStatus", f.getCopiedStatus());
                            put("copiedDate", DateFormatter.toFormat(f.getCopiedDate(), "dd/MM/yyyy HH:mm"));
                            put("manualUrl", f.getManualUrl());
                        }}));
            });
        }

        Map<String, Object> mappers = new HashMap<>();
        mappers.put("payload", content.toString());
        mappers.put("biddingPackageCode", smbBiddingInfoCommand.getBiddingPackageCode());

        SingleEventSentByTemplateCommand command = SingleEventSentByTemplateCommand.builder()
                .userId("system")
                .application(applicationName)
                .code(EventCodeEnum.MOVE_FILE.getValue())
                .locale("vi")
                .actions(Set.of(EventActionEnum.MOVE_FILE_TO_SERVER.getValue()))
                .channels(Set.of(Constants.EMAIL))
                .mappers(mappers)
                .to(itEmails)
                .build();

        eventService.sendByTemplates(companyId, uid, command);
    }

    /**
     * move files that the vendor submitted
     * 1. get all vendor (submitted for Attended or Re-Offer)
     * 2. get all documents by userId's vendor
     * 3. send raw files to server
     * 4. grant to folder contain file above
     * 5. grant all files above
     * 6. send notification
     *
     * @param companyId
     * @param biddingPackageCode
     */
    public SmbBiddingInfoCommand moveAndGrantBidsByPackage(Long companyId, String uid, String biddingPackageCode) {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCompanyIdAndCode(companyId, biddingPackageCode)
                .orElseThrow(() -> new BusinessException("bidding_package_not_found"));

        // lấy all vendor
        // lấy all file of each vendor
        // cấu trúc folder, phân quyền theo key
        // SMB_PREFIX --> bổ sung prefix = "" mặc định, ="2024" define trong cấu hình, nếu đường dẫn file thay đổi
        List<BiddingPackageVendor> biddingPackageVendors;
        Date availableFileFromTime;
        String notifyTitle;

        // xử lý tình huống - chào lại giá
        if (BiddingPackageEnum.getStateReminderReOfferInPart().contains(biddingPackage.getState())) {
            biddingPackageVendors = biddingPackageVendorRepository.getAllForReOffer(companyId, biddingPackageCode,
                    List.of(BpVendorStateEnum.APPROVED.getValue()), List.of(SituationStateEnum.FEED_BACK.getValue()));
            availableFileFromTime = biddingPackage.getFilterCloseTime();
            notifyTitle = "Hồ sơ Chào lại giá";
        } else { // TH nộp thông thường
            biddingPackageVendors = biddingPackageVendorRepository.filterByMilestone(companyId, biddingPackageCode,
                    List.of(BpVendorStateEnum.APPROVED.getValue()), null);
            availableFileFromTime = biddingPackage.getCreateDate(); // default
            notifyTitle = "Hồ sơ dự thầu";
        }

        if (biddingPackageVendors.size() == 0) throw new BusinessException("vendor_not_found_for_move_file");

        // lấy ra danh sách file, kèm uid,
        Set<String> docTypeSubmitPortal = new HashSet<>(Arrays.asList(
                "DOC_TYPE_ADDITIONAL_ATTEND_BIDDING_DOCUMENTARY",
                "DOC_TYPE_ATTEND_BIDDING_DOCUMENTARY",
                "DOC_TYPE_TECHNICAL_ATTEND_BIDDING_DOCUMENTARY",
                "DOC_TYPE_FINANCIAL_ATTEND_BIDDING_DOCUMENTARY",
                "DOC_TYPE_REOFFER_DOCUMENTARY",
                "DOC_TYPE_OFFER_PRICE_LIST"

        ));
        String refType = "BiddingPackagePortal";
        String refId = biddingPackageCode;

        List<Document> docs = StaticContextAccessor.getBean(DocumentRepository.class).getAllByVendorSubmit(
                companyId, refType, refId, null, ENTITY_ACTIVE, docTypeSubmitPortal, availableFileFromTime);

        if (docs.size() == 0) throw new BusinessException("document_is_empty_for_move_file");
        // gom các document theo createBy, những file ko thể move sang, thì thực hiện gửi lại link storage

        String rootPath = String.format("%s%s", SMB_PREFIX, biddingPackage.getPath());
        HashMap<String, HashMap<String, List<String>>> acl = new HashMap<>();

        // create acl
        HashMap teamMembers = this.getDeploymentMembers(companyId, "system", biddingPackageCode);
        List<String> memberNames = MapperUtils.map(teamMembers.get("memberShortNames"), List.class);

        if (!memberNames.isEmpty()) {
            HashMap<String, List<String>> aclAdd = new HashMap<>();
            memberNames.forEach(member -> {
                aclAdd.put(member, List.of(Constants.ACL_PERMISSION_READ_EXECUTE)); // "RX - permission"
            });
            // add to buyer --> RX and W
            aclAdd.put(biddingPackage.getEmail().split("@")[0], List.of(Constants.ACL_PERMISSION_READ_EXECUTE, Constants.ACL_PERMISSION_WRITE));
            acl.put(Constants.ACL_ACTION_ADD, aclAdd);
        }

        List<SmbBiddingInfoCommand.VendorCommand> vendors = new ArrayList<>();
        // <createBy, doc>
        HashMap<String, List<SmbBiddingInfoCommand.FileCommand>> docMapping = new HashMap<>();

        docs.forEach(doc -> {
            List<SmbBiddingInfoCommand.FileCommand> fileCommands = docMapping.getOrDefault(doc.getCreateBy(), new ArrayList<>());
            fileCommands.add(
                    SmbBiddingInfoCommand.FileCommand.builder()
                            .docId(doc.getId())
                            .fileId(doc.getNotes())
                            .name(doc.getName())
//                            .folderPath(doc.getNotes())
                            .copiedStatus(DocumentMovedStatusEnum.FAILED.getValue())
                            .copiedDate(new Timestamp((new Date()).getTime()))
                            .manualUrl(String.format("%s/file/preview/%s?cid=%d", storagePreviewPublicUrl, doc.getNotes(), companyId))
                            .build()
            );
            docMapping.put(doc.getCreateBy(), fileCommands);
        });

        biddingPackageVendors.forEach(vendor -> {
            String vendorAlias = vendor.getShortName() != null ? vendor.getShortName() : vendor.getFormalName();

            vendors.add(
                    SmbBiddingInfoCommand.VendorCommand.builder()
                            .files(docMapping.getOrDefault(vendor.getUserId(), new ArrayList<>()))
                            .shortName(vendor.getShortName())
                            .formalName(vendor.getFormalName())
                            .userId(vendor.getUserId())
                            .taxCode(vendor.getTaxIdentificationNumber())
                            .folderPath(String.format("%s/%s", rootPath, vendorAlias))
                            .build()
            );
        });

        // total infos
        SmbBiddingInfoCommand smbBiddingInfoCommand = SmbBiddingInfoCommand.builder()
                .biddingPackageCode(biddingPackageCode)
                .buyer((String.format("(%s) %s", biddingPackage.getEmail(), biddingPackage.getBuyerFullName())))
                .closePackageDate(biddingPackage.getLastCloseDate())
                .openPackageDate(biddingPackage.getLastOpenDate())
                .movedDate(new Timestamp((new Date()).getTime()))
                .provider(Constants.SMB_PROVIDER)
                .rootPath(rootPath)
                .successTotal(0)
                .failedTotal(0)
                .acl(acl)
                .vendors(vendors)
                .build();

        //<fileId(notes), object>
        HashMap<String, SmbBiddingInfoCommand.FileCommand> docLog = new HashMap<>();
        List<SmbFolderCommand.FolderCommand> smbFolder = new ArrayList<>();
        List<SmbFileCommand.FileCommand> files = new ArrayList<>();

        smbFolder.add(
                SmbFolderCommand.FolderCommand.builder()
                        .dest(rootPath)
                        .acl(smbBiddingInfoCommand.getAcl())
                        .build());

        smbBiddingInfoCommand.getVendors().forEach(v -> {
            if (v.getFiles().isEmpty()) return;

            smbFolder.add(
                    SmbFolderCommand.FolderCommand.builder()
                            .dest(v.getFolderPath())
                            .acl(smbBiddingInfoCommand.getAcl())
                            .build()
            );

            v.getFiles().forEach(f -> {
                if (DocumentMovedStatusEnum.SUCCESS.getValue().equals(f.getCopiedStatus())) return;
                if (docLog.containsKey(f.getFileId())) return;

                files.add(
                        SmbFileCommand.FileCommand.builder()
                                .id(f.getFileId()) // fileId
                                .name(f.getName())
                                .dest(v.getFolderPath())
                                .acl(new HashMap<>()) // set no acl when move file
                                .build()
                );
                docLog.put(f.getFileId(), f);
            });
        });

        if (files.isEmpty()) throw new BusinessException("have_been_not_files_to_move");

        // file for grant
        SmbFileCommand smbFileCommand = SmbFileCommand.builder()
                .provider(smbBiddingInfoCommand.getProvider())
                .file(files)
                .build();

        try {
            //step 1: move file without acl
            int loop = 1;
//            boolean grant = true;
            SmbFileCommand movingSmbFileCommand = MapperUtils.map(smbFileCommand, SmbFileCommand.class);
            while (loop >= 0) {
                // process move and grant file/folder
                HashMap<String, HashMap<String, SmbResponseDto>> result = new HashMap<>();

                result = moveJoinBriefService.moveFileAndGrant(companyId, movingSmbFileCommand, biddingPackageCode);
                if (result.isEmpty()) {
                    loop -= 1;
                    continue;
                }

                HashMap<String, SmbResponseDto> successFiles = result.getOrDefault("success", new HashMap<>());
                HashMap<String, SmbResponseDto> failedFiles = result.getOrDefault("error", new HashMap<>());

                if (successFiles.isEmpty()) {
                    loop -= 1;
                    continue;
                }
                for (Map.Entry<String, SmbResponseDto> _file : successFiles.entrySet()) {
                    docLog.get(_file.getKey()).setCopiedStatus(DocumentMovedStatusEnum.SUCCESS.getValue());
                }

                //grant = true;

                if (failedFiles.isEmpty()) {
                    // nếu ko có file lỗi khi moving, thực hiện sang step 2: phân quyền
                    break;
                } else {
                    // nếu có lỗi move file, thực hiện move lại các file lỗi
                    List<SmbFileCommand.FileCommand> smbFiles = new ArrayList<>();
                    movingSmbFileCommand.getFile().forEach(f -> {
                        if (failedFiles.containsKey(f.getId())) {
                            smbFiles.add(f);
                            docLog.get(f.getId()).setCopiedStatus(DocumentMovedStatusEnum.FAILED.getValue());
                        }
                    });
                    movingSmbFileCommand.setFile(smbFiles);
                }
            }

            // save docLog --> status of document
            // @@@FIXME: need save state of document after move success
            // StaticContextAccessor.getBean(DocumentRepository.class).saveAll(docs);
            //step 2: update acl
            SmbFileCommand smbHasAcl = MapperUtils.map(smbFileCommand, SmbFileCommand.class);
            smbHasAcl.getFile().forEach(file -> {
                file.setAcl(smbBiddingInfoCommand.getAcl());
            });
            moveJoinBriefService.updateFileGrant(companyId, smbFileCommand, biddingPackageCode);
            //step 3: grant folder
            // folder for grant
            SmbFolderCommand smbFolderCommand = SmbFolderCommand.builder()
                    .provider(smbBiddingInfoCommand.getProvider())
                    .folder(smbFolder)
                    .build();
            moveJoinBriefService.updateFolderGrant(companyId, smbFolderCommand, biddingPackageCode);


        } catch (Exception ex) {
            Log.error(ex.getMessage());
        }

        // count and update state of file
        smbBiddingInfoCommand.getVendors().forEach(v -> {
            if (v.getFiles().isEmpty()) return;
            v.getFiles().forEach(f -> {
                if (docLog.containsKey(f.getFileId())) {
                    f.setCopiedStatus(docLog.get(f.getFileId()).getCopiedStatus());
                    if (f.getCopiedStatus().equals(DocumentMovedStatusEnum.SUCCESS.getValue())) {
                        smbBiddingInfoCommand.setSuccessTotal(smbBiddingInfoCommand.getSuccessTotal() + 1);
                    } else {
                        smbBiddingInfoCommand.setFailedTotal(smbBiddingInfoCommand.getFailedTotal() + 1);
                    }
                }
                ;
            });
        });

        this.sendNotice(companyId, uid, smbBiddingInfoCommand, notifyTitle);

        // move file to backup
        moveFileToProviders(companyId, biddingPackageCode, MapperUtils.map(smbFileCommand, SmbFileCommand.class));

        return smbBiddingInfoCommand;
    }

    public void handleChangeState(Long companyId, String code, String state) {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCompanyIdAndCode(companyId, code)
                .orElseThrow(() -> new BusinessException("bidding_package_not_found"));

        // send schedule to close package
        if (BiddingPackageEnum.getStateReminderCloseBidding().contains(state)) {
            executeReminderClosePackage(companyId, code, biddingPackage.getLastCloseDate());
        }

        Map<String, Object> mappers = new HashMap<>();
        mappers.put("biddingPackageCode", code);
        mappers.put("buyer", biddingPackage.getBuyerFullName());
        mappers.put("closePackageDate", DateFormatter.toFormat(biddingPackage.getLastCloseDate(), "dd/MM/yyyy HH:mm"));
        mappers.put("openPackageDate", DateFormatter.toFormat(biddingPackage.getLastOpenDate(), "dd/MM/yyyy HH:mm"));
        mappers.put("state", showLocale("bidding_package_state_" + state));

        String action = String.format("%s.%s", EventActionEnum.BIDDING_PACKAGE_CHANGE_STATE.getValue(), state);

        HashMap<String, List<String>> emails = new HashMap<>();

        emails.put(Constants.EMAILS_KEY, List.of(biddingPackage.getEmail()));

        SingleEventSentByTemplateCommand command = SingleEventSentByTemplateCommand.builder()
                .userId("system")
                .application(applicationName)
                .code(EventCodeEnum.BIDDING_CHANGE_STATE.getValue())
                .locale("vi")
                .actions(Set.of(action))
                .channels(Set.of(Constants.EMAIL))
                .mappers(mappers)
                .to(emails)
                .build();

        eventService.sendByTemplates(companyId, "system", command);
    }

    public HashMap<String, Object> grantPermissionForMember(Long companyId, String biddingPackageCode) {
        List<String> userIds = new ArrayList<>();
        List<String> emailHasAccounts = new ArrayList<>();

        HashMap teamMembers = this.getDeploymentMembers(companyId, "system", biddingPackageCode);
        List<String> memberEmails = MapperUtils.map(teamMembers.get("memberEmails"), List.class);
        List<DeploymentTeamDto> teams = MapperUtils.map(teamMembers.get("teams"), List.class);
        if (teams.isEmpty()) {
            log.error("switchPermissionGrant: list of policy member is empty");
            return new HashMap<>();
        }

        HashMap<String, List<String>> permisGroups = new HashMap<>();

        List<UserInfoDto> userInfoDtos = userExternService.getUserInfoByUserNames(companyId, memberEmails);

        teams.forEach(member -> {
            if (!permisGroups.containsKey(member.getDeploymentTeamId())) {
                permisGroups.put(member.getDeploymentTeamId(), new ArrayList<>());
            }
            userInfoDtos.forEach(userInfoDto -> {
                if (member.getEmail().equals(userInfoDto.getUsername())) {
                    emailHasAccounts.add(userInfoDto.getUsername());
                    userIds.add(userInfoDto.getId());
                    permisGroups.get(member.getDeploymentTeamId()).add(userInfoDto.getId());
                }
            });

            // nếu có thông tin đổi buyer, thực hiện đổi
            if (member.getDeploymentTeamId().equals(Constants.CHANGE_BUYER)) {
                HashMap<String, String> changeUserInfo = new HashMap<>() {{
                    put("biddingPackageCode", biddingPackageCode);
                    put("email", member.getEmail());
                }};
                applicationEventPublisher.publishEvent(new AsyncChangeBuyerEvent(this, companyId, 0, null, changeUserInfo));
            }
        });

        // grant permission for group
        if (!userIds.isEmpty()) {
            makeShare(companyId, "system", BiddingPackage.class.getSimpleName(), biddingPackageCode,
                    biddingPackageCode, new HashSet<>(userIds), Constants.SHARE_ACCESS_READ);
            for (Map.Entry<String, List<String>> team : permisGroups.entrySet()) {
                if (!team.getKey().equals(Constants.CHANGE_BUYER)) {
                    RoleAddUserCommand roleAddUserCommand = RoleAddUserCommand.builder()
                            .type(team.getKey())
                            .userIds(team.getValue())
                            .refType(BiddingPackage.class.getSimpleName())
                            .refId(biddingPackageCode)
                            .build();
                    permissionService.addUserToRole(companyId, "system", roleAddUserCommand);
                }

                // nếu là thành viên tổ thẩm định dự toán, share cho PR
                if (team.getKey().equals(SystemConfigCode.TEAM_TYPE_EXPERTISE_ESTIMATES.getValue())) {

                    BiddingPackage biddingPackage = biddingPackageRepository.findByCompanyIdAndCode(companyId,
                            biddingPackageCode).orElseThrow(null);

                    if (biddingPackage != null) {
                        List<String> prNumers = List.of(biddingPackage.getPrNumbers().split(","));
                        prNumers.forEach(prNumer -> {
                            makeShare(companyId, "system", PurchaseRequisition.class.getSimpleName(), prNumer, biddingPackageCode,
                                    new HashSet<>(team.getValue()), Constants.SHARE_ACCESS_READ);
                        });
                    }
                }
            }
        }

        memberEmails.removeAll(emailHasAccounts);

        return new HashMap<String, Object>() {{
            put("emailHasAccounts", emailHasAccounts);
            put("emailHasNotAccounts", memberEmails);
        }};
    }

    public HashMap<String, Object> migrateGrantGroup(Long companyId, String uid, HashMap<String, Object> cmd) {
        List<String> codes = (List<String>) cmd.getOrDefault("codes", null);

        List<BiddingPackage> biddingPackages = biddingPackageRepository.getAllByCodesNotGrantGroup(companyId, codes);

        biddingPackages.forEach(biddingPackage -> {
            biddingPackage.setGrantGroupId(this.grantToGroup(companyId, uid, biddingPackage.getCode()));
        });

        biddingPackageRepository.saveAll(biddingPackages);

        return new HashMap<>();
    }

    public void makeShare(Long companyId, String uid, String refType, String refId, String code, Set<String> userIds, String scope) {
        ShareCreatesCommand cmd = ShareCreatesCommand.builder()
                .refType(refType)
                .refId(refId)
                .biddingPackageCode(code)
                .grantType("User")
                .grantIds(new ArrayList<>(userIds))
                .access(List.of(scope == null ? Constants.SHARE_ACCESS_READ : scope))
                .build();
        shareService.grantData(companyId, "system", cmd);

        if (Constants.SHARE_ACCESS_OWNER.equals(scope)) {
            // share organization
            List<String> orgs = new ArrayList<>();
            userIds.forEach(userId -> {
                HashMap<String, Object> emp = userExternService.getEmployeeById(companyId, userId);
                if (emp == null) return;
                String orgCode = (String) emp.getOrDefault("orgCode", null);
                if (orgCode != null) {
                    orgs.add(String.format("/%s/", orgCode));
                }
            });
            if (orgs.isEmpty()) return;

            ShareCreatesCommand orgCmd = ShareCreatesCommand.builder()
                    .refType(BiddingPackage.class.getSimpleName())
                    .refId(code)
                    .biddingPackageCode(code)
                    .grantType("Org")
                    .grantIds(orgs)
                    .access(List.of(Constants.SHARE_ACCESS_READ))
                    .build();
            shareService.grantData(companyId, "system", orgCmd);
        }
    }

    public void shareForOwerInPr(Long companyId, String biddingPackageCode, Set<String> prNumers) {
        List<PurchaseRequisition> purchaseRequisitions = purchaseRequisitionRepository.findByCompanyIdAndPrNumberIn(
                companyId, prNumers);
        Set<String> users = new HashSet<>();
        purchaseRequisitions.forEach(purchaseRequisition -> {
            if (purchaseRequisition.getBuyerUid() != null) {
                users.add(purchaseRequisition.getBuyerUid());

                RoleAddUserCommand roleAddUserCommand = RoleAddUserCommand.builder()
                        .type(SystemConfigCode.BUYER.getValue())
                        .userIds(List.of(purchaseRequisition.getBuyerUid()))
                        .refType(BiddingPackage.class.getSimpleName())
                        .refId(biddingPackageCode)
                        .build();
                permissionService.addUserToRole(companyId, "system", roleAddUserCommand);
            }

            if (purchaseRequisition.getRequesterUid() != null) {
                users.add(purchaseRequisition.getRequesterUid());

                RoleAddUserCommand roleAddUserCommand = RoleAddUserCommand.builder()
                        .type(SystemConfigCode.REQUESTER.getValue())
                        .userIds(List.of(purchaseRequisition.getRequesterUid()))
                        .refType(BiddingPackage.class.getSimpleName())
                        .refId(biddingPackageCode)
                        .build();
                permissionService.addUserToRole(companyId, "system", roleAddUserCommand);
            }

            if (purchaseRequisition.getDepartmentLeaderUid() != null) {
                users.add(purchaseRequisition.getDepartmentLeaderUid());

                RoleAddUserCommand roleAddUserCommand = RoleAddUserCommand.builder()
                        .type(SystemConfigCode.REQUESTER.getValue())
                        .userIds(List.of(purchaseRequisition.getDepartmentLeaderUid()))
                        .refType(BiddingPackage.class.getSimpleName())
                        .refId(biddingPackageCode)
                        .build();
                permissionService.addUserToRole(companyId, "system", roleAddUserCommand);

                makeShare(companyId, "system", BiddingPackage.class.getSimpleName(), biddingPackageCode, biddingPackageCode,
                        new HashSet<>(List.of(purchaseRequisition.getDepartmentLeaderUid())), Constants.SHARE_ACCESS_READ);
            }
        });
    }

    public BiddingPackage grantAll(Long companyId, String code) {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCompanyIdAndCode(companyId, code)
                .orElseThrow(() -> new BusinessException("bidding_package_not_found"));

        // share to create-by
        List<String> prNumers = List.of(biddingPackage.getPrNumbers().split(","));
        shareForOwerInPr(companyId, biddingPackage.getCode(), new HashSet<>(prNumers));

        // share to member
        this.grantPermissionForMember(companyId, code);

        return biddingPackage;
    }

    public Object changeBuyer(Long companyId, String code, EmployeesCommand employee) {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCompanyIdAndCode(companyId, code)
                .orElseThrow(() -> new BusinessException("bidding_package_not_found"));

        String oldBuyerEmail = biddingPackage.getEmail();

        biddingPackage.setBuyer(employee.getCode());
        biddingPackage.setBuyerFullName(employee.getFullName());
        biddingPackage.setEmail(employee.getEmail());
        biddingPackage.setCreateBy(employee.getUserId());

        // send email
        Map<String, Object> mappers = new HashMap<>();
        mappers.put("email", employee.getEmail());
        mappers.put("code", employee.getCode());
        mappers.put("fullName", employee.getFullName());
        mappers.put("biddingPackageCode", code);

        HashMap<String, List<String>> itEmails = new HashMap<>();
        itEmails.put(Constants.EMAILS_KEY, List.of(employee.getEmail()));
        itEmails.put(Constants.CC_EMAILS_KEY, List.of(oldBuyerEmail));

        SingleEventSentByTemplateCommand command = SingleEventSentByTemplateCommand.builder()
                .userId("system")
                .application(applicationName)
                .code(EventCodeEnum.CHANGE_BUYER.getValue())
                .locale("vi")
                .actions(Set.of(EventActionEnum.CHANGE_BUYER.getValue()))
                .channels(Set.of(Constants.EMAIL))
                .mappers(mappers)
                .to(itEmails)
                .build();

        eventService.sendByTemplates(companyId, "system", command);

        return biddingPackageRepository.save(biddingPackage);
    }

    public Object changeBuyer(Long companyId, String code, String employeeEmail) {
        HashMap<String, Object> emp = userExternService.getEmployeeByEmail(companyId, employeeEmail);
        if (!emp.containsKey("code") || !emp.containsKey("userId") || !emp.containsKey("email")) {
            throw new BusinessException(BusinessCode.employee_not_found);
        }

        EmployeesCommand employee = MapperUtils.map(emp, EmployeesCommand.class);

        if (employee.getUserId() == null) throw new BusinessException(BusinessCode.employee_not_found);


        // change PR
        StaticContextAccessor.getBean(PurchaseRequisitionService.class).changeBuyer(companyId, code, employee);
        // change Order
        this.changeBuyer(companyId, code, employee);
        // change policy & deployment
        StaticContextAccessor.getBean(PolicyAndDeployService.class).changeBuyer(companyId, code, employee);
        // vendor selection plan
        StaticContextAccessor.getBean(VendorSelectionPlanService.class).changeBuyer(companyId, code, employee);
        // evaluation criteria
        StaticContextAccessor.getBean(EvaluationFormService.class).changeBuyer(companyId, code, employee);
        // tender notice
        StaticContextAccessor.getBean(TenderNoticeService.class).changeBuyer(companyId, code, employee);
        // change ... các bản ghi liên quan
        // gant lại quyền
        this.grantAll(companyId, code);

        return employee;
    }

    public void moveFileToProviders(Long companyId, String code, SmbFileCommand movingSmbFileCommand) {
        if (moveFileBackUpProviders == null || moveFileBackUpProviders.isEmpty()) {
            log.debug("not need to backup file");
            return;
        }
        List<String> providers = new ArrayList<String>(Arrays.asList(moveFileBackUpProviders.split(",")));

        if (providers.isEmpty()) {
            log.debug("not need to backup file");
            return;
        }

        providers.forEach(provider -> {
            // process move and grant file/folder
            SmbFileCommand smbFileCommandByProvider = MapperUtils.map(movingSmbFileCommand, SmbFileCommand.class);
            smbFileCommandByProvider.setProvider(provider);
            smbFileCommandByProvider.getFile().forEach(file -> {
                file.setAcl(new HashMap<>());
            });

            HashMap<String, Object> fileCmd = new HashMap<>() {{
                put("biddingPackageCode", code);
                put("movingSmbFileCommand", smbFileCommandByProvider);
            }};

            applicationEventPublisher.publishEvent(new AsyncMoveBidsByProviderEvent(this, companyId, 2, "AsyncMoveBidsByProviderEvent", fileCmd));
        });
    }

    public void changeStateExtensionLetter(Long companyId, String code) {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCompanyIdAndCodeAndStatus(companyId, code, ENTITY_ACTIVE)
                .orElseThrow(() -> new BusinessException("bidding_package_not_found"));
        BiddingPackageLetter biddingPackageLetter = biddingPackageLetterRepository.findByCompanyIdAndBiddingPackageCode(companyId, code)
                .orElseThrow(() -> new BusinessException("bidding-package-letter-not-found"));

        List<PolicyDeployAndTeam> deployAndTeam = deploymentTeamRepository.findByCompanyIdAndBiddingId(code);
        List<String> deployEmails = deployAndTeam.stream()
                .filter(deployAndTeams -> !("TEAM_TYPE_EXPERT".equals(deployAndTeams.getEmail())))
                .map(PolicyDeployAndTeam::getEmail)
                .collect(Collectors.toList());

        List<BiddingPackageVendor> vendors = biddingPackageVendorRepository.findByCompanyIdAndBiddingPackageCodeAndStatus(companyId, code);
        List<String> vendorEmails = vendors.stream()
                .filter(vendor -> !("REJECTED".equals(vendor.getState()) || "NO_CONTRACTOR".equals(vendor.getState())))
                .map(BiddingPackageVendor::getEmail)
                .collect(Collectors.toList());

        List<String> document = StaticContextAccessor.getBean(DocumentRepository.class).findByCompanyIdAndBiddingPackageCode(companyId, code);

        List<String> fileLinks = new ArrayList<>();
        if (document != null) {
            for (String link : document) {
                try {
                    URL url = new URL(link);
                    fileLinks.add(url.toURI().toString());
                } catch (Exception e) {
                    fileLinks.add(String.format("%s/file/preview/%s?cid=%d", storagePreviewPublicUrl, link, companyId));
                }
            }
        }
        String value;
        String values;
        if ("DOMESTIC_OPEN_BIDDING".equals(biddingPackage.getBiddingType()) ||
                "INTERNATIONAL_OPEN_BIDDING".equals(biddingPackage.getBiddingType()) ||
                "DOMESTIC_LIMITED_BIDDING".equals(biddingPackage.getBiddingType()) ||
                "INTERNATIONAL_LIMITED_BIDDING".equals(biddingPackage.getBiddingType())) {
            value = "HSDT";
            values = "Hồ Sơ Dự Thầu";
        } else {
            value = "HSDX";
            values = "Hồ Sơ Đề Xuất";
        }
//        if ("EXTENSION_LETTER".equals(biddingPackageLetter.getType()) && "APPROVED".equals(biddingPackageLetter.getState())) {
        Map<String, Object> mapper = new HashMap<>();
        mapper.put("biddingPackageCode", biddingPackage.getCode());
        mapper.put("biddingPackageName", biddingPackage.getName());
        mapper.put("buyer", biddingPackage.getBuyerFullName());
        mapper.put("value", value);
        mapper.put("values", values);
        mapper.put("closeDate", DateFormatter.toFormat(biddingPackageLetter.getNewCloseBiddingDate(),
                "H 'giờ' m 'phút' 'ngày' dd/MM/yyyy"));
        mapper.put("openDate", DateFormatter.toFormat(biddingPackageLetter.getNewOpenedBiddingDate(),
                "H 'giờ' m 'phút' 'ngày' dd/MM/yyyy"));
        HashMap<String, List<String>> emails = new HashMap<>();

        emails.put(Constants.EMAILS_KEY, List.of(biddingPackage.getEmail()));
        emails.put(Constants.CC_EMAILS_KEY, deployEmails);
        emails.put(Constants.BCC_EMAILS_KEY, vendorEmails);

        SingleEventSentByTemplateCommand command = SingleEventSentByTemplateCommand.builder()
                .userId("system")
                .application(applicationName)
                .code(EventCodeEnum.BIDDING_CHANGE_STATE.getValue())
                .locale("vi")
                .actions(Set.of(EventActionEnum.CHANGE_EXTENSION_LETTER.getValue()))
                .channels(Set.of(Constants.EMAIL))
                .mappers(mapper)
                .attachments(fileLinks)
                .to(emails)
                .build();
        eventService.sendByTemplates(companyId, "system", command);
    }

    public BiddingPackageDto trackingViewIncrement(Long companyId, String userId, String code, String contenId, String source) {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCode(code).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        ActionHistory actionHistory = actionHistoryRepository.findVendor(
                ActionTypeEnum.VIEW.getValue(),
                Document.class.getSimpleName(), code,
                contenId, VendorUser.class.getSimpleName()
        ).orElse(
                ActionHistory.builder()
                        .count(1)
                        .type(ActionTypeEnum.VIEW.getValue())
                        .refType(Document.class.getSimpleName())
                        .refId(code)
                        .contentType(VendorUser.class.getSimpleName())
                        .contentId(contenId)
                        .source(source)
                        .build()
        );

        if (!actionHistory.isNew()) {
            actionHistory.setCount(actionHistory.getCount() + 1);
        }
        actionHistoryRepository.save(actionHistory);

        BiddingPackageDto biddingPackageDto = MapperUtils.map(biddingPackage, BiddingPackageDto.class);

        biddingPackageDto.setView(actionHistoryRepository.countView(ActionTypeEnum.VIEW.getValue(),
                Document.class.getSimpleName(),
                code,
                VendorUser.class.getSimpleName()));

        return biddingPackageDto;
    }

    public BiddingPackageDto trackingView(Long companyId, String userId, String code, String contenId, String source) {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCode(code).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        // nếu lưu view action của admin thì dùng
//        ActionHistory actionHistory = actionHistoryRepository.findVendor(
//                ActionTypeEnum.VIEW.getValue(),
//                Document.class.getSimpleName(), code,
//                contenId, VendorUser.class.getSimpleName()
//        ).orElse(
//                ActionHistory.builder()
//                        .count(1)
//                        .type(ActionTypeEnum.VIEW.getValue())
//                        .refType(Document.class.getSimpleName())
//                        .refId(code)
//                        .contentType(VendorUser.class.getSimpleName())
//                        .contentId(contenId)
//                        .source(source)
//                        .build()
//        );
//        actionHistoryRepository.save(actionHistory);

        BiddingPackageDto biddingPackageDto = MapperUtils.map(biddingPackage, BiddingPackageDto.class);

        biddingPackageDto.setView(actionHistoryRepository.countView(ActionTypeEnum.VIEW.getValue(),
                Document.class.getSimpleName(),
                code,
                VendorUser.class.getSimpleName()));

        return biddingPackageDto;
    }

    public BiddingPackageDto viewCount(Long companyId, String userId, String code) {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCode(code).orElseThrow(() -> new BusinessException(ValidationCode.not_found));
        BiddingPackageDto biddingPackageDto = MapperUtils.map(biddingPackage, BiddingPackageDto.class);

        List<ActionHistory> actionHistory = actionHistoryRepository.findAction(
                ActionTypeEnum.VIEW.getValue(),
                Document.class.getSimpleName(), code,
                VendorUser.class.getSimpleName());

        if (actionHistory.size() == 0) {
            biddingPackageDto.setView(0);
        } else {
            biddingPackageDto.setView(actionHistoryRepository.countView(ActionTypeEnum.VIEW.getValue(),
                    Document.class.getSimpleName(),
                    code,
                    VendorUser.class.getSimpleName()));
        }
        return biddingPackageDto;
    }

    public List<BiddingPackageDto> getBiddingPackageByIds(Long companyId, List<String> ids) {
        List<BiddingPackage> biddingPackages = biddingPackageRepository.findByCompanyIdAndIdInAndStatus(companyId, ids, ENTITY_ACTIVE);
        return biddingPackages.stream().map(biddingPackage -> MapperUtils.map(biddingPackage, BiddingPackageDto.class)).collect(Collectors.toList());
    }

    public List<BiddingPackageDto> getAll(Long cid) {

        List<BiddingPackage> listBiddingPackage = biddingPackageRepository.findAllByCompanyIdAndStatus(cid, Constants.ENTITY_ACTIVE);

        return listBiddingPackage.stream().map(biddingPackage -> MapperUtils.map(biddingPackage, BiddingPackageDto.class)).collect(Collectors.toList());
    }

    public Page<BiddingPackageDto> newFilter(Long companyId, String userId, String query, List<String> state, List<String> partState,
                                             List<String> code, List<String> biddingType, List<String> vendorSelectionMethod,
                                             List<String> contractType, List<String> biddingPackageType, List<String> prNumbers,
                                             Integer isCanceled, Integer canCancel, Boolean canCreateDocumentary, Boolean hasPrOverPriceCeiling,
                                             Date closeTimeStart,
                                             Date closeTimeEnd,
                                             Integer sortRecord,
                                             List<String> buyerCodes,
                                             String taxNumber,
                                             List<String> type,
                                             Pageable pageable) throws TenantNotFoundException {
        Page<BiddingPackage> pagedBiddingPackage;

        if (StringUtils.isEmpty(query)) {
            query = "#";
        }
        if (state == null || state.isEmpty()) {
            state = null;
        }
        if (partState == null || partState.isEmpty()) {
            partState = null;
        } else {
            // get packageCode in PackageVendor
//            List<String> _packageCodes = biddingPackageVendorRe
        }

        if (biddingType == null || biddingType.isEmpty()) {
            biddingType = null;
        }
        if (vendorSelectionMethod == null || vendorSelectionMethod.isEmpty()) {
            vendorSelectionMethod = null;
        }
        if (contractType == null || contractType.isEmpty()) {
            contractType = null;
        }
        if (biddingPackageType == null || biddingPackageType.isEmpty()) {
            biddingPackageType = null;
        }

        if (prNumbers == null || prNumbers.isEmpty()) {
            prNumbers = null;
        }

        if (buyerCodes == null || buyerCodes.isEmpty()) {
            buyerCodes = null;
        }
        if (type == null || type.isEmpty()) {
            type = null;
        }
        // format time to filter
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        Date start;
        Date end;
        try {
            if (closeTimeStart == null) {
                start = new SimpleDateFormat("yyyy-MM-dd").parse("1980-12-12");
            } else {
                start = new SimpleDateFormat("yyyy-MM-dd").parse(formatter.format(closeTimeStart));
            }
            if (closeTimeEnd == null) {
                end = new SimpleDateFormat("yyyy-MM-dd").parse("4000-12-12");
            } else {
                Calendar c = Calendar.getInstance();
                c.setTime(closeTimeEnd);
                c.add(Calendar.DATE, 1);
                closeTimeEnd = c.getTime();
                end = new SimpleDateFormat("yyyy-MM-dd").parse(formatter.format(closeTimeEnd));
            }
        } catch (ParseException ex) {
            throw new BusinessException(ex.getMessage());
        }
        Integer filterCloseTime = 1;
        if (closeTimeEnd == null && closeTimeStart == null) {
            filterCloseTime = 0;
        }

        pagedBiddingPackage = biddingPackageRepository.newFilter(companyId,
                query,
                state,
                biddingType,
                vendorSelectionMethod,
                contractType,
                biddingPackageType,
                prNumbers,
                start,
                end,
                filterCloseTime,
                type,
                pageable);

        List<BiddingPackageDto> content = MapperUtils.map(pagedBiddingPackage.getContent(), BiddingPackageDto.class);


        return new PageImpl<>(content, pageable, pagedBiddingPackage.getTotalElements());

    }

    //thay doi trang thai goi thau sau khi gui mail o Xu Ly Tinh Huong
    public void changeStateAfterSendEmail(String biddingCode, Long cid, String uid, String type) {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCodeAndCompanyId(biddingCode, cid)
                .orElseThrow(() -> new ExecutionException("Bidding Package not found with code: " + biddingCode));

        switch (type) {
            case "XLTH_SDG":
                biddingPackage.setState(BiddingPackageEnum.HANDLE_SITUATION.getValue());
                break;
            case "HSMT_HSYC":
                break;
            case "TTQD_HT_DTL":
                break;
            case "TTQD_HT":
                break;
            case "KQDGKT_LCNT": //Ket qua danh gia ky thuat/LCNT o 1 giai doan 2 tui
                biddingPackage.setState(BiddingPackageEnum.COMPLETE_TECHNICAL_PROPOSAL.getValue());
                break;
            case "TTQD_PDKHMS":
                biddingPackage.setState(BiddingPackageEnum.NEGOTIATE_CONTRACTOR_SELECTION.getValue());
                break;
            // Thêm các case khác tương ứng với các trạng thái
            default:
                throw new IllegalArgumentException("Unknown type: " + type);
        }

        biddingPackageRepository.save(biddingPackage);
    }

    public BiddingPackage changeStateNegotiateContractorSelection(Long companyId, String userId, String biddingPackageCode, String state) {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCode(biddingPackageCode)
                .orElseThrow(() -> new BusinessException("BiddingPackage not found with code: " + biddingPackageCode));
        biddingPackage.setState(state);
        return biddingPackageRepository.save(biddingPackage);
    }
}