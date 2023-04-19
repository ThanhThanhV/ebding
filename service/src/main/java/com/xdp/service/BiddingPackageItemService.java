package com.xdp.service;

import com.xdp.bsr.exception.BsrException;
import com.xdp.command.BiddingPackageCreateUpdateCommand;
import com.xdp.command.VspPartCreateCommand;
import com.xdp.dto.BiddingPackageItemDto;
import com.xdp.dto.PurchaseRequisitionItemInterface;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.MessageContext;
import com.xdp.model.BiddingPackageItem;
import com.xdp.model.BiddingPackageItemQuotation;
import com.xdp.repository.BiddingPackageItemQuotationRepository;
import com.xdp.repository.BiddingPackageItemRepository;
import com.xdp.repository.PurchaseRequisitionItemRepository;
import com.xdp.utils.enums.BiddingPackageItemEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.context.i18n.LocaleContextHolder;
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
public class BiddingPackageItemService implements Loggable {
    private final BiddingPackageItemRepository biddingPackageItemRepository;
    private final PurchaseRequisitionItemRepository purchaseRequisitionItemRepository;
    private final BiddingPackageItemQuotationRepository biddingPackageItemQuotationRepository;

    @Transactional(readOnly = true)
    public Page<BiddingPackageItemDto> findByBiddingPackage(Long companyId, String biddingPackageCode, Pageable pageable) {
        Page<BiddingPackageItem> packageItems = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCodeAndStatus
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE, pageable);


        List<BiddingPackageItemDto> biddingPackageItemDtos = MapperUtils.map(packageItems.getContent(),
                BiddingPackageItemDto.class);

        //        Pageable _pageable = PageRequest.of(0, 1000);
        List<String> prItemIds = packageItems.getContent().stream().map(BiddingPackageItem::getPrItemId).collect(Collectors.toList());

        List<PurchaseRequisitionItemInterface> prItemPage = purchaseRequisitionItemRepository.findAvailablePrItemLimit(
                companyId, prItemIds);

        HashMap<String, Integer> prItemKeyQuantitys = new HashMap<>();
        prItemPage.forEach(map -> {
            prItemKeyQuantitys.put(String.valueOf(map.getId()), map.getQuantity());
        });

        biddingPackageItemDtos.forEach(item -> {
            if (prItemKeyQuantitys.containsKey(item.getPrItemId())) {
                item.setMaxQuantity(prItemKeyQuantitys.get(item.getPrItemId()) + item.getQuantity());
            }
        });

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
        List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCodeAndStatus
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE);
        biddingPackageItemRepository.deleteAll(biddingPackageItems);
    }

    private List<BiddingPackageItem> build(Long companyId, String actor, String biddingPackageCode,
                                           List<BiddingPackageCreateUpdateCommand.BiddingPackageItemCreateCommand> itemCreateCommands) {
        // validate quantity available
        List<String> prItemIds = itemCreateCommands.stream().map(
                BiddingPackageCreateUpdateCommand.BiddingPackageItemCreateCommand::getPrItemId
        ).collect(Collectors.toList());

        List<Map<String, Integer>> unAvailablePrItemIds = biddingPackageItemRepository.getUnAvailablePrItemIn(
                companyId, prItemIds);

        HashMap<String, Integer> unAvailablePrItemKeyVal = new HashMap<>();
        unAvailablePrItemIds.forEach(map -> {
            unAvailablePrItemKeyVal.put(String.valueOf(map.get("id")), map.get("remain_quantity"));
        });

        // calculating
        Date now = Date.from(Instant.now());
        return itemCreateCommands.stream().map(item -> {
                    // validate
                    if (unAvailablePrItemKeyVal.containsKey(item.getPrItemId())) {
                        if (item.getQuantity() > unAvailablePrItemKeyVal.get(item.getPrItemId())) {
                            String errorMsg = MessageContext.getMessage("pr-item-unavailable", LocaleContextHolder.getLocale());
                            throw new BsrException(500, errorMsg + " : " + item.getMaterialName());
                        }
                    }
//            calculate net price, total amount
                    BigDecimal netPrice = null;
                    BigDecimal totalAmount = null;
                    if (item.getPricePerUnit() != null && item.getQuantity() != null) {
                        netPrice = item.getPricePerUnit().multiply(BigDecimal.valueOf(item.getQuantity()));
                    }
                    if (netPrice != null && item.getTaxAmount() != null) {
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
                            .pricePerUnit(item.getPricePerUnit())
                            .createBy(actor)
                            .updateBy(actor)
                            .createDate(now)
                            .state(BiddingPackageItemEnum.NORMAL.getValue())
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
        List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCodeAndStatus
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE);
        List<BiddingPackageItem> updatedItems = new ArrayList<>();
        Date now = Date.from(Instant.now());
        for (VspPartCreateCommand.VspItemCreateCommand item : vspItemCreateCommand) {
            for (BiddingPackageItem bpItem : biddingPackageItems) {
                if (item.getId().equals(bpItem.getId())) {
                    bpItem.setVendorSelectionPlanId(vendorSelectionPlanId);
                    bpItem.setPartCode(partCode);
                    bpItem.setUpdateBy(actor);
                    bpItem.setModifiedDate(now);
//                    bpItem.setPriceQuotation(item.getPriceQuotation());
                    updatedItems.add(bpItem);
                }
            }
        }
        if (updatedItems.isEmpty()) {
            getLogger().info("No bidding package item is updated");
        }
        biddingPackageItemRepository.saveAll(updatedItems);
    }

    @Transactional
    public void updateQuotationByVendorSelectionPlan(Long companyId,
                                                     String vendorId,
                                                     String biddingPackageCode,
                                                     Long tax,
                                                     String partCode,
                                                     List<VspPartCreateCommand.VspItemCreateCommand> vspItemCreateCommand,
                                                     Boolean reOffer) {
        List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCodeAndStatus
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE);

        List<String> idItems = new ArrayList<>();
        for (BiddingPackageItem bpItem : biddingPackageItems) {
            idItems.add(bpItem.getId());
        }
        List<BiddingPackageItemQuotation> list = biddingPackageItemQuotationRepository.findByItemIdInAndVendorIdAndReOffer(idItems, vendorId, reOffer);

        if (list.size() == 0) {
            List<BiddingPackageItemQuotation> newList = new ArrayList<>();
            for (VspPartCreateCommand.VspItemCreateCommand item : vspItemCreateCommand) {
                if (idItems.contains(item.getId())) {
                    if (item.getPricePerItem() == null) {
                        throw new BsrException(400, "price_per_item_is_empty");
                    }
                    BiddingPackageItemQuotation newQuotation = BiddingPackageItemQuotation.builder()
                            .itemId(item.getId())
                            .priceQuotation(item.getPriceQuotation())
                            .producer(item.getProducer())
                            .pricePerItem(item.getPricePerItem())
                            .quantity(item.getQuantityProducer())
                            .salePrice(item.getSalePrice())
                            .tax(item.getTax() == null ? new BigDecimal(0) : item.getTax())
                            .note(item.getNote())
                            .currencyUnit(item.getCurrencyUnit())
                            .vendorId(vendorId)
                            .vendorName(item.getVendorName())
                            .biddingCode(biddingPackageCode)
                            .partCode(partCode)
                            .packCost(item.getPackCost() == null ? new BigDecimal(0) : item.getPackCost())
                            .otherCost(item.getOtherCost() == null ? new BigDecimal(0) : item.getOtherCost())
                            .state("NEW")
                            .reOffer(reOffer)
                            .build();
                    if (reOffer) {
                        if (item.getNewPricePerItemPortal() == null) {
                            throw new BsrException(400, "new_price_per_item_is_empty");
                        }
                        newQuotation.setNewPricePerItemPortal(item.getNewPricePerItemPortal());
                    }
                    newList.add(newQuotation);
                }
            }
            biddingPackageItemQuotationRepository.saveAll(newList);
        } else {
            List<BiddingPackageItemQuotation> newList = new ArrayList<>();
            Set<String> itemIds = new HashSet<>();
            for (VspPartCreateCommand.VspItemCreateCommand item : vspItemCreateCommand) {
                itemIds.add(item.getId());
            }
            biddingPackageItemQuotationRepository.deleteByVendorIdAndStateAndItemIdInAndReOffer(vendorId, "NEW", itemIds, reOffer);
            for (VspPartCreateCommand.VspItemCreateCommand item : vspItemCreateCommand) {
                BiddingPackageItemQuotation newQuotation = BiddingPackageItemQuotation.builder()
                        .itemId(item.getId())
                        .priceQuotation(item.getPriceQuotation())
                        .producer(item.getProducer())
                        .pricePerItem(item.getPricePerItem())
                        .newPricePerItemPortal(item.getNewPricePerItemPortal())
                        .quantity(item.getQuantityProducer())
                        .salePrice(item.getSalePrice())
                        .tax(item.getTax() == null ? new BigDecimal(0) : item.getTax())
                        .note(item.getNote())
                        .currencyUnit(item.getCurrencyUnit())
                        .vendorId(vendorId)
                        .vendorName(item.getVendorName())
                        .biddingCode(biddingPackageCode)
                        .partCode(partCode)
                        .packCost(item.getPackCost() == null ? new BigDecimal(0) : item.getPackCost())
                        .otherCost(item.getOtherCost() == null ? new BigDecimal(0) : item.getOtherCost())
                        .state("NEW")
                        .reOffer(reOffer)
                        .build();
                newList.add(newQuotation);
            }
            biddingPackageItemQuotationRepository.saveAll(newList);
        }
    }

    public String test(String biddingCode) {
        changeStateQuotationByVendorSelectionPlan(null, null, biddingCode);
        return "yes";
    }

    @Transactional
    public void changeStateQuotationByVendorSelectionPlan(Long companyId,
                                                          String vendorId,
                                                          String biddingPackageCode) {
        List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.findByBiddingPackageCodeAndStatus
                (biddingPackageCode, Constants.ENTITY_ACTIVE);

        List<String> idItems = new ArrayList<>();
        for (BiddingPackageItem bpItem : biddingPackageItems) {
            idItems.add(bpItem.getId());
        }
        List<BiddingPackageItemQuotation> list = biddingPackageItemQuotationRepository.findByItemIdIn(idItems);

        if (list.size() > 0) {
            for (BiddingPackageItemQuotation bpItem : list) {
                if (bpItem.getPricePerItem() == null) {
                    continue;
                }
                if (bpItem.getState().equals("NEW")) {
                    bpItem.setState("QUOTED");
                }
            }
        }
        biddingPackageItemQuotationRepository.saveAll(list);
    }

    @Transactional
    public void deleteItemsByBiddingPackageCode(Long companyId, String actor, String biddingPackageCode) {
        List<BiddingPackageItem> items = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCodeAndStatus
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE);
        Date now = Date.from(Instant.now());
        for (BiddingPackageItem item : items) {
            item.setStatus(Constants.ENTITY_INACTIVE);
            item.setUpdateBy(actor);
            item.setModifiedDate(now);
        }
        biddingPackageItemRepository.saveAll(items);
    }

    @Transactional
    public void deleteItemsByPartCodeAndBiddingPackageCode(Long companyId, String actor, String biddingPackageCode,
                                                           List<String> partCodes) {
        List<BiddingPackageItem> items = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCodeAndPartCodeIn(
                companyId, biddingPackageCode, partCodes);

        Date now = Date.from(Instant.now());

        for (BiddingPackageItem item : items) {
            item.setStatus(Constants.ENTITY_INACTIVE);
            item.setUpdateBy(actor);
            item.setModifiedDate(now);
        }
        biddingPackageItemRepository.saveAll(items);
    }

    @Transactional
    public void changeStateByList(Long companyId, String actor, List<BiddingPackageItem> items, String state) {
        for (BiddingPackageItem item : items) {
            item.setState(state);
        }
        biddingPackageItemRepository.saveAll(items);
    }

    @Transactional
    public void changeStateByPartCodeAndBiddingPackageCode(Long companyId, String actor, String biddingPackageCode,
                                                           List<String> partCodes, String state) {
        List<BiddingPackageItem> items = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCodeAndPartCodeIn(
                companyId, biddingPackageCode, partCodes);

        changeStateByList(companyId, actor, items, state);
    }

    @Transactional
    public void changeStateByBiddingPackageCode(Long companyId, String actor, String biddingPackageCode, String state) {
        List<BiddingPackageItem> items = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCodeAndStatus
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE);
        changeStateByList(companyId, actor, items, state);
    }
}
