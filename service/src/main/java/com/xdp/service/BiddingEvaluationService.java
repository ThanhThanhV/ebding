package com.xdp.service;

import com.xdp.command.BiddingPackageCreateUpdateCommand;
import com.xdp.config.share.ConfigApi;
import com.xdp.dto.*;
import com.xdp.ebiddinglib.utils.enums.BiddingEvaluationStateEnum;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.NumToViet;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.BiddingPackageEnum;
import com.xdp.utils.enums.ProcurementPlanStateEnum;
import com.xdp.workflow.sdk.service.WorkflowService;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BiddingEvaluationService extends BaseService<BiddingEvaluation, Long, BiddingEvaluationRepository>  {
    private final BiddingEvaluationItemRepository detailRepository;
    private final BiddingEvaluationCriteriaRepository criteriaRepository;

    private final BiddingPackageService biddingPackageService;
    private final WorkflowService workflowService;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;
    private final BiddingPackageItemService biddingPackageItemService;
    private final BiddingPackageRepository biddingPackageRepository;
    private final BiddingPackageItemRepository biddingPackageItemRepository;
    private final ConfigApi configApi;

    public BiddingEvaluationService(BiddingEvaluationRepository BiddingEvaluationRepository,
                                    BiddingEvaluationItemRepository detailRepository,
                                    BiddingEvaluationCriteriaRepository criteriaRepository,
                                    BiddingPackageService biddingPackageService, WorkflowService workflowService,
                                    DataProcessAutoCallRepo dataProcessAutoCallRepo,
                                    BiddingPackageItemService biddingPackageItemService, BiddingPackageRepository biddingPackageRepository,
                                    BiddingPackageItemRepository biddingPackageItemRepository,
                                    ConfigApi configApi) {
        super(BiddingEvaluationRepository);
        this.detailRepository = detailRepository;
        this.criteriaRepository = criteriaRepository;
        this.biddingPackageService = biddingPackageService;
        this.workflowService = workflowService;
        this.dataProcessAutoCallRepo = dataProcessAutoCallRepo;
        this.biddingPackageItemService = biddingPackageItemService;
        this.biddingPackageRepository = biddingPackageRepository;
        this.biddingPackageItemRepository = biddingPackageItemRepository;
        this.configApi = configApi;
    }

    private void valid(Long cid, String uid, BiddingEvaluationDto dto, Integer type) {
        //valid something here if it needs
        if(dto.getCode() == null ){
            throw new BusinessException("code_is_required");
        } else {
            Optional<BiddingEvaluation> existed = repository.findByCompanyIdAndCodeAndStatus(cid, dto.getCode(), Constants.ENTITY_ACTIVE);
            if(existed.isPresent() && type == 1) {
                throw new BusinessException("bidding_evaluation_code_has_existed");
            }
        }
        if(dto.getVendorCode() == null) {
            throw new BusinessException("vendor_code_is_required");
        } else if(dto.getBiddingPackageCode() == null) {
            throw new BusinessException("bidding_package_code_is_required");
        } else {
          Optional<BiddingEvaluation> existed = repository.findByCompanyIdAndBiddingPackageCodeAndVendorCodeAndStatus(cid,
                  dto.getBiddingPackageCode(), dto.getVendorCode(), Constants.ENTITY_ACTIVE);
          if(existed.isPresent() && type == 1) {
              throw new BusinessException("bidding_evaluation_has_existed");
          }
        }
        if(dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new BusinessException("bidding_evaluation_item_required");
        }
        if(dto.getCriteriaOne() == null)
        {
            throw new BusinessException("bidding_evaluation_criteria_one_required");
        }
        if(dto.getCriteriaTwo() == null)
        {
            throw new BusinessException("bidding_evaluation_criteria_two_required");
        }
        if(dto.getCriteriaPayment() == null)
        {
            throw new BusinessException("bidding_evaluation_criteria_payment_required");
        }
        if(type == 2) {
            if(dto.getId() == null) {
                throw new BusinessException("bidding_evaluation_id_required");
            }
        }

    }

    @Transactional
    public BiddingEvaluationDto create(Long companyId, String actorId, BiddingEvaluationDto command){
        String code = configApi.genReserveCode(companyId, actorId, "ebidding-service.bidding-evaluation", null);
        if(code != null ){
            command.setCode(code);
        }
        valid(companyId, actorId, command, 1);
        BiddingEvaluation biddingEvaluation = BiddingEvaluation.of(companyId, actorId, command);
        biddingEvaluation.setState(BiddingEvaluationStateEnum.NOT_EVALUATED.getValue());
        biddingEvaluation = repository.save(biddingEvaluation); // save to database

        Long id = biddingEvaluation.getId();
        List<BiddingEvaluationItem> details = new ArrayList<>();
        BiddingEvaluationCriteria criteriaOne = new BiddingEvaluationCriteria();
        BiddingEvaluationCriteria criteriaTwo = new BiddingEvaluationCriteria();
        BiddingEvaluationCriteria criteriaPayment = new BiddingEvaluationCriteria();
        if(id != null) {
            details = command.getItems().stream().map(d -> {
                BiddingEvaluationItem detail = BiddingEvaluationItem.of(companyId, actorId, id, d);
                return detail;
            }).collect(Collectors.toList());
            if(!details.isEmpty()) {
                details = detailRepository.saveAll(details);
            }
            List<BiddingEvaluationCriteria> criterias = new ArrayList<>();
            criteriaOne = BiddingEvaluationCriteria.of(companyId, actorId, id, command.getCriteriaOne());
            criteriaOne.setType("one");
            criterias.add(criteriaOne);
            criteriaTwo = BiddingEvaluationCriteria.of(companyId, actorId, id, command.getCriteriaTwo());
            criteriaTwo.setType("two");
            criterias.add(criteriaTwo);
            criteriaPayment = BiddingEvaluationCriteria.of(companyId, actorId, id, command.getCriteriaPayment());
            criteriaPayment.setType("payment");
            criterias.add(criteriaPayment);
            criteriaRepository.saveAll(criterias);
        }
        BiddingEvaluationDto res = MapperUtils.map(biddingEvaluation, BiddingEvaluationDto.class);
        res.setItems(MapperUtils.map(details, BiddingEvaluationItemDto.class));
        res.setCriteriaOne(MapperUtils.map(criteriaOne, BiddingEvaluationCriteriaDto.class));
        res.setCriteriaTwo(MapperUtils.map(criteriaTwo, BiddingEvaluationCriteriaDto.class));
        res.setCriteriaPayment(MapperUtils.map(criteriaPayment, BiddingEvaluationCriteriaDto.class));


        return bindBiddingEvaluation(companyId, res);
    }


    @Transactional
    public BiddingEvaluationDto update(Long companyId, String actorId, Long id, BiddingEvaluationDto command) {
        valid(companyId, actorId, command, 2);
        BiddingEvaluation currBidding = repository.findByCompanyIdAndIdAndStatus(companyId, id, Constants.ENTITY_ACTIVE);
        if(currBidding.getId() == null) {
            throw new BusinessException("bidding_evaluation_not_found");
        }
        BeanUtils.copyProperties(command, currBidding, "companyId", "createBy", "createDate", "modifiedDate", "version", "id");
        currBidding.setUpdateBy(actorId);
        currBidding.setModifiedDate(new Date());
        currBidding = repository.save(currBidding);
        List<BiddingEvaluationItem> details = new ArrayList<>();
        List<Long> detailIds = command.getItems().stream().map(BiddingEvaluationItemDto::getId).collect(Collectors.toList());
        if(!detailIds.isEmpty()) {
            List<BiddingEvaluationItem> currDetails = detailRepository.findByCompanyIdAndIdInAndStatus(companyId, detailIds, Constants.ENTITY_ACTIVE);
            if(currDetails.isEmpty()) {
                throw new BusinessException("bidding_evaluation_item_not_found");
            }
            details = command.getItems().stream().map(d -> {
                BiddingEvaluationItem detail = currDetails.stream().filter(cd -> cd.getId().equals(d.getId())).findFirst().get();
                BeanUtils.copyProperties(d, detail, "companyId", "createBy", "createDate", "modifiedDate", "version", "id");
                detail.setUpdateBy(actorId);
                detail.setModifiedDate(new Date());
                return detail;
            }).collect(Collectors.toList());
            details = detailRepository.saveAll(details);
        }
        List<Long> criteriaIds = List.of(command.getCriteriaOne().getId(),
                command.getCriteriaTwo().getId(),
                command.getCriteriaPayment().getId());
        List<BiddingEvaluationCriteria> criterias = new ArrayList<>();
        List<BiddingEvaluationCriteria> currCriterias = criteriaRepository.findByCompanyIdAndIdInAndStatus(companyId, criteriaIds, Constants.ENTITY_ACTIVE);
        if(currCriterias.isEmpty()) {
            throw new BusinessException("bidding_evaluation_criteria_not_found");
        }
        BiddingEvaluationCriteria criteriaOne = currCriterias.stream().filter(cd -> cd.getId().equals(command.getCriteriaOne().getId()))
                .findFirst().get();
        BeanUtils.copyProperties(command.getCriteriaOne(), criteriaOne, "companyId", "createBy", "createDate", "modifiedDate", "version", "id");
        criteriaOne.setUpdateBy(actorId);
        criteriaOne.setModifiedDate(new Date());
        criterias.add(criteriaOne);
        BiddingEvaluationCriteria criteriaTwo = currCriterias.stream().filter(cd -> cd.getId().equals(command.getCriteriaTwo().getId()))
                .findFirst().get();
        BeanUtils.copyProperties(command.getCriteriaTwo(), criteriaTwo, "companyId", "createBy", "createDate", "modifiedDate", "version", "id");
        criteriaTwo.setUpdateBy(actorId);
        criteriaTwo.setModifiedDate(new Date());
        criterias.add(criteriaTwo);
        BiddingEvaluationCriteria criteriaPayment = currCriterias.stream().filter(cd -> cd.getId().equals(command.getCriteriaPayment().getId()))
                .findFirst().get();
        BeanUtils.copyProperties(command.getCriteriaPayment(), criteriaPayment, "companyId", "createBy", "createDate", "modifiedDate", "version", "id");
        criteriaPayment.setUpdateBy(actorId);
        criteriaPayment.setModifiedDate(new Date());
        criterias.add(criteriaPayment);
        criteriaRepository.saveAll(criterias);

        BiddingEvaluationDto res = MapperUtils.map(currBidding, BiddingEvaluationDto.class);
        res.setItems(MapperUtils.map(details, BiddingEvaluationItemDto.class));
        res.setCriteriaOne(MapperUtils.map(criteriaOne, BiddingEvaluationCriteriaDto.class));
        res.setCriteriaTwo(MapperUtils.map(criteriaTwo, BiddingEvaluationCriteriaDto.class));
        res.setCriteriaPayment(MapperUtils.map(criteriaPayment, BiddingEvaluationCriteriaDto.class));
        return bindBiddingEvaluation(companyId, res);

    }

    public BiddingEvaluationDto detail(Long companyId, String actorId, Long id) {
        BiddingEvaluation biddingEvaluation = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));
        List<BiddingEvaluationItem> details = detailRepository.findByCompanyIdAndBiddingEvaluationIdAndStatus(companyId, id, Constants.ENTITY_ACTIVE);
        List<BiddingEvaluationCriteria> criterias = criteriaRepository.findByCompanyIdAndBiddingEvaluationIdAndStatus(companyId, id, Constants.ENTITY_ACTIVE);

        BiddingEvaluationDto res = MapperUtils.map(biddingEvaluation, BiddingEvaluationDto.class);
        res.setItems(MapperUtils.map(details, BiddingEvaluationItemDto.class));
        res.setCriteriaOne(MapperUtils.map(criterias.stream().filter(x -> x.getType().equals("one")).findFirst()
                .orElse(new BiddingEvaluationCriteria()), BiddingEvaluationCriteriaDto.class));
        res.setCriteriaTwo(MapperUtils.map(criterias.stream().filter(x -> x.getType().equals("two")).findFirst()
                .orElse(new BiddingEvaluationCriteria()), BiddingEvaluationCriteriaDto.class));
        res.setCriteriaPayment(MapperUtils.map(criterias.stream().filter(x -> x.getType().equals("payment")).findFirst()
                .orElse(new BiddingEvaluationCriteria()), BiddingEvaluationCriteriaDto.class));
        return bindBiddingEvaluation(companyId, res);
    }

    public List<BiddingEvaluationDto> list(Long companyId, String actorId) {
        List<BiddingEvaluation> biddingEvaluations = repository.findByCompanyIdAndStatus(companyId, Constants.ENTITY_ACTIVE);
        List<Long> ids = biddingEvaluations.stream().map(BiddingEvaluation::getId).collect(Collectors.toList());
        List<BiddingEvaluationItem> details = detailRepository.findByCompanyIdAndBiddingEvaluationIdInAndStatus(companyId, ids, Constants.ENTITY_ACTIVE);
        List<BiddingEvaluationCriteria> criterias = criteriaRepository.findByCompanyIdAndBiddingEvaluationIdInAndStatus(companyId, ids, Constants.ENTITY_ACTIVE);

        Map<Long, List<BiddingEvaluationItem>> detailMap = details.stream().collect(Collectors.groupingBy(BiddingEvaluationItem::getBiddingEvaluationId));
        Map<Long, List<BiddingEvaluationCriteria>> criteriaMap = criterias.stream().collect(Collectors.groupingBy(BiddingEvaluationCriteria::getBiddingEvaluationId));

        List<BiddingEvaluationDto> res = biddingEvaluations.stream().map(e -> {
            BiddingEvaluationDto dto = MapperUtils.map(e, BiddingEvaluationDto.class);
            List<BiddingEvaluationItem> detailList = detailMap.get(e.getId());
            List<BiddingEvaluationCriteria> criteriaList = criteriaMap.get(e.getId());

            if(detailList != null) {
                dto.setItems(MapperUtils.map(detailList, BiddingEvaluationItemDto.class));
            }
            if(criteriaList != null) {
                dto.setCriteriaOne(MapperUtils.map(criteriaList.stream().filter(x -> x.getType().equals("one")).findFirst().get(), BiddingEvaluationCriteriaDto.class));
                dto.setCriteriaTwo(MapperUtils.map(criteriaList.stream().filter(x -> x.getType().equals("two")).findFirst().get(), BiddingEvaluationCriteriaDto.class));
                dto.setCriteriaPayment(MapperUtils.map(criteriaList.stream().filter(x -> x.getType().equals("payment")).findFirst().get(), BiddingEvaluationCriteriaDto.class));
            }
            return dto;
        }).collect(Collectors.toList());
        return bindBiddingEvaluation(companyId, res);
    }

    public List<BiddingEvaluationDto> listByPackageCode(Long cid, String packageCode) {
        List<BiddingEvaluation> biddingEvaluations = repository.findByCompanyIdAndBiddingPackageCodeAndStatus(cid, packageCode, Constants.ENTITY_ACTIVE);

        return MapperUtils.map(biddingEvaluations, BiddingEvaluationDto.class);
    }

    public BiddingEvaluationDto getByPackageCodeAndVendorCode(Long cid, String packageCode, String vendorCode) {
        Optional<BiddingEvaluation> biddingEvaluation = repository.findByCompanyIdAndBiddingPackageCodeAndVendorCodeAndStatus(cid,
                packageCode, vendorCode, Constants.ENTITY_ACTIVE);
        if(!biddingEvaluation.isPresent()) {
            throw new BusinessException("bidding_evaluation_not_found");
        }
        List<BiddingEvaluationItem> details = detailRepository.findByCompanyIdAndBiddingEvaluationIdAndStatus(cid,
                biddingEvaluation.get().getId(), Constants.ENTITY_ACTIVE);
        List<BiddingEvaluationCriteria> criterias = criteriaRepository.findByCompanyIdAndBiddingEvaluationIdAndStatus(
                cid, biddingEvaluation.get().getId(), Constants.ENTITY_ACTIVE);

        BiddingEvaluationDto res = MapperUtils.map(biddingEvaluation, BiddingEvaluationDto.class);
        res.setItems(MapperUtils.map(details, BiddingEvaluationItemDto.class));
        res.setCriteriaOne(MapperUtils.map(criterias.stream().filter(x -> x.getType().equals("one")).findFirst()
                .orElse(new BiddingEvaluationCriteria()), BiddingEvaluationCriteriaDto.class));
        res.setCriteriaTwo(MapperUtils.map(criterias.stream().filter(x -> x.getType().equals("two")).findFirst()
                .orElse(new BiddingEvaluationCriteria()), BiddingEvaluationCriteriaDto.class));
        res.setCriteriaPayment(MapperUtils.map(criterias.stream().filter(x -> x.getType().equals("payment")).findFirst()
                .orElse(new BiddingEvaluationCriteria()), BiddingEvaluationCriteriaDto.class));
        return bindBiddingEvaluation(cid, res);
    }

    public BiddingEvaluationDto bindBiddingEvaluation(Long cid, BiddingEvaluationDto biddingEvaluationDto) {
        List<BiddingEvaluationDto> biddingEvaluationDtos = new ArrayList<>();
        biddingEvaluationDtos.add(biddingEvaluationDto);
        return bindBiddingEvaluation(cid, biddingEvaluationDtos).get(0);
    }

    public List<BiddingEvaluationDto> bindBiddingEvaluation(Long cid, List<BiddingEvaluationDto> biddingEvaluationDtos) {
        List<BiddingEvaluationDto> res = biddingEvaluationDtos;

        return res;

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
//        var ce = repository.findByCompanyIdAndStatusAndProcessInstanceId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new BiddingEvaluation());
//        if(ce.isNew()){
//            throw new BusinessException("Không tìm thấy yêu cầu");
//        }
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

        var listDetail = detailRepository.findAllByBiddingEvaluationIdAndStatus(id, Constants.ENTITY_ACTIVE);
        listDetail.forEach(item -> {
            item.setStatus(Constants.ENTITY_INACTIVE);
            detailRepository.save(item);
        });

        return "Success";
    }

}
