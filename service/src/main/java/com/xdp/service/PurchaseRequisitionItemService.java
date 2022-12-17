package com.xdp.service;

import com.xdp.command.PRItemCreateCommand;
import com.xdp.dto.PurchaseRequisitionItemDto;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.PurchaseRequisitionItem;
import com.xdp.repository.PurchaseRequisitionItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseRequisitionItemService implements Loggable {
    private final PurchaseRequisitionItemRepository purchaseRequisitionItemRepository;

    @Transactional(readOnly = true)
    public Page<PurchaseRequisitionItemDto> findByIdOfPurchaseRequisition(Long companyId, String purchaseRequisitionId, Pageable pageable){
        Page<PurchaseRequisitionItem> page = purchaseRequisitionItemRepository.findByCompanyIdAndPurchaseRequisitionId
                (companyId, purchaseRequisitionId, pageable);
        List<PurchaseRequisitionItemDto> dtos = MapperUtils.map(page.getContent(), PurchaseRequisitionItemDto.class);
        return new PageImpl<>(dtos, pageable, page.getTotalElements());
    }

    @Transactional
    public List<PurchaseRequisitionItemDto> create(Long companyId, String actor, String purchaseRequisitionId, List<PRItemCreateCommand> prItemCreateCommands){
       getLogger().info("Create pr item in pr id '{}' in company '{}'", purchaseRequisitionId, companyId);
        List<PurchaseRequisitionItem> purchaseRequisitionItems = buildCommand(companyId, actor, purchaseRequisitionId, prItemCreateCommands);
        List<PurchaseRequisitionItem> items = purchaseRequisitionItemRepository.saveAll(purchaseRequisitionItems);
        return MapperUtils.map(items, PurchaseRequisitionItemDto.class);
    }

    private List<PurchaseRequisitionItem> buildCommand(Long companyId, String actor, String purchaseRequisitionId,
                                                       List<PRItemCreateCommand> prItemCreateCommands) {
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
        return prItemCreateCommands.stream().map(item ->
                PurchaseRequisitionItem.builder()
                        .companyId(companyId)
                        .purchaseRequisitionId(purchaseRequisitionId)
                        .itemNumber(item.getItemNumber())
                        .materialCode(item.getMaterialCode())
                        .materialName(item.getMaterialName())
                        .partNumber(item.getPartNumber())
                        .currencyCode(item.getCurrencyCode())
                        .manufacturer(item.getManufacturer())
                        .equivalentManufacturer(item.getEquivalentManufacturer())
                        .valuationPrice(item.getValuationPrice())
                        .specifications(item.getSpecifications())
                        .quantity(item.getQuantity())
                        .taxAmount(null)
                        .purpose(item.getPurpose())
                        .remark(item.getRemark())
                        .unit(item.getUnit())
                        .perUnit(item.getPerUnit())
                        .preTaxAmount(item.getPreTaxAmount())
                        .totalAmount(item.getTotalAmount())
                        .remark(item.getRemark())
                        .pricePerUnit(item.getPricePerUnit())
                        .createBy(actor)
                        .createDate(now)
                        .updateBy(actor)
                        .build()).collect(Collectors.toList());
    }
}
