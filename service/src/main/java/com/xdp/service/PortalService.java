package com.xdp.service;


import com.xdp.cache.service.RedisCacheManager;
import com.xdp.command.DocumentCheckExistCommand;
import com.xdp.command.RegistryBiddingPackageCommand;
import com.xdp.command.SubmitBiddingPackageDocumentCommand;
import com.xdp.dto.*;
import com.xdp.ebiddinglib.utils.enums.BiddingTypeEnum;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.tenant.TenantManager;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingDocument;
import com.xdp.model.BiddingPackage;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.model.VendorUser;
import com.xdp.repository.BiddingDocumentRepository;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.TenderNoticePortalRepo;
import com.xdp.repository.TenderNoticeRepository;
import com.xdp.utils.StringFormat;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.BiddingPackageEnum;
import com.xdp.utils.enums.FromSourceEnum;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PortalService extends BasePortalService {

    @Value("${nspace.service.storage.PREVIEW_URL:nothing}")
    public String storagePreviewPublicUrl;

    @Value("${nspace.service.tenantVendor:ebiding-public-tenant}")
    public String tenantVendor;

    private final BiddingPackageVendorService biddingPackageVendorService;
    private final BiddingPackageRepository biddingPackageRepository;
    private final BiddingPackageService biddingPackageService;
    private final VendorUserService vendorUserService;
    private final TenderNoticeRepository tenderNoticeRepository;
    private final DocumentService documentService;
    private final TenderNoticeService tenderNoticeService;
    private final TenantManager tm;
    private final BiddingDocumentRepository biddingDocumentRepository;
    private final SystemConfigService systemConfigService;
    private final TenderNoticePortalRepo tenderNoticePortalRepo;
    private static final String BIDDING_CLOSING = "BIDDING_CLOSING";
    private static final String BIDDING = "BIDDING";
    private static final List<String> STATES = List.of(BIDDING_CLOSING, BIDDING);

    public PortalService(RedisCacheManager _redisCacheManager,
                         SystemConfigService systemConfigService,
                         TenderNoticePortalRepo tenderNoticePortalRepo,
                         BiddingPackageVendorService _biddingPackageVendorService,
                         BiddingDocumentRepository biddingDocumentRepository,
                         BiddingPackageRepository biddingPackageRepository, BiddingPackageService biddingPackageService, VendorUserService _vendorUserService, TenderNoticeRepository _tenderNoticeRepository, DocumentService documentService, TenderNoticeService tenderNoticeService, TenantManager tm) {
        super(_redisCacheManager);
        this.biddingPackageVendorService = _biddingPackageVendorService;
        this.biddingPackageRepository = biddingPackageRepository;
        this.biddingDocumentRepository = biddingDocumentRepository;
        this.biddingPackageService = biddingPackageService;
        this.vendorUserService = _vendorUserService;
        this.tenderNoticeRepository = _tenderNoticeRepository;
        this.documentService = documentService;
        this.tenderNoticeService = tenderNoticeService;
        this.tm = tm;
        this.systemConfigService = systemConfigService;
        this.tenderNoticePortalRepo = tenderNoticePortalRepo;
    }

    public BiddingPackageVendor registryBiddingPackage(Long cid, String uid, RegistryBiddingPackageCommand cmd) {
        switchTenant(tenantVendor);
        Long companyId = getCacheCompanyByCompanyId(cid);
        return biddingPackageVendorService.registryBiddingPackage(companyId, uid, cmd);
    }

    public Page<PortalTenderNoticeDto> getBiddingPackage(Long cid, String uid, Map<String, Object> request, Pageable pageable) {
        Long companyId = systemConfigService.getSourceCompanyConfig(cid, "system");

        String query = request.containsKey("search") ? (String) request.get("search") : null;
        List<String> states = request.containsKey("states") ? (List<String>) request.get("states") : null;

        List<String> bidCodes = null;
        if (states == null || states.isEmpty()) {
            states = null;
        } else {
            bidCodes = biddingPackageRepository.findAllByCompanyIdAndStateIn(companyId, states)
                    .stream()
                    .map(BiddingPackage::getCode).toList();

        }

        Map<String, BiddingDocument> biddingDocumentMap = biddingDocumentRepository.findByCompanyId(companyId)
                .stream()
                .collect(Collectors.toMap(
                        BiddingDocument::getBiddingCode,
                        document -> document,
                        (existing, replacement) -> existing));

        Page<PortalTenderNoticeDtoInterface> tenderNotices = tenderNoticeRepository.getBiddingPackageByUser(
                uid, query, bidCodes, pageable);
        List<PortalTenderNoticeDto> dtos = MapperUtils.map(tenderNotices.getContent(), PortalTenderNoticeDto.class);
        for (PortalTenderNoticeDto item : dtos) {
            if (item.getNewCloseBiddingDate() != null) {
                item.setCloseBiddingDate(item.getNewCloseBiddingDate());
            }
            BiddingDocument biddingDocument = biddingDocumentMap.get(item.getBiddingCode());
            if (biddingDocument != null) {
                item.setDocumentReleaseDate(biddingDocument.getDocumentReleaseDate());
                item.setBidClosingTime(biddingDocument.getBidOpeningTime());
                item.setBidClosingTime(biddingDocument.getBidClosingTime());
            }
        }
        return new PageImpl<>(dtos, pageable, tenderNotices.getTotalElements());
    }

    public Page<PortalTenderNoticeDto> getBiddingPackageByVendorCode(Long cid, String uid, Map<String, Object> request, Pageable pageable) {
        Long companyId = systemConfigService.getSourceCompanyConfig(cid, "system");

        String query = request.containsKey("search") ? (String) request.get("search") : null;
        List<String> states = request.containsKey("states") ? (List<String>) request.get("states") : null;
        String vendorCode = request.containsKey("vendorCode") ? (String) request.get("vendorCode") : null;

        /*List<String> bidCodes = null;
        if (states == null || states.isEmpty()) {
            states = null;
        } else {
            bidCodes = biddingPackageRepository.findAllByCompanyIdAndStateIn(companyId, states)
                    .stream()
                    .map(BiddingPackage::getCode).toList();

        }*/

        LocalDateTime localDateTime = LocalDateTime.now().withSecond(0).withNano(0);
// Convert LocalDate to java.util.Date
        Instant utilDate = localDateTime.atZone(ZoneId.of("Asia/Ho_Chi_Minh")).toInstant();
        List<String> bidCodes = null;
        if (states == null || states.isEmpty()) {
            bidCodes = biddingDocumentRepository.findByDocumentReleaseDateLte(companyId, utilDate)
                    .stream()
                    .map(BiddingDocument::getBiddingCode).toList();
        } else if (states.contains(BIDDING) && states.contains(BIDDING_CLOSING)){
            bidCodes = biddingDocumentRepository.findByDocumentReleaseDateLte(companyId, utilDate)
                    .stream()
                    .map(BiddingDocument::getBiddingCode).toList();
        }else if (states.contains(BIDDING)){
            bidCodes = biddingDocumentRepository
                    .findByDocumentReleaseDateLteAndBidClosingTimeAfter(companyId, utilDate, utilDate)
                    .stream()
                    .map(BiddingDocument::getBiddingCode).toList();

        }else if (states.contains(BIDDING_CLOSING)){
            bidCodes = biddingDocumentRepository
                    .findByDocumentReleaseDateLteAndBidClosingTimeBefore(companyId, utilDate, utilDate)
                    .stream()
                    .map(BiddingDocument::getBiddingCode).toList();
        }

        Map<String, BiddingDocument> biddingDocumentMap = biddingDocumentRepository.findByCompanyId(companyId)
                .stream()
                .collect(Collectors.toMap(
                        BiddingDocument::getBiddingCode,
                        document -> document,
                        (existing, replacement) -> existing));

        Page<PortalTenderNoticeDtoInterface> tenderNotices = tenderNoticeRepository.getBiddingPackageByVendorCode(
                vendorCode, query, bidCodes, pageable);
        List<PortalTenderNoticeDto> dtos = MapperUtils.map(tenderNotices.getContent(), PortalTenderNoticeDto.class);
        for (PortalTenderNoticeDto item : dtos) {
            if (item.getNewCloseBiddingDate() != null) {
                item.setCloseBiddingDate(item.getNewCloseBiddingDate());
            }
            BiddingDocument biddingDocument = biddingDocumentMap.get(item.getBiddingCode());
            if (biddingDocument != null) {
                item.setDocumentReleaseDate(biddingDocument.getDocumentReleaseDate());
                item.setBidClosingTime(biddingDocument.getBidOpeningTime());
                item.setBidClosingTime(biddingDocument.getBidClosingTime());
            }
        }
        return new PageImpl<>(dtos, pageable, tenderNotices.getTotalElements());
    }

    public VendorUser getVendorByUser(Long cid, String uid, String portalUserId) {
        switchTenant(tenantVendor);
        Long companyId = getCacheCompanyByCompanyId(cid);

        return vendorUserService.getByUser(companyId, uid, portalUserId);
    }

    public List<DocumentPortalDto> getDocuments(Long cid, String uid, String refType, String refId) {
        switchTenant(tenantVendor);
//        Long companyId = getCacheCompanyByCompanyId(cid);

        List<DocumentDto> documentDtos = documentService.getForPortal(cid, uid, refType, refId);
        if (!documentDtos.isEmpty()) {
            documentDtos.forEach(doc -> {
                String fileLink = doc.getApprovalFileId() == null ? doc.getRef() : doc.getApprovalFileId();
                if (fileLink == null) {
                    fileLink = doc.getNotes();
                }
                if (!StringFormat.isHttpOrHttpsUrl(fileLink)) {
                    fileLink = String.format("%s/file/preview/%s?cid=%d", storagePreviewPublicUrl, fileLink, cid);
                    doc.setRef(fileLink);
                }
            });
        }

        return MapperUtils.map(documentDtos, DocumentPortalDto.class);
    }

    @Transactional
    public List<DocumentPortalDto> submitBiddingPackageDocument(Long cid, String uid, SubmitBiddingPackageDocumentCommand cmd) {
        switchTenant(tenantVendor);
        if (cmd.getDocuments().isEmpty()) throw new BusinessException(ValidationCode.please_attach_document);

        Long companyId = getCacheCompanyByCompanyId(cid);

        BiddingPackage biddingPackage = biddingPackageRepository.findByCompanyIdAndCode(companyId, cmd.getBiddingPackageCode())
                .orElseThrow(() -> new BusinessException(BusinessCode.bidding_package_not_found));

        if (!BiddingTypeEnum.SHORT_TENDER.getValue().equalsIgnoreCase(biddingPackage.getBiddingType())) {
            if (BiddingPackageEnum.getStateReminderCloseBidding().contains(biddingPackage.getState())) {
                if (biddingPackage.getCloseTime() == null)
                    throw new BusinessException(BusinessCode.close_time_bidding_unavailable);

                if (biddingPackage.getCloseTime().isBefore(Instant.now()))
                    throw new BusinessException(BusinessCode.close_time_bidding_over);
            } else if (BiddingPackageEnum.getStateReminderReOfferInPart().contains(biddingPackage.getState())) {
                if (biddingPackage.getReOfferExpirationTime() == null)
                    throw new BusinessException(BusinessCode.reoffer_time_bidding_unavailable);

                if (biddingPackage.getReOfferExpirationTime().isBefore(Instant.now()))
                    throw new BusinessException(BusinessCode.reoffer_time_bidding_over);
            } else {
                // exception to unavailable state
                throw new BusinessException(BusinessCode.state_of_bidding_package_not_available);
            }
        }
        // validate by biddingPackage
        BiddingPackageVendor biddingPackageVendor = biddingPackageVendorService.submitBiddingPackageDocument(
                companyId, cmd.getBiddingPackageCode(), cmd.getPartNumbers(), uid);

        List<DocumentDto> documents = documentService.submitBiddingPackageDocument(companyId, new HashSet<String>(cmd.getDocuments()), biddingPackageVendor.getCode(), cmd.getState());

        return MapperUtils.map(documents, DocumentPortalDto.class);
    }

    @Transactional
    public List<DocumentPortalDto> cancelBiddingPackageDocument(Long cid, String uid, SubmitBiddingPackageDocumentCommand cmd) {
        switchTenant(tenantVendor);
        Long companyId = getCacheCompanyByCompanyId(cid);
        // validate by biddingPackage
        BiddingPackageVendor biddingPackageVendor = biddingPackageVendorService.cancelBiddingPackageDocument(
                companyId, cmd.getBiddingPackageCode(), cmd.getPartNumbers(), uid);

        List<DocumentDto> documents = documentService.cancelBiddingPackageDocument(companyId, new HashSet<String>(cmd.getDocuments()), biddingPackageVendor.getCode(), cmd.getState(), cmd.getReason());

        return MapperUtils.map(documents, DocumentPortalDto.class);
    }

    public List<DocumentPortalDto> getDocumentSubmits(Long cid, String uid, String refType, String refId,
                                                      String vendorCode,
                                                      String createBy, List<String> docTypes) {
        /*switchTenant(tenantVendor);
        Long companyId = getCacheCompanyByCompanyId(cid);*/

        return MapperUtils.map(documentService.getForPortalByDocType(cid, refType, refId, vendorCode , createBy, docTypes), DocumentPortalDto.class);
    }

    public Page<TenderNoticeListDto> filterTenderNoticePortal(Long cid, String uid, FilterTenderNoticeDto filter, String letter, Pageable pageable) {
        switchTenant(tenantVendor);
        Long companyId = cid;
        if (cid == 0)
                companyId = getCacheCompanyByCompanyId(cid);

        List<TenderNoticeListDto> mapTenderNotice = tenderNoticePortalRepo.filter(companyId, letter, pageable)
                .filter(t -> {
                    boolean startValid = filter.getStart() == null ||
                            (t.getDocumentReleaseDate() != null && t.getDocumentReleaseDate().isAfter(filter.getStart()));
                    boolean endValid = filter.getEnd() == null ||
                            (t.getBidClosingTime() != null && t.getBidClosingTime().isBefore(filter.getEnd()));
                    return startValid && endValid;
                })
                .map(tenderNoticePortal -> TenderNoticeListDto.builder()
                        .id(tenderNoticePortal.getId())
                        .biddingName(tenderNoticePortal.getBiddingName())
                        .biddingCode(tenderNoticePortal.getBiddingCode())
                        .noticeTitle(tenderNoticePortal.getNoticeTitle())
                        .releaseBiddingDocumentDate(tenderNoticePortal.getDocumentReleaseDate())
                        .closeNewBiddingDate(tenderNoticePortal.getBidClosingTime())
                        .closeBiddingDate(tenderNoticePortal.getBidClosingTime())
                        .openBiddingDate(tenderNoticePortal.getBidOpeningTime())
                        .build())
                .toList();

        Page<TenderNoticeListDto> servicePage = tenderNoticeService.filterTenderNoticePortal(cid, uid, filter, letter, pageable);
        List<TenderNoticeListDto> serviceResults = servicePage.getContent();

        List<TenderNoticeListDto> combinedResults = new ArrayList<>();
        combinedResults.addAll(serviceResults);
        combinedResults.addAll(mapTenderNotice);

        combinedResults.sort((a, b) -> {
            Instant dateA = a.getReleaseBiddingDocumentDate();
            Instant dateB = b.getReleaseBiddingDocumentDate();

            if (dateA == null && dateB == null) return 0;
            if (dateA == null) return 1; // null cuối
            if (dateB == null) return -1; // null cuối

            return dateB.compareTo(dateA);
        });

        int totalElements = combinedResults.size();
        int pageSize = pageable.getPageSize();
        int pageNumber = pageable.getPageNumber();
        int startIndex = pageNumber * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalElements);

        List<TenderNoticeListDto> pageContent = new ArrayList<>();
        if (startIndex < totalElements) {
            pageContent = combinedResults.subList(startIndex, endIndex);
        }

        return new PageImpl<>(pageContent, pageable, totalElements);
    }
    public DocumentPortalDto trackingDownload(Long cid, String uid, String id, Object payload) {
        switchTenant(tenantVendor);
        Long companyId = getCacheCompanyByCompanyId(cid);
        String source = FromSourceEnum.PORTAL.getValue();

        return MapperUtils.map(documentService.trackingDownload(companyId, uid, id, payload, source), DocumentPortalDto.class);
    }

    public DocumentPortalDto updateOrCreate(Long cid, String uid, byte[] payload, String createBy) {
        /*switchTenant(tenantVendor);
        Long companyId = getCacheCompanyByCompanyId(cid);*/
//        String source = FromSourceEnum.PORTAL.getValue();
//        String createById = !uid.isEmpty() ? uid : createBy;
        return MapperUtils.map(documentService.updateOrCreate(payload, createBy, cid), DocumentPortalDto.class);
    }

    public List<DocumentPortalPublicDto> userGuide(Long cid, String uid) {
        switchTenant(tenantVendor);
        Long companyId = getCacheCompanyByCompanyId(cid);
        return documentService.getUserGuideForPortal(companyId, uid);
    }

    public Boolean checkUploadReferral(Long cid, String uid, Boolean check, String biddingCode, String vendorCode) {
        if (check) {
            switchTenant(tenantVendor);
            Long companyId = getCacheCompanyByCompanyId(cid);
            biddingPackageVendorService.uploadReferral(companyId, uid, biddingCode, vendorCode);
        }
        return true;
    }

    public Boolean checkExist(Long cid, String userId, String refType, String refId, DocumentCheckExistCommand cmd, String createBy) throws Exception {
        switchTenant(tenantVendor);
        Long companyId = getCacheCompanyByCompanyId(cid);
        return documentService.checkExist(companyId, userId, refType, refId, cmd, createBy);
    }

    public BiddingPackageDto trackingViewIncrement(Long cid, String userId, String code, String contenId, String source) {
        switchTenant(tenantVendor);
        Long companyId = getCacheCompanyByCompanyId(cid);
        return biddingPackageService.trackingViewIncrement(companyId, userId, code, contenId, source);
    }

    public void switchTenant(String tenant) {
        for (Object t : tm.getTenantList()) {
            if (t.toString().equals(tenantVendor)) {
                tm.getCurrentTenant().set(tenantVendor);
                break;
            }
        }
    }
}
