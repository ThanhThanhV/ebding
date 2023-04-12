package com.xdp.service;

import com.xdp.command.EvaluationTypeCreateCommand;
import com.xdp.dto.EvaluationCriteriaDto;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.EvaluationCriteria;
import com.xdp.repository.EvaluationCriteriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EvaluationCriteriaService {
    private final EvaluationCriteriaRepository evaluationCriteriaRepository;

    @Transactional(readOnly = true)
    public Page<EvaluationCriteriaDto> filterByEvaluationType(Long companyId, String evaluationTypeId, Pageable pageable){
        Page evaluationCriteria = evaluationCriteriaRepository.filter(companyId, evaluationTypeId, pageable);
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

    @Transactional(readOnly = true)
    public List<EvaluationCriteriaDto> previewEvaluationType(Long companyId, String evaluationTypeId, Pageable pageable){
        Map<String, Object> map = new HashMap<>();
//        danh gia nang luc va kinh nghiem
        map.put("doanh_thu_binh_quan_hang_nam", null);
        map.put("gia_tri_hop_dong_tuong_tu", null);

//        nha thau phu dac biet
        map.put("nguon_luc_tai_chinh", null);
        map.put("gia_tri_hop_dong_tuong_tu", null);
        Page<EvaluationCriteriaDto> page =  filterByEvaluationType(companyId, evaluationTypeId, pageable);
        List<EvaluationCriteriaDto> evaluationCriteriaDto = page.getContent();
        return evaluationCriteriaDto;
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
}
