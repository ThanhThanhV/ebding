package com.xdp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.xdp.command.HsDetailCreateUpdateCommand;
import com.xdp.dto.HandleSituationDetailDto;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.HandleSituationDetail;
import com.xdp.model.HandleSituationVendor;
import com.xdp.repository.HandleSituationDetailRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.HsCategoryEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.Instant;
import java.util.*;

@Service
@Log4j2
@RequiredArgsConstructor
public class HandleSituationDetailService implements Serializable {
    private final HandleSituationDetailRepository handleSituationDetailRepository;
    private final HandleSituationVendorService handleSituationVendorService;

    @Transactional
    public void createOrUpdate(Long companyId, String actorId, String handleSituationLetterId,
                               List<HsDetailCreateUpdateCommand> command, Boolean update) throws JsonProcessingException {
//        remove all
       removeAll(companyId, handleSituationLetterId);

       create(companyId, actorId, handleSituationLetterId, command);
//        save vendor
        handleSituationVendorService.createdOrUpdate(companyId, actorId, handleSituationLetterId, command, update);
    }

    //@Transactional(readOnly = true)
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
                if(HsCategoryEnum.PROPOSE.getValue().equals(detailDto.getCategoryCode())
                        && CompareUtil.compare(entry.getKey(), detailDto.getPartCode())){
                    detailDto.setVendors(entry.getValue());
                }
            }
        }
        return dtos;
    }

    //@Transactional(readOnly = true)
    public Map<String, List<HandleSituationDetailDto>> findByHsLetterV2(Long companyId, List<String> handleSituationLetterIds,
                                                                        String categoryCode, Set<String> methods, Boolean negotiateInvitation) {
        List<HandleSituationDetail> handleSituationDetails =
                handleSituationDetailRepository.findByLetterAndCategoryAndMethods
                        (handleSituationLetterIds, categoryCode, methods, Constants.ENTITY_ACTIVE);
        if (handleSituationDetails.isEmpty()) {
            return new HashMap<>();
        }
        List<HandleSituationDetailDto> dtos = MapperUtils.map(handleSituationDetails, HandleSituationDetailDto.class);
        Map<String, List<HandleSituationDetailDto>> map = new HashMap<>();
        Map<String, Map<String, List<HandleSituationVendor>>> vendors = handleSituationVendorService.findByHsLetterV2
                (companyId, handleSituationLetterIds, negotiateInvitation);
        if(vendors.isEmpty()){
            return new HashMap<>();
        }
        for (HandleSituationDetailDto detailDto : dtos) {
            for (Map.Entry<String, Map<String, List<HandleSituationVendor>>> entry : vendors.entrySet()) {
                if (HsCategoryEnum.PROPOSE.getValue().equals(detailDto.getCategoryCode())
                        && CompareUtil.compare(entry.getKey(), detailDto.getHandleSituationLetterId())) {
                    if (!map.containsKey(detailDto.getHandleSituationLetterId())) {
                        map.put(detailDto.getHandleSituationLetterId(), new ArrayList<>());
                    }
                    for (Map.Entry<String, List<HandleSituationVendor>> entryItem : entry.getValue().entrySet()) {
                        if (CompareUtil.compare(entryItem.getKey(), detailDto.getPartCode())) {
                            detailDto.setVendors(entryItem.getValue());
                            map.get(detailDto.getHandleSituationLetterId()).add(detailDto);
                        }
                    }
                }
            }
        }

        return map;
    }

    private void create(Long companyId, String actorId, String handleSituationLetterId,
                        List<HsDetailCreateUpdateCommand> command) {
        Date now = Date.from(Instant.now());
        List<HandleSituationDetail> handleSituationDetails = new ArrayList<>();
        for(HsDetailCreateUpdateCommand item : command){
            String negotiationContent = null;
            if(item.getNegotiationContent() != null && item.getNegotiationContent().size() > 0){
                negotiationContent  = StringUtils.join(item.getNegotiationContent(), ",");
            }

            HandleSituationDetail handleSituationDetail = HandleSituationDetail.builder()
                    .companyId(companyId)
                    .handleSituationLetterId(handleSituationLetterId)
                    .categoryCode(item.getCategoryCode())
                    .categoryName(item.getCategoryName())
                    .partCode(item.getPartCode())
                    .evaluationResult(item.getEvaluationResult())
                    .handleSituationMethod(item.getHandleSituationMethod())
                    .report(item.getReport())
                    .propose(item.getPropose())
                    .negotiationTime(item.getNegotiationTime())
                    .negotiationContent(negotiationContent)
                    .remark(item.getRemark())
                    .fundResource(item.getFundResource())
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
