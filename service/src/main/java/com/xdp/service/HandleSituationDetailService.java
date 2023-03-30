package com.xdp.service;

import com.xdp.command.HsDetailCreateUpdateCommand;
import com.xdp.dto.HandleSituationDetailDto;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.HandleSituationDetail;
import com.xdp.repository.HandleSituationDetailRepository;
import com.xdp.utils.constant.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@Log4j2
@RequiredArgsConstructor
public class HandleSituationDetailService implements Serializable {
    private final HandleSituationDetailRepository handleSituationDetailRepository;

    @Transactional
    public void createOrUpdate(Long companyId, String actorId, String handleSituationLetterId,
                               List<HsDetailCreateUpdateCommand> command){
        Date now = Date.from(Instant.now());
        List<HandleSituationDetail> handleSituationDetails = new ArrayList<>();
        for(HsDetailCreateUpdateCommand item : command){
            HandleSituationDetail handleSituationDetail = HandleSituationDetail.builder()
                    .companyId(companyId)
                    .handleSituationLetterId(handleSituationLetterId)
                    .categoryCode(item.getCategoryCode())
                    .partCode(item.getPartCode())
                    .evaluationResult(item.getEvaluationResult())
                    .handleSituationMethod(item.getHandleSituationMethod())
                    .report(item.getReport())
                    .propose(item.getPropose())
                    .negotiationTime(item.getNegotiationTime())
                    .negotiationContent(item.getNegotiationContent())
                    .remark(item.getRemark())
                    .reOfferExpirationTime(item.getReOfferExpirationTime())
                    .reOfferPlan(item.getReOfferPlan())
                    .createDate(now)
                    .createBy(actorId)
                    .build();
            handleSituationDetails.add(handleSituationDetail);
        }
        handleSituationDetailRepository.saveAll(handleSituationDetails);
    }

    @Transactional(readOnly = true)
    public List<HandleSituationDetailDto> findByHsLetter(Long companyId, String handleSituationLetterId){
        List<HandleSituationDetail> handleSituationDetails =
                handleSituationDetailRepository.findByCompanyIdAndHandleSituationLetterIdAndStatus
                        (companyId, handleSituationLetterId, Constants.ENTITY_ACTIVE);
        if(handleSituationDetails.isEmpty()){
            return new ArrayList<>();
        }
        List<HandleSituationDetailDto> dtos = MapperUtils.map(handleSituationDetails, HandleSituationDetailDto.class);
        return dtos;
    }
}
