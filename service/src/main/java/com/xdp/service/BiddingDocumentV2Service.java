package com.xdp.service;

import com.xdp.command.*;
import com.xdp.dto.*;
import com.xdp.event.AsyncCompleteAndCreateCheckListEvent;
import com.xdp.event.AsyncUpdateCheckListEvent;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.*;
import com.xdp.workflow.sdk.service.WorkflowService;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;


@Service
@Log4j2
public class BiddingDocumentV2Service extends BaseService<BiddingDocument, Long, BiddingDocumentRepository> {

    private final BiddingDocumentPartRepository biddingDocumentPartRepository;
    private final EvaluationFormRepository evaluationFormRepository;
    private final VendorSelectionPlanRepository vendorSelectionPlanRepository;
    private final AppraisalBiddingDocumentRepository appraisalBiddingDocumentRepository;

    private final PolicyAndDeployService policyAndDeployService;

    private final StateService stateService;
    private final BiddingPackageService biddingPackageService;
    private final EvaluationFormService evaluationFormService;
    private final PermissionService permissionService;

    private final ApplicationEventPublisher applicationEventPublisher;
    private final WorkflowService workflowService;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;

    private final PolicyDeployAndVendorRepository policyDeployAndVendorRepository;
    private EvaluationFormV2Service evaluationFormV2Service;

    public BiddingDocumentV2Service(BiddingDocumentRepository repository, BiddingDocumentPartRepository biddingDocumentPartRepository, EvaluationFormRepository evaluationFormRepository, VendorSelectionPlanRepository vendorSelectionPlanRepository, AppraisalBiddingDocumentRepository appraisalBiddingDocumentRepository, PolicyAndDeployService policyAndDeployService, StateService stateService, BiddingPackageService biddingPackageService, EvaluationFormService evaluationFormService, PermissionService permissionService, ApplicationEventPublisher applicationEventPublisher, WorkflowService workflowService, DataProcessAutoCallRepo dataProcessAutoCallRepo, PolicyDeployAndVendorRepository policyDeployAndVendorRepository, EvaluationFormV2Service evaluationFormV2Service) {
        super(repository);
        this.biddingDocumentPartRepository = biddingDocumentPartRepository;
        this.evaluationFormRepository = evaluationFormRepository;
        this.vendorSelectionPlanRepository = vendorSelectionPlanRepository;
        this.appraisalBiddingDocumentRepository = appraisalBiddingDocumentRepository;
        this.policyAndDeployService = policyAndDeployService;
        this.stateService = stateService;
        this.biddingPackageService = biddingPackageService;
        this.evaluationFormService = evaluationFormService;
        this.permissionService = permissionService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.workflowService = workflowService;
        this.dataProcessAutoCallRepo = dataProcessAutoCallRepo;
        this.policyDeployAndVendorRepository = policyDeployAndVendorRepository;
        this.evaluationFormV2Service = evaluationFormV2Service;
    }

    public void validateEvaluationForm(EvaluationFormV2Command evaluationForm) throws BusinessException {
        if (evaluationForm == null) {
            throw new BusinessException(BusinessCode.evaluation_form_not_null);
        }
    }

    protected void validate(Long cid, BidDocumentDto command) {
        if (command.getBiddingId() == null || command.getBiddingCode() == null) {
            throw new BusinessException(BusinessCode.bidding_package_not_found.getMsg());
        } else {
            BiddingPackageDto biddingPackage = biddingPackageService.findOne(cid, command.getBiddingCode());
            if( biddingPackage == null) {
                throw new BusinessException(BusinessCode.bidding_package_not_found.getMsg());
            }
            if (!biddingPackage.getState().equals(BidPackageStateEnum.RFP_DOCUMENT.getCode())) {
                throw new BusinessException(BusinessCode.bidding_package_state_invalid.getMsg());
            }
        }
        if(command.getEffectivePeriod() == null || command.getEffectivePeriod() <= 0) {
            throw new BusinessException(BusinessCode.invalid_input.getMsg(), ValidationCode.invalid_input.getMsg());
        }
        if(command.getHasSubSpecialVendor() == null) {
            throw new BusinessException(BusinessCode.invalid_input.getMsg(), ValidationCode.invalid_input.getMsg());
        }
        if(command.getIsAltTechMethod() == null) {
            throw new BusinessException(BusinessCode.invalid_input.getMsg(), ValidationCode.invalid_input.getMsg());
        }
        if(command.getContractType() == null) {
            throw new BusinessException(BusinessCode.invalid_input.getMsg(), ValidationCode.invalid_input.getMsg());
        }
    }

    @Transactional
    public BiddingDocument createBiddingDocument(Long cid, String uid, BidDocumentDto command) {
        validateEvaluationForm(command.getTechnicalEvaluationForm());
        validateEvaluationForm(command.getFinancialEvaluationForm());
        validate(cid, command);

        boolean isExistsVendor = vendorSelectionPlanRepository.existsByCompanyIdAndBiddingPackageCodeAndVspStateAndStatus(
                cid, command.getBiddingCode(),  VspStateEnum.APPROVED.getValue(),
                com.xdp.lib.utils.Constants.ENTITY_ACTIVE);

        if (!isExistsVendor) {
            throw new BusinessException(BusinessCode.bidding_package_not_have_bidding_method);
        }

        List<BiddingDocument> biddingDocumentOptional = repository.findAllByBiddingIdAndStateInAndStatus(command.getBiddingId(),
                Set.of(Constants.NEW_BIDDING_DOCUMENT, Constants.PENDING_BIDDING_DOCUMENT, Constants.APPROVED_BIDDING_DOCUMENT,
                        Constants.REJECT_BIDDING_DOCUMENT, Constants.RETRIEVE_BIDDING_DOCUMENT, Constants.ADJUST_BIDDING_DOCUMENT), Constants.ENTITY_ACTIVE);

        if (biddingDocumentOptional.size() > 0) {
            throw new BusinessException(BusinessCode.bidding_document_is_existed);
        }

        BiddingDocument biddingDocument;

        biddingDocument = MapperUtils.map(command, BiddingDocument.class);
        biddingDocument.setCreateBy(uid);
        biddingDocument.setUpdateBy(uid);
        biddingDocument.setCompanyId(cid);
        biddingDocument.setCode(genCode());
        BiddingDocument result = repository.save(biddingDocument);
        BiddingDocument pd = (BiddingDocument) workflowService.startRequest(result, cid, uid, BiddingDocument.class.getSimpleName(), null, "bidding_document_v2", result.getBiddingDocumentName(), "vi");
        List<BiddingDocumentPart> list = new ArrayList<>();
        if(command.getBiddingDocumentPartDto() != null) {
            for (BiddingDocumentPartDto i : command.getBiddingDocumentPartDto()) {
                BiddingDocumentPart biddingDocumentPart;
                biddingDocumentPart = MapperUtils.map(i, BiddingDocumentPart.class);
                biddingDocumentPart.setBiddingDocumentId(result.getId());
                list.add(biddingDocumentPart);
            }
        }

        biddingDocumentPartRepository.saveAll(list);
        evaluationFormV2Service.createForm(cid, uid, result.getId(), command.getFinancialEvaluationForm(), EvaluationCriteriaType.FINANCIAL);
        evaluationFormV2Service.createForm(cid, uid, result.getId(), command.getTechnicalEvaluationForm(), EvaluationCriteriaType.TECHNICAL);
        return biddingDocument;
    }

    @Transactional
    public BiddingDocument updateBiddingDocument(Long cid, String uid, Long id, BidDocumentDto command) {
        validateEvaluationForm(command.getFinancialEvaluationForm());
        validateEvaluationForm(command.getTechnicalEvaluationForm());
        Optional<BiddingDocument> biddingDocumentOptional = repository.findById(id);
        if (biddingDocumentOptional.isEmpty()) {
            throw new BusinessException(BusinessCode.not_found);
        }
        if (!biddingDocumentOptional.get().getState().equals(Constants.INIT)) {
            throw new BusinessException(BusinessCode.process_approve);
        }

        List<BiddingDocumentPart> biddingDocumentParts = biddingDocumentPartRepository.findByBiddingDocumentId(id);
        BiddingDocument biddingDocument = biddingDocumentOptional.get();
        biddingDocument.setBiddingType(biddingDocument.getBiddingType());
        biddingDocument.setBiddingMethod(biddingDocument.getBiddingMethod());
//        biddingDocument.setBiddingPackageName(biddingDocument.getBiddingPackageName());
        biddingDocument.setBiddingId(biddingDocument.getBiddingId());
        biddingDocument.setBiddingCode(biddingDocument.getBiddingCode());
        biddingDocument.setConductSurvey(biddingDocument.getConductSurvey());
        biddingDocument.setDocumentReleaseDate(biddingDocument.getDocumentReleaseDate());
        biddingDocument.setBidClosingTime(biddingDocument.getBidClosingTime());
        biddingDocument.setBidOpeningTime(biddingDocument.getBidOpeningTime());
        biddingDocument.setBidSecurityAmount(biddingDocument.getBidSecurityAmount());
        biddingDocument.setBidSecurityValidity(biddingDocument.getBidSecurityValidity());
        biddingDocument.setTechnicalScore(biddingDocument.getTechnicalScore());
        biddingDocument.setScale(biddingDocument.getScale());
        biddingDocument.setEvaluationMethod(biddingDocument.getEvaluationMethod());
        biddingDocument.setContractType(biddingDocument.getContractType());
        biddingDocument.setContractValidity(biddingDocument.getContractValidity());
        biddingDocument.setContractValidityUnit(biddingDocument.getContractValidityUnit());
        biddingDocument.setDeliveryLocation(command.getDeliveryLocation());
        biddingDocument.setDeliveryTime(command.getDeliveryTime());
        biddingDocument.setWarrantyTime(command.getWarrantyTime());
        biddingDocument.setWarrantyUnit(command.getWarrantyUnit());
        biddingDocument.setNoticeTemplate(command.getNoticeTemplate());
        biddingDocument.setNoticeTitle(command.getNoticeTitle());
        biddingDocument.setNoticeContent(command.getNoticeContent());
        biddingDocument.setEffectivePeriod(command.getEffectivePeriod());
        biddingDocument.setHasSubSpecialVendor(command.getHasSubSpecialVendor());
        biddingDocument.setIsAltTechMethod(command.getIsAltTechMethod());
        biddingDocument.setFundCode(command.getFundCode());
        biddingDocument.setScopeOfWorkHasSubVendor( command.getScopeOfWorkHasSubVendor());
        // cho phần mời chào giá
//        biddingDocument.setCurrencyCode(command.getCurrencyCode());
//        biddingDocument.setNotes(command.getNotes());
//        biddingDocument.setPayExpire(command.getPayExpire());
//        biddingDocument.setSubmitExpire(command.getSubmitExpire());
//        biddingDocument.setReceiveLocal(command.getReceiveLocal());
//        biddingDocument.setContact(command.getContact());
//        biddingDocument.setRequireContent(command.getRequireContent());
//        biddingDocument.setHandoverTime(command.getHandoverTime());

        if(command.getBiddingDocumentPartDto() != null) {
            for (BiddingDocumentPartDto i : command.getBiddingDocumentPartDto()) {
                for (BiddingDocumentPart j : biddingDocumentParts) {
                    if (i.getNumber().equals(j.getNumber())) {
                        j.setCoverUnit(i.getCoverUnit());
                        j.setCoverValue(i.getCoverValue());
                    }
                }
            }
        }

        repository.save(biddingDocument);
        biddingDocumentPartRepository.saveAll(biddingDocumentParts);

        //Tìm bộ tiêu chí theo hồ sơ thầu
//        EvaluationFormV2 formByBiddingDocument = evaluationFormV2Service.getEvaluationFormByRefId(cid, biddingDocument.getId());
        // Nếu khác  bộ tiêu chí ban đầu
//        if (command.getEvaluationForm().getId() == null || !command.getEvaluationForm().getId().equals(formByBiddingDocument.getId()) || command.getEvaluationForm().getIsEdit()) {
        evaluationFormV2Service.deleteForm(cid, biddingDocument.getId());
        evaluationFormV2Service.createForm(cid, uid, biddingDocument.getId(), command.getFinancialEvaluationForm(),EvaluationCriteriaType.FINANCIAL);
        evaluationFormV2Service.createForm(cid, uid, biddingDocument.getId(), command.getTechnicalEvaluationForm(),EvaluationCriteriaType.TECHNICAL);
        return biddingDocument;
    }

    @Transactional(readOnly = true)
    public Page filterBiddingDocument(Long cid, String uid, FilterBiddingDocumentDto filter, String letter, Pageable pageable) {

        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        Date now = new Date();
        Date start;
        Date end;
        try {
            if (filter.getStart() == null) {
                start = new SimpleDateFormat("yyyy-MM-dd").parse("1980-12-12");
            } else {
                start = new SimpleDateFormat("yyyy-MM-dd").parse(formatter.format(filter.getStart()));
            }
            if (filter.getEnd() == null) {
                end = new SimpleDateFormat("yyyy-MM-dd").parse("4000-12-12");
            } else {
                Calendar c = Calendar.getInstance();
                c.setTime(filter.getEnd());
                c.add(Calendar.DATE, 1);
                filter.setEnd(c.getTime());
                end = new SimpleDateFormat("yyyy-MM-dd").parse(formatter.format(filter.getEnd()));
            }
        } catch (ParseException ex) {
            throw new BusinessException(ex.getMessage());
        }

        PermissionResultDto perm = permissionService.checkPermission(cid, uid, BiddingDocument.class.getSimpleName());

        Page<BiddingDocument> list = repository.filterAndFind(
                cid, letter, start, end,
                !filter.getBiddingIds().isEmpty() ? filter.getBiddingIds() : null,
                filter.getTypeDocument() != null ? filter.getTypeDocument() : null,
                !filter.getCreateBy().isEmpty() ? filter.getCreateBy() : null,
                !filter.getState().isEmpty() ? filter.getState() : null,
                !filter.getBiddingType().isEmpty() ? filter.getBiddingType() : null,
                !filter.getBiddingMethod().isEmpty() ? filter.getBiddingMethod() : null,
                perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(),
                pageable
        );
        List<BiddingDocumentListDto> result = new ArrayList<>();
        List<String> biddingCode = new ArrayList<>();
        Set<Long> ids = new HashSet<>();
        List<String> biddingIds = list.stream().map(BiddingDocument::getBiddingId).toList();
        Map<String,String> biddingPackages = biddingPackageService.findByIds(biddingIds).stream().collect(Collectors.toMap(BiddingPackage::getId,BiddingPackage::getState));

        for (int i = 0; i < list.getNumberOfElements(); i++) {
            BiddingDocumentListDto item = MapperUtils.map(list.getContent().get(i), BiddingDocumentListDto.class);
            String bidState = biddingPackages.get(item.getBiddingId());
            item.setBidPackageState(bidState);
            item.setHaveTeam(false);
            result.add(item);
            if (item.getBiddingCode() != null) {
                biddingCode.add(item.getBiddingCode());
            }
            ids.add(item.getId());
        }


        Map<String, Boolean> listCheck = policyAndDeployService.getPolicyAndDeployInBiddingIds(biddingCode);
        Set<String> ppState = Set.of("NEW", "REJECT", "PENDING", "APPROVED", "ADJUST", "RETRIEVE");
        List<AppraisalBiddingDocument> mapping = appraisalBiddingDocumentRepository.findAllByBiddingDocumentIdInAndPpStateIn(ids, ppState);

        for (int i = 0; i < result.size(); i++) {
            for (int j = 0; j < mapping.size(); j++) {
                if (mapping.get(j).getBiddingDocumentId().equals(result.get(i).getId())) {
                    result.get(i).setAppraisalBiddingDocumentId(mapping.get(j).getId());
                    result.get(i).setStateAppraisalBiddingDocument(mapping.get(j).getState());
                }
            }
            // check xem có tổ k

            if (listCheck.containsKey(result.get(i).getBiddingCode())) {
                result.get(i).setHaveTeam(listCheck.get(result.get(i).getBiddingCode()));
            }
        }

        return new PageImpl(result, pageable, list.getTotalElements());
    }

    public Page<BidDocumentDto> getAllByCompanyId(Long cid,Pageable pageable) {
       return repository.findByCompanyId(cid,pageable).map(biddingDocument -> MapperUtils.map(biddingDocument,BidDocumentDto.class));
    }


    public BidDocumentDto getOneBiddingDocument(Long cid, String uid, Long id) {
        BidDocumentDto result;
        List<BiddingDocumentPartDto> resultPart = new ArrayList<>();

        Optional<BiddingDocument> biddingDocumentOptional = repository.findById(id);

        if (biddingDocumentOptional.isEmpty()) {
            throw new BusinessException(BusinessCode.bidding_document_is_not_existed);
        }

        List<BiddingDocumentPart> biddingDocumentPartOptional = biddingDocumentPartRepository.findByBiddingDocumentId(id);

        result = MapperUtils.map(biddingDocumentOptional.get(), BidDocumentDto.class);
        for (BiddingDocumentPart i : biddingDocumentPartOptional) {
            resultPart.add(MapperUtils.map(i, BiddingDocumentPartDto.class));
        }
        result.setBiddingDocumentPartDto(resultPart);

        // lấy bộ tiêu chí gắn với hồ sơ
        EvaluationFormV2 evaluationFormV2OfTech = evaluationFormV2Service.getEvaluationFormByRefIdAndType(cid, biddingDocumentOptional.get().getId(),EvaluationCriteriaType.TECHNICAL);
        EvaluationFormV2Command cmdOfTech = evaluationFormV2Service.getDetailByEvaluationFormV2Id(cid, evaluationFormV2OfTech.getId());
        result.setTechnicalEvaluationForm(cmdOfTech);
        EvaluationFormV2 evaluationFormV2OfFinan = evaluationFormV2Service.getEvaluationFormByRefIdAndType(cid, biddingDocumentOptional.get().getId(),EvaluationCriteriaType.FINANCIAL);
        EvaluationFormV2Command cmdOfFinan = evaluationFormV2Service.getDetailByEvaluationFormV2Id(cid, evaluationFormV2OfFinan.getId());
        result.setFinancialEvaluationForm(cmdOfFinan);
        return result;
    }

    public BidDocumentDto getOneBiddingDocumentByBiddingCode(Long cid, String uid, String biddingCode) {
        BidDocumentDto result;
        List<BiddingDocumentPartDto> resultPart = new ArrayList<>();

        Optional<BiddingDocument> biddingDocumentOptional = repository.findByBiddingCodeAndStatus(biddingCode, Constants.ENTITY_ACTIVE);

        if (biddingDocumentOptional.isEmpty()) {
            throw new BusinessException(BusinessCode.bidding_document_is_not_existed);
        }

        List<BiddingDocumentPart> biddingDocumentPartOptional = biddingDocumentPartRepository.findByBiddingDocumentId(biddingDocumentOptional.get().getId());

        result = MapperUtils.map(biddingDocumentOptional.get(), BidDocumentDto.class);
        for (BiddingDocumentPart i : biddingDocumentPartOptional) {
            resultPart.add(MapperUtils.map(i, BiddingDocumentPartDto.class));
        }

        result.setBiddingDocumentPartDto(resultPart);
        return result;
    }

    private String genCode() {
        BiddingDocument biddingDocument = repository.findFirstByOrderByCreateDateDesc();

        int nextNumber = 1;
        if (!Objects.isNull(biddingDocument)) {
            String[] count = biddingDocument.getCode().split("_");
            nextNumber = Integer.parseInt(count[1]) + 1;
        }

        String newCode;
        do {
            newCode = String.format("HSMT_%06d", nextNumber);
            nextNumber++;
        } while (evaluationFormRepository.existsByBiddingCode(newCode));

        return newCode;
    }
    public void checkLogError(String data, String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }

    public void syncWaiting(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, Constants.PENDING, req); // 2 chờ phê duyệt
    }

    public void syncReject(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, Constants.REJECT, req); // từ chối
    }

    public void syncApprove(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, Constants.APPROVED, req); // 3 phê duyệt
    }

    public void syncCancel(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, Constants.CANCELED, req); // 3 phê duyệt
    }

    public void syncStage(Long cid, String uid, String stage, Map<String, Object> req) {
        if (req.get("processInstanceId") == null) {
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        var pr = repository.findByCompanyIdAndStatusAndProcessInstanceId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new BiddingDocument());
        if (pr.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setState(stage);
        repository.save(pr);
    }
}
