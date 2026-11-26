package com.xdp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.dto.*;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Constants;
import com.xdp.model.*;
import com.xdp.repository.AttachmentRepo;
import com.xdp.repository.DataProcessAutoCallRepo;
import com.xdp.repository.SupplierEvaluationRepo;
import com.xdp.repository.SupplierPreQualificationFormRepo;
import com.xdp.utils.MapUtils;
import com.xdp.utils.constant.State;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.xdp.utils.constant.BiddingActivities.fromCodeToValue;

@Service
@Transactional
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SupplierPreQualificationFormService {
    SupplierPreQualificationFormRepo supplierPreQualificationFormRepo;
    SupplierEvaluationRepo supplierEvaluationRepo;
    AttachmentService attachmentService;
    AttachmentRepo attachmentRepo;
    WorkflowService workflowService;
    SystemConfigService systemConfigService;
    DataProcessAutoCallRepo dataProcessAutoCallRepo;

    private void checkDuplicateFilename(List<MultipartFile> files) {
        Set<String> seenFilenames = new HashSet<>();
        List<String> duplicateFilenames = new ArrayList<>();
        for (MultipartFile file : files) {
            String filename = file.getOriginalFilename();
            if (!seenFilenames.add(filename)) {
                duplicateFilenames.add(filename);
            }
        }

        if (!duplicateFilenames.isEmpty()) {
            throw new BusinessException("Trùng tên file không được phép: " + String.join(", ", duplicateFilenames));
        }
    }

    public Long create(String jsonData, List<MultipartFile> files, Long cid) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        Long cidPortal = systemConfigService.getSystemConfig(cid, null);
        cid = cidPortal == null ? cid : cidPortal;
        SupplierPreQualificationFormDto request = mapper.readValue(jsonData, SupplierPreQualificationFormDto.class);
        List<Attachment> savedFile = new ArrayList<>();
        if (files != null && !files.isEmpty()) {
            // Check trùng file name
            checkDuplicateFilename(files);

            // thực hiện lưu
            savedFile = attachmentService.save(files);

        }

        Map<String, Attachment> attachmentMap = collectToMap(savedFile, Attachment::getFilename, Function.identity());

        SupplierPreQualificationForm insert = SupplierPreQualificationForm.of(request);

        String certificateJson = null;
        String awardJson = null;
        String financialInformation = mapper.writeValueAsString(request.getFinancialInformation());
        String employeeCompetency = null;
        String technicalCompetency = null;
        String operationalExperience = null;
        String otherJson = null;
        String safetyEvaluation = mapper.writeValueAsString(request.getSafetyEvaluation());

        if (request.getCertificates() != null) {
            for (CertificateDto certificate : request.getCertificates()) {
                if (certificate != null && certificate.getFilename() != null) {
                    Attachment attachment = attachmentMap.get(certificate.getFilename());
                    if (attachment != null) {
                        certificate.setAttachmentId(attachment.getId());
                    }
                    if (attachment == null) {
                        throw new BusinessException("Không tìm thấy file đính kèm cho: " + certificate.getFilename());
                    }
                }
            }
            certificateJson = mapper.writeValueAsString(request.getCertificates());
        }

        if (request.getAwards() != null) {
            for (AwardDto award : request.getAwards()) {
                if (award != null && award.getFilename() != null) {
                    Attachment attachment = attachmentMap.get(award.getFilename());
                    if (attachment != null) {
                        award.setAttachmentId(attachment.getId());
                    }
                    if (attachment == null) {
                        throw new BusinessException("Không tìm thấy file đính kèm cho: " + award.getFilename());
                    }
                }
            }
            awardJson = mapper.writeValueAsString(request.getAwards());
        }

        if (request.getOthers() != null) {
            for (OtherInformationDto other : request.getOthers()) {
                if (other != null && other.getFilename() != null) {
                    Attachment attachment = attachmentMap.get(other.getFilename());
                    if (attachment != null) {
                        other.setAttachmentId(attachment.getId());
                    }
                    if (attachment == null) {
                        throw new BusinessException("Không tìm thấy file đính kèm cho: " + other.getFilename());
                    }
                }
            }
            otherJson = mapper.writeValueAsString(request.getOthers());
        }

        switch (fromCodeToValue(request.getType())) {
            case TC, TVTK, TVKLQS, TVGSQLDA -> {
                ExpConstruction exp = request.getExpConstruction();
                if (exp != null && exp.getProjects() != null) {
                    for (ProjectConstructionDto project : exp.getProjects()) {
                        if (project.getProjectType() == 0 && project.getFilename() != null) {
                            Attachment attachment = attachmentMap.get(project.getFilename());
                            if (attachment != null) {
                                project.setAttachmentId(attachment.getId());
                            }
                            if (attachment == null) {
                                throw new BusinessException("Không tìm thấy file đính kèm cho: " + project.getFilename());
                            }
                        }
                    }
                    operationalExperience = mapper.writeValueAsString(exp);
                }
            }
            case NCCNN -> {
                ExpForeign exp = request.getExpForeign();
                if (exp != null && exp.getProjects() != null) {
                    for (ProjectForeignDto project : exp.getProjects()) {
                        if (project.getFilename() != null) {
                            Attachment attachment = attachmentMap.get(project.getFilename());
                            if (attachment != null) {
                                project.setAttachmentId(attachment.getId());
                            }
                            if (attachment == null) {
                                throw new BusinessException("Không tìm thấy file đính kèm cho: " + project.getFilename());
                            }
                        }
                    }
                    operationalExperience = mapper.writeValueAsString(exp);
                }
            }

            case HHDVPVDADB, DVQLVH -> {
                ExpService exp = request.getExpService();
                if (exp != null && exp.getProjects() != null) {
                    for (ProjectServiceDto project : exp.getProjects()) {
                        if (project.getProjectType() == 0 && project.getFilename() != null) {
                            Attachment attachment = attachmentMap.get(project.getFilename());
                            if (attachment != null) {
                                project.setAttachmentId(attachment.getId());
                            }
                            if (attachment == null) {
                                throw new BusinessException("Không tìm thấy file đính kèm cho: " + project.getFilename());
                            }
                        }
                    }
                    operationalExperience = mapper.writeValueAsString(exp);
                }
            }
            case NCCBH -> {
                ExpInsurance exp = request.getExpInsurance();
                if (exp != null && exp.getProjects() != null) {
                    for (ProjectInsuranceDto project : exp.getProjects()) {
                        if (project.getFilename() != null) {
                            Attachment attachment = attachmentMap.get(project.getFilename());
                            if (attachment != null) {
                                project.setAttachmentId(attachment.getId());
                            }
                            if (attachment == null) {
                                throw new BusinessException("Không tìm thấy file đính kèm cho: " + project.getFilename());
                            }
                        }
                    }
                    operationalExperience = mapper.writeValueAsString(exp);
                }
            }
        }
        employeeCompetency = switch (fromCodeToValue(request.getType())) {
            case TC, TVTK, TVKLQS, TVGSQLDA, HHDVPVDADB -> mapper.writeValueAsString(request.getEmployeeCompetency1());
            case DVQLVH, NCCBH -> mapper.writeValueAsString(request.getEmployeeCompetency2());
            default -> employeeCompetency;
        };

        switch (fromCodeToValue(request.getType())) {
            case TC -> {
                List<EquipmentDto> equipments = request.getEquipments();
                if (equipments != null) {
                    for (EquipmentDto equipment : equipments) {
                        if (equipment.getFilename() != null) {
                            Attachment attachment = attachmentMap.get(equipment.getFilename());
                            if (attachment != null) {
                                equipment.setAttachmentId(attachment.getId());
                            }
                        }
                    }
                    technicalCompetency = mapper.writeValueAsString(equipments);
                }
            }
            case DVQLVH -> technicalCompetency = mapper.writeValueAsString(request.getSupports());
        }

        insert.setCertificates(certificateJson);
        insert.setAwards(awardJson);
        insert.setFinancialStatement(financialInformation);
        insert.setOperationalExperience(operationalExperience);
        insert.setEmployeeCompetency(employeeCompetency);
        insert.setTechnicalCompetency(technicalCompetency);
        insert.setSafetyEvaluation(safetyEvaluation);
        insert.setOthers(otherJson);
        insert.setCompanyId(cid);
        insert.setItemCatalog(com.xdp.model.PriceBank.ITEM_CATALOG_V2); // portal chọn hàng từ danh mục MD mới (/public/item-catalog)
        insert.setState(State.EVALUATION.getCode());
        insert = supplierPreQualificationFormRepo.save(insert);

//        insert = (SupplierPreQualificationForm) workflowService.startRequest(insert, cid, "sy", SupplierPreQualificationForm.class.getSimpleName(), null, "vendor_qualification_evaluate", insert.getName(), "vi");
//        insert.setState(State.PENDING.getCode());
//        insert = supplierPreQualificationFormRepo.save(insert);

        for (Attachment file : savedFile) {
            file.setRefId(insert.getId());
        }
        attachmentRepo.saveAll(savedFile);
        return insert.getId();
    }

    public Page<SupplierPreQualificationFormDto> filter(Map<String, Object> request, Long cid, Pageable pageable) {
        String search = request.get("search") != null ? request.get("search").toString() : null;
        String taxNumber = request.get("taxNumber") != null ? request.get("taxNumber").toString() : null;
        String state = request.get("state") != null ? request.get("state").toString() : null;
        return supplierPreQualificationFormRepo.filter(cid,search, taxNumber, state, pageable).map(SupplierPreQualificationForm::toDto);
    }

    public SupplierPreQualificationFormDto changeState(Map<String, Object> payload) {
        return null;
//        Short newStateCode = com.xdp.lib.utils.MapUtils.getShort(payload, "state");
//        Long id = com.xdp.lib.utils.MapUtils.getLong(payload, "id");
//
//        if (newStateCode == null) {
//            throw new BusinessException("State must be provided");
//        }
//        SupplierPreQualificationForm exits = supplierPreQualificationFormRepo.findById(id).orElseThrow(() -> new BusinessException("form-not-found"));
//        State newState = State.fromCodeToValue(newStateCode);
//        State currentState = exits.getState();
//        String messageValidate = validateStateTransition(currentState, newState);
//        if (!Objects.isNull(messageValidate)) {
//            throw new BusinessException(messageValidate);
//        }
//        exits.setState(newState);
//        return SupplierPreQualificationForm.toDto(supplierPreQualificationFormRepo.save(exits));
    }

    // Hàm kiểm tra chuyển trạng thái hợp lệ
//    public String validateStateTransition(State currentState, State newState) {
//        return switch (currentState) {
//            case PENDING -> {
//                if (newState == State.APPROVED || newState == State.CLARIFICATION || newState == State.REJECT) {
//                    yield null;
//                }
//                yield "Trạng thái 'Chờ phê duyệt' chỉ có thể chuyển sang 'Phê duyệt', 'Yêu cầu làm rõ hồ sơ' hoặc 'Từ chối'";
//            }
//
//            case CLARIFICATION -> {
//                if (newState == State.APPROVED || newState == State.REJECT) {
//                    yield null;
//                }
//                yield "Trạng thái 'Yêu cầu làm rõ hồ sơ' chỉ có thể chuyển sang 'Phê duyệt' hoặc 'Từ chối'";
//            }
//
//            case APPROVED -> "Hồ sơ đã được phê duyệt, không thể phê duyệt lại.";
//
//            case REJECT -> "Hồ sơ đã bị từ chối, không thể thay đổi trạng thái.";
//        };
//    }


    public SupplierPreQualificationFormDto getDetailById(Long id) throws JsonProcessingException {
        SupplierPreQualificationForm exist = supplierPreQualificationFormRepo.findById(id)
                .orElseThrow(() -> new BusinessException("form-not-found"));
        ObjectMapper mapper = new ObjectMapper();

        SupplierPreQualificationFormDto result = SupplierPreQualificationForm.toDto(exist);

        if (StringUtils.isNotBlank(exist.getCertificates())) {
            List<CertificateDto> certificates = mapper.readValue(exist.getCertificates(), mapper.getTypeFactory().constructCollectionType(List.class, CertificateDto.class));
            result.setCertificates(certificates);
        }
        if (StringUtils.isNotBlank(exist.getAwards())) {
            List<AwardDto> awards = mapper.readValue(exist.getAwards(), mapper.getTypeFactory().constructCollectionType(List.class, AwardDto.class));
            result.setAwards(awards);
        }

        if (StringUtils.isNotBlank(exist.getFinancialStatement())) {
            FinancialInformationDto financialInformation = mapper.readValue(exist.getFinancialStatement(), FinancialInformationDto.class);
            result.setFinancialInformation(financialInformation);
        }

        switch (exist.getType()) {
            case TC, TVTK, TVKLQS, TVGSQLDA:
                ExpConstruction expConstruction = MapUtils.convertMapToClass(exist.getOperationalExperience(), ExpConstruction.class);
                result.setExpConstruction(expConstruction);
                break;
            case NCCNN:
                ExpForeign expForeign = MapUtils.convertMapToClass(exist.getOperationalExperience(), ExpForeign.class);
                result.setExpForeign(expForeign);
                break;
            case HHDVPVDADB, DVQLVH:
                ExpService expService = MapUtils.convertMapToClass(exist.getOperationalExperience(), ExpService.class);
                result.setExpService(expService);
                break;
            case NCCBH:
                ExpInsurance expInsurance = MapUtils.convertMapToClass(exist.getOperationalExperience(), ExpInsurance.class);
                result.setExpInsurance(expInsurance);
                break;
            default:
                throw new BusinessException("type-not-true");
        }

        switch (exist.getType()) {
            case TC, TVTK, TVKLQS, TVGSQLDA, HHDVPVDADB -> {
                EmployeeCompetency1Dto employeeCompetency1 = MapUtils.convertMapToClass(exist.getEmployeeCompetency(), EmployeeCompetency1Dto.class);
                result.setEmployeeCompetency1(employeeCompetency1);
            }
            case DVQLVH, NCCBH -> {
                EmployeeCompetency2Dto employeeCompetency2 = MapUtils.convertMapToClass(exist.getEmployeeCompetency(), EmployeeCompetency2Dto.class);
                result.setEmployeeCompetency2(employeeCompetency2);
            }

        }
        ;

        switch (exist.getType()) {
            case TC -> {
                if (StringUtils.isNotBlank(exist.getTechnicalCompetency())) {
                    List<EquipmentDto> equipments = mapper.readValue(exist.getTechnicalCompetency(), mapper.getTypeFactory().constructCollectionType(List.class, EquipmentDto.class));
                    result.setEquipments(equipments);
                }

            }
            case DVQLVH -> {
                if (StringUtils.isNotBlank(exist.getTechnicalCompetency())) {
                    List<SupportSoftwareDto> supports = mapper.readValue(exist.getTechnicalCompetency(), mapper.getTypeFactory().constructCollectionType(List.class, SupportSoftwareDto.class));
                    result.setSupports(supports);
                }

            }
        }

        if (StringUtils.isNotBlank(exist.getSafetyEvaluation())) {
            List<SafetyEvaluationDto> safetyEvaluation = mapper.readValue(exist.getSafetyEvaluation(), mapper.getTypeFactory().constructCollectionType(List.class, SafetyEvaluationDto.class));
            result.setSafetyEvaluation(safetyEvaluation);
        }

        if (StringUtils.isNotBlank(exist.getOthers())) {
            List<OtherInformationDto> others = mapper.readValue(exist.getOthers(), mapper.getTypeFactory().constructCollectionType(List.class, OtherInformationDto.class));
            result.setOthers(others);
        }
        result.buildConfigWorkflow();
        return result;
    }

    public static <T, K, V> Map<K, V> collectToMap(List<T> items,
                                                   Function<T, K> keyMapper,
                                                   Function<T, V> valueMapper) {
        return items.stream()
                .collect(Collectors.toMap(
                        keyMapper,
                        valueMapper
                ));
    }


    @Transactional
    public List<SupplierEvaluationDto> supplierEvaluation(Long companyId, String userId, Long id, List<SupplierEvaluationDto> request) {
        // Tìm vendor
        SupplierPreQualificationForm supplier = supplierPreQualificationFormRepo.findById(id)
                .orElseThrow(() -> new BusinessException("not-found-vendor-id: " + id));
        if (Objects.isNull(supplier.getProcessInstanceId())){
            supplier.setState(State.EVALUATION.getCode());
            supplierPreQualificationFormRepo.save(supplier);
            String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                    SupplierPreQualificationForm.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
            Map<String, Object> variables = com.xdp.utils.MapUtils.processMapperData(JsonObject.mapFrom(supplier).getMap());
            workflowService.startRequest(RequestContext.of(companyId, userId), supplier.getId(), entityName, entityName, supplier.getName(), variables);

        }
        // Lấy danh sách đánh giá hiện có từ DB
        List<SupplierEvaluation> existingEvaluations = supplierEvaluationRepo.findBySupplierPQFId(id);

        // Tạo map từ ID của đánh giá hiện có để kiểm tra nhanh
        Map<Long, SupplierEvaluation> existingEvaluationMap = existingEvaluations.stream()
                .collect(Collectors.toMap(SupplierEvaluation::getId, e -> e));

        // Danh sách mới sau khi xử lý
        List<SupplierEvaluation> updatedEvaluations = new ArrayList<>();

        boolean evaluationStatus = true;

        for (SupplierEvaluationDto dto : request) {
            if (Objects.isNull(dto.getScore())) {
                evaluationStatus = false;
            }
            if (dto.getId() != null && existingEvaluationMap.containsKey(dto.getId())) {
                // 1. Cập nhật nếu ID tồn tại trong DB
                SupplierEvaluation evaluation = existingEvaluationMap.get(dto.getId());
                evaluation.setScore(dto.getScore());
                evaluation.setResult(dto.getResult());
                updatedEvaluations.add(evaluation);
            } else {
                // 2. Thêm mới nếu không có ID
                SupplierEvaluation newEvaluation = SupplierEvaluation.of(companyId, userId, dto);
                updatedEvaluations.add(newEvaluation);
            }
        }

//        // 3. Xóa các đánh giá không có trong request
//        Set<Long> requestIds = request.stream().map(SupplierEvaluationDto::getId).collect(Collectors.toSet());
//        List<SupplierEvaluation> toDelete = existingEvaluations.stream()
//                .filter(e -> !requestIds.contains(e.getId()))
//                .toList();
//        supplierEvaluationRepo.deleteAll(toDelete);

        // Lưu các thay đổi
        supplier.setEvaluationStatus(evaluationStatus);
        supplierPreQualificationFormRepo.save(supplier);
        List<SupplierEvaluation> savedEvaluations = supplierEvaluationRepo.saveAll(updatedEvaluations);

        // Chuyển đổi kết quả về DTO và trả về
        return savedEvaluations.stream().map(SupplierEvaluation::toDTO).collect(Collectors.toList());
    }

    public List<SupplierEvaluationDto> getSupplierEvaluation(Long companyId, String userId, Long supplierPQFId) {
        List<SupplierEvaluation> existingEvaluations = supplierEvaluationRepo.findBySupplierPQFId(supplierPQFId);
        return existingEvaluations.stream().map(SupplierEvaluation::toDTO).collect(Collectors.toList());

    }

    //WorkFlowProcess
    public void syncWaiting(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, State.AWAITING_APPROVAL.getCode(), req); //
    }

    public void syncReject(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, State.REJECT.getCode(), req); // từ chối
    }

    public void syncApprove(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, State.APPROVED.getCode(), req); // 3 phê duyệt
    }

    public void syncEvaluation(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, State.EVALUATION.getCode(), req); // 3 phê duyệt
    }

    public void syncStage(Long cid, String uid, String stage, Map<String, Object> req) {
        if (req.get("rootId") == null) {
            throw new BusinessException("RootId không tồn tại");
        }
        SupplierPreQualificationForm pr = supplierPreQualificationFormRepo.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("rootId").toString())).orElse(new SupplierPreQualificationForm());
        if (pr.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setState(stage);
        supplierPreQualificationFormRepo.save(pr);
    }

    public void checkLogError(String data, String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }

}
