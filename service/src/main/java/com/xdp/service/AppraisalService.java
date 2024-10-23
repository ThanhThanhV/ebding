package com.xdp.service;

import com.xdp.command.BiddingPackageCreateUpdateCommand;
import com.xdp.dto.*;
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
public class AppraisalService extends BaseService<Appraisal, Long, AppraisalRepository>  {
    private final WorkflowService workflowService;

    public AppraisalService(AppraisalRepository appraisalRepository,
                            WorkflowService workflowService) {
        super(appraisalRepository);
        this.workflowService = workflowService;
    }

    private void valid(Long cid, String uid, AppraisalDto dto, Integer type) {
        //valid something here if it needs

    }

    @Transactional
    public AppraisalDto create(Long companyId, String actorId, AppraisalDto payload){
        valid(companyId, actorId, payload, 1);
        Appraisal appraisal = Appraisal.of(companyId, actorId, payload);
        appraisal = repository.save(appraisal);
        return Appraisal.toDto(companyId, actorId, appraisal);
    }

    @Transactional
    public CostEstimatingDto update(Long companyId, String actorId, Long id, AppraisalDto command) {
        valid(companyId, actorId, command, 2);
        //hoafn thiejn
        return new CostEstimatingDto();

    }

    public AppraisalDto getById(Long companyId, String actorId, Long id) {
        Appraisal appraisal = repository.findByCompanyIdAndIdAndStatus(companyId, id, Constants.ENTITY_ACTIVE);
        return Appraisal.toDto(companyId, actorId, appraisal);
    }


    public List<AppraisalDto> list(Long companyId, String actorId) {
        List<Appraisal> appraisals = repository.findByCompanyIdAndStatus(companyId, Constants.ENTITY_ACTIVE);
        List<Long> ids = appraisals.stream().map(Appraisal::getId).collect(Collectors.toList());
//        List<CostEstimatingDetail> details = detailRepository.findByCompanyIdAndCostEstimatingIdInAndStatus(companyId, ids, Constants.ENTITY_ACTIVE);
//        Map<Long, List<CostEstimatingDetail>> detailMap = details.stream().collect(Collectors.groupingBy(CostEstimatingDetail::getCostEstimatingId));
//        List<CostEstimatingDto> res = costEstimatings.stream().map(e -> {
//            CostEstimatingDto dto = MapperUtils.map(e, CostEstimatingDto.class);
//            List<CostEstimatingDetail> detailList = detailMap.get(e.getId());
//            if(detailList != null) {
//                dto.setDetails(MapperUtils.map(detailList, CostEstimatingDetailDto.class));
//            }
//            return dto;
//        }).collect(Collectors.toList());
//        return bindCostEstimating(companyId, res);
        return MapperUtils.map(appraisals, AppraisalDto.class);
    }


//    public Page<CostEstimatingDto> filter(Long cid, String uid, Map<String, Object> payload, Pageable pageable) throws ParseException {
//        String search = (String) payload.get("search") == null ? null : (String) payload.get("search");
//        Integer status = (Integer) payload.get("status");
//        List<String> state = ((List<String>) payload.get("ceState")) == null ? null : (List<String>) payload.get("ceState");
//        List<Long> orgId = (List<Long>) payload.get("orgEstimateUserId");
//        List<String> biddingPackageId = (List<String>) payload.get("biddingPackageId") == null ? null : (List<String>) payload.get("biddingPackageId");
//        DateFormat simpleDateFormat= new SimpleDateFormat("yyyy-MM-dd");
//        Date fromDate = payload.get("fromDate") == null ? null : simpleDateFormat.parse((String) payload.get("fromDate"));
//        Date toDate = payload.get("toDate") == null ? null : simpleDateFormat.parse((String) payload.get("toDate"));
//
//        if(orgId == null || orgId.isEmpty()) {
//            orgId = new ArrayList<>();
//            orgId.add(-1L);
//        }
//
//        Page<CostEstimating> costEstimatingPage = repository.search(cid, search, status,
//                state == null || state.isEmpty() ? null : state,
//                orgId,
//                biddingPackageId == null || biddingPackageId.isEmpty() ? null : biddingPackageId,
//                fromDate,
//                toDate,
//                pageable);
//        List<CostEstimating> costEstimatingList = costEstimatingPage.getContent();
//        List<Long> ids = costEstimatingList.stream().map(CostEstimating::getId).collect(Collectors.toList());
////        List<CostEstimatingDetail> details = detailRepository.findByCompanyIdAndCostEstimatingIdInAndStatus(cid, ids, Constants.ENTITY_ACTIVE);
////        Map<Long, List<CostEstimatingDetail>> detailMap = details.stream().collect(Collectors.groupingBy(CostEstimatingDetail::getCostEstimatingId));
//        List<CostEstimatingDto> res = costEstimatingList.stream().map(e -> {
//            CostEstimatingDto dto = MapperUtils.map(e, CostEstimatingDto.class);
//            dto.setDetails(MapperUtils.map(detailMap.get(e.getId()), CostEstimatingDetailDto.class));
//            return dto;
//        }).collect(Collectors.toList());
//        return new PageImpl<>(res, pageable, costEstimatingPage.getTotalElements());
//    }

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
//        if(req.get("processInstanceId") == null){
//            throw new BusinessException("ProcessInstanceId không tồn tại");
//        }
//        var ce = repository.findByCompanyIdAndStatusAndProcessInstanceId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new CostEstimating());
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
//        dataProcessAutoCallRepo.save(dataProcess);
    }

    public String delete(Long id ) {
        var ce = repository.findById(id).orElseThrow(
                () -> new RuntimeException("Cost Estimating not found with id: " + id)
        );
        ce.setStatus(Constants.ENTITY_INACTIVE);
        repository.save(ce);

//        var listDetail = detailRepository.findAllByCostEstimatingId(id);
//        listDetail.forEach(item -> {
//            item.setStatus(Constants.ENTITY_INACTIVE);
//            detailRepository.save(item);
//        });

        return "Success";
    }

}
