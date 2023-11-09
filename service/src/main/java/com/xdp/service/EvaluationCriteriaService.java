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
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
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
        Page evaluationCriteria = evaluationCriteriaRepository.filter(companyId, List.of(evaluationTypeId), pageable);
        List<EvaluationCriteriaDto> dto = MapperUtils.map(evaluationCriteria.getContent(), EvaluationCriteriaDto.class);
        return new PageImpl<>(dto, pageable, evaluationCriteria.getTotalElements());
    }

    @Transactional
    public void create(Long companyId, boolean isForBidding, String actorId, String evaluationTypeId,
                       List<EvaluationTypeCreateCommand.EvaluationCriteriaCreateCommand> command) {
        List<EvaluationCriteria> oldCriteria = getOld(companyId, evaluationTypeId);
        removeAllCriteria(companyId, evaluationTypeId);

        if (isForBidding) {
            process(companyId, actorId, evaluationTypeId, command, oldCriteria);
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

    @Transactional
    public List<EvaluationCriteria> getOld(Long companyId, String evaluationTypeId) {
        return evaluationCriteriaRepository.findByCompanyIdAndEvaluationTypeId(companyId, evaluationTypeId);
    }

    private void process(Long companyId, String actorId, String evaluationTypeId,
                         List<EvaluationTypeCreateCommand.EvaluationCriteriaCreateCommand> command, List<EvaluationCriteria> oldCriteria) {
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
                        .createBy(actorId)
                        .build()
        ).collect(Collectors.toList());
        evaluationCriteriaRepository.saveAll(builders);

        List<String> ignoreFields = List.of(
                "description", "request", "evaluationContent", "evaluationRequest", "score",
                "note", "criteria", "role", "totalExperience", "sameExperience", "qualification",
                "target", "totalScore", "document", "independentContractor", "allConsortiumMembers",
                "eachConsortiumMember", "leastConsortiumMember", "specialSubcontractors",
                "evaluationCriteriaId", "evaluationSpecDetailId", "quantity", "shortenCode",
                "requirementContent", "biddingForm", "certificate", "number", "text", "belong",
                "createBy");

        List<EvaluationCriteriaDto> buildersDto = builders.stream()
                .map(item -> {
                    EvaluationCriteriaDto dto = new EvaluationCriteriaDto();
                    // Sao chép các giá trị từ item vào dto
                    copyFields(item, dto, ignoreFields);
                    return dto;
                })
                .collect(Collectors.toList());

        // Tạo danh sách EvaluationCriteriaDto từ danh sách oldCriteria
        List<EvaluationCriteriaDto> oldCriteriaDto = oldCriteria.stream()
                .map(item -> {
                    EvaluationCriteriaDto dto = new EvaluationCriteriaDto();
                    // Sao chép các giá trị từ item vào dto
                    copyFields(item, dto, ignoreFields);
                    return dto;
                })
                .collect(Collectors.toList());
        EvaluationType type = StaticContextAccessor.getBean(EvaluationTypeRepository.class).findById(evaluationTypeId).orElse(null);
        if (oldCriteriaDto.size() == buildersDto.size()) {

            List<ObjectChangeDto> changes = compare(oldCriteriaDto, buildersDto, "Update");
            if (!changes.isEmpty()) {
                saveHistory(companyId, changes,"Update", EvaluationCriteria.class.getSimpleName(), evaluationTypeId, actorId, type);
            }
        }
        List<EvaluationCriteriaDto> added = findAddedElements(oldCriteriaDto, buildersDto);
        List<EvaluationCriteriaDto> deleted = findDeletedElements(oldCriteriaDto, buildersDto);

        if (!added.isEmpty()) {
            save(companyId, added, "Add", EvaluationCriteria.class.getSimpleName(), evaluationTypeId, actorId, type);
        } else if (!deleted.isEmpty()) {
            save(companyId, deleted, "Delete", EvaluationCriteria.class.getSimpleName(), evaluationTypeId, actorId, type);
        }
        else if(oldCriteriaDto.isEmpty()){
            save(companyId,null,"Create",EvaluationCriteria.class.getSimpleName(), evaluationTypeId, actorId, type );
        }
    }

    private <T> List<T> findAddedElements(List<T> list1, List<T> list2) {
        return list2.stream()
                .filter(item -> !list1.contains(item))
                .collect(Collectors.toList());
    }
    private <T> List<T> findDeletedElements(List<T> list1, List<T> list2) {
        return list1.stream()
                .filter(item -> !list2.contains(item))
                .collect(Collectors.toList());
    }
    private void copyFields(Object source, Object destination, List<String> fieldsToCopy) {
        for (String field : fieldsToCopy) {
            try {
                String getterName = "get" + field.substring(0, 1).toUpperCase() + field.substring(1);
                String setterName = "set" + field.substring(0, 1).toUpperCase() + field.substring(1);
                Method getter = source.getClass().getMethod(getterName);
                Method setter = destination.getClass().getMethod(setterName, getter.getReturnType());
                setter.invoke(destination, getter.invoke(source));
            } catch (Exception e) {

            }
        }
    }

    public static List<ObjectChangeDto> compare(List<EvaluationCriteriaDto> oldVersion, List<EvaluationCriteriaDto> currentVersion, String state) {
        try {
            Javers javers = JaversBuilder.javers().build();

            Diff diff = javers.compareCollections(oldVersion, currentVersion, EvaluationCriteriaDto.class);
            List<ObjectChangeDto> changes = diff.getChanges().stream()
                    .filter(item -> item instanceof ValueChange)
                    .map(item -> {
                        ValueChange valueChange = (ValueChange) item;
//                        String action = valueChange.getChangeType().name();
                        String fieldName = valueChange.getPropertyName();
                        String oldValue = String.valueOf(valueChange.getLeft());
                        String newValue = String.valueOf(valueChange.getRight());

                        return ObjectChangeDto.builder()
                                .action(state)
                                .fieldName(fieldName)
                                .oldValue(oldValue)
                                .newValue(newValue)
                                .build();
                    })
                    .collect(Collectors.toList());
            return changes;
        } catch (Exception e) {
            return null;
        }
    }

    private void saveHistory(Long companyId, List<ObjectChangeDto> added, String state, String refType, String evaluationTypeId, String actorId, EvaluationType type) {
        Gson gson = new Gson();
        StateHistory history = StateHistory.builder()
                .content(gson.toJson(added))
                .refId(evaluationTypeId)
                .refType(refType)
                .state(state)
                .executedPerson(actorId)
                .companyId(companyId)
                .executedAt(new Timestamp(new Date().getTime()))
                .evaluationName(type != null ? type.getEvaluationName() : null)
                .build();
        historyRepository.save(history);
    }

    private void save(Long companyId,List<EvaluationCriteriaDto> data, String state, String refType, String evaluationTypeId, String actorId, EvaluationType type) {
        Gson gson = new Gson();
        StateHistory history = StateHistory.builder()
                .content(gson.toJson(data))
                .refId(evaluationTypeId)
                .refType(refType)
                .state(state)
                .executedPerson(actorId)
                .companyId(companyId)
                .executedAt(new Timestamp(new Date().getTime()))
                .evaluationName(type != null ? type.getEvaluationName() : null)
                .build();
        historyRepository.save(history);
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
