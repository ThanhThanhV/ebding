package com.xdp.service;

import com.xdp.command.*;
import com.xdp.dto.*;
import com.xdp.ebiddinglib.utils.enums.BiddingTypeEnum;
import com.xdp.ebiddinglib.utils.enums.VendorSelectionMethodEnum;
import com.xdp.event.AsyncChangeStateEvent;
import com.xdp.event.AsyncCompleteAndCreateCheckListEvent;
import com.xdp.event.AsyncUpdateCheckListEvent;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.EvaluationType;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

import static com.xdp.utils.constant.BusinessCode.cannot_find_history_evaluation;

@Service
public class EvaluationDocumentService extends BaseService<EvaluationDocument, String, EvaluationDocumentRepository> {
    private final StateService stateService;
    private final VspPartService vspPartService;
    private final EvaluationDocumentDetailRepository evaluationDocumentDetailRepository;
    private final EvaluationCriteriaService evaluationCriteriaService;
    private final EvaluationFormService evaluationFormService;
    private final BiddingPackageService biddingPackageService;
    private final BiddingPackageRepository biddingPackageRepository;
    private final VendorSelectionPlanService vendorSelectionPlanService;
    private final HandleSituationLetterService handleSituationLetterService;
    private final BidsOpenReportService bidsOpenReportService;
    private final BiddingPackageVendorService biddingPackageVendorService;
    private final PolicyAndDeployService policyAndDeployService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final BpPartService bpPartService;
    private final PushToSap request;

    private final EbiddingMdShareService ebiddingMdShareService;

    private final EvaluationDocumentProcessRepository evaluationDocumentProcessRepository;

    private final BiddingPackageVendorRepository biddingPackageVendorRepository;

    @Value("${nspace.service.bsrMasterData.url:nothing}")
    public String MDServiceURL;
    @Value("${nspace.service.bsrMasterData.key::nothing}}")
    public String MDServiceKey;

    public EvaluationDocumentService(EvaluationDocumentRepository repository, StateService stateService,
                                     VspPartService vspPartService, EvaluationDocumentDetailRepository evaluationDocumentDetailRepository,
                                     EvaluationCriteriaService evaluationCriteriaService, EvaluationFormService evaluationFormService,
                                     BiddingPackageService biddingPackageService, BiddingPackageRepository biddingPackageRepository,
                                     VendorSelectionPlanService vendorSelectionPlanService, HandleSituationLetterService handleSituationLetterService,
                                     BidsOpenReportService bidsOpenReportService, BiddingPackageVendorService biddingPackageVendorService,
                                     PolicyAndDeployService policyAndDeployService, ApplicationEventPublisher applicationEventPublisher,
                                     BpPartService bpPartService, PushToSap request,
                                     EbiddingMdShareService ebiddingMdShareService,

                                     EvaluationDocumentProcessRepository evaluationDocumentProcessRepository, BiddingPackageVendorRepository biddingPackageVendorRepository) {
        super(repository);
        this.stateService = stateService;
        this.vspPartService = vspPartService;
        this.evaluationDocumentDetailRepository = evaluationDocumentDetailRepository;
        this.evaluationCriteriaService = evaluationCriteriaService;
        this.evaluationFormService = evaluationFormService;
        this.biddingPackageService = biddingPackageService;
        this.biddingPackageRepository = biddingPackageRepository;
        this.vendorSelectionPlanService = vendorSelectionPlanService;
        this.handleSituationLetterService = handleSituationLetterService;
        this.bidsOpenReportService = bidsOpenReportService;
        this.biddingPackageVendorService = biddingPackageVendorService;
        this.policyAndDeployService = policyAndDeployService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.bpPartService = bpPartService;
        this.request = request;
        this.ebiddingMdShareService = ebiddingMdShareService;

        this.evaluationDocumentProcessRepository = evaluationDocumentProcessRepository;
        this.biddingPackageVendorRepository = biddingPackageVendorRepository;
    }

    @Transactional
    public List<EvaluationDocument> createEvaluation(Long cid, String uid, List<EvaluationDocumentCommand> command) {
        List<EvaluationDocument> result = new ArrayList<>();
        for (EvaluationDocumentCommand i : command) {
            EvaluationDocument item = EvaluationDocument.builder()
                    .employeeId(i.getEmployeeId())
                    .employeeName(i.getEmployeeName())
                    .vendorCode(i.getVendorCode())
                    .vendorName(i.getVendorName())
                    .vendorShortName(i.getVendorShortName())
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
                    .quotationPrice(i.getQuotationPrice())
                    .createDate(Instant.now())
                    .finalEvaluation(i.isFinalEvaluation())
                    .partCode(i.getPartCode())
                    .quotationPrice(i.getQuotationPrice())
                    .state("NEW")
                    .groupEvaluation(i.getGroupEvaluation())
                    .reOffer(i.getReOffer())
                    .salePrice(i.getSalePrice())
                    .task(i.getTask())
                    .numberEva(i.getNumberEva() == null ? 1 : i.getNumberEva())
                    .active(true)
                    .splitPart(i.getSplitPart())
                    .isChange(i.getIsChange())
                    .build();
            result.add(item);
        }
        // update state of vendor in package
        return repository.saveAll(result);
    }

    @Transactional
    public List<EvaluationDocument> getEvaluation(Long cid, String uid, EvaluationDocumentCommand command) {
        BiddingPackageDto biddingPackageDto = biddingPackageService.findOne(cid, command.getBiddingCode());

        List<BidsBaseInfoDto> bidsBaseInfoDtos;

        if (List.of(
                        VendorSelectionMethodEnum.VSM_ONE_PHASE_ONE_BRIEFCASE.name()
//                        VendorSelectionMethodEnum.VSM_TWO_PHASE_ONE_BRIEFCASE.name()
                )
                .contains(biddingPackageDto.getVendorSelectionMethod())) {
            bidsBaseInfoDtos = bidsOpenReportService.findBaseInfo(
                    cid,
                    command.getBiddingCode(),
                    BidsOpenReportTypeEnum.BIDS_OPEN_REPORT.getValue(),
                    BidsOpenReportStateEnum.APPROVED.getValue(), Boolean.TRUE);
        } else if (List.of(
                        VendorSelectionMethodEnum.VSM_ONE_PHASE_TWO_BRIEFCASE.name()
//                        VendorSelectionMethodEnum.VSM_TWO_PHASE_TWO_BRIEFCASE.name()
                )
                .contains(biddingPackageDto.getVendorSelectionMethod())) {
            bidsBaseInfoDtos = bidsOpenReportService.findBaseInfo(
                    cid,
                    command.getBiddingCode(),
                    BidsOpenReportTypeEnum.TECHNICAL_PROPOSAL_REPORT.getValue(),
                    BidsOpenReportStateEnum.APPROVED.getValue(), null);
        } else {
            // getVendorSelectionMethod = VSM_NON_APPLY
            bidsBaseInfoDtos = bidsOpenReportService.findBaseInfo(
                    cid,
                    command.getBiddingCode(),
                    BidsOpenReportTypeEnum.BIDS_OPEN_REPORT.getValue(),
                    BidsOpenReportStateEnum.APPROVED.getValue(), Boolean.TRUE);
        }

        if (bidsBaseInfoDtos.isEmpty()) {
            return new ArrayList<>();
        }

        int i = 0;
        String vendorName = "";
        String vendorShortName = "";
        for (BidsBaseInfoDto part : bidsBaseInfoDtos) {
            if (part.getVendorCode().equals(command.getVendorCode())) {
                i++;
                vendorName = part.getFormalName();
                vendorShortName = part.getShortName();
            }
        }

        if (i == 0) {
            return new ArrayList<>();
        }

        List<EvaluationDocument> list = repository.findByCompanyIdAndVendorCodeAndEmployeeIdAndBiddingCodeAndTypeAndActiveAndStatus
                (cid, command.getVendorCode(), command.getEmployeeId(), command.getBiddingCode(), command.getType(), true, Constants.ENTITY_ACTIVE);

        if (list.size() == 0) {
//            BiddingPackageDto checkStatusBidding = biddingPackageService.findOne(cid, command.getBiddingCode());
            List<String> validStatus = List.of("REQUEST_OPEN_BIDDING", "CLOSE_BIDDING", "INVITATION_BIDDING",
                    "VENDOR_SELECTION_PLAN", "TRANSFERRED_ASSIGNMENT", "TRANSFERRING_ASSIGNMENT", "NEW");
            if (validStatus.contains(biddingPackageDto.getState())) {
                return new ArrayList<>();
            }
            // hàm gọi bộ tiêu chí đánh giá theo phương thức lựa chọn nhà thầu
            // lấy hàm lấy thông tin bên chỗ a Thắng

            List<EvaluationDocumentCommand> listEvaluationTech = new ArrayList<>();
            EvaluationFormDto dto = evaluationFormService.findByBiddingPackage(cid, command.getBiddingCode());
            List<EvaluationDocument> result;

            if (dto.getEvaluationTypes() == null) {
                return new ArrayList<>();
            }

            for (EvaluationType evaluationType : dto.getEvaluationTypes()) {
                String[] listCheck = {"KTTHLCHSDXTC", "DGTHLHSDXTC", "DGTC_"};
                if (Arrays.stream(listCheck).anyMatch(evaluationType.getEvaluationCode()::contains) || evaluationType.getEvaluationCode().equals("DGTC")) {
                    continue;
                }

                EvaluationDocument item = EvaluationDocument.builder()
                        .employeeId(command.getEmployeeId())
                        .employeeName(command.getEmployeeName())
                        .vendorCode(command.getVendorCode())
                        .vendorName(vendorName)
                        .vendorShortName(vendorShortName)
                        .biddingCode(command.getBiddingCode())
                        .evaluationId(evaluationType.getId())
                        .evaluationType(evaluationType.getEvaluationCode())
                        .evaluationName(evaluationType.getEvaluationName()) // tạm thời lưu id bên master, a Thắng đang luwu thêm tên
                        .evaluationMethod(evaluationType.getEvaluationMethod())
                        .minScore(evaluationType.getMinScore())
                        .maxScore(evaluationType.getTotalScore())
                        .numberEva(evaluationType.getNumber())
                        .splitPart(evaluationType.getSplitPart())
                        .active(true)
                        .task(0)
                        .type("KT")
                        .build();

                EvaluationDocumentCommand cmd = MapperUtils.map(item, EvaluationDocumentCommand.class);
                listEvaluationTech.add(cmd);
            }
            result = createEvaluation(cid, uid, listEvaluationTech);
            return sortEvaluation(result);
        } else {
            return sortEvaluation(list);
        }
    }

    public List<EvaluationDocument> sortEvaluation(List<EvaluationDocument> list) {
        List<EvaluationDocument> sortList = new ArrayList<>();
        Set<Integer> listNumber = new HashSet<>();
        for (EvaluationDocument eva : list) {
            listNumber.add(eva.getNumberEva());
        }
        List<Integer> convertList = new ArrayList<>(listNumber);
        Collections.sort(convertList);
        for (Integer i : convertList) {
            for (EvaluationDocument eva : list) {
                if (Objects.equals(eva.getNumberEva(), i)) {
                    sortList.add(eva);
                }
            }
        }

        return sortList;
    }


    @Transactional
    public List<PartQuotationFinanceDto> getEvaluationFinance(Long cid, String uid, EvaluationDocumentCommand command, String reOffer) {

        //reoffer = 0 là đánh giá tài chính bình thường
        //reoffer = 1,2,3 là đánh giá lại tài chính
        if (command.getReOffer() == null) {
            command.setReOffer("0");
        }
        reOffer = command.getReOffer();
        List<EvaluationDocument> list = new ArrayList<>();
        if (command.isFinalEvaluation()) {
            list = repository.findByCompanyIdAndBiddingCodeAndTypeAndStatusAndReOfferAndActiveAndFinalEvaluation
                    (cid, command.getBiddingCode(), command.getType(), Constants.ENTITY_ACTIVE, command.getReOffer(), true, true);
        } else {
            list = repository.findByCompanyIdAndBiddingCodeAndTypeAndStatusAndReOfferAndActive
                    (cid, command.getBiddingCode(), command.getType(), Constants.ENTITY_ACTIVE, command.getReOffer(), true);
//                            command.getEmployeeId());
        }

        List<PartQuotationFinanceDto> listFinance = new ArrayList<>();

        if (list.size() == 0 && command.getReOffer().equals("0")) {
            // hàm gọi bộ tiêu chí đánh giá theo phương thức lựa chọn nhà thầu
            // lấy danh sách nhà thầu đánh giá kĩ thuật
            List<EvaluationDocumentCheckDto> listVendor = getByBiddingCode(cid, uid, command.getBiddingCode());
            Set<EvaluationDocumentCheckDto> listVendorFilter = new HashSet<>();
            Map<String, String> mapper = new HashMap<>();
            Map<String, String> mapperShort = new HashMap<>();
            for (EvaluationDocumentCheckDto item : listVendor) {
                if (
                        item.getStatus().equals("PASS") &&
                                item.getIsDone()) {
                    listVendorFilter.add(item);
                    mapper.put(item.getVendorCode(), item.getVendorName());
                    mapperShort.put(item.getVendorCode(), item.getVendorShortName());
                }
            }
            // Lấy thông tin từng phần theo vendors
//            List<VspPartQuotationDto> listPartAndVendor = vspPartService.filterItemsByBiddingCodeAndVendorIds(cid, command.getBiddingCode(), vendorEvaluationIds);
            List<BidsBaseInfoDto> listPartAndVendor = bidsOpenReportService.findQuotationOfVendor(cid, command.getBiddingCode(), reOffer);
            List<EvaluationDocumentCommand> listEvaluationTech = new ArrayList<>();
            Instant now = Instant.now();

            EvaluationFormDto dto = evaluationFormService.findByBiddingPackage(cid, command.getBiddingCode());
            if (dto.getEvaluationTypes() == null || dto.getEvaluationTypes().size() == 0) {
                return new ArrayList<>();
            }
            for (EvaluationType evaluationType : dto.getEvaluationTypes()) {
                String[] listCheck = {"KTTHLCHSDXTC", "DGTHLHSDXTC", "DGTC_"};
                if (Arrays.stream(listCheck).anyMatch(evaluationType.getEvaluationCode()::contains) || evaluationType.getEvaluationCode().equals("DGTC")) {
                    PartQuotationFinanceDto item = new PartQuotationFinanceDto();
                    item.setEvaluationType(evaluationType.getEvaluationCode());
                    item.setEvaluationName(evaluationType.getEvaluationName());
                    item.setBiddingCode(command.getBiddingCode());
                    item.setStatus("NEW");
                    item.setState("NEW");
                    item.setReOffer(command.getReOffer());
                    item.setNumberEva(command.getNumberEva());
                    item.setEvaluationId(evaluationType.getId());
                    listFinance.add(item);
                }
            }

            Map<String, String> groupEva = new HashMap<>();
            for (EvaluationType type : dto.getEvaluationTypes()) {
                Date currentTime = Date.from(Instant.now());
                groupEva.put(type.getEvaluationCode(), type.getEvaluationCode() + "-" + currentTime.getTime());
            }
//            List<CalculateQuotationDto> listCalculate = new ArrayList<>();
//            for (String vendorCode : listVendorCode) {
//                listCalculate.addAll(vspPartService.calculatePrice(cid, uid, command.getBiddingCode(), vendorCode, "0"));
//            }

            // lấy list vendor

            if (listVendorFilter.isEmpty() || listVendorFilter.size() == 0) {
                throw new BusinessException(cannot_find_history_evaluation);
            }

            for (EvaluationDocumentCheckDto vendor : listVendorFilter) {
                Map<String, BigDecimal> totalPriceQuotation = new HashMap<>();
                Map<String, BigDecimal> salePriceQuotation = new HashMap<>();
                // để tính giá báo giá với mỗi phần và vendor
                for (BidsBaseInfoDto check : listPartAndVendor) {
                    totalPriceQuotation.put(check.getVendorCode() + check.getPartCode(), check.getBidAmount());
                    salePriceQuotation.put(check.getVendorCode() + check.getPartCode(), check.getDiscountAmount());
                }

                //check xem part nào có vendor nào
                for (BidsBaseInfoDto check : listPartAndVendor) {
                    if (!vendor.getVendorCode().equals(check.getVendorCode())) {
                        continue;
                    }
                    String vendorPart = vendor.getVendorCode() + check.getPartCode();

                    if (!(vendor.getVendorCode() + vendor.getPartCode()).equals(vendorPart)) {
                        continue;
                    }
                    for (EvaluationType evaluationType : dto.getEvaluationTypes()) {
                        String[] listCheck = {"KTTHLCHSDXTC", "DGTHLHSDXTC", "DGTC_"};
                        if (!(Arrays.stream(listCheck).anyMatch(evaluationType.getEvaluationCode()::contains) || evaluationType.getEvaluationCode().equals("DGTC"))) {
                            continue;
                        }

                        List<EvaluationVersionDto> versions = getVersionFinance(cid, uid, command.getBiddingCode(), evaluationType.getEvaluationCode(), "0");
                        Integer maxVersion = 0;

                        for (EvaluationVersionDto version : versions) {
                            if (version.getTask() > maxVersion) {
                                maxVersion = version.getTask();
                            }
                        }

                        PartQuotationFinanceDto partQuotationFinanceDto = new PartQuotationFinanceDto();
                        EvaluationDocument item = EvaluationDocument.builder()
                                .employeeId(command.getEmployeeId())
                                .employeeName(command.getEmployeeName())
                                .vendorCode(vendor.getVendorCode())
                                .vendorName(mapper.get(vendor.getVendorCode()))
                                .vendorShortName(mapperShort.get(vendor.getVendorCode()))
                                .biddingCode(command.getBiddingCode())
                                .evaluationId(evaluationType.getId())
                                .evaluationType(evaluationType.getEvaluationCode())
                                .evaluationName(evaluationType.getEvaluationName()) // tạm thời lưu id bên master, a Thắng đang luwu thêm tên
                                .evaluationMethod(evaluationType.getEvaluationMethod())
                                .numberEva(evaluationType.getNumber())
                                .reOffer(command.getReOffer())
                                .type("TC")
                                .state(command.isFinalEvaluation() ? "NEW" : null)
                                .task(maxVersion)
                                .active(true)
                                .partCode(check.getPartCode())
                                .finalEvaluation(command.isFinalEvaluation())
                                .groupEvaluation(groupEva.get(evaluationType.getEvaluationCode()))
                                .isChange(evaluationType.getIsChange())
                                .build();
                        partQuotationFinanceDto.setEvaluationDate(now);
                        partQuotationFinanceDto.setStatus(Constants.NEW);
                        if (evaluationType.getEvaluationCode().contains("DGTC_") || evaluationType.getEvaluationCode().equals("DGTC")) {
                            item.setQuotationPrice(totalPriceQuotation.get(vendorPart));
                            item.setSalePrice(salePriceQuotation.get(vendorPart));
                        }
                        EvaluationDocumentCommand cmd = MapperUtils.map(item, EvaluationDocumentCommand.class);
//                        if (item.getQuotationPrice() != null) {
                        listEvaluationTech.add(cmd);
//                        }
                    }
                }

            }

            createEvaluation(cid, uid, listEvaluationTech);

        } else if (list.size() == 0 && !command.getReOffer().equals("0")) {
            // Tạo đánh giá tài chính với loại là Chào giá lại
            List<EvaluationDocumentCommand> listEvaluationTech = new ArrayList<>();

            Map<String, String> mapper = new HashMap<>();
            Map<String, String> mapperShort = new HashMap<>();
            List<EvaluationDocumentCheckDto> listVendorFilter = new ArrayList<>();
            Instant now = Instant.now();
            EvaluationFormDto dto = evaluationFormService.findByBiddingPackage(cid, command.getBiddingCode());
            //lấy thông tin chào lại giá
            List<HsLetterShortDto> shortDto = handleSituationLetterService.filterSubmitVendorHistory(cid, uid, command.getBiddingCode(), command.getReOffer());

            for (HsLetterShortDto vendorOffer : shortDto) {
                for (BiddingPackageVendorDto vendor : vendorOffer.getReOfferVendors()) {
                    for (String partCode : vendor.getPartCodes()) {
                        EvaluationDocumentCheckDto dto1 = new EvaluationDocumentCheckDto();
                        dto1.setVendorName(vendor.getFormalName());
                        dto1.setVendorCode(vendor.getVendorCode());
                        dto1.setPartCode(partCode);
                        listVendorFilter.add(dto1);
                    }
                }
            }

            for (EvaluationDocumentCheckDto item : listVendorFilter) {
                mapper.put(item.getVendorCode(), item.getVendorName());
                mapperShort.put(item.getVendorCode(), item.getVendorShortName());
            }


            List<BidsBaseInfoDto> listPartAndVendor = bidsOpenReportService.findQuotationOfVendor(cid, command.getBiddingCode(), reOffer);
            Map<String, BigDecimal> totalPriceQuotation = new HashMap<>();
            Map<String, BigDecimal> salePriceQuotation = new HashMap<>();
            for (BidsBaseInfoDto check : listPartAndVendor) {
                totalPriceQuotation.put(check.getVendorCode() + check.getPartCode(), check.getBidAmount());
                salePriceQuotation.put(check.getVendorCode() + check.getPartCode(), check.getDiscountAmount());
            }

            for (EvaluationDocumentCheckDto vendor : listVendorFilter) {

                //check xem part nào có vendor nào
                for (EvaluationType evaluationType : dto.getEvaluationTypes()) {
                    String[] listCheck = {"KTTHLCHSDXTC", "DGTHLHSDXTC", "DGTC_"};
                    if (!(Arrays.stream(listCheck).anyMatch(evaluationType.getEvaluationCode()::contains) || evaluationType.getEvaluationCode().equals("DGTC"))) {
                        continue;
                    }
                    PartQuotationFinanceDto partQuotationFinanceDto = new PartQuotationFinanceDto();
                    List<EvaluationVersionDto> versions = getVersionFinance(cid, uid, command.getBiddingCode(), evaluationType.getEvaluationCode(), command.getReOffer());
                    Integer maxVersion = 0;

                    for (EvaluationVersionDto version : versions) {
                        if (version.getTask() > maxVersion) {
                            maxVersion = version.getTask();
                        }
                    }

                    EvaluationDocument item = EvaluationDocument.builder()
                            .employeeId(command.getEmployeeId())
                            .employeeName(command.getEmployeeName())
                            .vendorCode(vendor.getVendorCode())
                            .vendorName(mapper.get(vendor.getVendorCode()))
                            .vendorShortName(mapperShort.get(vendor.getVendorCode()))
                            .biddingCode(command.getBiddingCode())
                            .evaluationId(evaluationType.getId())
                            .evaluationType(evaluationType.getEvaluationCode())
                            .evaluationName(evaluationType.getEvaluationName()) // tạm thời lưu id bên master, a Thắng đang luwu thêm tên
                            .evaluationMethod(evaluationType.getEvaluationMethod())
                            .reOffer(command.getReOffer())
                            .numberEva(evaluationType.getNumber())
                            .type("TC")
                            .active(true)
                            .isChange(evaluationType.getIsChange())
                            .task(maxVersion)
                            .finalEvaluation(command.isFinalEvaluation())
                            .partCode(vendor.getPartCode())
                            .build();
                    partQuotationFinanceDto.setEvaluationDate(now);
                    partQuotationFinanceDto.setStatus(Constants.NEW);
                    if (evaluationType.getEvaluationCode().contains("DGTC_") || evaluationType.getEvaluationCode().equals("DGTC")) {
                        item.setQuotationPrice(totalPriceQuotation.get(vendor.getVendorCode() + vendor.getPartCode()));
                        item.setSalePrice(salePriceQuotation.get(vendor.getVendorCode() + vendor.getPartCode()));
                    }
                    EvaluationDocumentCommand cmd = MapperUtils.map(item, EvaluationDocumentCommand.class);
                    listEvaluationTech.add(cmd);
                }

            }
            createEvaluation(cid, uid, listEvaluationTech);
        } else {
            Map<String, Boolean> evaluationStatus = new HashMap<>();
            Map<String, String> evaluationName = new HashMap<>();
            Map<String, String> evaluationMethod = new HashMap<>();
            Map<String, String> evaluationId = new HashMap<>();
            Map<String, Instant> evaluationDate = new HashMap<>();
            Map<String, Boolean> evaluationDone = new HashMap<>();
            Map<String, Integer> numberEva = new HashMap<>();

            for (EvaluationDocument evaluationDocument : list) {

                if (evaluationStatus.get(evaluationDocument.getEvaluationType()) == null) {
                    evaluationStatus.put(evaluationDocument.getEvaluationType(), evaluationDocument.isDone());
                    evaluationName.put(evaluationDocument.getEvaluationType(), evaluationDocument.getEvaluationName());
                    evaluationMethod.put(evaluationDocument.getEvaluationType(), evaluationDocument.getEvaluationMethod());
                    evaluationId.put(evaluationDocument.getEvaluationType(), evaluationDocument.getEvaluationId());
                    evaluationDate.put(evaluationDocument.getEvaluationType(), evaluationDocument.getEvaluationDate());
                    evaluationDone.put(evaluationDocument.getEvaluationType(), evaluationDocument.isDone());
                    numberEva.put(evaluationDocument.getEvaluationType(), evaluationDocument.getNumberEva());
                } else {
                    if (!evaluationDocument.isDone()) {
                        evaluationStatus.put(evaluationDocument.getEvaluationType(), evaluationDocument.isDone());
                    }
                }
            }
            for (String eva : evaluationStatus.keySet()) {
                PartQuotationFinanceDto item = new PartQuotationFinanceDto();
                item.setEvaluationType(eva);
                item.setEvaluationName(evaluationName.get(eva));
                item.setEvaluationMethod(evaluationMethod.get(eva));
                item.setEvaluationId(evaluationId.get(eva));
                item.setEvaluationDate(evaluationDate.get(eva));
                item.setDone(evaluationDone.get(eva));
                item.setNumberEva(numberEva.get(eva));

                if (evaluationStatus.get(eva)) {
                    item.setStatus("COMPLETE");
                    item.setState("NEW");
                } else if (!evaluationStatus.get(eva) && evaluationDate.get(eva) == null) {
                    item.setStatus("NEW");
                    item.setState("NEW");
                } else {
                    item.setStatus("PENDING");
                    item.setState("NEW");
                }
                listFinance.add(item);
            }

        }
        return sortEvaluationFinalAndFinance(listFinance);
    }

    @Transactional
    public List<PartQuotationFinanceDto> getEvaluationFinal(Long cid, String uid, EvaluationDocumentCommand command) {
        List<PartQuotationFinanceDto> result = new ArrayList<>();
        //check trạng thái của gói thầu


        command.setType("KT");
        List<EvaluationDocument> list = repository.findByCompanyIdAndBiddingCodeAndTypeAndFinalEvaluationAndStatusAndActive
                (cid, command.getBiddingCode(), "KT", true, Constants.ENTITY_ACTIVE, true);
        if (list.size() == 0) {

            BiddingPackageDto biddingPackageDto = biddingPackageService.findOne(cid, command.getBiddingCode());
            List<String> validStatus = List.of("REQUEST_OPEN_BIDDING", "CLOSE_BIDDING", "INVITATION_BIDDING",
                    "VENDOR_SELECTION_PLAN", "TRANSFERRED_ASSIGNMENT", "TRANSFERRING_ASSIGNMENT", "NEW");
            if (validStatus.contains(biddingPackageDto.getState())) {
                return new ArrayList<>();
            }

            List<EvaluationDocumentCommand> listEvaluationTech = new ArrayList<>();

            // lấy thông tin bộ tiêu chí bên chỗ a Thắng
            EvaluationFormDto dto = evaluationFormService.findByBiddingPackage(cid, command.getBiddingCode());
            if (dto.getEvaluationTypes() == null || dto.getEvaluationTypes().size() == 0) {
                return new ArrayList<>();
            }
            // tạo groupId
            Map<String, String> groupEva = new HashMap<>();
            for (EvaluationType type : dto.getEvaluationTypes()) {
                Date now = Date.from(Instant.now());
                groupEva.put(type.getEvaluationCode(), type.getEvaluationCode() + "-" + now.getTime());
            }
            // lấy danh sách nhà thầu đã gửi báo giá
            List<BidsBaseInfoDto> bidsBaseInfoDtos = new ArrayList<>();
            Map<String, String> listVendors = new HashMap<>();
            Map<String, String> listVendorShort = new HashMap<>();
            Map<String, List<String>> listPart = new HashMap<>();
//            listQuotation = vspPartService.getPart(cid, command.getBiddingCode());
            if (List.of(VendorSelectionMethodEnum.VSM_ONE_PHASE_ONE_BRIEFCASE.name()
//                            VendorSelectionMethodEnum.VSM_TWO_PHASE_ONE_BRIEFCASE.name()
                    )
                    .contains(biddingPackageDto.getVendorSelectionMethod())) {
                bidsBaseInfoDtos = bidsOpenReportService.findBaseInfo(cid, command.getBiddingCode(),
                        BidsOpenReportTypeEnum.BIDS_OPEN_REPORT.getValue(),
                        BidsOpenReportStateEnum.APPROVED.getValue(), Boolean.TRUE);
            } else if (List.of(VendorSelectionMethodEnum.VSM_ONE_PHASE_TWO_BRIEFCASE.name()
//                            VendorSelectionMethodEnum.VSM_TWO_PHASE_TWO_BRIEFCASE.name()
                    )
                    .contains(biddingPackageDto.getVendorSelectionMethod())) {
                bidsBaseInfoDtos = bidsOpenReportService.findBaseInfo(cid, command.getBiddingCode(),
                        BidsOpenReportTypeEnum.TECHNICAL_PROPOSAL_REPORT.getValue(),
                        BidsOpenReportStateEnum.APPROVED.getValue(), null);
            } else {
                // getVendorSelectionMethod = VSM_NON_APPLY
                bidsBaseInfoDtos = bidsOpenReportService.findBaseInfo(cid, command.getBiddingCode(),
                        BidsOpenReportTypeEnum.BIDS_OPEN_REPORT.getValue(),
                        BidsOpenReportStateEnum.APPROVED.getValue(), Boolean.TRUE);
            }
//          temp comment code
            if (bidsBaseInfoDtos.isEmpty()) {
                return new ArrayList<>();
            }

            getAllEvaluation(cid, uid, command.getBiddingCode(), "KT");
            for (BidsBaseInfoDto item : bidsBaseInfoDtos) {
                listVendors.put(item.getVendorCode(), item.getFormalName());
                listVendorShort.put(item.getVendorCode(), item.getShortName());
                if (listPart.get(item.getVendorCode()) == null) {
                    listPart.put(item.getVendorCode(), List.of(item.getPartCode()));
                } else {
                    List<String> items = new ArrayList<>(listPart.get(item.getVendorCode()));
                    items.add(item.getPartCode());
                    listPart.put(item.getVendorCode(), items);
                }

            }

            // cần kiểm tra xem được tạo hay không
//            List<EvaluationDocument> checkVendor = repository.findByCompanyIdAndBiddingCodeAndTypeAndFinalEvaluationAndStatusAndActive(cid, command.getBiddingCode(), "KT", false, Constants.ENTITY_ACTIVE, true);

            //@TODO: cần chặn
            //check theo từng vendor
//            for (String vendor : listVendors){
//                Map<String, EvaluationDocument> mapCheck = new HashMap<>();
//                //check theo bộ tiêu chí ứng với từng vendor
//                for (EvaluationDocument evaluationDocument : checkVendor){
//                    if (evaluationDocument.getVendorCode().equals(vendor)){
//                        mapCheck.put(vendor, evaluationDocument);
//                    }
//                }
//            }

//            List<VspPartQuotationDto> listPartAndVendor = vspPartService.filterItemsByBiddingCodeAndVendorIds(cid, command.getBiddingCode(), vendorEvaluationIds);
//
//
//            //check xem part nào có vendor nào
//            for (VspPartQuotationDto check : listPartAndVendor) {
//                for (BiddingPackageItemQuotationDto quotationDto : check.getItems()){
//
//                }
//            }

            // Thực hiện tạo đánh giá
            for (String vendorCode : listPart.keySet()) {

                for (EvaluationType evaluationType : dto.getEvaluationTypes()) {
                    String[] listCheck = {"KTTHLCHSDXTC", "DGTHLHSDXTC", "DGTC_"};
                    if (!(Arrays.stream(listCheck).anyMatch(evaluationType.getEvaluationCode()::contains) || evaluationType.getEvaluationCode().equals("DGTC"))) {
                        PartQuotationFinanceDto item = new PartQuotationFinanceDto();
                        item.setEvaluationType(evaluationType.getEvaluationCode());
                        item.setEvaluationName(evaluationType.getEvaluationName());
                        item.setBiddingCode(command.getBiddingCode());
                        item.setStatus("NEW");
                        item.setState("NEW");
                        item.setNumberEva(evaluationType.getNumber());
                        result.add(item);
                    }
                }
                for (String partCode : listPart.get(vendorCode)) {
                    for (EvaluationType evaluationType : dto.getEvaluationTypes()) {
                        String[] listCheck = {"KTTHLCHSDXTC", "DGTHLHSDXTC", "DGTC_"};
                        if (Arrays.stream(listCheck).anyMatch(evaluationType.getEvaluationCode()::contains) || evaluationType.getEvaluationCode().equals("DGTC")) {
                            continue;
                        }
                        EvaluationDocument item = EvaluationDocument.builder()
                                .employeeId(command.getEmployeeId())
                                .employeeName(command.getEmployeeName())
                                .vendorCode(vendorCode)
                                .vendorName(listVendors.get(vendorCode))
                                .vendorShortName(listVendorShort.get(vendorCode))
                                .biddingCode(command.getBiddingCode())
                                .evaluationType(evaluationType.getEvaluationCode())
                                .evaluationId(evaluationType.getId()) // tạm thời lưu id bên master, a Thắng đang luwu thêm tên
                                .evaluationName(evaluationType.getEvaluationName()) // tạm thời lưu id bên master, a Thắng đang luwu thêm tên
                                .evaluationMethod(evaluationType.getEvaluationMethod())
                                .type(command.getType())
                                .maxScore(evaluationType.getTotalScore())
                                .minScore(evaluationType.getMinScore())
                                .numberEva(evaluationType.getNumber())
                                .state("NEW")
                                .partCode(partCode)
                                .finalEvaluation(true)
                                .task(0)
                                .groupEvaluation(groupEva.get(evaluationType.getEvaluationCode()))
                                .build();
                        EvaluationDocumentCommand cmd = MapperUtils.map(item, EvaluationDocumentCommand.class);
                        listEvaluationTech.add(cmd);
                    }
                }

            }
            createEvaluation(cid, uid, listEvaluationTech);
        } else {

            Map<String, Boolean> evaluationStatus = new HashMap<>();
            Map<String, String> evaluationName = new HashMap<>();
            Map<String, String> evaluationMethod = new HashMap<>();
            Map<String, String> evaluationId = new HashMap<>();
            Map<String, String> evaluationResult = new HashMap<>();
            Map<String, Integer> evaluationMaxScore = new HashMap<>();
            Map<String, Integer> evaluationMinScore = new HashMap<>();
            Map<String, String> evaluationState = new HashMap<>();
            Map<String, Integer> numberEva = new HashMap<>();

            for (EvaluationDocument evaluationDocument : list) {

                if (evaluationStatus.get(evaluationDocument.getEvaluationType()) == null) {
                    evaluationStatus.put(evaluationDocument.getEvaluationType(), evaluationDocument.isDone());
                    evaluationName.put(evaluationDocument.getEvaluationType(), evaluationDocument.getEvaluationName());
                    evaluationMethod.put(evaluationDocument.getEvaluationType(), evaluationDocument.getEvaluationMethod());
                    evaluationId.put(evaluationDocument.getEvaluationType(), evaluationDocument.getEvaluationId());
                    evaluationResult.put(evaluationDocument.getEvaluationType(), evaluationDocument.getResult());
                    evaluationMaxScore.put(evaluationDocument.getEvaluationType(), evaluationDocument.getMaxScore());
                    evaluationMinScore.put(evaluationDocument.getEvaluationType(), evaluationDocument.getMinScore());
                    evaluationState.put(evaluationDocument.getEvaluationType(), evaluationDocument.getState());
                    numberEva.put(evaluationDocument.getEvaluationType(), evaluationDocument.getNumberEva());
                } else {
                    if (!evaluationDocument.isDone()) {
                        evaluationStatus.put(evaluationDocument.getEvaluationType(), evaluationDocument.isDone());
                    }
                }
            }


            for (String eva : evaluationStatus.keySet()) {
                PartQuotationFinanceDto item = new PartQuotationFinanceDto();
                item.setEvaluationType(eva);
                item.setEvaluationMethod(evaluationMethod.get(eva));
                item.setEvaluationName(evaluationName.get(eva));
                item.setEvaluationId(evaluationId.get(eva));
                item.setMaxScore(evaluationMaxScore.get(eva));
                item.setMinScore(evaluationMinScore.get(eva));
//                item.setState(evaluationState.get(eva));
                item.setNumberEva(numberEva.get(eva));
                Optional<EvaluationDocumentProcess> evaluationDocumentProcess = evaluationDocumentProcessRepository.findByCompanyIdAndEvaluationIdAndEvaluationType(cid, item.getEvaluationId(), item.getEvaluationType());
                if (evaluationDocumentProcess.isPresent()) {
                    EvaluationDocumentProcess entity = evaluationDocumentProcess.get();
                    item.setState(entity.getEdpState());
                    item.setProcessInstanceId(entity.getProcessInstanceId());
                    item.setEvaluationDocumentProcessId(entity.getId());
                }


//                if (evaluationStatus.get(eva)) {
//                    item.setStatus("COMPLETE");
//                } else {
//                    if (evaluationResult.get(eva) != null) {
//                        item.setStatus("PENDING");
//                    } else item.setStatus("NEW");
//                }
                result.add(item);
            }
        }
        return sortEvaluationFinalAndFinance(result);
    }

    public List<PartQuotationFinanceDto> sortEvaluationFinalAndFinance(List<PartQuotationFinanceDto> list) {
        List<PartQuotationFinanceDto> sortList = new ArrayList<>();
        Set<Integer> listNumber = new HashSet<>();
        for (PartQuotationFinanceDto eva : list) {
            listNumber.add(eva.getNumberEva());
        }
        List<Integer> convertList = new ArrayList<>(listNumber);
        Collections.sort(convertList);
        for (Integer i : convertList) {
            for (PartQuotationFinanceDto eva : list) {
                if (Objects.equals(eva.getNumberEva(), i)) {
                    sortList.add(eva);
                }
            }
        }
        return sortList;
    }

    @Transactional
    public String createOrUpdateDetail(Long cid, String uid, EvaluationDocumentDetailCreateCommand command, String evaluationDocumentId) {
        EvaluationDocument evaluationDocument = repository.findByCompanyIdAndIdAndStatusAndActive(cid, evaluationDocumentId, Constants.ENTITY_ACTIVE, true)
                .orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        // phải là đánh giá kỹ thuật
        if (evaluationDocument.getType().equals("KT") && !evaluationDocument.isDone()) {

            // kiểm tra xem có đủ các tiêu chí không
            Long totalScore = 0L; //
            Long totalMaxScore = 0L;
            int countPass = 0;  // số tiêu chi đánh giá đạt trong 1 tiêu
            int countTotal = 0;  // số tiêu chi đánh giá đạt trong 1 tiêu
            Set<String> partCodes = new HashSet<>();
            Set<String> partCodesFail = new HashSet<>();
            Instant now = Instant.now();
            String evaluationMethod = evaluationDocument.getEvaluationMethod();

            if (!List.of("MARK", "PASS_OR_FAIL", "COMBINE").contains(evaluationMethod)) {
                throw new BusinessException(ValidationCode.evaluation_type_not_valid);
            }

            List<EvaluationDocumentDetail> result = evaluationDocumentDetailRepository.findByEvaluationDocumentIdAndStatus(evaluationDocumentId, Constants.ENTITY_ACTIVE);
            boolean hasNotItem = result.size() == 0;

            HashMap<String, EvaluationDocumentDetail> ItemIndexMapper = new HashMap<>();
            if (!hasNotItem) {
                ItemIndexMapper = (HashMap<String, EvaluationDocumentDetail>) result.stream().collect(
                        Collectors.toMap(EvaluationDocumentDetail::getEvaluationId, item -> item));
            }

            //nếu chưa có thì tạo mới
            for (EvaluationDocumentDetailCommand i : command.getDetails()) {
                if (ItemIndexMapper.containsKey(i.getEvaluationId())) {
                    EvaluationDocumentDetail evaluationDocumentDetail = ItemIndexMapper.get(i.getEvaluationId());
                    evaluationDocumentDetail.setNote(i.getNote());
                    evaluationDocumentDetail.setPass(i.getPass());
                    evaluationDocumentDetail.setScore(i.getScore());
                    evaluationDocumentDetail.setModifiedDate(Instant.now());
                    evaluationDocumentDetail.setUpdateBy(uid);
                    evaluationDocumentDetail.setPartCode(i.getPartCode());
                    evaluationDocumentDetail.setIndexNumber(i.getIndexNumber());
                    evaluationDocumentDetail.setParentNumber(i.getParentNumber());
                } else {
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
                            .partCode(i.getPartCode())
                            .companyId(cid)
                            .createBy(uid)
                            .createDate(now)
                            .belong(i.getBelong())
                            .indexNumber(i.getIndexNumber())
                            .parentNumber(i.getParentNumber())
                            .build();
                    result.add(evaluationDocumentDetail);
                }

                // check loại đánh giá là chấm điểm
                if (evaluationMethod.equals("MARK")) {
                    if (i.getIndexNumber() == null) {
                        totalScore += i.getScore();
                        totalMaxScore += i.getMaxScore();
                    }
                    if (i.getIndexNumber() != null && i.getParentNumber() == null) {
                        totalScore += i.getScore();
                        totalMaxScore += i.getMaxScore();
                    }
                } else if (evaluationMethod.equals("PASS_OR_FAIL") && evaluationDocument.getEvaluationType().contains("KTTHL")) {
                    countPass++;
                } else if (evaluationMethod.equals("COMBINE") && (i.getBelong() == null ? 0 : i.getBelong()) == 2) {
                    totalScore += i.getScore() == null ? 0 : i.getScore();
                    totalMaxScore += i.getMaxScore() == null ? 1 : i.getMaxScore();
                } else if (evaluationMethod.equals("COMBINE") && (i.getBelong() == null ? 0 : i.getBelong()) == 1) {
                    countTotal++;
                    if (i.getPass() == null) {
                        partCodes.add(i.getPartCode());
                        partCodesFail.add(i.getPartCode());
                        continue;
                    }
                    if (List.of("YES", "NA").contains(i.getPass().toUpperCase())) {
                        partCodes.add(i.getPartCode());
                        countPass++;
                    } else {
                        partCodesFail.add(i.getPartCode());
                        partCodes.add(i.getPartCode());
                    }
                } else { //if (evaluationMethod.equals("PASS_OR_FAIL")) {
                    // check loại đánh giá là đat/không đạt
                    if (i.getPass() == null) {
                        partCodes.add(i.getPartCode());
                        partCodesFail.add(i.getPartCode());
                        continue;
                    }
                    if (List.of("YES", "NA").contains(i.getPass().toUpperCase())) {
                        partCodes.add(i.getPartCode());
                        countPass++;
                    } else {
                        partCodes.add(i.getPartCode());
                        partCodesFail.add(i.getPartCode());
                    }
                }

            }

            if (evaluationMethod.equals("MARK")) {
                if (evaluationDocument.getMinScore() <= totalScore && totalScore <= evaluationDocument.getMaxScore()) {
                    evaluationDocument.setResult("PASS");
                } else evaluationDocument.setResult("FAIL");
            } else if (evaluationMethod.equals("COMBINE")) {
                // check xem đủ điểm kxi thuật k
                if (evaluationDocument.getMinScore() <= totalScore && totalScore <= evaluationDocument.getMaxScore() && countPass == countTotal) {
                    evaluationDocument.setResult("PASS");
                } else evaluationDocument.setResult("FAIL");
            } else {//{ (evaluationMethod.equals("PASS_OR_FAIL")) {
                if (countPass == command.getDetails().size()) {
                    evaluationDocument.setResult("PASS");
                } else evaluationDocument.setResult("FAIL");
            }
            if (evaluationDocument.getSplitPart() != null) {
                if (evaluationDocument.getSplitPart()) {
                    if (partCodesFail.size() == partCodes.size()) {
                        evaluationDocument.setResult("FAIL");
                    } else evaluationDocument.setResult("PASS");
                }
            }

            evaluationDocument.setEmployeeName(command.getEmployeeName());
            evaluationDocument.setTotalScore(totalScore);
            evaluationDocument.setComment(command.getComment());
            evaluationDocument.setEvaluationDate(now);
            evaluationDocument.setTechScore(totalMaxScore);
            EvaluationDocument returnEva = repository.save(evaluationDocument);

            // update evaluation state for vendor
            if (hasNotItem) {
                List<String> vendorCodes = result.stream().map(EvaluationDocumentDetail::getVendorCode).collect(Collectors.toList());
                StaticContextAccessor.getBean(BiddingPackageVendorService.class).updateEvaluationState(cid,
                        evaluationDocument.getBiddingCode(), vendorCodes, BpVendorEvaluationStateEnum.IN_PROGRESS.getValue());
            }
            evaluationDocumentDetailRepository.saveAll(result);
            return returnEva.getId();

        }
        // nếu mà sửa đánh giá khi đã hoàn thành
        else if (evaluationDocument.getType().equals("KT") && evaluationDocument.isDone()) {
            //create new evaluation
            EvaluationDocument newEvaluationDocument = EvaluationDocument.builder()
                    .employeeId(evaluationDocument.getEmployeeId())
                    .employeeName(evaluationDocument.getEmployeeName())
                    .vendorCode(evaluationDocument.getVendorCode())
                    .vendorName(evaluationDocument.getVendorName())
                    .vendorShortName(evaluationDocument.getVendorShortName())
                    .biddingCode(evaluationDocument.getBiddingCode())
                    .type(evaluationDocument.getType())
                    .evaluationId(evaluationDocument.getEvaluationId())
                    .evaluationType(evaluationDocument.getEvaluationType())
                    .evaluationName(evaluationDocument.getEvaluationName())
                    .evaluationMethod(evaluationDocument.getEvaluationMethod())
                    .companyId(cid)
                    .employeeName(evaluationDocument.getEmployeeName())
                    .maxScore(evaluationDocument.getMaxScore())
                    .minScore(evaluationDocument.getMinScore())
                    .createBy(uid)
                    .done(false)
                    .quotationPrice(evaluationDocument.getQuotationPrice())
                    .createDate(Instant.now())
                    .finalEvaluation(evaluationDocument.getFinalEvaluation())
                    .partCode(evaluationDocument.getPartCode())
                    .quotationPrice(evaluationDocument.getQuotationPrice())
                    .state("NEW")
                    .groupEvaluation(evaluationDocument.getGroupEvaluation())
                    .reOffer(evaluationDocument.getReOffer())
                    .numberEva(evaluationDocument.getNumberEva())
                    .active(true)
                    .build();

            newEvaluationDocument.setTask(evaluationDocument.getTask() + 1);

            // disable old evaluation
            evaluationDocument.setActive(false);
            repository.save(evaluationDocument);
            EvaluationDocument newEvaluation = repository.save(newEvaluationDocument);

            // check new evalation
            Long totalScore = 0L; //
            Long totalMaxScore = 0L;
            int countPass = 0;  // số tiêu chi đánh giá đạt trong 1 tiêu
            int countTotal = 0;  // số tiêu chi đánh giá đạt trong 1 tiêu
            Set<String> partCodes = new HashSet<>();
            Set<String> partCodesFail = new HashSet<>();
            Instant now = Instant.now();
            String evaluationMethod = newEvaluationDocument.getEvaluationMethod();

            if (!List.of("MARK", "PASS_OR_FAIL", "COMBINE").contains(evaluationMethod)) {
                throw new BusinessException(ValidationCode.evaluation_type_not_valid);
            }

            List<EvaluationDocumentDetail> result = new ArrayList<>();
            boolean hasNotItem = true;

            for (EvaluationDocumentDetailCommand i : command.getDetails()) {
                EvaluationDocumentDetail evaluationDocumentDetail = EvaluationDocumentDetail.builder()
                        .evaluationDocumentId(newEvaluation.getId())
                        .pass(i.getPass())
                        .vendorCode(i.getVendorCode())
                        .score(i.getScore())
                        .note(i.getNote())
                        .maxScore(i.getMaxScore())
                        .minScore(i.getMinScore())
                        .evaluationId(i.getEvaluationId())
                        .evaluationCode(i.getEvaluationCode())
                        .partCode(i.getPartCode())
                        .companyId(cid)
                        .createBy(uid)
                        .belong(i.getBelong())
                        .indexNumber(i.getIndexNumber())
                        .parentNumber(i.getParentNumber())
                        .createDate(now)
                        .build();
                result.add(evaluationDocumentDetail);


                // check loại đánh giá là chấm điểm
                if (evaluationMethod.equals("MARK")) {
                    totalScore += i.getScore();
                    totalMaxScore += i.getMaxScore();

                } else if (evaluationMethod.equals("PASS_OR_FAIL") && newEvaluationDocument.getEvaluationType().contains("KTTHL")) {
                    countPass++;
                } else if (evaluationMethod.equals("COMBINE") && (i.getBelong() == null ? 0 : i.getBelong()) == 2) {
                    totalScore += i.getScore() == null ? 0 : i.getScore();
                    totalMaxScore += i.getMaxScore() == null ? 1 : i.getMaxScore();
                } else if (evaluationMethod.equals("COMBINE") && (i.getBelong() == null ? 0 : i.getBelong()) == 1) {
                    countTotal++;
                    if (i.getPass() == null) {
                        if (!partCodes.contains(i.getPartCode())) {
                            partCodes.add(i.getPartCode());
                            partCodesFail.add(i.getPartCode());
                        }
                        continue;
                    }
                    if (List.of("YES", "NA").contains(i.getPass().toUpperCase())) {
                        partCodes.add(i.getPartCode());
                        countPass++;
                    } else {
                        if (!partCodes.contains(i.getPartCode())) {
                            partCodes.add(i.getPartCode());
                            partCodesFail.add(i.getPartCode());
                        }
                    }
                } else { //if (evaluationMethod.equals("PASS_OR_FAIL")) {
                    // check loại đánh giá là đat/không đạt
                    if (i.getPass() == null) {
                        if (!partCodes.contains(i.getPartCode())) {
                            partCodes.add(i.getPartCode());
                            partCodesFail.add(i.getPartCode());
                        }
                        continue;
                    }
                    if (List.of("YES", "NA").contains(i.getPass().toUpperCase())) {
                        partCodes.add(i.getPartCode());
                        countPass++;
                    } else {
                        if (!partCodes.contains(i.getPartCode())) {
                            partCodes.add(i.getPartCode());
                            partCodesFail.add(i.getPartCode());
                        }
                    }
                }
            }

            if (evaluationMethod.equals("MARK")) {
                if (newEvaluationDocument.getMinScore() <= totalScore && totalScore <= evaluationDocument.getMaxScore()) {
                    newEvaluationDocument.setResult("PASS");
                } else newEvaluationDocument.setResult("FAIL");
            } else if (evaluationMethod.equals("COMBINE")) {
                // check xem đủ điểm kxi thuật k
                if (newEvaluationDocument.getMinScore() <= totalScore && totalScore <= evaluationDocument.getMaxScore() && countPass == countTotal) {
                    newEvaluationDocument.setResult("PASS");
                } else newEvaluationDocument.setResult("FAIL");
            } else {//{ (evaluationMethod.equals("PASS_OR_FAIL")) {
                if (countPass == command.getDetails().size()) {
                    newEvaluationDocument.setResult("PASS");
                } else newEvaluationDocument.setResult("FAIL");
            }

            if (newEvaluationDocument.getSplitPart() != null) {
                if (newEvaluationDocument.getSplitPart()) {
                    if (partCodesFail.size() == partCodes.size()) {
                        newEvaluationDocument.setResult("FAIL");
                    } else newEvaluationDocument.setResult("PASS");
                }
            }

            newEvaluationDocument.setEmployeeName(command.getEmployeeName());
            newEvaluationDocument.setTotalScore(totalMaxScore);
            newEvaluationDocument.setComment(command.getComment());
            newEvaluationDocument.setEvaluationDate(now);
            newEvaluationDocument.setTechScore(totalScore);
            EvaluationDocument resultNew = repository.save(newEvaluationDocument);

            // update evaluation state for vendor
            if (hasNotItem) {
                List<String> vendorCodes = result.stream().map(EvaluationDocumentDetail::getVendorCode).collect(Collectors.toList());
                StaticContextAccessor.getBean(BiddingPackageVendorService.class).updateEvaluationState(cid,
                        evaluationDocument.getBiddingCode(), vendorCodes, BpVendorEvaluationStateEnum.IN_PROGRESS.getValue());
            }

            evaluationDocumentDetailRepository.saveAll(result);
            return newEvaluation.getId();


        } else {
            throw new BusinessException(ValidationCode.evaluation_type_not_valid);
        }
    }

    @Transactional
    public List createOrUpdateDetailFinance(Long cid, String uid, EvaluationDocumentDetailFinanceCreateCommand command, String biddingCode) {
        if (command.getReOffer() == null) {
            command.setReOffer("0");
        }
        List<EvaluationDocument> check;
        String empId = command.getEmployeeId() == null ? uid : command.getEmployeeId();
        if (!command.isFinalEvaluation()) {
            check = repository.findByCompanyIdAndBiddingCodeAndTypeAndEvaluationTypeAndStatusAndReOfferAndActiveAndEmployeeId
                    (cid, biddingCode, "TC", command.getEvaluationType(), Constants.ENTITY_ACTIVE, command.getReOffer(), true, empId);
        } else {
            check = repository.findByCompanyIdAndBiddingCodeAndTypeAndEvaluationTypeAndStatusAndReOfferAndActiveAndFinalEvaluation
                    (cid, biddingCode, "TC", command.getEvaluationType(), Constants.ENTITY_ACTIVE, command.getReOffer(), true, true);
        }

        if (check.isEmpty()) {
            throw new BusinessException(ValidationCode.not_found);
        }

        // cập nhật trạng thái các vendor là pass khi đã có trong danh sách này, còn lại sẽ là failed kỹ thuật
        // update state of vendor in package
        boolean isChange = check.get(0).getIsChange() != null && check.get(0).getIsChange();
        List<String> vendorCodes = check.stream().map(EvaluationDocument::getVendorCode).collect(Collectors.toList());
        StaticContextAccessor.getBean(BiddingPackageVendorService.class).updateEvaluationStateAll(
                cid, biddingCode, vendorCodes, BpVendorEvaluationStateEnum.PASS_TECHNICAL.getValue(),
                BpVendorEvaluationStateEnum.FAILED_TECHNICAL.getValue());

        Set<String> evaluationDocumentIds = new HashSet<>();
        Instant now = Instant.now();
        boolean done = false;
        int element = 1;
        Map<String, String> partCodeComment = new HashMap<>();
        for (EvaluationDocument e : check) {
            if (!partCodeComment.containsKey(e.getPartCode())) {
                partCodeComment.put(e.getPartCode(), command.getComment().get(element - 1));
                element++;
            }
            if (e.getPartCode() != null) {
                e.setComment(partCodeComment.get(e.getPartCode()));
            }
            evaluationDocumentIds.add(e.getId());
            if (e.getEvaluationDate() == null) {
                e.setEvaluationDate(now);
            }
            done = e.isDone();
        }
        //kiểm tra xem có các tiêu chí k
        List<EvaluationDocumentDetail> listEvaluation = evaluationDocumentDetailRepository.findByEvaluationDocumentIdInAndStatus(evaluationDocumentIds, Constants.ENTITY_ACTIVE);

        if (listEvaluation.size() == 0 && !done) {
            List<EvaluationDocumentDetail> result = new ArrayList<>();
            Map<String, BigDecimal> vendorTotal = new HashMap<>(); // <vendorCode, total>
            Map<String, String> vendorRank = new HashMap<>(); // <vendorCode, total>
            Map<String, BigDecimal> vendorPrice = new HashMap<>(); // <vendorCode, total>
            String checkPriceOrMark = "";
            Map<String, Integer> countPass = new HashMap<>();
            Map<String, Integer> countPassTotal = new HashMap<>();

            //nếu chưa có thì tạo mới
            for (EvaluationDocumentDetailCommand i : command.getDetails()) {
                EvaluationDocumentDetail evaluationDocumentDetail = EvaluationDocumentDetail.builder()
                        .evaluationDocumentId(i.getEvaluationDocumentId())
                        .pass(i.getPass())
                        .note(i.getNote())
                        .evaluationId(i.getEvaluationId())
                        .evaluationCode(i.getEvaluationCode())
                        .keyFinance(i.getKeyFinance())
                        .vendorCode(i.getVendorCode())
                        .value(i.getValue()) // lưu về giá
                        .text(i.getText())
                        .score(i.getScore())
                        .maxScore(i.getMaxScore())
                        .minScore(i.getMinScore())
                        .companyId(cid)
                        .createBy(uid)
                        .partCode(i.getPartCode())
                        .createDate(Instant.now())
                        .build();
                //check loại đánh giá là đat/không đạt
                if (check.get(0).getEvaluationMethod().equals("PASS_OR_FAIL") && check.get(0).getEvaluationType().contains("KTTHL")) {
                    if (countPassTotal.get(i.getEvaluationDocumentId()) == null) {
                        countPassTotal.put(i.getEvaluationDocumentId(), 0);
                    } else {
                        Integer count = countPassTotal.get(i.getEvaluationDocumentId());
                        count++;
                        countPassTotal.put(i.getEvaluationDocumentId(), count);
                    }

                    if (countPass.get(i.getEvaluationDocumentId()) == null) {
                        countPass.put(i.getEvaluationDocumentId(), 0);
                    } else {
                        Integer count = countPass.get(i.getEvaluationDocumentId());
                        count++;
                        countPass.put(i.getEvaluationDocumentId(), count);
                    }
                } else if (check.get(0).getEvaluationMethod().equals("PASS_OR_FAIL")) {
                    //if (evaluationMethod.equals("PASS_OR_FAIL")) {
                    // check loại đánh giá là đat/không đạt

                    if (countPassTotal.get(i.getEvaluationDocumentId()) == null) {
                        countPassTotal.put(i.getEvaluationDocumentId(), 0);
                    } else {
                        Integer count = countPassTotal.get(i.getEvaluationDocumentId());
                        count++;
                        countPassTotal.put(i.getEvaluationDocumentId(), count);
                    }

                    if (i.getPass() == null) continue;
                    if (List.of("YES", "NA").contains(i.getPass().toUpperCase())) {
                        if (countPass.get(i.getEvaluationDocumentId()) == null) {
                            countPass.put(i.getEvaluationDocumentId(), 0);
                        } else {
                            Integer count = countPass.get(i.getEvaluationDocumentId());
                            count++;
                            countPass.put(i.getEvaluationDocumentId(), count);
                        }
                    }
                }

                if ((check.get(0).getEvaluationMethod().equals("GTN") || check.get(0).getEvaluationMethod().equals("KHKTG"))
                        && evaluationDocumentDetail.getKeyFinance() != null) {
                    if (evaluationDocumentDetail.getKeyFinance().equals("GTN_GDTSSL") && i.getValue() != null) {
                        vendorTotal.put(i.getVendorCode() + i.getPartCode(), i.getValue());
                        vendorPrice.put(i.getVendorCode() + i.getPartCode(), i.getValue());
                        checkPriceOrMark = "price";
                    }
                    if (evaluationDocumentDetail.getKeyFinance().equals("KHKTG_GDTSSL") && i.getValue() != null) {
                        vendorPrice.put(i.getVendorCode() + i.getPartCode(), i.getValue());
                    }
                    if (evaluationDocumentDetail.getKeyFinance().equals("KHKTG_DTH") && i.getValue() != null) {
                        vendorTotal.put(i.getVendorCode() + i.getPartCode(), i.getValue());
                        checkPriceOrMark = "mark";
                    }
                    if ((evaluationDocumentDetail.getKeyFinance().equals("KHKTG_XH")
                            || evaluationDocumentDetail.getKeyFinance().equals("GTN_XH"))
                            && i.getValue() != null) {
                        vendorRank.put(i.getVendorCode() + i.getPartCode(), i.getText());
                    }
                    if ((evaluationDocumentDetail.getKeyFinance().equals("KHKTG_GDT")
                            || evaluationDocumentDetail.getKeyFinance().equals("GTN_GDT"))
                            && i.getValue() != null) {
                        evaluationDocumentDetail.setText(String.valueOf(i.getValue()));
                    }
                }
                result.add(evaluationDocumentDetail);
            }

            for (EvaluationDocument evaluationDocument : check) {
                if (check.get(0).getEvaluationMethod().equals("PASS_OR_FAIL")) {
                    if (Objects.equals(countPass.get(evaluationDocument.getId()), countPassTotal.get(evaluationDocument.getId()))) {
                        evaluationDocument.setResult("PASS");
                    } else evaluationDocument.setResult("FAIL");
                }
            }
            //update rank by vendor
            if (!isChange) {
                for (String vendorCode : vendorTotal.keySet()) {
                    int i = 1;
                    for (String item : vendorTotal.keySet()) {
                        boolean equals = vendorCode.substring(vendorCode.length() - 1).equals(item.substring(item.length() - 1));

                        if (vendorTotal.get(vendorCode).compareTo(vendorTotal.get(item)) > 0 && vendorTotal.get(item).compareTo(new BigDecimal(0)) > 0
                                && equals
                                && checkPriceOrMark.equals("price")) {
                            i++;
                        }

                        if (vendorTotal.get(vendorCode).compareTo(vendorTotal.get(item)) < 0 && vendorTotal.get(item).compareTo(new BigDecimal(0)) > 0
                                && equals
                                && checkPriceOrMark.equals("mark")) {
                            i++;
                        }
                    }
                    for (EvaluationDocument evaluationDocument : check) {
                        if (vendorCode.equals(evaluationDocument.getVendorCode() + evaluationDocument.getPartCode())) {
                            if (vendorTotal.get(vendorCode).compareTo(new BigDecimal(0)) == 0) {
                                evaluationDocument.setRank("NA");
                                evaluationDocument.setResult("FAIL");
                                evaluationDocument.setAfterPrice(new BigDecimal(0));
                            } else {
                                evaluationDocument.setRank(String.valueOf(i));
                                evaluationDocument.setResult("PASS");
                                evaluationDocument.setAfterPrice(vendorPrice.get(vendorCode));
                            }

                        }

                    }
                }
            } else {
                for (String vendorCode : vendorRank.keySet()) {
                    for (EvaluationDocument evaluationDocument : check) {
                        if (vendorCode.equals(evaluationDocument.getVendorCode() + evaluationDocument.getPartCode())) {
                            if (vendorRank.get(vendorCode).compareTo("0") == 0) {
                                evaluationDocument.setRank("NA");
                                evaluationDocument.setResult("FAIL");
                                evaluationDocument.setAfterPrice(new BigDecimal(0));
                            } else {
                                evaluationDocument.setRank(vendorRank.get(vendorCode));
                                evaluationDocument.setResult("PASS");
                                evaluationDocument.setAfterPrice(vendorPrice.get(vendorCode));
                            }

                        }
                    }
                }
            }

            repository.saveAll(check);
            return evaluationDocumentDetailRepository.saveAll(result);
        } else if (done) {
            //need disable all evaluation and create evaluation with new version
            List<EvaluationDocument> listNewEvaluation = new ArrayList<>();
            Map<String, String> mapperIds = new HashMap<>();
            for (EvaluationDocument e : check) {

                EvaluationDocument newEva = EvaluationDocument.builder()
                        .employeeId(e.getEmployeeId())
                        .employeeName(e.getEmployeeName())
                        .vendorCode(e.getVendorCode())
                        .vendorName(e.getVendorName())
                        .vendorShortName(e.getVendorShortName())
                        .biddingCode(e.getBiddingCode())
                        .type(e.getType())
                        .evaluationId(e.getEvaluationId())
                        .evaluationType(e.getEvaluationType())
                        .evaluationName(e.getEvaluationName())
                        .evaluationMethod(e.getEvaluationMethod())
                        .companyId(cid)
                        .employeeName(e.getEmployeeName())
                        .maxScore(e.getMaxScore())
                        .minScore(e.getMinScore())
                        .createBy(uid)
                        .done(false)
                        .quotationPrice(e.getQuotationPrice())
                        .createDate(Instant.now())
                        .finalEvaluation(e.getFinalEvaluation())
                        .partCode(e.getPartCode())
                        .quotationPrice(e.getQuotationPrice())
                        .state("PENDING")
                        .groupEvaluation(e.getGroupEvaluation())
                        .reOffer(e.getReOffer())
                        .active(true)
                        .numberEva(e.getNumberEva())
                        .build();

                newEva.setTask(e.getTask() + 1);

                listNewEvaluation.add(newEva);

                e.setActive(false);
            }

            List<EvaluationDocument> newEva = repository.saveAll(listNewEvaluation);

            //mapping id old with id new
            // mapping đánh giá cũ và đánh giá mới
            for (EvaluationDocument i : check) {
                for (EvaluationDocument j : newEva) {
                    if (i.getType().equals("TC")) {
                        //check xem có phải đánh giá kĩ thuật k
                        if (i.getVendorCode().equals(j.getVendorCode()) && i.getPartCode().equals(j.getPartCode())) {
                            mapperIds.put(i.getId(), j.getId());
                        }
                    }
                }
            }


            // create new evaluation
            List<EvaluationDocumentDetail> result = new ArrayList<>();
            Map<String, BigDecimal> vendorTotal = new HashMap<>(); // <vendorCode, total>
            Map<String, String> vendorRank = new HashMap<>(); // <vendorCode, total> //rank của vendor với loại là chỉnh sửa tiêu chí
            Map<String, BigDecimal> vendorPrice = new HashMap<>(); // <vendorCode, total>
            String checkPriceOrMark = "";
            Map<String, Integer> countPass = new HashMap<>();
            Map<String, Integer> countPassTotal = new HashMap<>();

            //nếu chưa có thì tạo mới
            for (EvaluationDocumentDetailCommand i : command.getDetails()) {
                EvaluationDocumentDetail evaluationDocumentDetail = EvaluationDocumentDetail.builder()
                        .evaluationDocumentId(mapperIds.get(i.getEvaluationDocumentId()))
                        .pass(i.getPass())
                        .note(i.getNote())
                        .evaluationId(i.getEvaluationId())
                        .evaluationCode(i.getEvaluationCode())
                        .keyFinance(i.getKeyFinance())
                        .vendorCode(i.getVendorCode())
                        .value(i.getValue()) // lưu về giá
                        .text(i.getText())
                        .score(i.getScore())
                        .maxScore(i.getMaxScore())
                        .minScore(i.getMinScore())
                        .companyId(cid)
                        .createBy(uid)
                        .partCode(i.getPartCode())
                        .createDate(Instant.now())
                        .build();
                //check loại đánh giá là đat/không đạt
                if (check.get(0).getEvaluationMethod().equals("PASS_OR_FAIL") && check.get(0).getEvaluationType().contains("KTTHL")) {
                    if (countPassTotal.get(i.getEvaluationDocumentId()) == null) {
                        countPassTotal.put(i.getEvaluationDocumentId(), 0);
                    } else {
                        Integer count = countPassTotal.get(i.getEvaluationDocumentId());
                        count++;
                        countPassTotal.put(i.getEvaluationDocumentId(), count);
                    }

                    if (countPass.get(i.getEvaluationDocumentId()) == null) {
                        countPass.put(i.getEvaluationDocumentId(), 0);
                    } else {
                        Integer count = countPass.get(i.getEvaluationDocumentId());
                        count++;
                        countPass.put(i.getEvaluationDocumentId(), count);
                    }
                } else if (check.get(0).getEvaluationMethod().equals("PASS_OR_FAIL")) {
                    //if (evaluationMethod.equals("PASS_OR_FAIL")) {
                    // check loại đánh giá là đat/không đạt

                    if (countPassTotal.get(i.getEvaluationDocumentId()) == null) {
                        countPassTotal.put(i.getEvaluationDocumentId(), 0);
                    } else {
                        Integer count = countPassTotal.get(i.getEvaluationDocumentId());
                        count++;
                        countPassTotal.put(i.getEvaluationDocumentId(), count);
                    }

                    if (i.getPass() == null) continue;
                    if (List.of("YES", "NA").contains(i.getPass().toUpperCase())) {
                        if (countPass.get(i.getEvaluationDocumentId()) == null) {
                            countPass.put(i.getEvaluationDocumentId(), 0);
                        } else {
                            Integer count = countPass.get(i.getEvaluationDocumentId());
                            count++;
                            countPass.put(i.getEvaluationDocumentId(), count);
                        }
                    }
                }

                if ((check.get(0).getEvaluationMethod().equals("GTN") || check.get(0).getEvaluationMethod().equals("KHKTG"))
                        && evaluationDocumentDetail.getKeyFinance() != null) {
                    if (evaluationDocumentDetail.getKeyFinance().equals("GTN_GDTSSL") && i.getValue() != null) {
                        vendorTotal.put(i.getVendorCode() + i.getPartCode(), i.getValue());
                        vendorPrice.put(i.getVendorCode() + i.getPartCode(), i.getValue());
                        checkPriceOrMark = "price";
                    }
                    if (evaluationDocumentDetail.getKeyFinance().equals("KHKTG_GDTSSL") && i.getValue() != null) {
                        vendorPrice.put(i.getVendorCode() + i.getPartCode(), i.getValue());
                    }
                    if (evaluationDocumentDetail.getKeyFinance().equals("KHKTG_DTH") && i.getValue() != null) {
                        vendorTotal.put(i.getVendorCode() + i.getPartCode(), i.getValue());
                        checkPriceOrMark = "mark";
                    }
                    if ((evaluationDocumentDetail.getKeyFinance().equals("KHKTG_XH")
                            || evaluationDocumentDetail.getKeyFinance().equals("GTN_XH"))
                            && i.getValue() != null) {
                        vendorRank.put(i.getVendorCode() + i.getPartCode(), i.getText());
                    }
                }
                result.add(evaluationDocumentDetail);
            }
            // nếu là đạt hhoặc k đạt thì thực hiện check xem đạt k
            for (EvaluationDocument evaluationDocument : newEva) {
                if (check.get(0).getEvaluationMethod().equals("PASS_OR_FAIL")) {
                    if (Objects.equals(countPass.get(evaluationDocument.getId()), countPassTotal.get(evaluationDocument.getId()))) {
                        evaluationDocument.setResult("PASS");
                    } else evaluationDocument.setResult("FAIL");
                }
            }
            //update rank by vendor
            if (!isChange) {
                for (String vendorCode : vendorTotal.keySet()) {
                    int i = 1;
                    for (String item : vendorTotal.keySet()) {
                        boolean equals = vendorCode.substring(vendorCode.length() - 1).equals(item.substring(item.length() - 1));

                        if (vendorTotal.get(vendorCode).compareTo(vendorTotal.get(item)) > 0 && vendorTotal.get(item).compareTo(new BigDecimal(0)) > 0
                                && equals
                                && checkPriceOrMark.equals("price")) {
                            i++;
                        }

                        if (vendorTotal.get(vendorCode).compareTo(vendorTotal.get(item)) < 0 && vendorTotal.get(item).compareTo(new BigDecimal(0)) > 0
                                && equals
                                && checkPriceOrMark.equals("mark")) {
                            i++;
                        }
                    }
                    for (EvaluationDocument evaluationDocument : check) {
                        if (vendorCode.equals(evaluationDocument.getVendorCode() + evaluationDocument.getPartCode())) {
                            if (vendorTotal.get(vendorCode).compareTo(new BigDecimal(0)) == 0) {
                                evaluationDocument.setRank("NA");
                                evaluationDocument.setResult("FAIL");
                                evaluationDocument.setAfterPrice(new BigDecimal(0));
                            } else {
                                evaluationDocument.setRank(String.valueOf(i));
                                evaluationDocument.setResult("PASS");
                                evaluationDocument.setAfterPrice(vendorPrice.get(vendorCode));
                            }

                        }

                    }
                }
            }
            //bộ tiêu chí đánh giá bị thay đổi
            else {
                for (String vendorCode : vendorRank.keySet()) {
                    for (EvaluationDocument evaluationDocument : check) {
                        if (vendorCode.equals(evaluationDocument.getVendorCode() + evaluationDocument.getPartCode())) {
                            if (vendorRank.get(vendorCode).compareTo("0") == 0) {
                                evaluationDocument.setRank("NA");
                                evaluationDocument.setResult("FAIL");
                                evaluationDocument.setAfterPrice(new BigDecimal(0));
                            } else {
                                evaluationDocument.setRank(String.valueOf(vendorRank.get(vendorCode)));
                                evaluationDocument.setResult("PASS");
                                evaluationDocument.setAfterPrice(vendorPrice.get(vendorCode));
                            }

                        }
                    }
                }
            }

            repository.saveAll(check);
            repository.saveAll(newEva);
            return evaluationDocumentDetailRepository.saveAll(result);
        } else {

//            Map<String, Long> vendorTotal = new HashMap<>(); // <vendorCode, total>
            // nếu đã có thì thực hiện cập nhật lại thông tin
            Map<String, BigDecimal> vendorTotal = new HashMap<>(); // <vendorCode, total>
            Map<String, BigDecimal> vendorPrice = new HashMap<>();
            Map<String, String> vendorRank = new HashMap<>();
            String checkPriceOrMark = "";
            Map<String, Integer> countPass = new HashMap<>();
            Map<String, Integer> countPassTotal = new HashMap<>();

            for (EvaluationDocumentDetailCommand i : command.getDetails()) {
                for (EvaluationDocumentDetail evaluationDocumentDetail : listEvaluation) {
                    if (i.getId() != null && i.getId().equals(evaluationDocumentDetail.getId())) {
                        evaluationDocumentDetail.setNote(i.getNote());
                        evaluationDocumentDetail.setValue(i.getValue());
                        evaluationDocumentDetail.setText(i.getText());
                        evaluationDocumentDetail.setVendorCode(i.getVendorCode());
                        evaluationDocumentDetail.setPass(i.getPass());
                        evaluationDocumentDetail.setScore(i.getScore());
                        evaluationDocumentDetail.setModifiedDate(Instant.now());
                        evaluationDocumentDetail.setUpdateBy(uid);

                        //check loại đánh giá là đat/không đạt
                        if (check.get(0).getEvaluationMethod().equals("PASS_OR_FAIL") && check.get(0).getEvaluationType().contains("KTTHL")) {

                            if (countPassTotal.get(i.getEvaluationDocumentId()) == null) {
                                countPassTotal.put(i.getEvaluationDocumentId(), 0);
                            } else {
                                Integer count = countPassTotal.get(i.getEvaluationDocumentId());
                                count++;
                                countPassTotal.put(i.getEvaluationDocumentId(), count);
                            }

                            if (countPass.get(i.getEvaluationDocumentId()) == null) {
                                countPass.put(i.getEvaluationDocumentId(), 0);
                            } else {
                                Integer count = countPass.get(i.getEvaluationDocumentId());
                                count++;
                                countPass.put(i.getEvaluationDocumentId(), count);
                            }
                        } else if (check.get(0).getEvaluationMethod().equals("PASS_OR_FAIL")) { //if (evaluationMethod.equals("PASS_OR_FAIL")) {
                            // check loại đánh giá là đat/không đạt

                            if (countPassTotal.get(i.getEvaluationDocumentId()) == null) {
                                countPassTotal.put(i.getEvaluationDocumentId(), 0);
                            } else {
                                Integer count = countPassTotal.get(i.getEvaluationDocumentId());
                                count++;
                                countPassTotal.put(i.getEvaluationDocumentId(), count);
                            }

                            if (i.getPass() == null) continue;
                            if (List.of("YES", "NA").contains(i.getPass().toUpperCase())) {
                                if (countPass.get(i.getEvaluationDocumentId()) == null) {
                                    countPass.put(i.getEvaluationDocumentId(), 0);
                                } else {
                                    Integer count = countPass.get(i.getEvaluationDocumentId());
                                    count++;
                                    countPass.put(i.getEvaluationDocumentId(), count);
                                }
                            }
                        }

                        if ((check.get(0).getEvaluationMethod().equals("GTN") || check.get(0).getEvaluationMethod().equals("KHKTG"))
                                && evaluationDocumentDetail.getKeyFinance() != null) {
                            if (evaluationDocumentDetail.getKeyFinance().equals("GTN_GDTSSL")) {
                                vendorTotal.put(i.getVendorCode() + i.getPartCode(), i.getValue());
                                vendorPrice.put(i.getVendorCode() + i.getPartCode(), i.getValue());
                                checkPriceOrMark = "price";
                            }
                            if (evaluationDocumentDetail.getKeyFinance().equals("KHKTG_GDTSSL")) {
                                vendorPrice.put(i.getVendorCode() + i.getPartCode(), i.getValue());
                            }
                            if (evaluationDocumentDetail.getKeyFinance().equals("KHKTG_DTH")) {
                                vendorTotal.put(i.getVendorCode() + i.getPartCode(), i.getValue());
                                checkPriceOrMark = "mark";
                            }
                            if ((evaluationDocumentDetail.getKeyFinance().equals("KHKTG_XH")
                                    || evaluationDocumentDetail.getKeyFinance().equals("GTN_XH"))
                                    && i.getValue() != null) {
                                vendorRank.put(i.getVendorCode() + i.getPartCode(), i.getText());
                            }
                        }
                    }
                }
            }

            for (EvaluationDocument evaluationDocument : check) {
                if (check.get(0).getEvaluationMethod().equals("PASS_OR_FAIL")) {
                    if (countPass.get(evaluationDocument.getId()) == countPassTotal.get(evaluationDocument.getId())) {
                        evaluationDocument.setResult("PASS");
                    } else evaluationDocument.setResult("FAIL");
                }
            }
            if (!isChange) {
                for (String vendorCode : vendorTotal.keySet()) {
                    int i = 1;
                    for (String item : vendorTotal.keySet()) {
                        boolean equals = vendorCode.substring(vendorCode.length() - 1).equals(item.substring(item.length() - 1));

                        if (vendorTotal.get(vendorCode).compareTo(vendorTotal.get(item)) > 0 && vendorTotal.get(item).compareTo(new BigDecimal(0)) > 0
                                && equals
                                && checkPriceOrMark.equals("price")) {
                            i++;
                        }

                        if (vendorTotal.get(vendorCode).compareTo(vendorTotal.get(item)) < 0 && vendorTotal.get(item).compareTo(new BigDecimal(0)) > 0
                                && equals
                                && checkPriceOrMark.equals("mark")) {
                            i++;
                        }
                    }
                    for (EvaluationDocument evaluationDocument : check) {
                        if (vendorCode.equals(evaluationDocument.getVendorCode() + evaluationDocument.getPartCode())) {
                            if (vendorTotal.get(vendorCode).compareTo(new BigDecimal(0)) == 0) {
                                evaluationDocument.setRank("NA");
                                evaluationDocument.setResult("FAIL");
                                evaluationDocument.setAfterPrice(new BigDecimal(0));
                            } else {
                                evaluationDocument.setRank(String.valueOf(i));
                                evaluationDocument.setResult("PASS");
                                evaluationDocument.setAfterPrice(vendorPrice.get(vendorCode));
                            }

                        }
                    }
                }
            } else {
                for (String vendorCode : vendorRank.keySet()) {
                    for (EvaluationDocument evaluationDocument : check) {
                        if (vendorCode.equals(evaluationDocument.getVendorCode() + evaluationDocument.getPartCode())) {
                            if (vendorRank.get(vendorCode).compareTo("0") == 0) {
                                evaluationDocument.setRank("NA");
                                evaluationDocument.setResult("FAIL");
                                evaluationDocument.setAfterPrice(new BigDecimal(0));
                            } else {
                                evaluationDocument.setRank(String.valueOf(vendorRank.get(vendorCode)));
                                evaluationDocument.setResult("PASS");
                                evaluationDocument.setAfterPrice(vendorPrice.get(vendorCode));
                            }
                        }
                    }
                }
            }

            repository.saveAll(check);
            return evaluationDocumentDetailRepository.saveAll(listEvaluation);
        }
    }

//    public List<EvaluationDocument> checkPassDGTHL(Long cid, String biddingCode, String reOffer) {
//        List<EvaluationDocument> check = repository.findByCompanyIdAndBiddingCodeAndTypeAndEvaluationTypeAndStatusAndReOfferAndActive(cid, biddingCode, "TC", "DGTHLHSDXTC", Constants.ENTITY_ACTIVE, reOffer, true);
//        return check;
//    }

    @Transactional
    public EvaluationDocumentDetailDto getEvaluationDetail(Long cid, String uid, String evaluationDocumentId) {

        EvaluationDocumentDetailDto dto = new EvaluationDocumentDetailDto();
        Optional<EvaluationDocument> evaluationDocument = repository.findByCompanyIdAndIdAndStatus(cid, evaluationDocumentId, Constants.ENTITY_ACTIVE);

        if (evaluationDocument.isEmpty()) {
            throw new BusinessException(ValidationCode.not_found);
        }
        Set<String> partCode = new HashSet<>();
        Boolean splitPart = false;
        dto.setEvaluationType(evaluationDocument.get().getEvaluationType());
        dto.setComment(evaluationDocument.get().getComment());
        dto.setEmployeeId(evaluationDocument.get().getEmployeeId());
        dto.setEmployeeName(evaluationDocument.get().getEmployeeName());
        if (evaluationDocument.get().getFinalEvaluation()) {
            List<String> vendorCodes = List.of(evaluationDocument.get().getVendorCode().split(";"));
            List<EvaluationDocument> checkCreate = repository.findByCompanyIdAndEvaluationTypeAndVendorCodeInAndDoneAndStatusAndActive(
                    cid, evaluationDocument.get().getEvaluationType(), vendorCodes, true, Constants.ENTITY_ACTIVE, true);
            if (checkCreate.size() != vendorCodes.size()) {
                throw new BusinessException(BusinessCode.cannot_evaluation_because_vendor_list_not_match);
            }
        }
        if (evaluationDocument.get().getSplitPart() != null) {
            splitPart = evaluationDocument.get().getSplitPart();
        }

        List<EvaluationDocumentDetail> listEvaluation = evaluationDocumentDetailRepository.findByEvaluationDocumentIdAndStatus(evaluationDocumentId, Constants.ENTITY_ACTIVE);
        if (listEvaluation.size() == 0) {

            List<String> vendors = List.of(evaluationDocument.get().getVendorCode().split(";"));
            for (String vendor : vendors) {
                //nếu chưa có thì tạo mới
                // lấy hàm lấy thông tin bên chỗ a Thắng
                Page<EvaluationCriteriaDto> pageDetail = evaluationCriteriaService.filterByEvaluationType(cid, evaluationDocument.get().getEvaluationId(), Pageable.unpaged());

                for (EvaluationCriteriaDto i : pageDetail.getContent()) {
                    if (splitPart && evaluationDocument.get().getFinalEvaluation()) {
                        if (i.getPartCode().equals(evaluationDocument.get().getPartCode())) {
                            continue;
                        }
                    }
                    EvaluationDocumentDetail evaluationDocumentDetail = EvaluationDocumentDetail.builder()
                            .evaluationDocumentId(evaluationDocumentId)
                            .evaluationId(i.getId())
                            .belong(i.getBelong())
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
                    if (i.getPartCode() != null) {
                        splitPart = true;
                        partCode.add(i.getPartCode());
                    }
                }
                dto.setSplitPart(splitPart);
                dto.setPartCode(partCode);
                dto.setDetails(listEvaluation);
            }
        } else {
            dto.setDetails(listEvaluation);
        }
        return dto;
    }

    @Transactional
    public VendorEvaluationFinanceDto getEvaluationDetailFinance(Long cid, String uid, String biddingCode, String evaluationType, String reOffer, Integer task, String employeeId, Boolean finalEvaluation) {
        VendorEvaluationFinanceDto dto = new VendorEvaluationFinanceDto();
        List<VendorEvaluationFinancePartDto> listResult = new ArrayList<>();
        List<EvaluationDocument> evaluationDocument;
        List<EvaluationDocumentDetail> listEvaluation;
        String empId = employeeId.equals("0") ? uid : employeeId;

        List<EvaluationDocument> evaTech;
        if (task == null) {
            if (finalEvaluation) {
                evaluationDocument = repository.findByCompanyIdAndBiddingCodeAndTypeAndEvaluationTypeAndStatusAndReOfferAndActiveAndFinalEvaluation
                        (cid, biddingCode, "TC", evaluationType, Constants.ENTITY_ACTIVE, reOffer, true, true);
            } else {
                evaluationDocument = repository.findByCompanyIdAndBiddingCodeAndTypeAndEvaluationTypeAndStatusAndReOfferAndActive
                        (cid, biddingCode, "TC", evaluationType, Constants.ENTITY_ACTIVE, reOffer, true);
            }
//            evaluationDocument = repository.findByCompanyIdAndBiddingCodeAndTypeAndEvaluationTypeAndStatusAndReOfferAndActive(cid, biddingCode, "TC", evaluationType, Constants.ENTITY_ACTIVE, reOffer, true);
            evaTech = repository.findByCompanyIdAndBiddingCodeAndTypeAndEvaluationTypeAndFinalEvaluationAndStatusAndActive(cid, biddingCode, "KT", "DGKT", true, Constants.ENTITY_ACTIVE, true);
        } else {
            // get old version
            // lấy phiên bản cũ của đánh giá tài chính

            if (finalEvaluation) {
                evaluationDocument = repository.findByCompanyIdAndBiddingCodeAndTypeAndEvaluationTypeAndStatusAndReOfferAndTaskAndFinalEvaluation
                        (cid, biddingCode, "TC", evaluationType, Constants.ENTITY_ACTIVE, reOffer, task, finalEvaluation);
            } else {
                evaluationDocument = repository.findByCompanyIdAndBiddingCodeAndTypeAndEvaluationTypeAndStatusAndReOfferAndTaskAndEmployeeId
                        (cid, biddingCode, "TC", evaluationType, Constants.ENTITY_ACTIVE, reOffer, task, empId);
            }
//            evaluationDocument = repository.findByCompanyIdAndBiddingCodeAndTypeAndEvaluationTypeAndStatusAndReOfferAndTask(cid, biddingCode, "TC", evaluationType, Constants.ENTITY_ACTIVE, reOffer, task);
            if (evaluationDocument.size() == 0) {
                return new VendorEvaluationFinanceDto();
            }
            evaTech = repository.findByCompanyIdAndBiddingCodeAndTypeAndEvaluationTypeAndFinalEvaluationAndStatusAndVersionBidding(cid, biddingCode, "KT", "DGKT", true, Constants.ENTITY_ACTIVE, evaluationDocument.get(0).getVersionBidding());

            Set<String> idOlds = new HashSet<>();
            Set<String> partCodesOld = new HashSet<>();
            Map<String, String> commentOld = new HashMap<>();

            Map<String, EvaluationDocument> evaluationDocumentIdsOld = new HashMap<>();
            for (EvaluationDocument i : evaluationDocument) {
                idOlds.add(i.getId());
                partCodesOld.add(i.getPartCode());
                commentOld.put(i.getPartCode(), i.getComment());
            }
            listEvaluation = evaluationDocumentDetailRepository.findByEvaluationDocumentIdInAndStatus(idOlds, Constants.ENTITY_ACTIVE);

            for (EvaluationDocument item : evaluationDocument) {
                evaluationDocumentIdsOld.put(item.getId(), item);
            }

            for (String i : partCodesOld) {
                VendorEvaluationFinancePartDto vendorEvaluationFinancePartDto = new VendorEvaluationFinancePartDto();
                vendorEvaluationFinancePartDto.setPartCode(i);
                vendorEvaluationFinancePartDto.setComment(commentOld.get(i));
                vendorEvaluationFinancePartDto.setVendors(new ArrayList<>());
                listResult.add(vendorEvaluationFinancePartDto);
            }

            Map<String, Long> techScoreOld = new HashMap<>();
            for (EvaluationDocument document : evaTech) {
                techScoreOld.put(document.getVendorCode() + document.getPartCode(), document.getTechScore());
            }

            return getOldFinance(listEvaluation, evaluationDocumentIdsOld, listResult, techScoreOld, evaluationDocument.get(0).getEvaluationDate(), evaluationDocument.get(0).getEvaluationName(), evaluationType);
        }

        Map<String, Long> techScore = new HashMap<>();
        for (EvaluationDocument document : evaTech) {
            techScore.put(document.getVendorCode() + document.getPartCode(), document.getTechScore());
        }

        if (evaluationDocument.isEmpty()) {
            throw new BusinessException(cannot_find_history_evaluation);
        }
        Map<String, EvaluationDocument> evaluationDocumentIds = new HashMap<>();
        Map<String, List<EvaluationDocument>> listPart = new HashMap<>();
        Map<String, String> comment = new HashMap<>();
        Set<String> partCodes = new HashSet<>();
        Instant evaluationDate = evaluationDocument.get(0).getEvaluationDate();
        String evaluationName = evaluationDocument.get(0).getEvaluationName();
        List<EvaluationDocument> evaluationDocumentFilter = new ArrayList<>();

        evaluationDocumentFilter = new ArrayList<>(evaluationDocument);

        for (EvaluationDocument i : evaluationDocumentFilter) {
            evaluationDocumentIds.put(i.getId(), i);
            partCodes.add(i.getPartCode());
            comment.put(i.getPartCode(), i.getComment());
            if (listPart.get(i.getPartCode()) == null) {
                listPart.put(i.getPartCode(), List.of(i));
            } else {
                List<EvaluationDocument> items = new ArrayList<>(listPart.get(i.getPartCode()));
                items.add(i);
                listPart.put(i.getPartCode(), items);
            }
        }
        //filter by partCode

        for (String i : partCodes) {
            VendorEvaluationFinancePartDto vendorEvaluationFinancePartDto = new VendorEvaluationFinancePartDto();
            vendorEvaluationFinancePartDto.setPartCode(i);
            vendorEvaluationFinancePartDto.setComment(comment.get(i));
            vendorEvaluationFinancePartDto.setVendors(new ArrayList<>());
            listResult.add(vendorEvaluationFinancePartDto);

        }

        listEvaluation = evaluationDocumentDetailRepository.findByEvaluationDocumentIdInAndStatus(evaluationDocumentIds.keySet(), Constants.ENTITY_ACTIVE);

        if (listEvaluation.size() == 0) {
            Map<String, Boolean> checkItemDup = new HashMap<>();
            Map<String, EvaluationDocumentDetail> itemCommon = new HashMap<>();

            for (String evaluationId : evaluationDocumentIds.keySet()) {
                //nếu chưa có thì tạo mới
                // lấy hàm lấy thông tin bên chỗ a Thắng

                Page<EvaluationCriteriaDto> pageDetail = evaluationCriteriaService.filterByEvaluationType(cid, evaluationDocumentIds.get(evaluationId).getEvaluationId(), Pageable.unpaged());
                for (EvaluationCriteriaDto i : pageDetail.getContent()) {

                    EvaluationDocumentDetail evaluationDocumentDetail = EvaluationDocumentDetail.builder()
                            .evaluationDocumentId(evaluationId)
                            .evaluationId(i.getId())
                            .evaluationCode(i.getEvaluationContent())
                            .vendorCode(evaluationDocumentIds.get(evaluationId).getVendorCode())
                            .partCode(evaluationDocumentIds.get(evaluationId).getPartCode())
                            .keyFinance(i.getShortenCode())
                            .text(i.getText())
                            .belong(i.getBelong())
                            .build();

                    if (evaluationDocumentDetail.getKeyFinance() != null && (!evaluationDocumentDetail.getKeyFinance().equals("GTN_GDT") || !evaluationDocumentDetail.getKeyFinance().equals("KHKTG_GDT"))) {
                        evaluationDocumentDetail.setValue(new BigDecimal(0));
                    }

                    if (evaluationDocumentDetail.getKeyFinance() != null && (evaluationDocumentDetail.getKeyFinance().equals("GTN_GDT") || evaluationDocumentDetail.getKeyFinance().equals("KHKTG_GDT"))) {
                        evaluationDocumentDetail.setValue(evaluationDocumentIds.get(evaluationId).getQuotationPrice());
                    }

                    if (evaluationDocumentDetail.getKeyFinance() != null && (evaluationDocumentDetail.getKeyFinance().equals("GTN_GDTSSL") || evaluationDocumentDetail.getKeyFinance().equals("KHKTG_GDTSSL"))) {
                        evaluationDocumentDetail.setValue(evaluationDocumentIds.get(evaluationId).getQuotationPrice()
                                .subtract(evaluationDocumentIds.get(evaluationId).getSalePrice() == null ? new BigDecimal(0) : evaluationDocumentIds.get(evaluationId).getSalePrice()));
                    }

                    if (evaluationDocumentDetail.getKeyFinance() != null && (evaluationDocumentDetail.getKeyFinance().equals("GTN_GG") || evaluationDocumentDetail.getKeyFinance().equals("KHKTG_GG"))) {
                        evaluationDocumentDetail.setValue(evaluationDocumentIds.get(evaluationId).getSalePrice());
                    }

                    if (evaluationDocumentIds.get(evaluationId).getEvaluationMethod().equals("PASS_OR_FAIL")) {
                        evaluationDocumentDetail.setMaxScore(i.getScore());
                        evaluationDocumentDetail.setMinScore(0);
                    }
                    listEvaluation.add(evaluationDocumentDetail);

                }


                for (EvaluationDocumentDetail i : listEvaluation) {
                    List<VendorEvaluationFinanceVendorDto> vendors = new ArrayList<>();
                    VendorEvaluationFinanceVendorDto vendorEvaluationFinanceVendorDto = new VendorEvaluationFinanceVendorDto();
                    vendorEvaluationFinanceVendorDto.setVendor(evaluationDocumentIds.get(i.getEvaluationDocumentId()).getVendorCode());
                    vendorEvaluationFinanceVendorDto.setScoreTech(techScore.get(evaluationDocumentIds.get(evaluationId).getVendorCode() + evaluationDocumentIds.get(evaluationId).getPartCode()));
                    vendorEvaluationFinanceVendorDto.setDetails(new HashSet<>());

                    for (VendorEvaluationFinancePartDto result : listResult) {
                        if (!Objects.equals(result.getPartCode(), i.getPartCode())) {
                            continue;
                        }
                        String itemDup = evaluationDocumentIds.get(i.getEvaluationDocumentId()).getVendorCode() + "_" + result.getPartCode() + "_" + i.getEvaluationId();
                        if (checkItemDup.get(itemDup) != null) {
                            continue;
                        }
                        //fix partCode=null
                        String resultPartCode = result.getPartCode();
                        String evaluationPartCode = evaluationDocumentIds.get(i.getEvaluationDocumentId()).getPartCode();

                        if (resultPartCode != null && resultPartCode.equals(evaluationPartCode) && i.getPartCode() != null && i.getPartCode().equals(resultPartCode)) {
                            itemCommon.putIfAbsent(itemDup, i);
                            checkItemDup.put(itemDup, true);
                        }

                        Set<VendorEvaluationFinanceVendorDto> set = new HashSet<>(result.getVendors());
                        set.add(vendorEvaluationFinanceVendorDto);
                        result.setVendors(new ArrayList<>(set));
                    }
                }
            }
            for (VendorEvaluationFinancePartDto result : listResult) {
                for (EvaluationDocumentDetail i : listEvaluation) {
                    String itemDup = evaluationDocumentIds.get(i.getEvaluationDocumentId()).getVendorCode() + "_" + result.getPartCode() + "_" + i.getEvaluationId();

                    if (result.getPartCode() != null && result.getPartCode().equals(i.getPartCode())) {
                        for (VendorEvaluationFinanceVendorDto vendorDto : result.getVendors()) {
                            if (vendorDto.getVendor().equals(evaluationDocumentIds.get(i.getEvaluationDocumentId()).getVendorCode())) {
                                Set<EvaluationDocumentDetail> details = new HashSet<>(vendorDto.getDetails());
                                details.add(itemCommon.get(itemDup));
                                vendorDto.setDetails(details);
                            }
                        }
                    }

                }
            }
            dto.setEvaluationDate(evaluationDate);
            dto.setEvaluationName(evaluationName);
            dto.setEvaluationType(evaluationType);
            dto.setChange(evaluationDocument.get(0).getIsChange());
            dto.setDetails(listResult);
        } else {
            Map<String, Boolean> checkItemDup = new HashMap<>();
            Map<String, EvaluationDocumentDetail> itemCommon = new HashMap<>();

            for (EvaluationDocumentDetail i : listEvaluation) {

                VendorEvaluationFinanceVendorDto vendorEvaluationFinanceVendorDto = new VendorEvaluationFinanceVendorDto();
                vendorEvaluationFinanceVendorDto.setVendor(evaluationDocumentIds.get(i.getEvaluationDocumentId()).getVendorCode());
                vendorEvaluationFinanceVendorDto.setScoreTech(techScore.get(i.getVendorCode() + i.getPartCode()));
                vendorEvaluationFinanceVendorDto.setDetails(new HashSet<>());

                for (VendorEvaluationFinancePartDto result : listResult) {
                    if (!Objects.equals(result.getPartCode(), i.getPartCode())) {
                        continue;
                    }
                    String itemDup = evaluationDocumentIds.get(i.getEvaluationDocumentId()).getVendorCode() + "_" + result.getPartCode() + "_" + i.getEvaluationId();
                    if (checkItemDup.get(itemDup) != null) {
                        continue;
                    }
                    if (result.getPartCode().equals(evaluationDocumentIds.get(i.getEvaluationDocumentId()).getPartCode())
                            && i.getPartCode().equals(result.getPartCode())) {
                        itemCommon.putIfAbsent(itemDup, i);
                        checkItemDup.put(itemDup, true);
                    }
                    Set<VendorEvaluationFinanceVendorDto> set = new HashSet<>(result.getVendors());
                    set.add(vendorEvaluationFinanceVendorDto);
                    result.setVendors(new ArrayList<>(set));
                }
            }

            for (VendorEvaluationFinancePartDto result : listResult) {
                for (EvaluationDocumentDetail i : listEvaluation) {
                    String itemDup = evaluationDocumentIds.get(i.getEvaluationDocumentId()).getVendorCode() + "_" + result.getPartCode() + "_" + i.getEvaluationId();
                    if (result.getPartCode().equals(i.getPartCode())) {
                        for (VendorEvaluationFinanceVendorDto vendorDto : result.getVendors()) {
                            if (vendorDto.getVendor().equals(evaluationDocumentIds.get(i.getEvaluationDocumentId()).getVendorCode())) {
                                Set<EvaluationDocumentDetail> details = new HashSet<>(vendorDto.getDetails());
                                details.add(itemCommon.get(itemDup));
                                vendorDto.setDetails(details);
                            }
                        }
                    }
                }
            }
            dto.setEvaluationDate(evaluationDate);
            dto.setEvaluationName(evaluationName);
            dto.setEvaluationType(evaluationType);
            dto.setDetails(listResult);
            dto.setChange(evaluationDocument.get(0).getIsChange());
        }
        return dto;
    }

    public VendorEvaluationFinanceDto getOldFinance(List<EvaluationDocumentDetail> listEvaluation,
                                                    Map<String, EvaluationDocument> evaluationDocumentIds,
                                                    List<VendorEvaluationFinancePartDto> listResult,
                                                    Map<String, Long> techScore,
                                                    Instant evaluationDate,
                                                    String evaluationName,
                                                    String evaluationType) {
        VendorEvaluationFinanceDto dto = new VendorEvaluationFinanceDto();
        Map<String, Boolean> checkItemDup = new HashMap<>();
        Map<String, EvaluationDocumentDetail> itemCommon = new HashMap<>();

        for (EvaluationDocumentDetail i : listEvaluation) {

            VendorEvaluationFinanceVendorDto vendorEvaluationFinanceVendorDto = new VendorEvaluationFinanceVendorDto();
            vendorEvaluationFinanceVendorDto.setVendor(evaluationDocumentIds.get(i.getEvaluationDocumentId()).getVendorCode());
            vendorEvaluationFinanceVendorDto.setScoreTech(techScore.get(i.getVendorCode() + i.getPartCode()));
            vendorEvaluationFinanceVendorDto.setDetails(new HashSet<>());

            for (VendorEvaluationFinancePartDto result : listResult) {
                if (!Objects.equals(result.getPartCode(), i.getPartCode())) {
                    continue;
                }
                String itemDup = evaluationDocumentIds.get(i.getEvaluationDocumentId()).getVendorCode() + "_" + result.getPartCode() + "_" + i.getEvaluationId();
                if (checkItemDup.get(itemDup) != null) {
                    continue;
                }
                if (result.getPartCode().equals(evaluationDocumentIds.get(i.getEvaluationDocumentId()).getPartCode())
                        && i.getPartCode().equals(result.getPartCode())) {
                    itemCommon.putIfAbsent(itemDup, i);
                    checkItemDup.put(itemDup, true);
                }
                Set<VendorEvaluationFinanceVendorDto> set = new HashSet<>(result.getVendors());
                set.add(vendorEvaluationFinanceVendorDto);
                result.setVendors(new ArrayList<>(set));
            }
        }

        for (VendorEvaluationFinancePartDto result : listResult) {
            for (EvaluationDocumentDetail i : listEvaluation) {
                String itemDup = evaluationDocumentIds.get(i.getEvaluationDocumentId()).getVendorCode() + "_" + result.getPartCode() + "_" + i.getEvaluationId();
                if (result.getPartCode().equals(i.getPartCode())) {
                    for (VendorEvaluationFinanceVendorDto vendorDto : result.getVendors()) {
                        if (vendorDto.getVendor().equals(evaluationDocumentIds.get(i.getEvaluationDocumentId()).getVendorCode())) {
                            Set<EvaluationDocumentDetail> details = new HashSet<>(vendorDto.getDetails());
                            details.add(itemCommon.get(itemDup));
                            vendorDto.setDetails(details);
                        }
                    }
                }
            }
        }
        dto.setEvaluationDate(evaluationDate);
        dto.setEvaluationName(evaluationName);
        dto.setEvaluationType(evaluationType);
        dto.setDetails(listResult);
        return dto;
    }

    @Transactional
    public VendorEvaluationDto getEvaluationDetailFinal(Long cid, String uid, String biddingCode, String evaluationType, String evaluationIds, String vendorCode, String partCode, String versionBidding) {
        VendorEvaluationDto dto = new VendorEvaluationDto();
        Optional<EvaluationDocument> evaluationDocument;
        if (versionBidding == null) {
            evaluationDocument = repository.findByCompanyIdAndBiddingCodeAndTypeAndVendorCodeAndEvaluationTypeAndStatusAndFinalEvaluationAndPartCodeAndActive(cid, biddingCode, "KT", vendorCode, evaluationType, Constants.ENTITY_ACTIVE, true, partCode, true);
        } else {
            evaluationDocument = repository.findByCompanyIdAndBiddingCodeAndTypeAndVendorCodeAndEvaluationTypeAndStatusAndFinalEvaluationAndPartCodeAndVersionBidding(cid, biddingCode, "KT", vendorCode, evaluationType, Constants.ENTITY_ACTIVE, true, partCode, versionBidding);
            if (evaluationDocument.isEmpty()) {
                throw new BusinessException(BusinessCode.bidding_donot_have_evaluation_with_version);
            }
        }

        if (evaluationDocument.isEmpty()) {
            throw new BusinessException(BusinessCode.bidding_donot_have_evaluation);
        }
        Map<String, EvaluationDocument> evaluationDocumentIds = new HashMap<>();
        evaluationDocumentIds.put(evaluationDocument.get().getId(), evaluationDocument.get());
        List<EvaluationDocumentDetail> listEvaluation = evaluationDocumentDetailRepository.findByEvaluationDocumentIdInAndStatus(evaluationDocumentIds.keySet(), Constants.ENTITY_ACTIVE);
        if (listEvaluation.size() == 0) {

            for (String evaluationId : evaluationDocumentIds.keySet()) {
                //nếu chưa có thì tạo mới
                // lấy hàm lấy thông tin bên chỗ a Thắng

                Page<EvaluationCriteriaDto> pageDetail = evaluationCriteriaService.filterByEvaluationType(cid, evaluationDocumentIds.get(evaluationId).getEvaluationId(), Pageable.unpaged());

                for (EvaluationCriteriaDto i : pageDetail.getContent()) {
                    EvaluationDocumentDetail evaluationDocumentDetail = EvaluationDocumentDetail.builder()
                            .evaluationDocumentId(evaluationId)
                            .evaluationId(i.getId())
                            .evaluationCode(i.getEvaluationContent())
                            .belong(i.getBelong())
                            .vendorCode(evaluationDocumentIds.get(evaluationId).getVendorCode())
                            .build();

                    if (evaluationDocumentIds.get(evaluationId).getEvaluationMethod().equals("PASS_OR_FAIL")) {
                        evaluationDocumentDetail.setMaxScore(i.getScore());
                        evaluationDocumentDetail.setMinScore(0);
                    }
                    if (evaluationDocumentIds.get(evaluationId).getEvaluationMethod().equals("MARK")) {
                        evaluationDocumentDetail.setMaxScore(i.getScore());
                        evaluationDocumentDetail.setMinScore(0);
                    }

                    if (evaluationDocumentIds.get(evaluationId).getEvaluationMethod().equals("PRICE")) {
                        evaluationDocumentDetail.setKeyFinance("key" + i);
                    }
                    listEvaluation.add(evaluationDocumentDetail);
                }
                dto.setId(evaluationDocument.get().getId());
                dto.setEvaluationType(evaluationDocument.get().getEvaluationType());
                dto.setEmployeeId(evaluationDocument.get().getEmployeeId());
                dto.setEmployeeName(evaluationDocument.get().getEmployeeName());
                dto.setEvaluationName(evaluationDocument.get().getEvaluationName());
                dto.setPartCode(evaluationDocument.get().getPartCode());
                dto.setGroupEvaluation(evaluationDocument.get().getGroupEvaluation());
                dto.setDetails(listEvaluation);
            }
        } else {
            dto.setId(evaluationDocument.get().getId());
            dto.setEvaluationType(evaluationDocument.get().getEvaluationType());
            dto.setEmployeeId(evaluationDocument.get().getEmployeeId());
            dto.setEmployeeName(evaluationDocument.get().getEmployeeName());
            dto.setEvaluationName(evaluationDocument.get().getEvaluationName());
            dto.setComment(evaluationDocument.get().getComment());
            dto.setPartCode(evaluationDocument.get().getPartCode());
            dto.setGroupEvaluation(evaluationDocument.get().getGroupEvaluation());
            dto.setDetails(listEvaluation);
        }
        Optional<EvaluationDocumentProcess> evaluationDocumentProcess = evaluationDocumentProcessRepository.findByCompanyIdAndEvaluationIdAndEvaluationType(cid, evaluationIds, evaluationType);
        if (evaluationDocumentProcess.isPresent()) {
            dto.setEdpState(evaluationDocumentProcess.get().getEdpState());
            dto.setProcessInstanceId(evaluationDocumentProcess.get().getProcessInstanceId());
            dto.setEvaluationDocumentProcessId(evaluationDocumentProcess.get().getProcessInstanceId());
        }
        return dto;
    }

    public EvaluationDocument completeEvaluation(Long cid, String uid, String id) {
        Optional<EvaluationDocument> check = repository.findByCompanyIdAndIdAndStatusAndActive(cid, id, Constants.ENTITY_ACTIVE, true);
        if (check.isEmpty()) {
            throw new BusinessException(ValidationCode.not_found);
        }
        check.get().setDone(true);
        repository.save(check.get());
        return check.get();
    }

    public List<EvaluationDocument> sendNegotiation(Long cid, String uid, List<Long> ids) {
        List<EvaluationDocument> check = repository.findByCompanyIdAndIdInAndStatusAndActive(cid, ids, Constants.ENTITY_ACTIVE, true);
        if (check.isEmpty()) {
            return new ArrayList<>();
        }
        for (EvaluationDocument eva : check) {
            eva.setStatusNegotiation("YES");
        }

        repository.saveAll(check);
        return check;
    }

    @Transactional
    public List<EvaluationDocument> completeEvaluationFinance(Long cid, String uid, String biddingCode, String evaluationType, String reOffer, String employeeId, Boolean finalEvaluation) {
        List<EvaluationDocument> check;
        String empId = employeeId.equals("0") ? uid : employeeId;
        if (finalEvaluation) {
            check = repository.findByCompanyIdAndBiddingCodeAndEvaluationTypeContainsAndTypeAndStatusAndReOfferAndActiveAndFinalEvaluation
                    (cid, biddingCode, evaluationType, "TC", Constants.ENTITY_ACTIVE, reOffer, true, true);
        } else {
            check = repository.findByCompanyIdAndBiddingCodeAndEvaluationTypeAndTypeAndStatusAndReOfferAndActive
                    (cid, biddingCode, evaluationType, "TC", Constants.ENTITY_ACTIVE, reOffer, true);
        }
//        List<EvaluationDocument> check = repository.findByCompanyIdAndBiddingCodeAndEvaluationTypeAndTypeAndStatusAndReOfferAndActive(cid, biddingCode, evaluationType, "TC", Constants.ENTITY_ACTIVE, reOffer, true);
        if (check.isEmpty()) {
            throw new BusinessException(ValidationCode.not_found);
        }
        Set<String> partCode = new HashSet<>();
        for (EvaluationDocument evaluationDocument : check) {
            evaluationDocument.setDone(true);
            partCode.add(evaluationDocument.getPartCode());
        }
        repository.saveAll(check);
        if ((evaluationType.contains("DGTC_") || evaluationType.equals("DGTC"))
//                && finalEvaluation
        ) {

            Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCodeAndStatus(biddingCode, Constants.ENTITY_ACTIVE);
            BiddingPackage biddingPackage = biddingPackageOptional.get();
            if (reOffer.equals("0")) {
                String checkOverCostEstimate = checkOverEstimateCost(cid, uid, biddingCode, reOffer, true);
                if (checkOverCostEstimate.equals("COST_UNDER_50")) {
                    checkOverCostEstimate = "OVER_ESTIMATE_COST";
                }
                biddingPackage.setOverCostEstimate(checkOverCostEstimate);
            }
            biddingPackageRepository.save(biddingPackage);
        }
        if (isDoneFinance(cid, biddingCode) && check.get(0).getReOffer().equals("0")
//                && finalEvaluation
        ) {
            String state = BiddingPackageEnum.NEGOTIATE_CONTRACTOR_SELECTION.getValue();
            Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCodeAndStatus(biddingCode, Constants.ENTITY_ACTIVE);
            if (biddingPackageOptional.isPresent()) {
                if (biddingPackageOptional.get().getOverCostEstimate().equals("OVER_ESTIMATE_COST")) {
                    state = BiddingPackageEnum.REPORT_FINANCE_PROPOSAL.getValue();
                }
            }
            if (biddingPackageOptional.isPresent()) {
                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_330.getValue())
                        .refType(EvaluationDocument.class.getSimpleName())
                        .refId(check.get(0).getBiddingCode())
                        .state(ObjectAssignStateEnum.COMPLETED.getValue())
                        .userId(check.get(0).getCreateBy())
                        .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                        .build();
                CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();
                if (biddingPackageOptional.get().getOverCostEstimate().equals("OVER_ESTIMATE_COST")) {
                    if (List.of(VendorSelectionMethodEnum.VSM_ONE_PHASE_ONE_BRIEFCASE.name()
//                            VendorSelectionMethodEnum.VSM_TWO_PHASE_ONE_BRIEFCASE.name()
                    ).contains(biddingPackageOptional.get().getVendorSelectionMethod())) {
                        createCheckListDto = CheckListCreateCommand.builder()
                                .biddingPackageCode(check.get(0).getBiddingCode())
                                .type(CheckListTypeEnum.CHECK_LIST_TYPE_430.getValue())
                                .refType(BiddingReport.class.getSimpleName())
                                .refId(check.get(0).getBiddingCode())
                                .payload(CheckListPayloadDto.builder()
                                        .type(BiddingPackage.class.getSimpleName())
                                        .code(check.get(0).getBiddingCode())
                                        .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(cid, check.get(0).getBiddingCode()))
                                        .build()
                                )
                                .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                                .masterUid(check.get(0).getCreateBy())
                                .title("(Vượt dự toán) 1 túi: Tạo Báo cáo đánh giá HSDT/HSĐX")
                                .involve(List.of(check.get(0).getCreateBy()))
                                .build();
                    } else {
                        createCheckListDto = CheckListCreateCommand.builder()
                                .biddingPackageCode(check.get(0).getBiddingCode())
                                .type(CheckListTypeEnum.CHECK_LIST_TYPE_440.getValue())
                                .refType(BiddingReport.class.getSimpleName())
                                .refId(check.get(0).getBiddingCode())
                                .payload(CheckListPayloadDto.builder()
                                        .type(BiddingPackage.class.getSimpleName())
                                        .code(check.get(0).getBiddingCode())
                                        .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(cid, check.get(0).getBiddingCode()))
                                        .build()
                                )
                                .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                                .masterUid(check.get(0).getCreateBy())
                                .title("(Vượt dự toán) 2 túi: Tạo Báo cáo ĐG HSĐXTC")
                                .involve(List.of(check.get(0).getCreateBy()))
                                .build();
                    }

                } else {
                    createCheckListDto = CheckListCreateCommand.builder()
                            .biddingPackageCode(check.get(0).getBiddingCode())
                            .type(CheckListTypeEnum.CHECK_LIST_TYPE_340.getValue())
                            .refType(NegotiationContractReport.class.getSimpleName())
                            .refId(check.get(0).getBiddingCode())
                            .payload(CheckListPayloadDto.builder()
                                    .type(BiddingPackage.class.getSimpleName())
                                    .code(check.get(0).getBiddingCode())
                                    .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(cid, check.get(0).getBiddingCode()))
                                    .build()
                            )
                            .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                            .masterUid(check.get(0).getCreateBy())
                            .title("Trình ký TT/QĐ KQ Đánh giá kỹ thuật")
                            .involve(List.of(check.get(0).getCreateBy()))
                            .build();
                }

                CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                        .completeCommand(completeCheckListDto)
                        .createCommand(createCheckListDto)
                        .build();

                applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, cid, 0, null, checkListCompleteAndCreateCommand));
            }
            // Check list

            biddingPackageService.changeState(cid, uid, biddingCode, state, null);
        }
        if (isDoneFinance(cid, biddingCode) && !check.get(0).getReOffer().equals("0")
//                && finalEvaluation
        ) {
            List<BpPartCreateUpdateCommand> commands = new ArrayList<>();
            for (String part : partCode) {
                BpPartCreateUpdateCommand bpPartCreateUpdateCommand = BpPartCreateUpdateCommand.builder()
                        .state(BpPartStateEnum.COMPLETE_RE_OFFER_DOC.name())
                        .partCode(part)
                        .build();
                commands.add(bpPartCreateUpdateCommand);
            }
            bpPartService.changeState(cid, biddingCode, commands);
        }
        return check;
    }

    //check xem đã đánh giá kĩ thuật hết chưa để đánh giá tài chính
    public List<EvaluationDocumentCheckDto> getByBiddingCode(Long cid, String uid, String biddingCode) {
        List<EvaluationDocumentCheckDto> result = new ArrayList<>();
        Map<String, String> idEvaluationDocuments = new HashMap<>();

        Map<String, List<EvaluationDocumentDetail>> check = new HashMap<>();
        List<EvaluationDocument> evaluationDocumentList = repository.findByCompanyIdAndBiddingCodeAndStateAndFinalEvaluationAndStatusAndActive(cid, biddingCode, "APPROVED", true, Constants.ENTITY_ACTIVE, true);

//        if (evaluationDocumentList.isEmpty()) {
//            throw new BusinessException(ValidationCode.not_found);
//        }
        Set<String> vendorCodes = new HashSet<>();
        Map<String, String> vendorName = new HashMap<>();
        Map<String, String> vendorShortName = new HashMap<>();
        Map<String, String> partCode = new HashMap<>();
        Map<String, String> partIds = new HashMap<>();

        for (EvaluationDocument i : evaluationDocumentList) {
            vendorCodes.add(i.getVendorCode());
            vendorName.put(i.getVendorCode(), i.getVendorName());
            vendorShortName.put(i.getVendorCode(), i.getVendorShortName());
            partCode.put(i.getVendorCode() + i.getPartCode(), i.getPartCode());
            partIds.put(i.getVendorCode() + i.getPartCode(), i.getId());
        }

        for (String item : vendorCodes) {
            check.computeIfAbsent(item, k -> new ArrayList<>());
        }
        for (EvaluationDocument item : evaluationDocumentList) {
            idEvaluationDocuments.put(item.getId(), item.getEvaluationMethod());
        }

        for (String vendorCode : vendorCodes) {
            for (String part : partCode.keySet()) {
                if (!part.contains(vendorCode)) {
                    continue;
                }
                EvaluationDocumentCheckDto dto = new EvaluationDocumentCheckDto();
                dto.setVendorCode(vendorCode);
                dto.setBiddingCode(biddingCode);
                dto.setVendorName(vendorName.get(vendorCode));
                dto.setVendorShortName(vendorShortName.get(vendorCode));
                dto.setPartCode(partCode.get(part));
                dto.setId(partIds.get(part));
                dto.setIsDone(true);
                dto.setStatus("PASS");

                for (EvaluationDocument i : evaluationDocumentList) {
//                    for (String id : idMarks.keySet()) {
                    if (vendorCode.equals(i.getVendorCode()) && part.equals(i.getVendorCode() + i.getPartCode())) {
                        if (i.getResult() == null || i.getResult().equals("FAIL")) {
                            dto.setStatus("FAIL");
                        }
                    }
                }
//                }
                result.add(dto);
            }
        }

        return result;
    }

    public Set<String> getByListBiddingPass(Long cid, String uid, String biddingCode) {
        Set<String> biddingCodes = new HashSet<>();
        List<EvaluationDocument> check = repository.findByCompanyIdAndStateAndFinalEvaluationAndStatusAndActive(cid, "APPROVED", true, Constants.ENTITY_ACTIVE, true);
        for (EvaluationDocument i : check) {
            biddingCodes.add(i.getBiddingCode());
        }
        return biddingCodes;
    }


    public List<VendorEvaluationDto> getAllByVendor(Long cid, String uid, EvaluationDocumentCommand command, String vendorCode) {
        List<VendorEvaluationDto> result = new ArrayList<>();
        List<EvaluationDocument> evaluationDocumentList = repository.findByCompanyIdAndBiddingCodeAndEvaluationTypeAndVendorCodeAndStatusAndActiveOrderByEvaluationDateDesc(cid, command.getBiddingCode(), command.getEvaluationType(), vendorCode, Constants.ENTITY_ACTIVE, true);
        // check existed quotation
        BiddingPackageDto biddingPackageDto = biddingPackageService.findOne(cid, command.getBiddingCode());
        List<BidsBaseInfoDto> listQuotation = new ArrayList<>();

        if (List.of(VendorSelectionMethodEnum.VSM_ONE_PHASE_ONE_BRIEFCASE.name()
//                        VendorSelectionMethodEnum.VSM_TWO_PHASE_ONE_BRIEFCASE.name()
                )
                .contains(biddingPackageDto.getVendorSelectionMethod())) {
            listQuotation = bidsOpenReportService.findBaseInfo(cid, command.getBiddingCode(),
                    BidsOpenReportTypeEnum.BIDS_OPEN_REPORT.getValue(),
                    BidsOpenReportStateEnum.APPROVED.getValue(), Boolean.TRUE);
        } else if (List.of(VendorSelectionMethodEnum.VSM_ONE_PHASE_TWO_BRIEFCASE.name()
//                        VendorSelectionMethodEnum.VSM_TWO_PHASE_TWO_BRIEFCASE.name()
                )
                .contains(biddingPackageDto.getVendorSelectionMethod())) {
            listQuotation = bidsOpenReportService.findBaseInfo(cid, command.getBiddingCode(),
                    BidsOpenReportTypeEnum.TECHNICAL_PROPOSAL_REPORT.getValue(),
                    BidsOpenReportStateEnum.APPROVED.getValue(), null);
        }
        int count = 0;
        for (BidsBaseInfoDto part : listQuotation) {
            if (part.getVendorCode().equals(vendorCode)) {
                count++;
            }
        }
        if (count == 0) {
            return new ArrayList<>();
        }

        if (evaluationDocumentList.size() == 0) {
            return new ArrayList<>();
        } else {
            Map<String, EvaluationDocument> map = new HashMap<>();
            for (EvaluationDocument i : evaluationDocumentList) {
                if (!i.getFinalEvaluation()) {
                    map.put(i.getId(), i);
                }
            }
            for (String id : map.keySet()) {
                VendorEvaluationDto dto = new VendorEvaluationDto();
                EvaluationDocument evaluationDocument = map.get(id);
                dto.setComment(evaluationDocument.getComment());
                dto.setEmployeeId(evaluationDocument.getEmployeeId());
                dto.setEmployeeName(evaluationDocument.getEmployeeName());
                dto.setEvaluationName(evaluationDocument.getEvaluationName());
                dto.setDetails(evaluationDocumentDetailRepository.findByEvaluationDocumentIdAndStatus(id, Constants.ENTITY_ACTIVE));
                result.add(dto);
            }
        }
        return result;
    }

    @Transactional
    public List<EvaluationDocument> changeState(Long cid, String uid, String groupEvaluation, String state) {
        List<EvaluationDocument> check = repository.findByCompanyIdAndGroupEvaluationAndActiveAndStateIn(cid, groupEvaluation, true,
                Set.of(Constants.NEW, Constants.PENDING, Constants.APPROVED,
                        Constants.REJECTED, Constants.RETRIEVE, Constants.ADJUST));
        if (check.isEmpty()) {
            throw new BusinessException(BusinessCode.final_evaluation_is_not_existed);
        }
        if (!check.get(0).getFinalEvaluation()) {
            throw new BusinessException(BusinessCode.cannot_change_state);
        }
        String biddingCode = "";
        boolean finalEvaluation = false;
        Set<String> partCode = new HashSet<>();
        boolean states = stateService.checkNextState(Constants.EVALUATION_DOCUMENT, Constants.EVALUATION_DOCUMENT, state, check.get(0).getState());
        if (states) {
            for (EvaluationDocument evaluationDocument : check) {
                evaluationDocument.setState(state);
                biddingCode = evaluationDocument.getBiddingCode();
                finalEvaluation = evaluationDocument.getFinalEvaluation();
                partCode.add(evaluationDocument.getPartCode());
            }
        } else {
            throw new BusinessException(BusinessCode.final_evaluation_cannot_change_state);
        }

        repository.saveAll(check);

        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", EvaluationDocument.class.getSimpleName());
            put("refId", check.get(0).getId());
            put("state", state);
            put("executedPerson", check.get(0).getCreateBy());
            put("executedAt", Instant.now());
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, cid, 0, "AsyncChangeStateEvent", changeCmd));

        if (Objects.equals(check.get(0).getState(), Constants.NEW)) {
            CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_260.getValue())
                    .refType(EvaluationDocument.class.getSimpleName())
                    .refId(check.get(0).getBiddingCode())
                    .state(ObjectAssignStateEnum.IN_PROGRESS.getValue())
                    .userId(check.get(0).getCreateBy())
                    .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                    .build();
            applicationEventPublisher.publishEvent(new AsyncUpdateCheckListEvent(this, cid, 0, null, completeCheckListDto));
        }
        if (Objects.equals(state, Constants.APPROVED)) {
            String biddingPackageCode = check.get(0).getBiddingCode();
            if (!isApprovedAll(cid, biddingPackageCode)) return check;

            if (check.get(0).getFinalEvaluation()) {
                // Check list
                Optional<BiddingPackage> biddingPackage = biddingPackageRepository.findByCodeAndStatus(biddingPackageCode, Constants.ENTITY_ACTIVE);

                if (biddingPackage.isPresent()) {
                    CheckListCompleteCommand completeCheckListDto = new CheckListCompleteCommand();
                    CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();
                    if (biddingPackage.get().getVendorSelectionMethod().equals("VSM_ONE_PHASE_ONE_BRIEFCASE")
                            || biddingPackage.get().getVendorSelectionMethod().equals("VSM_TWO_PHASE_ONE_BRIEFCASE")) {
                        completeCheckListDto = CheckListCompleteCommand.builder()
                                .type(CheckListTypeEnum.CHECK_LIST_TYPE_230.getValue())
                                .refType(EvaluationDocument.class.getSimpleName())
                                .refId(biddingPackageCode)
                                .state(ObjectAssignStateEnum.COMPLETED.getValue())
                                .userId(check.get(0).getCreateBy())
                                .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                                .build();

                        createCheckListDto = CheckListCreateCommand.builder()
                                .biddingPackageCode(biddingPackageCode)
                                .type(CheckListTypeEnum.CHECK_LIST_TYPE_330.getValue())
                                .refType(EvaluationDocument.class.getSimpleName())
                                .refId(biddingPackageCode)
                                .payload(CheckListPayloadDto.builder()
                                        .type(BiddingPackage.class.getSimpleName())
                                        .code(biddingPackageCode)
                                        .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(cid, biddingPackageCode))
                                        .build()
                                )
                                .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                                .masterUid(check.get(0).getCreateBy())
                                .title("Đánh giá tài chính")
                                .involve(List.of(check.get(0).getCreateBy()))
                                .build();
                    } else {
                        completeCheckListDto = CheckListCompleteCommand.builder()
                                .type(CheckListTypeEnum.CHECK_LIST_TYPE_260.getValue())
                                .refType(EvaluationDocument.class.getSimpleName())
                                .refId(biddingPackageCode)
                                .state(ObjectAssignStateEnum.COMPLETED.getValue())
                                .userId(check.get(0).getCreateBy())
                                .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                                .build();
                        if (!policyAndDeployService.checkAppraisal(biddingPackageCode)) {
                            createCheckListDto = CheckListCreateCommand.builder()
                                    .biddingPackageCode(biddingPackageCode)
                                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_290.getValue())
                                    .refType(DocumentAppraisalReport.class.getSimpleName())
                                    .refId(biddingPackageCode)
                                    .payload(CheckListPayloadDto.builder()
                                            .type(BiddingPackage.class.getSimpleName())
                                            .code(biddingPackageCode)
                                            .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(cid, biddingPackageCode))
                                            .build()
                                    )
                                    .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                                    .masterUid(check.get(0).getCreateBy())
                                    .title("Tạo TT/QĐ KQ Đánh giá kỹ thuật")
                                    .involve(List.of(check.get(0).getCreateBy()))
                                    .build();
                        } else {
                            createCheckListDto = CheckListCreateCommand.builder()
                                    .biddingPackageCode(biddingPackageCode)
                                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_270.getValue())
                                    .refType(DocumentAppraisalReport.class.getSimpleName())
                                    .refId(biddingPackageCode)
                                    .payload(CheckListPayloadDto.builder()
                                            .type(BiddingPackage.class.getSimpleName())
                                            .code(biddingPackageCode)
                                            .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(cid, biddingPackageCode))
                                            .build()
                                    )
                                    .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                                    .masterUid(check.get(0).getCreateBy())
                                    .title("Tạo Báo cáo thẩm định Đánh giá HSĐXKT")
                                    .involve(List.of(check.get(0).getCreateBy()))
                                    .build();
                        }
                    }

                    CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                            .completeCommand(completeCheckListDto)
                            .createCommand(createCheckListDto)
                            .build();

                    applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, cid, 0, null, checkListCompleteAndCreateCommand));
                }

            }
//            else if ("")
            // check is approval --> update evaluation state of vendor in package
            List<String> evaluationPassVendors = new ArrayList<>();
            List<EvaluationDocumentCheckDto> listVendors = getByBiddingCode(cid, uid, biddingPackageCode);
            for (EvaluationDocumentCheckDto item : listVendors) {
                if (item.getStatus().equals("PASS")) {
                    evaluationPassVendors.add(item.getVendorCode());
                }
            }

            StaticContextAccessor.getBean(BiddingPackageVendorService.class).updateEvaluationStateAll(
                    cid, biddingPackageCode, evaluationPassVendors,
                    BpVendorEvaluationStateEnum.PASS_TECHNICAL.getValue(),
                    BpVendorEvaluationStateEnum.FAILED_TECHNICAL.getValue());

            if (CompareUtil.compare(check.get(0).getType(), "KT") && check.get(0).getFinalEvaluation()) {
                // TEAM_TYPE_EXPERT_LCNT_RESULT
                // 2 túi
                // thì chuyển trạng thái gói thầu sang trạng thái thẩm định hồ sơ đề xuất kĩ thuật
                PolicyAndDeployDto team = policyAndDeployService.getAllByTeamCode(cid, uid, check.get(0).getBiddingCode(), "TEAM_TYPE_EXPERT_LCNT_RESULT");
                BiddingPackageDto biddingPackage = biddingPackageService.findOne(cid, check.get(0).getBiddingCode());
                if (team.getDeploymentTeam().size() > 0 && biddingPackage.getVendorSelectionMethod().equals("VSM_ONE_PHASE_TWO_BRIEFCASE")) {
                    biddingPackageService.changeState(cid, uid, biddingPackageCode,
                            BiddingPackageEnum.APPRAISAL_TECHNICAL.getValue(), null);
                }

            }

            // chuyển trạng thái đánh giá tài chính
            if (isDoneFinance(cid, biddingCode) && check.get(0).getReOffer().equals("0") && finalEvaluation) {
                String stateChange = BiddingPackageEnum.NEGOTIATE_CONTRACTOR_SELECTION.getValue();
                Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCodeAndStatus(biddingCode, Constants.ENTITY_ACTIVE);
                if (biddingPackageOptional.isPresent()) {
                    if (biddingPackageOptional.get().getOverCostEstimate().equals("OVER_ESTIMATE_COST")) {
                        stateChange = BiddingPackageEnum.REPORT_FINANCE_PROPOSAL.getValue();
                    }
                }
                if (biddingPackageOptional.isPresent()) {
                    CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                            .type(CheckListTypeEnum.CHECK_LIST_TYPE_330.getValue())
                            .refType(EvaluationDocument.class.getSimpleName())
                            .refId(check.get(0).getBiddingCode())
                            .state(ObjectAssignStateEnum.COMPLETED.getValue())
                            .userId(check.get(0).getCreateBy())
                            .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                            .build();
                    CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();
                    if (biddingPackageOptional.get().getOverCostEstimate().equals("OVER_ESTIMATE_COST")) {
                        if (List.of(VendorSelectionMethodEnum.VSM_ONE_PHASE_ONE_BRIEFCASE.name()
//                                VendorSelectionMethodEnum.VSM_TWO_PHASE_ONE_BRIEFCASE.name()
                        ).contains(biddingPackageOptional.get().getVendorSelectionMethod())) {
                            createCheckListDto = CheckListCreateCommand.builder()
                                    .biddingPackageCode(check.get(0).getBiddingCode())
                                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_430.getValue())
                                    .refType(BiddingReport.class.getSimpleName())
                                    .refId(check.get(0).getBiddingCode())
                                    .payload(CheckListPayloadDto.builder()
                                            .type(BiddingPackage.class.getSimpleName())
                                            .code(check.get(0).getBiddingCode())
                                            .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(cid, check.get(0).getBiddingCode()))
                                            .build()
                                    )
                                    .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                                    .masterUid(check.get(0).getCreateBy())
                                    .title("(Vượt dự toán) 1 túi: Tạo Báo cáo đánh giá HSDT/HSĐX")
                                    .involve(List.of(check.get(0).getCreateBy()))
                                    .build();
                        } else {
                            createCheckListDto = CheckListCreateCommand.builder()
                                    .biddingPackageCode(check.get(0).getBiddingCode())
                                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_440.getValue())
                                    .refType(BiddingReport.class.getSimpleName())
                                    .refId(check.get(0).getBiddingCode())
                                    .payload(CheckListPayloadDto.builder()
                                            .type(BiddingPackage.class.getSimpleName())
                                            .code(check.get(0).getBiddingCode())
                                            .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(cid, check.get(0).getBiddingCode()))
                                            .build()
                                    )
                                    .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                                    .masterUid(check.get(0).getCreateBy())
                                    .title("(Vượt dự toán) 2 túi: Tạo Báo cáo ĐG HSĐXTC")
                                    .involve(List.of(check.get(0).getCreateBy()))
                                    .build();
                        }

                    } else {
                        createCheckListDto = CheckListCreateCommand.builder()
                                .biddingPackageCode(check.get(0).getBiddingCode())
                                .type(CheckListTypeEnum.CHECK_LIST_TYPE_340.getValue())
                                .refType(NegotiationContractReport.class.getSimpleName())
                                .refId(check.get(0).getBiddingCode())
                                .payload(CheckListPayloadDto.builder()
                                        .type(BiddingPackage.class.getSimpleName())
                                        .code(check.get(0).getBiddingCode())
                                        .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(cid, check.get(0).getBiddingCode()))
                                        .build()
                                )
                                .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                                .masterUid(check.get(0).getCreateBy())
                                .title("Trình ký TT/QĐ KQ Đánh giá kỹ thuật")
                                .involve(List.of(check.get(0).getCreateBy()))
                                .build();
                    }

                    CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                            .completeCommand(completeCheckListDto)
                            .createCommand(createCheckListDto)
                            .build();

                    applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, cid, 0, null, checkListCompleteAndCreateCommand));
                }
                // Check list

                biddingPackageService.changeState(cid, uid, biddingCode, stateChange, null);
            }
            if (isDoneFinance(cid, biddingCode) && !check.get(0).getReOffer().equals("0") && finalEvaluation) {
                List<BpPartCreateUpdateCommand> commands = new ArrayList<>();
                for (String part : partCode) {
                    BpPartCreateUpdateCommand bpPartCreateUpdateCommand = BpPartCreateUpdateCommand.builder()
                            .state(BpPartStateEnum.COMPLETE_RE_OFFER_DOC.name())
                            .partCode(part)
                            .build();
                    commands.add(bpPartCreateUpdateCommand);
                }
                bpPartService.changeState(cid, biddingCode, commands);
            }
        }

        return check;
    }

    public Boolean isApprovedAll(Long cid, String biddingCode) {
        List<EvaluationDocument> evaPending = repository.findByCompanyIdAndBiddingCodeAndStateNotAndFinalEvaluationAndStatusAndActiveAndType(cid, biddingCode, "APPROVED", true, Constants.ENTITY_ACTIVE, true, "KT");
        if (evaPending.size() == 0) {
            return true;
        } else return false;
    }

    public Boolean isDoneFinance(Long cid, String biddingCode) {
        List<EvaluationDocument> evaPending = repository.findByCompanyIdAndBiddingCodeAndTypeAndDoneAndStatusAndActiveAndFinalEvaluation(cid, biddingCode, "TC", false, Constants.ENTITY_ACTIVE, true, true);
        if (evaPending.size() == 0) {
            return true;
        } else return false;
    }

    public List<VendorInfoQuotationDto> getAllVendor(Long cid, String uid, String biddingCode) {
        List<VendorInfoQuotationDto> result = new ArrayList<>();
        //danh rieng goi thau rut gon thi lay vendor tu BiddingPackageVendor

        BiddingPackage biddingPackage = biddingPackageRepository.findByCode(biddingCode)
                .orElseThrow(() -> new BusinessException("BiddingPackage not found with code: " + biddingCode));
        if (BiddingTypeEnum.SHORT_TENDER.getValue().equalsIgnoreCase(biddingPackage.getBiddingType())) {
            List<BiddingPackageVendor> biddingPackageVendorList = biddingPackageVendorRepository.findAllByBiddingPackageCode(biddingCode);
            for(BiddingPackageVendor biddingPackageVendor : biddingPackageVendorList){
                VendorInfoQuotationDto dto = new VendorInfoQuotationDto();
                dto.setVendorName(biddingPackageVendor.getFormalName());
                dto.setVendorShortName(biddingPackageVendor.getShortName());
                dto.setVendorCode(biddingPackageVendor.getCode());
                dto.setPartCode(Set.of("1")); // goi thau rut gon mac dinh la 1
                result.add(dto);
            }
        } else { //danh cho cac loai goi thau binh thuong khac
            List<EvaluationDocument> evaluationDocument = repository.findByCompanyIdAndBiddingCodeAndTypeAndFinalEvaluationAndStatusAndActive(cid, biddingCode, "KT", true, Constants.ENTITY_ACTIVE, true);

            Map<String, String> vendorName = new HashMap<>();
            Map<String, String> vendorShortName = new HashMap<>();
            Map<String, Set<String>> vendorPart = new HashMap<>();
            if (evaluationDocument.isEmpty()) {
                throw new BusinessException(ValidationCode.not_found);
            }
            for (EvaluationDocument item : evaluationDocument) {
                vendorName.put(item.getVendorCode(), item.getVendorName());
                vendorShortName.put(item.getVendorCode(), item.getVendorShortName());
                if (vendorPart.get(item.getVendorCode()) == null) {
                    vendorPart.put(item.getVendorCode(), Set.of(item.getPartCode() == null ? "" : item.getPartCode()));
                } else {
                    Set<String> vendorParts = new HashSet<>(vendorPart.get(item.getVendorCode()));
                    vendorParts.add(item.getPartCode());
                    vendorPart.put(item.getVendorCode(), vendorParts);
                }

            }
            for (String item : vendorName.keySet()) {
                VendorInfoQuotationDto dto = new VendorInfoQuotationDto();
                dto.setVendorCode(item);
                dto.setVendorName(vendorName.get(item));
                dto.setVendorShortName(vendorShortName.get(item));
                dto.setPartCode(vendorPart.get(item));
                result.add(dto);
            }
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<VendorEvaluationDto> findAllResultGeneral(Long cid, String uid, String biddingCode, String type, String evaluationType, String reOffer, String resultEvaluation, String biddingVersion) {
        List<VendorEvaluationDto> dtos = getAllResultByBiddingCode(cid, uid, biddingCode, type, evaluationType, reOffer, resultEvaluation, biddingVersion, true);
        List<String> vendorCodes = dtos.stream().map(VendorEvaluationDto::getVendorCode).distinct().collect(Collectors.toList());
        List<BiddingPackageVendor> bpVendors = biddingPackageVendorService.findVendors(cid, biddingCode, vendorCodes);
        for (VendorEvaluationDto item : dtos) {
            for (BiddingPackageVendor bpVendor : bpVendors) {
                if (CompareUtil.compare(item.getVendorCode(), bpVendor.getCode())) {
                    item.setSubmitMethod(bpVendor.getSubmitMethod());
                    item.setSubmitDate(bpVendor.getSubmitDate());
                    item.setEvaluationState(bpVendor.getEvaluationState());
                    item.setState(bpVendor.getState());
                }
            }
        }
        return dtos;
    }

    public List<VendorEvaluationDto> getAllResultByBiddingCode(Long cid, String uid, String biddingCode, String type, String evaluationType, String reOffer, String resultEvaluation, String biddingVersion, boolean finalFinance) {
        List<VendorEvaluationDto> result = new ArrayList<>();
        List<EvaluationDocument> evaluationDocumentList;
        Integer count = vendorSelectionPlanService.getAllPart(cid, biddingCode);
        List<String> partAll = new ArrayList<>();
        for (int i = 1; i < count + 1; i++) {
            partAll.add(String.valueOf(i));
        }
        if(type==null){
            return result;
        }

        if (type.equals("KT")) {
            evaluationDocumentList = repository.findByCompanyIdAndBiddingCodeAndStateAndTypeAndFinalEvaluationAndStatusAndActive(cid, biddingCode, "APPROVED", type, true, Constants.ENTITY_ACTIVE, true);
            // check xem gói thầu với DGKT thì các đánh giá còn lại có đạt hết k
            Map<String, ArrayList<String>> checkPass = new HashMap<>();
            for (EvaluationDocument item : evaluationDocumentList) {
                //check các kết quả với venCode và PartCode
                String nameCheck = item.getVendorCode() + item.getPartCode();

                if (checkPass.get(nameCheck) == null) {
                    // Kiểm tra nếu item.getResult() là null
                    String resultItem = item.getResult() != null ? item.getResult() : "DEFAULT_RESULT"; // Giá trị mặc định nếu result là null

                    // Sử dụng Arrays.asList() thay vì List.of() để tránh lỗi với null
                    checkPass.put(nameCheck, new ArrayList<>(Arrays.asList(resultItem)));
                } else {
                    List<String> passCheck = checkPass.get(nameCheck);
                    passCheck.add(item.getResult());
                    checkPass.put(nameCheck, new ArrayList<>(passCheck));
                }

                //Map DGKT vào trong kết quả trả về
                if (item.getEvaluationType().contains(evaluationType)) {
                    result.add(MapperUtils.map(item, VendorEvaluationDto.class));
                }
            }

            for (VendorEvaluationDto item : result) {
                String nameCheck = item.getVendorCode() + item.getPartCode();
                if (checkPass.get(nameCheck) != null && checkPass.get(nameCheck).contains("FAIL")) {
                    item.setResult("FAIL");
                }
            }

            //thiếu phần nào thì tạo phần đo với kết quả null
            for (String part : partAll) {
                int countLoop = 0;
                for (EvaluationDocument eva : evaluationDocumentList) {
                    if (eva.getPartCode().equals(part)) {
                        countLoop++;
                    }
                }

                if (countLoop == 0) {
                    VendorEvaluationDto add = new VendorEvaluationDto();
                    add.setPartCode(part);
                    result.add(add);
                }
            }
        }
        if (type.equals("TC")) {
            Set<String> ids = new HashSet<>();
            Map<String, List<EvaluationDocumentDetail>> map = new HashMap<>();
            Map<String, String> mapNegotiation = new HashMap<>();
            Map<String, BigDecimal> mapPriceQuotation = new HashMap<>();
//            evaluationDocumentList = repository.findByCompanyIdAndBiddingCodeAndEvaluationTypeContainsAndTypeAndStatusAndReOfferAndActiveAndFinalEvaluation(cid, biddingCode, evaluationType, type, Constants.ENTITY_ACTIVE, reOffer, true, finalFinance);
            evaluationDocumentList = repository.findByCompanyIdAndBiddingCodeAndEvaluationTypeContainsAndTypeAndStatusAndReOfferAndActive(cid, biddingCode, evaluationType, type, Constants.ENTITY_ACTIVE, reOffer, true);

            result = MapperUtils.map(evaluationDocumentList, VendorEvaluationDto.class);
            Boolean check = false;
            for (EvaluationDocument item : evaluationDocumentList) {
                ids.add(item.getId());
                map.put(item.getId(), new ArrayList<>());
                mapNegotiation.put(item.getId(), item.getStatusNegotiation());
                mapPriceQuotation.put(item.getId(), item.getQuotationPrice());
                if (item.getIsChange() != null && (item.getEvaluationType().contains("DGTC_") || item.getEvaluationType().equals("DGTC"))) {
                    check = item.getIsChange();
                }
            }
            List<EvaluationDocumentDetail> details = evaluationDocumentDetailRepository.findByEvaluationDocumentIdInAndStatus(ids, Constants.ENTITY_ACTIVE);
            BigDecimal quotationPriceSSL = new BigDecimal(0);
            for (EvaluationDocumentDetail detail : details) {
                List<EvaluationDocumentDetail> list = map.get(detail.getEvaluationDocumentId());
                list.add(detail);
                map.put(detail.getEvaluationDocumentId(), list);
                if (!check && (detail.getKeyFinance().equals("KHKTG_GDTSSL") || detail.getKeyFinance().equals("GTN_GDTSSL"))) {
                    quotationPriceSSL = detail.getValue();
                }
            }
            for (VendorEvaluationDto dto : result) {
                dto.setDetails(map.get(dto.getId()));
//                dto.setResult("PASS");
                mapNegotiation.putIfAbsent(dto.getId(), "NO");
                dto.setStatusNegotiation(mapNegotiation.get(dto.getId()));
                dto.setQuotationPriceSSL(quotationPriceSSL);
            }

            for (String part : partAll) {
                int countLoop = 0;
                for (EvaluationDocument eva : evaluationDocumentList) {
                    if (eva.getPartCode().equals(part)) {
                        countLoop++;
                    }
                }

                if (countLoop == 0) {
                    VendorEvaluationDto add = new VendorEvaluationDto();
                    add.setPartCode(part);
                    result.add(add);
                }
            }

        }

        if (type.equals("MS")) {
            Set<String> ids = new HashSet<>();
            Map<String, List<EvaluationDocumentDetail>> map = new HashMap<>();
            Map<String, String> mapNegotiation = new HashMap<>();
            Map<String, BigDecimal> mapPriceQuotation = new HashMap<>();
//            evaluationDocumentList = repository.findByCompanyIdAndBiddingCodeAndEvaluationTypeContainsAndTypeAndStatusAndReOfferAndActiveAndFinalEvaluation(cid, biddingCode, evaluationType, type, Constants.ENTITY_ACTIVE, reOffer, true, finalFinance);
            evaluationDocumentList = repository.findByCompanyIdAndBiddingCodeAndType(cid, biddingCode, type);

            result = MapperUtils.map(evaluationDocumentList, VendorEvaluationDto.class);
            Boolean check = false;
            for (EvaluationDocument item : evaluationDocumentList) {
                ids.add(item.getId());
                map.put(item.getId(), new ArrayList<>());
                mapNegotiation.put(item.getId(), item.getStatusNegotiation());
                mapPriceQuotation.put(item.getId(), item.getQuotationPrice());
                if (item.getIsChange() != null && (item.getEvaluationType().contains("DGTC_") || item.getEvaluationType().equals("DGTC"))) {
                    check = item.getIsChange();
                }
            }
            List<EvaluationDocumentDetail> details = evaluationDocumentDetailRepository.findByEvaluationDocumentIdInAndStatus(ids, Constants.ENTITY_ACTIVE);
            BigDecimal quotationPriceSSL = new BigDecimal(0);
            for (EvaluationDocumentDetail detail : details) {
                List<EvaluationDocumentDetail> list = map.get(detail.getEvaluationDocumentId());
                list.add(detail);
                map.put(detail.getEvaluationDocumentId(), list);
                if (!check && (detail.getKeyFinance().equals("KHKTG_GDTSSL") || detail.getKeyFinance().equals("GTN_GDTSSL"))) {
                    quotationPriceSSL = detail.getValue();
                }
            }
            for (VendorEvaluationDto dto : result) {
                dto.setDetails(map.get(dto.getId()));
//                dto.setResult("PASS");
                mapNegotiation.putIfAbsent(dto.getId(), "NO");
                dto.setStatusNegotiation(mapNegotiation.get(dto.getId()));
                dto.setQuotationPriceSSL(quotationPriceSSL);
            }

            for (String part : partAll) {
                int countLoop = 0;
                for (EvaluationDocument eva : evaluationDocumentList) {
                    if (eva.getPartCode().equals(part)) {
                        countLoop++;
                    }
                }

                if (countLoop == 0) {
                    VendorEvaluationDto add = new VendorEvaluationDto();
                    add.setPartCode(part);
                    result.add(add);
                }
            }
        }
            List<VendorEvaluationDto> resultPass = new ArrayList<>();
        if (resultEvaluation.equals("PASS")) {
            for (VendorEvaluationDto check : result) {
                if (check.getResult() != null && check.getResult().equals("PASS")) {
                    resultPass.add(check);
                }
            }
            return resultPass;
        }

        return result;
    }

    public Boolean checkVendor(Long cid, String uid, String biddingCode, String evaluationType) {
        List<EvaluationDocument> evaluationDocumentList = repository.findByCompanyIdAndBiddingCodeAndStateAndEvaluationTypeAndFinalEvaluationAndStatusAndActive(cid, biddingCode, "NEW", evaluationType, true, Constants.ENTITY_ACTIVE, true);

        for (EvaluationDocument eva : evaluationDocumentList) {
            if (eva.getResult() == null) {
                return false;
            }
        }
        return true;
    }

    public Page getAllBiddingDone(Long cid, String uid, String vendorSelectionMethod, String type, String reOffer, String query) {
        List<EvaluationDocument> listDone;
        List<EvaluationDocument> listPending;
        if (type.equals("TC")) {
            listDone = repository.findByCompanyIdAndTypeAndDoneAndStatusAndReOfferAndActive(cid, "TC", true, Constants.ENTITY_ACTIVE, reOffer, true);
            listPending = repository.findByCompanyIdAndTypeAndDoneAndStatusAndReOfferAndActive(cid, "TC", false, Constants.ENTITY_ACTIVE, reOffer, true);
        } else {
            listDone = repository.findByCompanyIdAndTypeAndFinalEvaluationAndStateIsNotNullAndStatusAndActive(cid, "KT", true, Constants.ENTITY_ACTIVE, true);
            listPending = new ArrayList<>();
        }

        Set<String> biddingDone = new HashSet<>();
        Set<String> biddingPending = new HashSet<>();
        for (EvaluationDocument item : listDone) {

            biddingDone.add(item.getBiddingCode());
        }
        for (EvaluationDocument item : listPending) {

            biddingPending.add(item.getBiddingCode());
        }
        List<String> differences = new ArrayList<>(biddingDone.stream()
                .filter(element -> !biddingPending.contains(element))
                .collect(Collectors.toList()));
        //vendorSelectionMethod
        if (differences.size() == 0) {
            differences.add("error");
        }

        Pageable pageable = PageRequest.of(0, 10000000);

        return biddingPackageService.filterByCodes(cid, uid, differences, new ArrayList<>(), new ArrayList<>(),
                List.of(vendorSelectionMethod), new ArrayList<>(), new ArrayList<>(), query, pageable);
    }

    public EvaluationFormDto getAllEvaluation(Long cid, String uid, String biddingCode, String type) {
        EvaluationFormDto dto = evaluationFormService.findByBiddingPackage(cid, biddingCode);
        if (dto.getEvaluationTypes() == null) {
            return new EvaluationFormDto();
        }
        List<EvaluationType> list = new ArrayList<>();
        String[] listCheck = {"KTTHLCHSDXTC", "DGTHLHSDXTC", "DGTC_"};
        for (EvaluationType item : dto.getEvaluationTypes()) {
            if (type == null) {
                continue;
            }
            if (type.equals("KT")) {
                if (!(Arrays.stream(listCheck).anyMatch(item.getEvaluationCode()::contains) || item.getEvaluationCode().equals("DGTC"))) {
                    list.add(item);
                }
            }
            if (type.equals("TC")) {
                if (Arrays.stream(listCheck).anyMatch(item.getEvaluationCode()::contains) || item.getEvaluationCode().equals("DGTC")) {
                    list.add(item);
                }
            }

        }
        EvaluationFormDto result = MapperUtils.map(dto, EvaluationFormDto.class);
        result.setEvaluationTypes(list);
        return result;
    }

    public void handleEOffice(Long companyId, String id, EOStateEnum state, String reason) {
        List<EvaluationDocument> evaluationDocument = repository.findByCompanyIdAndGroupEvaluationAndActive(companyId, id, true);

        if (evaluationDocument.isEmpty()) {
            throw new BusinessException(ValidationCode.not_found);
        }
        String nexState = null;
        if (state == EOStateEnum.APPROVED) {
            nexState = EvaluationDocumentStateEnum.APPROVED.getValue();

        } else if (state == EOStateEnum.REJECTED) {
            nexState = EvaluationDocumentStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.CANCELED) {
            nexState = EvaluationDocumentStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.SIGNING) {
            nexState = EvaluationDocumentStateEnum.PENDING.getValue();

        } else if (state == EOStateEnum.RETURNED) {
            nexState = EvaluationDocumentStateEnum.REJECTED.getValue();

        } else if (state == EOStateEnum.DRAFT) {
            nexState = EvaluationDocumentStateEnum.RETRIEVE.getValue();

        } else {
            // nexState = null;
        }
        if (nexState != null) {
            changeState(companyId, null, id, nexState);
        }
    }

    @Transactional
    public void cancelEvaluation(Long cid, String uid, String biddingCode, String oldVersion) {
        List<EvaluationDocument> result = new ArrayList<>();
        Map<String, String> mapperIds = new HashMap<>();
        Set<String> oldIds = new HashSet<>();

        List<EvaluationDocument> old = repository.findByCompanyIdAndBiddingCodeAndStatusAndActive(cid, biddingCode, Constants.ENTITY_ACTIVE, true);

        for (EvaluationDocument item : old) {
            if (!item.getType().equals("TC")) {
                EvaluationDocument evaluationDocument = EvaluationDocument.builder()
                        .employeeId(item.getEmployeeId())
                        .employeeName(item.getEmployeeName())
                        .vendorCode(item.getVendorCode())
                        .vendorName(item.getVendorName())
                        .vendorShortName(item.getVendorShortName())
                        .biddingCode(item.getBiddingCode())
                        .evaluationId(item.getEvaluationId())
                        .evaluationType(item.getEvaluationType())
                        .evaluationName(item.getEvaluationName()) // tạm thời lưu id bên master, a Thắng đang luwu thêm tên
                        .evaluationMethod(item.getEvaluationMethod())
                        .minScore(item.getMinScore())
                        .maxScore(item.getMaxScore())
                        .result(item.getResult())
                        .salePrice(item.getSalePrice())
                        .quotationPrice(item.getQuotationPrice())
                        .partCode(item.getPartCode())
                        .done(false)
                        .task(item.getTask() == null ? 0 : item.getTask() + 1)
                        .active(true)
                        .type(item.getType())
                        .groupEvaluation(item.getGroupEvaluation())
                        .finalEvaluation(false)
                        .createBy(uid)
                        .companyId(cid)
                        .build();
                if (item.getFinalEvaluation()) {
                    evaluationDocument.setState("NEW");
                    evaluationDocument.setFinalEvaluation(true);
                }
                oldIds.add(item.getId());
                result.add(evaluationDocument);
            }
            item.setActive(false);
            item.setVersionBidding(oldVersion);
        }
        repository.saveAll(old);
        List<EvaluationDocument> newEva = repository.saveAll(result);

        // mapping đánh giá cũ và đánh giá mới
        for (EvaluationDocument i : old) {
            for (EvaluationDocument j : newEva) {
                if (!i.getType().equals("TC")) {
                    //check xem có phải đánh giá kĩ thuật k
                    if (!i.getFinalEvaluation()) {
                        if (i.getVendorCode().equals(j.getVendorCode())
                                && i.getEmployeeId().equals(j.getEmployeeId()) && i.getEvaluationType().equals(j.getEvaluationType())) {
                            mapperIds.put(i.getId(), j.getId());
                        }
                    }
                    //check xem có phải đánh giá tổng hợp k
                    if (i.getFinalEvaluation()) {
                        if (i.getVendorCode().equals(j.getVendorCode()) && i.getPartCode().equals(j.getPartCode())
                                && i.getEvaluationType().equals(j.getEvaluationType())) {
                            mapperIds.put(i.getId(), j.getId());
                        }
                    }
                }
            }
        }

        // mapping đánh giá chi tiết mới với id mới
        List<EvaluationDocumentDetail> detailsOld = evaluationDocumentDetailRepository.findByEvaluationDocumentIdInAndStatus(oldIds, Constants.ENTITY_ACTIVE);
        List<EvaluationDocumentDetail> listDetail = new ArrayList<>();
        for (EvaluationDocumentDetail oldDetail : detailsOld) {
            EvaluationDocumentDetail newDetail = EvaluationDocumentDetail.builder()
                    .pass(oldDetail.getPass())
                    .vendorCode(oldDetail.getVendorCode())
                    .score(oldDetail.getScore())
                    .note(oldDetail.getNote())
                    .maxScore(oldDetail.getMaxScore())
                    .minScore(oldDetail.getMinScore())
                    .evaluationId(oldDetail.getEvaluationId())
                    .evaluationCode(oldDetail.getEvaluationCode())
                    .partCode(oldDetail.getPartCode())
                    .companyId(cid)
                    .createBy(uid)
                    .createDate(Instant.now())
                    .build();
            newDetail.setEvaluationDocumentId(mapperIds.get(oldDetail.getEvaluationDocumentId()));
            listDetail.add(newDetail);
        }
        evaluationDocumentDetailRepository.saveAll(listDetail);

    }

    public String testCancel(Long cid, String uid, String biddingCode) {
        cancelEvaluation(cid, uid, biddingCode, "test");
        return "test";
    }

    public List<EvaluationVersionDto> getVersionTech(Long cid, String uid, String biddingCode, String employeeId, String vendorCode, String evaluationType) {
        List<EvaluationVersionDto> result = new ArrayList<>();
        List<EvaluationDocument> list = repository.findByCompanyIdAndBiddingCodeAndTypeAndStatusAndVendorCodeAndEmployeeIdAndEvaluationTypeAndFinalEvaluationAndActive(cid, biddingCode, "KT", Constants.ENTITY_ACTIVE, vendorCode, employeeId, evaluationType, false, false);
        Map<String, Integer> listVersion = new HashMap<>();

        for (EvaluationDocument item : list) {
            EvaluationVersionDto dto = new EvaluationVersionDto();
            dto.setId(item.getId());
            dto.setTask(item.getTask());
            dto.setResult(item.getResult());
            dto.setEvaluationDate(item.getEvaluationDate());
            result.add(dto);
        }
        return result;
    }

    public Set<String> getVersionFinal(Long cid, String uid, String biddingCode) {
        List<EvaluationDocument> list = repository.findByCompanyIdAndBiddingCodeAndFinalEvaluationAndActive(cid, biddingCode, true, false);
        Set<String> listVersion = new HashSet<>();

        for (EvaluationDocument item : list) {
            listVersion.add(item.getVersionBidding());
        }
        return listVersion;
    }

    public List<EvaluationVersionDto> getVersionFinance(Long cid, String uid, String biddingCode, String evaluationType, String reOffer) {
        List<EvaluationVersionDto> result = new ArrayList<>();
        List<EvaluationDocument> list = repository.findByCompanyIdAndBiddingCodeAndTypeAndStatusAndEvaluationTypeAndActive(cid, biddingCode, "TC", Constants.ENTITY_ACTIVE, evaluationType, false);
        Set<Integer> listVersion = new HashSet<>();
        Set<String> listReOffer = new HashSet<>();

        for (EvaluationDocument item : list) {
            if (listVersion.contains(item.getTask()) && listReOffer.contains(item.getReOffer())) {
                continue;
            } else {
                listVersion.add(item.getTask());
                listReOffer.add(item.getReOffer());
            }
            EvaluationVersionDto dto = new EvaluationVersionDto();
            dto.setTask(item.getTask());
            dto.setReOffer(item.getReOffer());
            dto.setEvaluationDate(item.getEvaluationDate());
            result.add(dto);

        }
        return result;
    }

    public String checkOverEstimateCost(Long cid, String uid, String biddingCode, String reOffer, Boolean finalEvaluation) {
        BiddingPackage biddingPackage = biddingPackageRepository.findByCode(biddingCode)
                .orElseThrow(() -> new BusinessException("BiddingPackage not found with code: " + biddingCode));

        if(biddingPackage.getType() != null
            && Constants.PURCHASE_REGULAR.equalsIgnoreCase(biddingPackage.getType())){
            return null;
        }else {
            BigDecimal quotationPrice = new BigDecimal(0);
            Set<String> partCodes = new HashSet<>();
            List<VendorEvaluationDto> dto = getAllResultByBiddingCode(cid, uid, biddingCode, "TC", "DGTC", reOffer, "PASS", null, finalEvaluation);
            for (VendorEvaluationDto item : dto) {
                if (item.getRank().equals("1")) {
                    if (item.getQuotationPriceSSL() != null) {
                        if (item.getQuotationPriceSSL().compareTo(new BigDecimal(0)) > 0) {
                            quotationPrice = quotationPrice.add(item.getQuotationPriceSSL());
                        }
                    } else quotationPrice = quotationPrice.add(item.getQuotationPrice());
                    partCodes.add(item.getPartCode());
                }
            }

            Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCodeAndStatus(biddingCode, Constants.ENTITY_ACTIVE);

            BigDecimal totalPriceEstimate = vspPartService.getCostEstimateByParts(cid, uid, biddingCode, partCodes);
//        CurrencyDto currency = request.getCurrency(uid, cid, biddingPackageOptional.get().getCurrencyCode(), "/currency/code");
            //use MD Service instead of SAP
            CurrencyDto currency = ebiddingMdShareService.getCurrencyByCode(cid, uid, biddingPackageOptional.get().getCurrencyCode());
            String formatNumber = "0.";
            for (int i = 0; i < currency.getRoundLevel(); i++) {
                formatNumber = formatNumber.concat("0");
            }
            DecimalFormat df = new DecimalFormat(formatNumber);
            if (quotationPrice.compareTo(new BigDecimal(0)) == 0) {
                quotationPrice = totalPriceEstimate;
            }

            if ((new BigDecimal(df.format(totalPriceEstimate))).compareTo(quotationPrice) < 0) {
                return "OVER_ESTIMATE_COST";
            } else if (totalPriceEstimate.divide(quotationPrice, 2, RoundingMode.HALF_UP).compareTo(new BigDecimal(2)) > 0) {
                return "UNDER_ESTIMATE_COST";
            } else {
                return "UNDER_ESTIMATE_COST";
            }
        }
    }

    public CostEstimateDto returnCheckOverEstimateCost(Long cid, String uid, String biddingCode, String reOffer, boolean finalEvaluation, String employeeId) {
        CostEstimateDto result = new CostEstimateDto();
        String check = checkOverEstimateCost(cid, uid, biddingCode, reOffer, finalEvaluation);

        BigDecimal quotationPrice = new BigDecimal(0);
        Set<String> partCodes = new HashSet<>();
        List<VendorEvaluationDto> dto = getAllResultByBiddingCode(cid, uid, biddingCode, "TC", "DGTC", reOffer, "PASS", null, finalEvaluation);
        for (VendorEvaluationDto item : dto) {
            if (item.getRank().equals("1")) {
                quotationPrice = quotationPrice.add(item.getQuotationPrice());
                partCodes.add(item.getPartCode());
            }
            if (item.getEmployeeId() != null) {
                if (item.getEmployeeId().equals(employeeId)) {
                    result.setEmployeeId(employeeId);
                    result.setEmployeeName(item.getEmployeeName());
                }
            }
        }

        BigDecimal totalPriceEstimate = vspPartService.getCostEstimateByParts(cid, uid, biddingCode, partCodes);
        result.setCostEstimate(totalPriceEstimate);
        result.setCheckOverEstimate(check);

        return result;
    }

    public List<CostEstimateDto> employeeEvaluation(Long cid, String uid, String biddingCode, String reOffer) {
        List<CostEstimateDto> result = new ArrayList<>();

        List<VendorEvaluationDto> dto = getAllResultByBiddingCode(cid, uid, biddingCode, "TC", "DGTC", reOffer, "FAIL", null, false);
        Set<String> employee = new HashSet<>();
        Map<String, String> employeeName = new HashMap<>();
        for (VendorEvaluationDto item : dto) {
            employee.add(item.getEmployeeId());
            employeeName.put(item.getEmployeeId(), item.getEmployeeName());
        }

        for (String employeeId : employee) {
            CostEstimateDto item = new CostEstimateDto();
            item.setEmployeeId(employeeId);
            item.setEmployeeName(employeeName.get(employeeId));
            result.add(item);
        }


        return result;
    }

    public List<EvaluationDocument> createWhenSendEmail(EvaluationDocumentFromBiddingDto request, Long cid, String uid){
        List<EvaluationDocument> evaluationDocuments = new ArrayList<>();
        List<BiddingPackageVendor> biddingPackageVendorList = request.getBiddingPackageVendorList();
        for(BiddingPackageVendor biddingPackageVendor : biddingPackageVendorList){
            EvaluationDocument evaluationDocument = new EvaluationDocument();
            evaluationDocument.setBiddingCode(biddingPackageVendor.getBiddingPackageCode());
//            evaluationDocument.setEmployeeId(biddingPackageVendor.get);
            evaluationDocument.setVendorCode(biddingPackageVendor.getCode());
            evaluationDocument.setVendorName(biddingPackageVendor.getFormalName());
            evaluationDocument.setPartCode(biddingPackageVendor.getPartCodes());
            evaluationDocument.setResult("PASS");
            evaluationDocument.setRank(biddingPackageVendor.getVendorRank()+"");
            evaluationDocument.setState(Constants.NEW);
            evaluationDocument.setType("MS");

        evaluationDocuments.add(evaluationDocument);

        }
        return repository.saveAll(evaluationDocuments);
    }


}
