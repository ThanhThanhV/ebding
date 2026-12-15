package com.xdp.service;

import com.xdp.command.PRItemCreateCommand;
import com.xdp.dto.PurchaseRequisitionItemDto;
import com.xdp.dto.PurchaseRequisitionItemInterface;

import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.PurchaseRequisition;
import com.xdp.model.PurchaseRequisitionItem;
import com.xdp.repository.PurchaseRequisitionItemRepository;
import com.xdp.repository.PurchaseRequisitionRepository;
import com.xdp.utils.constant.Constants;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseRequisitionItemService  {
    private static final Logger LOGGER = LoggerFactory.getLogger(PurchaseRequisitionItemService.class);
    private final PurchaseRequisitionItemRepository purchaseRequisitionItemRepository;
    private final PurchaseRequisitionRepository purchaseRequisitionRepository;

    //@Transactional(readOnly = true)
    public Page<PurchaseRequisitionItemDto> findByIdOfPurchaseRequisition(Long companyId, String purchaseRequisitionId, Pageable pageable){
        Page<PurchaseRequisitionItem> page = purchaseRequisitionItemRepository.findByCompanyIdAndPurchaseRequisitionIdAndStatusOrderByItemNumberAsc
                (companyId, purchaseRequisitionId, Constants.ENTITY_ACTIVE, pageable);
        List<PurchaseRequisitionItemDto> dtos = MapperUtils.map(page.getContent(), PurchaseRequisitionItemDto.class);
        List<PurchaseRequisitionItemDto> result = new ArrayList<>();
        for (PurchaseRequisitionItemDto dto : dtos){
            dto.setMaterialCode(dto.getMaterialCode().replaceFirst("^0+(?!$)", ""));
            result.add(dto);
        }
        return new PageImpl<>(result, pageable, page.getTotalElements());
    }

    @Transactional
    public void createOrUpdate(Long companyId, String actor, String purchaseRequisitionId,
                               List<PRItemCreateCommand> prItemCreateCommands, String currencyCode, BigDecimal prTaxPercent,
                               String divisionRefNo, String prNumber) {
        LOGGER.info("Create or update pr item in pr id '{}' in company '{}'",
                purchaseRequisitionId, companyId);
        process(companyId, actor, purchaseRequisitionId, prItemCreateCommands, currencyCode, prTaxPercent, divisionRefNo,
                prNumber);
    }

    public Page<PurchaseRequisitionItemDto> filterAvailablePrItems(
            Long companyId, Set<String> prIds, Set<String> ignoreIds, String query, Pageable pageable){
        Map<String,PurchaseRequisition> requisitionMap = purchaseRequisitionRepository.findByCompanyIdAndIdIn(companyId, prIds)
                .stream()
                .collect(Collectors.toMap(e -> e.getId(), e -> e));

        // Get all data without pagination to get accurate count after filtering
        Page<PurchaseRequisitionItemInterface> allData = purchaseRequisitionItemRepository.findAvailablePrItem(
                companyId, prIds, null, query, Pageable.unpaged()
        );

        List<PurchaseRequisitionItemDto> filteredItems = MapperUtils.map(allData.getContent(), PurchaseRequisitionItemDto.class)
                .stream()
                .filter(purchaseRequisitionItemDto -> ignoreIds == null || !ignoreIds.contains(purchaseRequisitionItemDto.getId()))
                .map(purchaseRequisitionItemDto -> {
                    PurchaseRequisition requisition = requisitionMap.get(purchaseRequisitionItemDto.getPurchaseRequisitionId());
                    if(requisition != null){
                        purchaseRequisitionItemDto.setCurrencyCode(requisition.getCurrencyCode());
                        purchaseRequisitionItemDto.setRequesterUid(requisition.getRequesterUid());
                    }
                    return purchaseRequisitionItemDto;
                })
                .collect(Collectors.toList());

        // Apply pagination manually
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filteredItems.size());
        List<PurchaseRequisitionItemDto> pageContent = start < filteredItems.size() ?
                filteredItems.subList(start, end) : new ArrayList<>();

        return new PageImpl<>(pageContent, pageable, filteredItems.size());
    }

    private void process(Long companyId, String actor, String purchaseRequisitionId,
                         List<PRItemCreateCommand> prItemCreateCommands, String currencyCode, BigDecimal prTaxPercent,
                         String divisionRefNo, String prNumber) {
        Instant now = Instant.now();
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
//        TODO confirm if pr items have deleted in SAP whether  pr items have deleted in Ebidding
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
            updatePrItems(existPrItemCommand, existPRItem, actor, now, currencyCode, prTaxPercent, divisionRefNo, prNumber);
        }

//        create new pr item
        createPrItems(companyId, result, purchaseRequisitionId, actor, now, currencyCode, prTaxPercent, divisionRefNo, prNumber);
    }

    private List<PurchaseRequisitionItem> createPrItems(Long companyId, List<PRItemCreateCommand> itemCreateCommands,
                                                        String purchaseRequisitionId, String actor, Instant now,
                                                        String currencyCode, BigDecimal prTaxPercent, String divisionRefNo,
                                                        String prNumber) {
        List<PurchaseRequisitionItem> listPRItems = itemCreateCommands.stream().map(item -> {
//            calculate amount
//                    TODO refactor code
            BigDecimal taxAmount;
            LOGGER.info("item.getTaxAmount: " + item.getTaxAmount());
//            if(StringUtils.isEmpty(item.getTaxAmount())){
//                taxAmount = prTaxPercent;
//            }else{
//                taxAmount = TaxCodeHeaderEnum.valueOf(item.getTaxAmount()).getTaxPercent();
//            }
            taxAmount = item.getTaxAmount();
            BigDecimal totalAmount = null;
            BigDecimal pricePerUnit = item.getPricePerUnit();
            BigDecimal preTaxAmount = null;

            if(pricePerUnit != null && item.getQuantity() != null){
                preTaxAmount = pricePerUnit.multiply(item.getQuantity());
            }
            if(preTaxAmount != null && taxAmount != null){
                BigDecimal taxPrice = preTaxAmount.multiply(taxAmount).divide(BigDecimal.valueOf(100));
                totalAmount = preTaxAmount.add(taxPrice);
            }

            return PurchaseRequisitionItem.builder()
                    .companyId(companyId)
                    .shoppingSectorId(item.getShoppingSectorId())
                    .purchaseRequisitionId(purchaseRequisitionId)
                    .itemNumber(item.getItemNumber())
                    .materialCode(item.getMaterialCode().replaceFirst("^0+(?!$)", ""))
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
                    .divisionRefNo(divisionRefNo)
                    .prNumber(prNumber)
                    .createBy(actor)
                    .createDate(now)
                    .updateBy(actor)
                    .statusItem(item.getStatus())
                    .status(item.getStatus() == null ? 1 : 0)
                    .build();
        }).collect(Collectors.toList());
        return purchaseRequisitionItemRepository.saveAll(listPRItems);
    }

    private List<PurchaseRequisitionItem> updatePrItems(List<PRItemCreateCommand> itemCreateCommands,
                                                        List<PurchaseRequisitionItem> prItems, String actor, Instant now,
                                                        String currencyCode, BigDecimal prTaxPercent, String divisionRefNo,
                                                        String prNumber) {
        for (PRItemCreateCommand itemCreateCommand : itemCreateCommands) {
            for (PurchaseRequisitionItem item : prItems) {
                if (itemCreateCommand.getItemNumber().equals(item.getItemNumber())) {
//                    TODO refactor code
                    LOGGER.info("item.getTaxAmount: " + itemCreateCommand.getTaxAmount());
                    BigDecimal taxAmount;
//                    if(StringUtils.isEmpty(itemCreateCommand.getTaxAmount())){
//                        taxAmount = prTaxPercent;
//                    }else{
//                        taxAmount = TaxCodeHeaderEnum.valueOf().getTaxPercent();
//                    }
                    taxAmount = itemCreateCommand.getTaxAmount();
                    BigDecimal preTaxAmount = null;
                    BigDecimal totalAmount = null;
                    BigDecimal valuationPrice = itemCreateCommand.getValuationPrice();

                    if(valuationPrice != null && itemCreateCommand.getQuantity() != null){
                        preTaxAmount = valuationPrice.multiply(itemCreateCommand.getQuantity());
                    }
                    if(preTaxAmount != null && taxAmount != null){
                        BigDecimal taxPrice = preTaxAmount.multiply(taxAmount).divide(BigDecimal.valueOf(100));
                        totalAmount = preTaxAmount.add(taxPrice);
                    }
                    item.setMaterialCode(itemCreateCommand.getMaterialCode().replaceFirst("^0+(?!$)", ""));
                    if (itemCreateCommand.getShoppingSectorId() != null) {
                        item.setShoppingSectorId(itemCreateCommand.getShoppingSectorId());
                    }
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
                    item.setPricePerUnit(valuationPrice);
                    item.setDivisionRefNo(divisionRefNo);
                    item.setStatusItem(itemCreateCommand.getStatus() == null ? null : itemCreateCommand.getStatus());
                    item.setPrNumber(prNumber);
                    item.setUpdateBy(actor);
                    item.setModifiedDate(now);
                    if (itemCreateCommand.getStatus() != null ) {
                        item.setStatus(0);
                    }
                }
            }
        }
        return purchaseRequisitionItemRepository.saveAll(prItems);
    }
}
