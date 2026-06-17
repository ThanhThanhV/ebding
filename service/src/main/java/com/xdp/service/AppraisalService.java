package com.xdp.service;

import com.xdp.dto.AppraisalDto;
import com.xdp.dto.AppraisalPurchasePlanContentDto;
import com.xdp.dto.AppraisalPurchasePlanDecisionDto;
import com.xdp.ebiddinglib.utils.enums.AppraisalPurchasePlanContentEnum;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.*;
import com.xdp.repository.AppraisalPurchasePlanContentRepository;
import com.xdp.repository.AppraisalPurchasePlanDecisionRepository;
import com.xdp.repository.AppraisalRepository;
import com.xdp.repository.VendorSelectionPlanRepository;
import com.xdp.utils.MapUtils;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.ProcurementPlanStateEnum;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class AppraisalService extends BaseService<AprraisalVendorSelectionPlan, Long, AppraisalRepository> {

    private final WorkflowService workflowService;
    private final AppraisalPurchasePlanContentRepository contentRepository;
    private final AppraisalPurchasePlanDecisionRepository decisionRepository;

    private final VendorSelectionPlanRepository vendorSelectionPlanRepository;

    public AppraisalService(AppraisalRepository appraisalRepository,
                            WorkflowService workflowService,
                            AppraisalPurchasePlanContentRepository contentRepository,
                            AppraisalPurchasePlanDecisionRepository decisionRepository,
                            VendorSelectionPlanRepository vendorSelectionPlanRepository) {
        super(appraisalRepository);
        this.workflowService = workflowService;
        this.contentRepository = contentRepository;
        this.decisionRepository = decisionRepository;
        this.vendorSelectionPlanRepository = vendorSelectionPlanRepository;
    }

    private void valid(Long cid, String uid, AppraisalDto dto, Integer type) {
        //valid something here if it needs
        if(!dto.getContents().isEmpty()) {
            List<String> contents = dto.getContents().stream().map(AppraisalPurchasePlanContentDto::getContent).toList();
            if (contents.size() != contents.stream().distinct().count()) {
                throw new BusinessException("Nội dung thẩm định không được trùng nhau");
            }
            HashMap<String, String> enumMap = AppraisalPurchasePlanContentEnum.getList();
            if(contents.stream().anyMatch(content -> !enumMap.containsValue(content))) {
                throw new BusinessException("Nội dung thẩm định không hợp lệ");
            }
        }
        //check trung id lua chon nha thau
        if(dto.getVendorSelectionPlanId() == null) {
            throw new BusinessException("Kế hoạch chọn nhà thầu không được để trống");
        } else {
            if(type == 1) {
                AprraisalVendorSelectionPlan aprraisalVendorSelectionPlan = repository.findByCompanyIdAndVendorSelectionPlanIdAndStatus(
                        cid, dto.getVendorSelectionPlanId(), Constants.ENTITY_ACTIVE);
                if (aprraisalVendorSelectionPlan != null) {
                    throw new BusinessException("Đã tồn tại thẩm định với kế hoạch lựa chọn nhà thầu này");
                }
            } else {
                if(dto.getId() != null) {
                    AprraisalVendorSelectionPlan aprraisalVendorSelectionPlan = repository.findByCompanyIdAndVendorSelectionPlanIdAndStatus(
                            cid, dto.getVendorSelectionPlanId(), Constants.ENTITY_ACTIVE);
                    if (aprraisalVendorSelectionPlan != null && !aprraisalVendorSelectionPlan.getId().equals(dto.getId())) {
                        throw new BusinessException("Đã tồn tại thẩm định với kế hoạch lựa chọn nhà thầu này");
                    }
                }
            }
        }
    }

    @Transactional
    public AppraisalDto create(Long companyId, String actorId, AppraisalDto payload) {
        valid(companyId, actorId, payload, 1);
        AprraisalVendorSelectionPlan aprraisalVendorSelectionPlan = AprraisalVendorSelectionPlan.of(companyId, actorId, payload);
        aprraisalVendorSelectionPlan.setState(Constants.NEW);
        aprraisalVendorSelectionPlan.setAvspState(Constants.NEW);
        aprraisalVendorSelectionPlan = repository.save(aprraisalVendorSelectionPlan);


        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                AprraisalVendorSelectionPlan.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(aprraisalVendorSelectionPlan).getMap());
        workflowService.startRequest(RequestContext.of(companyId, actorId), aprraisalVendorSelectionPlan.getId(), entityName, entityName, aprraisalVendorSelectionPlan.getName(), variables);
        Long appraisalId = aprraisalVendorSelectionPlan.getId();
        Optional<VendorSelectionPlan> vendorSelectionPlanOptional = vendorSelectionPlanRepository.findByCompanyIdAndIdAndStatus(
                companyId, aprraisalVendorSelectionPlan.getVendorSelectionPlanId(), Constants.ENTITY_ACTIVE);
        if(vendorSelectionPlanOptional.isEmpty()) {
            throw new BusinessException("Không tìm thấy kế hoạch chọn nhà thầu");
        }
        VendorSelectionPlan vendorSelectionPlan = vendorSelectionPlanOptional.get();
        vendorSelectionPlan.setAppraisalId(aprraisalVendorSelectionPlan.getId());
        vendorSelectionPlanRepository.save(vendorSelectionPlan);

        List<AppraisalPurchasePlanContent> contents = new ArrayList<>();
        List<AppraisalPurchasePlanDecision> decisions = new ArrayList<>();
        if (!payload.getContents().isEmpty()) {
            for (AppraisalPurchasePlanContentDto content : payload.getContents()) {
                AppraisalPurchasePlanContent newContent = AppraisalPurchasePlanContent.of(companyId, actorId, content);
                newContent.setAppraisalVendorSelectionPlanId(appraisalId);
                contents.add(newContent);
            }
            contents = contentRepository.saveAll(contents);

        }
        if (!payload.getDecisions().isEmpty()) {
            for (AppraisalPurchasePlanDecisionDto decision : payload.getDecisions()) {
                AppraisalPurchasePlanDecision newDecision = AppraisalPurchasePlanDecision.of(companyId, actorId, decision);
                newDecision.setAppraisalVendorSelectionPlanId(appraisalId);
                decisions.add(newDecision);
            }
            decisions = decisionRepository.saveAll(decisions);
        }
        AppraisalDto res = MapperUtils.map(aprraisalVendorSelectionPlan, AppraisalDto.class);
        res.setContents(MapperUtils.map(contents, AppraisalPurchasePlanContentDto.class));
        res.setDecisions(MapperUtils.map(decisions, AppraisalPurchasePlanDecisionDto.class));

        return res;
    }

    @Transactional
    public AppraisalDto update(Long companyId, String uid, Long id, AppraisalDto command) {
        valid(companyId, uid, command, 2);
        //hoafn thiejn
        AprraisalVendorSelectionPlan aprraisalVendorSelectionPlan = repository.findByCompanyIdAndId(companyId, id);
        BeanUtils.copyProperties(command, aprraisalVendorSelectionPlan, "companyId", "createBy", "createDate", "modifiedDate", "version", "id");
        aprraisalVendorSelectionPlan.setUpdateBy(uid);
        aprraisalVendorSelectionPlan.setModifiedDate(Instant.now());
        List<AppraisalPurchasePlanContent> curContents = new ArrayList<>();
        List<AppraisalPurchasePlanContent> contents = new ArrayList<>();
        List<AppraisalPurchasePlanDecision> curDecisions = new ArrayList<>();
        List<AppraisalPurchasePlanDecision> decisions = new ArrayList<>();

        if (!command.getContents().isEmpty()) {
            curContents = contentRepository.findByCompanyIdAndAppraisalVendorSelectionPlanId(companyId, id);
            contentRepository.deleteAll(curContents);
            contents = MapperUtils.map(command.getContents(), AppraisalPurchasePlanContent.class).stream().map(content -> {
                content.setId(null);
                return content;
            }).collect(Collectors.toList());
            contents = contentRepository.saveAll(contents);

        }
        if (!command.getDecisions().isEmpty()) {
            curDecisions = decisionRepository.findByAppraisalVendorSelectionPlanId(id);
            decisionRepository.deleteAll(curDecisions);
            decisions = MapperUtils.map(command.getDecisions(), AppraisalPurchasePlanDecision.class).stream().map(decision -> {
                decision.setId(null);
                decision.setAppraisalVendorSelectionPlanId(aprraisalVendorSelectionPlan.getId());
                return decision;
            }).collect(Collectors.toList());
            decisions = decisionRepository.saveAll(decisions);
        }
        AppraisalDto res = MapperUtils.map(aprraisalVendorSelectionPlan, AppraisalDto.class);
        res.setContents(MapperUtils.map(contents, AppraisalPurchasePlanContentDto.class));
        res.setDecisions(MapperUtils.map(decisions, AppraisalPurchasePlanDecisionDto.class));
        return res;

    }

    public AppraisalDto getById(Long companyId, String actorId, Long id) {
        AprraisalVendorSelectionPlan aprraisalVendorSelectionPlan = repository.findByCompanyIdAndIdAndStatus(companyId, id, Constants.ENTITY_ACTIVE);
        if (aprraisalVendorSelectionPlan == null) {
            throw new BusinessException("Không tìm thấy yêu cầu thẩm định");
        }
        List<AppraisalPurchasePlanContent> contents = contentRepository.findByCompanyIdAndAppraisalVendorSelectionPlanId(companyId, id);
        List<AppraisalPurchasePlanDecision> decisions = decisionRepository.findByAppraisalVendorSelectionPlanId(id);
        AppraisalDto res = MapperUtils.map(aprraisalVendorSelectionPlan, AppraisalDto.class);
        res.setContents(MapperUtils.map(contents, AppraisalPurchasePlanContentDto.class));
        res.setDecisions(MapperUtils.map(decisions, AppraisalPurchasePlanDecisionDto.class));
        res.buildConfigWorkflow();
        return res;
    }


    public List<AppraisalDto> list(Long companyId, String actorId) {
        List<AprraisalVendorSelectionPlan> aprraisalVendorSelectionPlans = repository.findByCompanyIdAndStatus(companyId, Constants.ENTITY_ACTIVE);

        return MapperUtils.map(aprraisalVendorSelectionPlans, AppraisalDto.class);
    }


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
        if (req.get("processInstanceId") == null) {
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        var pr = repository.findByCompanyIdAndStatusAndId(cid, com.xdp.lib.utils.Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new AprraisalVendorSelectionPlan());
        if (pr.isNew()) {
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

    public String delete(String uid, Long id) {
        Optional<AprraisalVendorSelectionPlan> appraisalOptional = repository.findById(id);
        AprraisalVendorSelectionPlan appraisal;
        if (appraisalOptional.isEmpty()) {
            throw new BusinessException("");
        } else {
            appraisal = appraisalOptional.get();
        }
        appraisal.setStatus(Constants.ENTITY_INACTIVE);
        appraisal.setUpdateBy(uid);
        appraisal.setModifiedDate(Instant.now());
        repository.save(appraisal);


        return "Success";
    }

}
