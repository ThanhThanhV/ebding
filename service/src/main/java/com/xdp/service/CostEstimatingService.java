package com.xdp.service;

import com.xdp.command.BiddingPackageCreateUpdateCommand;
import com.xdp.dto.*;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.MapUtils;
import com.xdp.utils.NumToViet;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.ProcurementPlanStateEnum;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class CostEstimatingService extends BaseService<CostEstimating, Long, CostEstimatingRepository>  {
    private final CostEstimatingDetailRepository detailRepository;
    private final BiddingPackageService biddingPackageService;
    private final WorkflowService workflowService;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;
    private final BiddingPackageItemService biddingPackageItemService;
    private final BiddingPackageRepository biddingPackageRepository;
    private final BiddingPackageItemRepository biddingPackageItemRepository;

    public CostEstimatingService(CostEstimatingRepository CostEstimatingRepository,
                                 CostEstimatingDetailRepository detailRepository,
                                 BiddingPackageService biddingPackageService, WorkflowService workflowService,
                                 DataProcessAutoCallRepo dataProcessAutoCallRepo,
                                 BiddingPackageItemService biddingPackageItemService, BiddingPackageRepository biddingPackageRepository,
                                 BiddingPackageItemRepository biddingPackageItemRepository) {
        super(CostEstimatingRepository);
        this.detailRepository = detailRepository;
        this.biddingPackageService = biddingPackageService;
        this.workflowService = workflowService;
        this.dataProcessAutoCallRepo = dataProcessAutoCallRepo;
        this.biddingPackageItemService = biddingPackageItemService;
        this.biddingPackageRepository = biddingPackageRepository;
        this.biddingPackageItemRepository = biddingPackageItemRepository;
    }

    private void valid(Long cid, String uid, CostEstimatingDto dto, Integer type) {
        //valid something here if it needs
        CostEstimating existing = repository.findByCompanyIdAndCode(cid, dto.getCode());
        if(type == 1 && existing != null) {
            throw new BusinessException("cost_estimating_code_exist");
        } else if (type == 2 && (existing != null && existing.getId() != null && !existing.getId().equals(dto.getId()))) {
            throw new BusinessException("cost_estimating_code_exist");
        } else if(type == 3 && existing != null && existing.getBiddingPackageId() != null
                && !existing.getBiddingPackageId().equals(dto.getBiddingPackageId()) && existing.getStatus() == Constants.ENTITY_ACTIVE) {
            throw new BusinessException("ref_bidding_package_exist");
        }
    }

    @Transactional
    public CostEstimatingDto create(Long companyId, String actorId, CostEstimatingDto command){
        valid(companyId, actorId, command, 1);
        CostEstimating costEstimating = CostEstimating.of(companyId, actorId, command);
        costEstimating = repository.save(costEstimating);

        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                CostEstimating.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(costEstimating).getMap());
        workflowService.startRequest(RequestContext.of(companyId, actorId), costEstimating.getId(), entityName, entityName, costEstimating.getCode(), variables);

        Long id = costEstimating.getId();
        List<CostEstimatingDetail> details = new ArrayList<>();
        if(id != null) {
            details = command.getDetails().stream().map(d -> {
                CostEstimatingDetail detail = CostEstimatingDetail.of(companyId, actorId, id, d);
                return detail;
            }).collect(Collectors.toList());
            details = detailRepository.saveAll(details);
        }
        CostEstimatingDto res = MapperUtils.map(costEstimating, CostEstimatingDto.class);
        res.setDetails(MapperUtils.map(details, CostEstimatingDetailDto.class));


        return bindCostEstimating(companyId, res);
    }

    public CostEstimatingDto createFromBp(Long companyId, String actorId, CostEstimatingDto command) {
        valid(companyId, actorId, command, 1);
        CostEstimating costEstimating = CostEstimating.of(companyId, actorId, command);
        costEstimating = repository.save(costEstimating);
        Long id = costEstimating.getId();

        Optional<BiddingPackage> biddingPackage = biddingPackageRepository.findById(command.getBiddingPackageId());
        if(biddingPackage.isEmpty()) {
            throw new BusinessException("bidding_package_not_found");
        }
        List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.
                findByCompanyIdAndBiddingPackageCodeAndStatus(companyId, biddingPackage.get().getCode(), Constants.ENTITY_ACTIVE);
        if(biddingPackageItems.isEmpty()) {
            throw new BusinessException("bidding_package_item_not_found");
        }

        BigDecimal totalEstimatePrice = BigDecimal.ZERO;

        List<CostEstimatingDetail> details = new ArrayList<>();
        if(id != null) {
            for(BiddingPackageItem bpi : biddingPackageItems) {
                CostEstimatingDetail detail = new CostEstimatingDetail();
                detail.setCompanyId(companyId);
                detail.setCreateBy(actorId);
                detail.setCreateDate(Instant.now());
                detail.setCostEstimatingId(id);
                detail.setPrItemId(bpi.getId());
                detail.setCurrencyCode(biddingPackage.get().getCurrencyCode());
                detail.setSpecification(bpi.getSpecifications());
                detail.setQuantity(bpi.getQuantity() != null ? bpi.getQuantity().doubleValue() : 0D);
                detail.setEstimatedPrice(bpi.getPricePerUnit() != null ? bpi.getPricePerUnit() : BigDecimal.ZERO);
                detail.setTax(bpi.getTaxAmount() != null ? bpi.getTaxAmount().doubleValue() : 0D);
                totalEstimatePrice = totalEstimatePrice.add(bpi.getNetPrice() == null ? BigDecimal.ZERO : bpi.getNetPrice());
                details.add(detail);
            }
            details = detailRepository.saveAll(details);
        }
        costEstimating.setTotalEstimatedPrice(totalEstimatePrice);
        costEstimating = repository.save(costEstimating);
        biddingPackage.get().setEstimatedCost(totalEstimatePrice);
        biddingPackage.get().setEstimatedCostInWord(NumToViet.num2String(totalEstimatePrice.longValue()));
        biddingPackageRepository.save(biddingPackage.get());
        updateCostEstimateBP(companyId, actorId, id);
        CostEstimatingDto res = MapperUtils.map(costEstimating, CostEstimatingDto.class);
        res.setDetails(MapperUtils.map(details, CostEstimatingDetailDto.class));
        return bindCostEstimating(companyId, res);
    }

    public CostEstimatingDto updateFromBp(Long companyId, String actorId, String bpId, CostEstimatingDto command) {
        valid(companyId, actorId, command, 3);
        CostEstimating currEstimating = repository.findByCompanyIdAndBiddingPackageIdAndStatus(companyId, bpId, Constants.ENTITY_ACTIVE);
        if(currEstimating.getId() == null) {
            throw new BusinessException("cost_estimating_not_found");
        }
        BeanUtils.copyProperties(command, currEstimating, "companyId", "createBy", "createDate", "modifiedDate", "version", "id");
        currEstimating.setUpdateBy(actorId);
        currEstimating.setModifiedDate(Instant.now());
        currEstimating = repository.save(currEstimating);

        Optional<BiddingPackage> biddingPackage = biddingPackageRepository.findById(command.getBiddingPackageId());
        if(biddingPackage.isEmpty()) {
            throw new BusinessException("bidding_package_not_found");
        }
        List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.
                findByCompanyIdAndBiddingPackageCodeAndStatus(companyId, biddingPackage.get().getCode(), Constants.ENTITY_ACTIVE);
        if(biddingPackageItems.isEmpty()) {
            throw new BusinessException("bidding_package_item_not_found");
        }
        Long id = currEstimating.getId();

        List<CostEstimatingDetail> currDetails = detailRepository.findAllByCostEstimatingId(id);
        List<CostEstimatingDetail> newDetails = new ArrayList<>();
        BigDecimal totalEstimatePrice = BigDecimal.ZERO;

        if(!currDetails.isEmpty()) {
            detailRepository.deleteAll(currDetails);
            for(BiddingPackageItem bpi : biddingPackageItems) {
                CostEstimatingDetail detail = new CostEstimatingDetail();
                detail.setCompanyId(companyId);
                detail.setCreateBy(actorId);
                detail.setCreateDate(Instant.now());
                detail.setCostEstimatingId(id);
                detail.setPrItemId(bpi.getId());
                detail.setCurrencyCode(biddingPackage.get().getCurrencyCode());
                detail.setSpecification(bpi.getSpecifications());
                detail.setQuantity(bpi.getQuantity() != null ? bpi.getQuantity().doubleValue() : 0D);
                detail.setEstimatedPrice(bpi.getPricePerUnit() != null ? bpi.getPricePerUnit() : BigDecimal.ZERO);
                detail.setTax(bpi.getTaxAmount() != null ? bpi.getTaxAmount().doubleValue() : 0D);
                totalEstimatePrice = totalEstimatePrice.add(bpi.getNetPrice());
                newDetails.add(detail);
            }
            newDetails = detailRepository.saveAll(newDetails);
        }
        currEstimating.setTotalEstimatedPrice(totalEstimatePrice);
        currEstimating = repository.save(currEstimating);
        biddingPackage.get().setEstimatedCost(totalEstimatePrice);
        biddingPackage.get().setEstimatedCostInWord(NumToViet.num2String(totalEstimatePrice.longValue()));
        biddingPackageRepository.save(biddingPackage.get());
        updateCostEstimateBP(companyId, actorId, id);
        CostEstimatingDto res = MapperUtils.map(currEstimating, CostEstimatingDto.class);
        res.setDetails(MapperUtils.map(newDetails, CostEstimatingDetailDto.class));
        return bindCostEstimating(companyId, res);
    }

    @Transactional
    public CostEstimatingDto update(Long companyId, String actorId, Long id, CostEstimatingDto command) {
        valid(companyId, actorId, command, 2);
        CostEstimating currEstimating = repository.findByCompanyIdAndIdAndStatus(companyId, id, Constants.ENTITY_ACTIVE);
        if(currEstimating.getId() == null) {
            throw new BusinessException("cost_estimating_not_found");
        }
        BeanUtils.copyProperties(command, currEstimating, "companyId", "createBy", "createDate", "modifiedDate", "version", "id");
        currEstimating.setUpdateBy(actorId);
        currEstimating.setModifiedDate(Instant.now());
        currEstimating = repository.save(currEstimating);
        List<CostEstimatingDetail> details = new ArrayList<>();
        List<Long> detailIds = command.getDetails().stream().map(CostEstimatingDetailDto::getId).collect(Collectors.toList());
        if(!detailIds.isEmpty()) {
            List<CostEstimatingDetail> currDetails = detailRepository.findByCompanyIdAndIdInAndStatus(companyId, detailIds, Constants.ENTITY_ACTIVE);
            if(currDetails.isEmpty()) {
                throw new BusinessException("cost_estimating_detail_not_found");
            }
            details = command.getDetails().stream().map(d -> {
                CostEstimatingDetail detail = currDetails.stream().filter(cd -> cd.getId().equals(d.getId())).findFirst().get();
                BeanUtils.copyProperties(d, detail, "companyId", "createBy", "createDate", "modifiedDate", "version", "id");
                detail.setUpdateBy(actorId);
                detail.setModifiedDate(Instant.now());
                return detail;
            }).collect(Collectors.toList());
            details = detailRepository.saveAll(details);
        }
        CostEstimatingDto res = MapperUtils.map(currEstimating, CostEstimatingDto.class);
        res.setDetails(MapperUtils.map(details, CostEstimatingDetailDto.class));
        return bindCostEstimating(companyId, res);

    }


    public CostEstimatingDto detail(Long companyId, String actorId, Long id) {
        try {
            CostEstimating costEstimating = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));
            List<CostEstimatingDetail> details = detailRepository.findByCompanyIdAndCostEstimatingIdAndStatus(companyId, id, Constants.ENTITY_ACTIVE);
            CostEstimatingDto res = MapperUtils.map(costEstimating, CostEstimatingDto.class);
            res.setDetails(MapperUtils.map(details, CostEstimatingDetailDto.class));
            CostEstimatingDto costEstimatingDto = bindCostEstimating(companyId, res);
            costEstimatingDto.buildConfigWorkflow();
            return costEstimatingDto;
        } catch (Exception ex) {
            throw new BusinessException(ex);
        }
    }

    public List<CostEstimatingDto> list(Long companyId, String actorId) {
        List<CostEstimating> costEstimatings = repository.findByCompanyIdAndStatus(companyId, Constants.ENTITY_ACTIVE);
        List<Long> ids = costEstimatings.stream().map(CostEstimating::getId).collect(Collectors.toList());
        List<CostEstimatingDetail> details = detailRepository.findByCompanyIdAndCostEstimatingIdInAndStatus(companyId, ids, Constants.ENTITY_ACTIVE);
        Map<Long, List<CostEstimatingDetail>> detailMap = details.stream().collect(Collectors.groupingBy(CostEstimatingDetail::getCostEstimatingId));
        List<CostEstimatingDto> res = costEstimatings.stream().map(e -> {
            CostEstimatingDto dto = MapperUtils.map(e, CostEstimatingDto.class);
            List<CostEstimatingDetail> detailList = detailMap.get(e.getId());
            if(detailList != null) {
                dto.setDetails(MapperUtils.map(detailList, CostEstimatingDetailDto.class));
            }
            return dto;
        }).collect(Collectors.toList());
        return bindCostEstimating(companyId, res);
    }

    public Page<CostEstimatingDto> filter(Long cid, String uid, Map<String, Object> payload, Pageable pageable) throws ParseException {
        String search = (String) payload.get("search") == null ? null : (String) payload.get("search");
        Integer status = (Integer) payload.get("status");
        List<String> state = ((List<String>) payload.get("ceState")) == null ? null : (List<String>) payload.get("ceState");
        List<Long> orgId = (List<Long>) payload.get("orgEstimateUserId");
        List<String> biddingPackageId = (List<String>) payload.get("biddingPackageId") == null ? null : (List<String>) payload.get("biddingPackageId");
        ZoneId zoneId = ZoneId.of("Asia/Ho_Chi_Minh");
        Instant fromDate = payload.get("fromDate") == null ? null : LocalDate.parse((String) payload.get("fromDate")).atStartOfDay(zoneId).toInstant();
        Instant toDate = payload.get("toDate") == null ? null : LocalDate.parse((String) payload.get("toDate")).atStartOfDay(zoneId).toInstant();

        if(orgId == null || orgId.isEmpty()) {
            orgId = new ArrayList<>();
            orgId.add(-1L);
        }

        Page<CostEstimating> costEstimatingPage = repository.search(cid, search, status,
                state == null || state.isEmpty() ? null : state,
                orgId,
                biddingPackageId == null || biddingPackageId.isEmpty() ? null : biddingPackageId,
                fromDate,
                toDate,
                pageable);
        List<CostEstimating> costEstimatingList = costEstimatingPage.getContent();
        List<Long> ids = costEstimatingList.stream().map(CostEstimating::getId).collect(Collectors.toList());
        List<CostEstimatingDetail> details = detailRepository.findByCompanyIdAndCostEstimatingIdInAndStatus(cid, ids, Constants.ENTITY_ACTIVE);
        Map<Long, List<CostEstimatingDetail>> detailMap = details.stream().collect(Collectors.groupingBy(CostEstimatingDetail::getCostEstimatingId));
        List<CostEstimatingDto> res = costEstimatingList.stream().map(e -> {
            CostEstimatingDto dto = MapperUtils.map(e, CostEstimatingDto.class);
            dto.setDetails(MapperUtils.map(detailMap.get(e.getId()), CostEstimatingDetailDto.class));
            return dto;
        }).collect(Collectors.toList());
        return new PageImpl<>(bindCostEstimating(cid, res), pageable, costEstimatingPage.getTotalElements());
    }

    public CostEstimatingDto bindCostEstimating(Long cid, CostEstimatingDto costEstimatingDto) {
        List<CostEstimatingDto> costEstimatingDtos = new ArrayList<>();
        costEstimatingDtos.add(costEstimatingDto);
        return bindCostEstimating(cid, costEstimatingDtos).get(0);
    }

    public List<CostEstimatingDto> bindCostEstimating(Long cid, List<CostEstimatingDto> costEstimatingDtos) {
        List<CostEstimatingDto> res = costEstimatingDtos;
        List<String> biddingPackageIds = costEstimatingDtos.stream().map(CostEstimatingDto::getBiddingPackageId).collect(Collectors.toList());
        Set<String> prItemIds = new HashSet<>();
        Map<String, BiddingPackageDto> biddingPackageDtoMap = new HashMap<>();
        Map<String, CostEstimatingDetailDto> costEstimatingDetailDtoMap = new HashMap<>();
        Map<String, BiddingPackageItemDto> biddingPackageItemDtoMap = new HashMap<>();

        costEstimatingDtos.forEach(c -> {
            if(c.getDetails() != null) {
                prItemIds.addAll(c.getDetails().stream().map(CostEstimatingDetailDto::getPrItemId).collect(Collectors.toList()));
            }
        });

        if(!prItemIds.isEmpty()) {
            List<BiddingPackageItemDto> biddingPackageItemDtos = biddingPackageItemService.findByIds(cid, prItemIds);
            biddingPackageItemDtoMap = biddingPackageItemDtos.stream().collect(Collectors.toMap(BiddingPackageItemDto::getId, b -> b));
        }


        if(!biddingPackageIds.isEmpty()) {
            List<BiddingPackageDto> biddingPackageDtos = biddingPackageService.getBiddingPackageByIds(cid, biddingPackageIds);
            biddingPackageDtoMap = biddingPackageDtos.stream().collect(Collectors.toMap(BiddingPackageDto::getId, b -> b));
        }

        if(!biddingPackageDtoMap.isEmpty()) {
            for(CostEstimatingDto c : res) {
                BiddingPackageDto biddingPackageDto = biddingPackageDtoMap.get(c.getBiddingPackageId());
                if(biddingPackageDto != null) {
                    c.setBiddingPackageCode(biddingPackageDto.getCode());
                    c.setBiddingPackageName(biddingPackageDto.getName());
                }
                if(c.getDetails() != null) {
                    for(CostEstimatingDetailDto d : c.getDetails()) {
                        BiddingPackageItemDto biddingPackageItemDto = biddingPackageItemDtoMap.get(d.getPrItemId());
                        if(biddingPackageItemDto != null) {
                            d.setPrItem(biddingPackageItemDto);
                        }
                    }
                }
            }
        }

        return res;

    }

    public CostEstimatingDto updateCostEstimateBP (Long cid, String uid, Long id) {
        CostEstimatingDto dto = detail(cid, uid, id);
        if(dto == null){
            throw new BusinessException("Không tìm thấy dự toán");
        }
        BiddingPackageDto biddingPackageDto = biddingPackageService.findOne(cid, dto.getBiddingPackageCode());
        if(biddingPackageDto == null){
            throw new BusinessException("Không tìm thấy gói thầu");
        }
        biddingPackageDto.setEstimatedCost(dto.getTotalEstimatedPrice());
        List<String> biddingPackageItemIds = dto.getDetails().stream().map(CostEstimatingDetailDto::getPrItemId).collect(Collectors.toList());

        Set<String> setIds = new HashSet<>(biddingPackageItemIds);
        List<BiddingPackageItemDto> biddingPackageItemDtos = biddingPackageItemService.findByIds(cid, setIds);
        if(biddingPackageItemDtos.isEmpty()){
            throw new BusinessException("Không tìm thấy thông tin mục thầu");
        }
        List<BiddingPackageCreateUpdateCommand.BiddingPackageItemCreateCommand> itemCreateCommands = new ArrayList<>();
        for(BiddingPackageItemDto itemDto : biddingPackageItemDtos){
            if(itemDto != null){
                CostEstimatingDetailDto ceDetailDto = dto.getDetails().stream().filter(d -> d.getPrItemId().equals(itemDto.getId())).findFirst().orElse(null);
                if(ceDetailDto != null) {
                    BigDecimal amount = ceDetailDto.getEstimatedPrice().multiply(itemDto.getQuantity());
                    BigDecimal taxAmount = amount.multiply(BigDecimal.valueOf(ceDetailDto.getTax() == null ? 0 : ceDetailDto.getTax())).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                    itemDto.setCurrencyCode(ceDetailDto.getCurrencyCode());
                    itemDto.setNetPrice(amount);
                    itemDto.setTaxAmount(BigDecimal.valueOf(ceDetailDto.getTax()));
                    itemDto.setValuationPrice(ceDetailDto.getEstimatedPrice());
                    itemDto.setTotalAmount(amount.add(taxAmount));
                }
            }
        }

        biddingPackageItemService.updateFromCE(cid, uid, biddingPackageItemDtos);
//        biddingPackageService.changeState(cid, uid, biddingPackageDto.getCode(), BiddingPackageEnum.COST_ESTIMATED.getValue(), null);

        return dto;
    }

    public void syncWaiting( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementPlanStateEnum.PENDING.getValue() , req); // 2 chờ phê duyệt
    }

    public void syncReject( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementPlanStateEnum.REJECT.getValue(), req); // từ chối
    }

    public void syncApprove( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementPlanStateEnum.APPROVED.getValue() , req); // 3 phê duyệt
    }

    public void syncStage(Long cid , String uid , String stage , Map<String , Object> req) {
        if(req.get("processInstanceId") == null){
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        var ce = repository.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new CostEstimating());
        if(ce.isNew()){
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        if(stage.equals(ProcurementPlanStateEnum.APPROVED.getValue())) {
            updateCostEstimateBP(cid, uid, ce.getId());
            BiddingPackage biddingPackage = biddingPackageRepository.findById(ce.getBiddingPackageId()).orElseThrow(
                    () -> new RuntimeException("Bidding Package not found with id: " + ce.getBiddingPackageId()));
            biddingPackage.setEstimatedCost(ce.getTotalEstimatedPrice());
            biddingPackageRepository.save(biddingPackage);
        }
        ce.setCeState(stage);
        repository.save(ce);
    }

    public void checkLogError(String data , String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }

    public String delete(Long id ) {
        var ce = repository.findById(id).orElseThrow(
                () -> new RuntimeException("Cost Estimating not found with id: " + id)
        );
        ce.setStatus(Constants.ENTITY_INACTIVE);
        repository.save(ce);

        var listDetail = detailRepository.findAllByCostEstimatingId(id);
        listDetail.forEach(item -> {
            item.setStatus(Constants.ENTITY_INACTIVE);
            detailRepository.save(item);
        });

        return "Success";
    }

}
