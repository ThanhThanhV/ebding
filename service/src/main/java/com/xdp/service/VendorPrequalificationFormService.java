package com.xdp.service;

import com.xdp.cache.service.RedisCacheManager;
import com.xdp.command.SingleEventSentByTemplateCommand;
import com.xdp.dto.*;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.tenant.TenantManager;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.EventActionEnum;
import com.xdp.utils.enums.EventCodeEnum;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import static com.xdp.utils.constant.Constants.EMAILS_KEY;
import static com.xdp.utils.constant.Constants.TO;

@Service
public class VendorPrequalificationFormService extends BasePortalService {

    private final VendorPrequalificationFormRepo repo;
    private final VendorPFBusinessSectorRepo vendorPFBusinessSectorRepo;
    private final VendorPrequalificationFormDetailRepo vendorPrequalificationFormDetailRepo;
    private final AttachmentFileRepo attachmentFileRepo;
    private final PushToSap pushToSap;
    private final VendorFinancialDataRepo vendorFinancialDataRepo;
    private PortalService portalService;
    @Value("${nspace.service.tenantVendor:ebiding-public-tenant}")
    private String tenantVendor;
    private final TenantManager tm;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final EventService eventService;

    @Value("${nspace.application:bidding-service}")
    private String applicationName;
    private final SystemConfigService systemConfigService;
    public VendorPrequalificationFormService(RedisCacheManager _redisCacheManager, VendorPrequalificationFormRepo repo, VendorPFBusinessSectorRepo vendorPFBusinessSectorRepo, VendorPrequalificationFormDetailRepo vendorPrequalificationFormDetailRepo, AttachmentFileRepo attachmentFileRepo, PushToSap pushToSap, VendorFinancialDataRepo vendorFinancialDataRepo, PortalService portalService, TenantManager tm, ApplicationEventPublisher applicationEventPublisher, EventService eventService, SystemConfigService systemConfigService) {
        super(_redisCacheManager);
        this.repo = repo;
        this.vendorPFBusinessSectorRepo = vendorPFBusinessSectorRepo;
        this.vendorPrequalificationFormDetailRepo = vendorPrequalificationFormDetailRepo;
        this.attachmentFileRepo = attachmentFileRepo;
        this.pushToSap = pushToSap;
        this.vendorFinancialDataRepo = vendorFinancialDataRepo;
        this.portalService = portalService;
        this.tm = tm;
        this.applicationEventPublisher = applicationEventPublisher;
        this.eventService = eventService;
        this.systemConfigService = systemConfigService;
    }

    @Transactional
    public VendorPrequalificationForm create(Long companyId, String actorId, VendorPrequalificationFormDto dto) {
        switchTenant(tenantVendor);
//        Long cid = companyId;
        Long cid = systemConfigService.getSystemConfig(companyId,actorId);

        VendorPrequalificationForm entity = VendorPrequalificationForm.of(cid, actorId, dto);
        entity.setState(1);
        entity = repo.save(entity);

        Long idEntity = entity.getId();

        // ✅ Lưu danh sách `VendorFinancialData`
        VendorFinancialData vendorFinancialData = VendorFinancialData.of(cid, actorId, dto.getVendorFinancialDataDto());
        vendorFinancialData.setVendorPrequalificationFormId(idEntity);

        vendorFinancialDataRepo.save(vendorFinancialData);

        // ✅ Lưu danh sách `VendorPFBusinessSector`
        List<VendorPFBusinessSector> vendorPFBusinessSectors = dto.getVendorPFBusinessSectorId().stream()
                .map(sectorId -> {
                    VendorPFBusinessSector vendorPFBusinessSector = new VendorPFBusinessSector();
                    vendorPFBusinessSector.setBusinessSectorId(sectorId);
                    vendorPFBusinessSector.setVendorPrequalificationFormId(idEntity);
                    return vendorPFBusinessSector;
                })
                .collect(Collectors.toList());
        vendorPFBusinessSectorRepo.saveAll(vendorPFBusinessSectors);

        // ✅ Lưu tài liệu đính kèm form
        List<AttachmentFile> attachmentFiles = new ArrayList<>();
        List<VendorPrequalificationFormDetail> vendorPrequalificationFormDetails = new ArrayList<>();
        for (AttachmentFileDto attachmentFileDto : dto.getAttachmentFileDtos()) {
            AttachmentFile attachmentFile = AttachmentFile.of(cid, actorId, attachmentFileDto);
            attachmentFile.setParentId(idEntity);
            attachmentFiles.add(attachmentFile);

            VendorPrequalificationFormDetail vendorPrequalificationFormDetail = new VendorPrequalificationFormDetail();
            vendorPrequalificationFormDetail.setType(attachmentFile.getType());
            vendorPrequalificationFormDetail.setRatingCategory(attachmentFile.getFileName());
            vendorPrequalificationFormDetail.setUrl(attachmentFile.getUrl());
            vendorPrequalificationFormDetail.setCriteria(attachmentFile.getUrl() == null ? null : attachmentFile.getFileName());
            vendorPrequalificationFormDetail.setVendorPrequalificationFormId(idEntity);
            vendorPrequalificationFormDetail.setIsPassed(null);
            vendorPrequalificationFormDetail.setCompanyId(cid);
            vendorPrequalificationFormDetail.setCreateBy(actorId);
            vendorPrequalificationFormDetails.add(vendorPrequalificationFormDetail);
        }
        VendorPrequalificationFormDetail autoCriteria = autoCheckVendorExist(dto.getTaxCode(), cid, actorId);
        autoCriteria.setVendorPrequalificationFormId(idEntity);
        vendorPrequalificationFormDetails.add(autoCriteria);

        //check duplicate vendor
        vendorPrequalificationFormDetailRepo.saveAll(vendorPrequalificationFormDetails);
        attachmentFileRepo.saveAll(attachmentFiles); // Lưu tất cả attachment files

        return entity;
    }


    public Page<VendorPrequalificationFormDto> search(Long cid, String uid, Pageable pageable) {
        Page<VendorPrequalificationForm> list = repo.search(cid, pageable);

        List<VendorPrequalificationFormDto> dtos = list.getContent().stream()
                .map(entity -> entity.toDTO(cid, uid, entity))
                .collect(Collectors.toList());

        return new PageImpl<>(dtos, pageable, list.getTotalElements());
    }


    @Transactional
    public VendorPrequalificationForm update(Long companyId, String actorId, VendorPrequalificationFormDto dto, Long id) {
        VendorPrequalificationForm entity = repo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> new BusinessException("Not found"));
        entity.setState(dto.getState());
        entity.setIsPass(dto.getIsPass());
        entity.setReview(dto.getReview());
        entity.setVendorRatingId(dto.getVendorRatingId());
        entity.setIsInternal(dto.getIsInternal());
        entity = repo.save(entity);


        Long idEntity = entity.getId();

        List<VendorPrequalificationFormDetail> vendorPrequalificationFormDetails =
                vendorPrequalificationFormDetailRepo.findAllByVendorPrequalificationFormIdAndCompanyId(idEntity, companyId);

        for (VendorPrequalificationFormDetail vendorPrequalificationFormDetail : vendorPrequalificationFormDetails) {
            for (VendorPrequalificationFormDetailDto vendorPrequalificationFormDetailDto : dto.getVendorPrequalificationFormDetailDtos()) {
                if (vendorPrequalificationFormDetail.getId() == vendorPrequalificationFormDetailDto.getId()) {
                    vendorPrequalificationFormDetail.setIsPassed(vendorPrequalificationFormDetailDto.getIsPassed());
                }
            }
        }

        vendorPrequalificationFormDetailRepo.saveAll(vendorPrequalificationFormDetails);
        if (entity.getIsPass() == true) {
            createVendor(companyId, actorId, entity);
        }
        return entity;
    }

    public VendorPrequalificationFormDetail autoCheckVendorExist(String taxCode, Long cid, String uid) {
        Boolean isVendorExist = pushToSap.checkVendorExist(cid, uid, taxCode);
        VendorPrequalificationFormDetail vendorPrequalificationFormDetail = new VendorPrequalificationFormDetail();
        vendorPrequalificationFormDetail.setIsPassed(isVendorExist == true ? true : false);
        vendorPrequalificationFormDetail.setCompanyId(cid);
        vendorPrequalificationFormDetail.setCreateBy(uid);
        vendorPrequalificationFormDetail.setType("VENDOR_INFO");
        vendorPrequalificationFormDetail.setRatingCategory("Tên và mã số thuế của nhà thầu");
        vendorPrequalificationFormDetail.setCriteria(isVendorExist == true ? "Nhà thầu không đăng ký trùng lặp" : "Đạt");
        return vendorPrequalificationFormDetail;
    }

    public VendorDto createVendor(Long cid, String uid, VendorPrequalificationForm dto) {
        VendorDto vendorDto = new VendorDto();
        vendorDto.setCode(dto.getVendorCode());
        vendorDto.setTaxCode(dto.getTaxCode());
        vendorDto.setEmail(dto.getContactEmail());
        vendorDto.setFormalName(dto.getVendorName());
        vendorDto.setShortName(dto.getVendorName());
        vendorDto.setTaxIdentificationNumber(dto.getTaxCode());
        vendorDto.setPhoneNumber(dto.getPhoneNumber());
        vendorDto.setAddress(dto.getAddress());
        vendorDto.setIsInternal(dto.getIsInternal());
        vendorDto.setVendorRatingId(dto.getVendorRatingId());
        //thong tin lien he
        vendorDto.setVendorContactname(dto.getContactName());
        vendorDto.setPosition(dto.getContactTitle());
        vendorDto.setVendorContactPhoneNumber(dto.getContactNumber());
        vendorDto.setVendorContactEmail(dto.getContactEmail());
        //danh sach tai san ngan hang
        vendorDto.setBankId(dto.getBankId());
        vendorDto.setAccountNumber(dto.getBankAccountNumber());
//        vendorDto.setAccountHolder();
//        vendorDto.setIban();
        pushToSap.createVendor(cid, uid, vendorDto);
        //send email
        Integer state = dto.getState();
        switch (state){
            case 2:
                sendEmailPASS(cid,uid,vendorDto);
                break;
            case 3:
                sendEmailFAIL(cid,uid,vendorDto,dto);
                break;
            case 4:
                sendEmailCLARIFY(cid,uid,vendorDto,dto);
                break;
        }
        return null;
    }


    public VendorPrequalificationFormDto findOne(Long cid, String uid, Long id) {
        VendorPrequalificationForm entity = repo.findByIdAndCompanyId(id, cid)
                .orElseThrow(() -> new BusinessException("Not found"));

        // 1️⃣ Lấy danh sách nhóm ngành
        List<VendorPFBusinessSector> vendorPFBusinessSectors =
                vendorPFBusinessSectorRepo.findAllByVendorPrequalificationFormId(entity.getId());

        List<Long> vendorPFBusinessSectorDtos = vendorPFBusinessSectors.stream()
                .map(VendorPFBusinessSector::getBusinessSectorId)
                .collect(Collectors.toList());

        // 2️⃣ Lấy danh sách VendorPrequalificationFormDetail
        List<VendorPrequalificationFormDetail> vendorPrequalificationFormDetails =
                vendorPrequalificationFormDetailRepo.findAllByVendorPrequalificationFormIdAndCompanyId(entity.getId(), cid);

        // 3️⃣ Lấy danh sách AttachmentFile theo từng VendorPrequalificationFormDetail
        List<VendorPrequalificationFormDetailDto> vendorPrequalificationFormDetailDtos = vendorPrequalificationFormDetails.stream()
                .map(vendorPrequalificationFormDetailDto -> vendorPrequalificationFormDetailDto.toDTO(cid, uid, vendorPrequalificationFormDetailDto))
                .collect(Collectors.toList());

        // 6️⃣ Lấy danh sách tài liệu đính kèm của form
        List<AttachmentFile> attachmentFilesForForm = attachmentFileRepo.findAllByParentId(id);
        List<AttachmentFileDto> attachmentFileDtos = attachmentFilesForForm.stream()
                .map(file -> file.toDTO(cid, uid, file))
                .collect(Collectors.toList());

        // 7️⃣ Lấy danh sách dữ liệu tài chính
        VendorFinancialData vendorFinancialData = vendorFinancialDataRepo.findByVendorPrequalificationFormIdAndCompanyId(id, cid);
        VendorFinancialDataDto vendorFinancialDataDto = vendorFinancialData.toDTO(cid, uid, vendorFinancialData);

        // 8️⃣ Map lại vào DTO chính
        VendorPrequalificationFormDto dto = VendorPrequalificationForm.toDTO(cid, uid, entity);
        dto.setVendorFinancialDataDto(vendorFinancialDataDto);
        dto.setAttachmentFileDtos(attachmentFileDtos);
        dto.setVendorPFBusinessSectorId(vendorPFBusinessSectorDtos);
        dto.setVendorPrequalificationFormDetailDtos(vendorPrequalificationFormDetailDtos);

        return dto;
    }

    private void switchTenant(String tenant) {
        for (Object t : tm.getTenantList()) {
            if (t.toString().equals(tenantVendor)) {
                tm.getCurrentTenant().set(tenantVendor);
                break;
            }
        }
    }

    //gui email
    public void sendEmailPASS(Long cid, String uid, VendorDto dto) {
        // send email
        Map<String, Object> mappers = new HashMap<>();
        mappers.put("formalName", dto.getFormalName());
        Map<String, List<String>> to = new HashMap<>();
        //add email to test ("sonnh@sicix"), remove when deploy prod
        to.put(EMAILS_KEY, Arrays.asList(dto.getEmail(),"sonnh@sicix.com.vn", "ngominhhoang190@gmail.com", "hoangnm@sicix.com.vn"));
        to.put(TO, Arrays.asList(dto.getEmail(),"sonnh@sicix.com.vn", "ngominhhoang190@gmail.com", "hoangnm@sicix.com.vn"));

        sendNotificationToVendor(cid, "system", mappers, Set.of(EventActionEnum.PASS_PRE_VALUATE.getValue()), to, EventCodeEnum.PASS_PRE_VALUATE.getValue());

//        // create check list for buyer
//        CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
//                .biddingPackageCode(null)
//                .type(CheckListTypeEnum.CHECK_LIST_TYPE_160.getValue())
//                .refType(BiddingPackageVendor.class.getSimpleName())
//                .refId(dto.getCode())
//                .payload(CheckListPayloadDto.builder()
//                        .type(BiddingPackage.class.getSimpleName())
//                        .code(null)
//                        .build())
//                .requireDone(Constants.REQUIRE_ALL)
//                .masterUid(uid)
//                .title("Thêm nhà thầu vào gói thầu")
//                .involve(List.of(uid))
//                .build();
//
//        applicationEventPublisher.publishEvent(new AsyncCreateCheckListEvent(this, cid, 0, null, createCheckListDto));
    }

    public void sendEmailFAIL(Long cid, String uid, VendorDto vendorDto, VendorPrequalificationForm dto) {
        // send email
        Map<String, Object> mappers = new HashMap<>();
        mappers.put("formalName", vendorDto.getFormalName());
        mappers.put("review", dto.getReview());

        Map<String, List<String>> to = new HashMap<>();
        //add email to test ("sonnh@sicix"), remove when deploy prod
        to.put(EMAILS_KEY, Arrays.asList(vendorDto.getEmail(),"sonnh@sicix.com.vn", "ngominhhoang190@gmail.com", "hoangnm@sicix.com.vn"));
        to.put(TO, Arrays.asList(vendorDto.getEmail(),"sonnh@sicix.com.vn", "ngominhhoang190@gmail.com", "hoangnm@sicix.com.vn"));

        sendNotificationToVendor(cid, "system", mappers, Set.of(EventActionEnum.FAIL_PRE_VALUATE.getValue()), to, EventCodeEnum.FAIL_PRE_VALUATE.getValue() );
    }

    public void sendEmailCLARIFY(Long cid, String uid, VendorDto vendorDto, VendorPrequalificationForm dto) {
        // send email
        Map<String, Object> mappers = new HashMap<>();
        mappers.put("formalName", vendorDto.getFormalName());
//        mappers.put("biddingName", dto.getReview());

        Map<String, List<String>> to = new HashMap<>();
        //add email to test ("sonnh@sicix"), remove when deploy prod
        to.put(EMAILS_KEY, Arrays.asList(vendorDto.getEmail(),"sonnh@sicix.com.vn", "ngominhhoang190@gmail.com", "hoangnm@sicix.com.vn"));
        to.put(TO, Arrays.asList(vendorDto.getEmail(),"sonnh@sicix.com.vn", "ngominhhoang190@gmail.com", "hoangnm@sicix.com.vn"));

        sendNotificationToVendor(cid, "system", mappers, Set.of(EventActionEnum.CLARIFY_PRE_VALUATE.getValue()), to, EventCodeEnum.CLARIFY_PRE_VALUATE.getValue());
    }

    private void sendNotificationToVendor(Long companyId, String uid,
                                          Map<String, Object> mappers, Set<String> actions,
                                          Map<String, List<String>> to, String code) {
        // send to vendor
//        Long portalCompanyId = getSystemConfig(companyId);

        SingleEventSentByTemplateCommand command = SingleEventSentByTemplateCommand.builder()
                .userId("system")
                .application(applicationName)
                .code(code)
                .locale("vi").actions(actions)
                .channels(Set.of(Constants.EMAIL))
                .mappers(mappers).to(to)
                .build();

        eventService.sendByTemplates(companyId, uid, command);
    }
}
