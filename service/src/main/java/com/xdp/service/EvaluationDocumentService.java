package com.xdp.service;

import com.xdp.bsr.exception.BsrException;
import com.xdp.command.EvaluationDocumentCommand;
import com.xdp.command.EvaluationDocumentDetailCommand;
import com.xdp.command.EvaluationDocumentDetailCreateCommand;
import com.xdp.dto.*;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.EvaluationDocument;
import com.xdp.model.EvaluationDocumentDetail;
import com.xdp.model.EvaluationType;
import com.xdp.model.VendorSelectionPlan;
import com.xdp.repository.EvaluationDocumentDetailRepository;
import com.xdp.repository.EvaluationDocumentRepository;
import com.xdp.repository.VendorSelectionPlanRepository;
import com.xdp.utils.constant.Constants;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class EvaluationDocumentService extends BaseService<EvaluationDocument, String, EvaluationDocumentRepository> implements Loggable {
    private final StateService stateService;
    private final VspPartService vspPartService;
    private final EvaluationDocumentDetailRepository evaluationDocumentDetailRepository;
    private final EvaluationCriteriaService evaluationCriteriaService;
    private final EvaluationFormService evaluationFormService;

    private final VendorSelectionPlanRepository vendorSelectionPlanRepository;

    public EvaluationDocumentService(EvaluationDocumentRepository repository, StateService stateService, VspPartService vspPartService, EvaluationDocumentDetailRepository evaluationDocumentDetailRepository, EvaluationCriteriaService evaluationCriteriaService, EvaluationFormService evaluationFormService, VendorSelectionPlanRepository vendorSelectionPlanRepository) {
        super(repository);
        this.stateService = stateService;
        this.vspPartService = vspPartService;
        this.evaluationDocumentDetailRepository = evaluationDocumentDetailRepository;
        this.evaluationCriteriaService = evaluationCriteriaService;
        this.evaluationFormService = evaluationFormService;
        this.vendorSelectionPlanRepository = vendorSelectionPlanRepository;
    }

    @Transactional
    public List createEvaluation(Long cid, String uid, List<EvaluationDocumentCommand> command) {
        List<EvaluationDocument> result = new ArrayList<>();
        for (EvaluationDocumentCommand i : command) {
            EvaluationDocument item = EvaluationDocument.builder()
                    .employeeId(i.getEmployeeId())
                    .employeeName(i.getEmployeeName())
                    .vendorCode(i.getVendorCode())
                    .biddingCode(i.getBiddingCode())
                    .type(i.getType())
                    .evaluationId(i.getEvaluationId())
                    .evaluationType(i.getEvaluationType())
                    .evaluationName(i.getEvaluationName())
                    .evaluationMethod(i.getEvaluationMethod())
                    .companyId(cid)
                    .employeeName(i.getEmployeeName())
                    .maxScore(i.getMaxScore())
                    .minScore(i.getMinScore())
                    .createBy(uid)
                    .done(false)
                    .createDate(new Date())
                    .finalEvaluation(i.isFinalEvaluation())
                    .build();
            result.add(item);
        }

        return repository.saveAll(result);
    }

    @Transactional
    public List getEvaluation(Long cid, String uid, EvaluationDocumentCommand command) {
        List<EvaluationDocument> list = repository.findByVendorCodeAndEmployeeIdAndBiddingCodeAndTypeAndStatus
                (command.getVendorCode(), command.getEmployeeId(), command.getBiddingCode(), command.getType(), Constants.ENTITY_ACTIVE);
        if (list.size() == 0) {
            // hàm gọi bộ tiêu chí đánh giá theo phương thức lựa chọn nhà thầu
            // lấy hàm lấy thông tin bên chỗ a Thắng

            List<EvaluationDocumentCommand> listEvaluationTech = new ArrayList<>();
            EvaluationFormDto dto = evaluationFormService.findByBiddingPackage(cid, command.getBiddingCode());
            List<EvaluationDocument> result = new ArrayList<>();
            if (dto.getEvaluationTypes() == null) {
                return new ArrayList<>();
            }
            for (EvaluationType evaluationType : dto.getEvaluationTypes()) {
                List<String> listCheck = List.of("KTTHLCHSDXTC", "DGTHLHSDXTC", "DGTC");
                if (listCheck.contains(evaluationType.getEvaluationCode())) {
                    continue;
                }
                EvaluationDocument item = EvaluationDocument.builder()
                        .employeeId(command.getEmployeeId())
                        .employeeName(command.getEmployeeName())
                        .vendorCode(command.getVendorCode())
                        .biddingCode(command.getBiddingCode())
                        .evaluationId(evaluationType.getId())
                        .evaluationType(evaluationType.getEvaluationCode())
                        .evaluationName(evaluationType.getEvaluationId()) // tạm thời lưu id bên master, a Thắng đang luwu thêm tên
                        .evaluationMethod(evaluationType.getEvaluationMethod())
                        .minScore(evaluationType.getMinScore())
                        .maxScore(evaluationType.getTotalScore())
                        .type("KT")
                        .build();

                EvaluationDocumentCommand cmd = MapperUtils.map(item, EvaluationDocumentCommand.class);
                listEvaluationTech.add(cmd);
            }
            result = createEvaluation(cid, uid, listEvaluationTech);
            return result;
        } else {
            return list;
        }
    }

    @Transactional
    public List<PartQuotationFinanceDto> getEvaluationFinance(Long cid, String uid, EvaluationDocumentCommand command) {
        List<EvaluationDocument> list = repository.findByEmployeeIdAndBiddingCodeAndTypeAndStatus
                (command.getEmployeeId(), command.getBiddingCode(), command.getType(), Constants.ENTITY_ACTIVE);

        List<PartQuotationFinanceDto> listFinance = new ArrayList<>();
        if (list.size() == 0) {
            // hàm gọi bộ tiêu chí đánh giá theo phương thức lựa chọn nhà thầu
            // lấy hàm lấy thông tin bên chỗ a Thắng

            List<EvaluationDocumentCheckDto> listVendor = getByBiddingCode(cid, uid, command.getBiddingCode());
            List<EvaluationDocumentCheckDto> listVendorFilter = new ArrayList<>();
            Integer countDone = 0;
            for (EvaluationDocumentCheckDto item : listVendor) {
                if (item.getStatus().equals("PASS") && item.getIsDone()) {
                    listVendorFilter.add(item);
                }
                if (item.getIsDone()) {
                    countDone++;
                }
            }
            if (countDone < listVendor.size()) {
                throw new BsrException(400, "not evaluate because some vendor do not done evaluation");
            }

            List<EvaluationDocumentCommand> listEvaluationTech = new ArrayList<>();
            Date now = new Date();
            String vendors = "";
            for (EvaluationDocumentCheckDto vendor : listVendorFilter) {
                vendors = vendors + vendor.getVendorCode() + ";";
            }
            EvaluationFormDto dto = evaluationFormService.findByBiddingPackage(cid, command.getBiddingCode());
            for (EvaluationType evaluationType : dto.getEvaluationTypes()) {
                List<String> listCheck = List.of("KTTHLCHSDXTC", "DGTHLHSDXTC", "DGTC");
                if (!listCheck.contains(evaluationType.getEvaluationCode())) {
                    continue;
                }
                PartQuotationFinanceDto partQuotationFinanceDto = new PartQuotationFinanceDto();
                EvaluationDocument item = EvaluationDocument.builder()
                        .employeeId(command.getEmployeeId())
                        .vendorCode(vendors)
                        .biddingCode(command.getBiddingCode())
                        .evaluationType(evaluationType.getId())
                        .evaluationName(evaluationType.getEvaluationId()) // tạm thời lưu id bên master, a Thắng đang luwu thêm tên
                        .evaluationMethod(evaluationType.getEvaluationMethod())
                        .evaluationMethod("method")
                        .type("TC")
                        .build();
                partQuotationFinanceDto.setEvaluationDate(now);
                partQuotationFinanceDto.setStatus(Constants.NEW);
                listFinance.add(partQuotationFinanceDto);

                EvaluationDocumentCommand cmd = MapperUtils.map(item, EvaluationDocumentCommand.class);
                listEvaluationTech.add(cmd);
            }
            createEvaluation(cid, uid, listEvaluationTech);

            return listFinance;

        } else {

            for (EvaluationDocument item : list) {
                PartQuotationFinanceDto dto = new PartQuotationFinanceDto();
                dto.setEvaluationType(item.getEvaluationType());
                List<EvaluationDocumentDetail> check = evaluationDocumentDetailRepository.findByEvaluationDocumentIdAndStatus(item.getId(), Constants.ENTITY_ACTIVE);
                if (check.size() == 0) {
                    dto.setStatus(Constants.NEW);
                } else if (check.size() > 0 && !item.isDone()) {
                    dto.setStatus(Constants.PENDING);
                } else if (check.size() > 0 && !item.isDone()) {
                    dto.setStatus("PASS");
                } else {
                    dto.setStatus(null);
                }
                listFinance.add(dto);
            }
            return listFinance;
        }
    }

    @Transactional
    public List getEvaluationFinal(Long cid, String uid, EvaluationDocumentCommand command) {
        List<EvaluationDocument> list = repository.findByBiddingCodeAndTypeAndFinalEvaluationAndStatus
                (command.getBiddingCode(), "KT", true, Constants.ENTITY_ACTIVE);
        if (list.size() == 0) {
            Optional<VendorSelectionPlan> check = vendorSelectionPlanRepository.findByBiddingPackageCodeAndStatus(command.getBiddingCode(), Constants.ENTITY_ACTIVE);
            List<PartQuotationDto> listQuotation = new ArrayList<>();
            if (check.isEmpty()) {
                return new ArrayList<>();
            }
            listQuotation = vspPartService.getPart(cid, command.getBiddingCode());
            String vendorCodes = "";
            for (PartQuotationDto dto : listQuotation) {
                vendorCodes += dto.getVendorCode() + ";";
            }
            // hàm gọi bộ tiêu chí đánh giá theo phương thức lựa chọn nhà thầu
            // lấy hàm lấy thông tin bên chỗ a Thắng
            command.setType("KT");
            if (command.getType().equals("KT")) {
                List<EvaluationDocumentCommand> listEvaluationTech = new ArrayList<>();
                EvaluationFormDto dto = evaluationFormService.findByBiddingPackage(cid, command.getBiddingCode());
                for (EvaluationType evaluationType : dto.getEvaluationTypes()) {
                    List<String> listCheck = List.of("KTTHLCHSDXTC", "DGTHLHSDXTC", "DGTC");
                    if (listCheck.contains(evaluationType.getEvaluationCode())) {
                        continue;
                    }
                    EvaluationDocument item = EvaluationDocument.builder()
                            .employeeId(command.getEmployeeId())
                            .vendorCode(vendorCodes)
                            .biddingCode(command.getBiddingCode())
                            .evaluationType(evaluationType.getEvaluationCode())
                            .evaluationId(evaluationType.getId()) // tạm thời lưu id bên master, a Thắng đang luwu thêm tên
                            .evaluationName(evaluationType.getEvaluationName()) // tạm thời lưu id bên master, a Thắng đang luwu thêm tên
                            .evaluationMethod(evaluationType.getEvaluationMethod())
                            .type(command.getType())
                            .finalEvaluation(true)
                            .build();

                    EvaluationDocumentCommand cmd = MapperUtils.map(item, EvaluationDocumentCommand.class);
                    listEvaluationTech.add(cmd);
                }
                return createEvaluation(cid, uid, listEvaluationTech);
            } else return new ArrayList<>();
        } else {
            return list;
        }
    }

    @Transactional
    public List createOrUpdateDetail(Long cid, String uid, EvaluationDocumentDetailCreateCommand command, String evaluationDocumentId) {
        Integer canSave = 0;

        Optional<EvaluationDocument> check = repository.findByIdAndStatus(evaluationDocumentId, Constants.ENTITY_ACTIVE);
        if (check.isEmpty()) {
            throw new BsrException(400, "cannot-found");
        }
        if (check.get().isDone()) {
            throw new BsrException(400, "cannot-update");
        }

        EvaluationDocument evaluationDocument = check.get();
        //kiểm tra xem có các tiêu chí k
        List<EvaluationDocumentDetail> listEvaluation = evaluationDocumentDetailRepository.findByEvaluationDocumentIdAndStatus(evaluationDocumentId, Constants.ENTITY_ACTIVE);
        if (evaluationDocument.getType().equals("KT") && !check.get().isDone()) {
            if (listEvaluation.size() == 0) {
                List<EvaluationDocumentDetail> result = new ArrayList<>();
                Long totalScore = 0L;
                Long totalMinScore = 0L;
                Long totalMaxScore = 0L;
                Integer countPass = 0;

                //nếu chưa có thì tạo mới
                for (EvaluationDocumentDetailCommand i : command.getDetails()) {
                    EvaluationDocumentDetail evaluationDocumentDetail = EvaluationDocumentDetail.builder()
                            .evaluationDocumentId(evaluationDocumentId)
                            .pass(i.getPass())
                            .vendorCode(i.getVendorCode())
                            .score(i.getScore())
                            .note(i.getNote())
                            .maxScore(i.getMaxScore())
                            .minScore(i.getMinScore())
                            .evaluationId(i.getEvaluationId())
                            .evaluationCode(i.getEvaluationCode())
                            .companyId(cid)
                            .createBy(uid)
                            .createDate(new Date())
                            .build();
                    //check loại đánh giá là chấm điểm
                    if (check.get().getEvaluationMethod().equals("MARK") && !evaluationDocument.getFinalEvaluation()) {
                        if (i.getScore() == null || i.getMaxScore() == null || i.getMinScore() == null) {
                            throw new BsrException(400, "cannot_save_some_score_is_null");
                        }
                        totalScore += i.getScore();
                        totalMinScore += i.getMinScore();
                        totalMaxScore += i.getMaxScore();
                        canSave++;
                    }
                    //check loại đánh giá là đat/không đạt
                    if (check.get().getEvaluationMethod().equals("PASS_OR_FAIL") && !evaluationDocument.getFinalEvaluation()) {
                        if (i.getPass() == null) {
                            throw new BsrException(400, "pass is null");
                        }
                        if (i.getPass().equals("YES") || i.getPass().equals("NA")) {
                            countPass++;
                            canSave++;
                        } else if (i.getPass().equals("NO")) {
                            canSave++;
                        }
                    }
                    result.add(evaluationDocumentDetail);
                }

                if (check.get().getEvaluationMethod().equals("MARK") && !evaluationDocument.getFinalEvaluation()) {
                    if (totalMinScore <= totalScore && totalScore <= totalMaxScore) {
                        evaluationDocument.setResult("PASS");
                    } else evaluationDocument.setResult("FAIL");
                }
                //check loại đánh giá là đat/không đạt
                if (check.get().getEvaluationMethod().equals("PASS_OR_FAIL") && !evaluationDocument.getFinalEvaluation()) {
                    if (countPass == command.getDetails().size()) {
                        evaluationDocument.setResult("PASS");
                    } else evaluationDocument.setResult("FAIL");
                }
                if (canSave != command.getDetails().size() && !evaluationDocument.getFinalEvaluation()) {
                    throw new BsrException(400, "cannot_save");
                }
                evaluationDocument.setComment(command.getComment());
                repository.save(evaluationDocument);
                return evaluationDocumentDetailRepository.saveAll(result);
            } else {
                Long totalScore = 0L;
                Long totalMinScore = 0L;
                Long totalMaxScore = 0L;
                Integer countPass = 0;
                // nếu đã có thì thực hiện cập nhật lại thông tin
                for (EvaluationDocumentDetailCommand i : command.getDetails()) {
                    for (EvaluationDocumentDetail j : listEvaluation) {
                        if (i.getId() != null && i.getId().equals(j.getId())) {
                            j.setNote(i.getNote());
                            j.setPass(i.getPass());
                            j.setScore(i.getScore());
                            j.setModifiedDate(new Date());
                            j.setUpdateBy(uid);

                            if (check.get().getEvaluationMethod().equals("MARK")) {
                                if (i.getScore() == null || i.getMaxScore() == null || i.getMinScore() == null) {
                                    throw new BsrException(400, "cannot_save_some_score_is_null");
                                }
                                totalScore += i.getScore();
                                totalMinScore += i.getMinScore();
                                totalMaxScore += i.getMaxScore();
                                canSave++;
                            }
                            //check loại đánh giá là đat/không đạt
                            if (check.get().getEvaluationMethod().equals("PASS_OR_FAIL")) {
                                if (i.getPass() == null) {
                                    throw new BsrException(400, "pass is null");
                                }
                                if (i.getPass().equals("YES") || i.getPass().equals("NA")) {
                                    countPass++;
                                    canSave++;
                                } else if (i.getPass().equals("NO")) {
                                    canSave++;
                                }
                            }
                        }

                    }
                }
                if (check.get().getEvaluationMethod().equals("MARK")) {
                    if (totalMinScore <= totalScore && totalScore <= totalMaxScore) {
                        evaluationDocument.setResult("PASS");
                    } else evaluationDocument.setResult("FAIL");
                }
                //check loại đánh giá là đat/không đạt
                if (check.get().getEvaluationMethod().equals("PASS_OR_FAIL")) {
                    if (countPass == command.getDetails().size()) {
                        evaluationDocument.setResult("PASS");
                    } else evaluationDocument.setResult("FAIL");
                }
                if (canSave != command.getDetails().size()) {
                    throw new BsrException(400, "cannot_save");
                }
                evaluationDocument.setComment(command.getComment());
                repository.save(evaluationDocument);
                return evaluationDocumentDetailRepository.saveAll(listEvaluation);
            }
        } else if (evaluationDocument.getType().equals("TC")) {
            if (listEvaluation.size() == 0) {
                List<EvaluationDocumentDetail> result = new ArrayList<>();

                //nếu chưa có thì tạo mới
                for (EvaluationDocumentDetailCommand i : command.getDetails()) {
                    EvaluationDocumentDetail evaluationDocumentDetail = EvaluationDocumentDetail.builder()
                            .evaluationDocumentId(evaluationDocumentId)
                            .pass(i.getPass())
                            .note(i.getNote())
                            .evaluationId(i.getEvaluationId())
                            .evaluationCode(i.getEvaluationCode())
                            .keyFinance(i.getKey())
                            .vendorCode(i.getVendorCode())
                            .value(i.getValue())
                            .companyId(cid)
                            .createBy(uid)
                            .createDate(new Date())
                            .build();
                    //check loại đánh giá là đat/không đạt
                    if (check.get().getEvaluationMethod().equals("PASS_OR_FAIL")) {
                        if (i.getPass() == null) {
                            throw new BsrException(400, "pass is null");
                        }
                        if (i.getPass().equals("YES") || i.getPass().equals("NA")) {
                            canSave++;
                        } else if (i.getPass().equals("NO")) {
                            canSave++;
                        }
                    }
                    result.add(evaluationDocumentDetail);
                }
                if (canSave != command.getDetails().size()) {
                    throw new BsrException(400, "cannot_save");
                }
                return evaluationDocumentDetailRepository.saveAll(result);
            } else {
                // nếu đã có thì thực hiện cập nhật lại thông tin
                for (EvaluationDocumentDetailCommand i : command.getDetails()) {
                    for (EvaluationDocumentDetail j : listEvaluation) {
                        if (i.getId() != null && i.getId().equals(j.getId())) {
                            j.setNote(i.getNote());
                            j.setValue(i.getValue());
                            j.setVendorCode(i.getVendorCode());
                            j.setPass(i.getPass());
                            j.setScore(i.getScore());
                            j.setModifiedDate(new Date());
                            j.setUpdateBy(uid);

                            //check loại đánh giá là đat/không đạt
                            if (check.get().getEvaluationMethod().equals("PASS_OR_FAIL")) {
                                if (i.getPass() == null) {
                                    throw new BsrException(400, "pass is null");
                                }
                                if (i.getPass().equals("YES") || i.getPass().equals("NA")) {
                                    canSave++;
                                } else if (i.getPass().equals("NO")) {
                                    canSave++;
                                }
                            }

                            //@TODO cần cập nhật chỗ a Thắng để tính rank
                            if (check.get().getEvaluationMethod().equals("method")) {
                                if (i.getPass() == null) {
                                    throw new BsrException(400, "pass is null");
                                }
                                if (i.getPass().equals("YES") || i.getPass().equals("NA")) {
                                    canSave++;
                                } else if (i.getPass().equals("NO")) {
                                    canSave++;
                                }
                            }
                        }

                    }
                }
                if (canSave != command.getDetails().size()) {
                    throw new BsrException(400, "cannot_save");
                }
                evaluationDocument.setComment(command.getComment());
                repository.save(evaluationDocument);
                return evaluationDocumentDetailRepository.saveAll(listEvaluation);
            }
        } else {
            throw new BsrException(400, "type not valid");
        }
    }

    @Transactional
    public EvaluationDocumentDetailDto getEvaluationDetail(Long cid, String uid, String evaluationDocumentId) {

        EvaluationDocumentDetailDto dto = new EvaluationDocumentDetailDto();

        Optional<EvaluationDocument> evaluationDocument = repository.findByIdAndStatus(evaluationDocumentId, Constants.ENTITY_ACTIVE);

        if (evaluationDocument.isEmpty()) {
            throw new BsrException(400, "cannot-found");
        }
        dto.setEvaluationType(evaluationDocument.get().getEvaluationType());
        dto.setComment(evaluationDocument.get().getComment());
        if (evaluationDocument.get().getFinalEvaluation()) {
            List<String> vendorCodes = List.of(evaluationDocument.get().getVendorCode().split(";"));
            List<EvaluationDocument> checkCreate = repository.findByEvaluationTypeAndVendorCodeInAndDoneAndStatus(
                    evaluationDocument.get().getEvaluationType(), vendorCodes, true, Constants.ENTITY_ACTIVE);
            if (checkCreate.size() != vendorCodes.size()) {
                throw new BsrException(400, "cannot-evaluation");
            }
        }

        List<EvaluationDocumentDetail> listEvaluation = evaluationDocumentDetailRepository.findByEvaluationDocumentIdAndStatus(evaluationDocumentId, Constants.ENTITY_ACTIVE);
        if (listEvaluation.size() == 0) {

            List<String> vendors = List.of(evaluationDocument.get().getVendorCode().split(";"));
            for (String vendor : vendors) {
                //nếu chưa có thì tạo mới
                // lấy hàm lấy thông tin bên chỗ a Thắng
                Page<EvaluationCriteriaDto> pageDetail = evaluationCriteriaService.filterByEvaluationType(cid, evaluationDocument.get().getEvaluationId(), Pageable.unpaged());

                for (EvaluationCriteriaDto i : pageDetail.getContent()) {
                    EvaluationDocumentDetail evaluationDocumentDetail = EvaluationDocumentDetail.builder()
                            .evaluationDocumentId(evaluationDocumentId)
                            .evaluationId(i.getEvaluationTypeId())
                            .evaluationCode(i.getEvaluationContent())
                            .vendorCode(vendor)
                            .build();

                    if (evaluationDocument.get().getEvaluationMethod().equals("MARK")) {
                        evaluationDocumentDetail.setMaxScore(i.getScore());
                        evaluationDocumentDetail.setMinScore(0);
                    }

                    if (evaluationDocument.get().getEvaluationMethod().equals("PRICE")) {
                        evaluationDocumentDetail.setKeyFinance("key" + i);
                    }
                    listEvaluation.add(evaluationDocumentDetail);
                }
                dto.setDetails(listEvaluation);
            }
        } else {
            dto.setDetails(listEvaluation);
        }
        return dto;
    }

    public EvaluationDocument completeEvaluation(Long cid, String uid, String id) {
        Optional<EvaluationDocument> check = repository.findByIdAndStatus(id, Constants.ENTITY_ACTIVE);
        if (check.isEmpty()) {
            throw new BsrException(400, "cannot found");
        }
        if (check.get().getResult().equals("PASS") || check.get().getResult().equals("FAIL")) {
            check.get().setDone(true);
            repository.save(check.get());
        } else throw new BsrException("cannot complete");
        return check.get();
    }

    public List<EvaluationDocumentCheckDto> getByBiddingCodeTest(Long cid, String uid, String biddingCode) {
        List<EvaluationDocumentCheckDto> result = new ArrayList<>();

//        Optional<EvaluationDocument> evaluationDocumentList = repository.findByBiddingCodeAndStateAndFinalEvaluationAndStatus(biddingCode, "APPROVED", true, Constants.ENTITY_ACTIVE);
//
//        Map<String, List<EvaluationDocument>> check = new HashMap<>();
//        List<String> vendorCodes = List.of(evaluationDocumentList.get().getVendorCode().split(";"));
//
//
//        for (String item : vendorCodes) {
//            if (check.get(item) == null) {
//                check.put(item, List.of(item));
//            } else {
//                List<EvaluationDocument> items = new ArrayList<>();
//                List<EvaluationDocument> itemOld = check.get(item.getVendorCode());
//                items.add(item);
//                items.addAll(itemOld);
//                check.put(item.getVendorCode(), items);
//            }
//        }
//
//        for (String vendorCode : check.keySet()) {
//            EvaluationDocumentCheckDto dto = new EvaluationDocumentCheckDto();
//            Integer countYES = 0;
//            Integer countNO = 0;
//            List<Boolean> done = new ArrayList<>();
//            dto.setVendorCode(vendorCode);
//            dto.setBiddingCode(biddingCode);
//            dto.setStatus("NEW");
//            List<EvaluationDocument> items = check.get(vendorCode);
//            for (EvaluationDocument item : items) {
//                if (item.getResult() == null) {
//                    done.add(item.isDone());
//                    continue;
//                }
//                if (item.getResult().equals("PASS")) {
//                    countYES++;
//                    done.add(item.isDone());
//                }
//                if (item.getResult().equals("FAIL")) {
//                    countNO++;
//                    done.add(item.isDone());
//                }
//            }
//
//            if (done.contains(false)) {
//                dto.setIsDone(false);
//                if (countYES + countNO == 0) {
//                    dto.setStatus("NEW");
//                } else {
//                    dto.setStatus("PENDING");
//                }
//            } else {
//                dto.setIsDone(true);
//                if (countYES == items.size()) {
//                    dto.setStatus("PASS");
//                }
//                if (countNO > 0) {
//                    dto.setStatus("FAIL");
//                }
//            }
//
//            result.add(dto);
//        }

        return result;
    }

    public List<EvaluationDocumentCheckDto> getByBiddingCode(Long cid, String uid, String biddingCode) {
        List<EvaluationDocumentCheckDto> result = new ArrayList<>();
        Map<String, String> idEvaluationDocuments = new HashMap<>();
        Map<String, Integer> idMarks = new HashMap<>();

        Map<String, List<EvaluationDocumentDetail>> check = new HashMap<>();
        List<EvaluationDocument> evaluationDocumentList = repository.findByBiddingCodeAndStateAndFinalEvaluationAndStatus(biddingCode, "APPROVED", true, Constants.ENTITY_ACTIVE);

        if (evaluationDocumentList.isEmpty()) {
            throw new BsrException(400, "cannot-found");
        }

        List<String> vendorCodes = List.of(evaluationDocumentList.get(0).getVendorCode().split(";"));

        for (String item : vendorCodes) {
            if (check.get(item) == null) {
                check.put(item, new ArrayList<>());
            }
        }
        for (EvaluationDocument item : evaluationDocumentList) {
            idEvaluationDocuments.put(item.getId(), item.getEvaluationMethod());
            if (item.getEvaluationMethod().equals("MARK")){
                idMarks.put(item.getId(), 0);
            }
        }

        for (String vendorCode : vendorCodes) {
            EvaluationDocumentCheckDto dto = new EvaluationDocumentCheckDto();
            dto.setVendorCode(vendorCode);
            dto.setBiddingCode(biddingCode);
            dto.setIsDone(true);
            dto.setStatus("PASS");
            List<EvaluationDocumentDetail> checkPass = evaluationDocumentDetailRepository.findByEvaluationDocumentIdInAndVendorCodeAndStatus(idEvaluationDocuments.keySet(), vendorCode, Constants.ENTITY_ACTIVE);

            for (EvaluationDocumentDetail i : checkPass){
                if (i.getPass() != null && i.getPass().equals("NO")){
                    dto.setStatus("FAIL");
                }
                for (String id : idMarks.keySet()){
                    if (i.getEvaluationDocumentId().equals(id)){
                        Integer score = idMarks.get(id);
                        score += i.getScore();
                        idMarks.put(id, score);
                    }
                }
            }

            for(EvaluationDocument i : evaluationDocumentList){
                for (String id : idMarks.keySet()){
                    if (i.getId().equals(id)){
                        Integer score = idMarks.get(id);
                        if (score < i.getMinScore() || score > i.getMaxScore()){
                            dto.setStatus("FAIL");
                        }
                    }
                }
            }
        }

        return result;
    }

    public Set<String> getByListBiddingPass(Long cid, String uid, String biddingCode) {
        Set<String> biddingCodes = new HashSet<>();
        List<EvaluationDocument> check = repository.findByStateAndFinalEvaluationAndStatus("APPROVED", true, Constants.ENTITY_ACTIVE);
        for (EvaluationDocument i : check) {
            biddingCodes.add(i.getBiddingCode());
        }
        return biddingCodes;
    }


    public List<VendorEvaluationDto> getAllByVendor(Long cid, String uid, EvaluationDocumentCommand command, String vendorCode) {
        List<VendorEvaluationDto> result = new ArrayList<>();
        List<EvaluationDocument> evaluationDocumentList = repository.findByBiddingCodeAndEvaluationTypeAndVendorCodeAndTypeAndStatus(command.getBiddingCode(), command.getEvaluationType(), vendorCode, "KT", Constants.ENTITY_ACTIVE);
        if (evaluationDocumentList.size() == 0) {
            return new ArrayList<>();
        } else {
            Map<String, EvaluationDocument> map = new HashMap<>();
            for (EvaluationDocument i : evaluationDocumentList) {
                map.put(i.getId(), i);
            }
            for (String id : map.keySet()) {
                VendorEvaluationDto dto = new VendorEvaluationDto();
                EvaluationDocument evaluationDocument = map.get(id);
                dto.setComment(evaluationDocument.getComment());
                dto.setEmployeeId(evaluationDocument.getEmployeeId());
                dto.setEmployeeName(evaluationDocument.getEmployeeName());
                dto.setEvaluationName(evaluationDocument.getEvaluationName());
                dto.setEvaluation(evaluationDocumentDetailRepository.findByEvaluationDocumentIdAndStatus(id, Constants.ENTITY_ACTIVE));
                result.add(dto);
            }
        }
        return result;
    }

//    public List<VendorEvaluationDto> getAllByVendor(Long cid, String uid, EvaluationDocumentCommand command, String vendorCode) {
//        List<VendorEvaluationDto> result = new ArrayList<>();
//        List<EvaluationDocument> evaluationDocumentList = repository.findByBiddingCodeAndEvaluationTypeAndVendorCodeAndTypeAndStatus(command.getBiddingCode(), command.getEvaluationType(), vendorCode, "KT", Constants.ENTITY_ACTIVE);
//        if (evaluationDocumentList.size() == 0) {
//            return new ArrayList<>();
//        } else {
//            Map<String, EvaluationDocument> map = new HashMap<>();
//            for (EvaluationDocument i : evaluationDocumentList) {
//                map.put(i.getId(), i);
//            }
//            for (String id : map.keySet()) {
//                VendorEvaluationDto dto = new VendorEvaluationDto();
//                EvaluationDocument evaluationDocument = map.get(id);
//                dto.setComment(evaluationDocument.getComment());
//                dto.setEmployeeId(evaluationDocument.getEmployeeId());
//                dto.setEmployeeName(evaluationDocument.getEmployeeName());
//                dto.setEvaluationName(evaluationDocument.getEvaluationName());
//                dto.setEvaluation(evaluationDocumentDetailRepository.findByEvaluationDocumentIdAndStatus(id, Constants.ENTITY_ACTIVE));
//                result.add(dto);
//            }
//        }
//        return result;
//    }

    @Transactional
    public EvaluationDocument changeState(Long cid, String uid, String id, String state) {

        Optional<EvaluationDocument> check = repository.findByIdAndStateIn(id,
                Set.of(Constants.NEW, Constants.PENDING, Constants.APPROVED,
                        Constants.REJECT, Constants.RETRIEVE, Constants.ADJUST));
        if (check.isEmpty()) {
            throw new BsrException("400", "final_evaluation_is_not_existed");
        }
        if (!check.get().getFinalEvaluation()) {
            throw new BsrException("400", "cannot_change_state");
        }
        EvaluationDocument evaluationDocument = check.get();

        boolean states = stateService.checkNextState(Constants.EVALUATION_DOCUMENT, Constants.EVALUATION_DOCUMENT, state);
        if (states) {
            evaluationDocument.setState(state);
        } else {
            throw new BsrException("400", "final_evaluation_cannot_change_state");
        }
        repository.save(evaluationDocument);
        return evaluationDocument;
    }

    public List<String> getAllVendor(Long cid, String uid, String evaluationDocumentId) {
        Optional<EvaluationDocument> evaluationDocument = repository.findByIdAndStatus(evaluationDocumentId, Constants.ENTITY_ACTIVE);

        if (evaluationDocument.isEmpty()) {
            throw new BsrException(400, "cannot-found");
        }
        List<String> vendorCodes = List.of(evaluationDocument.get().getVendorCode().split(";"));
        return vendorCodes;
    }
}
