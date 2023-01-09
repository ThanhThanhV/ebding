package com.xdp.service;

import com.xdp.command.BiddingPackageCreateUpdateCommand;
import com.xdp.command.VspPartCreateCommand;
import com.xdp.dto.BiddingPackageItemDto;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingPackageItem;
import com.xdp.repository.BiddingPackageItemRepository;
import lombok.RequiredArgsConstructor;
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
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BiddingPackageItemService implements Loggable {
    private final BiddingPackageItemRepository biddingPackageItemRepository;

    @Transactional(readOnly = true)
    public Page<BiddingPackageItemDto> findByBiddingPackage(Long companyId, String biddingPackageCode, Pageable pageable) {
        Page<BiddingPackageItem> packageItems = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCode
                (companyId, biddingPackageCode, pageable);
        List<BiddingPackageItemDto> biddingPackageItemDtos = MapperUtils.map(packageItems.getContent(),
                BiddingPackageItemDto.class);
        return new PageImpl<>(biddingPackageItemDtos, pageable, packageItems.getTotalElements());
    }

    @Transactional
    public List<BiddingPackageItemDto> createOrUpdate(Long companyId, String actor, String biddingPackageCode,
                                                      List<BiddingPackageCreateUpdateCommand.BiddingPackageItemCreateCommand> itemCreateCommands) {
//        remove items
        removeAllItems(companyId, biddingPackageCode);
        List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.saveAll(build(companyId, actor, biddingPackageCode, itemCreateCommands));
        return MapperUtils.map(biddingPackageItems, BiddingPackageItemDto.class);
    }

    private void removeAllItems(Long companyId, String biddingPackageCode) {
        List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCode
                (companyId, biddingPackageCode);
        biddingPackageItemRepository.deleteAll(biddingPackageItems);
    }

    private List<BiddingPackageItem> build(Long companyId, String actor, String biddingPackageCode,
                                           List<BiddingPackageCreateUpdateCommand.BiddingPackageItemCreateCommand> itemCreateCommands) {
        Date now = Date.from(Instant.now());
        return itemCreateCommands.stream().map(item -> {
//            calculate net price, total amount
                    BigDecimal netPrice = null;
                    BigDecimal totalAmount = null;
                    if(item.getValuationPrice() != null && item.getQuantity() != null){
                        netPrice = item.getValuationPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    }
                    if(netPrice != null && item.getTaxAmount() != null){
                        BigDecimal taxPrice = netPrice.multiply(item.getTaxAmount()).divide(BigDecimal.valueOf(100));
                        totalAmount = netPrice.add(taxPrice);
                    }
                    return BiddingPackageItem.builder()
                            .companyId(companyId)
                            .materialCode(item.getMaterialCode())
                            .materialName(item.getMaterialName())
                            .prNumber(item.getPrNumber())
                            .specifications(item.getSpecifications())
                            .partNo(item.getPartNo())
                            .manufacturer(item.getManufacturer())
                            .equivalentManufacturer(item.getEquivalentManufacturer())
                            .quantity(item.getQuantity())
                            .unit(item.getUnit())
                            .valuationPrice(item.getValuationPrice())
                            .currencyCode(item.getCurrencyCode())
                            .netPrice(netPrice)
                            .taxAmount(item.getTaxAmount())
                            .totalAmount(totalAmount)
                            .purpose(item.getPurpose())
                            .remark(item.getRemark())
                            .biddingPackageCode(biddingPackageCode)
                            .itemNumber(item.getItemNumber())
                            .divisionRefNo(item.getDivisionRefNo())
                            .prItemId(item.getPrItemId())
                            .createBy(actor)
                            .updateBy(actor)
                            .createDate(now)
                            .build();
                }
        ).collect(Collectors.toList());
    }

    @Transactional
    public void updateInfoByVendorSelectionPlan(Long companyId, String actor,
                                                String vendorSelectionPlanId,
                                                String partCode,
                                                String biddingPackageCode,
                                                List<VspPartCreateCommand.VspItemCreateCommand> vspItemCreateCommand) {
        List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCode
                (companyId, biddingPackageCode);
        List<BiddingPackageItem> updatedItems = new ArrayList<>();
        Date now = Date.from(Instant.now());
        for (VspPartCreateCommand.VspItemCreateCommand item : vspItemCreateCommand) {
            for (BiddingPackageItem bpItem : biddingPackageItems) {
                if (item.getId().equals(bpItem.getId())) {
                    bpItem.setVendorSelectionPlanId(vendorSelectionPlanId);
                    bpItem.setPartCode(partCode);
                    bpItem.setUpdateBy(actor);
                    bpItem.setModifiedDate(now);
                    updatedItems.add(bpItem);
                }
            }
        }
        if(updatedItems.isEmpty()){
            getLogger().info("No bidding package item is updated");
        }
        biddingPackageItemRepository.saveAll(updatedItems);
    }
}
