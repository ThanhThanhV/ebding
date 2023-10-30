package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.xdp.command.*;
import com.xdp.dto.*;
import com.xdp.ebiddinglib.utils.enums.BiddingTypeEnum;
import com.xdp.event.*;
import com.xdp.extern.HttpRequestService;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.MessageContext;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.BiddingPackage;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.model.VendorUser;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.BiddingPackageVendorRepository;
import com.xdp.repository.VendorUserRepository;
import com.xdp.utils.DateFormatter;
import com.xdp.utils.StringFormat;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.*;
import io.vertx.core.json.JsonObject;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.sql.Timestamp;
import java.text.ParseException;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

import static com.xdp.lib.utils.Constants.ENTITY_ACTIVE;
import static com.xdp.utils.constant.Constants.CC_EMAILS_KEY;
import static com.xdp.utils.constant.Constants.EMAILS_KEY;


@Service
@Log4j2
public class BiddingPackageVendorService extends BaseService<BiddingPackageVendor, String, BiddingPackageVendorRepository> implements Loggable {
    private final ApplicationEventPublisher applicationEventPublisher;
    private final HttpRequestService httpRequestService;
    private final VendorUserRepository vendorUserRepository;
    private final BiddingPackageRepository biddingPackageRepository;
    private final EventService eventService;
    private final SystemConfigService systemConfigService;
    private final PushToSap pushToSap;
    private HashMap<String, List<String>> monitorEmails = new HashMap<>();

    @Value("${nspace.service.bsrMasterData.URL:nothing}")
    public String vendorUrl;
    @Value("${nspace.service.bsrMasterData.key:nothing}")
    public String vendorKey;

    @Value("${nspace.application:bidding-service}")
    public String applicationName;

    @Value("${nspace.helpDeskMails:{}}")
    public String helpDeskMails;

    @Value("${nspace.templateId:nothing}")
    public String templateExcelId;

    @Value("${nspace.service.storage.URL_BSR}")
    public String storageURL;

    @Value("${nspace.service.storage.key:nothing}")
    public String storageKey;

    @Value("${nspace.service.storage.admin:nothing}")
    public String adminId;

    @Value("${nspace.service.storage.PREVIEW_URL:https://api.xdp.vn/xdp/storage}")
    public String storagePreviewPublicUrl;

    public BiddingPackageVendorService(BiddingPackageVendorRepository repository, ApplicationEventPublisher applicationEventPublisher,
                                       HttpRequestService httpRequestService, VendorUserRepository vendorUserRepository,
                                       BiddingPackageRepository biddingPackageRepository, EventService eventService, SystemConfigService systemConfigService, PushToSap pushToSap) {
        super(repository);
        this.applicationEventPublisher = applicationEventPublisher;
        this.httpRequestService = httpRequestService;
        this.vendorUserRepository = vendorUserRepository;
        this.biddingPackageRepository = biddingPackageRepository;
        this.eventService = eventService;
        this.systemConfigService = systemConfigService;
        this.pushToSap = pushToSap;
    }

    @PostConstruct
    public void init() {

        JsonObject helpDeskMails = new JsonObject(this.helpDeskMails);
        if (helpDeskMails.containsKey("monitor")) {
            monitorEmails.put(EMAILS_KEY, Arrays.asList(helpDeskMails.getString("monitor").split(",")));
        }
    }

    private Long getSystemConfig(Long companyId) {
        return systemConfigService.getSystemConfig(companyId, "system");
    }

    private String showLocale(String key) {
//        return MessageContext.getMessage(key, LocaleContextHolder.getLocale());
        return MessageContext.getMessage(key, new Locale("vi", "VI"));
    }

    public Page<BiddingPackageVendorDto> findByBiddingPackage(Long cid, String biddingPackageCode, List<String> state,
                                                              String toTime, String statusEvaluation, String situation,
                                                              List<String> situationState, Integer hasFeedBack, Pageable pageable) {
        if (state == null || state.isEmpty()) {
            state = null;
        }

        Date toSubmitDate = null;
        try {
            if (!StringUtils.isEmpty(toTime)) {
                toSubmitDate = DateFormatter.formatDate(toTime);
            }
        } catch (ParseException parseException) {
            throw new BusinessException("invalid_format_date");
        }

        if (Objects.equals(hasFeedBack, 1)) {
            situationState = SituationStateEnum.getFeedBack();
        }

        Page<BiddingPackageVendor> paged = repository.filterByBiddingPackage(biddingPackageCode, Constants.ENTITY_ACTIVE, state, toSubmitDate,
                situation, situationState, pageable);

        List<BiddingPackageVendorDto> dto = MapperUtils.map(paged.getContent(), BiddingPackageVendorDto.class);
        return new PageImpl<>(dto, pageable, paged.getTotalElements());
    }

    private void sendNotificationToVendor(Long companyId, String uid, Map<String, Object> mappers, Set<String> actions,
                                          Map<String, List<String>> to) {
        // send to vendor
//        Long portalCompanyId = getSystemConfig(companyId);

        SingleEventSentByTemplateCommand command = SingleEventSentByTemplateCommand.builder()
                .userId("system")
                .application(applicationName)
                .code(EventCodeEnum.VENDOR_ACTION.getValue())
                .locale("vi")
                .actions(actions)
                .channels(Set.of(Constants.EMAIL))
                .mappers(mappers)
                .to(to)
                .build();

        eventService.sendByTemplates(companyId, uid, command);
    }

    public BiddingPackageVendor create2(BiddingPackageVendorCreateCommand payload, String userId, Long companyId) {
        try {
            BiddingPackageVendor entity = MapperUtils.map(payload, BiddingPackageVendor.class);
            entity.setState(BpVendorStateEnum.NO_ACCOUNT.getValue());
            entity.setCreateBy(userId);
            entity.setUpdateBy(userId);
            entity.setCompanyId(companyId);
            entity.setSituation(HsMethodEnum.NORMAL.getValue());
            entity.setPushLetterState(BpVendorPushStateEnum.WAITING.getValue());

            if (entity.getSubmitMethod() == null) {
                entity.setSubmitMethod(BpVendorSubmitStateEnum.EXPRESS_DELIVERY.getValue());
            }


            if (payload.getCreateSource() != null)
                entity.setCreateSource(payload.getCreateSource());
            else
                entity.setCreateSource(CreateSourceEnum.VENDOR_MANUAL.getValue());

            // check exits
            Boolean existVendor = repository.existsByBiddingPackageCodeAndEmailAndStatus(entity.getBiddingPackageCode(),
                    entity.getEmail(), Constants.ENTITY_ACTIVE);

            if (existVendor) {
                throw new BusinessException(ValidationCode.email_existed);
            }

            if (entity.getUserId() == null) {
                Optional<VendorUser> vendorUser = vendorUserRepository.findByVendorCodeAndEmail(entity.getCode(), entity.getEmail());
                vendorUser.ifPresent(user -> entity.setUserId(user.getUid()));
            }
            if (entity.getUserId() != null) {
                entity.setState(BpVendorStateEnum.PENDING.getValue());

                // create check list for buyer
                CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
                        .biddingPackageCode(entity.getBiddingPackageCode())
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_160.getValue())
                        .refType(BiddingPackageVendor.class.getSimpleName())
                        .refId(entity.getCode())
                        .payload(CheckListPayloadDto.builder()
                                .type(BiddingPackage.class.getSimpleName())
                                .code(entity.getBiddingPackageCode())
                                .build()
                        )
                        .requireDone(Constants.REQUIRE_ALL)
                        .masterUid(entity.getCreateBy())
                        .title("Thêm nhà thầu vào gói thầu")
                        .involve(List.of(entity.getCreateBy()))
                        .build();
                applicationEventPublisher.publishEvent(new AsyncCreateCheckListEvent(this, companyId, 0, null, createCheckListDto));
            }

            return this.repository.save(entity);
        } catch (Exception ex) {
            Log.error(ex.getMessage());
            throw new BusinessException(ex.getMessage());
        }
    }

    public BiddingPackageVendor update2(Long companyId, String userId, String id, BiddingPackageVendorUpdateCommand payload) {
        try {
            BiddingPackageVendor vendor = this.repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

            // check email in list
            List<BiddingPackageVendor> vendors = this.repository.findByBiddingPackageCodeAndEmailAndStatus(vendor.getBiddingPackageCode(),
                    payload.getEmail(), Constants.ENTITY_ACTIVE);

            if (!vendors.isEmpty()) {
                for (BiddingPackageVendor existVendor : vendors) {
                    if (!BpVendorStateEnum.available().contains(existVendor.getState())) continue;

                    if (!Objects.equals(existVendor.getId(), vendor.getId())) {
                        Log.error("email-existed");
                        throw new BusinessException(ValidationCode.email_existed);
                    }
                }
            }

            if (BpVendorStateEnum.hasAccount().contains(vendor.getState()) && !Objects.equals(vendor.getEmail(), payload.getEmail())) {
                throw new BusinessException(ValidationCode.not_allow_change_email_when_has_account);
            }

            vendor.setPhoneNumber(payload.getPhoneNumber());
            vendor.setRepresentative(payload.getRepresentative());
            vendor.setSubmitMethod(payload.getSubmitMethod());
            vendor.setSubmitDate(payload.getSubmitDate());
            vendor.setUserId(payload.getUserId());
            vendor.setEmail(payload.getEmail());

            if (vendor.getUserId() == null) {
                Optional<VendorUser> vendorUser = vendorUserRepository.findByVendorCodeAndEmail(vendor.getCode(), vendor.getEmail());
                vendorUser.ifPresent(user -> vendor.setUserId(user.getUid()));
            }
            if (vendor.getUserId() != null && !BpVendorStateEnum.activation().contains(vendor.getState())) {
                vendor.setState(BpVendorStateEnum.PENDING.getValue());
                // create check list for buyer
                CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
                        .biddingPackageCode(vendor.getBiddingPackageCode())
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_160.getValue())
                        .refType(BiddingPackageVendor.class.getSimpleName())
                        .refId(vendor.getCode())
                        .payload(CheckListPayloadDto.builder()
                                .type(BiddingPackage.class.getSimpleName())
                                .code(vendor.getBiddingPackageCode())
                                .build()
                        )
                        .requireDone(Constants.REQUIRE_ALL)
                        .masterUid(vendor.getCreateBy())
                        .title("Thêm nhà thầu vào gói thầu")
                        .involve(List.of(vendor.getCreateBy()))
                        .build();
                applicationEventPublisher.publishEvent(new AsyncCreateCheckListEvent(this, companyId, 0, null, createCheckListDto));
            }

            return this.repository.save(vendor);

        } catch (Exception ex) {
            Log.error(ex.getMessage());
            throw new BusinessException(BusinessCode.request_error);
        }
    }

    public List<BiddingPackageVendor> bulkUpdateOrCreate(List<BiddingPackageVendorCreateCommand> payloads, String userId, Long companyId) {
        if (payloads.isEmpty()) {
            throw new BusinessException(ValidationCode.vendor_is_empty);
        }
        try {
            List<BiddingPackageVendor> vendors = new ArrayList<>();

            // validate duplicate vendor
            final Set<String> realVendors = new HashSet<>();

            for (BiddingPackageVendorCreateCommand item : payloads) {
                if (item.getEmail() != null && !realVendors.add(item.getEmail())) {
                    throw new BusinessException(ValidationCode.email_existed);
                }

                BiddingPackageVendor vendor = this.repository.findByBiddingPackageCodeAndCodeAndState(
                        item.getBiddingPackageCode(), item.getCode(), item.getState()
                ).orElse(MapperUtils.map(item, BiddingPackageVendor.class));

                vendor.setFormalName(item.getFormalName());
                vendor.setAddressVendor(item.getAddressVendor());
                vendor.setShortName(item.getShortName());
                vendor.setEmail(item.getEmail());
                vendor.setPhoneNumber(item.getPhoneNumber());
                vendor.setRepresentative(item.getRepresentative());
                vendor.setUpdateBy(userId);
                if (StringUtils.isEmpty(item.getSubmitMethod())) {
                    item.setSubmitMethod(BpVendorSubmitStateEnum.ONLINE.getValue());
                }
                vendor.setSubmitMethod(item.getSubmitMethod());
                if (item.getPartCodes() != null && item.getPartCodes().size() > 0) {
                    vendor.setPartCodes(StringFormat.convertToString(item.getPartCodes(), ";"));
                }

                if (vendor.isNew()) {
                    vendor.setCompanyId(companyId);
                    vendor.setCreateBy(userId);
                    vendor.setCreateSource(item.getCreateSource());
                    vendor.setSituation(HsMethodEnum.NORMAL.getValue());
                    vendor.setPushLetterState(BpVendorPushStateEnum.WAITING.getValue());
                }

                if (vendor.getState() == null) {
                    if (vendor.getUserId() == null) {
                        vendor.setState(BpVendorStateEnum.NO_ACCOUNT.getValue());

                        Optional<VendorUser> vendorUser = vendorUserRepository.findByVendorCodeAndEmail(vendor.getCode(), vendor.getEmail());
                        vendorUser.ifPresent(user -> vendor.setUserId(user.getUid()));
                    } else {
                        vendor.setState(BpVendorStateEnum.PENDING.getValue());
                        // create check list for buyer
                        CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
                                .biddingPackageCode(vendor.getBiddingPackageCode())
                                .type(CheckListTypeEnum.CHECK_LIST_TYPE_160.getValue())
                                .refType(BiddingPackageVendor.class.getSimpleName())
                                .refId(vendor.getCode())
                                .payload(CheckListPayloadDto.builder()
                                        .type(BiddingPackage.class.getSimpleName())
                                        .code(vendor.getBiddingPackageCode())
                                        .build()
                                )
                                .requireDone(Constants.REQUIRE_ALL)
                                .masterUid(vendor.getCreateBy())
                                .title("Thêm nhà thầu vào gói thầu")
                                .involve(List.of(vendor.getCreateBy()))
                                .build();
                        applicationEventPublisher.publishEvent(new AsyncCreateCheckListEvent(this, companyId, 0, null, createCheckListDto));
                    }
                    ;
                }

                if (vendor.getUserId() != null && !BpVendorStateEnum.activation().contains(vendor.getState())) {
                    vendor.setState(BpVendorStateEnum.PENDING.getValue());
                }

                vendors.add(vendor);
            }
            List<BiddingPackageVendor> result = this.repository.saveAll(vendors);


            // remove left
            List<String> newIds = result.stream().map(BiddingPackageVendor::getId).collect(Collectors.toList());
            List<BiddingPackageVendor> removedItems = this.repository.findByBiddingPackageCodeAndIdNotIn(
                    payloads.get(0).getBiddingPackageCode(), newIds);
            if (!removedItems.isEmpty()) {
                this.repository.deleteAll(removedItems);
            }
            return result;

        } catch (Exception ex) {
            Log.error(ex.getMessage());
            throw new BusinessException(BusinessCode.request_error);
        }
    }

    public List<BiddingPackageVendor> bulkUpdateOrCreateByBpCode(String biddingPackageCode, List<BiddingPackageVendorCommand> payloads, String userId, Long companyId) {
        List<BiddingPackageVendorCreateCommand> createPayloads = payloads.stream().map(idata -> {
            BiddingPackageVendorCreateCommand item = MapperUtils.map(idata, BiddingPackageVendorCreateCommand.class);
            item.setBiddingPackageCode(biddingPackageCode);
            return item;
        }).collect(Collectors.toList());

        return this.bulkUpdateOrCreate(createPayloads, userId, companyId);
    }

    public BiddingPackageVendor registryBiddingPackage(Long companyId, String userId, RegistryBiddingPackageCommand payload) {
        try {

            BiddingPackageVendor entity = MapperUtils.map(payload, BiddingPackageVendor.class);

            // Thực hiện check thêm thời gian đóng thầu đã kết thúc chưa r mới cho nộp
            Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCodeAndStatus(entity.getBiddingPackageCode(), ENTITY_ACTIVE);
            Date now = new Date();
            if (biddingPackageOptional.isEmpty()) {
                throw new BusinessException(ValidationCode.vendor_is_registed_over_close_time);
            }
            BiddingPackage biddingPackage = biddingPackageOptional.get();
            if (biddingPackage.getNewCloseTime() != null) {
                if (now.after(biddingPackage.getNewCloseTime())) {
                    throw new BusinessException(ValidationCode.vendor_is_registed_over_close_time);
                }
            } else {
                if (now.after(biddingPackage.getCloseTime())) {
                    throw new BusinessException(ValidationCode.vendor_is_registed_over_close_time);
                }
            }

            BiddingPackageVendor vendor = this.repository.findByBiddingPackageCodeAndEmailAndStateInAndStatus(entity.getBiddingPackageCode(),
                    entity.getEmail(), BpVendorStateEnum.available(), Constants.ENTITY_ACTIVE).orElse(entity);

            if (!vendor.isNew()) {
                throw new BusinessException(ValidationCode.vendor_is_registed_by_this_email);
            }

            // chưa đăng nhập, nếu email tồn tại trong vendor_user, cảnh báo:
            VendorUser vendorUser = vendorUserRepository.findByCompanyIdAndEmail(companyId, entity.getEmail()).orElse(null);
            if (vendorUser != null) {
                if (userId != null || vendor.getUserId() != null) {
                    // đã đăng nhập
                    vendor.setState(BpVendorStateEnum.PENDING.getValue());
                    vendor.setUserId(vendorUser.getUid());

                    // create check list for buyer
//                    CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
//                            .biddingPackageCode(vendor.getBiddingPackageCode())
//                            .type(CheckListTypeEnum.CHECK_LIST_TYPE_160.getValue())
//                            .refType(BiddingPackageVendor.class.getSimpleName())
//                            .refId(vendor.getCode())
//                            .payload(CheckListPayloadDto.builder()
//                                    .type(BiddingPackage.class.getSimpleName())
//                                    .code(vendor.getBiddingPackageCode())
//                                    .build()
//                            )
//                            .requireDone(Constants.REQUIRE_ALL)
//                            .masterUid(vendor.getCreateBy())
//                            .title("Thêm nhà thầu vào gói thầu")
//                            .involve(List.of(vendor.getCreateBy()))
//                            .build();
//                    applicationEventPublisher.publishEvent(new AsyncCreateCheckListEvent(this, companyId, 0, null, createCheckListDto));
                } else {
                    throw new BusinessException(ValidationCode.vendor_is_created_account_by_this_email_please_login);
                }
            } else {
                entity.setState(BpVendorStateEnum.NO_CONTRACTOR.getValue());
            }

            entity.setCreateBy(userId);
            entity.setUpdateBy(userId);
            entity.setCompanyId(companyId);
            entity.setSubmitMethod(BpVendorSubmitStateEnum.ONLINE.getValue());
            entity.setCreateSource(CreateSourceEnum.VENDOR_REGISTRY.getValue());

            entity = repository.save(entity);

            // event to check vendor exist
            applicationEventPublisher.publishEvent(new AsyncVerifyVendorEvent(this, companyId, 2, "verifyVendor", entity));

            if (userId == null || userId.equals("")) {
                //PREPARE NOTICE
                //get template notice
                FirebaseDataNotiDTO dataNoti = new FirebaseDataNotiDTO();
                dataNoti.setAction("SIGN_UP");
                dataNoti.setApplication("ebidding-bsr-service");
                dataNoti.setCollapseKey("SIGN_UP");
                dataNoti.setEvent("notice");
                dataNoti.setCode("bsr.notiSignup");
                dataNoti.setArgs("code");
                dataNoti.setParams(List.of(vendor.getBiddingPackageCode()));

                Map<String, Object> map = new HashMap<>();
                map.put("biddingPackageCode", vendor.getBiddingPackageCode());
                map.put("biddingPackageName", biddingPackageOptional.get().getName());
                map.put("vendorName", vendorUser.getName() == null ? "" : vendorUser.getName());
                //send notice
//                eventService.prepareNotice(cid, uid, dataNoti, map);
                FirebaseDto dto = new FirebaseDto();
                dto.setCid(companyId);
                dto.setUid(biddingPackageOptional.get().getCreateBy());
                dto.setDataNoti(dataNoti);
                dto.setMap(map);
                applicationEventPublisher.publishEvent(new PushFirebaseNoticeEvent(new Object(), companyId, 1, null, dto));

            } else {
                // prepare data
                Map<String, Object> map = new HashMap<>();
                map.put("vendorName", entity.getFormalName());
                map.put("biddingPackageCode", biddingPackage.getCode());
                map.put("biddingPackageName", biddingPackage.getName());
                map.put("addressVendor", entity.getAddressVendor());
                //send notice

                //PREPARE NOTICE
                //get template notice
                FirebaseDataNotiDTO dataNoti = new FirebaseDataNotiDTO();
                dataNoti.setAction("CARE_BIDDING");
                dataNoti.setApplication("ebidding-bsr-service");
                dataNoti.setCollapseKey("CARE_BIDDING");
                dataNoti.setEvent("CARE_BIDDING");
                dataNoti.setCode("bsr.notiCareBidding");
                dataNoti.setArgs("code");
                dataNoti.setParams(List.of(biddingPackage.getCode()));

                FirebaseDto dto = new FirebaseDto();
                dto.setCid(companyId);
                dto.setUid(biddingPackage.getCreateBy());
                dto.setDataNoti(dataNoti);
                dto.setMap(map);

                applicationEventPublisher.publishEvent(new PushFirebaseNoticeEvent(new Object(), companyId, 1, null, dto));
            }
//            applicationEventPublisher.publishEvent(new AsyncVerifyVendorEvent(this, companyId, 2, "verifyVendor", entity));

            return entity;

        } catch (Exception ex) {
            Log.error(ex.getMessage());
            throw new BusinessException(ex.getMessage());
        }
    }

    public BiddingPackageVendor changeState(Long companyId, String userId, String id, BpVendorChangeStateCommand cmd) {
        BiddingPackageVendor vendor = this.repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));
        // check BpVendorEnum
        if (Objects.equals(cmd.getState(), "Confirmed")) {
            // kiểm tra, nếu đã có đại diện trùng trong gói thầu, yêu cầu hủy
            List<BiddingPackageVendor> existVendors = this.repository.findByBiddingPackageCodeAndTaxIdentificationNumberAndStateInAndStatus(
                    vendor.getBiddingPackageCode(), vendor.getTaxIdentificationNumber(), BpVendorStateEnum.available(), Constants.ENTITY_ACTIVE);
            List<String> states = List.of("IN_PROGRESS", "APPROVED");
            if (existVendors.size() > 0) {
                for (BiddingPackageVendor checkVendor : existVendors) {
                    if (!Objects.equals(checkVendor.getId(), vendor.getId()) && states.contains(checkVendor.getState())) {
                        Object[] data = {vendor.getFormalName(), checkVendor.getEmail()};
                        String errorMsg = MessageContext.getMessage("package-has-vendor-duplicate", data);
                        Log.error(errorMsg);
                        throw new BusinessException(errorMsg);
                    }
                }
            }

            if (Objects.equals(vendor.getState(), BpVendorStateEnum.PENDING.getValue())) {
                vendor.setState(BpVendorStateEnum.IN_PROGRESS.getValue());
                vendor.setBoughtDate(Date.from(Instant.now()));

                // gửi email thông báo tới email
                Map<String, Object> mappers = new HashMap<>();
                mappers.put("biddingPackageCode", vendor.getBiddingPackageCode());
                mappers.put("email", vendor.getEmail());
                mappers.put("state", showLocale(vendor.getStateDisplay()));

                Map<String, List<String>> to = new HashMap<>();
                to.put(EMAILS_KEY, Arrays.asList(vendor.getEmail()));

                // send to vendor
                sendNotificationToVendor(companyId, "system", mappers, Set.of(EventActionEnum.ADD_PACKAGE.getValue()), to);

                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_160.getValue())
                        .refType(BiddingPackageVendor.class.getSimpleName())
                        .refId(vendor.getCode())
                        .state(ObjectAssignStateEnum.IN_PROGRESS.getValue())
                        .userId(vendor.getCreateBy())
                        .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                        .build();

                applicationEventPublisher.publishEvent(new AsyncCompleteCheckListEvent(this, companyId, 0, null, completeCheckListDto));
            } else if (Objects.equals(vendor.getState(), BpVendorStateEnum.IN_PROGRESS.getValue())) {
                vendor.setState(BpVendorStateEnum.APPROVED.getValue());

//                update number of vendor sent bidding document
                StaticContextAccessor.getBean(BiddingPackageService.class).updateDocumentSentVendor(companyId, vendor.getBiddingPackageCode());
            } else {
                String str = String.format("state: %s invalid to change", vendor.getState());
                Log.error(str);
                throw new BusinessException(str);
            }

        } else if (Objects.equals(cmd.getState(), "Rejected")) {
            vendor.setState(BpVendorStateEnum.REJECTED.getValue());
            vendor.setRejectReason(cmd.getRejectReason());

            // send email to vendor
            // gửi email thông báo tới email
            Map<String, Object> mappers = new HashMap<>();
            mappers.put("biddingPackageCode", vendor.getBiddingPackageCode());
            mappers.put("email", vendor.getEmail());
            mappers.put("reason", vendor.getRejectReason());
            mappers.put("state", showLocale(vendor.getStateDisplay()));

            Map<String, List<String>> to = new HashMap<>();
            to.put(EMAILS_KEY, Arrays.asList(vendor.getEmail()));

            // send to vendor
            sendNotificationToVendor(companyId, "system", mappers, Set.of(EventActionEnum.REJECT.getValue()), to);

        } else {
            // nothing ?
            String str = String.format("state: %s invalid to change", vendor.getState());
            throw new BusinessException(str);
        }

        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", BiddingPackageVendor.class.getSimpleName());
            put("refId", id);
            put("state", vendor.getState());
            put("executedPerson", vendor.getCreateBy());
            put("executedAt", new Timestamp((new Date()).getTime()));
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, companyId, 0, "AsyncChangeStateEvent", changeCmd));

        return this.repository.save(vendor);
    }

    @Transactional
    public BiddingPackageVendor changePushLetterState(Long companyId, String userId, String id, BpVendorChangePushLetterStateCommand cmd) {
        BiddingPackageVendor vendor = this.repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found)
        );
        // check BpVendorEnum
        // FIXME: cần check đủ hồ sơ đã nộp mới thực hiện xác nhận đủ hồ sơ
        if (Objects.equals(cmd.getState(), BpVendorPushStateEnum.WAITING.getValue())) {
            vendor.setPushLetterState(BpVendorPushStateEnum.PUBLISHED.getValue());
            vendor = this.repository.save(vendor);
        }
        if (cmd.getBiddingPackageLetterId() != null) {
            BpLetterStateCommand bpLetterStateCommand = BpLetterStateCommand.builder()
                    .nextState(BpLetterStateEnum.SENT.getValue()).build();

            StaticContextAccessor.getBean(BiddingPackageLetterService.class).changeState(
                    companyId, userId, cmd.getBiddingPackageLetterId(), bpLetterStateCommand);
        }
        return vendor;
    }

    public BiddingPackageVendor updateUser(Long cid, String id, String userId, String vendorCode, String password) {
        BiddingPackageVendor vendor = this.getById(id);
        if (vendorCode != null && !Objects.equals(vendor.getCode(), vendorCode)) {
            throw new BusinessException(ValidationCode.vendor_code_is_not_match);
        }
        vendor.setState(BpVendorStateEnum.PENDING.getValue());
        vendor.setUserId(userId);
        vendor = this.repository.save(vendor);

        // send email
        Map<String, Object> mappers = new HashMap<>();
        mappers.put("biddingPackageCode", vendor.getBiddingPackageCode());
        mappers.put("email", vendor.getEmail());
        mappers.put("password", password);
        mappers.put("formalName", vendor.getFormalName());
        mappers.put("representative", vendor.getRepresentative());

        Map<String, List<String>> to = new HashMap<>();
        to.put(EMAILS_KEY, Arrays.asList(vendor.getEmail()));

        sendNotificationToVendor(cid, "system", mappers, Set.of(EventActionEnum.CREATE_USER.getValue()), to);

        // create check list for buyer
        CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
                .biddingPackageCode(vendor.getBiddingPackageCode())
                .type(CheckListTypeEnum.CHECK_LIST_TYPE_160.getValue())
                .refType(BiddingPackageVendor.class.getSimpleName())
                .refId(vendor.getCode())
                .payload(CheckListPayloadDto.builder()
                        .type(BiddingPackage.class.getSimpleName())
                        .code(vendor.getBiddingPackageCode())
                        .build()
                )
                .requireDone(Constants.REQUIRE_ALL)
                .masterUid(vendor.getCreateBy())
                .title("Thêm nhà thầu vào gói thầu")
                .involve(List.of(vendor.getCreateBy()))
                .build();
        applicationEventPublisher.publishEvent(new AsyncCreateCheckListEvent(this, cid, 0, null, createCheckListDto));

        return vendor;
    }


    public void mappingVendor(Long companyId, BiddingPackageVendor biddingPackageVendor) {
        if (biddingPackageVendor.getTaxIdentificationNumber() == null) {
            throw new BusinessException(ValidationCode.tax_identification_number_is_empty);
        }

        String uri = String.format("%s/vendor/by-tax/%s", vendorUrl, biddingPackageVendor.getTaxIdentificationNumber());
        Object data = httpRequestService.getRequest(vendorKey, companyId, "system", uri);

        Log.info("mappingVendor ==> ", data == null ? "null" : data.toString());

        if (data != null) {
            // nếu có mã số thuế, truyển sang trạng thái chưa có tài khoản
            VendorDto vendorDto = MapperUtils.map(data, VendorDto.class);

            if (biddingPackageVendor.getState().equals(BpVendorStateEnum.PENDING.getValue())) {
                VendorUser vendorUser = vendorUserRepository.findByVendorCodeAndEmail(vendorDto.getCode(), biddingPackageVendor.getEmail()).orElse(null);
                if (vendorUser == null) {
                    BpVendorChangeStateCommand cmd = BpVendorChangeStateCommand.builder()
                            .state("Rejected")
                            .rejectReason("one email for multi vendor")
                            .build();
                    this.changeState(companyId, "system", biddingPackageVendor.getId(), cmd);
                    return;
                }
            }

            if (Objects.equals(biddingPackageVendor.getState(), BpVendorStateEnum.NO_CONTRACTOR.getValue())) {
                biddingPackageVendor.setState(BpVendorStateEnum.NO_ACCOUNT.getValue());
            }

            biddingPackageVendor.setCode(vendorDto.getCode());
            biddingPackageVendor.setFormalName(vendorDto.getFormalName());
            biddingPackageVendor.setShortName(vendorDto.getShortName());
            biddingPackageVendor.setAddressVendor(vendorDto.getAddress());

//            CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
//                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_140.getValue())
//                    .refType(BiddingPackageVendor.class.getSimpleName())
//                    .refId(biddingPackageVendor.getBiddingPackageCode())
//                    .payload(CheckListPayloadDto.builder()
//                            .type(BiddingPackageVendor.class.getSimpleName())
//                            .build()
//                    )
//                    .requireDone(Constants.REQUIRE_ALL)
//                    .masterUid(biddingPackageVendor.getUserId())
//                    .title("Tạo nhà thầu bên SAP")
//                    .involve(List.of(biddingPackageVendor.getUserId() == null ? ))
//                    .build();
//            applicationEventPublisher.publishEvent(new AsyncCreateCheckListEvent(this, companyId, 0, null, createCheckListDto));

        }
        // nếu không tồn tại mã số thuế, vendor không tồn tại
        else {
            biddingPackageVendor.setState(BpVendorStateEnum.NO_CONTRACTOR.getValue());
            Optional<BiddingPackage> biddingPackage = StaticContextAccessor.getBean(BiddingPackageRepository.class).findByCompanyIdAndCodeAndStatus(
                    companyId, biddingPackageVendor.getBiddingPackageCode(), ENTITY_ACTIVE);
            if (biddingPackage.isPresent()) {
                if (biddingPackage.get().getEmail() != null) {
                    //gui mail
                    Map<String, Object> mappers = new HashMap<>();
                    mappers.put("email", biddingPackageVendor.getEmail());
                    mappers.put("formalName", biddingPackageVendor.getFormalName());
                    mappers.put("taxIdentificationNumber", biddingPackageVendor.getTaxIdentificationNumber());
                    mappers.put("shortName", biddingPackageVendor.getShortName());
                    mappers.put("addressVendor", biddingPackageVendor.getAddressVendor());

                    Log.info("mappingVendor ==> send helpdesk", mappers.toString());

                    // fill data
                    ResponseEntity res = fillData(companyId, biddingPackageVendor);

                    // get from res
                    BaseResponse<Object> response = (BaseResponse<Object>) res.getBody();
                    List dataRes = (List) response.getData();
                    Map<String, Object> dataBody = (Map<String, Object>) dataRes.get(0);
                    Map<String, Object> dataData = (Map<String, Object>) dataBody.get("file");
                    String idFile = (String) dataData.get("id");


                    monitorEmails.put(CC_EMAILS_KEY, Arrays.asList(biddingPackage.get().getEmail()));

                    SingleEventSentByTemplateCommand command = SingleEventSentByTemplateCommand.builder()
                            .userId("system")
                            .application(applicationName)
                            .code(EventCodeEnum.SEND_REGISTER.getValue())
                            .locale("vi")
                            .actions(Set.of(EventActionEnum.SEND_REGISTER_FILE.getValue()))
                            .channels(Set.of(Constants.EMAIL))
                            .mappers(mappers)
//                            .content(String.format("%s/file/preview/%s?cid=%d", storagePreviewPublicUrl, idFile, companyId))
                            .attachments(List.of(String.format("%s/file/preview/%s?cid=%d", storagePreviewPublicUrl, idFile, companyId)))
                            .to(monitorEmails)
                            .build();

                    eventService.sendByTemplates(companyId, "system", command);
                }

                CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_140.getValue())
                        .refType(BiddingPackageVendor.class.getSimpleName())
                        .refId(biddingPackageVendor.getBiddingPackageCode())
                        .payload(CheckListPayloadDto.builder()
                                .type(BiddingPackageVendor.class.getSimpleName())
                                .build()
                        )
                        .requireDone(Constants.REQUIRE_ALL)
                        .masterUid(biddingPackageVendor.getUserId())
                        .title("Tạo nhà thầu bên SAP")
                        .involve(List.of(biddingPackageVendor.getUserId() == null ? "" : biddingPackageVendor.getUserId()))
                        .build();
                applicationEventPublisher.publishEvent(new AsyncCreateCheckListEvent(this, companyId, 0, null, createCheckListDto));
            }
        }
        this.repository.save(biddingPackageVendor);

        // gửi email thông báo tới email vendor chưa có tài khoản
        Map<String, Object> mappers = new HashMap<>();
        mappers.put("biddingPackageCode", biddingPackageVendor.getBiddingPackageCode());
        mappers.put("email", biddingPackageVendor.getEmail());
        mappers.put("formalName", biddingPackageVendor.getFormalName());
        mappers.put("taxIdentificationNumber", biddingPackageVendor.getTaxIdentificationNumber());
        mappers.put("representative", biddingPackageVendor.getRepresentative());
        mappers.put("state", showLocale(biddingPackageVendor.getStateDisplay()));

        Log.info("mappingVendor ==> send buyer", mappers.toString());

        Map<String, List<String>> vendorEmails = new HashMap<>();
        vendorEmails.put(EMAILS_KEY, Arrays.asList(biddingPackageVendor.getEmail()));

        sendNotificationToVendor(companyId, "system", mappers, Set.of(EventActionEnum.LIKE_PACKAGE.getValue()), vendorEmails);

        // gửi email thông báo cho buyer và kế toán
        // @@@FIXME: gửi email thông báo cho buyer và kế toán
        Optional<BiddingPackage> biddingPackage = StaticContextAccessor.getBean(BiddingPackageRepository.class).findByCompanyIdAndCodeAndStatus(
                companyId, biddingPackageVendor.getBiddingPackageCode(), ENTITY_ACTIVE);
        if (biddingPackage.isPresent()) {
            if (biddingPackage.get().getEmail() != null) {
                Map<String, Object> buyerMappers = new HashMap<>();
                buyerMappers.put("biddingPackageCode", biddingPackageVendor.getBiddingPackageCode());
                buyerMappers.put("email", biddingPackageVendor.getEmail());
                buyerMappers.put("formalName", biddingPackageVendor.getFormalName());
                buyerMappers.put("taxIdentificationNumber", biddingPackageVendor.getTaxIdentificationNumber());
                buyerMappers.put("representative", biddingPackageVendor.getRepresentative());
                buyerMappers.put("state", showLocale(biddingPackageVendor.getStateDisplay()));
                buyerMappers.put("buyer", biddingPackage.get().getBuyerFullName());

                Map<String, List<String>> buyerEmails = new HashMap<>();
                buyerEmails.put(EMAILS_KEY, Arrays.asList(biddingPackage.get().getEmail()));

                sendNotificationToVendor(companyId, "system", buyerMappers, Set.of(EventActionEnum.RAISE_VENDOR_LIKE.getValue()), buyerEmails);
            }
        }

    }

    public ResponseEntity fillData(Long companyId, BiddingPackageVendor biddingPackageVendor) {

        //clone data
        String uriCloneExcel = storageURL + "/attachment/clone";
        AttachmentDto src = new AttachmentDto();
        src.setApplication("bsr-service");
        src.setRefType("bsr");
        src.setRefId(templateExcelId);

        AttachmentDto target = new AttachmentDto();
        target.setApplication("bsr-service");
        target.setRefType("bsr");
        UUID targetId = UUID.randomUUID();
        target.setRefId(String.valueOf(targetId));

        JsonObject clone = new JsonObject();
        clone.put("srcAttachment", src);
        clone.put("targetAttachment", target);

        ResponseEntity cloneRes = pushToSap.pushDataRaw(companyId, adminId, "vi", clone, uriCloneExcel);
        BaseResponse<Object> response = (BaseResponse<Object>) cloneRes.getBody();
        List dataRes = (List) response.getData();
        Map<String, Object> dataBody = (Map<String, Object>) dataRes.get(0);
        Long idClone = (Long) dataBody.get("id");
        String refIdClone = (String) dataBody.get("refId");

        // --> set which column to fill
        PayloadExcelDto column = new PayloadExcelDto();
        column.setName("A");
        column.setFullName("B");
        column.setStreet("C");
        column.setEmail("D");
        column.setTaxNumber("E");

        // --> set data to column
        List<PayloadExcelDto> dataColumns = new ArrayList<>();
        PayloadExcelDto item = new PayloadExcelDto();
        item.setName(biddingPackageVendor.getShortName());
        item.setFullName(biddingPackageVendor.getFormalName());
        item.setStreet(biddingPackageVendor.getAddressVendor());
        item.setEmail(biddingPackageVendor.getEmail());
        item.setTaxNumber(biddingPackageVendor.getTaxIdentificationNumber());
        dataColumns.add(item);

        // set value payload
        JsonObject payloadValue = new JsonObject();
        payloadValue.put("start", "A8");
        payloadValue.put("config", column);
        payloadValue.put("data", dataColumns);

        // set value payload
        JsonObject sheet = new JsonObject();
        sheet.put("Sheet1", payloadValue);
        // set value payload
        JsonObject payload = new JsonObject();
        payload.put("application", "bsr-service");
        payload.put("refName", "bsr");
        payload.put("refType", "bsr");
        payload.put("refId", refIdClone);
        payload.put("ids", List.of(idClone));
        payload.put("action", List.of("fill"));
        payload.put("props", sheet);

        // call API fill data
        String uriFillExcel = storageURL + "/attachment/action";
        return pushToSap.pushDataRaw(companyId, adminId, "vi", payload, uriFillExcel);
    }

    public Boolean test(Long companyId, String id) {
        Optional<BiddingPackageVendor> biddingPackageVendor = repository.findById(id);
        ResponseEntity res = fillData(companyId, biddingPackageVendor.get());
        BaseResponse<Object> response = (BaseResponse<Object>) res.getBody();
        List data = (List) response.getData();
        Map<String, Object> dataBody = (Map<String, Object>) data.get(0);
        Map<String, Object> dataData = (Map<String, Object>) dataBody.get("file");
        String idFile = (String) dataData.get("id");
        return true;
    }

    public List<BiddingPackageVendor> filterByBiddingPackageLetter(Long companyId, String biddingPackageLetterId) {
        List<BiddingPackageVendor> biddingPackageVendors = repository.filterByBiddingPackageLetter(companyId, biddingPackageLetterId);
        return biddingPackageVendors;
    }

    @Transactional(readOnly = true)
    public List<BiddingPackageVendor> filterByIds(Long companyId, String actorId, Set<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        List<BiddingPackageVendor> biddingPackageVendors = repository.findAllByCompanyIdAndIdInAndStatus
                (companyId, ids, Constants.ENTITY_ACTIVE);
        return biddingPackageVendors;
    }

    public void submitSentQuotes(Long companyId, BiddingPackageVendor biddingPackageVendor) {
        Map<String, Object> mappers = new HashMap<>();
        mappers.put("biddingPackageCode", biddingPackageVendor.getBiddingPackageCode());
        mappers.put("email", biddingPackageVendor.getEmail());
        mappers.put("formalName", biddingPackageVendor.getFormalName());
        mappers.put("taxIdentificationNumber", biddingPackageVendor.getTaxIdentificationNumber());
        mappers.put("representative", biddingPackageVendor.getRepresentative());

        Map<String, List<String>> vendorEmails = new HashMap<>();
        vendorEmails.put(EMAILS_KEY, Arrays.asList(biddingPackageVendor.getEmail()));

        sendNotificationToVendor(companyId, "system", mappers, Set.of(EventActionEnum.SUBMIT_CONFIRM_FILE.getValue()), vendorEmails);

    }

    public void submitSentQuotesBuyer(Long companyId, BiddingPackageVendor biddingPackageVendor) {
        Optional<BiddingPackage> biddingPackage = StaticContextAccessor.getBean(BiddingPackageRepository.class).findByCompanyIdAndCodeAndStatus(
                companyId, biddingPackageVendor.getBiddingPackageCode(), ENTITY_ACTIVE);
        if (biddingPackage.isPresent()) {
            if (biddingPackage.get().getEmail() != null) {
                Map<String, Object> buyerMappers = new HashMap<>();
                buyerMappers.put("biddingPackageCode", biddingPackageVendor.getBiddingPackageCode());
                buyerMappers.put("email", biddingPackageVendor.getEmail());
                buyerMappers.put("formalName", biddingPackageVendor.getFormalName());
                buyerMappers.put("taxIdentificationNumber", biddingPackageVendor.getTaxIdentificationNumber());
                buyerMappers.put("representative", biddingPackageVendor.getRepresentative());
                buyerMappers.put("buyer", biddingPackage.get().getBuyerFullName());

                Map<String, List<String>> buyerEmails = new HashMap<>();
                buyerEmails.put(EMAILS_KEY, Arrays.asList(biddingPackage.get().getEmail()));

                SingleEventSentByTemplateCommand command = SingleEventSentByTemplateCommand.builder()
                        .userId("system")
                        .application(applicationName)
                        .code(EventCodeEnum.SUBMIT_QUOTE.getValue())
                        .locale("vi")
                        .actions(Set.of(EventActionEnum.SUBMIT_CONFIRM_FILE.getValue()))
                        .channels(Set.of(Constants.EMAIL))
                        .mappers(buyerMappers)
                        .to(buyerEmails)
                        .build();

                eventService.sendByTemplates(companyId, "system", command);


            }
        }
    }

    public BiddingPackageVendor submitBiddingPackageDocument(Long companyId, String biddingPackageCode, List<String> partCodes, String userId) {
        BiddingPackageVendor biddingPackageVendor = repository.findByBiddingPackageCodeAndStateInAndUserId(
                biddingPackageCode, BpVendorStateEnum.available(), userId).orElseThrow(() ->
                new BusinessException(ValidationCode.not_found));

        if (biddingPackageVendor.getSituation() == null || Objects.equals(biddingPackageVendor.getSituation(), HsMethodEnum.NORMAL.getValue())) {
            biddingPackageVendor.setSubmitDate(new Date());
            biddingPackageVendor.setSubmitMethod(BpVendorSubmitStateEnum.ONLINE.getValue());
            biddingPackageVendor.setState(BpVendorStateEnum.APPROVED.getValue());
            // send mail to buyer and vendor
            submitSentQuotes(companyId, biddingPackageVendor);
            submitSentQuotesBuyer(companyId, biddingPackageVendor);

        } else if (Objects.equals(biddingPackageVendor.getSituation(), HsMethodEnum.RE_OFFER.getValue())) {
            biddingPackageVendor.setSituationState(SituationStateEnum.FEED_BACK.getValue());
            biddingPackageVendor.setSituationSubmitDate(new Date());
        }

        if (biddingPackageVendor.getEvaluationState() == null) {
            biddingPackageVendor.setEvaluationState(BpVendorEvaluationStateEnum.NOT_YET.getValue());
        }

        if (partCodes != null && !partCodes.isEmpty()) {
            biddingPackageVendor.setPartCodes(StringFormat.convertToString(partCodes, ";"));
        }

        //PREPARE NOTICE
        //get template notice
        FirebaseDataNotiDTO dataNoti = new FirebaseDataNotiDTO();
        dataNoti.setAction("SEND_OFFER_VENDOR");
        dataNoti.setApplication("ebidding-bsr-service");
        dataNoti.setCollapseKey("SEND_OFFER_VENDOR");
        dataNoti.setEvent("SEND_OFFER_VENDOR");
        dataNoti.setCode("bsr.notiSendOfferVendor");
        dataNoti.setArgs("code");
        dataNoti.setParams(List.of(biddingPackageCode));
        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCodeAndStatus(biddingPackageCode, ENTITY_ACTIVE);
        // prepare data
        if (biddingPackageOptional.isPresent()) {
            Map<String, Object> map = new HashMap<>();
            map.put("vendorName", biddingPackageVendor.getFormalName());
            map.put("biddingPackageCode", biddingPackageVendor.getBiddingPackageCode());
            map.put("biddingPackageName", biddingPackageOptional.get().getName());
            //send notice
//            eventService.prepareNotice(companyId, userId, dataNoti, map);
            FirebaseDto dto = new FirebaseDto();
            dto.setCid(companyId);
            dto.setUid(biddingPackageOptional.get().getCreateBy());
            dto.setDataNoti(dataNoti);
            dto.setMap(map);
            applicationEventPublisher.publishEvent(new PushFirebaseNoticeEvent(new Object(), companyId, 1, null, dto));
        }

        return repository.save(biddingPackageVendor);
    }

    public BiddingPackageVendor cancelBiddingPackageDocument(Long companyId, String biddingPackageCode, List<String> partCodes, String userId) {
        BiddingPackageVendor biddingPackageVendor = repository.findByBiddingPackageCodeAndStateInAndUserId(
                biddingPackageCode, BpVendorStateEnum.available(), userId).orElseThrow(() ->
                new BusinessException(ValidationCode.not_found));

        if (biddingPackageVendor.getSituation() == null || Objects.equals(biddingPackageVendor.getSituation(), HsMethodEnum.NORMAL.getValue())) {
            biddingPackageVendor.setSubmitDate(new Date());
            biddingPackageVendor.setSubmitMethod(BpVendorSubmitStateEnum.ONLINE.getValue());
            biddingPackageVendor.setState(BpVendorStateEnum.RECALL.getValue());
            // send mail to buyer and vendor
//            submitSentQuotes(companyId, biddingPackageVendor);
//            submitSentQuotesBuyer(companyId, biddingPackageVendor);

        } else if (Objects.equals(biddingPackageVendor.getSituation(), HsMethodEnum.RE_OFFER.getValue())) {
            biddingPackageVendor.setSituationState(SituationStateEnum.FEED_BACK.getValue());
            biddingPackageVendor.setSituationSubmitDate(new Date());
        }
//
//        if (biddingPackageVendor.getEvaluationState() == null) {
//            biddingPackageVendor.setEvaluationState(BpVendorEvaluationStateEnum.NOT_YET.getValue());
//        }

        if (partCodes != null && !partCodes.isEmpty()) {
            biddingPackageVendor.setPartCodes(StringFormat.convertToString(partCodes, ";"));
        }

        return repository.save(biddingPackageVendor);
    }

    @Transactional(readOnly = true)
    public List<BpVendorMilestoneDto> findVendorsByMilestone(Long companyId, String uid, String biddingPackageCode) throws ParseException {
        Pageable pageable = PageRequest.of(0, 10000);
        BiddingPackageDto biddingPackageDto = StaticContextAccessor.getBean(BiddingPackageService.class).findOne(companyId, biddingPackageCode);
        if (biddingPackageDto.getExtensionNumber() == 0) {
            Page<BiddingPackageVendor> vendors = repository.filterByBiddingPackage(biddingPackageCode,
                    Constants.ENTITY_ACTIVE,
                    List.of(BpVendorStateEnum.APPROVED.getValue(), BpVendorStateEnum.IN_PROGRESS.getValue()),
                    null,
                    null,
                    null,
                    pageable);
            if (vendors.hasContent()) {
                Map<Long, List<BiddingPackageVendor>> map = new HashMap<>();
                map.put(biddingPackageDto.getExtensionNumber(), vendors.getContent());

                Map<Long, Date> mapClose = new HashMap<>();
                Map<Long, String> mapReportNumber = new HashMap<>();
                Map<Long, Date> mapReportNumberDate = new HashMap<>();
                Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCodeAndStatus(biddingPackageCode, ENTITY_ACTIVE);
                biddingPackageOptional.ifPresent(biddingPackage -> mapClose.put(biddingPackageDto.getExtensionNumber(), biddingPackage.getCloseTime()));
                biddingPackageOptional.ifPresent(biddingPackage -> mapReportNumber.put(biddingPackageDto.getExtensionNumber(), ""));
                biddingPackageOptional.ifPresent(biddingPackage -> mapReportNumberDate.put(biddingPackageDto.getExtensionNumber(), null));
                return BpVendorMilestoneDto.convert(map, mapClose, mapReportNumber, mapReportNumberDate);
            }
        }

        BpLetterCriteria criteria = BpLetterCriteria.builder()
                .biddingPackageCodes(List.of(biddingPackageCode))
                .states(List.of(BpLetterStateEnum.APPROVED.getValue()))
                .types(List.of(Constants.EXTENSION_LETTER))
                .build();
        Page<BiddingPackageLetterDto> pagedExtensionLetters = StaticContextAccessor.getBean(BiddingPackageLetterService.class)
                .filterV2(companyId, uid, criteria, pageable);

        if (pagedExtensionLetters.hasContent()) {
            List<BiddingPackageLetterDto> dtos = pagedExtensionLetters.getContent();
//            luu thoi diem dong thau theo tung lan gia han
            Map<Long, Date> map = new HashMap<>();
//            luu so cong van theo tung lan gia han
            Map<Long, String> reportNumber = new HashMap<>();
            Map<Long, Date> reportNumberDate = new HashMap<>();
            for (BiddingPackageLetterDto item : dtos) {
                map.put(0L, item.getClosedBiddingDate());
                if (!map.containsKey(item.getExtensionNumber())) {
                    map.put(item.getExtensionNumber(), item.getNewCloseBiddingDate());
                    reportNumber.put(item.getExtensionNumber(), item.getReportNumber());
                    reportNumberDate.put(item.getExtensionNumber(), item.getModifiedDate());
                }
            }

//            BiddingPackageLetterDto latestExtensionLetter = dtos.get(0);
            List<BiddingPackageVendor> biddingPackageVendors = repository.filterByMilestoneAfterClose(companyId, biddingPackageCode,
                    List.of(BpVendorStateEnum.APPROVED.getValue(), BpVendorStateEnum.IN_PROGRESS.getValue()));

//            luu danh sach nha thau mua, hop ho so theo tung lan gia han
            Map<Long, List<BiddingPackageVendor>> result = new HashMap<>();
            for (Map.Entry<Long, Date> entry : map.entrySet()) {
                List<BiddingPackageVendor> vendors = biddingPackageVendors.stream()
                        .filter(o -> ((o.getSubmitDate() != null &&
                                (entry.getValue().after(o.getSubmitDate())) || entry.getValue().equals(o.getSubmitDate())))
                                ||
                                (o.getBoughtDate() != null &&
                                        (entry.getValue().after(o.getBoughtDate())) || entry.getValue().equals(o.getBoughtDate())))
                        .distinct()
                        .collect(Collectors.toList());
                result.put(entry.getKey(), vendors);
            }
            return BpVendorMilestoneDto.convert(result, map, reportNumber, reportNumberDate);
        }
        return new ArrayList<>();
    }

    public void updateEvaluationState(Long companyId, String biddingPackageCode, List<String> vendorCodes, String evaluationState) {
        List<BiddingPackageVendor> biddingPackageVendors = new ArrayList<>();
        if (vendorCodes != null) {
            biddingPackageVendors = repository.findByBiddingPackageCodeAndCodeInAndStatus(biddingPackageCode, vendorCodes, ENTITY_ACTIVE);
        }
        if (biddingPackageVendors.size() > 0) {
            for (BiddingPackageVendor biddingPackageVendor : biddingPackageVendors) {
                biddingPackageVendor.setEvaluationState(evaluationState);
            }
            repository.saveAll(biddingPackageVendors);
        }
    }

    public void updateEvaluationStateAll(Long companyId, String biddingPackageCode, List<String> vendorCodes, String evaluationState1, String evaluationState2) {
        List<BiddingPackageVendor> biddingPackageVendors = repository.findByBiddingPackageCodeAndStatus(biddingPackageCode, ENTITY_ACTIVE);

        if (biddingPackageVendors.size() > 0) {
            List<BiddingPackageVendor> changedBiddingPackageVendors = new ArrayList<>();

            for (BiddingPackageVendor biddingPackageVendor : biddingPackageVendors) {
                if (!Objects.equals(biddingPackageVendor.getState(), BpVendorStateEnum.APPROVED.getValue())) continue;

                if (vendorCodes.contains(biddingPackageVendor.getCode())) {
                    biddingPackageVendor.setEvaluationState(evaluationState1);

                } else {
                    biddingPackageVendor.setEvaluationState(evaluationState2);
                }

                changedBiddingPackageVendors.add(biddingPackageVendor);
            }
            if (changedBiddingPackageVendors.size() > 0) {
                repository.saveAll(biddingPackageVendors);
            }
        }
    }

    public Boolean verifyFromSAP(Long companyId, String userId, Object payload) {
        VendorDto vendor = MapperUtils.map(payload, VendorDto.class);

        List<BiddingPackageVendor> biddingPackageVendors = repository.findByTaxIdentificationNumberAndStateInAndStatus(
                vendor.getTaxIdentificationNumber(),
                List.of(BpVendorStateEnum.NO_CONTRACTOR.getValue(), BpVendorStateEnum.NO_ACCOUNT.getValue()),
                ENTITY_ACTIVE);

        if (biddingPackageVendors.size() > 0) {
            for (BiddingPackageVendor biddingPackageVendor : biddingPackageVendors) {
                biddingPackageVendor.setCode(vendor.getCode());
                biddingPackageVendor.setShortName(vendor.getShortName());
                biddingPackageVendor.setFormalName(vendor.getFormalName());
                biddingPackageVendor.setAddressVendor(vendor.getAddress());
                biddingPackageVendor.setState(BpVendorStateEnum.NO_ACCOUNT.getValue());
            }
            repository.saveAll(biddingPackageVendors);
        }

        return Boolean.TRUE;
    }


    // HashMap<String, List<String>> partCodes: eg: {vendor1: [1,2], vendor2: [3], ..}
    public List<BiddingPackageVendor> updateSituation(String biddingPackageCode, List<String> vendorCodes, String groupVersion,
                                                      String situation, String situationState, HashMap<String, List<String>> partCodes) {
        List<BiddingPackageVendor> biddingPackageVendors = repository.findByBiddingPackageCodeAndCodeInAndStatus(
                biddingPackageCode, vendorCodes, ENTITY_ACTIVE);

        if (biddingPackageVendors.size() == 0) return null;

        for (BiddingPackageVendor vendor : biddingPackageVendors) {
            vendor.setSituation(situation);
            vendor.setSituationState(situationState);
            if (partCodes != null) {
                List<String> vendorPartCodes = partCodes.getOrDefault(vendor.getCode(), new ArrayList<>());
                vendor.setPartCodes(StringFormat.convertToString(vendorPartCodes, ";"));
                vendor.setGroupVersion(groupVersion);
            }
        }
        return repository.saveAll(biddingPackageVendors);
    }

    public List<BiddingPackageVendorDto> filterRelateQuotationDoc(Long companyId, String userId, Map<String, Object> filter) {

        String biddingPackageCode = (String) filter.get("biddingPackageCode");
        String situation = (String) filter.getOrDefault("situation", null);
        List<String> situationState = (List<String>) filter.getOrDefault("situationState", new ArrayList<String>());
        Integer hasFeedBack = (Integer) filter.getOrDefault("hasFeedBack", null);
        if (hasFeedBack == 1) {
            situationState = SituationStateEnum.getFeedBack();
        }

        List<BiddingPackageVendor> vendors = repository.filterByBiddingPackage2(biddingPackageCode, ENTITY_ACTIVE,
                null, situation, situationState, null);

        return MapperUtils.map(vendors, BiddingPackageVendorDto.class);
    }

    public void validSentLetter(Long cid, String id) {
        BiddingPackageVendor vendor = this.getById(id);
        if (vendor.getPushLetterState() != null && vendor.getPushLetterState().equals(BpVendorPushStateEnum.WAITING.getValue())) {
            BiddingPackage biddingPackage = StaticContextAccessor.getBean(BiddingPackageRepository.class)
                    .findByCodeAndStatus(vendor.getBiddingPackageCode(), ENTITY_ACTIVE).orElseThrow(() -> new BusinessException(ValidationCode.not_found));
            if (List.of(
                    BiddingTypeEnum.COMPARE_COMPETITIVE_QUOTE.getValue(),
                    BiddingTypeEnum.DIRECT_PURCHASE.getValue(),
                    BiddingTypeEnum.DOMESTIC_LIMITED_BIDDING.getValue(),
                    BiddingTypeEnum.INTERNATIONAL_LIMITED_BIDDING.getValue(),
                    BiddingTypeEnum.DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER.getValue(),
                    BiddingTypeEnum.INTERNATIONAL_SHORT_TERM_COMPETITIVE_OFFER.getValue()
            ).contains(biddingPackage.getBiddingType())) {
                throw new BusinessException(BusinessCode.vendor_is_not_sent_letter);
            }
        }
    }

    public List<BiddingPackageVendor> findVendors(Long companyId, String biddingPackageCode, List<String> codes) {
        return repository.findByCompanyIdAndBiddingPackageCodeAndCodeInAndStatus(companyId, biddingPackageCode, codes, Constants.ENTITY_ACTIVE);
    }

    public BiddingPackageVendor changeSituationState(Long companyId, String userId, String id, HashMap<String, Object> cmd) {
        BiddingPackageVendor vendor = this.repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));
        try {
            String situationState = String.valueOf(cmd.get("state"));

            if (SituationStateEnum.of(situationState) == null)
                throw new BusinessException(ValidationCode.situation_state_error);

            vendor.setSituationState(situationState);

            if (situationState.equals(SituationStateEnum.CONFIRMED.getValue())) {
                vendor.setSituationSubmitDate(new Date());
                vendor.setSituationSubmitMethod(BpVendorSubmitStateEnum.EXPRESS_DELIVERY.getValue());
            }

            return this.repository.save(vendor);

        } catch (Exception ex) {
            log.error(ex.getMessage());
            throw new BusinessException(BusinessCode.data_error);
        }
    }

    @Transactional
    public void changeEvaluationStateByCancelBiddingPackage(Long companyId, String biddingPackage) {
        List<BiddingPackageVendor> vendors = repository.findByCompanyIdAndBiddingPackageCode(companyId, biddingPackage);
        for (BiddingPackageVendor item : vendors) {
            item.setEvaluationState(BpVendorEvaluationStateEnum.NOT_YET.getValue());
        }
        repository.saveAll(vendors);
    }

    public void uploadReferral(Long cid, String uid, String biddingCode, String vendorCode) {
        Optional<BiddingPackageVendor> biddingPackageVendor = repository.findByBiddingPackageCodeAndCode(biddingCode, vendorCode);
        if (biddingPackageVendor.isPresent()) {
            //PREPARE NOTICE
            //get template notice
            FirebaseDataNotiDTO dataNoti = new FirebaseDataNotiDTO();
            dataNoti.setAction("CONFIRM_REFERRAL");
            dataNoti.setApplication("ebidding-bsr-service");
            dataNoti.setCollapseKey("CONFIRM_REFERRAL");
            dataNoti.setEvent("CONFIRM_REFERRAL");
            dataNoti.setCode("bsr.notiConfirmReferral");
            dataNoti.setArgs("code");
            dataNoti.setParams(List.of(biddingPackageVendor.get().getBiddingPackageCode()));
            Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCodeAndStatus(biddingPackageVendor.get().getBiddingPackageCode(), ENTITY_ACTIVE);
            // prepare data
            if (biddingPackageOptional.isPresent()) {
                Map<String, Object> map = new HashMap<>();
                map.put("vendorName", biddingPackageVendor.get().getFormalName());
                map.put("biddingPackageCode", biddingPackageVendor.get().getBiddingPackageCode());
                map.put("biddingPackageName", biddingPackageOptional.get().getName());
                //send notice
                FirebaseDto dto = new FirebaseDto();
                dto.setCid(cid);
                dto.setUid(biddingPackageOptional.get().getCreateBy());
                dto.setDataNoti(dataNoti);
                dto.setMap(map);
                applicationEventPublisher.publishEvent(new PushFirebaseNoticeEvent(new Object(), cid, 1, null, dto));
            }

        }
    }

    public Object verifyVendor(Long cid, String uid, String id) {
        BiddingPackageVendor biddingPackageVendor = repository.findById(id).orElseThrow(() -> new BusinessException(BusinessCode.not_found));

        mappingVendor(cid, biddingPackageVendor);

        return biddingPackageVendor;
    }
}