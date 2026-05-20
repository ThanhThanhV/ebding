package com.xdp.service;

import camundajar.impl.com.google.gson.Gson;
import com.xdp.command.EvaluationTypeCreateCommand;
import com.xdp.dto.EvaluationCriteriaDto;
import com.xdp.ebiddinglib.services.dto.ObjectChangeDto;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.*;
import com.xdp.repository.EvaluationCriteriaRepository;
import com.xdp.repository.EvaluationTypeRepository;
import com.xdp.repository.HistoryRepository;
import com.xdp.repository.StateHistoryRepository;
import com.xdp.utils.NumToViet;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.ValueChange;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.stream.Collectors;

import static ch.qos.logback.classic.spi.CallerData.extract;
import static com.xdp.lib.utils.Constants.PATTERN_URI;

@Service
@RequiredArgsConstructor
public class EvaluationCriteriaService {
    private final EvaluationCriteriaRepository evaluationCriteriaRepository;
    private final StateHistoryRepository historyRepository;


    @Transactional(readOnly = true)
    public Page<EvaluationCriteriaDto> filterByEvaluationType(Long companyId, String evaluationTypeId, Pageable pageable) {
        // Tham số hóa Page với EvaluationCriteria
        Page<EvaluationCriteria> evaluationCriteriaPage = evaluationCriteriaRepository.filter(companyId, List.of(evaluationTypeId), pageable);
        List<EvaluationCriteriaDto> dtoList = new ArrayList<>();

        // Ánh xạ các đối tượng EvaluationCriteria sang EvaluationCriteriaDto
        for (EvaluationCriteria evaluationCriteria : evaluationCriteriaPage.getContent()) {
            EvaluationCriteriaDto dto = new EvaluationCriteriaDto();

            // Set giá trị từng thuộc tính
            dto.setId(evaluationCriteria.getId());
            dto.setEvaluationTypeId(evaluationCriteria.getEvaluationTypeId());
            dto.setDescription(evaluationCriteria.getDescription());
            dto.setRequest(evaluationCriteria.getRequest());
            dto.setEvaluationContent(evaluationCriteria.getEvaluationContent());
            dto.setEvaluationRequest(evaluationCriteria.getEvaluationRequest());
            dto.setScore(evaluationCriteria.getScore());
            dto.setNote(evaluationCriteria.getNote());
            dto.setCriteria(evaluationCriteria.getCriteria());
            dto.setRole(evaluationCriteria.getRole());
            dto.setTotalExperience(evaluationCriteria.getTotalExperience());
            dto.setSameExperience(evaluationCriteria.getSameExperience());
            dto.setQualification(evaluationCriteria.getQualification());
            dto.setTarget(evaluationCriteria.getTarget());
            dto.setDocument(evaluationCriteria.getDocument());
            dto.setIndependentContractor(evaluationCriteria.getIndependentContractor());
            dto.setAllConsortiumMembers(evaluationCriteria.getAllConsortiumMembers());
            dto.setEachConsortiumMember(evaluationCriteria.getEachConsortiumMember());
            dto.setLeastConsortiumMember(evaluationCriteria.getLeastConsortiumMember());
            dto.setSpecialSubcontractors(evaluationCriteria.getSpecialSubcontractors());
            dto.setEvaluationCriteriaId(evaluationCriteria.getEvaluationCriteriaId());
            dto.setEvaluationSpecDetailId(evaluationCriteria.getEvaluationSpecDetailId());
            dto.setQuantity(evaluationCriteria.getQuantity());
            dto.setShortenCode(evaluationCriteria.getShortenCode());
            dto.setRequirementContent(evaluationCriteria.getRequirementContent());
            dto.setBiddingForm(evaluationCriteria.getBiddingForm());
            dto.setCertificate(evaluationCriteria.getCertificate());
            dto.setNumber(evaluationCriteria.getNumber());
            dto.setBelong(evaluationCriteria.getBelong());
            dto.setParentNumber(evaluationCriteria.getParentNumber());
            dto.setIndexNumber(evaluationCriteria.getIndexNumber());
            dto.setMinimumScore(evaluationCriteria.getMinimumScore());
            dto.setMaximumScore(evaluationCriteria.getMaximumScore());
            dto.setPartCode(evaluationCriteria.getPartCode());

            // Thêm dto vào danh sách
            dtoList.add(dto);
        }
        // Trả về đối tượng Page đã tham số hóa đúng
        return new PageImpl<>(dtoList, pageable, evaluationCriteriaPage.getTotalElements());
    }

    @Transactional
    public List<EvaluationCriteriaDto> update(Long cid, String uid, List<EvaluationCriteriaDto> dtos) {
        List<EvaluationCriteria> entities = new ArrayList<>();

        // Lặp qua từng DTO, ánh xạ và cập nhật vào entity
        dtos.forEach(dto -> {
            EvaluationCriteria entity = evaluationCriteriaRepository.findById(dto.getId())
                    .orElseThrow(() -> new EntityNotFoundException("Entity not found for id: " + dto.getId()));

            // Sao chép các thuộc tính từ DTO sang entity
            MapperUtils.copy(dto, entity, "id", "createDate", "createBy"); // Loại bỏ các trường không cập nhật
            entity.setUpdateBy(uid);
            entity.setModifiedDate(Instant.now());

            entities.add(entity);
        });

        // Lưu các entity đã cập nhật vào DB
        evaluationCriteriaRepository.saveAll(entities);

        // Ánh xạ lại danh sách entity sang DTO để trả về
        return entities.stream()
                .map(entity -> MapperUtils.map(entity, EvaluationCriteriaDto.class))
                .collect(Collectors.toList());
    }



    @Transactional
    public void create(Long companyId, boolean isForBidding, String actorId, String evaluationTypeId,String evaluationId,
                       List<EvaluationTypeCreateCommand.EvaluationCriteriaCreateCommand> command) {
        removeAllCriteria(companyId, evaluationTypeId);

        if (isForBidding) {
            process(companyId, actorId, evaluationTypeId,evaluationId, command);
        }
    }

    @Transactional
    public void fillDataAfterApprovingForm(Long companyId, List<EvaluationType> evaluationType, String currencyCode) {
        List<String> evaluationTypeIds = evaluationType.stream().map(EvaluationType::getId).collect(Collectors.toList());
        Pageable page = PageRequest.of(0, 1000);
        Page evaluationCriteria = evaluationCriteriaRepository.filter(companyId, evaluationTypeIds, page);
        List<EvaluationCriteria> evaluationCriteriaList = evaluationCriteria.getContent();
        if (evaluationCriteriaList.isEmpty()) {
            return;
        }
        Map<String, List<EvaluationCriteria>> map = new HashMap<>();
        for (EvaluationType item : evaluationType) {
            for (EvaluationCriteria criteria : evaluationCriteriaList) {
                if (!map.containsKey(item.getId())) {
                    map.put(item.getId(), new ArrayList<>());
                }
                if (CompareUtil.compare(item.getId(), criteria.getEvaluationTypeId())) {
                    map.get(item.getId()).add(criteria);
                }
            }
        }

        List<EvaluationCriteria> modifiedCriteria = new ArrayList<>();
        for (Map.Entry<String, List<EvaluationCriteria>> entry : map.entrySet()) {
            for (EvaluationType item : evaluationType) {
                if (entry.getKey().equals(item.getId())) {
                    List<EvaluationCriteria> criteria = processFillData(item.getAverageAnnualRevenue(), item.getFinancialResourceAmount(),
                            item.getSameContractAmount(), entry.getValue(), currencyCode);
                    modifiedCriteria.addAll(criteria);
                }
            }
        }
        evaluationCriteriaRepository.saveAll(modifiedCriteria);
    }

    private List<EvaluationCriteria> processFillData(BigDecimal evaluationAnnualRevenueItem, BigDecimal financialResourceAmountItem,
                                                     BigDecimal sameContractAmountItem, List<EvaluationCriteria> evaluationCriteria,
                                                     String currencyCode) {
        BigDecimal evaluationAnnualRevenue = evaluationAnnualRevenueItem == null
                ? BigDecimal.ZERO :
                evaluationAnnualRevenueItem;

        BigDecimal financialResourceAmount = financialResourceAmountItem == null ?
                BigDecimal.ZERO :
                financialResourceAmountItem;

        BigDecimal sameContractAmount = sameContractAmountItem == null ?
                BigDecimal.ZERO :
                sameContractAmountItem;

        Map<String, Object> map = new HashMap<>();
        String evaluationAnnualRevenueInVie = NumToViet.num2String(Long.valueOf(new DecimalFormat("#").format(evaluationAnnualRevenue)));
        String financialResourceAmountInVie = NumToViet.num2String(Long.valueOf(new DecimalFormat("#").format(financialResourceAmount)));
        String sameContractAmountInVie = NumToViet.num2String(Long.valueOf(new DecimalFormat("#").format(financialResourceAmount)));

        NumberFormat numberFormat = NumberFormat.getCurrencyInstance();
        String formattedEvaluationAnnualRevenue = numberFormat.format(evaluationAnnualRevenue)
                .replace("$", "")
                .replace(".00", "")
                .replace(",", ".");
        String formatFinancialResourceAmount = numberFormat.format(financialResourceAmount)
                .replace("$", "")
                .replace(".00", "")
                .replace(",", ".");
        String formatSameContractAmount = numberFormat.format(sameContractAmount)
                .replace("$", "")
                .replace(".00", "")
                .replace(",", ".");

        map.put("averageIncome", formattedEvaluationAnnualRevenue + " " + currencyCode + " (" + evaluationAnnualRevenueInVie + ") ");
        map.put("financeResource", formatFinancialResourceAmount + " " + currencyCode + " (" + financialResourceAmountInVie + ") ");
        map.put("equalValuation", formatSameContractAmount + " " + currencyCode + " (" + sameContractAmountInVie + ") ");
        for (EvaluationCriteria item : evaluationCriteria) {
            if (!StringUtils.isEmpty(item.getRequest())) {
                String request = replace(map, item.getRequest());
                item.setRequest(request);
            }
        }
        return evaluationCriteria;
    }

    private void process(Long companyId, String actorId, String evaluationTypeId,String evaluationId,
                         List<EvaluationTypeCreateCommand.EvaluationCriteriaCreateCommand> command) {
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
                        .belong(item.getBelong())
                        .parentNumber(item.getParentNumber())
                        .indexNumber(item.getIndexNumber())
                        .maximumScore(item.getMaximumScore())
                        .minimumScore(item.getMinimumScore())
                        .evaluationId(evaluationId)
                        .createBy(actorId)
                        .updateBy(actorId)
                        .partCode(item.getPartCode())
                        .build()
        ).collect(Collectors.toList());
        evaluationCriteriaRepository.saveAll(builders);
    }

    private void removeAllCriteria(Long companyId, String evaluationTypeId) {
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
