package com.xdp.service;

import com.xdp.command.BiddingPackageCreateCommand;
import com.xdp.dto.BiddingPackageCreateDto;
import com.xdp.dto.BiddingPackageDto;
import com.xdp.event.BiddingPackageCreateEvent;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingPackage;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.utils.enums.BiddingPackageEnum;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BiddingPackageService implements Loggable {
    private final BiddingPackageRepository biddingPackageRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Transactional(readOnly = true)
    public Page<BiddingPackageDto> filter(Long companyId, String query, List<String> state, List<String> biddingType,
                                          List<String> vendorSelectionMethod,
                                          List<String> contractType, List<String> biddingPackageType, Pageable pageable){
        if(StringUtils.isEmpty(query)){
            query = "#";
        }
        if(state == null || state.isEmpty()){
            state = null;
        }
        if(biddingType == null || biddingType.isEmpty()){
            biddingType = null;
        }
        if(vendorSelectionMethod == null || vendorSelectionMethod.isEmpty()){
            vendorSelectionMethod = null;
        }
        if(contractType == null || contractType.isEmpty()){
            contractType = null;
        }
        if(biddingPackageType == null || biddingPackageType.isEmpty()){
            biddingPackageType = null;
        }
        Page<BiddingPackage> pagedBiddingPackage = biddingPackageRepository.filter
                (companyId, query, state, biddingType, vendorSelectionMethod, contractType, biddingPackageType, pageable);
        List<BiddingPackageDto> content = MapperUtils.map(pagedBiddingPackage.getContent(), BiddingPackageDto.class);
        return new PageImpl<>(content, pageable, pagedBiddingPackage.getTotalElements());
    }

    @Transactional(readOnly = true)
    public BiddingPackageDto findOne(Long companyId, String code){
        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCompanyIdAndCode(companyId, code);
        if(biddingPackageOptional.isEmpty()){
            throw new BusinessException("bidding_package_not_found");
        }
        return MapperUtils.map(biddingPackageOptional.get(), BiddingPackageDto.class);
    }

    @Transactional
    public BiddingPackageDto create(Long companyId, String actor, BiddingPackageCreateCommand createCommand){
        BiddingPackage command = build(companyId, actor, createCommand);
        BiddingPackage biddingPackage = biddingPackageRepository.save(command);

//      create bidding package item
        BiddingPackageCreateDto createDto  = BiddingPackageCreateDto.builder()
                .actor(actor)
                .items(createCommand.getItems())
                .biddingPackageCode(biddingPackage.getCode())
                .build();
        applicationEventPublisher.publishEvent(new BiddingPackageCreateEvent(companyId, createDto));
        return MapperUtils.map(biddingPackage, BiddingPackageDto.class);
    }

    private BiddingPackage build(Long companyId, String actor, BiddingPackageCreateCommand createCommand){
        return BiddingPackage.builder()
                .companyId(companyId)
                .code(generateCode())
                .name(createCommand.getName())
                .biddingType(createCommand.getBiddingType())
                .vendorSelectionMethod(createCommand.getVendorSelectionMethod())
                .biddingPackageType(createCommand.getBiddingPackageType())
                .totalAmount(createCommand.getTotalAmount())
                .totalAmountInWord(createCommand.getTotalAmountInWord())
                .estimatedCost(createCommand.getEstimatedCost())
                .estimatedCostInWord(createCommand.getEstimatedCostInWord())
                .taxAmount(createCommand.getTaxAmount())
                .state(BiddingPackageEnum.PENDING.getValue())
                .prNumbers(createCommand.getPrNumbers())
                .currencyCode(createCommand.getCurrencyCode())
                .executionTerm(createCommand.getExecutionTerm())
                .executionTimeUnit(createCommand.getExecutionTimeUnit())
                .warrantyTerm(createCommand.getWarrantyTerm())
                .warrantyTimeUnit(createCommand.getWarrantyTimeUnit())
                .deliverTerm(createCommand.getDeliverTerm())
                .deliverTimeUnit(createCommand.getDeliverTimeUnit())
                .fundResource(createCommand.getFundResource())
                .contractType(createCommand.getContractType())
                .createBy(actor)
                .updateBy(actor)
                .build();
    }

    private String generateCode(){
        Date now = Date.from(Instant.now());
        return "GT-"+  now.getTime();
    }
}
