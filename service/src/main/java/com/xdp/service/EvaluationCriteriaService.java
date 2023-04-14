package com.xdp.service;

import com.xdp.command.EvaluationTypeCreateCommand;
import com.xdp.dto.EvaluationCriteriaDto;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.EvaluationCriteria;
import com.xdp.model.EvaluationType;
import com.xdp.repository.EvaluationCriteriaRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.stream.Collectors;

import static com.xdp.lib.utils.Constants.PATTERN_URI;

@Service
@RequiredArgsConstructor
public class EvaluationCriteriaService {
    private final EvaluationCriteriaRepository evaluationCriteriaRepository;

    @Transactional(readOnly = true)
    public Page<EvaluationCriteriaDto> filterByEvaluationType(Long companyId, String evaluationTypeId, Pageable pageable){
        Page evaluationCriteria = evaluationCriteriaRepository.filter(companyId, List.of(evaluationTypeId), pageable);
        List<EvaluationCriteriaDto> dto = MapperUtils.map(evaluationCriteria.getContent(), EvaluationCriteriaDto.class);
        return new PageImpl<>(dto, pageable, evaluationCriteria.getTotalElements());
    }

    @Transactional
    public void create(Long companyId, boolean isForBidding, String actorId, String evaluationTypeId,
                                        List<EvaluationTypeCreateCommand.EvaluationCriteriaCreateCommand> command){
        removeAllCriteria(companyId, evaluationTypeId);
        if (isForBidding){
            process(companyId, actorId, evaluationTypeId, command);
        }
    }

    @Transactional
    public void fillDataAfterApprovingForm(Long companyId, List<EvaluationType> evaluationType){
        List<String> evaluationTypeIds = evaluationType.stream().map(EvaluationType::getId).collect(Collectors.toList());
        Pageable page = PageRequest.of(0, 1000);
        Page evaluationCriteria = evaluationCriteriaRepository.filter(companyId, evaluationTypeIds, page);
        List<EvaluationCriteria> evaluationCriteriaList = evaluationCriteria.getContent();
        if(evaluationCriteriaList.isEmpty()){
            return;
        }
        Map<String, List<EvaluationCriteria>> map = new HashMap<>();
        for(EvaluationType item : evaluationType){
            for(EvaluationCriteria criteria : evaluationCriteriaList){
                if(!map.containsKey(item.getId())){
                    map.put(item.getId(), new ArrayList<>());
                }
                if(CompareUtil.compare(item.getId(), criteria.getEvaluationTypeId())){
                    map.get(item.getId()).add(criteria);
                }
            }
        }

        List<EvaluationCriteria> modifiedCriteria = new ArrayList<>();
        for(Map.Entry<String, List<EvaluationCriteria>> entry : map.entrySet()){
            for(EvaluationType item : evaluationType){
                if(entry.getKey().equals(item.getId())){
                    // @@@FIXME: kiểm tra lại với số không lẻ, lấy sau dấu ","
                    BigDecimal evaluationAnnualRevenue = item.getAverageAnnualRevenue() == null
                            ? BigDecimal.ZERO :
                            item.getAverageAnnualRevenue();

                    BigDecimal financialResourceAmount = item.getFinancialResourceAmount() == null ?
                            BigDecimal.ZERO :
                            item.getFinancialResourceAmount();

                    BigDecimal sameContractAmount = item.getSameContractAmount() == null ?
                            BigDecimal.ZERO :
                            item.getSameContractAmount();

                    List<EvaluationCriteria> criteria = processFillData(evaluationAnnualRevenue, financialResourceAmount,
                            sameContractAmount, entry.getValue());

                    modifiedCriteria.addAll(criteria);
                }
            }
        }
        evaluationCriteriaRepository.saveAll(modifiedCriteria);
    }

    private List<EvaluationCriteria> processFillData(BigDecimal evaluationAnnualRevenue, BigDecimal financialResourceAmount,
                                              BigDecimal sameContractAmount, List<EvaluationCriteria> evaluationCriteria) {

        Map<String, Object> map = new HashMap<>();
        map.put("averageIncome", evaluationAnnualRevenue);
        map.put("financeResource", financialResourceAmount);
        map.put("equalValuation", sameContractAmount);
        for (EvaluationCriteria item : evaluationCriteria) {
            if (!StringUtils.isEmpty(item.getRequest())) {
                String request = replace(map, item.getRequest());
                item.setRequest(request);
            }
        }
        return evaluationCriteria;
    }

    private void process(Long companyId, String actorId, String evaluationTypeId,
                                           List<EvaluationTypeCreateCommand.EvaluationCriteriaCreateCommand> command){
        List<EvaluationCriteria> builders = command.stream().map(item ->
            EvaluationCriteria.builder()
                    .companyId(companyId)
                    .evaluationTypeId(evaluationTypeId)
                    .description(item.getDescription())
                    .request(item.getRequest())
                    .evaluationContent(item.getEvaluationContent())
                    .evaluationRequest(item.getEvaluationRequest())
                    .requirementContent(item.getRequirementContent())
                    .score(item.getScore())
                    .note(item.getNote())
                    .criteria(item.getCriteria())
                    .role(item.getRole())
                    .totalExperience(item.getTotalExperience())
                    .sameExperience(item.getSameExperience())
                    .qualification(item.getQualification())
                    .target(item.getTarget())
                    .document(item.getDocument())
                    .independentContractor(item.getIndependentContractor())
                    .allConsortiumMembers(item.getAllConsortiumMembers())
                    .eachConsortiumMember(item.getEachConsortiumMember())
                    .leastConsortiumMember(item.getLeastConsortiumMember())
                    .specialSubcontractors(item.getSpecialSubcontractors())
                    .evaluationCriteriaId(item.getEvaluationCriteriaId())
                    .evaluationSpecDetailId(item.getEvaluationSpecDetailId())
                    .quantity(item.getQuantity())
                    .shortenCode(item.getShortenCode())
                    .biddingForm(item.getBiddingForm())
                    .certificate(item.getCertificate())
                    .number(item.getNumber())
                    .createBy(actorId)
                    .build()
        ).collect(Collectors.toList());
        evaluationCriteriaRepository.saveAll(builders);
    }

    private void removeAllCriteria(Long companyId, String evaluationTypeId){
        List<EvaluationCriteria> evaluationCriteria = evaluationCriteriaRepository.findByCompanyIdAndEvaluationTypeIdAndStatus
                (companyId, evaluationTypeId, Constants.ENTITY_ACTIVE);
        evaluationCriteriaRepository.deleteAll(evaluationCriteria);
    }

    public static String replace(Map<String, Object> mapper, String temp) {
        StringBuffer buffer = new StringBuffer();
        if (temp != null && !temp.isEmpty()) {
            Matcher matcher = PATTERN_URI.matcher(temp);
            while (matcher.find()) {
                String name = matcher.group("name");
                if (mapper != null && mapper.containsKey(name)) {
                    Object value = mapper.get(name);
                    if (value == null) {
                        value = "";
                    }
                    matcher.appendReplacement(buffer, value.toString());
                } else {
                    matcher.appendReplacement(buffer, "N/A");
                }
            }
            matcher.appendTail(buffer);
        }
        return buffer.toString();
    }
}
