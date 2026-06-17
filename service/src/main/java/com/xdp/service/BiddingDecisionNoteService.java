package com.xdp.service;

import com.google.gson.Gson;
import com.xdp.command.BiddingDecisionNoteCommand;
import com.xdp.command.BiddingDecisionNotePatchUpdateCommand;
import com.xdp.dto.BiddingDecisionNoteDto;
import com.xdp.dto.BiddingDecisionNoteListDto;
import com.xdp.event.AsyncChangeStateEvent;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Constants;

import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.*;
import com.xdp.repository.BiddingDecisionNoteRepository;
import com.xdp.repository.BiddingPackageItemRepository;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.DataProcessAutoCallRepo;
import com.xdp.utils.MapUtils;
import com.xdp.utils.StringFormat;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.*;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class BiddingDecisionNoteService extends BaseService<BiddingDecisionNote, Long, BiddingDecisionNoteRepository>  {
    private final BiddingPackageRepository biddingPackageRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;

    private final WorkflowService workflowService;
    private final BiddingPackageItemRepository biddingPackageItemRepository;

    final HashMap<String, String> CODE_PREFIX = new HashMap<String, String>(){{
        put("HARD_CANCEL", "QĐHUYTHAU_");
        put("SOFT_CANCEL", "QĐĐTL_");
    }};

    public BiddingDecisionNoteService(BiddingDecisionNoteRepository repository,
                                      BiddingPackageRepository biddingPackageRepository, ApplicationEventPublisher applicationEventPublisher, DataProcessAutoCallRepo dataProcessAutoCallRepo, WorkflowService workflowService, BiddingPackageItemRepository biddingPackageItemRepository) {
        super(repository);
        this.biddingPackageRepository = biddingPackageRepository;
        this.applicationEventPublisher = applicationEventPublisher;
        this.dataProcessAutoCallRepo = dataProcessAutoCallRepo;
        this.workflowService = workflowService;
        this.biddingPackageItemRepository = biddingPackageItemRepository;
    }

    //@Transactional(readOnly = true)
    public Page<BiddingDecisionNoteListDto> filter(Long companyId, String userId, Pageable pageable) throws ParseException {
        Page<BiddingDecisionNote> paged;
        List<BiddingDecisionNoteListDto> dto;
        Instant from = null;
        Instant to = null;
        paged = repository.filter(companyId, null, null, null, null, from, 1, to, 1, pageable);
        dto = MapperUtils.map(paged.getContent(), BiddingDecisionNoteListDto.class);
        return new PageImpl<>(dto, pageable, paged.getTotalElements());
    }

    private String genericCode(Long companyId, String type) {
        BiddingDecisionNote biddingDecisionNote = repository.findTopByCompanyIdAndTypeAndStatusOrderByCreateDateDesc(companyId, type, Constants.ENTITY_ACTIVE);
        Integer numb = 1;
        if (biddingDecisionNote != null && biddingDecisionNote.getCode() != null) {
            numb = Integer.valueOf(biddingDecisionNote.getCode().split("_")[1]);
            numb += 1;
        }
        return String.format("%s%03d", CODE_PREFIX.get(type), numb);
    }

    @Transactional
    public BiddingDecisionNoteDto create(Long companyId, String actorId, BiddingDecisionNoteCommand command) throws Exception {
        BiddingDecisionNote biddingDecisionNote = MapperUtils.map(command, BiddingDecisionNote.class);

        BiddingPackage biddingPackage = biddingPackageRepository.findByCompanyIdAndCodeAndStatus(companyId,
                command.getBiddingPackageCode(), Constants.ENTITY_ACTIVE).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        if (biddingPackage.getCurrentPartCodes() == null) {
            throw new BusinessException(BusinessCode.package_not_part_for_cancel);
        }

        // nếu số phần hủy ko nằm trong số phần còn lại
        if (!command.isCancelFull()) {
            List<String> currentPartCodes = StringFormat.parsToList(biddingPackage.getCurrentPartCodes(), ";");
            if (! new HashSet<>(currentPartCodes).containsAll(command.getPartNumbers())) {
                throw new BusinessException(BusinessCode.part_not_exist_in_package_or_duplicate_cancel);
            }
        }

        // kiểm tra, nếu đã có biên bản đang ở các trạng thái available khác thì ko cho tạo mới
        List<String> availableStates = new ArrayList<>(List.of(
                BiddingDecisionNoteStateEnum.NEW.getValue(),
                BiddingDecisionNoteStateEnum.RECALL.getValue(),
                BiddingDecisionNoteStateEnum.PENDING.getValue()));

        // nếu là hủy toàn bộ: thì chỉ đc tạo 1 lần
//        if (command.isCancelFull()) {
//            availableStates.add(BiddingDecisionNoteStateEnum.APPROVED.getValue());
//        }

        // nếu là hủy 1 phần: cho phép tạo nhiều lần, dựa vào số phần còn lại

        Boolean exist = repository.existsByCompanyIdAndBiddingPackageCodeAndTypeAndStateInAndStatus(companyId,
                biddingDecisionNote.getBiddingPackageCode(), biddingDecisionNote.getType(), availableStates, Constants.ENTITY_ACTIVE);

        if (exist) {
            throw new BusinessException(BusinessCode.decision_note_state_not_available_or_duplicated);
        }

        biddingDecisionNote.setCode(genericCode(companyId, command.getType()));
        biddingDecisionNote.setDecisions(new Gson().toJson(command.getDecisions()));
        biddingDecisionNote.setChangeContent(new Gson().toJson(command.getChangeContent()));
        biddingDecisionNote.setState(BiddingDecisionNoteStateEnum.NEW.getValue());
        biddingDecisionNote.setCompanyId(companyId);
        biddingDecisionNote.setCreateBy(actorId);
        biddingDecisionNote.setUpdateBy(actorId);
        biddingDecisionNote.setBdnState(BiddingDecisionNoteStateEnum.NEW.getValue());

        if (command.getPartNumbers() != null) {
            String partNumbers = StringFormat.convertToString(command.getPartNumbers(), ";");
            biddingDecisionNote.setPartNumbers(partNumbers);
        }
        biddingDecisionNote = repository.save(biddingDecisionNote);
        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                BiddingDecisionNote.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(biddingDecisionNote).getMap());
        workflowService.startRequest(RequestContext.of(companyId, actorId), biddingDecisionNote.getId(), entityName, entityName, biddingDecisionNote.getBiddingPackageName(), variables);

        return MapperUtils.map(biddingDecisionNote, BiddingDecisionNoteDto.class);
    }

    @Transactional
    public BiddingDecisionNoteDto update(Long companyId, String actorId, Long id, BiddingDecisionNoteCommand command) {
        BiddingDecisionNote biddingDecisionNote = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        BiddingPackage biddingPackage = biddingPackageRepository.findByCompanyIdAndCodeAndStatus(companyId,
                command.getBiddingPackageCode(), Constants.ENTITY_ACTIVE).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        // nếu số phần hủy ko nằm trong số phần còn lại
        if (!command.isCancelFull()) {
            List<String> currentPartCodes = StringFormat.parsToList(biddingPackage.getCurrentPartCodes(), ";");
            if (! new HashSet<>(currentPartCodes).containsAll(command.getPartNumbers())) {
                throw new BusinessException(BusinessCode.part_not_exist_in_package_or_duplicate_cancel);
            }
        }

        biddingDecisionNote.setDecisions(new Gson().toJson(command.getDecisions()));
        biddingDecisionNote.setChangeContent(new Gson().toJson(command.getChangeContent()));
        biddingDecisionNote.setPropose(command.getPropose());
        biddingDecisionNote.setReason(command.getReason());

        biddingDecisionNote.setBasedOn(command.getBasedOn());
        biddingDecisionNote.setEvaluationResult(command.getEvaluationResult());
        biddingDecisionNote.setSuggest(command.getSuggest());

        if (command.getPartNumbers() != null) {
            String partNumbers = StringFormat.convertToString(command.getPartNumbers(), ";");
            biddingDecisionNote.setPartNumbers(partNumbers);

        } else {
            biddingDecisionNote.setPartNumbers(null);
        }

        biddingDecisionNote = repository.save(biddingDecisionNote);

        return MapperUtils.map(biddingDecisionNote, BiddingDecisionNoteDto.class);
    }

    @Transactional
    public BiddingDecisionNoteDto detail(Long companyId, String actorId, Long id) {
        BiddingDecisionNote biddingDecisionNote = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));
        BiddingDecisionNoteDto biddingDecisionNoteDto = MapperUtils.map(biddingDecisionNote, BiddingDecisionNoteDto.class);
        biddingDecisionNoteDto.buildConfigWorkflow();
        return biddingDecisionNoteDto;
    }

    @Transactional
    public BiddingDecisionNote changeState(Long companyId, String actorId, Long id, String state) {
        BiddingDecisionNote biddingDecisionNote = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));
        //@@@FIXME: check state
        biddingDecisionNote.setState(state);
        biddingDecisionNote = repository.save(biddingDecisionNote);

        // thực hiện cập nhật hủy 1 phần, 2 phần, hủy toàn phần
        if (Objects.equals(state, BiddingDecisionNoteStateEnum.APPROVED.getValue())) {
            List<String> partCodes = StringFormat.parsToList(biddingDecisionNote.getPartNumbers(), ";");

            StaticContextAccessor.getBean(BiddingPackageService.class).cancelPartOf(companyId, actorId,
                    biddingDecisionNote.getBiddingPackageCode(), partCodes);

            // thực hiện hủy toàn bộ các tài liệu liên quan gói thầu
            StaticContextAccessor.getBean(BiddingPackageService.class).cancelObjectRelationNotCompletedYet(companyId,
                    biddingDecisionNote.getBiddingPackageCode());
        }

        BiddingDecisionNote finalBiddingDecisionNote = biddingDecisionNote;
        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", BiddingDecisionNote.class.getSimpleName());
            put("refId", id);
            put("state", state);
            put("executedPerson", finalBiddingDecisionNote.getCreateBy());
            put("executedAt", Instant.now());
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, companyId, 0, "AsyncChangeStateEvent", changeCmd));

        return biddingDecisionNote;
    }

    public void handleEOffice(Long companyId, Long id, EOStateEnum state, String reason) {
        BiddingDecisionNote biddingDecisionNote = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        String nexState = null;
        if (state == EOStateEnum.APPROVED) {
            nexState = BiddingDecisionNoteStateEnum.APPROVED.getValue();

        } else if (state == EOStateEnum.REJECTED) {
            nexState = BiddingDecisionNoteStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.CANCELED) {
            nexState = BiddingDecisionNoteStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.SIGNING) {
            nexState = BiddingDecisionNoteStateEnum.PENDING.getValue();

        } else if (state == EOStateEnum.RETURNED) {
            nexState = BiddingDecisionNoteStateEnum.REJECTED.getValue();

        } else if (state == EOStateEnum.DRAFT) {
            nexState = BiddingDecisionNoteStateEnum.RECALL.getValue();

        } else {
            // nexState = null;
        }
        if (nexState != null) {
            changeState(companyId, null, biddingDecisionNote.getId(), nexState);
        }
    }

    @Transactional
    public BiddingDecisionNoteDto patchUpdate(Long companyId, String actorId, Long id, BiddingDecisionNotePatchUpdateCommand command) {
        BiddingDecisionNote biddingDecisionNote = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        if (command.getSentEmailVendors() != null) {
            String sentEmailVendors = StringFormat.convertToString(command.getSentEmailVendors(), ";");
            biddingDecisionNote.setSentEmailVendors(sentEmailVendors);

        } else {
            biddingDecisionNote.setSentEmailVendors(null);
        }

        biddingDecisionNote = repository.save(biddingDecisionNote);

        return MapperUtils.map(biddingDecisionNote, BiddingDecisionNoteDto.class);
    }

    public void syncWaiting( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementPlanStateEnum.PENDING.getValue() , req); // 2 chờ phê duyệt
    }

    public void syncReject( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementPlanStateEnum.REJECT.getValue(), req); // từ chối
    }

    public void syncCancel( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , com.xdp.utils.constant.Constants.CANCELED, req); // từ chối
    }

    public void syncApprove( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementPlanStateEnum.APPROVED.getValue() , req); // 3 phê duyệt
    }

    public void syncStage(Long cid , String uid , String stage , Map<String , Object> req) {
        if(req.get("processInstanceId") == null){
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        var pr = repository.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new BiddingDecisionNote());
        if(pr.isNew()){
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        if(com.xdp.utils.constant.Constants.APPROVED.equalsIgnoreCase(stage)) {
            // Lấy thông tin BiddingPackage và cập nhật nếu không tồn tại
            BiddingPackage biddingPackage = biddingPackageRepository.findByCode(pr.getBiddingPackageCode())
                    .orElseThrow(() -> new BusinessException("Bidding package code not found with code: " + pr.getBiddingPackageCode()));

            // Xử lý trạng thái của BiddingPackage dựa trên loại quyết định
            if (BiddingDecisionNoteTypeEnum.HARD_CANCEL.getValue().equalsIgnoreCase(pr.getType())) {
                biddingPackage.setState(BiddingPackageEnum.CANCEL.getValue());
            } else if (BiddingDecisionNoteTypeEnum.SOFT_CANCEL.getValue().equalsIgnoreCase(pr.getType())) {//SOFT CANCEL thi huy moi HHDV ben trong
                biddingPackage.setState(BiddingPackageEnum.CANCEL_RE_BIDDING.getValue());
                // Cập nhật trạng thái của BiddingPackageItems bằng một truy vấn duy nhất
                List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.findByBiddingPackageCodeAndStatus(biddingPackage.getCode(), Constants.ENTITY_ACTIVE);
                for(BiddingPackageItem biddingPackageItem : biddingPackageItems){
                    biddingPackageItem.setStatus(Constants.ENTITY_INACTIVE);
                }
                biddingPackageItemRepository.saveAll(biddingPackageItems);
            }

            // Lưu trạng thái của BiddingPackage
            biddingPackageRepository.save(biddingPackage);
        }


        pr.setBdnState(stage);
        repository.save(pr);
    }

    public void checkLogError(String data , String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }
}
