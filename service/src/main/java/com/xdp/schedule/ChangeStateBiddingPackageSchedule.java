package com.xdp.schedule;

import com.xdp.ebiddinglib.utils.enums.BiddingTypeEnum;
import com.xdp.lib.utils.Constants;
import com.xdp.model.AppraisalBiddingDocument;
import com.xdp.model.BiddingPackage;
import com.xdp.repository.AppraisalBiddingDocumentRepository;
import com.xdp.repository.BiddingDocumentRepository;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.utils.enums.BidPackageStateEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@EnableScheduling
@RequiredArgsConstructor
@Component
public class ChangeStateBiddingPackageSchedule {
    private final BiddingPackageRepository biddingPackageRepository;
    private final TenderNoticeRepository tenderNoticeRepository;
    private final BidsOpenReportRepository bidsOpenReportRepository;
    private final BiddingDocumentRepository biddingDocumentRepository;
//    @Scheduled(cron = "0 */1 * * * ?")
//    @Scheduled(fixedRate = 5000)
// check thoi gian goi thau neu qua thoi gian thi doi trang thai
//    public void checkAndUpdateState() {
//        Date now = new Date();
//
//        // Fetch all BiddingPackages that need to be updated
//        List<BiddingPackage> packagesToUpdate = biddingPackageRepository.findAllByStateAndCloseTimeBeforeOrCloseTimeBefore(
//                BiddingPackageEnum.INVITATION_BIDDING.getValue(), now, now);
//
//        if (packagesToUpdate.isEmpty()) {
//            return; // No packages to update
//        }
//        List<BiddingPackage> listUpdate = new ArrayList<>();
//        for(BiddingPackage biddingPackage : packagesToUpdate){
//            Optional<BidsOpenReport> bidsOpenReport = bidsOpenReportRepository.findByCompanyIdAndBiddingPackageCodeAndStatus(biddingPackage.getCompanyId(), biddingPackage.getCode(), Constants.ENTITY_ACTIVE);
//            if(bidsOpenReport.isPresent()){
//                BidsOpenReport entity = bidsOpenReport.get();
//                if(entity.getBorState().equalsIgnoreCase(ProcurementPlanStateEnum.APPROVED.getValue()) && !biddingPackage.getState().equalsIgnoreCase("REVIEW_BIDS")){
//                    biddingPackage.setState(BiddingPackageEnum.EXTEND.getValue());
//                    listUpdate.add(biddingPackage);
//                }
//            }
//        }
//        biddingPackageRepository.saveAll(listUpdate);
//        // Update state of BiddingPackages

    ////        packagesToUpdate.forEach(item -> item.setState(BiddingPackageEnum.EXTEND.getValue()));
    ////        biddingPackageRepository.saveAll(packagesToUpdate);
//
//        // Collect codes of updated BiddingPackages
//        List<String> biddingCodes = listUpdate.stream()
//                .map(BiddingPackage::getCode)
//                .collect(Collectors.toList());
//
//        // Fetch all TenderNotices that need to be updated
//        List<TenderNotice> noticesToUpdate = tenderNoticeRepository.findAllByBiddingCodeIn(biddingCodes);
//
//        // Update status of TenderNotices
//        noticesToUpdate.forEach(notice -> notice.setStatusBidding(BiddingPackageEnum.EXTEND.getValue()));
//        tenderNoticeRepository.saveAll(noticesToUpdate);
//    }

    // job chạy chào hàng cạnh tranh rút gọn
    @Scheduled(cron = "0 */1 * * * ?")
    public void checkAndUpdateState() {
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

}
