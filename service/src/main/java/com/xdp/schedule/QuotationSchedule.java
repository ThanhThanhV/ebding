package com.xdp.schedule;

import com.xdp.model.Quotation;
import com.xdp.model.QuotationItem;
import com.xdp.repository.QuotationItemRepository;
import com.xdp.repository.QuotationRepository;
import com.xdp.utils.enums.QuotationEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.time.Instant;
import java.util.List;

@EnableScheduling
@RequiredArgsConstructor
@Component
public class QuotationSchedule {
    private final QuotationRepository quotationRepository;
    private final QuotationItemRepository quotationItemRepository;

    @Scheduled(cron = "0 */1 * * * ?")
    public void checkDateValidQuotationAndUpdateState() {
        Instant now = Instant.now();

        List<Quotation> quotationCheckList = quotationRepository.findAllByStateInAndDateValidQuotationBefore(
                List.of(QuotationEnum.ACTIVE.getValue(), QuotationEnum.DRAFT.getValue()), now);
        if(!quotationCheckList.isEmpty()){
            List<String> quotationCodeCheck = new ArrayList<>();
            for(Quotation quotation: quotationCheckList){
                quotation.setState(QuotationEnum.INACTIVE.getValue());
                quotationCodeCheck.add(quotation.getQuotationCode());
            }
            List<QuotationItem> quotationItemCheckList = quotationItemRepository.findAllByQuotationCodeInAndStateIn(
                    quotationCodeCheck, List.of(QuotationEnum.ACTIVE.getValue(), QuotationEnum.DRAFT.getValue()));

            if(!quotationItemCheckList.isEmpty()){
                for(QuotationItem quotationItem: quotationItemCheckList){
                    quotationItem.setState(QuotationEnum.INACTIVE.getValue());
                }
            }
            quotationRepository.saveAll(quotationCheckList);
            quotationItemRepository.saveAll(quotationItemCheckList);
        }
    }

}
