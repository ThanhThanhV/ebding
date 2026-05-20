package com.xdp.schedule;

import com.xdp.model.RequestForQuotation;
import com.xdp.repository.RequestForQuotationRepository;
import com.xdp.utils.enums.RequestForQuotationEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.ZonedDateTime;
import java.time.Instant;
import java.util.List;

@EnableScheduling
@RequiredArgsConstructor
@Component
public class RfqSchedule {
    private final RequestForQuotationRepository requestForQuotationRepository;
    @Scheduled(cron = "0 0 * * * ?")
//    @Scheduled(fixedRate = 5000)
    public void checkAndUpdateState() {
        Instant now = Instant.now();
        List<RequestForQuotation> list = requestForQuotationRepository
                .findAllByStateAndQuotationDeadlineBefore(RequestForQuotationEnum.SENT_RFQ.getValue(), now);
        list.forEach(item -> {
            if (item.getQuotationDeadline()!=null && item.getQuotationDeadline().isBefore(now)) {
                item.setState(RequestForQuotationEnum.SENT_QUOTE_LATE.getValue());
                requestForQuotationRepository.save(item);
            }
        });
    }
}
