package com.xdp.service;

import com.xdp.command.RfqItemCreateCommand;
import com.xdp.dto.RequestForQuotationItemDto;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.RequestForQuotationItem;
import com.xdp.repository.RequestForQuotationItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RequestForQuotationItemService {
    private final RequestForQuotationItemRepository requestForQuotationItemRepository;

    @Transactional(readOnly = true)
    public Page<RequestForQuotationItemDto> filterByRFQ(Long companyId, String rfqNumber, Pageable pageable){
        Page<RequestForQuotationItem> page = requestForQuotationItemRepository.findByCompanyIdAndRfqNumber(companyId, rfqNumber, pageable);
        List<RequestForQuotationItemDto> dtos = MapperUtils.map(page.getContent(), RequestForQuotationItemDto.class);
        return new PageImpl(dtos, pageable, page.getTotalElements());
    }

    @Transactional
    public List<RequestForQuotationItemDto> create(Long companyId, String actor, List<RfqItemCreateCommand> itemCreateCommands){
        List<RequestForQuotationItem> items = requestForQuotationItemRepository.saveAll(build(companyId, actor, itemCreateCommands));
        return MapperUtils.map(items, RequestForQuotationItemDto.class);
    }

    private List<RequestForQuotationItem> build(Long companyId, String actor, List<RfqItemCreateCommand> itemCreateCommands){
        Date now = Date.from(Instant.now());
        List<RequestForQuotationItem> items = itemCreateCommands.stream().map(item ->
                RequestForQuotationItem.builder()
                        .companyId(companyId)
                        .prNumber(item.getPrNumber())
                        .rfqNumber(item.getRfqNumber())
                        .materialCode(item.getMaterialCode())
                        .name(item.getName())
                        .description(item.getDescription())
                        .remark(item.getRemark())
                        .plannedDeliveryTime(item.getPlannedDeliveryTime())
                        .quantity(item.getQuantity())
                        .unit(item.getUnit())
                        .netPrice(item.getNetPrice())
                        .perUnit(item.getPerUnit())
                        .currencyCode(item.getCurrencyCode())
                        .otherCost(item.getOtherCost())
                        .netTotalAmount(item.getNetTotalAmount())
                        .totalAmount(item.getTotalAmount())
                        .totalAmountInWord(item.getTotalAmountInWord())
                        .serialNumber(item.getSerialNumber())
                        .oem(item.getOem())
                        .createBy(actor)
                        .createDate(now)
                        .build()
                ).collect(Collectors.toList());
        return items;
    }
}
