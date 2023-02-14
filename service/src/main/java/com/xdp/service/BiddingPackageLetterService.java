package com.xdp.service;

import com.xdp.command.BpLetterCreateUpdateCommand;
import com.xdp.command.BpLetterCriteria;
import com.xdp.dto.BiddingPackageLetterDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingPackageLetter;
import com.xdp.repository.BiddingPackageLetterRepository;
import com.xdp.utils.DateFormatter;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.BpLetterStateEnum;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.time.Instant;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BiddingPackageLetterService {

    private final BiddingPackageLetterRepository biddingPackageLetterRepository;

    @Transactional(readOnly = true)
    public Page<BiddingPackageLetterDto> filter(Long companyId, String userId, BpLetterCriteria criteria, Pageable pageable) throws ParseException {
        Page<BiddingPackageLetter> paged;
        List<BiddingPackageLetterDto> dto;
        if (criteria == null) {
            paged = biddingPackageLetterRepository.filter
                    (companyId, null, null, null, null, null, null, pageable);
            dto = MapperUtils.map(paged.getContent(), BiddingPackageLetterDto.class);
            return new PageImpl<>(dto, pageable, paged.getTotalElements());
        }

        if (StringUtils.isEmpty(criteria.getQuery())) {
            criteria.setQuery(null);
        }

        if (criteria.getBiddingPackageCodes() == null || criteria.getBiddingPackageCodes().isEmpty()) {
            criteria.setBiddingPackageCodes(null);
        }

        if (criteria.getStates() == null || criteria.getStates().isEmpty()) {
            criteria.setStates(null);
        }

        if (criteria.getTypes() == null || criteria.getTypes().isEmpty()) {
            criteria.setTypes(null);
        }

        Date fromDate = null;
        Date toDate = null;

        if (!StringUtils.isEmpty(criteria.getFromDate())) {
            fromDate = DateFormatter.formatDate(criteria.getFromDate());
        }

        if (!StringUtils.isEmpty(criteria.getToDate())) {
            toDate = DateFormatter.formatDate(criteria.getToDate());
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(toDate);
            calendar.add(Calendar.DATE, 1);
            toDate = calendar.getTime();
        }
        paged = biddingPackageLetterRepository.filter(companyId, criteria.getQuery(),
                criteria.getBiddingPackageCodes(), criteria.getStates(), criteria.getTypes(),
                fromDate, toDate, pageable);
        dto = MapperUtils.map(paged.getContent(), BiddingPackageLetterDto.class);
        return new PageImpl<>(dto, pageable, paged.getTotalElements());
    }

    @Transactional(readOnly = true)
    public BiddingPackageLetterDto findOne(Long companyId, String userId, String id) {
        Optional<BiddingPackageLetter> biddingPackageLetterOptional = biddingPackageLetterRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if (biddingPackageLetterOptional.isEmpty()) {
            throw new BusinessException("bidding_package_letter_not_found");
        }
        return MapperUtils.map(biddingPackageLetterOptional.get(), BiddingPackageLetterDto.class);
    }

    @Transactional
    public BiddingPackageLetterDto create(Long companyId, String userId, BpLetterCreateUpdateCommand command) {
        BiddingPackageLetter biddingPackageLetter = new BiddingPackageLetter();
        if(Constants.TENDER_INVITATION_LETTER.equals(command.getType())){
            biddingPackageLetter = createTenderInvitationLetter(companyId, userId, command);
        }
//        TODO 2 other cases need to resolve
        return MapperUtils.map(biddingPackageLetter, BiddingPackageLetterDto.class);
    }

    @Transactional
    public BiddingPackageLetterDto update(Long companyId, String userId, BpLetterCreateUpdateCommand command, String id){
        Optional<BiddingPackageLetter> biddingPackageLetterOptional =
                biddingPackageLetterRepository.findByCompanyIdAndIdAndStatus(companyId, id, Constants.ENTITY_ACTIVE);
        if(biddingPackageLetterOptional.isEmpty()){
            throw new BusinessException("bp_letter_not_found");
        }
        BiddingPackageLetter bpLetter = biddingPackageLetterOptional.get();
        List<String> validBpLetterStates = List.of(BpLetterStateEnum.NEW.getValue(), BpLetterStateEnum.REJECTED.getValue(),
                BpLetterStateEnum.RECALL.getValue());
        if(!validBpLetterStates.contains(bpLetter.getState())){
            throw new BusinessException("bp_letter_has_invalid_state");
        }

        BiddingPackageLetter savedBpLetter = process(userId, command, bpLetter);
        return MapperUtils.map(savedBpLetter, BiddingPackageLetterDto.class);
    }

    private BiddingPackageLetter createTenderInvitationLetter(Long companyId, String userId,
                                                              BpLetterCreateUpdateCommand command) {
        boolean isExists = biddingPackageLetterRepository.existsByCompanyIdAndBiddingPackageCodeAndStatusAndStateNotAndType
                (companyId, command.getBiddingPackageCode(), Constants.ENTITY_ACTIVE, BpLetterStateEnum.CANCELED.getValue(), command.getType());
        if (isExists) {
            throw new BusinessException("bp_have_tender_invitation_letter");
        }
        return build(companyId, userId, command);
    }

    private BiddingPackageLetter process(String userId, BpLetterCreateUpdateCommand command,
                                        BiddingPackageLetter bpLetter){
        bpLetter.setDescription(command.getDescription());
        bpLetter.setBiddingPackageCode(command.getBiddingPackageCode());
        bpLetter.setBiddingPackageName(command.getBiddingPackageName());
        bpLetter.setClosedBiddingDate(command.getClosedBiddingDate());
        bpLetter.setNewCloseBiddingDate(command.getNewCloseBiddingDate());
        bpLetter.setOpenedBiddingDate(command.getOpenedBiddingDate());
        bpLetter.setNewOpenedBiddingDate(command.getNewOpenedBiddingDate());
        bpLetter.setBidCoverValue(command.getBidCoverValue());
        bpLetter.setBidCoverUnit(command.getBidCoverUnit());
        bpLetter.setRecipient(command.getRecipient());
        bpLetter.setEffectiveBiddingDocumentTime(command.getEffectiveBiddingDocumentTime());
        bpLetter.setEffectiveBiddingDocumentUnit(command.getEffectiveBiddingDocumentUnit());
        bpLetter.setNewEffectiveBiddingDocumentTime(command.getNewEffectiveBiddingDocumentTime());
        bpLetter.setNewEffectiveBiddingDocumentUnit(command.getNewEffectiveBiddingDocumentUnit());
        bpLetter.setBidEffectiveCoverTime(command.getBidEffectiveCoverTime());
        bpLetter.setBidEffectiveCoverUnit(command.getBidEffectiveCoverUnit());
        bpLetter.setNewBidEffectiveCoverTime(command.getNewBidEffectiveCoverTime());
        bpLetter.setNewBidEffectiveCoverUnit(command.getNewBidEffectiveCoverUnit());
        bpLetter.setCurrencyCode(command.getCurrencyCode());
        bpLetter.setBuyerUnit(command.getBuyerUnit());
        bpLetter.setBuyerUnit(command.getBuyerUnit());
        bpLetter.setModifiedDate(Date.from(Instant.now()));
        bpLetter.setUpdateBy(userId);
        return biddingPackageLetterRepository.save(bpLetter);
    }

    private BiddingPackageLetter build(Long companyId, String userId, BpLetterCreateUpdateCommand command) {
        BiddingPackageLetter biddingPackageLetter = BiddingPackageLetter.builder()
                .companyId(companyId)
                .code(generateCode(command.getType()))
                .description(command.getDescription())
                .biddingPackageCode(command.getBiddingPackageCode())
                .biddingPackageName(command.getBiddingPackageName())
                .closedBiddingDate(command.getClosedBiddingDate())
                .newCloseBiddingDate(command.getNewCloseBiddingDate())
                .openedBiddingDate(command.getOpenedBiddingDate())
                .newOpenedBiddingDate(command.getNewOpenedBiddingDate())
                .bidCoverValue(command.getBidCoverValue())
                .bidCoverUnit(command.getBidCoverUnit())
                .recipient(command.getRecipient())
                .effectiveBiddingDocumentTime(command.getEffectiveBiddingDocumentTime())
                .effectiveBiddingDocumentUnit(command.getEffectiveBiddingDocumentUnit())
                .newEffectiveBiddingDocumentTime(command.getNewEffectiveBiddingDocumentTime())
                .newEffectiveBiddingDocumentUnit(command.getNewEffectiveBiddingDocumentUnit())
                .bidEffectiveCoverTime(command.getBidEffectiveCoverTime())
                .bidEffectiveCoverUnit(command.getBidEffectiveCoverUnit())
                .newEffectiveBiddingDocumentTime(command.getNewEffectiveBiddingDocumentTime())
                .newEffectiveBiddingDocumentUnit(command.getNewEffectiveBiddingDocumentUnit())
                .currencyCode(command.getCurrencyCode())
                .buyerUnit(command.getBuyerUnit())
                .remark(command.getRemark())
                .type(command.getType())
                .createBy(userId)
                .state(BpLetterStateEnum.NEW.getValue())
                .build();
        return biddingPackageLetterRepository.save(biddingPackageLetter);
    }

    private String generateCode(@NonNull String type) {
        Date now = Date.from(Instant.now());
        String code;
        switch (type) {
            case Constants.TENDER_INVITATION_LETTER:
                code = Constants.CVMT + "_" + now.getTime();
                break;
            case Constants.EXTENSION_LETTER:
                code = Constants.CVGH + "_" + now.getTime();
                break;
            case Constants.PRICE_OFFER_LETTER:
                code = Constants.CVCG + "_" + now.getTime();
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + type);
        }
        return code;
    }
}
