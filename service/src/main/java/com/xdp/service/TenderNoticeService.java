package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.command.*;
import com.xdp.dto.*;
import com.xdp.ebiddinglib.services.NotificationService;
import com.xdp.ebiddinglib.utils.enums.*;
import com.xdp.event.AsyncCompleteAndCreateCheckListEvent;
import com.xdp.event.AsyncCompleteCheckListEvent;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.tenant.TenantManager;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.MessageContext;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.DateToViet;
import com.xdp.utils.NumToViet;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.BiddingPackageEnum;
import com.xdp.utils.enums.CheckListTypeEnum;
import com.xdp.utils.enums.ObjectAssignStateEnum;
import com.xdp.utils.enums.TenderNoticeStateEnum;
import jakarta.servlet.ServletRequest;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang.LocaleUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;


@Service
@Log4j2
public class TenderNoticeService extends BaseService<TenderNotice, String, TenderNoticeRepository> {
    @Value("${nspace.service.tenantVendor:ebiding-public-tenant}")
    public String tenantVendor;
    private static final Logger LOGGER = LoggerFactory.getLogger(TenderNoticeService.class);
    private static final String TENDER_INVITATION_NOTICE = "TBMT";
    private static final String OPEN_BIDDING = "open";
    private static final String CLOSE_BIDDING = "complete";
    private static final String EXTEND_BIDDING = "reopen";
    private static final String CANCEL_BIDDING = "cancel";
    private static final String VENDOR_SELECTION_COMPLETE = "vendor_selection_complete";
    private static final String CONTRACTOR_EVALUATION = "contractor_evaluation";
    private final StateService stateService;
    private final ObjectMapper mapper;

    private final ServletRequest servletRequest;
    private final BiddingDocumentService biddingDocumentService;
    private final BiddingDocumentRepository biddingDocumentRepository;

    private final BiddingPackageVendorRepository biddingPackageVendorRepository;
    private final BiddingPackageService biddingPackageService;
    private final BiddingPackageRepository biddingPackageRepository;
    private final PermissionService permissionService;
    private final TenderNoticePortalRepo tenderNoticePortalRepo;

    private final PushToSap request;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final TenantManager tm;

    public TenderNoticeService(TenderNoticeRepository repository, StateService stateService, ObjectMapper mapper,
                               ServletRequest servletRequest, BiddingDocumentService biddingDocumentService,
                               BiddingDocumentRepository biddingDocumentRepository,
                               TenderNoticePortalRepo tenderNoticePortalRepo,
                               BiddingPackageVendorRepository biddingPackageVendorRepository,
                               BiddingPackageService biddingPackageService, BiddingPackageRepository biddingPackageRepository,
                               PermissionService permissionService, PushToSap request,
                               ApplicationEventPublisher applicationEventPublisher, TenantManager tm) {
        super(repository);
        this.stateService = stateService;
        this.mapper = mapper;
        this.servletRequest = servletRequest;
        this.biddingDocumentService = biddingDocumentService;
        this.biddingDocumentRepository = biddingDocumentRepository;
        this.biddingPackageVendorRepository = biddingPackageVendorRepository;
        this.biddingPackageService = biddingPackageService;
        this.biddingPackageRepository = biddingPackageRepository;
        this.permissionService = permissionService;
        this.request = request;
        this.applicationEventPublisher = applicationEventPublisher;
        this.tm = tm;
        this.tenderNoticePortalRepo = tenderNoticePortalRepo;
    }


    public Page filterTenderNotice(Long cid, String uid, FilterTenderNoticeDto filter, String letter, Pageable pageable) {
        Page data;
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        Date start;
        Date end;
        Date startPost;
        Date endPost;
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

            if (filter.getStartPost() == null) {
                startPost = new SimpleDateFormat("yyyy-MM-dd").parse("1980-12-12");
            } else {
                startPost = new SimpleDateFormat("yyyy-MM-dd").parse(formatter.format(filter.getStartPost()));
            }
            if (filter.getEndPost() == null) {
                endPost = new SimpleDateFormat("yyyy-MM-dd").parse("4000-12-12");
            } else {
                Calendar c = Calendar.getInstance();
                c.setTime(filter.getEndPost());
                c.add(Calendar.DATE, 1);
                filter.setEndPost(c.getTime());
                endPost = new SimpleDateFormat("yyyy-MM-dd").parse(formatter.format(filter.getEndPost()));
            }
        } catch (ParseException ex) {
            throw new BusinessException(ex.getMessage());
        }

        if (letter.equals("")) {
            letter = null;
        }

        PermissionResultDto perm = permissionService.checkPermission(cid, uid, TenderNotice.class.getSimpleName());

        List<TenderNoticeListDto> result = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        if (filter.getStartPost() == null && filter.getEndPost() == null) {
            data = repository.filterAndFindWithoutPostDate(letter, start, end,
                    !filter.getBiddingCode().isEmpty() ? filter.getBiddingCode() : null,
//                    filter.getStatus(),
                    perm.getFull(),
                    perm.getAllowItems(),
                    perm.getGroups(), perm.getFollow(), perm.getOrg(),
                    perm.getBiddingPackages(),
                    pageable);
        } else {
            data = repository.filterAndFind(letter, start, end, startPost, endPost,
                    filter.getBiddingCode(), filter.getStatus(),
                    perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(),
                    perm.getBiddingPackages(),
                    pageable);
        }

        for (int i = 0; i < data.getNumberOfElements(); i++) {
            TenderNoticeListDto item = MapperUtils.map(data.getContent().get(i), TenderNoticeListDto.class);
            item.setCare(false);
            result.add(item);
            ids.add(item.getBiddingCode());
        }


        Page biddingInfo = biddingPackageService.filterByCodes(cid, uid, new ArrayList<>(ids), null, null,
                null, null, null, null, pageable);
        List<BiddingPackageDto> content = biddingInfo.getContent();
        Map<String, String> biddingMap = new HashMap<>();
        for (BiddingPackageDto i : content) {
            biddingMap.put(i.getCode(), i.getState());
        }

        List<BiddingPackageVendor> mapping = biddingPackageVendorRepository.findByBiddingPackageCodeInOrderByCreateDateAsc(ids);

        for (int i = 0; i < result.size(); i++) {
            for (int j = 0; j < mapping.size(); j++) {
                if (mapping.get(j).getBiddingPackageCode().equals(result.get(i).getBiddingCode())) {
//                    result.get(i).setState(biddingMap.get(result.get(i).getBiddingCode()));
                    if (mapping.get(j).getUserId() != null && mapping.get(j).getUserId().equals(uid)) {
                        result.get(i).setCare(true);

                    }
                }
            }
        }

        for (TenderNoticeListDto i : result) {
            i.setState(biddingMap.get(i.getBiddingCode()));
        }
        return new PageImpl(result, pageable, data.getTotalElements());
    }

    public Page filterTenderNoticePortal(Long cid, String uid, FilterTenderNoticeDto filter, String letter, Pageable pageable) {
        Page data;
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        Date now;
        Date start;
        Date end;
        Date startPost;
        Date endPost;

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

            if (filter.getStartPost() == null) {
                startPost = new SimpleDateFormat("yyyy-MM-dd").parse("1980-12-12");
            } else {
                startPost = new SimpleDateFormat("yyyy-MM-dd").parse(formatter.format(filter.getStartPost()));
            }
            if (filter.getEndPost() == null) {
                endPost = new SimpleDateFormat("yyyy-MM-dd").parse("4000-12-12");
            } else {
                Calendar c = Calendar.getInstance();
                c.setTime(filter.getEndPost());
                c.add(Calendar.DATE, 1);
                filter.setEndPost(c.getTime());
                endPost = new SimpleDateFormat("yyyy-MM-dd").parse(formatter.format(filter.getEndPost()));
            }
        } catch (ParseException ex) {
            throw new BusinessException(ex.getMessage());
        }

        if (letter.equals("")) {
            letter = null;
        }

        List<TenderNoticeListDto> result = new ArrayList<>();
        Set<String> ids = new HashSet<>();

        Locale currentLocale = servletRequest.getLocale();
        String language = currentLocale.getLanguage();

        List<Integer> status = new ArrayList<>();
        if (filter.getStatus() != null) {
            filter.getStatus().forEach(x -> status.add(x));
        } else {
            status.add(-1);
        }

        if (filter.getStartPost() == null && filter.getEndPost() == null) {
            if (language.equals("vi")) {
                data = repository.filterAndFindWithoutPostDateLanguage(letter, start, end,
                        Set.of("DOMESTIC_OPEN_BIDDING", "DOMESTIC_NORMAL_COMPETITIVE_OFFER", "COMPARE_COMPETITIVE_QUOTE_MACHINE"), filter.getType(),
                        filter.getBiddingCode() != null ? filter.getBiddingCode() : null,
                        status,
                        pageable);
            } else {
                data = repository.filterAndFindWithoutPostDateLanguage(letter, start, end,
                        Set.of("INTERNATIONAL_OPEN_BIDDING", "REGULAR_FOREIGN_COMPETITIVE_OFFER"), filter.getType(),
                        filter.getBiddingCode(),
                        status,
                        pageable);
            }

        } else {
            if (language.equals("vi")) {
                data = repository.filterAndFindLanguage(letter, start, end, filter.getType(), startPost, endPost,
                        Set.of("DOMESTIC_OPEN_BIDDING", "DOMESTIC_NORMAL_COMPETITIVE_OFFER"),
                        filter.getBiddingCode(), filter.getStatus(), pageable);
            } else {
                data = repository.filterAndFindLanguage(letter, start, end, filter.getType(), startPost, endPost,
                        Set.of("INTERNATIONAL_OPEN_BIDDING", "REGULAR_FOREIGN_COMPETITIVE_OFFER"),
                        filter.getBiddingCode(), filter.getStatus(), pageable);
            }
        }
        Set<String> statusBidding = new HashSet<>();
        for (int i = 0; i < data.getNumberOfElements(); i++) {
            TenderNoticeListDto item = MapperUtils.map(data.getContent().get(i), TenderNoticeListDto.class);
            item.setCare(false);

            if (item.getType().equals("TBHT")) {
                item.setStatusBidding(null);
                statusBidding.add(item.getBiddingCode());
            }
            result.add(item);
            ids.add(item.getBiddingCode());
        }

        for (TenderNoticeListDto item : result) {
            if (statusBidding.contains(item.getBiddingCode()) && item.getType().equals("TBMT")) {
                item.setStatusBidding("cancel");
            }
            if (CompareUtil.compare(item.getStatusBidding(), "open") && item.getReleaseBiddingDocumentDate().after(new Date())) {
                item.setStatusBidding("before_open");
            }
        }

        List<BiddingPackageVendor> mapping = biddingPackageVendorRepository.findByBiddingPackageCodeInOrderByCreateDateAsc(ids);

        for (int i = 0; i < result.size(); i++) {
            for (int j = 0; j < mapping.size(); j++) {
                if (mapping.get(j).getBiddingPackageCode().equals(result.get(i).getBiddingCode())) {
                    if (mapping.get(j).getUserId() != null && mapping.get(j).getUserId().equals(uid)) {
                        result.get(i).setCare(true);
                    }
                }
            }
        }
        return new PageImpl(result, pageable, data.getTotalElements());
    }

    public TenderNotice create(Long cid, String uid, TenderNoticeCreateCommand command) {
//        Optional<TenderNotice> check = repository.findByBiddingCodeAndTypeAndStatusIn(command.getBiddingCode(), command.getType(), Set.of(Constants.ENTITY_ACTIVE, Constants.STATE_COMPLETED));
        Optional<TenderNotice> check = repository.findByBiddingCodeAndTypeAndStatusIn(command.getBiddingCode(), command.getType(),
                Set.of(TenderNoticeStateEnum.ACTIVE.getValue(),
                        TenderNoticeStateEnum.COMPLETED.getValue(),
                        TenderNoticeStateEnum.CLOSE_BIDDING.getValue(),
                        TenderNoticeStateEnum.EXTEND.getValue(),
                        TenderNoticeStateEnum.VENDOR_SELECTION_COMPLETE.getValue(),
                        TenderNoticeStateEnum.CONTRACTOR_EVALUATION.getValue()));

        if (check.isPresent()) {
            if (command.getType().equals("TBMT")) {
                throw new BusinessException(BusinessCode.cannot_create_tender_notice_new);
            }
            if (command.getType().equals("TBMCG")) {
                throw new BusinessException(BusinessCode.cannot_create_quotation_notice_new);
            }
            if (command.getType().equals("TBHT")) {
                throw new BusinessException(BusinessCode.cannot_create_tender_notice_cancel);
            }
        }

        TenderNotice result = TenderNotice.builder()
                .companyId(cid)
                .createBy(uid)
                .code(genCode(command.getType()))
                .type(command.getType())
                .biddingCode(command.getBiddingCode())
                .biddingName(command.getBiddingName())
                .typeBidding(command.getTypeBidding())
                .name(command.getName())
                .typeContract(command.getTypeContract())
                .timeContract(command.getTimeContract())
                .decisionApproved(command.getDecisionApproved())
                .authority(command.getAuthority())
                .releaseDate(command.getReleaseDate())
                .startSelectVendorDate(command.getStartSelectVendorDate())
                .selectVendorType(command.getSelectVendorType())
                .selectVendorMethod(command.getSelectVendorMethod())
                .sourceFund(command.getSourceFund())
                .releasePrepareBiddingDocumentDate(command.getReleasePrepareBiddingDocumentDate())
                .releaseBiddingDocumentDate(command.getReleaseBiddingDocumentDate())
                .closeBiddingDate(command.getCloseBiddingDate())
                .openBiddingDate(command.getOpenBiddingDate())
                .contact(command.getContact())
                .email(command.getEmail())
                .phone(command.getPhone())
                .fax(command.getFax())
                .biddingDocumentFee(command.getBiddingDocumentFee())
                .biddingDocumentFeeUnit(command.getBiddingDocumentFeeUnit())
                .releaseBiddingDocumentLocation(command.getReleaseBiddingDocumentLocation())
                .bidCoverValue(command.getBidCoverValue())
                .timeCoverValue(command.getTimeCoverValue())
                .noticeForm(command.getNoticeForm())
                .noticeTitle(command.getNoticeTitle())
                .noticeContent(command.getNoticeContent())
                .status(Constants.ENTITY_ACTIVE)
                .type(command.getType())
                .language(command.getLanguage())
                .closeNewBiddingDate(command.getCloseNewBiddingDate())
                .openNewBiddingDate(command.getOpenNewBiddingDate())
                .deskPhone(command.getDeskPhone())
                .postDateTBMT(command.getPostDateTBMT())
                .build();

        CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                .type(CheckListTypeEnum.CHECK_LIST_TYPE_120.getValue())
                .refType(BiddingDocument.class.getSimpleName())
                .refId(result.getBiddingCode())
                .state(ObjectAssignStateEnum.COMPLETED.getValue())
                .userId(result.getCreateBy())
                .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                .build();

        CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
                .biddingPackageCode(result.getBiddingCode())
                .type(CheckListTypeEnum.CHECK_LIST_TYPE_130.getValue())
                .refType(TenderNotice.class.getSimpleName())
                .refId(result.getBiddingCode())
                .payload(CheckListPayloadDto.builder()
                        .type(BiddingPackage.class.getSimpleName())
                        .code(result.getBiddingCode())
                        .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(cid, result.getBiddingCode()))
                        .build()
                )
                .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                .masterUid(result.getCreateBy())
                .title("Đăng tải Thông báo mời thầu/ mời chào giá")
                .involve(List.of(result.getCreateBy()))
                .build();

        CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                .completeCommand(completeCheckListDto)
                .createCommand(createCheckListDto)
                .build();

        applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, cid, 0, null, checkListCompleteAndCreateCommand));

        return repository.save(result);
    }

    @Transactional
    public TenderNotice update(Long cid, String uid, String id, TenderNoticeUpdateCommand command) {
        Optional<TenderNotice> check = repository.findByBiddingCodeAndTypeAndStatusIn(command.getBiddingCode(), command.getType(), Set.of(Constants.ENTITY_ACTIVE, Constants.STATE_COMPLETED));

        if (check.isEmpty()) {
            if (command.getType().equals("TBMT")) {
                throw new BusinessException(BusinessCode.cannot_update_tender_notice_new);
            }
            if (command.getType().equals("TBHT")) {
                throw new BusinessException(BusinessCode.cannot_create_tender_notice_cancel);
            }

        }
        Optional<TenderNotice> optional = repository.findById(id);
        TenderNotice result = optional.get();

        result.setBiddingCode(command.getBiddingCode());
        result.setName(command.getName());
        result.setReleaseBiddingDocumentDate(command.getReleaseBiddingDocumentDate());
        result.setCloseBiddingDate(command.getCloseBiddingDate());
        result.setOpenBiddingDate(command.getOpenBiddingDate());
        result.setContact(command.getContact());
        result.setFax(command.getFax());
        result.setPhone(command.getPhone());
        result.setBiddingDocumentFee(command.getBiddingDocumentFee());
        result.setBiddingDocumentFeeUnit(command.getBiddingDocumentFeeUnit());
        result.setReleaseBiddingDocumentLocation(command.getReleaseBiddingDocumentLocation());
        result.setNoticeForm(command.getNoticeForm());
        result.setNoticeTitle(command.getNoticeTitle());
        result.setNoticeContent(command.getNoticeContent());
        result.setNoticeFillContent(command.getNoticeFillContent());
        result.setLanguage(command.getLanguage());
        result.setUpdateBy(uid);
        result.setDeskPhone(command.getDeskPhone());
        return repository.save(result);
    }

    @Transactional
    public TenderNotice updateNewOpenClosed(Long cid, String uid, String biddingCode, String type, Date openNewDate, Date closeNewDate) {
        if (biddingCode == null || biddingCode.equals("")) {
            return new TenderNotice();
        }

        Optional<TenderNotice> check = repository.findByBiddingCodeAndTypeAndStatusIn(biddingCode, "TBMT",
                Set.of(TenderNoticeStateEnum.ACTIVE.getValue(),
                        TenderNoticeStateEnum.COMPLETED.getValue(),
                        TenderNoticeStateEnum.CLOSE_BIDDING.getValue(),
                        TenderNoticeStateEnum.EXTEND.getValue(),
                        TenderNoticeStateEnum.VENDOR_SELECTION_COMPLETE.getValue(),
                        TenderNoticeStateEnum.CONTRACTOR_EVALUATION.getValue()));

        if (check.isEmpty()) {
            throw new BusinessException(BusinessCode.cannot_update_tender_notice);
        }
        Optional<TenderNotice> optional = repository.findById(check.get().getId());
        TenderNotice result = optional.get();

        result.setOpenNewBiddingDate(openNewDate);
        result.setCloseNewBiddingDate(closeNewDate);
        result.setStatusBidding(EXTEND_BIDDING);
        repository.save(result);
        fillForm(cid, uid, result.getId(), true);
        upPost(cid, uid, result.getId());
        return result;
    }

    @Transactional
    public String fillForm(Long cid, String uid, String id, boolean extend) {
        Optional<TenderNotice> check = repository.findByIdAndStatusIn(id,
                Set.of(TenderNoticeStateEnum.ACTIVE.getValue(),
                        TenderNoticeStateEnum.COMPLETED.getValue(),
                        TenderNoticeStateEnum.CLOSE_BIDDING.getValue(),
                        TenderNoticeStateEnum.EXTEND.getValue(),
                        TenderNoticeStateEnum.VENDOR_SELECTION_COMPLETE.getValue(),
                        TenderNoticeStateEnum.CONTRACTOR_EVALUATION.getValue()));

        if (check.isEmpty()) {
            throw new BusinessException(BusinessCode.cannot_create_tender_notice);
        }
        TenderNotice tenderNotice = check.get();

        String content = tenderNotice.getNoticeContent();

        String lanuage;

        if (tenderNotice.getLanguage().equals("LANG_VIETNAME")) {
            lanuage = "vi";
        } else lanuage = "en";

        if (tenderNotice.getBiddingDocumentFee() == null) {
            tenderNotice.setBiddingDocumentFee(0L);
        }
        String numberToText = NumToViet.num2String(tenderNotice.getBiddingDocumentFee());
        //map object to json


        String releaseBiddingDocumentDate = DateToViet.formatDate(tenderNotice.getReleaseBiddingDocumentDate(), "MINUTE", lanuage);

        String openBiddingDate = "";
        String closeBiddingDate = "";
        if (tenderNotice.getOpenNewBiddingDate() == null && tenderNotice.getCloseNewBiddingDate() == null) {
            openBiddingDate = DateToViet.formatDate(tenderNotice.getOpenBiddingDate(), "MINUTE", lanuage);
            closeBiddingDate = DateToViet.formatDate(tenderNotice.getCloseBiddingDate(), "MINUTE", lanuage);
        } else if (tenderNotice.getOpenNewBiddingDate() != null && tenderNotice.getCloseNewBiddingDate() != null) {
            openBiddingDate = DateToViet.formatDate(tenderNotice.getOpenNewBiddingDate(), "MINUTE", lanuage);
            closeBiddingDate = DateToViet.formatDate(tenderNotice.getCloseNewBiddingDate(), "MINUTE", lanuage);
        }
        String releaseDate = "";
        if (tenderNotice.getReleaseDate() != null) {
            releaseDate = DateToViet.formatDate(tenderNotice.getReleaseDate(), "DATE", lanuage);
        }

        String postDate = "";
        if (extend) {
            postDate = DateToViet.formatDate(new Date(), "DATE", lanuage);
        } else {
            if (tenderNotice.getPostDate() != null) {
                postDate = DateToViet.formatDate(tenderNotice.getPostDate(), "DATE", lanuage);
            }
        }
        String postDateTBMT = "";
        if (tenderNotice.getPostDateTBMT() != null) {
            postDateTBMT = DateToViet.formatDate(tenderNotice.getPostDateTBMT(), "DATE", lanuage);
        }

        Map<String, Object> map = new HashMap<>();
        for (Field field : tenderNotice.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                map.put(field.getName(), field.get(tenderNotice));
            } catch (Exception e) {
                Log.error(e.getMessage());
                throw new BusinessException(BusinessCode.request_error);
            }
        }
        Optional<BiddingDocument> biddingDocument = biddingDocumentRepository.findByBiddingCodeAndStateInAndStatus(tenderNotice.getBiddingCode(), Set.of("APPROVED"), Constants.ENTITY_ACTIVE);
        String valueSelectVendorMethod = String.valueOf(VendorSelectionMethodEnum.valueOf(tenderNotice.getSelectVendorMethod()).getValue());
        String selectVendorMethod = MessageContext.getMessage(valueSelectVendorMethod, LocaleUtils.toLocale(lanuage));

        String valueSelectVendorType = String.valueOf(BiddingTypeEnum.valueOf(tenderNotice.getSelectVendorType()).getValue());
        String selectVendorType = MessageContext.getMessage(valueSelectVendorType, LocaleUtils.toLocale(lanuage));

        String valueTypeContract;
        String typeContract = null;
        if (tenderNotice.getTypeContract() != null && !tenderNotice.getTypeContract().equals("")) {
            valueTypeContract = String.valueOf(ContractTypeEnum.valueOf(tenderNotice.getTypeContract()).getValue());
            typeContract = MessageContext.getMessage(valueTypeContract, LocaleUtils.toLocale(lanuage));
        } else typeContract = "";

        String valueTypeBidding;
        String typeBidding = null;
        if (tenderNotice.getTypeBidding() != null && !tenderNotice.getTypeBidding().equals("")) {
            valueTypeBidding = String.valueOf(TypeBiddingEnum.valueOf(tenderNotice.getTypeBidding()).getValue());
            typeBidding = MessageContext.getMessage(valueTypeBidding, LocaleUtils.toLocale(lanuage));
        } else typeBidding = "";

        String url = "/employee/" + tenderNotice.getContact() + "/detail";
        EmployeeDto employee = request.getEmployee(uid, cid, url);
        String contact = "";
        if (employee.getCode() != null) {
            contact = employee.getFullName();
        }


        map.put("releaseBiddingDocumentDate", releaseBiddingDocumentDate);
        map.put("openBiddingDate", openBiddingDate);
        map.put("releaseDate", releaseDate);
        map.put("closeBiddingDate", closeBiddingDate);
        map.put("selectVendorMethod", selectVendorMethod);
        map.put("selectVendorType", selectVendorType);
        map.put("typeContract", typeContract);
        map.put("typeBidding", typeBidding);
        map.put("contact", contact);
        map.put("numberToText", numberToText);
        map.put("biddingDocumentFee", String.format("%,d", tenderNotice.getBiddingDocumentFee()).replace(",", "."));
        map.put("postDate", postDate);
        map.put("postDateTBMT", postDateTBMT);
        if (biddingDocument.isPresent()) {
//            map.put("otherSourceFund", biddingDocument.get().getOtherSourceFund());
        }
        if (tenderNotice.getTimeCoverValue() != null) {
            List<String> time = List.of(tenderNotice.getTimeCoverValue().split(";"));
            String timeValue = String.valueOf(TimeUnitEnum.valueOf(time.get(1)).getValue());
            String timeConvert = MessageContext.getMessage(timeValue, LocaleUtils.toLocale(lanuage));
            map.put("timeCoverValue", time.get(0) + " " + timeConvert);
        }
        String result = NotificationService.replace(map, content);

        tenderNotice.setNoticeFillContent(result);
        repository.save(tenderNotice);
        return result;
    }

    public List<String> fieldInDatabase(String application) {
        if (!application.equals("ebidding-service")) {
            return new ArrayList<>();
        }
        List<String> result = new ArrayList<>();

        TenderNotice tenderNotice = new TenderNotice();
        for (Field field : tenderNotice.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                result.add(field.getName());

            } catch (Exception e) {
                Log.error(e.getMessage());
                throw new BusinessException(BusinessCode.request_error);
            }
        }
        result.add("numberToText");
        return result;
    }

    @Transactional
    public TenderNotice upPost(Long cid, String uid, String id) {
        Optional<TenderNotice> check = repository.findByIdAndStatusIn(id,
                Set.of(TenderNoticeStateEnum.ACTIVE.getValue(),
                        TenderNoticeStateEnum.COMPLETED.getValue(),
                        TenderNoticeStateEnum.CLOSE_BIDDING.getValue(),
                        TenderNoticeStateEnum.EXTEND.getValue(),
                        TenderNoticeStateEnum.VENDOR_SELECTION_COMPLETE.getValue(),
                        TenderNoticeStateEnum.CONTRACTOR_EVALUATION.getValue()));

        if (check.isEmpty()) {
            throw new BusinessException(BusinessCode.cannot_create_tender_notice);
        }
        TenderNotice result = check.get();
        result.setStatus(Constants.STATE_COMPLETED);
        if (result.getStatusBidding() == null) {
            result.setStatusBidding(OPEN_BIDDING);
        }
        result.setUpdateBy(uid);
        Date now = new Date();
        result.setPostDate(now);
        if (!result.getType().equals("TBHT")) {
            biddingDocumentService.updateOpenCloseBiddingDate(result.getBiddingCode(),
                    Constants.TENDER_NOTICE, result.getCloseBiddingDate(), result.getOpenBiddingDate(),
                    result.getReleaseBiddingDocumentDate(), now);
        }

        CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                .type(CheckListTypeEnum.CHECK_LIST_TYPE_130.getValue())
                .refType(TenderNotice.class.getSimpleName())
                .refId(result.getBiddingCode())
                .state(ObjectAssignStateEnum.IN_PROGRESS.getValue())
                .userId(result.getCreateBy())
                .hardComplete(Constants.FORCE_UPDATE)
                .build();
        applicationEventPublisher.publishEvent(new AsyncCompleteCheckListEvent(this, cid, 0, null, completeCheckListDto));

        return repository.save(result);
    }

    public TenderNoticeListDto getById(Long cid, String uid, String id) {
        switchTenant(tenantVendor);
        long switchCid = switchCompany(cid);
        TenderNoticeListDto response;
        Optional<TenderNotice> optional = repository.findById(id);

        if (optional.isEmpty()) {
            throw new BusinessException(BusinessCode.not_found_tender_notice);
        }
        TenderNotice tenderNotice = optional.get();
        response = MapperUtils.map(tenderNotice, TenderNoticeListDto.class);
        //lấy thông tin user
        String url = "/employee/" + response.getContact() + "/detail";
        EmployeeDto employee = request.getEmployee(uid, switchCid, url);

        response.setNameUser(employee.getFullName());
        response.setCare(false);
        response.setTypeTenderNotice(tenderNotice.getTypeTenderNotice());
        List<BiddingPackageVendor> mapping = biddingPackageVendorRepository.findByBiddingPackageCodeInOrderByCreateDateAsc(Set.of(optional.get().getBiddingCode()));
        for (int j = 0; j < mapping.size(); j++) {
            if (mapping.get(j).getBiddingPackageCode().equals(tenderNotice.getBiddingCode())) {
                if (mapping.get(j).getUserId() != null && mapping.get(j).getUserId().equals(uid)) {
                    response.setCare(true);
                    if (mapping.get(j).getState().equals("REJECTED")) {
                        response.setCare(false);
                    }
                }
            }
        }

        Optional<BiddingPackage> statusBidding = biddingPackageRepository.findByCodeAndStatus(optional.get().getBiddingCode(), Constants.ENTITY_ACTIVE);
        response.setStatusBidding(statusBidding.get().getState());

        return response;
    }

    public TenderNoticeListDto getByIdV2(Long cid, String uid, String id, String biddingCode) {
        /*switchTenant(tenantVendor);
        long switchCid = switchCompany(cid);*/

        Optional<BiddingPackage> biddingPackage = biddingPackageRepository.findByCodeAndCompanyId(biddingCode, cid);
        if (biddingPackage.isPresent()) {
            switch (biddingPackage.get().getBiddingType()) {
                case "DOMESTIC_OPEN_BIDDING":
                case "COMPETITIVE_OFFER":
                    TenderNoticePortal tenderNoticePortal = tenderNoticePortalRepo.findById(id).orElse(null);
                    if (tenderNoticePortal != null) {
                        return TenderNoticeListDto.builder()
                                .id(tenderNoticePortal.getId())
                                .biddingCode(tenderNoticePortal.getBiddingCode())
                                .biddingName(tenderNoticePortal.getBiddingName())
                                .noticeTitle(tenderNoticePortal.getNoticeTitle())
                                .releaseBiddingDocumentDate(tenderNoticePortal.getDocumentReleaseDate())
                                .closeBiddingDate(tenderNoticePortal.getBidClosingTime())
                                .openBiddingDate(tenderNoticePortal.getBidOpeningTime())
                                .noticeContent(tenderNoticePortal.getNoticeContent())
                                .noticeFillContent(tenderNoticePortal.getNoticeFillContent())
                                .build();
                    }
                    break;
            }
        }

        TenderNoticeListDto response;
        Optional<TenderNotice> optional = repository.findById(id);

        if (optional.isEmpty()) {
            throw new BusinessException(BusinessCode.not_found_tender_notice);
        }

        TenderNotice tenderNotice = optional.get();
        response = MapperUtils.map(tenderNotice, TenderNoticeListDto.class);
        //lấy thông tin user
        String url = "/employee/" + response.getContact() + "/detail";
        EmployeeDto employee = request.getEmployee(uid, cid, url);

        response.setNameUser(employee.getFullName());
        response.setCare(false);
        response.setTypeTenderNotice(tenderNotice.getTypeTenderNotice());
        List<BiddingPackageVendor> mapping = biddingPackageVendorRepository.findByBiddingPackageCodeInOrderByCreateDateAsc(Set.of(optional.get().getBiddingCode()));
        for (int j = 0; j < mapping.size(); j++) {
            if (mapping.get(j).getBiddingPackageCode().equals(tenderNotice.getBiddingCode())) {
                if (mapping.get(j).getUserId() != null && mapping.get(j).getUserId().equals(uid)) {
                    response.setCare(true);
                    if (mapping.get(j).getState().equals("REJECTED")) {
                        response.setCare(false);
                    }
                }
            }
        }

        Optional<BiddingPackage> statusBidding = biddingPackageRepository.findByCodeAndStatus(optional.get().getBiddingCode(), Constants.ENTITY_ACTIVE);
        response.setStatusBidding(statusBidding.get().getState());

        return response;
    }


    public TenderNoticeListDto getByBiddingCode(Long cid, String uid, String type, String biddingCode) {
        TenderNoticeListDto response;
        Optional<TenderNotice> optional = repository.findByBiddingCodeAndTypeAndStatusIn(biddingCode, type,
                Set.of(TenderNoticeStateEnum.COMPLETED.getValue(),
                        TenderNoticeStateEnum.CLOSE_BIDDING.getValue(),
                        TenderNoticeStateEnum.EXTEND.getValue(),
                        TenderNoticeStateEnum.VENDOR_SELECTION_COMPLETE.getValue(),
                        TenderNoticeStateEnum.CONTRACTOR_EVALUATION.getValue()));

        if (optional.isEmpty()) {
            throw new BusinessException(BusinessCode.not_found_tender_notice);
        }
        TenderNotice tenderNotice = optional.get();
        response = MapperUtils.map(tenderNotice, TenderNoticeListDto.class);
        response.setCare(false);
        response.setTypeTenderNotice(tenderNotice.getTypeTenderNotice());
        List<BiddingPackageVendor> mapping = biddingPackageVendorRepository.findByBiddingPackageCodeInOrderByCreateDateAsc(Set.of(optional.get().getBiddingCode()));
        for (int j = 0; j < mapping.size(); j++) {
            if (mapping.get(j).getBiddingPackageCode().equals(tenderNotice.getBiddingCode())) {
                if (mapping.get(j).getUserId() != null && mapping.get(j).getUserId().equals(uid)) {
                    response.setCare(true);
                }
            }
        }

        Optional<BiddingPackage> statusBidding = biddingPackageRepository.findByCodeAndStatus(optional.get().getBiddingCode(), Constants.ENTITY_ACTIVE);
        response.setStatusBidding(statusBidding.get().getState());

        return response;
    }

    public String statusBidding(Long cid, String uid, String type, String biddingCode) {
        TenderNoticeListDto response;
        Optional<TenderNotice> optional = repository.findByBiddingCodeAndTypeAndStatusIn(biddingCode, type,
                Set.of(TenderNoticeStateEnum.COMPLETED.getValue(),
                        TenderNoticeStateEnum.CLOSE_BIDDING.getValue(),
                        TenderNoticeStateEnum.EXTEND.getValue(),
                        TenderNoticeStateEnum.VENDOR_SELECTION_COMPLETE.getValue(),
                        TenderNoticeStateEnum.CONTRACTOR_EVALUATION.getValue()));

        if (optional.isEmpty()) {
            throw new BusinessException(BusinessCode.not_found_tender_notice);
        }
        TenderNotice tenderNotice = optional.get();
        response = MapperUtils.map(tenderNotice, TenderNoticeListDto.class);

        return response.getStatusBidding();
    }

    @Transactional
    public TenderNotice deleteById(Long cid, String uid, String id) {
        Optional<TenderNotice> optional = repository.findByIdAndStatusIn(id, Set.of(Constants.ENTITY_ACTIVE));
        if (optional.isEmpty()) {
            throw new BusinessException(BusinessCode.not_found_tender_notice);
        }
        optional.get().setStatus(0);
        repository.save(optional.get());
        return new TenderNotice();
    }

    @Transactional
    public void changeStateByBiddingPackage(Long companyId, String biddingPackageCode, String state) {
        LOGGER.info("change status bidding in tender notice by state '{}' of bidding package '{}' ",
                state, biddingPackageCode);
        Optional<TenderNotice> tenderNoticeOptional = repository.findByBiddingCodeAndTypeAndStatusIn
                (biddingPackageCode, TENDER_INVITATION_NOTICE, Set.of(Constants.STATE_COMPLETED));

        if (tenderNoticeOptional.isEmpty()) {
            LOGGER.info("Cannot find tender invitation notice of bidding package '{}' ", biddingPackageCode);
            return;
        }
        TenderNotice tenderNotice = tenderNoticeOptional.get();

        if (BiddingPackageEnum.CLOSE_BIDDING.getValue().equals(state)) {
            tenderNotice.setStatusBidding(CLOSE_BIDDING);
        } else if (BiddingPackageEnum.EXTEND.getValue().equals(state)) {
            tenderNotice.setStatusBidding(EXTEND_BIDDING);
        } else if (BiddingPackageEnum.CANCEL.getValue().equals(state)) {
            tenderNotice.setStatusBidding(CANCEL_BIDDING);
        } else if (BiddingPackageEnum.VENDOR_SELECTION_COMPLETE.getValue().equals(state)) {
            tenderNotice.setStatusBidding(VENDOR_SELECTION_COMPLETE);
        }
        if (BiddingPackageEnum.OPEN_TECHNICAL_PROPOSAL.getValue().equals(state)
                || BiddingPackageEnum.OPEN_BIDDING.getValue().equals(state)) {
            tenderNotice.setStatusBidding(CONTRACTOR_EVALUATION);
        }
        repository.save(tenderNotice);
    }

    private String genCode(String type) {
        List<TenderNotice> check = repository.findByTypeValue(type);

        if (check.size() == 0) {
            return type + "_000001";
        }
        String count[] = check.get(0).getCode().split("_");

        int dem = 6;
        String format = "%0" + dem + "d";

        return type + "_" + String.format(format, Integer.parseInt(count[1]) + 1);
    }

    public Object changeBuyer(Long companyId, String code, EmployeesCommand employee) {
        List<TenderNotice> tenderNotices = repository.findByCompanyIdAndBiddingCode(companyId, code);

        if (tenderNotices.isEmpty()) return null;

        tenderNotices.forEach(tenderNotice -> {
            tenderNotice.setCreateBy(employee.getUserId());
            tenderNotice.setContact(employee.getCode());
            tenderNotice.setEmail(employee.getEmail());
        });

        return repository.saveAll(tenderNotices);
    }

    private void switchTenant(String tenant) {
        for (Object t : tm.getTenantList()) {
            if (t.toString().equals(tenantVendor)) {
                tm.getCurrentTenant().set(tenantVendor);
                break;
            }
        }
    }

    public Long switchCompany(Long cid) {
        // nếu chưa có cached:
        SystemConfigContentDto config = MapperUtils.map(getConfig(cid), SystemConfigContentDto.class);
        if (Objects.equals(config.getSource(), cid)) {
            return config.getDestination();
        } else {
            return config.getSource();
        }
    }

    private Object getConfig(Long cid) {
        SystemConfigDto config = StaticContextAccessor.getBean(SystemConfigService.class).getData(cid, "system", com.xdp.utils.constant.Constants.SYSTEM_CONFIG_COMPANY);
        return config.getContent();
    }
}
