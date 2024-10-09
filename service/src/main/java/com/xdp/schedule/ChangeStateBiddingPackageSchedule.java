package com.xdp.schedule;

import com.xdp.lib.utils.Constants;
import com.xdp.model.BiddingPackage;
import com.xdp.model.RequestForQuotation;
import com.xdp.model.TenderNotice;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.RequestForQuotationRepository;
import com.xdp.repository.TenderNoticeRepository;
import com.xdp.utils.enums.BiddingPackageEnum;
import com.xdp.utils.enums.RequestForQuotationEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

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
    @Scheduled(cron = "0 */5 * * * ?")
//    @Scheduled(fixedRate = 5000)
// check thoi gian goi thau neu qua thoi gian thi doi trang thai
    public void checkAndUpdateState() {
        Date now = new Date();

        // Fetch all BiddingPackages that need to be updated
        List<BiddingPackage> packagesToUpdate = biddingPackageRepository.findAllByStateNotAndNewCloseTimeBefore(
                BiddingPackageEnum.EXTEND.getValue(), now);

        if (packagesToUpdate.isEmpty()) {
            return; // No packages to update
        }

        // Update state of BiddingPackages
        packagesToUpdate.forEach(item -> item.setState(BiddingPackageEnum.EXTEND.getValue()));
        biddingPackageRepository.saveAll(packagesToUpdate);

        // Collect codes of updated BiddingPackages
        List<String> biddingCodes = packagesToUpdate.stream()
                .map(BiddingPackage::getCode)
                .collect(Collectors.toList());

        // Fetch all TenderNotices that need to be updated
        List<TenderNotice> noticesToUpdate = tenderNoticeRepository.findAllByBiddingCodeIn(biddingCodes);

        // Update status of TenderNotices
        noticesToUpdate.forEach(notice -> notice.setStatusBidding(BiddingPackageEnum.EXTEND.getValue()));
        tenderNoticeRepository.saveAll(noticesToUpdate);
    }

}
