package com.xdp.schedule;

import com.xdp.model.RequestForQuotation;
import com.xdp.repository.RequestForQuotationRepository;
import com.xdp.utils.enums.RequestForQuotationEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.ZonedDateTime;
import java.util.Date;
import java.util.List;

@EnableScheduling
@RequiredArgsConstructor
@Component
public class RfqSchedule {
    private final RequestForQuotationRepository requestForQuotationRepository;
//    @Scheduled(cron = "0 0 * * * ?")
    @Scheduled(fixedRate = 5000)
    public void checkAndUpdateState() {
        List<RequestForQuotation> list = requestForQuotationRepository
                .findAllByState(RequestForQuotationEnum.SENT_RFQ.getValue());
        Date now = new Date();
        list.forEach(item -> {
            if (item.getQuotationDeadline()!=null && item.getQuotationDeadline().before(now)) {
                item.setState(RequestForQuotationEnum.SENT_QUOTE_LATE.getValue());
//                item.setState(RequestForQuotationEnum.EXPIRED.getValue());
                requestForQuotationRepository.save(item);
            }
        });
    }
}
