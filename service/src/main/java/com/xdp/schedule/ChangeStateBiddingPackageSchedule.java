package com.xdp.schedule;

import com.xdp.ebiddinglib.utils.enums.BiddingTypeEnum;
import com.xdp.ebiddinglib.utils.enums.ContractTypeEnum;
import com.xdp.ebiddinglib.utils.enums.VendorSelectionMethodEnum;
import com.xdp.lib.utils.Constants;
import com.xdp.model.AppraisalBiddingDocument;
import com.xdp.model.BiddingDocument;
import com.xdp.model.BiddingPackage;
import com.xdp.model.TenderNoticePortal;
import com.xdp.repository.*;
import com.xdp.service.BpcMdService;
import com.xdp.utils.enums.BidPackageStateEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@EnableScheduling
@RequiredArgsConstructor
@Component
public class ChangeStateBiddingPackageSchedule {
    private final BiddingPackageRepository biddingPackageRepository;
    private final BiddingDocumentRepository biddingDocumentRepository;
    private final AppraisalBiddingDocumentRepository appraisalBiddingDocumentRepository;
    private final TenderNoticePortalRepo tenderNoticePortalRepo;
    private final VendorSelectionPlanRepository vendorSelectionPlanRepository;
    private final BpcMdService bpcMdService;
    @Autowired
    private MessageSource messageSource;

    // job chạy chào hàng cạnh tranh rút gọn
    @Scheduled(cron = "*/30 * * * * ?")
    public void checkAndUpdateState() {
//        biddingDocumentRepository.findAll().forEach(document -> {
//            if (document.getBiddingCode().equals("GT-2025-0189")) {
//                BiddingPackage biddingPackage = biddingPackageRepository.findByCode(document.getBiddingCode()).orElse(null);
//                createTenderNoticePortal(biddingPackage, document);
//            }
//        });

        Instant now = Instant.now();
        // Fetch all BiddingPackages that need to be updated
        Map<String, BiddingPackage> packageMap = biddingPackageRepository.findAllByBiddingTypeInAndStateIn(
                        Set.of(BiddingTypeEnum.DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER.name()
                                , BiddingTypeEnum.APPOINTING_DOMESTIC_CONTRACTOR.name(),
                                BiddingTypeEnum.COMPETITIVE_OFFER.name(),
                                BiddingTypeEnum.DOMESTIC_OPEN_BIDDING.name()),
                        Set.of(BidPackageStateEnum.RFP_DOCUMENT.getCode(),
                                BidPackageStateEnum.BIDDING.getCode(),
                                BidPackageStateEnum.RFP_DOCUMENT_APPRAISAL.getCode()))
                // Trùng mã (vd bản đã xoá mềm status=0) → ưu tiên bản đang hoạt động, không để toMap ném Duplicate key
                .stream().collect(Collectors.toMap(BiddingPackage::getCode, biddingPackage -> biddingPackage,
                        (a, b) -> Objects.equals(a.getStatus(), Constants.ENTITY_ACTIVE) ? a : b));
        List<String> biddingCodes = new ArrayList<>(packageMap.keySet());
        if (biddingCodes.isEmpty()) return;

        // Theo mã gói: 1 gói có thể đổi 2 bước trong 1 lượt (Thẩm định HSMT → Đấu thầu → Đóng thầu).
        // Trước đây add 2 lần vào List rồi saveAll → lần save thứ 2 lệch @Version → rollback cả lượt, không gói nào được cập nhật.
        Map<String, BiddingPackage> updateBiddingPackage = new LinkedHashMap<>();
        biddingDocumentRepository.findByListBiddingCodeAndState(biddingCodes, Constants.STATE_ACTIVE, "APPROVED")
                .forEach(document -> {
                  try {
                    BiddingPackage biddingPackage = packageMap.get(document.getBiddingCode());
                    if (biddingPackage == null) return;

                    Calendar cal = Calendar.getInstance();
                    Instant documentReleaseDate = document.getDocumentReleaseDate();
                    if (documentReleaseDate == null) return;
//                    cal.setTime(documentReleaseDate);
//                    cal.add(Calendar.MINUTE, -1);
//                    Date oneMinuteEarlier = cal.getTime();

                    Instant bidClosingTime = document.getBidClosingTime();
                    if (bidClosingTime == null) return;
//                    cal.setTime(bidClosingTime);
//                    cal.add(Calendar.MINUTE, -1);
//                    Date onePlusEarlier = cal.getTime();

                    switch (biddingPackage.getBiddingType()) {
                        case "APPOINTING_DOMESTIC_CONTRACTOR":
                        case "COMPETITIVE_OFFER":
                        case "DOMESTIC_OPEN_BIDDING":
                            if (biddingPackage.getState().equals(BidPackageStateEnum.RFP_DOCUMENT_APPRAISAL.getCode()) && now.isAfter(documentReleaseDate)) {
                                AppraisalBiddingDocument appraisalBiddingDocument = appraisalBiddingDocumentRepository.findByBiddingCodeAndBiddingDocumentIdAndPpStateIn(document.getBiddingCode(), document.getId(), Set.of(com.xdp.utils.constant.Constants.APPROVED)).orElse(null);
                                if (appraisalBiddingDocument != null) {
                                    biddingPackage.setState(BidPackageStateEnum.BIDDING.getCode());
                                    updateBiddingPackage.put(biddingPackage.getCode(), biddingPackage);
                                    try {
                                        switch (biddingPackage.getBiddingType()) {
                                            case "COMPETITIVE_OFFER":
                                            case "DOMESTIC_OPEN_BIDDING":
                                                createTenderNoticePortal(biddingPackage, document); // tạo thông báo mời thầu trên portal
                                                break;
                                        }
                                    } catch (Exception e) {
                                        log.warn("createTenderNoticePortal {} lỗi: {}", biddingPackage.getCode(), e.getMessage());
                                    }
                                }
                            }
                            if (biddingPackage.getState().equals(BidPackageStateEnum.BIDDING.getCode()) && now.isAfter(bidClosingTime)) {
                                biddingPackage.setState(BidPackageStateEnum.BID_CLOSE.getCode());
                                updateBiddingPackage.put(biddingPackage.getCode(), biddingPackage);
                            }

                            break;
                        case "DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER":
                            if (biddingPackage.getState().equals(BidPackageStateEnum.RFP_DOCUMENT.getCode()) && now.isAfter(documentReleaseDate)) {
                                biddingPackage.setState(BidPackageStateEnum.BIDDING.getCode());
                                updateBiddingPackage.put(biddingPackage.getCode(), biddingPackage);
                            }
                            if (biddingPackage.getState().equals(BidPackageStateEnum.BIDDING.getCode()) && now.isAfter(bidClosingTime)) {
                                biddingPackage.setState(BidPackageStateEnum.BID_CLOSE.getCode());
                                updateBiddingPackage.put(biddingPackage.getCode(), biddingPackage);
                            }
                            break;
                        default:
                            break;
                    }
                  } catch (Exception e) {
                    // 1 HSMT/gói lỗi (vd trùng bản thẩm định) không được chặn các gói khác
                    log.error("ChangeStateBiddingPackageSchedule: lỗi xử lý gói {}: {}", document.getBiddingCode(), e.getMessage(), e);
                  }
                });

        // Lưu từng gói: 1 gói lỗi không rollback các gói còn lại
        updateBiddingPackage.values().forEach(bp -> {
            try {
                biddingPackageRepository.save(bp);
                log.info("ChangeStateBiddingPackageSchedule: {} -> {}", bp.getCode(), bp.getState());
            } catch (Exception e) {
                log.error("ChangeStateBiddingPackageSchedule: lưu gói {} ({}) lỗi: {}", bp.getCode(), bp.getState(), e.getMessage(), e);
            }
        });
    }

    // Method 1: Using String.replace() with a Map
    public String fillTemplate(String template, Map<String, Object> values) {
        if (template == null || values == null) {
            return template;
        }

        String result = template;
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            if (key != null) {
                String placeholder = "${" + key + "}";
                String replacement = (value != null) ? String.valueOf(value) : "";
                result = result.replace(placeholder, replacement);
            }
        }
        return result;
    }

    public static String formatDateToVietnamese(Instant date) {
        if (date == null) {
            return "";
        }
        LocalDateTime localDateTime = date
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm '|' dd/MM/yyyy");
        return localDateTime.format(formatter);
    }

    void createTenderNoticePortal(BiddingPackage biddingPackage, BiddingDocument biddingDocument) {
        if (biddingPackage == null || biddingDocument == null) return;

        if (tenderNoticePortalRepo.existsByCompanyIdAndBiddingCode(biddingPackage.getCompanyId(), biddingDocument.getBiddingCode())) {
            return;
        }

//        VendorSelectionPlan vendorSelectionPlan = vendorSelectionPlanRepository.findByCompanyIdAndBiddingPackageCode(biddingPackage.getCompanyId(), biddingPackage.getCode()).stream().findFirst().orElse(null);
        Map<String, Object> biddingValues = new HashMap<>();
        Map<String, String> fundResources = bpcMdService.getFundResourcesMapFromList(biddingPackage.getCompanyId());
//        valueTypeContract = String.valueOf(ContractTypeEnum.valueOf(tenderNotice.getTypeContract()).getValue());
        // Basic bidding information
        biddingValues.put("biddingName", biddingPackage.getName());
        biddingValues.put("name", biddingPackage.getName());


        biddingValues.put("timeContract", biddingDocument.getContractValidity() + " " + biddingDocument.getContractValidityUnit()); //Thời gian thực hiện hợp đồng:
        biddingValues.put("typeContract", ContractTypeEnum.getDisplayValcueByCode(biddingDocument.getContractType(), messageSource));
        biddingValues.put("startSelectVendorDate", formatDateToVietnamese(biddingDocument.getDocumentReleaseDate()));
        // Project information
        biddingValues.put("otherSourceFund", biddingPackage.getFundResource() != null ? fundResources.get(biddingPackage.getFundResource()) : "");
        biddingValues.put("biddingType", BiddingTypeEnum.getDisplayValcueByCode(biddingPackage.getBiddingType()));
        String biddingMethod = biddingPackage.getBiddingMethod() != null ? biddingPackage.getBiddingMethod() : biddingPackage.getVendorSelectionMethod();
        biddingValues.put("selectVendorMethod", VendorSelectionMethodEnum.getDisplayValcueByCode(biddingMethod, messageSource));

        // Document release information
        biddingValues.put("releaseBiddingDocumentDate", formatDateToVietnamese(biddingDocument.getDocumentReleaseDate()));
        biddingValues.put("closeBiddingDate", formatDateToVietnamese(biddingDocument.getBidClosingTime()));
        biddingValues.put("openBiddingDate", formatDateToVietnamese(biddingDocument.getBidClosingTime()));

        // Bidding schedule
        biddingValues.put("postDate", formatDateToVietnamese(biddingDocument.getDocumentReleaseDate()));

        String filledContent = biddingDocument.getNoticeContent() != null ? fillTemplate(biddingDocument.getNoticeContent(), biddingValues) : null;
        TenderNoticePortal tenderNoticePortal = TenderNoticePortal.builder()
                .companyId(biddingDocument.getCompanyId())
                .createBy("system")
                .type("TenderNoticePortal") // chưa dùng
                .biddingCode(biddingDocument.getBiddingCode())
                .biddingName(biddingPackage.getName())
                .biddingType(biddingPackage.getBiddingType())
                .noticeName(biddingDocument.getNoticeTitle())
                .noticeTitle(biddingDocument.getNoticeTitle())
                .noticeContent(biddingDocument.getNoticeContent())
                .noticeTemplate(biddingDocument.getNoticeTemplate())
                .description(biddingDocument.getNoticeTitle())
                .documentReleaseDate(biddingDocument.getDocumentReleaseDate())
                .bidOpeningTime(biddingDocument.getBidOpeningTime())
                .bidClosingTime(biddingDocument.getBidClosingTime())
                .noticeFillContent(filledContent)
                .build();
        tenderNoticePortalRepo.save(tenderNoticePortal);
    }
}
