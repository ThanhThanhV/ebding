package com.xdp.service;

import com.xdp.command.PRItemCreateCommand;
import com.xdp.dto.PurchaseRequisitionItemDto;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.PurchaseRequisition;
import com.xdp.model.PurchaseRequisitionItem;
import com.xdp.repository.PurchaseRequisitionItemRepository;
import com.xdp.repository.PurchaseRequisitionRepository;
import com.xdp.utils.enums.TaxCodeHeaderEnum;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseRequisitionItemService implements Loggable {
    private final PurchaseRequisitionItemRepository purchaseRequisitionItemRepository;
    private final PurchaseRequisitionRepository purchaseRequisitionRepository;

    @Transactional(readOnly = true)
    public Page<PurchaseRequisitionItemDto> findByIdOfPurchaseRequisition(Long companyId, String purchaseRequisitionId, Pageable pageable){
        Page<PurchaseRequisitionItem> page = purchaseRequisitionItemRepository.findByCompanyIdAndPurchaseRequisitionId
                (companyId, purchaseRequisitionId, pageable);
        List<PurchaseRequisitionItemDto> dtos = MapperUtils.map(page.getContent(), PurchaseRequisitionItemDto.class);
        return new PageImpl<>(dtos, pageable, page.getTotalElements());
    }

    @Transactional
    public void createOrUpdate(Long companyId, String actor, String purchaseRequisitionId,
                               List<PRItemCreateCommand> prItemCreateCommands, String currencyCode, BigDecimal prTaxPercent) {
        getLogger().info("Create or update pr item in pr id '{}' in company '{}'",
                purchaseRequisitionId, companyId);
        process(companyId, actor, purchaseRequisitionId, prItemCreateCommands, currencyCode, prTaxPercent);
    }

    @Transactional(readOnly = true)
    public Page<PurchaseRequisitionItemDto> filterAvailablePrItems(Long companyId, Set<String> prIds, Pageable pageable){
        List<PurchaseRequisition> purchaseRequisitions = purchaseRequisitionRepository.findByCompanyIdAndIdIn(companyId, prIds);

        Set<String> prNumbers = purchaseRequisitions.stream().map(PurchaseRequisition::getPrNumber).collect(Collectors.toSet());
        Page<PurchaseRequisitionItem> page = purchaseRequisitionItemRepository.findAvailablePrItem(companyId, prNumbers, pageable);

        List<PurchaseRequisitionItemDto> prItemDtos = MapperUtils.map(page.getContent(), PurchaseRequisitionItemDto.class);
        return new PageImpl<>(prItemDtos, pageable, page.getTotalElements());
    }

    private void process(Long companyId, String actor, String purchaseRequisitionId,
                         List<PRItemCreateCommand> prItemCreateCommands, String currencyCode, BigDecimal prTaxPercent) {
        Date now = Date.from(Instant.now());
        List<String> distinctPrItemNumbers = prItemCreateCommands
                .stream()
                .map(PRItemCreateCommand::getItemNumber)
                .distinct()
                .collect(Collectors.toList());
        List<PRItemCreateCommand> result = new ArrayList<>();
        for (String itemNumber : distinctPrItemNumbers) {
            PRItemCreateCommand item = prItemCreateCommands
                    .stream()
                    .filter(o -> o.getItemNumber().equals(itemNumber))
                    .findFirst()
                    .get();
            result.add(item);
        }
//        TODO confirm if pr items have deleted in SAP whether  pr items have deleted in BSR
        List<PurchaseRequisitionItem> existPRItem = purchaseRequisitionItemRepository.findByCompanyIdAndPurchaseRequisitionIdAndItemNumberIn
                (companyId, purchaseRequisitionId, distinctPrItemNumbers);
        if (existPRItem.size() > 0) {
            List<String> existPrItemNumbers = existPRItem.stream()
                    .map(PurchaseRequisitionItem::getItemNumber)
                    .collect(Collectors.toList());
//            update pr item
            List<PRItemCreateCommand> existPrItemCommand = result
                    .stream()
                    .filter(o -> existPrItemNumbers.contains(o.getItemNumber()))
                    .collect(Collectors.toList());
            result.removeAll(existPrItemCommand);

//            update pr item
            updatePrItems(existPrItemCommand, existPRItem, actor, now, currencyCode, prTaxPercent);
        }

//        create new pr item
        createPrItems(companyId, result, purchaseRequisitionId, actor, now, currencyCode, prTaxPercent);
    }

    private List<PurchaseRequisitionItem> createPrItems(Long companyId, List<PRItemCreateCommand> itemCreateCommands,
                                                        String purchaseRequisitionId, String actor, Date now,
                                                        String currencyCode, BigDecimal prTaxPercent) {
        List<PurchaseRequisitionItem> listPRItems = itemCreateCommands.stream().map(item -> {
//            calculate amount
//                    TODO refactor code
//            if(!StringUtils.isEmpty(item.getTaxAmount())){
//                taxAmount = TaxCodeHeaderEnum.valueOf(item.getTaxAmount()).getTaxPercent();
//            }
            BigDecimal taxAmount = null;
            if(StringUtils.isEmpty(item.getTaxAmount())){
                taxAmount = prTaxPercent;
            }

//            TODO set price per by command unit after finishing cost estimate
            BigDecimal preTaxAmount = null;
            BigDecimal totalAmount = null;
            BigDecimal pricePerUnit = null;
            if(item.getValuationPrice() != null && item.getPerUnit() != null){
                pricePerUnit = item.getValuationPrice().divide(item.getPerUnit());
            }
            if(item.getValuationPrice() != null && item.getQuantity() != null && item.getPerUnit() != null){
                preTaxAmount = item.getValuationPrice().divide(item.getPerUnit()).multiply(item.getQuantity());
            }
            if(preTaxAmount != null && taxAmount != null){
                BigDecimal taxPrice = preTaxAmount.multiply(taxAmount).divide(BigDecimal.valueOf(100));
                totalAmount = preTaxAmount.add(taxPrice);
            }

            return PurchaseRequisitionItem.builder()
                    .companyId(companyId)
                    .purchaseRequisitionId(purchaseRequisitionId)
                    .itemNumber(item.getItemNumber())
                    .materialCode(item.getMaterialCode())
                    .materialName(item.getMaterialName())
                    .partNumber(item.getPartNumber())
                    .currencyCode(currencyCode)
                    .manufacturer(item.getManufacturer())
                    .equivalentManufacturer(item.getEquivalentManufacturer())
                    .valuationPrice(item.getValuationPrice())
                    .specifications(item.getSpecifications())
                    .quantity(item.getQuantity())
                    .taxAmount(taxAmount)
                    .purpose(item.getPurpose())
                    .unit(item.getUnit())
                    .perUnit(item.getPerUnit())
                    .preTaxAmount(preTaxAmount)
                    .totalAmount(totalAmount)
                    .remark(item.getRemark())
                    .pricePerUnit(pricePerUnit)
                    .createBy(actor)
                    .createDate(now)
                    .updateBy(actor)
                    .build();
        }).collect(Collectors.toList());
        return purchaseRequisitionItemRepository.saveAll(listPRItems);
    }

    private List<PurchaseRequisitionItem> updatePrItems(List<PRItemCreateCommand> itemCreateCommands,
                                                        List<PurchaseRequisitionItem> prItems, String actor, Date now,
                                                        String currencyCode, BigDecimal prTaxPercent) {
        for (PRItemCreateCommand itemCreateCommand : itemCreateCommands) {
            for (PurchaseRequisitionItem item : prItems) {
                if (itemCreateCommand.getItemNumber().equals(item.getItemNumber())) {
//                    if(!StringUtils.isEmpty(itemCreateCommand.getTaxAmount())){
//                        taxAmount = TaxCodeHeaderEnum.valueOf(itemCreateCommand.getTaxAmount()).getTaxPercent();
//                    }
//                    TODO refactor code
                    BigDecimal taxAmount = null;
                    if(StringUtils.isEmpty(itemCreateCommand.getTaxAmount())){
                        taxAmount = prTaxPercent;
                    }
                    BigDecimal preTaxAmount = null;
                    BigDecimal totalAmount = null;
                    BigDecimal pricePerUnit = null;
                    if(itemCreateCommand.getValuationPrice() != null && itemCreateCommand.getPerUnit() != null){
                        pricePerUnit = itemCreateCommand.getValuationPrice().divide(item.getPerUnit());
                    }
                    if(itemCreateCommand.getValuationPrice() != null && itemCreateCommand.getQuantity() != null && itemCreateCommand.getPerUnit() != null){
                        preTaxAmount = itemCreateCommand.getValuationPrice().divide(itemCreateCommand.getPerUnit()).multiply(itemCreateCommand.getQuantity());
                    }
                    if(preTaxAmount != null && taxAmount != null){
                        BigDecimal taxPrice = preTaxAmount.multiply(taxAmount).divide(BigDecimal.valueOf(100));
                        totalAmount = preTaxAmount.add(taxPrice);
                    }
                    item.setMaterialCode(itemCreateCommand.getMaterialCode());
                    item.setMaterialName(itemCreateCommand.getMaterialName());
                    item.setPartNumber(itemCreateCommand.getPartNumber());
                    item.setCurrencyCode(currencyCode);
                    item.setManufacturer(itemCreateCommand.getManufacturer());
                    item.setEquivalentManufacturer(itemCreateCommand.getEquivalentManufacturer());
                    item.setValuationPrice(itemCreateCommand.getValuationPrice());
                    item.setSpecifications(itemCreateCommand.getSpecifications());
                    item.setQuantity(itemCreateCommand.getQuantity());
                    item.setTaxAmount(taxAmount);
                    item.setPurpose(itemCreateCommand.getPurpose());
                    item.setRemark(itemCreateCommand.getRemark());
                    item.setUnit(itemCreateCommand.getUnit());
                    item.setPerUnit(itemCreateCommand.getPerUnit());
                    item.setPreTaxAmount(preTaxAmount);
                    item.setTotalAmount(totalAmount);
                    item.setPricePerUnit(pricePerUnit);
                    item.setUpdateBy(actor);
                    item.setModifiedDate(now);
                }
            }
        }
        return purchaseRequisitionItemRepository.saveAll(prItems);
    }
}
