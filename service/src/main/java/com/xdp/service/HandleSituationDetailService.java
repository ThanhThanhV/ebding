package com.xdp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.command.HsDetailCreateUpdateCommand;
import com.xdp.dto.HandleSituationDetailDto;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.HandleSituationDetail;
import com.xdp.model.HandleSituationVendor;
import com.xdp.repository.HandleSituationDetailRepository;
import com.xdp.utils.constant.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
@Log4j2
@RequiredArgsConstructor
public class HandleSituationDetailService implements Serializable {
    private final HandleSituationDetailRepository handleSituationDetailRepository;
    private final HandleSituationVendorService handleSituationVendorService;
    private final ObjectMapper objectMapper;

    @Transactional
    public void createOrUpdate(Long companyId, String actorId, String handleSituationLetterId,
                               List<HsDetailCreateUpdateCommand> command) throws JsonProcessingException {
//        remove all
       removeAll(companyId, handleSituationLetterId);

       create(companyId, actorId, handleSituationLetterId, command);
//        save vendor
        handleSituationVendorService.createdOrUpdate(companyId, actorId, handleSituationLetterId, command);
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
        Map<String, List<HandleSituationVendor>> vendors = handleSituationVendorService.findByHsLetter
                (companyId, handleSituationLetterId);
        for (HandleSituationDetailDto detailDto : dtos){
            for(Map.Entry<String, List<HandleSituationVendor>> entry : vendors.entrySet()){
                if("PROPOSE".equals(detailDto.getCategoryCode())
                        && CompareUtil.compare(entry.getKey(), detailDto.getPartCode())){
                    detailDto.setVendors(entry.getValue());
                }
            }
        }
        return dtos;
    }

    private void create(Long companyId, String actorId, String handleSituationLetterId,
                        List<HsDetailCreateUpdateCommand> command) throws JsonProcessingException {
        Date now = Date.from(Instant.now());
        List<HandleSituationDetail> handleSituationDetails = new ArrayList<>();
        for(HsDetailCreateUpdateCommand item : command){
            String negotiationContent = null;
            String reOfferPlan = null;
            if(item.getNegotiationContent() != null && item.getNegotiationContent().size() > 0){
                negotiationContent  = StringUtils.join(item.getNegotiationContent(), ",");
            }
            if(item.getReOfferPlan() != null && item.getReOfferPlan().size() > 0){
                reOfferPlan = objectMapper.writeValueAsString(item.getReOfferPlan());
            }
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
                    .negotiationContent(negotiationContent)
                    .remark(item.getRemark())
                    .reOfferExpirationTime(item.getReOfferExpirationTime())
                    .reOfferPlan(reOfferPlan)
                    .createDate(now)
                    .createBy(actorId)
                    .build();
            handleSituationDetails.add(handleSituationDetail);
        }
        handleSituationDetailRepository.saveAll(handleSituationDetails);
    }

    private void removeAll(Long companyId, String handleSituationLetterId){
        List<HandleSituationDetail> handleSituationDetails =
                handleSituationDetailRepository.findByCompanyIdAndHandleSituationLetterIdAndStatus
                        (companyId, handleSituationLetterId, Constants.ENTITY_ACTIVE);
        if(handleSituationDetails.size() > 0){
            handleSituationDetailRepository.deleteAll(handleSituationDetails);
        }
    }
}
