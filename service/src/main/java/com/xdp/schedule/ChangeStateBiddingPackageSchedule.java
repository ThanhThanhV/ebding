package com.xdp.schedule;

import com.xdp.ebiddinglib.utils.enums.BiddingTypeEnum;
import com.xdp.lib.utils.Constants;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.service.BpcMdService;
import com.xdp.utils.enums.BidPackageStateEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.xdp.ebiddinglib.utils.enums.ContractTypeEnum.fromValueOrNull;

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

    // job chạy chào hàng cạnh tranh rút gọn
    @Scheduled(cron = "0 */1 * * * ?")
    public void checkAndUpdateState() {
//        biddingDocumentRepository.findAll().forEach(document -> {
//            BiddingPackage biddingPackage = biddingPackageRepository.findByCode(document.getBiddingCode()).orElse(null);
//            createTenderNoticePortal(biddingPackage,document);
//        });

        Date now = new Date();
        // Fetch all BiddingPackages that need to be updated
        Map<String, BiddingPackage> packageMap = biddingPackageRepository.findAllByBiddingTypeInAndStateIn(
                        Set.of(BiddingTypeEnum.DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER.name()
                                , BiddingTypeEnum.APPOINTING_DOMESTIC_CONTRACTOR.name(),
                                BiddingTypeEnum.COMPETITIVE_OFFER.name(),
                                BiddingTypeEnum.DOMESTIC_OPEN_BIDDING.name()),
                        Set.of(BidPackageStateEnum.RFP_DOCUMENT.getCode(),
                                BidPackageStateEnum.BIDDING.getCode(),
                                BidPackageStateEnum.RFP_DOCUMENT_APPRAISAL.getCode()))
                .stream().collect(Collectors.toMap(BiddingPackage::getCode, biddingPackage -> biddingPackage));
        List<String> biddingCodes = new ArrayList<>(packageMap.keySet());
        if (biddingCodes.isEmpty()) return;

        List<BiddingPackage> updateBiddingPackage = new ArrayList<>();
        biddingDocumentRepository.findByListBiddingCodeAndState(biddingCodes, Constants.STATE_ACTIVE, "APPROVED")
                .forEach(document -> {
                    BiddingPackage biddingPackage = packageMap.get(document.getBiddingCode());
                    if (biddingPackage == null) return;

                    switch (biddingPackage.getBiddingType()) {
                        case "APPOINTING_DOMESTIC_CONTRACTOR":
                        case "COMPETITIVE_OFFER":
                        case "DOMESTIC_OPEN_BIDDING":
                            if (biddingPackage.getState().equals(BidPackageStateEnum.RFP_DOCUMENT_APPRAISAL.getCode()) && now.after(document.getDocumentReleaseDate())) {
                                AppraisalBiddingDocument appraisalBiddingDocument = appraisalBiddingDocumentRepository.findByBiddingCodeAndBiddingDocumentIdAndPpStateIn(document.getBiddingCode(), document.getId(), Set.of(com.xdp.utils.constant.Constants.APPROVED)).orElse(null);
                                if (appraisalBiddingDocument != null) {
                                    biddingPackage.setState(BidPackageStateEnum.BIDDING.getCode());
                                    updateBiddingPackage.add(biddingPackage);
                                    try {
                                        switch (biddingPackage.getBiddingType()) {
                                            case "COMPETITIVE_OFFER":
                                            case "DOMESTIC_OPEN_BIDDING":
                                                createTenderNoticePortal(biddingPackage, document); // tạo thông báo mời thầu trên portal
                                                break;
                                        }
                                    } catch (Exception e) {
                                    }
                                }
                            }
                            if (biddingPackage.getState().equals(BidPackageStateEnum.BIDDING.getCode()) && now.after(document.getBidClosingTime())) {
                                biddingPackage.setState(BidPackageStateEnum.BID_CLOSE.getCode());
                                updateBiddingPackage.add(biddingPackage);
                            }

                            break;
                        case "DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER":
                            if (biddingPackage.getState().equals(BidPackageStateEnum.RFP_DOCUMENT.getCode()) && now.after(document.getDocumentReleaseDate())) {
                                biddingPackage.setState(BidPackageStateEnum.BIDDING.getCode());
                                updateBiddingPackage.add(biddingPackage);
                            }
                            if (biddingPackage.getState().equals(BidPackageStateEnum.BIDDING.getCode()) && now.after(document.getBidClosingTime())) {
                                biddingPackage.setState(BidPackageStateEnum.BID_CLOSE.getCode());
                                updateBiddingPackage.add(biddingPackage);
                            }
                            break;
                        default:
                            break;
                    }
                });
        biddingPackageRepository.saveAll(updateBiddingPackage);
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

    public static String formatDateToVietnamese(Date date) {
        if (date == null) {
            return "";
        }
        LocalDateTime localDateTime = date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH'h'mm 'ngày' dd/MM/yyyy");
        return localDateTime.format(formatter);
    }

    void createTenderNoticePortal(BiddingPackage biddingPackage, BiddingDocument biddingDocument) {
        if (biddingPackage == null || biddingDocument == null) return;

        if (tenderNoticePortalRepo.existsByCompanyIdAndBiddingCode(biddingPackage.getCompanyId(), biddingDocument.getBiddingCode())) {
            return;
        }

        VendorSelectionPlan vendorSelectionPlan = vendorSelectionPlanRepository.findByCompanyIdAndBiddingPackageCode(biddingPackage.getCompanyId(), biddingPackage.getCode()).stream().findFirst().orElse(null);
        Map<String, Object> biddingValues = new HashMap<>();
        Map<String, String> fundResources = bpcMdService.getFundResourcesMapFromList(biddingPackage.getCompanyId());
//        valueTypeContract = String.valueOf(ContractTypeEnum.valueOf(tenderNotice.getTypeContract()).getValue());
        // Basic bidding information
        biddingValues.put("biddingName", biddingPackage.getName());
        biddingValues.put("typeBidding", biddingPackage.getBiddingPackageType());
        biddingValues.put("timeContract", vendorSelectionPlan.getDurationOfContract());
        biddingValues.put("typeContract", fromValueOrNull(vendorSelectionPlan.getContractType()));
        biddingValues.put("decisionApproved", "Số 123/QĐ-TCKT");
        biddingValues.put("releaseDate", "ngày 15/12/2024");
        biddingValues.put("startSelectVendorDate", "08h00 ngày 20/12/2024");

        // Project information
        biddingValues.put("name", biddingPackage.getName());
        biddingValues.put("otherSourceFund", biddingPackage.getFundResource() != null ? fundResources.get(biddingPackage.getFundResource()) : "");

        // Vendor selection methods
        biddingValues.put("selectVendorType", biddingPackage.getBiddingType());
        biddingValues.put("selectVendorMethod", biddingPackage.getBiddingMethod());

        // Document release information
        biddingValues.put("releaseBiddingDocumentDate", formatDateToVietnamese(biddingDocument.getDocumentReleaseDate()));
        biddingValues.put("closeBiddingDate", formatDateToVietnamese(biddingDocument.getBidClosingTime()));
        biddingValues.put("releaseBiddingDocumentLocation", "Phòng Kế hoạch - Tài chính");

        // Contact information
        biddingValues.put("contact", "Ông Nguyễn Văn A");
        biddingValues.put("email", "kehoach@company.com");
        biddingValues.put("deskPhone", "0254.3838.446");
        biddingValues.put("fax", "101");
        biddingValues.put("phone", "0912.345.678");

        // Document fee information
        biddingValues.put("biddingDocumentFee", "1.000.000");
        biddingValues.put("biddingDocumentFeeUnit", "VNĐ");
        biddingValues.put("numberToText", "Một triệu đồng chẵn");

        // Bid guarantee information
        biddingValues.put("bidCoverValue", "50.000.000 VNĐ");
        biddingValues.put("timeCoverValue", "90 ngày");
        // Bidding schedule
        biddingValues.put("openBiddingDate", "14h30 ngày 30/12/2024");
        biddingValues.put("postDate", "ngày 15 tháng 12 năm 2024");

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
