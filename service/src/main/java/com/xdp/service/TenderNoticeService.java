package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.ebiddinglib.services.NotificationService;
import com.xdp.ebiddinglib.utils.enums.BiddingTypeEnum;
import com.xdp.ebiddinglib.utils.enums.ContractTypeEnum;
import com.xdp.ebiddinglib.utils.enums.TimeUnitEnum;
import com.xdp.ebiddinglib.utils.enums.VendorSelectionMethodEnum;
import com.xdp.command.TenderNoticeCreateCommand;
import com.xdp.command.TenderNoticeUpdateCommand;
import com.xdp.dto.BiddingPackageDto;
import com.xdp.dto.FilterTenderNoticeDto;
import com.xdp.dto.TenderNoticeListDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.MessageContext;
import com.xdp.model.BiddingPackage;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.model.TenderNotice;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.BiddingPackageVendorRepository;
import com.xdp.repository.TenderNoticeRepository;
import com.xdp.utils.DateToViet;
import com.xdp.utils.NumToViet;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.BiddingPackageEnum;
import com.xdp.utils.enums.TenderNoticeStateEnum;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang.LocaleUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.ServletRequest;
import java.lang.reflect.Field;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;


@Service
@Log4j2
public class TenderNoticeService extends BaseService<TenderNotice, String, TenderNoticeRepository> implements Loggable {

    public static final String TENDER_INVITATION_NOTICE = "TBMT";
    private final StateService stateService;
    private final ObjectMapper mapper;

    private final ServletRequest servletRequest;
    private final BiddingDocumentService biddingDocumentService;

    private final BiddingPackageVendorRepository biddingPackageVendorRepository;
    private final BiddingPackageService biddingPackageService;
    private final BiddingPackageRepository biddingPackageRepository;

    public TenderNoticeService(TenderNoticeRepository repository, StateService stateService, ObjectMapper mapper, ServletRequest servletRequest, BiddingDocumentService biddingDocumentService, BiddingPackageVendorRepository biddingPackageVendorRepository, BiddingPackageService biddingPackageService, BiddingPackageRepository biddingPackageRepository) {
        super(repository);
        this.stateService = stateService;
        this.mapper = mapper;
        this.servletRequest = servletRequest;
        this.biddingDocumentService = biddingDocumentService;
        this.biddingPackageVendorRepository = biddingPackageVendorRepository;
        this.biddingPackageService = biddingPackageService;
        this.biddingPackageRepository = biddingPackageRepository;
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

        List<TenderNoticeListDto> result = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        if (filter.getStartPost() == null && filter.getEndPost() == null) {
            data = repository.filterAndFindWithoutPostDate(letter, start, end,
                    filter.getBiddingCode(), filter.getStatus(),
                    pageable);
        } else {
            data = repository.filterAndFind(letter, start, end, startPost, endPost,
                    filter.getBiddingCode(), filter.getStatus(), pageable);
        }

        for (int i = 0; i < data.getNumberOfElements(); i++) {
            TenderNoticeListDto item = MapperUtils.map(data.getContent().get(i), TenderNoticeListDto.class);
            item.setCare(false);
            item.setStatusBidding(mappingWithBiddingPackage(item.getStatus(), item.getType()));
            result.add(item);
            ids.add(item.getBiddingCode());
        }


        Page biddingInfo = biddingPackageService.filterByCodes(cid, new ArrayList<>(ids), null,null,
                null,null, null, null, pageable);
        List<BiddingPackageDto> content = biddingInfo.getContent();
        Map<String, String> biddingMap = new HashMap<>();
        for (BiddingPackageDto i : content){
            biddingMap.put(i.getCode(), i.getState());
        }

        List<BiddingPackageVendor> mapping = biddingPackageVendorRepository.findByBiddingPackageCodeIn(ids);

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

        for (TenderNoticeListDto i : result){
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
            Calendar no = Calendar.getInstance();
            no.setTime(new Date());
            no.add(Calendar.DATE, 1);
            now = new SimpleDateFormat("yyyy-MM-dd").parse(formatter.format(no.getTime()));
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

        if (filter.getStartPost() == null && filter.getEndPost() == null) {
            if (language.equals("vi")) {
                data = repository.filterAndFindWithoutPostDateLanguage(letter, start, end,
                        Set.of("DOMESTIC_OPEN_BIDDING", "DOMESTIC_NORMAL_COMPETITIVE_OFFER"), filter.getType(),
                        filter.getBiddingCode(), filter.getStatus(), now,
                        pageable);
            } else {
                data = repository.filterAndFindWithoutPostDateLanguage(letter, start, end,
                        Set.of("INTERNATIONAL_OPEN_BIDDING", "REGULAR_FOREIGN_COMPETITIVE_OFFER"), filter.getType(),
                        filter.getBiddingCode(), filter.getStatus(), now,
                        pageable);
            }

        } else {
            if (language.equals("vi")) {
                data = repository.filterAndFindLanguage(letter, start, end, filter.getType(), startPost, endPost,
                        Set.of("DOMESTIC_OPEN_BIDDING", "DOMESTIC_NORMAL_COMPETITIVE_OFFER"),
                        filter.getBiddingCode(), filter.getStatus(), now, pageable);
            } else {
                data = repository.filterAndFindLanguage(letter, start, end, filter.getType(), startPost, endPost,
                        Set.of("INTERNATIONAL_OPEN_BIDDING", "REGULAR_FOREIGN_COMPETITIVE_OFFER"),
                        filter.getBiddingCode(), filter.getStatus(), now, pageable);
            }
        }
        Set<String> statusBidding = new HashSet<>();
        for (int i = 0; i < data.getNumberOfElements(); i++) {
            TenderNoticeListDto item = MapperUtils.map(data.getContent().get(i), TenderNoticeListDto.class);
            item.setCare(false);
            item.setStatusBidding(mappingWithBiddingPackage(item.getStatus(), item.getType()));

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
        }

        List<BiddingPackageVendor> mapping = biddingPackageVendorRepository.findByBiddingPackageCodeIn(ids);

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
                .build();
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
        return repository.save(result);
    }

    @Transactional
    public String fillForm(Long cid, String uid, String id) {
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

        String postDate = "";
        if (tenderNotice.getPostDate() != null) {
            postDate = DateToViet.formatDate(tenderNotice.getPostDate(), "DATE", lanuage);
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


        map.put("releaseBiddingDocumentDate", releaseBiddingDocumentDate);
        map.put("openBiddingDate", openBiddingDate);
        map.put("closeBiddingDate", closeBiddingDate);
        map.put("selectVendorMethod", selectVendorMethod);
        map.put("selectVendorType", selectVendorType);
        map.put("typeContract", typeContract);
        map.put("numberToText", numberToText);
        map.put("biddingDocumentFee", String.format("%,d", tenderNotice.getBiddingDocumentFee()).replace(",", "."));
        map.put("postDate", postDate);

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
        result.setUpdateBy(uid);
        Date now = new Date();
        result.setPostDate(now);
        biddingDocumentService.updateOpenCloseBiddingDate(result.getBiddingCode(),
                Constants.TENDER_NOTICE, result.getCloseBiddingDate(), result.getOpenBiddingDate(),
                result.getReleaseBiddingDocumentDate(), now);
        return repository.save(result);
    }

    public TenderNoticeListDto getById(Long cid, String uid, String id) {
        TenderNoticeListDto response;
        Optional<TenderNotice> optional = repository.findById(id);

        if (optional.isEmpty()) {
            throw new BusinessException(BusinessCode.not_found_tender_notice);
        }
        TenderNotice tenderNotice = optional.get();
        response = MapperUtils.map(tenderNotice, TenderNoticeListDto.class);
        response.setCare(false);
        response.setTypeTenderNotice(tenderNotice.getTypeTenderNotice());
        List<BiddingPackageVendor> mapping = biddingPackageVendorRepository.findByBiddingPackageCodeIn(Set.of(optional.get().getBiddingCode()));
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
        List<BiddingPackageVendor> mapping = biddingPackageVendorRepository.findByBiddingPackageCodeIn(Set.of(optional.get().getBiddingCode()));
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
    public void changeStateByBiddingPackage(Long companyId, String biddingPackageCode, String state){
        Optional<TenderNotice> tenderNoticeOptional = repository.findByBiddingCodeAndTypeAndStatusIn
                (biddingPackageCode, TENDER_INVITATION_NOTICE, Set.of(Constants.STATE_COMPLETED));

        if (tenderNoticeOptional.isEmpty()) {
            return;
        }
        TenderNotice tenderNotice = tenderNoticeOptional.get();

        if (BiddingPackageEnum.CLOSE_BIDDING.getValue().equals(state)) {
            tenderNotice.setStatus(TenderNoticeStateEnum.CLOSE_BIDDING.getValue());
            tenderNotice.setTenderNoticeState(TenderNoticeStateEnum.CLOSE_BIDDING.name());
        } else if (BiddingPackageEnum.EXTEND.getValue().equals(state)) {
            tenderNotice.setStatus(TenderNoticeStateEnum.EXTEND.getValue());
            tenderNotice.setTenderNoticeState(TenderNoticeStateEnum.EXTEND.name());
        } else if (BiddingPackageEnum.CANCEL.getValue().equals(state)) {
            tenderNotice.setStatus(TenderNoticeStateEnum.CANCEL.getValue());
            tenderNotice.setTenderNoticeState(TenderNoticeStateEnum.CANCEL.name());
        }else if (BiddingPackageEnum.VENDOR_SELECTION_COMPLETE.getValue().equals(state)) {
            tenderNotice.setStatus(TenderNoticeStateEnum.VENDOR_SELECTION_COMPLETE.getValue());
            tenderNotice.setTenderNoticeState(TenderNoticeStateEnum.VENDOR_SELECTION_COMPLETE.name());
        }if (BiddingPackageEnum.OPEN_TECHNICAL_PROPOSAL.getValue().equals(state)
                || BiddingPackageEnum.OPEN_BIDDING.getValue().equals(state)) {
            tenderNotice.setStatus(TenderNoticeStateEnum.CONTRACTOR_EVALUATION.getValue());
            tenderNotice.setTenderNoticeState(TenderNoticeStateEnum.CONTRACTOR_EVALUATION.name());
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

    private String mappingWithBiddingPackage(int status, String type) {
        if(CompareUtil.compare(type, "TBHT")){
            return null;
        }
        String statusBidding = null;
        switch (status) {
            case 0:
                //    xóa
                statusBidding = "deleted";
                break;
            case 1:
                //    tạo mới
                statusBidding = "new";
                break;
            case 2:
            //    Đã đăng tải ở phía Eprocure
            //   đang mời thầu ở phía portal
                statusBidding = "complete";
                break;
            case 4:
                //    hủy
                statusBidding = "cancel";
                break;
            case 7:
                //    Đóng thầu
                statusBidding = "close";
                break;
            case 8:
                //    Đang Gia hạn
                statusBidding = "reopen";
                break;
            case 10:
                //    Đã chọn được nhà thầu
                statusBidding = "vendor_selection_complete";
                break;
            case 11:
                //    Đang xét thầu
                statusBidding = "contractor_evaluation";
                break;
        }
        return statusBidding;
    }
}
