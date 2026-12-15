package com.xdp.service;

import com.xdp.command.BidDocumentDto;
import com.xdp.dto.*;
import com.xdp.ebiddinglib.utils.enums.BiddingEvaluationStateEnum;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.tenant.TenantManager;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.MapUtils;
import com.xdp.utils.constant.CommonState;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.EvaluationCriteriaType;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class BiddingEvaluationService extends BaseService<BiddingEvaluation, Long, BiddingEvaluationRepository> {
    private final BiddingDocumentV2Service biddingDocumentV2Service;
    private final BiddingPackageVendorRepository biddingPackageVendorRepository;
    @Value("${nspace.service.tenantVendor:ebiding-public-tenant}")
    public String tenantVendor;
    private final BiddingEvaluationItemRepository detailRepository;
    private final BiddingEvaluationCriteriaRepository criteriaRepository;

    private final WorkflowService workflowService;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;
    private final BiddingPackageItemService biddingPackageItemService;
    private final BiddingPackageRepository biddingPackageRepository;
    private final BiddingPackageItemRepository biddingPackageItemRepository;
    private final GenCodeService genCodeService;
    private final TenantManager tm;
    private final SystemConfigService systemConfigService;
    private final MdService mdService;
    /** Lazy: PriceBankSyncService phụ thuộc ngược lại BiddingEvaluationService (đọc HSDT). */
    @org.springframework.beans.factory.annotation.Autowired
    @org.springframework.context.annotation.Lazy
    private PriceBankSyncService priceBankSyncService;
    private final BiddingPackageVendorRepository packageVendorRepository;
    private final PermissionService permissionService;

    private final PriceStandardService priceStandardService;

    private final VendorSelectionPlanRepository vendorSelectionPlanRepository;

    public BiddingEvaluationService(BiddingEvaluationRepository BiddingEvaluationRepository,
                                    BiddingEvaluationItemRepository detailRepository,
                                    BiddingEvaluationCriteriaRepository criteriaRepository,
                                    WorkflowService workflowService,
                                    DataProcessAutoCallRepo dataProcessAutoCallRepo,
                                    BiddingPackageItemService biddingPackageItemService, BiddingPackageRepository biddingPackageRepository,
                                    BiddingPackageItemRepository biddingPackageItemRepository,
                                    GenCodeService genCodeService,
                                    TenantManager tm,
                                    SystemConfigService systemConfigService,
                                    PriceStandardService priceStandardService,
                                    MdService mdService, VendorSelectionPlanRepository vendorSelectionPlanRepository, BiddingDocumentV2Service biddingDocumentV2Service,
                                    BiddingPackageVendorRepository packageVendorRepository, BiddingPackageVendorRepository biddingPackageVendorRepository, PermissionService permissionService) {
        super(BiddingEvaluationRepository);
        this.detailRepository = detailRepository;
        this.criteriaRepository = criteriaRepository;
        this.workflowService = workflowService;
        this.dataProcessAutoCallRepo = dataProcessAutoCallRepo;
        this.biddingPackageItemService = biddingPackageItemService;
        this.biddingPackageRepository = biddingPackageRepository;
        this.biddingPackageItemRepository = biddingPackageItemRepository;
        this.genCodeService = genCodeService;
        this.tm = tm;
        this.systemConfigService = systemConfigService;
        this.priceStandardService = priceStandardService;
        this.mdService = mdService;
        this.vendorSelectionPlanRepository = vendorSelectionPlanRepository;
        this.biddingDocumentV2Service = biddingDocumentV2Service;
        this.packageVendorRepository = packageVendorRepository;
        this.biddingPackageVendorRepository = biddingPackageVendorRepository;
        this.permissionService = permissionService;
    }

    private void valid(Long cid, String uid, BiddingEvaluationDto dto, Integer type) {
        //valid something here if it needs
        if (dto.getCode() == null) {
            throw new BusinessException("code_is_required");
        } else {
            Optional<BiddingEvaluation> existed = repository.findByCompanyIdAndCodeAndStatus(cid, dto.getCode(), Constants.ENTITY_ACTIVE);
            if (existed.isPresent() && type == 1) {
                throw new BusinessException("bidding_evaluation_code_has_existed");
            }
        }
        if (dto.getVendorCode() == null) {
            throw new BusinessException("vendor_code_is_required");
        } else if (dto.getBiddingPackageCode() == null) {
            throw new BusinessException("bidding_package_code_is_required");
        } else {
            Optional<BiddingEvaluation> existed = repository.findByCompanyIdAndBiddingPackageCodeAndVendorCodeAndStatus(cid,
                    dto.getBiddingPackageCode(), dto.getVendorCode(), Constants.ENTITY_ACTIVE);
            if (existed.isPresent() && type == 1) {
                throw new BusinessException("bidding_evaluation_has_existed");
            }
        }
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new BusinessException("bidding_evaluation_item_required");
        }

        if (type == 2) {
            if (dto.getId() == null) {
                throw new BusinessException("bidding_evaluation_id_required");
            }
        }

        if (ObjectUtils.isEmpty(dto.getTechnicalCriterias()) && ObjectUtils.isEmpty(dto.getFinancicalCriterias())) {
            throw new BusinessException("bidding_evaluation_criteria_required");
        }

    }

    public void switchTenant(String tenant) {
        for (Object t : tm.getTenantList()) {
            if (t.toString().equals(tenantVendor)) {
                tm.getCurrentTenant().set(tenantVendor);
                break;
            }
        }
    }

    @Transactional
    public BiddingEvaluationDto create(Long companyId, String actorId, BiddingEvaluationDto command) {
        switchTenant(tenantVendor);
        Long cid = systemConfigService.getSourceCompanyConfig(companyId, "system");

        // Sinh mã qua cấu hình sinh mã của md (gen-code-config), không dùng config-service.
        String code = genCodeService.generateCode(cid, actorId, GenCodeService.EntityType.bidding_evaluation);
        if (code != null) {
            command.setCode(code);
        }

        valid(cid, actorId, command, 1);
        BiddingEvaluation biddingEvaluation = BiddingEvaluation.of(cid, actorId, command);
        biddingEvaluation.setBeState(BiddingEvaluationStateEnum.BD_RECEIVED.getCode());
        biddingEvaluation.setSubmitDate(Instant.now());
        biddingEvaluation = repository.save(biddingEvaluation); // save to database

        List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCodeAndStatus(cid, command.getBiddingPackageCode(), Constants.ENTITY_ACTIVE);
        PriceStandardDetailRequestDto requestPriceStandard = new PriceStandardDetailRequestDto();
        requestPriceStandard.setItemsCode(biddingPackageItems.stream().map(BiddingPackageItem::getMaterialCode).distinct().toList());

        List<PriceStandardDetailDto> priceStandardDtos = priceStandardService.priceStandardDetailByItems(cid, requestPriceStandard);

        Long id = biddingEvaluation.getId();
        List<BiddingEvaluationItem> details = new ArrayList<>();
        List<BiddingEvaluationCriteria> technicalCriterias = new ArrayList<>();
        List<BiddingEvaluationCriteria> financicalCriterias = new ArrayList<>();
        if (id != null) {
            details = command.getItems().stream().map(d -> {
                BiddingPackageItem biddingPackageItem = biddingPackageItems.stream().filter(b -> b.getId().equals(d.getBiddingPackageItemId())).findFirst().orElse(null);
                BiddingEvaluationItem detail = BiddingEvaluationItem.of(cid, actorId, id, d);
                if (biddingPackageItem != null) {
                    Double standardPrice = priceStandardDtos.stream().filter(p -> p.getItemCode().equals(biddingPackageItem.getMaterialCode())).findFirst().map(PriceStandardDetailDto::getCurrentPrice).orElse(BigDecimal.ZERO).doubleValue();
                    detail.setStandardPrice(standardPrice);
                } else {
                    detail.setStandardPrice(0D);
                }
                return detail;
            }).collect(Collectors.toList());
            if (!details.isEmpty()) {
                details = detailRepository.saveAll(details);
            }

            if (command.getTechnicalCriterias() != null) {
                technicalCriterias = command.getTechnicalCriterias().stream().map(c -> {
                    c.setEvaluationCriteriaType(EvaluationCriteriaType.TECHNICAL);
                    BiddingEvaluationCriteria criteria = BiddingEvaluationCriteria.of(cid, actorId, id, c);
                    return criteria;
                }).collect(Collectors.toList());
                if (!technicalCriterias.isEmpty()) {
                    technicalCriterias = criteriaRepository.saveAll(technicalCriterias);
                }
            }

            if (command.getFinancicalCriterias() != null) {
                financicalCriterias = command.getFinancicalCriterias().stream().map(c -> {
                    c.setEvaluationCriteriaType(EvaluationCriteriaType.FINANCIAL);
                    BiddingEvaluationCriteria criteria = BiddingEvaluationCriteria.of(cid, actorId, id, c);
                    return criteria;
                }).collect(Collectors.toList());
                if (!financicalCriterias.isEmpty()) {
                    financicalCriterias = criteriaRepository.saveAll(financicalCriterias);
                }
            }

        }
        BiddingEvaluationDto res = MapperUtils.map(biddingEvaluation, BiddingEvaluationDto.class);
        res.setItems(MapperUtils.map(details, BiddingEvaluationItemDto.class));
        res.setFinancicalCriterias(MapperUtils.map(financicalCriterias, BiddingEvaluationCriteriaDto.class));
        res.setTechnicalCriterias(MapperUtils.map(technicalCriterias, BiddingEvaluationCriteriaDto.class));

        return bindBiddingEvaluation(cid, res);
    }


    @Transactional
    public BiddingEvaluationDto update(Long companyId, String actorId, Long id, BiddingEvaluationDto command, boolean isPortal, boolean nextState) {
        switchTenant(tenantVendor);
        Long cid = systemConfigService.getSourceCompanyConfig(companyId, "system");

        valid(cid, actorId, command, 2);
        BiddingEvaluation currBidding = repository.findByCompanyIdAndIdAndStatus(cid, id, Constants.ENTITY_ACTIVE);
        if (currBidding.getId() == null) {
            throw new BusinessException("bidding_evaluation_not_found");
        }
        BeanUtils.copyProperties(command, currBidding, "companyId", "createBy", "createDate", "modifiedDate", "version", "id");
        currBidding.setUpdateBy(actorId);
        currBidding.setModifiedDate(Instant.now());
        currBidding = repository.save(currBidding);
        if (!nextState){
            if (!isPortal
//                    && Objects.isNull(currBidding.getProcessInstanceId())
            ) {
                currBidding.setBeState(BiddingEvaluationStateEnum.BD_EVA_DONE.getCode());
                currBidding = repository.save(currBidding);

                String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                        BiddingEvaluation.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
                Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(currBidding).getMap());
                workflowService.startRequest(RequestContext.of(cid, actorId), currBidding.getId(), entityName, entityName, currBidding.getName(), variables);
            }
        }

        List<BiddingEvaluationItem> details = new ArrayList<>();
        List<Long> detailIds = command.getItems().stream().map(BiddingEvaluationItemDto::getId).collect(Collectors.toList());

        if (!detailIds.isEmpty()) {
            List<BiddingEvaluationItem> currDetails = detailRepository.findByCompanyIdAndIdInAndStatus(cid, detailIds, Constants.ENTITY_ACTIVE);
            if (currDetails.isEmpty()) {
                throw new BusinessException("bidding_evaluation_item_not_found");
            }
            details = command.getItems().stream().map(d -> {
                BiddingEvaluationItem detail = currDetails.stream().filter(cd -> cd.getId().equals(d.getId())).findFirst().get();
                BeanUtils.copyProperties(d, detail, "companyId", "createBy", "createDate", "modifiedDate", "version", "id");
                detail.setUpdateBy(actorId);
                detail.setModifiedDate(Instant.now());
                return detail;
            }).collect(Collectors.toList());
            details = detailRepository.saveAll(details);
        }

        List<Long> technicalCriteriaIds = command.getTechnicalCriterias().stream().map(BiddingEvaluationCriteriaDto::getId).toList();
        List<BiddingEvaluationCriteria> teachnicalCriteriaList = new ArrayList<>();
        if (!technicalCriteriaIds.isEmpty()) {
            List<BiddingEvaluationCriteria> currCriteriaList = criteriaRepository.findByCompanyIdAndIdInAndStatus(cid, technicalCriteriaIds, Constants.ENTITY_ACTIVE);
            if (currCriteriaList.isEmpty()) {
                throw new BusinessException("bidding_evaluation_criteria_not_found");
            }
            teachnicalCriteriaList = command.getTechnicalCriterias().stream().map(c -> {
                BiddingEvaluationCriteria criteria = currCriteriaList.stream().filter(cc -> cc.getId().equals(c.getId())).findFirst().get();
                String tamNote = criteria.getNote();
                Double tamScore = criteria.getScore();
                Boolean tamIsPassed = criteria.getIsPassed();
                BeanUtils.copyProperties(c, criteria, "companyId", "createBy", "createDate", "modifiedDate", "version", "id");
                criteria.setUpdateBy(actorId);
                criteria.setEvaluationCriteriaType(EvaluationCriteriaType.TECHNICAL);
                criteria.setModifiedDate(Instant.now());
                // portal ko dc phép update
                if (isPortal) {
                    criteria.setNote(tamNote);
                    criteria.setScore(tamScore);
                    criteria.setIsPassed(tamIsPassed);
                }
                return criteria;
            }).collect(Collectors.toList());
            teachnicalCriteriaList = criteriaRepository.saveAll(teachnicalCriteriaList);
        }

        List<Long> financicalCriteriaIds = command.getFinancicalCriterias().stream().map(BiddingEvaluationCriteriaDto::getId).toList();
        List<BiddingEvaluationCriteria> financicalCriteriaList = new ArrayList<>();
        if (!financicalCriteriaIds.isEmpty()) {
            List<BiddingEvaluationCriteria> currCriteriaList = criteriaRepository.findByCompanyIdAndIdInAndStatus(cid, financicalCriteriaIds, Constants.ENTITY_ACTIVE);
            if (currCriteriaList.isEmpty()) {
                throw new BusinessException("bidding_evaluation_criteria_not_found");
            }
            financicalCriteriaList = command.getFinancicalCriterias().stream().map(c -> {
                BiddingEvaluationCriteria criteria = currCriteriaList.stream().filter(cc -> cc.getId().equals(c.getId())).findFirst().get();
                String tamNote = criteria.getNote();
                Double tamScore = criteria.getScore();
                Boolean tamIsPassed = criteria.getIsPassed();
                if (isPortal) {
                    criteria.setNote(tamNote);
                    criteria.setScore(tamScore);
                    criteria.setIsPassed(tamIsPassed);
                }
                BeanUtils.copyProperties(c, criteria, "companyId", "createBy", "createDate", "modifiedDate", "version", "id");
                criteria.setUpdateBy(actorId);
                criteria.setEvaluationCriteriaType(EvaluationCriteriaType.FINANCIAL);
                criteria.setModifiedDate(Instant.now());
                return criteria;
            }).collect(Collectors.toList());
            financicalCriteriaList = criteriaRepository.saveAll(financicalCriteriaList);
        }


        BiddingEvaluationDto res = MapperUtils.map(currBidding, BiddingEvaluationDto.class);
        res.setItems(MapperUtils.map(details, BiddingEvaluationItemDto.class));
        res.setTechnicalCriterias(MapperUtils.map(teachnicalCriteriaList, BiddingEvaluationCriteriaDto.class));
        res.setFinancicalCriterias(MapperUtils.map(financicalCriteriaList, BiddingEvaluationCriteriaDto.class));
        return bindBiddingEvaluation(cid, res);

    }

    public BiddingEvaluationDto detail(Long companyId, String actorId, Long id) {
        switchTenant(tenantVendor);
        Long cid = systemConfigService.getSourceCompanyConfig(companyId, "system");

        BiddingEvaluation biddingEvaluation = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));
        List<BiddingEvaluationItem> details = detailRepository.findByCompanyIdAndBiddingEvaluationIdAndStatus(cid, id, Constants.ENTITY_ACTIVE);
        List<BiddingEvaluationCriteria> criterias = criteriaRepository.findByCompanyIdAndBiddingEvaluationIdAndStatus(cid, id, Constants.ENTITY_ACTIVE);

        BiddingEvaluationDto res = MapperUtils.map(biddingEvaluation, BiddingEvaluationDto.class);
        res.setItems(MapperUtils.map(details, BiddingEvaluationItemDto.class));
        fillShoppingSector(cid, biddingEvaluation.getBiddingPackageCode(), res.getItems());
        List<BiddingEvaluationCriteria> technicalCriterias = new ArrayList<>();
        List<BiddingEvaluationCriteria> financicalCriterias = new ArrayList<>();
        criterias.forEach(biddingEvaluationCriteria -> {
            biddingEvaluationCriteria.setScore(null); // portal ko cho hiển thị
            biddingEvaluationCriteria.setIsPassed(null); // portal ko cho hiển thị
            biddingEvaluationCriteria.setNote(null);
            if (biddingEvaluationCriteria.getEvaluationCriteriaType().equals(EvaluationCriteriaType.TECHNICAL)) {
                technicalCriterias.add(biddingEvaluationCriteria);
            }
            if (biddingEvaluationCriteria.getEvaluationCriteriaType().equals(EvaluationCriteriaType.FINANCIAL)) {
                financicalCriterias.add(biddingEvaluationCriteria);
            }
        });
        res.setFinancicalCriterias(MapperUtils.map(financicalCriterias, BiddingEvaluationCriteriaDto.class));
        res.setTechnicalCriterias(MapperUtils.map(technicalCriterias, BiddingEvaluationCriteriaDto.class));
        BiddingEvaluationDto biddingEvaluationDto = bindBiddingEvaluation(cid, res);
        biddingEvaluationDto.buildConfigWorkflow();
        return biddingEvaluationDto;
    }

    public List<BiddingEvaluationDto> list(Long companyId, String actorId) {
        switchTenant(tenantVendor);
        Long cid = systemConfigService.getSourceCompanyConfig(companyId, "system");

        List<BiddingEvaluation> biddingEvaluations = repository.findByCompanyIdAndStatus(cid, Constants.ENTITY_ACTIVE);
        List<Long> ids = biddingEvaluations.stream().map(BiddingEvaluation::getId).collect(Collectors.toList());
        List<BiddingEvaluationItem> details = detailRepository.findByCompanyIdAndBiddingEvaluationIdInAndStatus(cid, ids, Constants.ENTITY_ACTIVE);
        List<BiddingEvaluationCriteria> criterias = criteriaRepository.findByCompanyIdAndBiddingEvaluationIdInAndStatus(cid, ids, Constants.ENTITY_ACTIVE);

        Map<Long, List<BiddingEvaluationItem>> detailMap = details.stream().collect(Collectors.groupingBy(BiddingEvaluationItem::getBiddingEvaluationId));
        Map<Long, List<BiddingEvaluationCriteria>> criteriaMap = criterias.stream().collect(Collectors.groupingBy(BiddingEvaluationCriteria::getBiddingEvaluationId));

        List<BiddingEvaluationDto> res = biddingEvaluations.stream().map(e -> {
            BiddingEvaluationDto dto = MapperUtils.map(e, BiddingEvaluationDto.class);
            List<BiddingEvaluationItem> detailList = detailMap.get(e.getId());
            List<BiddingEvaluationCriteria> criteriaList = criteriaMap.get(e.getId());

            if (detailList != null) {
                dto.setItems(MapperUtils.map(detailList, BiddingEvaluationItemDto.class));
            }
            if (criteriaList != null) {
                List<BiddingEvaluationCriteria> technicalCriterias = new ArrayList<>();
                List<BiddingEvaluationCriteria> financicalCriterias = new ArrayList<>();
                criterias.parallelStream().forEach(biddingEvaluationCriteria -> {
                    if (Objects.isNull(biddingEvaluationCriteria.getEvaluationCriteriaType())) {
                        return;
                    }
                    if (biddingEvaluationCriteria.getEvaluationCriteriaType().equals(EvaluationCriteriaType.TECHNICAL)) {
                        technicalCriterias.add(biddingEvaluationCriteria);
                    }
                    if (biddingEvaluationCriteria.getEvaluationCriteriaType().equals(EvaluationCriteriaType.FINANCIAL)) {
                        financicalCriterias.add(biddingEvaluationCriteria);
                    }
                });
                dto.setTechnicalCriterias(MapperUtils.map(technicalCriterias, BiddingEvaluationCriteriaDto.class));
                dto.setFinancicalCriterias(MapperUtils.map(financicalCriterias, BiddingEvaluationCriteriaDto.class));
            }

            return dto;
        }).collect(Collectors.toList());
        return bindBiddingEvaluation(cid, res);
    }

    public List<BiddingEvaluationDto> listByPackageCode(Long cid, String packageCode) {
        switchTenant(tenantVendor);
        cid = systemConfigService.getSourceCompanyConfig(cid, "system");

        List<BiddingEvaluation> biddingEvaluations = repository.findByCompanyIdAndBiddingPackageCodeAndStatus(cid, packageCode, Constants.ENTITY_ACTIVE);

        List<BiddingPackageVendor> vendorList = biddingPackageVendorRepository.findByCompanyIdAndBiddingPackageCode(cid, packageCode);

        List<BiddingEvaluationDto> biddingEvaluationDtos = MapperUtils.map(biddingEvaluations, BiddingEvaluationDto.class);

        return vendorList
                .stream()
                .map(vendor -> {
                    BiddingEvaluationDto evaluationDto = biddingEvaluationDtos
                            .stream()
                            .filter(biddingEvaluationDto -> biddingEvaluationDto.getBiddingPackageCode() != null
                                    && biddingEvaluationDto.getBiddingPackageCode().equals(vendor.getBiddingPackageCode())
                                    && biddingEvaluationDto.getVendorCode() != null && biddingEvaluationDto.getVendorCode().equals(vendor.getCode())
                            )
                            .findFirst().orElse(null);
                    if (evaluationDto == null) {
                        evaluationDto = BiddingEvaluationDto.builder()
                                .beState(BiddingEvaluationStateEnum.BD_NOT_RECEIVED.getCode())
                                .biddingPackageCode(vendor.getBiddingPackageCode())
                                .name(vendor.getFormalName())
                                .vendorCode(vendor.getCode())
                                .build();
                    }
                    return evaluationDto;
                })
                .toList();
    }

    public List<BiddingEvaluationDto> listByPackage(Long cid, String packageCode) {
        switchTenant(tenantVendor);
        cid = systemConfigService.getSourceCompanyConfig(cid, "system");

        List<BiddingEvaluation> biddingEvaluations = repository.findByCompanyIdAndBiddingPackageCodeAndStatus(cid, packageCode, Constants.ENTITY_ACTIVE);

        return MapperUtils.map(biddingEvaluations, BiddingEvaluationDto.class);
    }


    public BiddingEvaluationDto getByPackageCodeAndVendorCode(Long cid, String packageCode, String vendorCode) {
        switchTenant(tenantVendor);
        cid = systemConfigService.getSourceCompanyConfig(cid, "system");

        Optional<BiddingEvaluation> biddingEvaluation = repository.findByCompanyIdAndBiddingPackageCodeAndVendorCodeAndStatus(cid,
                packageCode, vendorCode, Constants.ENTITY_ACTIVE);
        if (!biddingEvaluation.isPresent()) {
            throw new BusinessException("bidding_evaluation_not_found");
        }
        List<BiddingEvaluationItem> details = detailRepository.findByCompanyIdAndBiddingEvaluationIdAndStatus(cid,
                biddingEvaluation.get().getId(), Constants.ENTITY_ACTIVE);
        List<BiddingEvaluationCriteria> technicalCriterias = new ArrayList<>();
        List<BiddingEvaluationCriteria> financicalCriterias = new ArrayList<>();
        criteriaRepository.findByCompanyIdAndBiddingEvaluationIdAndStatus(
                        cid, biddingEvaluation.get().getId(), Constants.ENTITY_ACTIVE)
                .forEach(biddingEvaluationCriteria -> {
                    biddingEvaluationCriteria.setNote(null);
                    biddingEvaluationCriteria.setScore(null);
                    biddingEvaluationCriteria.setIsPassed(null);
                    if (biddingEvaluationCriteria.getEvaluationCriteriaType().equals(EvaluationCriteriaType.TECHNICAL)) {
                        technicalCriterias.add(biddingEvaluationCriteria);
                    }
                    if (biddingEvaluationCriteria.getEvaluationCriteriaType().equals(EvaluationCriteriaType.FINANCIAL)) {
                        financicalCriterias.add(biddingEvaluationCriteria);
                    }
                });

        BiddingEvaluationDto res = MapperUtils.map(biddingEvaluation, BiddingEvaluationDto.class);
        res.setItems(MapperUtils.map(details, BiddingEvaluationItemDto.class));
        res.setTechnicalCriterias(MapperUtils.map(technicalCriterias, BiddingEvaluationCriteriaDto.class));
        res.setFinancicalCriterias(MapperUtils.map(financicalCriterias, BiddingEvaluationCriteriaDto.class));
        return bindBiddingEvaluation(cid, res);
    }

    public Map<String, Object> getSummaryByBiddingPackageCode(Long cid, String packageCode) {
        switchTenant(tenantVendor);
        cid = systemConfigService.getSourceCompanyConfig(cid, "system");

        Map<String, Object> res = new HashMap<>();
        List<BiddingEvaluation> biddingEvaluations = repository.findByCompanyIdAndBiddingPackageCodeAndStatus(cid, packageCode, Constants.ENTITY_ACTIVE);
        if (biddingEvaluations.isEmpty()) {
            throw new BusinessException("bidding_evaluation_not_found");
        }
        Map<String, BiddingEvaluation> biddingEvaluationMap = biddingEvaluations.stream().collect(Collectors.toMap(BiddingEvaluation::getVendorCode, e -> e));
        List<BiddingEvaluationItem> details = detailRepository.findByCompanyIdAndBiddingEvaluationIdInAndStatus(cid,
                biddingEvaluations.stream().map(BiddingEvaluation::getId).collect(Collectors.toList()), Constants.ENTITY_ACTIVE);

        List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCodeAndStatus(cid, packageCode, Constants.ENTITY_ACTIVE);
        List<BiddingPackageItemDto> biddingPackageItemDtos = biddingPackageItems.stream().map(b -> {
            BiddingPackageItemDto dto = MapperUtils.map(b, BiddingPackageItemDto.class);
            dto.setBiddingPackageCode(packageCode);
            return dto;
        }).toList();

        List<BiddingEvaluationCriteria> criterias = criteriaRepository.findByCompanyIdAndBiddingEvaluationIdInAndStatus(
                cid, biddingEvaluations.stream().map(BiddingEvaluation::getId).collect(Collectors.toList()), Constants.ENTITY_ACTIVE);

        Map<Long, List<BiddingEvaluationItem>> detailMap = details.stream().collect(Collectors.groupingBy(BiddingEvaluationItem::getBiddingEvaluationId));
        Map<Long, List<BiddingEvaluationCriteria>> criteriaMap = criterias.stream().collect(Collectors.groupingBy(BiddingEvaluationCriteria::getBiddingEvaluationId));
        List<String> biddingPackageItemIds = details.stream().map(BiddingEvaluationItem::getBiddingPackageItemId).distinct().toList();
        List<String> refTypeIds = criterias.stream().map(BiddingEvaluationCriteria::getRefTypeId).distinct().toList();
        List<String> vendorCodes = biddingEvaluations.stream().map(BiddingEvaluation::getVendorCode).distinct().toList();

        PriceStandardDetailRequestDto requestPriceStandard = new PriceStandardDetailRequestDto();
        requestPriceStandard.setItemsCode(biddingPackageItems.stream().map(BiddingPackageItem::getMaterialCode).distinct().toList());

        List<PriceStandardDetailDto> priceStandardDtos = priceStandardService.priceStandardDetailByItems(cid, requestPriceStandard);

        List<Map<String, Object>> pivotPrice = new ArrayList<>();
        for (String itemId : biddingPackageItemIds) {
            Map<String, Object> map = new HashMap<>();
            BiddingPackageItemDto biddingPackageItemDto = biddingPackageItemDtos.stream().filter(b -> b.getId().equals(itemId)).findFirst().orElse(null);
            if (biddingPackageItemDto == null) {
                continue;
            }
            map.put("itemCode", biddingPackageItemDto.getMaterialCode());
            map.put("itemName", biddingPackageItemDto.getMaterialName());
            map.put("refItemId", biddingPackageItemDto.getId());
            map.put("quantity", biddingPackageItemDto.getQuantity());
            for (String vendorCode : vendorCodes) {
                BiddingEvaluation biddingEvaluation = biddingEvaluationMap.get(vendorCode);
                if (biddingEvaluation != null) {
                    List<BiddingEvaluationItem> detail = detailMap.get(biddingEvaluation.getId());
                    if (detail != null) {
                        BiddingEvaluationItem item = detail.stream().filter(d -> d.getBiddingPackageItemId().equals(itemId)).findFirst().orElse(null);
                        if (item != null) {
                            Double materialPrice = item.getMaterialPrice() == null ? 0D : item.getMaterialPrice();
                            Double materialTax = item.getMaterialTax() == null ? 0D : (item.getMaterialTax() / 100);
                            Double constructionPrice = item.getConstructionPrice() == null ? 0D : item.getConstructionPrice();
                            Double constructionTax = item.getConstructionTax() == null ? 0D : (item.getConstructionTax() / 100);
                            BigDecimal totalPrice = BigDecimal.valueOf((((materialPrice * materialTax) + materialPrice) +
                                    ((constructionPrice * constructionTax) + constructionPrice))).multiply(biddingPackageItemDto.getQuantity());
                            map.put(vendorCode, totalPrice);
                        } else {
                            map.put(vendorCode, null);
                        }
                        PriceStandardDetailDto standardPrice = priceStandardDtos.stream().filter(p -> p.getItemCode().equals(biddingPackageItemDto.getMaterialCode())).findFirst().orElse(null);
                        map.put("standardPrice", standardPrice == null ? null : (standardPrice.getCurrentPrice().multiply(biddingPackageItemDto.getQuantity())));
                    }
                }
            }
            pivotPrice.add(map);
        }
        res.put("items", pivotPrice);

        List<Map<String, Object>> technicalPivotCriteria = new ArrayList<>();
        List<Map<String, Object>> financialPivotCriteria = new ArrayList<>();

        for (String refTypeId : refTypeIds) {
            Map<String, Object> technicalMap = new HashMap<>();
            Map<String, Object> financialMap = new HashMap<>();

            boolean hasTechnicalData = false;
            boolean hasFinancialData = false;

            // Đặt refTypeId trước khi loop vendors
            technicalMap.put("refTypeId", refTypeId);
            financialMap.put("refTypeId", refTypeId);

            for (String vendorCode : vendorCodes) {
                BiddingEvaluation biddingEvaluation = biddingEvaluationMap.get(vendorCode);
                if (biddingEvaluation != null) {
                    Map<EvaluationCriteriaType, List<BiddingEvaluationCriteria>> mapCriteria = criteriaMap.get(biddingEvaluation.getId()).stream()
                            .filter(x -> x.getEvaluationCriteriaType() != null)
                            .collect(Collectors.groupingBy(BiddingEvaluationCriteria::getEvaluationCriteriaType));

                    if (!ObjectUtils.isEmpty(mapCriteria.get(EvaluationCriteriaType.TECHNICAL))) {
                        List<BiddingEvaluationCriteria> items = mapCriteria.get(EvaluationCriteriaType.TECHNICAL).stream().filter(d -> d.getRefTypeId().equals(refTypeId)).toList();
                        if (!items.isEmpty()) {
                            hasTechnicalData = true;
                            List<BiddingEvaluationCriteria> passItems = items.stream().filter(d -> d.getIsPassed() != null && d.getScore() == null).toList();
                            List<BiddingEvaluationCriteria> scoreItems = items.stream().filter(d -> d.getIsPassed() == null && d.getScore() != null).toList();
                            if (!passItems.isEmpty()) {
                                if (passItems.stream().anyMatch(x -> !x.getIsPassed())) {
                                    technicalMap.put(vendorCode, false);
                                } else {
                                    technicalMap.put(vendorCode, true);
                                }
                            } else {
                                technicalMap.put(vendorCode, scoreItems.stream().map(BiddingEvaluationCriteria::getScore).reduce(0D, Double::sum));
                            }
                        }
                    }

                    if (!ObjectUtils.isEmpty(mapCriteria.get(EvaluationCriteriaType.FINANCIAL))) {
                        List<BiddingEvaluationCriteria> items = mapCriteria.get(EvaluationCriteriaType.FINANCIAL).stream().filter(d -> d.getRefTypeId().equals(refTypeId)).toList();
                        if (!items.isEmpty()) {
                            hasFinancialData = true;
                            List<BiddingEvaluationCriteria> passItems = items.stream().filter(d -> d.getIsPassed() != null && d.getScore() == null).toList();
                            List<BiddingEvaluationCriteria> scoreItems = items.stream().filter(d -> d.getIsPassed() == null && d.getScore() != null).toList();
                            if (!passItems.isEmpty()) {
                                if (passItems.stream().anyMatch(x -> !x.getIsPassed())) {
                                    financialMap.put(vendorCode, false);
                                } else {
                                    financialMap.put(vendorCode, true);
                                }
                            } else {
                                financialMap.put(vendorCode, scoreItems.stream().map(BiddingEvaluationCriteria::getScore).reduce(0D, Double::sum));
                            }
                        }
                    }
                }
            }
            if (hasTechnicalData) {
                technicalPivotCriteria.add(technicalMap);
            }
            if (hasFinancialData) {
                financialPivotCriteria.add(financialMap);
            }
        }
        res.put("technicalCriteria", technicalPivotCriteria);
        res.put("financialCriteria", financialPivotCriteria);

        VendorSelectionPlan vendorSelectionPlan = vendorSelectionPlanRepository.findByCompanyIdAndBiddingPackageCodeAndStatusAndVspStateNot(cid, packageCode, 1, Constants.CANCELED)
                .orElseThrow(() -> new BusinessException("Not found vendor selection plan: " + packageCode));

        res.put("expectedReleaseTime", vendorSelectionPlan.getExpectedReleaseTime());
        res.put("expectedExpireTime", vendorSelectionPlan.getExpectedExpireTime());
        return res;
    }

    public List<Map<String, Object>> getListEvaluationItemSummaryByBiddingPackageCode(Long companyId, String bpCode, String itemId) {
        switchTenant(tenantVendor);
        Long cid = systemConfigService.getSourceCompanyConfig(companyId, "system");

        List<BiddingEvaluation> biddingEvaluations = repository.findByCompanyIdAndBiddingPackageCodeAndStatus(cid, bpCode, Constants.ENTITY_ACTIVE);
        if (biddingEvaluations.isEmpty()) {
            throw new BusinessException("bidding_evaluation_not_found");
        }
        List<BiddingEvaluationItem> details = detailRepository.findByCompanyIdAndBiddingEvaluationIdInAndBiddingPackageItemIdAndStatus(cid,
                biddingEvaluations.stream().map(BiddingEvaluation::getId).collect(Collectors.toList()),
                itemId, Constants.ENTITY_ACTIVE);
        Map<Long, BiddingEvaluationItem> detailMap = details.stream().collect(Collectors.toMap(BiddingEvaluationItem::getBiddingEvaluationId, e -> e));
        List<Map<String, Object>> res = new ArrayList<>();

        for (BiddingEvaluation biddingEvaluation : biddingEvaluations) {
            Map<String, Object> map = new HashMap<>();
            map.put("vendorCode", biddingEvaluation.getVendorCode());
            BiddingEvaluationItem item = detailMap.get(biddingEvaluation.getId());
            map.put("origin", item.getOrigin());
            map.put("branch", item.getBranch());
            map.put("model", item.getModel());
            map.put("materialPrice", item.getMaterialPrice());
            map.put("materialTax", item.getMaterialTax());
            map.put("constructionPrice", item.getConstructionPrice());
            map.put("constructionTax", item.getConstructionTax());
            map.put("note", item.getNote());
            res.add(map);
        }
        return res;
    }

    public List<Map<String, Object>> getListEvaluationCriteriaSummaryByBiddingPackageCode(Long companyId, String bpCode, String evaluationCriteriaId) {
        switchTenant(tenantVendor);
        Long cid = systemConfigService.getSourceCompanyConfig(companyId, "system");

        List<BiddingEvaluation> biddingEvaluations = repository.findByCompanyIdAndBiddingPackageCodeAndStatus(cid, bpCode, Constants.ENTITY_ACTIVE);
        if (biddingEvaluations.isEmpty()) {
            throw new BusinessException("bidding_evaluation_not_found");
        }
        List<BiddingEvaluationCriteria> criterias = criteriaRepository.findByCompanyIdAndBiddingEvaluationIdInAndRefTypeIdAndStatus(
                cid, biddingEvaluations.stream().map(BiddingEvaluation::getId).collect(Collectors.toList()), evaluationCriteriaId, Constants.ENTITY_ACTIVE);
        Map<Long, List<BiddingEvaluationCriteria>> criteriaMap = new HashMap<>();
        for (BiddingEvaluationCriteria criteria : criterias) {
            List<BiddingEvaluationCriteria> filteredCriteria = criterias.stream().filter(c -> c.getBiddingEvaluationId().equals(criteria.getBiddingEvaluationId())).toList();
            criteriaMap.put(criteria.getBiddingEvaluationId(), filteredCriteria);
        }
        List<String> vendorCodes = biddingEvaluations.stream().map(BiddingEvaluation::getVendorCode).distinct().toList();
        List<String> criteriaIds = criterias.stream().map(BiddingEvaluationCriteria::getEvaluationCriteriaId).distinct().toList();
        List<Map<String, Object>> res = new ArrayList<>();

        for (String id : criteriaIds) {
            Map<String, Object> map = new HashMap<>();
            map.put("evaluationCriteriaId", id);

            for (String vendorCode : vendorCodes) {
                BiddingEvaluation biddingEvaluation = biddingEvaluations.stream().filter(b -> b.getVendorCode().equals(vendorCode)).findFirst().orElse(null);
                if (biddingEvaluation != null) {
                    List<BiddingEvaluationCriteria> criteriaList = criteriaMap.get(biddingEvaluation.getId());
                    if (criteriaList != null) {
                        BiddingEvaluationCriteria item = criteriaList.stream().filter(d -> d.getEvaluationCriteriaId().equals(id)).findFirst().orElse(null);
                        if (item != null) {
                            if (item.getIsPassed() != null) {
                                map.put(vendorCode, item.getIsPassed());
                            } else {
                                map.put(vendorCode, item.getScore() == null ? null : item.getScore());
                            }
                        } else {
                            map.put(vendorCode, null);
                        }
                    }
                }
            }
            res.add(map);
        }
        return res;
    }

    public BiddingEvaluationDto bindBiddingEvaluation(Long cid, BiddingEvaluationDto biddingEvaluationDto) {
        switchTenant(tenantVendor);
        cid = systemConfigService.getSourceCompanyConfig(cid, "system");

        List<BiddingEvaluationDto> biddingEvaluationDtos = new ArrayList<>();
        biddingEvaluationDtos.add(biddingEvaluationDto);
        return bindBiddingEvaluation(cid, biddingEvaluationDtos).get(0);
    }

    public List<BiddingEvaluationDto> bindBiddingEvaluation(Long cid, List<BiddingEvaluationDto> biddingEvaluationDtos) {
        List<BiddingEvaluationDto> res = biddingEvaluationDtos;

        return res;

    }

    //WorkFlowProcess
    public void syncWaiting(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, CommonState.AWAITING_APPROVAL.getCode(), req); //
    }

    public void syncReject(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, CommonState.REJECT.getCode(), req); // từ chối
    }

    public void syncApprove(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, CommonState.APPROVED.getCode(), req);
        pushApprovedBidToPriceBank(cid, req);
    }

    /**
     * HSDT được duyệt kết quả đánh giá ⇒ ngân hàng giá: giá thị trường theo đơn giá trong HSDT. Đọc HSDT ngay tại đây (cùng
     * tenant/công ty với syncStage), việc tra công ty chủ đầu tư và ghi giá do PriceBankSyncService làm. Lỗi chỉ ghi log.
     */
    private void pushApprovedBidToPriceBank(Long cid, Map<String, Object> req) {
        try {
            Long id = Long.parseLong(req.get("rootId").toString());
            BiddingEvaluation evaluation = repository.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, id).orElse(null);
            if (evaluation == null) return;
            List<PriceBankSyncService.BidLine> lines = detailRepository
                    .findByCompanyIdAndBiddingEvaluationIdAndStatus(evaluation.getCompanyId(), evaluation.getId(), Constants.ENTITY_ACTIVE)
                    .stream()
                    .map(d -> new PriceBankSyncService.BidLine(d.getBiddingPackageItemId(), d.getMaterialPrice(),
                            d.getMaterialTax(), d.getConstructionPrice(), d.getConstructionTax()))
                    .toList();
            priceBankSyncService.onBidEvaluationApproved(evaluation.getCompanyId(), evaluation.getBiddingPackageCode(),
                    evaluation.getVendorCode(), evaluation.getCode(), lines);
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(BiddingEvaluationService.class)
                    .error("Ngân hàng giá: đẩy giá HSDT {} lỗi: {}", req.get("rootId"), e.getMessage(), e);
        }
    }

    public void syncAwaitingEvaluation(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, CommonState.AWAITING_APPROVAL.getCode(), req);
    }

    public void syncStage(Long cid, String uid, String stage, Map<String, Object> req) {
        if (req.get("rootId") == null) {
            throw new BusinessException("RootId không tồn tại");
        }
        var evaluation = repository.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("rootId").toString())).orElse(null);
        if (Objects.isNull(evaluation)) {
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        if (CommonState.AWAITING_APPROVAL.getCode().equals(stage)) {
            evaluation.setBeState(BiddingEvaluationStateEnum.BD_EVA_RESULT_WAITING.getCode());
        }
        if (CommonState.APPROVED.getCode().equals(stage)) {
            evaluation.setBeState(BiddingEvaluationStateEnum.BD_EVA_RESULT_APPROVED.getCode());
        }
        evaluation.setState(stage);
        repository.save(evaluation);
//        if(stage.equals(ProcurementPlanStateEnum.APPROVED.getValue())) {
//            updateCostEstimateBP(cid, uid, ce.getId());
//            BiddingPackage biddingPackage = biddingPackageRepository.findById(ce.getBiddingPackageId()).orElseThrow(
//                    () -> new RuntimeException("Bidding Package not found with id: " + ce.getBiddingPackageId()));
//            biddingPackage.setEstimatedCost(ce.getTotalEstimatedPrice());
//            biddingPackageRepository.save(biddingPackage);
//        }
//        ce.setCeState(stage);
//        repository.save(ce);
    }

    public void checkLogError(String data, String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }

    public String delete(Long id) {
        var ce = repository.findById(id).orElseThrow(
                () -> new RuntimeException("Cost Estimating not found with id: " + id)
        );
        ce.setStatus(Constants.ENTITY_INACTIVE);
        repository.save(ce);

        var listDetail = detailRepository.findAllByBiddingEvaluationIdAndStatus(id, Constants.ENTITY_ACTIVE);
        listDetail.forEach(item -> {
            item.setStatus(Constants.ENTITY_INACTIVE);
            detailRepository.save(item);
        });

        return "Success";
    }

    public List<Map<String, Object>> summaryListItemDetail(Long cid, String packageCode) {
        cid = systemConfigService.getSourceCompanyConfig(cid, "system");

        List<BiddingEvaluation> biddingEvaluations = repository.findByCompanyIdAndBiddingPackageCodeAndStatus(cid, packageCode, Constants.ENTITY_ACTIVE);
        if (biddingEvaluations.isEmpty()) {
            throw new BusinessException("bidding_evaluation_not_found");
        }
        Map<String, BiddingEvaluation> biddingEvaluationMap = biddingEvaluations.stream().collect(Collectors.toMap(BiddingEvaluation::getVendorCode, e -> e));

        List<BiddingEvaluationItem> details = detailRepository.findByCompanyIdAndBiddingEvaluationIdInAndStatus(cid,
                biddingEvaluations.stream().map(BiddingEvaluation::getId).collect(Collectors.toList()), Constants.ENTITY_ACTIVE);

        List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCodeAndStatus(cid, packageCode, Constants.ENTITY_ACTIVE);


        List<BiddingPackageItemDto> biddingPackageItemDtos = biddingPackageItems.stream().map(b -> {
            BiddingPackageItemDto dto = MapperUtils.map(b, BiddingPackageItemDto.class);
            dto.setBiddingPackageCode(packageCode);
            return dto;
        }).toList();

        Map<Long, List<BiddingEvaluationItem>> detailMap = details.stream().collect(Collectors.groupingBy(BiddingEvaluationItem::getBiddingEvaluationId));
        List<String> biddingPackageItemIds = details.stream().map(BiddingEvaluationItem::getBiddingPackageItemId).distinct().toList();
        List<String> vendorCodes = biddingEvaluations.stream().map(BiddingEvaluation::getVendorCode).distinct().toList();

        List<Map<String, Object>> pivotPrice = new ArrayList<>();
        for (String itemId : biddingPackageItemIds) {
            Map<String, Object> map = new HashMap<>();
            BiddingPackageItemDto biddingPackageItemDto = biddingPackageItemDtos.stream().filter(b -> b.getId().equals(itemId)).findFirst().orElse(null);
            if (biddingPackageItemDto == null) {
                continue;
            }
            map.put("itemCode", biddingPackageItemDto.getMaterialCode());
            map.put("itemName", biddingPackageItemDto.getMaterialName());
            map.put("refItemId", biddingPackageItemDto.getId());
            map.put("quantity", biddingPackageItemDto.getQuantity());

            List<Map<String, Object>> vendorItems = new ArrayList<>();
            for (String vendorCode : vendorCodes) {
                Map<String, Object> itemDetail = new HashMap<>();
                itemDetail.put("vendorCode", vendorCode);
                BiddingEvaluation biddingEvaluation = biddingEvaluationMap.get(vendorCode);
                if (biddingEvaluation != null) {
                    List<BiddingEvaluationItem> detail = detailMap.get(biddingEvaluation.getId());
                    if (detail != null) {
                        BiddingEvaluationItem item = detail.stream().filter(d -> d.getBiddingPackageItemId().equals(itemId)).findFirst().orElse(null);
                        if (item != null) {
                            map.put("materialPrice", item.getMaterialPrice());
                            map.put("materialTax", item.getMaterialTax());
                            map.put("constructionPrice", item.getConstructionPrice());
                            map.put("constructionTax", item.getConstructionTax());
                            map.put("branch", item.getBranch());
                            map.put("model", item.getBranch());
                            map.put("origin", item.getOrigin());

                            itemDetail.put("materialPrice", item.getMaterialPrice());
                            itemDetail.put("materialTax", item.getMaterialTax());
                            itemDetail.put("constructionPrice", item.getConstructionPrice());
                            itemDetail.put("constructionTax", item.getConstructionTax());
                            itemDetail.put("branch", item.getBranch());
                            itemDetail.put("model", item.getBranch());
                            itemDetail.put("origin", item.getOrigin());
                        }
                    }
                }
                vendorItems.add(itemDetail);
            }
            map.put("vendorItems", vendorItems);
            pivotPrice.add(map);
        }
        return pivotPrice;
    }

    public Page<Map<String, Object>> packageDetails(Long companyId, String uid, List<String> biddingTypes,
                                                    List<Long> shoppingSectorIds, Pageable pageable) {
        PermissionResultDto perm = permissionService.checkPermission(companyId, uid, BiddingDocument.class.getSimpleName());
        // Lĩnh vực mua sắm: chỉ giữ gói có ít nhất 1 dòng hàng thuộc lĩnh vực đã chọn
        com.xdp.utils.ShoppingSectorFilter sector = com.xdp.utils.ShoppingSectorFilter.of(shoppingSectorIds);
        Set<String> sectorPackageCodes = sector.active()
                ? new HashSet<>(biddingPackageItemRepository.findDistinctPackageCodesBySectorIds(companyId, sector.ids()))
                : null;
        if (sectorPackageCodes != null && sectorPackageCodes.isEmpty()) {
            return Page.empty(pageable);
        }
        Map<String, BiddingPackage> biddingPackagesMap = biddingPackageRepository.findAllByCompanyIdAndStatus(companyId, Constants.ENTITY_ACTIVE)
                .stream()
                .filter(p -> biddingTypes == null || biddingTypes.isEmpty() || biddingTypes.contains(p.getBiddingType()))
                .filter(p -> sectorPackageCodes == null || sectorPackageCodes.contains(p.getCode()))
                .collect(Collectors.toMap(
                        BiddingPackage::getId,
                        doc -> MapperUtils.map(doc, BiddingPackage.class)
                ));
        Map<String, List<BiddingEvaluation>> biddingEvaluations = repository.findByCompanyIdAndStatus(companyId, Constants.ENTITY_ACTIVE)
                .stream()
                .collect(Collectors.groupingBy(BiddingEvaluation::getBiddingPackageCode));
//        Map<String, List<BiddingPackageVendor>> venListMap = biddingPackageVendorRepository.findByCompanyId(companyId)
//                .stream()
//                .collect(Collectors.groupingBy(BiddingPackageVendor::getBiddingPackageCode));
        Map<String, BiddingPackage> finalBiddingPackagesMap = biddingPackagesMap;
        List<String> allowedBiddingIds = new ArrayList<>(biddingPackagesMap.keySet());
        return biddingDocumentV2Service.getAllByCompanyIdAndBiddingIds(companyId, perm.getBiddingPackages(), perm.getAllowItems(), perm.getFull(), perm.getFollow(), allowedBiddingIds, pageable)
                .map(bidDocumentDto -> {
                    Map<String, Object> map = new HashMap<>();
                    BiddingPackage biddingPackage = finalBiddingPackagesMap.get(bidDocumentDto.getBiddingId());
                    if (biddingPackage != null) {
                        map.put("name", biddingPackage.getName());
                        map.put("state", biddingPackage.getState());
                    }
                    map.put("id", bidDocumentDto.getBiddingId());
                    map.put("code", bidDocumentDto.getBiddingCode());
                    map.put("biddingMethod", bidDocumentDto.getBiddingMethod());
                    map.put("bidClosingTime", bidDocumentDto.getBidClosingTime());
                    map.put("bidOpeningTime", bidDocumentDto.getBidOpeningTime());
                    List<BiddingEvaluation> vendors = biddingEvaluations.get(bidDocumentDto.getBiddingCode());
                    if (vendors == null) {
                        vendors = new ArrayList<>();
                    }

//                    List<BiddingPackageVendor> vendorList = venListMap.get(bidDocumentDto.getBiddingCode());
//                    if (vendorList == null) {
//                        vendorList = new ArrayList<>();
//                    }
//
//                    List<BiddingEvaluation> finalVendors = vendors;
//                    List<BiddingEvaluation> resultVendors = vendorList
//                            .stream()
//                            .map(vendor -> {
//                                BiddingEvaluation evaluation = finalVendors
//                                        .stream()
//                                        .filter(biddingEvaluation -> biddingEvaluation.getBiddingPackageCode() != null
//                                                && biddingEvaluation.getBiddingPackageCode().equals(vendor.getBiddingPackageCode()))
//                                        .findFirst().orElse(null);
//                                if (evaluation == null) {
//                                    evaluation = BiddingEvaluation.builder()
//                                            .beState(BiddingEvaluationStateEnum.BD_NOT_RECEIVED.getCode())
//                                            .biddingPackageCode(vendor.getBiddingPackageCode())
//                                            .name(vendor.getFormalName())
//                                            .vendorCode(vendor.getCode())
//                                            .build();
//                                }
//                                return evaluation;
//                            })
//                            .toList();

                    map.put("evaluationDetails", vendors);
                    return map;
                });
    }

    public BiddingEvaluationDto getDetailByEvaluationType(Long companyId, String actorId, Long id, List<EvaluationCriteriaType> evaluationTypes) {
        switchTenant(tenantVendor);
        Long cid = systemConfigService.getSourceCompanyConfig(companyId, "system");

        BiddingEvaluation biddingEvaluation = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));
        List<BiddingEvaluationItem> details = detailRepository.findByCompanyIdAndBiddingEvaluationIdAndStatus(cid, id, Constants.ENTITY_ACTIVE);
        List<BiddingEvaluationCriteria> criterias = criteriaRepository.findByCompanyIdAndBiddingEvaluationIdAndStatus(cid, id, Constants.ENTITY_ACTIVE);

        BiddingEvaluationDto res = MapperUtils.map(biddingEvaluation, BiddingEvaluationDto.class);
        res.setItems(MapperUtils.map(details, BiddingEvaluationItemDto.class));
        fillShoppingSector(cid, biddingEvaluation.getBiddingPackageCode(), res.getItems());
        List<BiddingEvaluationCriteria> technicalCriterias = new ArrayList<>();
        List<BiddingEvaluationCriteria> financicalCriterias = new ArrayList<>();
        criterias.forEach(biddingEvaluationCriteria -> {
            if (biddingEvaluationCriteria.getEvaluationCriteriaType().equals(EvaluationCriteriaType.TECHNICAL)) {
                technicalCriterias.add(biddingEvaluationCriteria);
            }
            if (biddingEvaluationCriteria.getEvaluationCriteriaType().equals(EvaluationCriteriaType.FINANCIAL)) {
                financicalCriterias.add(biddingEvaluationCriteria);
            }
        });
        if (evaluationTypes.contains(EvaluationCriteriaType.FINANCIAL)) {
            res.setFinancicalCriterias(MapperUtils.map(financicalCriterias, BiddingEvaluationCriteriaDto.class));
        } else {
            res.setFinancicalCriterias(new ArrayList<>());
        }
        if (evaluationTypes.contains(EvaluationCriteriaType.TECHNICAL)) {
            res.setTechnicalCriterias(MapperUtils.map(technicalCriterias, BiddingEvaluationCriteriaDto.class));
        } else {
            res.setTechnicalCriterias(new ArrayList<>());
        }
        res.buildConfigWorkflow();
        return bindBiddingEvaluation(cid, res);
    }

    /** Lĩnh vực mua sắm cho dòng HSDT: lấy giá trị đã lưu trên dòng gói thầu tương ứng (biddingPackageItemId). */
    private void fillShoppingSector(Long cid, String packageCode, List<BiddingEvaluationItemDto> items) {
        if (packageCode == null || items == null || items.isEmpty()) return;
        Map<String, Long> sectorByPackageItemId = biddingPackageItemRepository
                .findByCompanyIdAndBiddingPackageCodeAndStatus(cid, packageCode, Constants.ENTITY_ACTIVE).stream()
                .filter(b -> b.getId() != null && b.getShoppingSectorId() != null)
                .collect(Collectors.toMap(BiddingPackageItem::getId, BiddingPackageItem::getShoppingSectorId, (a, b) -> a));
        items.forEach(i -> {
            if (i.getBiddingPackageItemId() != null) {
                i.setShoppingSectorId(sectorByPackageItemId.get(i.getBiddingPackageItemId()));
            }
        });
    }

    public BiddingPackage changeStatePackage(Long companyId, String code, String state) {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCodeAndCompanyId(code, companyId).orElse(null);
        if (ObjectUtils.isEmpty(biddingPackage)) {
            throw new BusinessException(ValidationCode.not_found);
        }
        BidDocumentDto bidDocumentDto = biddingDocumentV2Service.getOneBiddingDocumentByBiddingCode(companyId, null, code);
        // check validate with 1  túi hồ sơ
//        if (bidDocumentDto.getBiddingType().equals("1 túi hồ sơ")) {
//
//        }
//        // check validate with 2  túi hồ sơ
//        if (bidDocumentDto.getBiddingType().equals("2 túi hồ sơ")) {
//            repository.findByCompanyIdAndBiddingPackageCodeAndStatus(companyId, code, Constants.ACTIVE_STATUS)
//                    .forEach(biddingEvaluation -> {
//                        if (!biddingEvaluation.getState().equals("Duyet")) {
//                            throw new BusinessException("Error");
//                        }
//                    });
//        }
        biddingPackage.setState(state);
        return biddingPackageRepository.save(biddingPackage);
    }
}
