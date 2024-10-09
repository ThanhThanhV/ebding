package com.xdp.service;

import com.xdp.command.RfqItemCreateCommand;
import com.xdp.command.VendorRfqUpdateCommand;
import com.xdp.dto.RequestForQuotationItemDto;
import com.xdp.lib.exceptions.BusinessException;

import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.RequestForQuotationItem;
import com.xdp.repository.RequestForQuotationItemRepository;
import com.xdp.utils.DateFormatter;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.Valid;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RequestForQuotationItemService  {
    private static final Logger LOGGER = LoggerFactory.getLogger(RequestForQuotationItemService.class);
    private final RequestForQuotationItemRepository requestForQuotationItemRepository;

    //@Transactional(readOnly = true)
    public Page<RequestForQuotationItemDto> filterByRFQ(Long companyId, String rfqNumber, Pageable pageable){
        Page<RequestForQuotationItem> page = requestForQuotationItemRepository.findByRfqNumber(rfqNumber, pageable);
        List<RequestForQuotationItemDto> dtos = MapperUtils.map(page.getContent(), RequestForQuotationItemDto.class);
        return new PageImpl(dtos, pageable, page.getTotalElements());
    }

    public List<RequestForQuotationItemDto> listByBiddingPackageAndListMaterial(Long companyId, String bpId, List<String> materialCodes){
        List<RequestForQuotationItem> items = requestForQuotationItemRepository.findByCompanyIdAndBiddingPackageIdAndMaterialCodeInAndStatus(
                companyId, bpId, materialCodes, Constants.ENTITY_ACTIVE);
        return MapperUtils.map(items, RequestForQuotationItemDto.class);
    }

    @Transactional
    public List<RequestForQuotationItemDto> create(Long companyId, String actor, String rfqNumber, List<RfqItemCreateCommand> itemCreateCommands){
        List<RequestForQuotationItem> items = requestForQuotationItemRepository.saveAll(build(companyId, actor, rfqNumber, itemCreateCommands));
        return MapperUtils.map(items, RequestForQuotationItemDto.class);
    }

    @Transactional
    public void updateQuotation(Long companyId, String actor, String rfqNumber, String prNumber,
                                List<VendorRfqUpdateCommand.VendorRfqItemUpdateCommand> itemUpdateCommands) {
        LOGGER.info("Update quotation for rfq '{}' of purchase requisition '{}' in company '{}' by vendor",
                rfqNumber, prNumber, companyId);
        try{
            List<String> rfqItemNumbers = itemUpdateCommands.stream()
                    .map(VendorRfqUpdateCommand.VendorRfqItemUpdateCommand::getItemNumber)
                    .collect(Collectors.toList());
            List<RequestForQuotationItem> rfqItems = requestForQuotationItemRepository.findByRfqNumberAndPrNumberAndItemNumberIn
                    (rfqNumber, prNumber, rfqItemNumbers);
            if(rfqItems.isEmpty()){
                throw new BusinessException("rfq_item_empty");
            }
            Date now = Date.from(Instant.now());
            List<RequestForQuotationItem> result = new ArrayList<>();
            for(RequestForQuotationItem item : rfqItems){
                for(VendorRfqUpdateCommand.VendorRfqItemUpdateCommand command : itemUpdateCommands){
                    if(item.getItemNumber().equals(command.getItemNumber())){
                        item.setNetPrice(command.getNetPrice());
                        item.setNetTotalAmount(command.getNetTotalAmount());
                        item.setPlannedDeliveryTime(DateFormatter.formatDate(command.getPlannedDeliveryTime()));
                        item.setRemark(command.getRemark());
                        item.setTaxPercent(command.getTaxPercent());
                        item.setUpdateBy(actor);
                        item.setModifiedDate(now);
                        result.add(item);
                    }
                }
            }
            requestForQuotationItemRepository.saveAll(result);
        } catch (Exception ex) {
            throw new BusinessException(ex.getMessage());
        }
    }

    private List<RequestForQuotationItem> build(Long companyId, String actor, String rfqNumber, @Valid List<RfqItemCreateCommand> itemCreateCommands){
        Date now = Date.from(Instant.now());
        List<String> distinctRfqItemNumbers = itemCreateCommands
                .stream()
                .map(RfqItemCreateCommand::getItemNumber)
                .distinct().collect(Collectors.toList());
        List<RfqItemCreateCommand> result = new ArrayList<>();
        for (String itemNumber : distinctRfqItemNumbers) {
            RfqItemCreateCommand item = itemCreateCommands
                    .stream()
                    .filter(o -> o.getItemNumber().equals(itemNumber))
                    .findFirst()
                    .get();
            result.add(item);
        }
        List<RequestForQuotationItem> items = result.stream().map(item ->
                RequestForQuotationItem.builder()
                        .companyId(companyId)
                        .prNumber(item.getPrNumber())
                        .rfqNumber(rfqNumber)
                        .itemNumber(item.getItemNumber())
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
                        .netTotalAmount(item.getNetTotalAmount())
                        .serialNumber(item.getSerialNumber())
                        .oem(item.getOem())
                        .createBy(actor)
                        .createDate(now)
                        .build()
                ).collect(Collectors.toList());
        return items;
    }
}
