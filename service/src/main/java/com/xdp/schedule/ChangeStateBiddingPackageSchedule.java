package com.xdp.schedule;

import com.xdp.lib.utils.Constants;
import com.xdp.model.BiddingPackage;
import com.xdp.model.BidsOpenReport;
import com.xdp.model.TenderNotice;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.BiddingPackageVendorRepository;
import com.xdp.repository.BidsOpenReportRepository;
import com.xdp.repository.TenderNoticeRepository;
import com.xdp.utils.enums.BiddingPackageEnum;
import com.xdp.utils.enums.ProcurementPlanStateEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@EnableScheduling
@RequiredArgsConstructor
@Component
public class ChangeStateBiddingPackageSchedule {
    private final BiddingPackageRepository biddingPackageRepository;
    private final TenderNoticeRepository tenderNoticeRepository;
    private final BidsOpenReportRepository bidsOpenReportRepository;
    private final BiddingPackageVendorRepository biddingPackageVendorRepository;
    @Scheduled(cron = "0 */1 * * * ?")
//    @Scheduled(fixedRate = 5000)
// check thoi gian goi thau neu qua thoi gian thi doi trang thai
    public void checkAndUpdateState() {
        Date now = new Date();

        // Fetch all BiddingPackages that need to be updated
        List<BiddingPackage> packagesToUpdate = biddingPackageRepository.findAllByStateAndCloseTimeBeforeOrCloseTimeBefore(
                BiddingPackageEnum.INVITATION_BIDDING.getValue(), now, now);

        if (packagesToUpdate.isEmpty()) {
            return; // No packages to update
        }
        List<BiddingPackage> listUpdate = new ArrayList<>();
        for(BiddingPackage biddingPackage : packagesToUpdate){
            Optional<BidsOpenReport> bidsOpenReport = bidsOpenReportRepository.findByCompanyIdAndBiddingPackageCodeAndStatus(biddingPackage.getCompanyId(), biddingPackage.getCode(), Constants.ENTITY_ACTIVE);
            if(bidsOpenReport.isPresent()){
                BidsOpenReport entity = bidsOpenReport.get();
                if(entity.getBorState().equalsIgnoreCase(ProcurementPlanStateEnum.APPROVED.getValue()) && !biddingPackage.getState().equalsIgnoreCase("REVIEW_BIDS")){
                    biddingPackage.setState(BiddingPackageEnum.EXTEND.getValue());
                    listUpdate.add(biddingPackage);
                }
            }
        }
        biddingPackageRepository.saveAll(listUpdate);
        // Update state of BiddingPackages
//        packagesToUpdate.forEach(item -> item.setState(BiddingPackageEnum.EXTEND.getValue()));
//        biddingPackageRepository.saveAll(packagesToUpdate);

        // Collect codes of updated BiddingPackages
        List<String> biddingCodes = listUpdate.stream()
                .map(BiddingPackage::getCode)
                .collect(Collectors.toList());

        // Fetch all TenderNotices that need to be updated
        List<TenderNotice> noticesToUpdate = tenderNoticeRepository.findAllByBiddingCodeIn(biddingCodes);

        // Update status of TenderNotices
        noticesToUpdate.forEach(notice -> notice.setStatusBidding(BiddingPackageEnum.EXTEND.getValue()));
        tenderNoticeRepository.saveAll(noticesToUpdate);
    }

    @Scheduled(cron = "0 */1 * * * ?")
    //danh cho goi mua sam thong thuong
    //Neu het thoi gian ma co it nhat 1 nha thau da bao gia thì doi trang thai = moi dam phan
    public void checkStateForPurchaseRegular() {
        Date now = new Date();

        // Fetch all BiddingPackages that need to be updated and have an approved vendor
        List<BiddingPackage> packagesToUpdate = biddingPackageRepository.findByTypeAndStateAndCloseTimeBeforeWithApprovedVendor(
                com.xdp.utils.constant.Constants.PURCHASE_REGULAR,
                BiddingPackageEnum.INVITATION_BIDDING.getValue(),
                now,
                Constants.ENTITY_ACTIVE
        );

        // If no packages to update, return early
        if (packagesToUpdate.isEmpty()) {
            return;
        }

        // Update state of each package and collect them in a list for batch update
        packagesToUpdate.forEach(biddingPackage ->
                biddingPackage.setState(BiddingPackageEnum.INVITE_NEGOTIATE.getValue())
        );

        // Batch save all updates
        biddingPackageRepository.saveAll(packagesToUpdate);
    }


}
