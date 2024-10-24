package com.xdp.service;

import com.xdp.dto.AppraisalDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.AprraisalVendorSelectionPlan;
import com.xdp.model.DataProcessAutoCall;
import com.xdp.model.ProcurementPlan;
import com.xdp.repository.AppraisalRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.ProcurementPlanStateEnum;
import com.xdp.workflow.sdk.service.WorkflowService;
import lombok.AllArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AppraisalService extends BaseService<AprraisalVendorSelectionPlan, Long, AppraisalRepository> {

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
    public AppraisalDto create(Long companyId, String actorId, AppraisalDto payload) {
        valid(companyId, actorId, payload, 1);
        AprraisalVendorSelectionPlan aprraisalVendorSelectionPlan = AprraisalVendorSelectionPlan.of(companyId, actorId, payload);
        aprraisalVendorSelectionPlan.setState(Constants.NEW);
        aprraisalVendorSelectionPlan.setAvspState(Constants.NEW);
        AprraisalVendorSelectionPlan ncr = (AprraisalVendorSelectionPlan) workflowService.startRequest(aprraisalVendorSelectionPlan, companyId, actorId, AprraisalVendorSelectionPlan.class.getSimpleName(), "aprraisal_vendor_selection_plan", aprraisalVendorSelectionPlan.getName(), "vi");

        aprraisalVendorSelectionPlan = repository.save(aprraisalVendorSelectionPlan);
        return AprraisalVendorSelectionPlan.toDto(companyId, actorId, aprraisalVendorSelectionPlan);
    }

    @Transactional
    public AppraisalDto update(Long companyId, String uid, Long id, AppraisalDto command) {
        valid(companyId, uid, command, 2);
        //hoafn thiejn
        AprraisalVendorSelectionPlan aprraisalVendorSelectionPlan = repository.findByCompanyIdAndId(companyId, id);
        BeanUtils.copyProperties(command, aprraisalVendorSelectionPlan, "companyId", "createBy", "createDate", "modifiedDate", "version", "id");
        aprraisalVendorSelectionPlan.setUpdateBy(uid);
        aprraisalVendorSelectionPlan.setModifiedDate(new Date());

        return AprraisalVendorSelectionPlan.toDto(companyId, uid, aprraisalVendorSelectionPlan);

    }

    public AppraisalDto getById(Long companyId, String actorId, Long id) {
        AprraisalVendorSelectionPlan aprraisalVendorSelectionPlan = repository.findByCompanyIdAndIdAndStatus(companyId, id, Constants.ENTITY_ACTIVE);

        return AprraisalVendorSelectionPlan.toDto(companyId, actorId, aprraisalVendorSelectionPlan);
    }


    public List<AppraisalDto> list(Long companyId, String actorId) {
        List<AprraisalVendorSelectionPlan> aprraisalVendorSelectionPlans = repository.findByCompanyIdAndStatus(companyId, Constants.ENTITY_ACTIVE);
        List<Long> ids = aprraisalVendorSelectionPlans.stream().map(AprraisalVendorSelectionPlan::getId).collect(Collectors.toList());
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
        return MapperUtils.map(aprraisalVendorSelectionPlans, AppraisalDto.class);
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

    public void syncCancel(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, Constants.CANCELED, req); // 2 chờ phê duyệt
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
        if(req.get("processInstanceId") == null){
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        var pr = repository.findByCompanyIdAndStatusAndProcessInstanceId(cid, com.xdp.lib.utils.Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new AprraisalVendorSelectionPlan());
        if(pr.isNew()){
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setAvspState(stage);
        repository.save(pr);
    }

    public void checkLogError(String data, String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
//        dataProcessAutoCallRepo.save(dataProcess);
    }

    public String delete(String uid,Long id) {
        Optional<AprraisalVendorSelectionPlan> appraisalOptional = repository.findById(id);
        AprraisalVendorSelectionPlan appraisal;
        if(appraisalOptional.isEmpty()) {
            throw new BusinessException("");
        } else {
            appraisal = appraisalOptional.get();
        }
        appraisal.setStatus(Constants.ENTITY_INACTIVE);
        appraisal.setUpdateBy(uid);
        appraisal.setModifiedDate(new Date());
        repository.save(appraisal);


        return "Success";
    }

}
