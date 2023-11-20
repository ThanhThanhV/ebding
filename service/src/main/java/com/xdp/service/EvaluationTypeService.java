package com.xdp.service;

import com.xdp.command.EvaluationTypeCreateCommand;
import com.xdp.dto.BiddingFormInterface;
import com.xdp.dto.EvaluationCriteriaDto;
import com.xdp.dto.EvaluationTypeCreateUpdateDto;
import com.xdp.dto.EvaluationTypeDto;
import com.xdp.event.EvaluationTypeCreateUpdateEvent;
import com.xdp.lib.dto.PageResponse;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.EvaluationForm;
import com.xdp.model.EvaluationType;
import com.xdp.repository.EvaluationFormRepository;
import com.xdp.repository.EvaluationTypeRepository;
import com.xdp.utils.NumToViet;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.CurrencyCodeEnum;
import com.xdp.utils.enums.EvaluationEnum;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;

import static com.xdp.lib.utils.Constants.PATTERN_URI;

@Service
@RequiredArgsConstructor
public class EvaluationTypeService implements Loggable {
    private final EvaluationTypeRepository evaluationTypeRepository;
    private final EvaluationFormRepository evaluationFormRepository;
    private final EvaluationCriteriaService evaluationCriteriaService;

    private final ApplicationEventPublisher applicationEventPublisher;

    @Transactional(readOnly = true)
    public EvaluationTypeDto findOne(Long companyId, String evaluationFormId, String evaluationId) {
        Optional<EvaluationType> evaluationTypeOptional = evaluationTypeRepository.findByCompanyIdAndEvaluationFormIdAndEvaluationIdAndStatus
                (companyId, evaluationFormId, evaluationId, Constants.ENTITY_ACTIVE);
        if (evaluationTypeOptional.isEmpty()) {
            return new EvaluationTypeDto();
        }
        return MapperUtils.map(evaluationTypeOptional.get(), EvaluationTypeDto.class);
    }

    @Transactional(readOnly = true)
    public EvaluationTypeDto findOneByBidding(Long companyId, String biddingCode) {
        Optional<EvaluationForm> evaluationFormOptional = evaluationFormRepository.findByCompanyIdAndBiddingCodeAndStatus(companyId, biddingCode, Constants.ENTITY_ACTIVE);
        EvaluationTypeDto result = new EvaluationTypeDto();
        if (evaluationFormOptional.isEmpty()) {
            return new EvaluationTypeDto();
        }
        String evaFormId = evaluationFormOptional.get().getId();

        List<EvaluationType> list = evaluationTypeRepository.findByCompanyIdAndEvaluationFormIdAndStatusAndIsForBidding(companyId, evaFormId, Constants.ENTITY_ACTIVE, true);
        String techScore = "";
        for (EvaluationType item : list) {
            if (item.getEvaluationMethod().equals("KHKTG")) {
                result = MapperUtils.map(item, EvaluationTypeDto.class);
            }
            if (item.getEvaluationCode().equals("DGKT")) {
                techScore = item.getTotalScore() == null ? null : item.getTotalScore().toString();
            }
        }
        result.setScoreTech(techScore);
        return result;
    }

    @Transactional(readOnly = true)
    public EvaluationTypeDto findGeneralEvaluationType(Long companyId, String evaluationFormId, String evaluationId,
                                                       Pageable pageable) {
        Optional<EvaluationType> evaluationTypeOptional = evaluationTypeRepository.findByCompanyIdAndEvaluationFormIdAndEvaluationIdAndStatus
                (companyId, evaluationFormId, evaluationId, Constants.ENTITY_ACTIVE);
        if (evaluationTypeOptional.isEmpty()) {
            return new EvaluationTypeDto();
        }
        EvaluationTypeDto dto = MapperUtils.map(evaluationTypeOptional.get(), EvaluationTypeDto.class);
        if (!StringUtils.isEmpty(dto.getId())) {
            Page<EvaluationCriteriaDto> paged = evaluationCriteriaService.filterByEvaluationType
                    (companyId, dto.getId(), pageable);
            Page<EvaluationCriteriaDto> criteriaDtos = new PageImpl<>(paged.getContent(), pageable, paged.getTotalElements());
            PageResponse<EvaluationCriteriaDto> response = new PageResponse<>(criteriaDtos);
            dto.setCriteria(response);
        }
        return dto;
    }

    @Transactional(readOnly = true)
    public EvaluationTypeDto findGeneralInfoById(Long companyId, String evaluationTypeId,
                                                 Pageable pageable) {
        Optional<EvaluationType> evaluationTypeOptional = evaluationTypeRepository.findByCompanyIdAndIdAndStatus
                (companyId, evaluationTypeId, Constants.ENTITY_ACTIVE);
        if (evaluationTypeOptional.isEmpty()) {
            throw new BusinessException("evaluation_type_not_found");
        }
        EvaluationTypeDto dto = MapperUtils.map(evaluationTypeOptional.get(), EvaluationTypeDto.class);
        if (!StringUtils.isEmpty(dto.getId())) {
            Page<EvaluationCriteriaDto> paged = evaluationCriteriaService.filterByEvaluationType
                    (companyId, dto.getId(), pageable);
            Page<EvaluationCriteriaDto> criteriaDtos = new PageImpl<>(paged.getContent(), pageable, paged.getTotalElements());
            PageResponse<EvaluationCriteriaDto> response = new PageResponse<>(criteriaDtos);
            dto.setCriteria(response);
        }
        return dto;
    }

    @Transactional(readOnly = true)
    public List<EvaluationType> findByEvaluationForm(Long companyId, String evaluationFormId) {
        List<EvaluationType> evaluationTypes = evaluationTypeRepository.findByCompanyIdAndEvaluationFormIdAndStatusAndIsForBidding
                (companyId, evaluationFormId, Constants.ENTITY_ACTIVE, true);
        return evaluationTypes;
    }

    @Transactional(readOnly = true)
    public List<EvaluationType> findAllByEvaluationForm(Long companyId, String evaluationFormId) {
        List<EvaluationType> evaluationTypes = evaluationTypeRepository.findByCompanyIdAndEvaluationFormIdAndStatus
                (companyId, evaluationFormId, Constants.ENTITY_ACTIVE);
        return evaluationTypes;
    }

    @Transactional
    public EvaluationTypeDto createOrUpdate(Long companyId, String actorId, EvaluationTypeCreateCommand command) {
        Optional<EvaluationType> optional =
                evaluationTypeRepository.findByCompanyIdAndEvaluationFormIdAndEvaluationIdAndStatus
                        (companyId, command.getEvaluationFormId(), command.getEvaluationId(), Constants.ENTITY_ACTIVE);
        EvaluationTypeDto dto;
        if (optional.isEmpty()) {
            dto = create(companyId, actorId, command);
        } else {
            dto = update(actorId, command, optional.get());
        }
        //        publish event to create evaluation criteria
        EvaluationTypeCreateUpdateDto data = EvaluationTypeCreateUpdateDto.builder()
                .isForBidding(command.isForBidding())
                .isChange(command.isChange())
                .actorId(actorId)
                .evaluationTypeId(dto.getId())
                .createCommands(command.getCriteriaList())
                .build();
        applicationEventPublisher.publishEvent(new EvaluationTypeCreateUpdateEvent(companyId, data));
        return dto;
    }

    @Transactional(readOnly = true)
    public PageResponse<EvaluationCriteriaDto> previewEvaluationType(Long companyId, String id, Pageable pageable) {
        EvaluationTypeDto evaluationTypeDto = findGeneralInfoById(companyId, id, pageable);
        if (evaluationTypeDto.getId() == null) {
            throw new BusinessException("evaluation_type_not_found");
        }

        Optional<BiddingFormInterface> biddingFormInterface = evaluationFormRepository.findInfoByBiddingPackage
                (companyId, evaluationTypeDto.getEvaluationFormId());
        String currencyCode = CurrencyCodeEnum.VND.getValue();
        if(biddingFormInterface.isPresent()){
            currencyCode = biddingFormInterface.get().getCurrencyCode();
        }

        Map<String, Object> map = formatCurrencyInCriteria(evaluationTypeDto.getAverageAnnualRevenue(),
                evaluationTypeDto.getFinancialResourceAmount(),
                evaluationTypeDto.getSameContractAmount(), currencyCode);

//        Đánh giá nhà thầu phụ đặc biệt, Đánh giá năng lực kinh nghiệm
        List<String> previewedEvaluationType = List.of(EvaluationEnum.DGNTPDB.getValue(),
                EvaluationEnum.DGTHLNLKN.getValue());

        if (previewedEvaluationType.contains(evaluationTypeDto.getEvaluationCode())) {
            List<EvaluationCriteriaDto> criteriaDtos = evaluationTypeDto.getCriteria().getContent();
            for (EvaluationCriteriaDto item : criteriaDtos) {
                if (!StringUtils.isEmpty(item.getRequest())) {
                    String request = replace(map, item.getRequest());
                    item.setRequest(request);
                }
            }
        }
        return evaluationTypeDto.getCriteria();
    }

    @Transactional
    public void fillDataFromApprovingForm(Long companyId, String evaluationFormId) {
        getLogger().info("Fill data for request of criteria of form '{}'", evaluationFormId);
        List<EvaluationType> evaluationTypes = evaluationTypeRepository
                .findByCompanyIdAndEvaluationFormIdAndEvaluationCodeInAndStatusAndIsForBidding
                        (companyId, evaluationFormId, List.of(EvaluationEnum.DGNTPDB.getValue(), EvaluationEnum.DGTHLNLKN.getValue()),
                                Constants.ENTITY_ACTIVE, true);
        String currencyCode = CurrencyCodeEnum.VND.getValue();
        Optional<BiddingFormInterface> biddingFormInterface = evaluationFormRepository.findInfoByBiddingPackage(companyId, evaluationFormId);
        if (biddingFormInterface.isPresent()) {
            currencyCode = biddingFormInterface.get().getCurrencyCode();
        }
        if (evaluationTypes.size() > 0) {
            evaluationCriteriaService.fillDataAfterApprovingForm(companyId, evaluationTypes, currencyCode);
        }
    }

    private EvaluationTypeDto create(Long companyId, String actorId, EvaluationTypeCreateCommand command) {
        EvaluationType builder;
        if (command.isForBidding()) {
            if (CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGTHLHSDT.getValue()) ||
                    CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGTHLHSDXKT.getValue()) ||
                    CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGTHLHSDXTC.getValue())) {
                if (!CompareUtil.compare(command.getEvaluationMethod(), "PASS_OR_FAIL")) {
                    throw new BusinessException(BusinessCode.evaluation_method_is_not_valid);
                }
                builder = EvaluationType.builder()
                        .companyId(companyId)
                        .evaluationFormId(command.getEvaluationFormId())
                        .isForBidding(command.isForBidding())
                        .isChange(command.isChange())
                        .evaluationMethod(command.getEvaluationMethod())
                        .evaluationId(command.getEvaluationId())
                        .evaluationName(command.getEvaluationName())
                        .evaluationCode(command.getEvaluationCode())
                        .number(command.getNumber())
                        .createBy(actorId)
                        .build();
            } else if (CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGTHLNLKN.getValue()) ||
                    CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGNTPDB.getValue())) {
                if (!CompareUtil.compare(command.getEvaluationMethod(), "PASS_OR_FAIL")) {
                    throw new BusinessException(BusinessCode.evaluation_method_is_not_valid);
                }
                builder = EvaluationType.builder()
                        .companyId(companyId)
                        .evaluationFormId(command.getEvaluationFormId())
                        .isForBidding(command.isForBidding())
                        .isChange(command.isChange())
                        .evaluationMethod(command.getEvaluationMethod())
                        .evaluationId(command.getEvaluationId())
                        .evaluationName(command.getEvaluationName())
                        .evaluationCode(command.getEvaluationCode())
                        .totalBaseAmount(command.getTotalBaseAmount())
                        .averageAnnualRevenue(command.getAverageAnnualRevenue())
                        .sameContractAmount(command.getSameContractAmount())
                        .financialResourceAmount(command.getFinancialResourceAmount())
                        .number(command.getNumber())
                        .createBy(actorId)
                        .build();
            } else if (CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGNSCC.getValue())) {
                if (!CompareUtil.compare(command.getEvaluationMethod(), "PASS_OR_FAIL")) {
                    throw new BusinessException(BusinessCode.evaluation_method_is_not_valid);
                }
                builder = EvaluationType.builder()
                        .companyId(companyId)
                        .evaluationFormId(command.getEvaluationFormId())
                        .isForBidding(command.isForBidding())
                        .isChange(command.isChange())
                        .evaluationMethod(command.getEvaluationMethod())
                        .evaluationId(command.getEvaluationId())
                        .evaluationName(command.getEvaluationName())
                        .evaluationCode(command.getEvaluationCode())
                        .number(command.getNumber())
                        .createBy(actorId)
                        .build();
            } else if (CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGKT.getValue()) ||
                    (CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGKTDVPAKTTT.getValue()))) {
                if (!(CompareUtil.compare(command.getEvaluationMethod(), "PASS_OR_FAIL")
                        || CompareUtil.compare(command.getEvaluationMethod(), "MARK")
                        || CompareUtil.compare(command.getEvaluationMethod(), "COMBINE"))) {
                    throw new BusinessException(BusinessCode.evaluation_method_is_not_valid);
                }
                builder = EvaluationType.builder()
                        .companyId(companyId)
                        .evaluationFormId(command.getEvaluationFormId())
                        .isForBidding(command.isForBidding())
                        .isChange(command.isChange())
                        .evaluationMethod(command.getEvaluationMethod())
                        .score(command.getScore())
                        .minScore(command.getMinScore())
                        .percentageScorePrice(command.getPercentageScorePrice())
                        .percentageScoreTech(command.getPercentageScoreTech())
                        .evaluationId(command.getEvaluationId())
                        .evaluationName(command.getEvaluationName())
                        .evaluationCode(command.getEvaluationCode())
                        .totalScore(command.getTotalScore())
                        .number(command.getNumber())
                        .maximumScore(command.getMaximumScore())
                        .minimumScore(command.getMinimumScore())
                        .createBy(actorId)
                        .build();
            } else if (CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGTC.getValue())) {
//                if (!(CompareUtil.compare(command.getEvaluationMethod(), "LOWEST_PRICE")
//                        || CompareUtil.compare(command.getEvaluationMethod(), "EVALUATION_PRICE")
//                        || CompareUtil.compare(command.getEvaluationMethod(), "COMBINATION_TECH_PRICE"))){
//                    throw new BusinessException(BusinessCode.evaluation_method_is_not_valid);
//                }
                builder = EvaluationType.builder()
                        .companyId(companyId)
                        .evaluationFormId(command.getEvaluationFormId())
                        .isForBidding(command.isForBidding())
                        .isChange(command.isChange())
                        .evaluationMethod(command.getEvaluationMethod())
                        .evaluationId(command.getEvaluationId())
                        .evaluationName(command.getEvaluationName())
                        .evaluationCode(command.getEvaluationCode())
                        .percentageScorePrice(command.getPercentageScorePrice())
                        .percentageScoreTech(command.getPercentageScoreTech())
                        .number(command.getNumber())
                        .createBy(actorId)
                        .build();
            } else if (CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.KTTHL.getValue())) {
                builder = EvaluationType.builder()
                        .companyId(companyId)
                        .evaluationFormId(command.getEvaluationFormId())
                        .isForBidding(command.isForBidding())
                        .isChange(command.isChange())
                        .evaluationMethod(command.getEvaluationMethod())
                        .evaluationId(command.getEvaluationId())
                        .evaluationName(command.getEvaluationName())
                        .evaluationCode(command.getEvaluationCode())
                        .number(command.getNumber())
                        .createBy(actorId)
                        .build();
            } else if (CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.KTTHLCHSDXKT.getValue())) {
                builder = EvaluationType.builder()
                        .companyId(companyId)
                        .evaluationFormId(command.getEvaluationFormId())
                        .isForBidding(command.isForBidding())
                        .isChange(command.isChange())
                        .evaluationMethod(command.getEvaluationMethod())
                        .evaluationId(command.getEvaluationId())
                        .evaluationName(command.getEvaluationName())
                        .evaluationCode(command.getEvaluationCode())
                        .number(command.getNumber())
                        .createBy(actorId)
                        .build();
            } else if (CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.KTTHLCHSDXTC.getValue())) {
                builder = EvaluationType.builder()
                        .companyId(companyId)
                        .evaluationFormId(command.getEvaluationFormId())
                        .isForBidding(command.isForBidding())
                        .isChange(command.isChange())
                        .evaluationMethod(command.getEvaluationMethod())
                        .evaluationId(command.getEvaluationId())
                        .evaluationName(command.getEvaluationName())
                        .evaluationCode(command.getEvaluationCode())
                        .number(command.getNumber())
                        .createBy(actorId)
                        .build();
            } else if (CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGTCHLCNTVHSDX.getValue())) {
                builder = EvaluationType.builder()
                        .companyId(companyId)
                        .evaluationFormId(command.getEvaluationFormId())
                        .isForBidding(command.isForBidding())
                        .isChange(command.isChange())
                        .evaluationMethod(command.getEvaluationMethod())
                        .evaluationId(command.getEvaluationId())
                        .evaluationName(command.getEvaluationName())
                        .evaluationCode(command.getEvaluationCode())
                        .number(command.getNumber())
                        .createBy(actorId)
                        .build();
            } else if (CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGTHL.getValue())) {
                builder = EvaluationType.builder()
                        .companyId(companyId)
                        .evaluationFormId(command.getEvaluationFormId())
                        .isForBidding(command.isForBidding())
                        .isChange(command.isChange())
                        .evaluationMethod(command.getEvaluationMethod())
                        .evaluationId(command.getEvaluationId())
                        .evaluationName(command.getEvaluationName())
                        .evaluationCode(command.getEvaluationCode())
                        .number(command.getNumber())
                        .createBy(actorId)
                        .build();
            } else
                throw new BusinessException(BusinessCode.evaluation_type_is_not_valid);
        } else {
            builder = EvaluationType.builder()
                    .companyId(companyId)
                    .evaluationFormId(command.getEvaluationFormId())
                    .isForBidding(command.isForBidding())
                    .isChange(command.isChange())
                    .evaluationMethod(command.getEvaluationMethod())
                    .evaluationId(command.getEvaluationId())
                    .evaluationName(command.getEvaluationName())
                    .evaluationCode(command.getEvaluationCode())
                    .percentageScorePrice(command.getPercentageScorePrice())
                    .percentageScoreTech(command.getPercentageScoreTech())
                    .minScore(command.getMinScore())
                    .totalScore(command.getTotalScore())
                    .score(command.getScore())
                    .number(command.getNumber())
                    .maximumScore(command.getMaximumScore())
                    .minimumScore(command.getMinimumScore())
                    .createBy(actorId)
                    .build();
        }

        return MapperUtils.map(evaluationTypeRepository.save(builder), EvaluationTypeDto.class);
    }

    private EvaluationTypeDto update(String actorId, EvaluationTypeCreateCommand command, EvaluationType evaluationType) {
        if (command.isForBidding()) {
            if (CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGTHLHSDT.getValue()) ||
                    CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGTHLHSDXKT.getValue()) ||
                    CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGTHLHSDXTC.getValue())) {
                if (!CompareUtil.compare(command.getEvaluationMethod(), "PASS_OR_FAIL")) {
                    throw new BusinessException(BusinessCode.evaluation_method_is_not_valid);
                }
                evaluationType.setNumber(command.getNumber());
                evaluationType.setForBidding(command.isForBidding());
                evaluationType.setEvaluationMethod(command.getEvaluationMethod());
            } else if (CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGTHLNLKN.getValue()) ||
                    CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGNTPDB.getValue())) {
                if (!CompareUtil.compare(command.getEvaluationMethod(), "PASS_OR_FAIL")) {
                    throw new BusinessException(BusinessCode.evaluation_method_is_not_valid);
                }
                evaluationType.setNumber(command.getNumber());
                evaluationType.setForBidding(command.isForBidding());
                evaluationType.setIsChange(command.isChange());
                evaluationType.setEvaluationMethod(command.getEvaluationMethod());
                evaluationType.setAverageAnnualRevenue(command.getAverageAnnualRevenue());
                evaluationType.setSameContractAmount(command.getSameContractAmount());
                evaluationType.setFinancialResourceAmount(command.getFinancialResourceAmount());

            } else if (CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGNSCC.getValue())) {
                if (!CompareUtil.compare(command.getEvaluationMethod(), "PASS_OR_FAIL")) {
                    throw new BusinessException(BusinessCode.evaluation_method_is_not_valid);
                }
                evaluationType.setNumber(command.getNumber());
                evaluationType.setForBidding(command.isForBidding());
                evaluationType.setIsChange(command.isChange());
                evaluationType.setEvaluationMethod(command.getEvaluationMethod());
            } else if (CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGKT.getValue()) ||
                    CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGKTDVPAKTTT.getValue())) {
                if (!(CompareUtil.compare(command.getEvaluationMethod(), "PASS_OR_FAIL")
                        || CompareUtil.compare(command.getEvaluationMethod(), "MARK")
                        || CompareUtil.compare(command.getEvaluationMethod(), "COMBINE"))) {
                    throw new BusinessException(BusinessCode.evaluation_method_is_not_valid);
                }
                evaluationType.setNumber(command.getNumber());
                evaluationType.setForBidding(command.isForBidding());
                evaluationType.setIsChange(command.isChange());
                evaluationType.setEvaluationMethod(command.getEvaluationMethod());
                evaluationType.setScore(command.getScore());
                evaluationType.setMinScore(command.getMinScore());
                evaluationType.setMaximumScore(command.getMaximumScore());
                evaluationType.setMinimumScore(command.getMinimumScore());
                evaluationType.setPercentageScoreTech(command.getPercentageScoreTech());
                evaluationType.setPercentageScorePrice(command.getPercentageScorePrice());
                evaluationType.setTotalScore(command.getTotalScore());
            } else if (CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGTC.getValue())) {
                evaluationType.setNumber(command.getNumber());
                evaluationType.setForBidding(command.isForBidding());
                evaluationType.setIsChange(command.isChange());
                evaluationType.setEvaluationMethod(command.getEvaluationMethod());
                evaluationType.setPercentageScoreTech(command.getPercentageScoreTech());
                evaluationType.setPercentageScorePrice(command.getPercentageScorePrice());
            } else if (CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.KTTHL.getValue())) {
                // no update
            } else if (CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.KTTHLCHSDXKT.getValue())) {
                // no update
            } else if (CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.KTTHLCHSDXTC.getValue())) {
                // no updates
            } else if (CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGTCHLCNTVHSDX.getValue())) {
                //   no update
            } else if (CompareUtil.compare(command.getEvaluationCode(), EvaluationEnum.DGTHL.getValue())) {
                // no update
            }
        } else {
            evaluationType.setNumber(command.getNumber());
            evaluationType.setEvaluationFormId(command.getEvaluationFormId());
            evaluationType.setForBidding(command.isForBidding());
            evaluationType.setIsChange(command.isChange());
            evaluationType.setEvaluationMethod(command.getEvaluationMethod());
            evaluationType.setEvaluationId(command.getEvaluationId());
            evaluationType.setEvaluationCode(command.getEvaluationCode());
            evaluationType.setEvaluationName(command.getEvaluationName());
            evaluationType.setPercentageScorePrice(command.getPercentageScorePrice());
            evaluationType.setPercentageScoreTech(command.getPercentageScoreTech());
            evaluationType.setMinScore(command.getMinScore());
            evaluationType.setMaximumScore(command.getMaximumScore());
            evaluationType.setMinimumScore(command.getMinimumScore());
            evaluationType.setTotalScore(command.getTotalScore());
            evaluationType.setScore(command.getScore());
        }


        evaluationTypeRepository.save(evaluationType);
        EvaluationTypeDto result = MapperUtils.map(evaluationType, EvaluationTypeDto.class);
        result.setIsChange(evaluationType.getIsChange());
        return result;
    }

    private Map<String, Object> formatCurrencyInCriteria(BigDecimal averageAnnualRevenue, BigDecimal financialResource,
                                                         BigDecimal sameContractPrice, String currencyCode) {
        try {
            Map<String, Object> map = new HashMap<>();
            BigDecimal evaluationAnnualRevenue = averageAnnualRevenue == null
                    ? BigDecimal.ZERO :
                    averageAnnualRevenue;
            BigDecimal financialResourceAmount = financialResource == null ?
                    BigDecimal.ZERO :
                    financialResource;
            BigDecimal sameContractAmount = sameContractPrice == null ?
                    BigDecimal.ZERO :
                    sameContractPrice;

            String evaluationAnnualRevenueInVie = NumToViet.num2String(Long.valueOf(new DecimalFormat("#").format(evaluationAnnualRevenue)));
            String financialResourceAmountInVie = NumToViet.num2String(Long.valueOf(new DecimalFormat("#").format(financialResourceAmount)));
            String sameContractAmountInVie = NumToViet.num2String(Long.valueOf(new DecimalFormat("#").format(sameContractAmount)));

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
            return map;
        } catch (Exception exception) {
            throw new BusinessException("Error in format currency " + exception.getMessage());
        }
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
