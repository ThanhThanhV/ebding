package com.xdp.schedule;

import com.xdp.model.BiddingPackage;
import com.xdp.model.RequestForQuotation;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.RequestForQuotationRepository;
import com.xdp.utils.enums.BiddingPackageEnum;
import com.xdp.utils.enums.RequestForQuotationEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
@EnableScheduling
@RequiredArgsConstructor
@Component
public class ChangeStateBiddingPackageSchedule {
    private final BiddingPackageRepository biddingPackageRepository;
    @Scheduled(cron = "0 */5 * * * ?")
//    @Scheduled(fixedRate = 5000)
    //check thoi gian goi thau neu qua thoi gian thi doi trang thai
    public void checkAndUpdateState() {
        Date now = new Date();
        List<BiddingPackage> list = biddingPackageRepository.findAllByStateNotAndNewCloseTimeBefore(BiddingPackageEnum.EXTEND.getValue(), now);
        list.forEach(item -> {
            if (item.getNewCloseTime()!=null && item.getNewCloseTime().before(now)) {
                item.setState(BiddingPackageEnum.EXTEND.getValue());
                biddingPackageRepository.save(item);
            }
        });
    }
}
