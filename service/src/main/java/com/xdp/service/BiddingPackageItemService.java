package com.xdp.service;

import com.xdp.command.BiddingPackageCreateUpdateCommand;
import com.xdp.command.VspPartCreateCommand;
import com.xdp.dto.BiddingPackageItemDto;
import com.xdp.dto.PurchaseRequisitionItemInterface;
import com.xdp.dto.VspPartCreateDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.*;
import com.xdp.model.BiddingPackageItem;
import com.xdp.model.BiddingPackageItemQuotation;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.model.PurchaseRequisition;
import com.xdp.repository.*;
import com.xdp.utils.StringFormat;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.enums.BiddingPackageItemEnum;
import com.xdp.utils.enums.BpVendorStateEnum;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
public class BiddingPackageItemService  {
    private static final Logger LOGGER = LoggerFactory.getLogger(BiddingPackageItemService.class);
    private final BiddingPackageItemRepository biddingPackageItemRepository;
    private final PurchaseRequisitionItemRepository purchaseRequisitionItemRepository;
    private final BiddingPackageItemQuotationRepository biddingPackageItemQuotationRepository;
    private final BiddingPackageVendorRepository biddingPackageVendorRepository;
    private final PurchaseRequisitionRepository purchaseRequisitionRepository;

    //@Transactional(readOnly = true)
    public Page<BiddingPackageItemDto> findByBiddingPackage(Long companyId, String biddingPackageCode, Pageable pageable) {
        Page<BiddingPackageItem> packageItems = biddingPackageItemRepository.findByBiddingPackageCodeAndStatusOrderByItemNumberAsc
                (biddingPackageCode, Constants.ENTITY_ACTIVE, pageable);


        List<BiddingPackageItemDto> biddingPackageItemDtos = MapperUtils.map(packageItems.getContent(),
                BiddingPackageItemDto.class);

        //        Pageable _pageable = PageRequest.of(0, 1000);
        List<String> prItemIds = packageItems.getContent().stream().map(BiddingPackageItem::getPrItemId).collect(Collectors.toList());

        List<PurchaseRequisitionItemInterface> prItemPage = purchaseRequisitionItemRepository.findAvailablePrItemLimit(
                companyId, prItemIds);

        HashMap<String, BigDecimal> prItemKeyQuantitys = new HashMap<>();
        HashMap<String, String> prItemKeyPurchaseRequisitions = new HashMap<>();
        Set<String> prItems = new HashSet<>();
        prItemPage.forEach(map -> {
            prItemKeyQuantitys.put(String.valueOf(map.getId()), map.getQuantity());
            prItemKeyPurchaseRequisitions.put(String.valueOf(map.getId()), map.getPurchaseRequisitionId());
            prItems.add(map.getPurchaseRequisitionId());
        });

        Map<String, PurchaseRequisition> requisitionMap = purchaseRequisitionRepository
                .findByCompanyIdAndIdIn(companyId, prItems)
                .stream()
                .collect(Collectors.toMap(PurchaseRequisition::getId, e -> e));

        biddingPackageItemDtos.forEach(item -> {
            if (prItemKeyQuantitys.containsKey(item.getPrItemId())) {
                item.setMaxQuantity(prItemKeyQuantitys.get(item.getPrItemId()).add(item.getQuantity()));
            }
            if (prItemKeyPurchaseRequisitions.containsKey(item.getPrItemId())){
                String purchaseRequisitionId = prItemKeyPurchaseRequisitions.get(item.getPrItemId());
                if (requisitionMap.containsKey(purchaseRequisitionId)){
                    item.setRequesterUid(requisitionMap.get(purchaseRequisitionId).getRequesterUid());
                }
            }
        });

        return new PageImpl<>(biddingPackageItemDtos, pageable, packageItems.getTotalElements());
    }

    public List<BiddingPackageItemDto> findByIds(Long companyId, Set<String> ids) {

        List<BiddingPackageItem> packageItems = biddingPackageItemRepository.findByCompanyIdAndIdInAndStatus(companyId, ids, Constants.ENTITY_ACTIVE);
        List<BiddingPackageItemDto> biddingPackageItemDtos = MapperUtils.map(packageItems,
                BiddingPackageItemDto.class);

        //        Pageable _pageable = PageRequest.of(0, 1000);
        List<String> prItemIds = packageItems.stream().map(BiddingPackageItem::getPrItemId).collect(Collectors.toList());

        List<PurchaseRequisitionItemInterface> prItemPage = purchaseRequisitionItemRepository.findAvailablePrItemLimit(
                companyId, prItemIds);

        HashMap<String, BigDecimal> prItemKeyQuantitys = new HashMap<>();
        prItemPage.forEach(map -> {
            prItemKeyQuantitys.put(String.valueOf(map.getId()), map.getQuantity());
        });

        biddingPackageItemDtos.forEach(item -> {
            if (prItemKeyQuantitys.containsKey(item.getPrItemId())) {
                item.setMaxQuantity(prItemKeyQuantitys.get(item.getPrItemId()).add(item.getQuantity()));
            }
        });

        return biddingPackageItemDtos;
    }

    @Transactional
    public List<BiddingPackageItemDto> createOrUpdate(Long companyId, String actor, String biddingPackageCode,
                                                      List<BiddingPackageCreateUpdateCommand.BiddingPackageItemCreateCommand> itemCreateCommands) {
        // Lĩnh vực mua sắm đã lưu của dòng cũ (theo dòng YCMS/PR, rồi theo mã hàng): FE không truyền lại thì giữ
        Map<String, Long> savedSectors = new HashMap<>();
        biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCodeAndStatus(companyId, biddingPackageCode, Constants.ENTITY_ACTIVE)
                .stream().filter(i -> i.getShoppingSectorId() != null).forEach(i -> {
                    if (i.getPrItemId() != null) savedSectors.putIfAbsent("pr:" + i.getPrItemId(), i.getShoppingSectorId());
                    if (i.getMaterialCode() != null) savedSectors.putIfAbsent("code:" + i.getMaterialCode(), i.getShoppingSectorId());
                });
//        remove items
        removeAllItems(companyId, biddingPackageCode);
        List<BiddingPackageItem> newItems = build(companyId, actor, biddingPackageCode, itemCreateCommands);
        newItems.stream().filter(i -> i.getShoppingSectorId() == null).forEach(i -> {
            Long sector = i.getPrItemId() != null ? savedSectors.get("pr:" + i.getPrItemId()) : null;
            if (sector == null && i.getMaterialCode() != null) sector = savedSectors.get("code:" + i.getMaterialCode());
            i.setShoppingSectorId(sector);
        });
        List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.saveAll(newItems);
        return MapperUtils.map(biddingPackageItems, BiddingPackageItemDto.class);
    }

    public List<BiddingPackageItemDto> updateFromCE(Long cid, String actor, List<BiddingPackageItemDto> items) {
        List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.findByCompanyIdAndIdInAndStatus(cid, items.stream().map(BiddingPackageItemDto::getId).collect(Collectors.toSet()), Constants.ENTITY_ACTIVE);
        Instant now = Instant.now();
        for (BiddingPackageItem item : biddingPackageItems) {
            for (BiddingPackageItemDto dto : items) {
                if (item.getId().equals(dto.getId())) {
                    item.setTaxAmount(dto.getTaxAmount());
                    item.setTotalAmount(dto.getTotalAmount());
                    item.setNetPrice(dto.getNetPrice());
                    item.setValuationPrice(dto.getValuationPrice());
                    item.setCurrencyCode(dto.getCurrencyCode());
                    item.setUpdateBy(actor);
                    item.setModifiedDate(now);
                }
            }
        }
        biddingPackageItemRepository.saveAll(biddingPackageItems);
        return MapperUtils.map(biddingPackageItems, BiddingPackageItemDto.class);
    }

    private void removeAllItems(Long companyId, String biddingPackageCode) {
        List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCodeAndStatus
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE);
        biddingPackageItemRepository.deleteAll(biddingPackageItems);
    }

    private HashMap<String, BigDecimal> mapListOfObject(List<Object[]> items) {
        if (items.isEmpty()) return new HashMap<>();

        HashMap<String, BigDecimal> result = new HashMap<>();

        for (Object[] item: items) {
            result.put((String) item[0], (BigDecimal) item[1]);
        }
        
        return result;
    }

    private HashMap<String, BigDecimal> getUnAvailablePrItemIds(List<Object[]> orgPrItem, List<Object[]> usedPrItem) {

        HashMap<String, BigDecimal> orgItems = mapListOfObject(orgPrItem);
        HashMap<String, BigDecimal> usedItems = mapListOfObject(usedPrItem);

        HashMap<String, BigDecimal> resultItems = new HashMap<>();

        for(Map.Entry<String, BigDecimal> entry : orgItems.entrySet()) {
            BigDecimal used = usedItems.get(entry.getKey()) != null ? usedItems.get(entry.getKey()) : BigDecimal.ZERO;
            resultItems.put(entry.getKey(), entry.getValue().subtract(used));
        }

        return resultItems;
    }


    private List<BiddingPackageItem> build(Long companyId, String actor, String biddingPackageCode,
                                           List<BiddingPackageCreateUpdateCommand.BiddingPackageItemCreateCommand> itemCreateCommands) {
        // validate quantity available
        List<String> prItemIds = itemCreateCommands.stream().map(
                BiddingPackageCreateUpdateCommand.BiddingPackageItemCreateCommand::getPrItemId
        ).collect(Collectors.toList());

        List<Object[]> orgPrItem = purchaseRequisitionItemRepository.getItemByQuantity(companyId, prItemIds);
        List<Object[]> usedPrItem = biddingPackageItemRepository.getItemByUsedQuantity(companyId, prItemIds);

//        List<BiddingItemDto> usedPrItems = biddingPackageItemRepository.getAvailablePrItemIn(companyId, prItemIds);

        HashMap<String, BigDecimal> availablePrItemKeyVal = getUnAvailablePrItemIds(orgPrItem, usedPrItem);

        // calculating
        Instant now = Instant.now();
        return itemCreateCommands.stream().map(item -> {
                    // validate
                    if (availablePrItemKeyVal.containsKey(item.getPrItemId())) {
                        if (item.getQuantity().compareTo(availablePrItemKeyVal.get(item.getPrItemId())) > 0) {
                            String errorMsg = MessageContext.getMessage("pr-item-unavailable", LocaleContextHolder.getLocale());
                            throw new BusinessException(errorMsg + " : " + item.getMaterialName());
                        }
                    }
//            calculate net price, total amount
                    BigDecimal netPrice = null;
                    BigDecimal totalAmount = null;
                    if (item.getPricePerUnit() != null && item.getQuantity() != null) {
                        netPrice = item.getPricePerUnit().multiply(item.getQuantity());
                    }
                    if (netPrice != null && item.getTaxAmount() != null) {
                        BigDecimal taxPrice = netPrice.multiply(item.getTaxAmount()).divide(BigDecimal.valueOf(100));
                        totalAmount = netPrice.add(taxPrice);
                    }
                    return BiddingPackageItem.builder()
                            .companyId(companyId)
                            .materialCode(item.getMaterialCode())
                            .shoppingSectorId(item.getShoppingSectorId())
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
                            .refId(item.getRefId())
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
                                                Long vendorSelectionPlanId,
                                                String partCode,
                                                String biddingPackageCode,
                                                List<VspPartCreateCommand.VspItemCreateCommand> vspItemCreateCommand) {
        List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCodeAndStatus
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE);
        List<BiddingPackageItem> updatedItems = new ArrayList<>();
        Instant now = Instant.now();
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
            LOGGER.info("No bidding package item is updated");
        }
        biddingPackageItemRepository.saveAll(updatedItems);
    }

    @Transactional
    public void updateQuotationByVendorSelectionPlanV2(Long companyId, String vendorId,
                                                       String biddingPackageCode, List<VspPartCreateDto> vspPartCreateCommand,
                                                       String reOffer, String type) {
        List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCodeAndStatus
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE);

        List<String> idItems = new ArrayList<>();
        for (BiddingPackageItem bpItem : biddingPackageItems) {
            idItems.add(bpItem.getId());
        }
        List<String> partCodes = vspPartCreateCommand.stream().map(VspPartCreateDto::getPartCode).collect(Collectors.toList());
        List<BiddingPackageItemQuotation> list = biddingPackageItemQuotationRepository.findByItemIdInAndVendorIdAndReOfferAndTypeAndPartCodeIn
                (idItems, vendorId, reOffer, type, partCodes);
        List<String> idItemsCreated = new ArrayList<>();
        for (BiddingPackageItemQuotation item : list) {
            idItemsCreated.add(item.getItemId());
        }
        List<String> idItemsDelete = new ArrayList<>();
        Set<String> idItemsCommand = new HashSet<>();

        for (VspPartCreateDto i : vspPartCreateCommand) {
            for (VspPartCreateCommand.VspItemCreateCommand j : i.getItems()) {
                idItemsCommand.add(j.getId());
            }
        }

        for (String item : idItemsCreated) {
            if (!idItemsCommand.contains(item)) {
                idItemsDelete.add(item);
            }
        }

        // nếu phần nào chưa có thì thực hiện tạo mới
        createQuotationOfItemsByType(companyId, biddingPackageCode, idItems, vendorId, reOffer, type, vspPartCreateCommand, idItemsCreated);

        // nếu phần nào đã có thì thực hiện tạo cập nhật
        updateQuotationOfItemsByType(biddingPackageCode, list, vspPartCreateCommand);

        // nếu phần nào chưa có thì thực hiện tạo mới
        deleteQuotationOfItemsByType(list, idItemsDelete);

        // update partCodes to biddingPackageVendor
        BiddingPackageVendor biddingPackageVendor = biddingPackageVendorRepository.findTopByBiddingPackageCodeAndCodeAndStateIn(
                biddingPackageCode, vendorId, BpVendorStateEnum.activation()).orElse(null);
        if (biddingPackageVendor != null) {
            biddingPackageVendor.setPartCodes(StringFormat.convertToString(partCodes, ";"));
            biddingPackageVendorRepository.save(biddingPackageVendor);
        }
    }

    private void createQuotationOfItemsByType(Long companyId, String biddingPackageCode,
                                              List<String> idItems,
                                              String vendorId,
                                              String reOffer,
                                              String type,
                                              List<VspPartCreateDto> vspPartCreateCommand,
                                              List<String> idItemsCreated) {
        List<BiddingPackageItemQuotation> newList = new ArrayList<>();
        for (VspPartCreateDto partItem : vspPartCreateCommand) {
            for (VspPartCreateCommand.VspItemCreateCommand item : partItem.getItems()) {
                if (idItems.contains(item.getId()) && !idItemsCreated.contains(item.getId())) {
                    BiddingPackageItemQuotation newQuotation = BiddingPackageItemQuotation.builder()
                            .companyId(companyId)
                            .itemId(item.getId())
                            .priceQuotation(item.getPriceQuotation())
                            .producer(item.getProducer())
                            .pricePerItem(item.getPricePerItem())
                            .quantity(BigDecimal.valueOf(item.getQuantity()))
                            .salePrice(item.getSalePrice())
                            .tax(item.getTax() == null ? new BigDecimal(0) : item.getTax())
                            .note(item.getNote())
                            .currencyUnit(item.getCurrencyUnit())
                            .vendorId(vendorId)
                            .vendorName(item.getVendorName())
                            .biddingCode(biddingPackageCode)
                            .partCode(item.getPartCode())
                            .packCost(item.getPackCost() == null ? new BigDecimal(0) : item.getPackCost())
                            .otherCost(item.getOtherCost() == null ? new BigDecimal(0) : item.getOtherCost())
                            .preAmount(item.getPreAmount())
                            .state("NEW")
                            .reOffer(reOffer)
                            .type(type)
                            .newPricePerItem(item.getNewPricePerItem())
                            .build();
                    if (!reOffer.equals("0")) {
                        if (item.getNewPricePerItem() == null) {
                            throw new BusinessException(BusinessCode.new_price_per_item_is_empty);
                        }
                        newQuotation.setNewPricePerItem(item.getNewPricePerItem());
                    }
                    newList.add(newQuotation);
                }
            }
        }
        biddingPackageItemQuotationRepository.saveAll(newList);
    }

    private void updateQuotationOfItemsByType(String biddingPackageCode, List<BiddingPackageItemQuotation> list,
                                              List<VspPartCreateDto> vspPartCreateCommand) {
        for (VspPartCreateDto partItem : vspPartCreateCommand) {
            for (VspPartCreateCommand.VspItemCreateCommand item : partItem.getItems()) {
                for (BiddingPackageItemQuotation bpItem : list) {
                    if (item.getId().equals(bpItem.getItemId()) && bpItem.getState().equals("NEW")
                            && CompareUtil.compare(item.getPartCode(), bpItem.getPartCode())) {
                        bpItem.setPriceQuotation(item.getPriceQuotation());
                        bpItem.setBiddingCode(biddingPackageCode);
                        bpItem.setPricePerItem(item.getPricePerItem());
                        bpItem.setTax(item.getTax());
                        bpItem.setProducer(item.getProducer());
                        bpItem.setNewPricePerItemPortal(item.getNewPricePerItemPortal());
                        bpItem.setQuantity(BigDecimal.valueOf(item.getQuantity()));
                        bpItem.setSalePrice(item.getSalePrice());
                        bpItem.setNote(item.getNote());
                        bpItem.setCurrencyUnit(item.getCurrencyUnit());
                        bpItem.setPackCost(item.getPackCost());
                        bpItem.setOtherCost(item.getOtherCost());
                        bpItem.setPreAmount(item.getPreAmount());
                        bpItem.setNewPricePerItem(item.getNewPricePerItem());
                    }
                }
            }
        }
        biddingPackageItemQuotationRepository.saveAll(list);
    }

    private void deleteQuotationOfItemsByType(List<BiddingPackageItemQuotation> list, List<String> idItemsDelete) {

        for (BiddingPackageItemQuotation bpItem : list) {
            if (idItemsDelete.contains(bpItem.getItemId()) && bpItem.getState().equals("NEW")) {
                bpItem.setStatus(0);
            }
        }
        biddingPackageItemQuotationRepository.saveAll(list);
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
        Instant now = Instant.now();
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

        Instant now = Instant.now();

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
