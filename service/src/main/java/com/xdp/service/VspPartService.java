package com.xdp.service;

import com.xdp.command.QuotationItemConfirmCommand;
import com.xdp.command.VspPartCreateCommand;
import com.xdp.dto.*;
import com.xdp.event.VspPartCreateUpdateEvent;
import com.xdp.event.VspPartQuotationCreateUpdateEvent;
import com.xdp.lib.dto.PageResponse;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.CompareUtil;

import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.QuotationTypeEnum;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

import static com.xdp.utils.constant.Constants.QUOTED;

@Service
@RequiredArgsConstructor
public class VspPartService {
    private static final Logger LOGGER = LoggerFactory.getLogger(VspPartService.class);
    private final VendorSelectionPlanRepository vendorSelectionPlanRepository;
    private final VspPartRepository vspPartRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final BiddingPackageItemRepository biddingPackageItemRepository;

    private final BiddingPackageItemQuotationRepository biddingPackageItemQuotationRepository;

    private final HandleSituationLetterService handleSituationLetterService;
    private final BidsOpenReportRepository bidsOpenReportRepository;
    private final BidsBaseInfoService bidsBaseInfoService;

    private final BiddingPackageRepository biddingPackageRepository;

    @Transactional
    public void create(Long companyId, String actor, Long vendorSelectionPlanId, String biddingPackageCode,
                       List<VspPartCreateCommand> commands) { // create or update
        LOGGER.info("Create vendor selection plan part with id '{}'", vendorSelectionPlanId);
//        remove part of vendor selection plan
        removeByVendorSelectionPlan(companyId, vendorSelectionPlanId);

//        create new list parts
        List<VendorSelectionPlanPart> vspPart = new ArrayList<>();
        for (VspPartCreateCommand item : commands) {
            VendorSelectionPlanPart vendorSelectionPlanPart = VendorSelectionPlanPart.builder()
                    .companyId(companyId)
                    .partCode(item.getPartCode())
                    .biddingPackageCode(biddingPackageCode)
                    .generalNetPrice(item.getGeneralNetPrice())
                    .generalTaxAmount(item.getGeneralTaxAmount())
                    .generalTotalAmount(item.getGeneralTotalAmount())
                    .finalTotalAmount(item.getGeneralTotalAmount())
                    .vendorSelectionPlanId(vendorSelectionPlanId)
                    .createBy(actor)
                    .build();
            vspPart.add(vendorSelectionPlanPart);
        }
        vspPartRepository.saveAll(vspPart);

//        update vendor selection plan info for bidding package item
//        for (VspPartCreateCommand item : commands) {
//            if (item.getItems() == null || item.getItems().isEmpty()) {
//                throw new BusinessException("item_part_vsp_not_empty");
//            }
//            VspPartCreateDto createDto = VspPartCreateDto.builder()
//                    .actor(actor)
//                    .partCode(item.getPartCode())
//                    .vendorSelectionPlanId(vendorSelectionPlanId)
//                    .items(item.getItems())
//                    .biddingPackageCode(biddingPackageCode)
//                    .build();
//            applicationEventPublisher.publishEvent(new VspPartCreateUpdateEvent(companyId, createDto));
//        }
    }

    //    TODO KHONG SU DUNG
    @Transactional
    public List<BiddingPackageItem> updateNewPricePerUnit(Long companyId, String actor, String biddingPackageCode,
                                                          List<VspPartCreateCommand> commands) { // update
        List<BiddingPackageItem> result = new ArrayList<>();
        for (VspPartCreateCommand item : commands) {
            if (item.getItems() == null || item.getItems().isEmpty()) {
                throw new BusinessException("item_part_vsp_not_empty");
            }

            List<BiddingPackageItem> biddingPackageItems = biddingPackageItemRepository.findByCompanyIdAndBiddingPackageCodeAndStatus
                    (companyId, biddingPackageCode, com.xdp.lib.utils.Constants.ENTITY_ACTIVE);
            List<BiddingPackageItem> updatedItems = new ArrayList<>();

            for (VspPartCreateCommand.VspItemCreateCommand i : item.getItems()) {
                for (BiddingPackageItem bpItem : biddingPackageItems) {
                    if (i.getId().equals(bpItem.getId())) {
                        bpItem.setPricePerUnitNew(i.getPricePerUnitNew());
                        updatedItems.add(bpItem);
                    }
                }
            }
            if (updatedItems.isEmpty()) {
                LOGGER.info("No bidding package item is updated");
            }
            result = biddingPackageItemRepository.saveAll(updatedItems);
        }
        return result;
    }

    @Transactional
    public List<BiddingPackageItemQuotation> updatePriceAfterNegotiate(Long companyId, String actor, String biddingPackageCode,
                                                                       String vendorCode,
                                                                       List<VspPartCreateCommand> commands) {
        if (commands == null || commands.isEmpty()) {
            throw new BusinessException("part_vsp_empty");
        }
        List<BiddingPackageItemQuotation> biddingPackageItemQuotations =
                biddingPackageItemQuotationRepository.findByVendorIdAndBiddingCode(vendorCode, biddingPackageCode);

        List<BiddingPackageItemQuotation> itemQuotations = new ArrayList<>();

        for (VspPartCreateCommand item : commands) {
            if (item.getItems() == null || item.getItems().isEmpty()) {
                throw new BusinessException("item_part_vsp_not_empty");
            }
            for (VspPartCreateCommand.VspItemCreateCommand itemCommand : item.getItems()) {
                for (BiddingPackageItemQuotation itemQuotation : biddingPackageItemQuotations) {
                    if (CompareUtil.compare(itemCommand.getId(), itemQuotation.getItemId())) {
                        BigDecimal newPricePerItem = itemCommand.getNewPricePerItem() == null ?
                                itemCommand.getPricePerItem() :
                                itemCommand.getNewPricePerItem();
                        BigDecimal quantity = itemCommand.getQuantity() != null ?
                                BigDecimal.valueOf(itemCommand.getQuantity()) :
                                BigDecimal.ZERO;
                        BigDecimal newPriceQuotation = newPricePerItem.multiply(quantity);
                        itemQuotations.add(buildQuotationOfItems(companyId, biddingPackageCode, itemQuotation, itemCommand.getPackCost(),
                                itemCommand.getOtherCost(), newPriceQuotation, itemCommand.getNewPricePerItem()));
                    }
                }
            }
        }
        return biddingPackageItemQuotationRepository.saveAll(itemQuotations);
    }

    private BiddingPackageItemQuotation buildQuotationOfItems(Long companyId,
                                                              String biddingPackageCode,
                                                              BiddingPackageItemQuotation item,
                                                              BigDecimal packCost,
                                                              BigDecimal otherCost,
                                                              BigDecimal newPriceQuotation,
                                                              BigDecimal newPricePerItem) {
        return BiddingPackageItemQuotation.builder()
                .companyId(companyId)
                .biddingCode(biddingPackageCode)
                .partCode(item.getPartCode())
                .type(QuotationTypeEnum.NEGOTIATION_PROTOCOL.getValue())
                .vendorId(item.getVendorId())
                .vendorName(item.getVendorName())
                .producer(item.getProducer())
                .pricePerItem(item.getPricePerItem())
                .newPricePerItem(newPricePerItem)
                .quantity(item.getQuantity())
                .salePrice(item.getSalePrice())
                .tax(item.getTax())
                .note(item.getNote())
                .currencyUnit(item.getCurrencyUnit())
                .biddingCode(item.getBiddingCode())
                .packCost(packCost)
                .otherCost(otherCost)
                .newPriceQuotation(newPriceQuotation)
                .reOffer(item.getReOffer())
                .build();
    }

    @Transactional
    public void createQuotation(Long companyId, String actor, Long vendorSelectionPlanId, String biddingPackageCode,
                                List<VspPartCreateCommand.VspItemCreateCommand> commands, String vendorId, String reOffer, String type) {
// create or update
//        update vendor selection plan info for bidding package item
        List<VspPartCreateDto> createDtos = new ArrayList<>();
        Map<String, List<VspPartCreateCommand.VspItemCreateCommand>> map = new HashMap<>();
        for (VspPartCreateCommand.VspItemCreateCommand item : commands) {
            if (!map.containsKey(item.getPartCode())) {
                map.put(item.getPartCode(), new ArrayList<>());
            }
            map.get(item.getPartCode()).add(item);
        }

        for (Map.Entry<String, List<VspPartCreateCommand.VspItemCreateCommand>> entry : map.entrySet()) {
            VspPartCreateDto createDto = VspPartCreateDto.builder()
                    .actor(actor)
                    .vendorSelectionPlanId(vendorSelectionPlanId)
                    .biddingPackageCode(biddingPackageCode)
                    .partCode(entry.getKey())
                    .items(entry.getValue())
                    .vendorId(vendorId)
                    .reOffer(reOffer)
                    .type(type)
                    .build();
            createDtos.add(createDto);
        }
        applicationEventPublisher.publishEvent(new VspPartQuotationCreateUpdateEvent(companyId, createDtos));
    }

    //@Transactional(readOnly = true)
    public List<VspPartDto> filterItemsByParts(Long companyId, Long vendorSelectionPlanId, String query, String level) {
        if (StringUtils.isEmpty(query)) {
            query = null;
        }
        List<VendorSelectionPlanPart> vspParts = vspPartRepository.findByCompanyIdAndVendorSelectionPlanId
                (companyId, vendorSelectionPlanId);
        List<VspPartDto> vspPartDtos = MapperUtils.map(vspParts, VspPartDto.class);

        if (Constants.PART_LEVEL.equals(level)) {
            return vspPartDtos;
        }
        List<BiddingPackageItem> bpItems = biddingPackageItemRepository.findByCompanyIdAndVendorSelectionPlanId
                (companyId, vendorSelectionPlanId, query);

        // Fallback: dữ liệu cũ chưa back-fill vendor_selection_plan_id / part_code →
        // tra theo bidding_package_code của VSP. Chỉ áp dụng khi VSP có đúng 1 part
        // để tránh phân bổ sai khi gói thầu chia nhiều phần.
        if (bpItems.isEmpty() && vspPartDtos.size() == 1) {
            VendorSelectionPlan vsp = vendorSelectionPlanRepository.findById(vendorSelectionPlanId).orElse(null);
            if (vsp != null && StringUtils.isNotEmpty(vsp.getBiddingPackageCode())) {
                bpItems = biddingPackageItemRepository
                        .findByCompanyIdAndBiddingPackageCode(companyId, vsp.getBiddingPackageCode());
            }
        }

        for (VspPartDto part : vspPartDtos) {
            part.setItems(new ArrayList<>());
            List<BiddingPackageItem> items;
            if (vspPartDtos.size() == 1) {
                items = new ArrayList<>(bpItems);
            } else {
                items = bpItems.stream()
                        .filter(item -> part.getPartCode().equals(item.getPartCode()))
                        .collect(Collectors.toList());
            }
            part.getItems().addAll(items);
        }
        return vspPartDtos;
    }

    //@Transactional(readOnly = true)
    public VspPartItemsDto filterItemsByPartsV2(Long companyId, Long vendorSelectionPlanId, String query, String part,
                                                Pageable pageable) {
        if (StringUtils.isEmpty(query)) {
            query = "#";
        }
        if (StringUtils.isEmpty(part)) {
            part = Constants.DEFAULT_PART;
        }
        Optional<VendorSelectionPlanPart> vspPartOptional = vspPartRepository.findByCompanyIdAndVendorSelectionPlanIdAndPartCode
                (companyId, vendorSelectionPlanId, part);
        if (vspPartOptional.isEmpty()) {
            throw new BusinessException("vsp_part_not_found");
        }
        VendorSelectionPlanPart vendorSelectionPlanPart = vspPartOptional.get();
        VspPartItemsDto dto = MapperUtils.map(vendorSelectionPlanPart, VspPartItemsDto.class);
        Page<BiddingPackageItem> paged = biddingPackageItemRepository.findByItemsByPart(
                companyId, vendorSelectionPlanId, query, part, pageable);
        Page items = new PageImpl<>(paged.getContent(), pageable, paged.getTotalElements());
        PageResponse result = new PageResponse(items);
        dto.setItems(result);
        return dto;
    }

    private void removeByVendorSelectionPlan(Long companyId, Long vendorSelectionPlanId) {
        List<VendorSelectionPlanPart> vspParts = vspPartRepository.findByCompanyIdAndVendorSelectionPlanId
                (companyId, vendorSelectionPlanId);
        vspPartRepository.deleteAll(vspParts);
    }

    //@Transactional(readOnly = true)
    public List<VspPartQuotationDto> filterItemsByBiddingCodeAndVendorIds(Long companyId, String biddingPackageCode,
                                                                          List<String> vendorIds, List<String> type) {

//        List<BiddingPackageItemQuotation> checkQuotation = biddingPackageItemQuotationRepository.findByVendorIdInAndBiddingCode(vendorIds, biddingPackageCode);
        List<BiddingPackageItemQuotation> checkQuotation = determineQuotationOfItems(vendorIds, biddingPackageCode, type);

        Optional<VendorSelectionPlan> check = vendorSelectionPlanRepository.findByBiddingPackageCodeAndStatus(biddingPackageCode, Constants.ENTITY_ACTIVE);

        if (check.isEmpty()) {
            throw new BusinessException("vsp_part_not_found");
        }

        Long vendorSelectionPlanId = check.get().getId();

//        if (StringUtils.isEmpty(vendorId)) {
//            throw new BusinessException("vsp_part_not_found");
//        }
        List<VendorSelectionPlanPart> vspParts = vspPartRepository.findByVendorSelectionPlanId
                (vendorSelectionPlanId);
        List<VspPartQuotationDto> vspPartDtos = MapperUtils.map(vspParts, VspPartQuotationDto.class);

        List<BiddingPackageItem> bpItems = biddingPackageItemRepository.findVendorSelectionPlanId
                (vendorSelectionPlanId);

        for (VspPartQuotationDto part : vspPartDtos) {
            List<BiddingPackageItemQuotationDto> list = new ArrayList<>();

            part.setItems(new ArrayList<>());
            List<BiddingPackageItem> items = bpItems.stream()
                    .filter(item -> part.getPartCode().equals(item.getPartCode()))
                    .collect(Collectors.toList());

            for (BiddingPackageItem item : items) {
                if (checkQuotation.size() == 0) {
                    BiddingPackageItemQuotationDto biddingPackageItemQuotationDto = MapperUtils.map(item, BiddingPackageItemQuotationDto.class);
                    biddingPackageItemQuotationDto.setPriceQuotation(null);
                    list.add(biddingPackageItemQuotationDto);
                } else {
                    for (BiddingPackageItemQuotation quo : checkQuotation) {
                        if (CompareUtil.compare(item.getId(), quo.getItemId()) && CompareUtil.compare(item.getPartCode(), quo.getPartCode())) {
                            BiddingPackageItemQuotationDto biddingPackageItemQuotationDto = MapperUtils.map(item, BiddingPackageItemQuotationDto.class);
                            part.setPackCost(quo.getPackCost());
                            part.setOtherCost(quo.getOtherCost());
                            biddingPackageItemQuotationDto.setPriceQuotation(quo.getPriceQuotation());
                            biddingPackageItemQuotationDto.setPricePerItem(quo.getPricePerItem());
                            biddingPackageItemQuotationDto.setProducer(quo.getProducer());
                            biddingPackageItemQuotationDto.setState(quo.getState());
                            biddingPackageItemQuotationDto.setVendorId(quo.getVendorId());
                            biddingPackageItemQuotationDto.setTax(quo.getTax());
                            biddingPackageItemQuotationDto.setNewPriceQuotation(quo.getNewPriceQuotation());
                            biddingPackageItemQuotationDto.setNewPricePerItem(quo.getNewPricePerItem());
                            biddingPackageItemQuotationDto.setNewPricePerItemPortal(quo.getNewPricePerItemPortal());
                            biddingPackageItemQuotationDto.setQuantity(quo.getQuantity());
                            biddingPackageItemQuotationDto.setSalePrice(quo.getSalePrice());
                            biddingPackageItemQuotationDto.setNote(quo.getNote());
                            biddingPackageItemQuotationDto.setCurrencyUnit(quo.getCurrencyUnit());
                            biddingPackageItemQuotationDto.setType(quo.getType());
                            biddingPackageItemQuotationDto.setQuantity(item.getQuantity() != null ? item.getQuantity() : BigDecimal.ZERO);
                            list.add(biddingPackageItemQuotationDto);
                        }
                    }
                }

            }
            part.getItems().addAll(list);
        }
        return vspPartDtos.stream()
                .filter(o -> !o.getItems().isEmpty())
                .collect(Collectors.toList());

    }

    private List<BiddingPackageItemQuotation> determineQuotationOfItems(List<String> vendorIds,
                                                                        String biddingPackageCode,
                                                                        List<String> type) {
        List<BiddingPackageItemQuotation> itemQuotations = biddingPackageItemQuotationRepository.findByVendorIdInAndBiddingCodeAndTypeIn
                (vendorIds, biddingPackageCode, type);
//        FIXME determine level to get quotation of item

        List<BiddingPackageItemQuotation> quotationOfItemsInAdjust = itemQuotations
                .stream()
                .filter(o -> CompareUtil.compare(o.getType(), QuotationTypeEnum.ADJUST.getValue()))
                .collect(Collectors.toList());

        List<BiddingPackageItemQuotation> quotationOfItemsInVendorDoc = itemQuotations
                .stream()
                .filter(o -> CompareUtil.compare(o.getType(), QuotationTypeEnum.VENDOR_DOC.getValue()))
                .collect(Collectors.toList());

        List<BiddingPackageItemQuotation> quotationOfItemsInNegotiationProtocol = itemQuotations
                .stream()
                .filter(o -> CompareUtil.compare(o.getType(), QuotationTypeEnum.NEGOTIATION_PROTOCOL.getValue()))
                .collect(Collectors.toList());
        List<BiddingPackageItemQuotation> oldQuotationOfItems = itemQuotations
                .stream()
                .filter(o -> CompareUtil.compare(o.getType(), QuotationTypeEnum.COMMON.getValue()))
                .collect(Collectors.toList());
        if (quotationOfItemsInNegotiationProtocol.size() > 0) {
            return quotationOfItemsInNegotiationProtocol;
        } else if (quotationOfItemsInAdjust.size() > 0) {
            return quotationOfItemsInAdjust;
        } else if (quotationOfItemsInVendorDoc.size() > 0) {
            return quotationOfItemsInVendorDoc;
        }
        return oldQuotationOfItems;
    }

    //@Transactional(readOnly = true)
    public List<VspPartQuotationDto> findQuotationItemsByBiddingPackage(Long companyId, String biddingPackageCode, String reOffer) {
// lay thong tin bao gia cua cac nha thau cho cac phan
        List<BiddingPackageItemQuotation> quotationItems = biddingPackageItemQuotationRepository
                .findByStateAndBiddingCode(QUOTED, biddingPackageCode);

        Optional<VendorSelectionPlan> check = vendorSelectionPlanRepository.findByBiddingPackageCodeAndStatus
                (biddingPackageCode, Constants.ENTITY_ACTIVE);

        if (check.isEmpty()) {
            throw new BusinessException("vsp_part_not_found");
        }

        Long vendorSelectionPlanId = check.get().getId();

        List<VendorSelectionPlanPart> vspParts = vspPartRepository.findByVendorSelectionPlanId
                (vendorSelectionPlanId);
        List<VspPartQuotationDto> vspPartDtos = MapperUtils.map(vspParts, VspPartQuotationDto.class);

        List<BiddingPackageItem> bpItems = biddingPackageItemRepository.findVendorSelectionPlanId
                (vendorSelectionPlanId);
        for (VspPartQuotationDto part : vspPartDtos) {
            List<BiddingPackageItemQuotationDto> list = new ArrayList<>();

            part.setItems(new ArrayList<>());
            List<BiddingPackageItem> items = bpItems.stream()
                    .filter(item -> part.getPartCode().equals(item.getPartCode()))
                    .collect(Collectors.toList());

            for (BiddingPackageItem item : items) {

                if (quotationItems.size() == 0) {
                    BiddingPackageItemQuotationDto biddingPackageItemQuotationDto = MapperUtils.map(item, BiddingPackageItemQuotationDto.class);
                    biddingPackageItemQuotationDto.setPriceQuotation(null);
                    list.add(biddingPackageItemQuotationDto);
                } else {
                    for (BiddingPackageItemQuotation quo : quotationItems) {
                        if (CompareUtil.compare(item.getId(), quo.getItemId())) {
                            BiddingPackageItemQuotationDto biddingPackageItemQuotationDto = MapperUtils.map(item, BiddingPackageItemQuotationDto.class);
                            part.setPackCost(quo.getPackCost());
                            part.setOtherCost(quo.getOtherCost());
                            biddingPackageItemQuotationDto.setPriceQuotation(quo.getPriceQuotation());
                            biddingPackageItemQuotationDto.setPricePerItem(quo.getPricePerItem());
                            biddingPackageItemQuotationDto.setProducer(quo.getProducer());
                            biddingPackageItemQuotationDto.setState(quo.getState());
                            biddingPackageItemQuotationDto.setVendorId(quo.getVendorId());
                            biddingPackageItemQuotationDto.setTax(quo.getTax());
                            biddingPackageItemQuotationDto.setNewPriceQuotation(quo.getNewPriceQuotation());
                            biddingPackageItemQuotationDto.setNewPricePerItem(quo.getNewPricePerItem());
                            biddingPackageItemQuotationDto.setNewPricePerItemPortal(quo.getNewPricePerItemPortal());
                            biddingPackageItemQuotationDto.setQuantity(quo.getQuantity());
                            biddingPackageItemQuotationDto.setSalePrice(quo.getSalePrice());
                            biddingPackageItemQuotationDto.setNote(quo.getNote());
                            biddingPackageItemQuotationDto.setCurrencyUnit(quo.getCurrencyUnit());
                            biddingPackageItemQuotationDto.setQuantity(item.getQuantity() != null ? item.getQuantity() : BigDecimal.ZERO);
                            biddingPackageItemQuotationDto.setVendorName(quo.getVendorName());
                            if (quo.getState().equals(QUOTED)) {
                                list.add(biddingPackageItemQuotationDto);
                            }
                        }
                    }
                }

            }
            part.getItems().addAll(list);
        }
        return vspPartDtos.stream()
                .filter(o -> !o.getItems().isEmpty())
                .collect(Collectors.toList());
    }

    //@Transactional(readOnly = true)
    public List<VspPartQuotationDto> filterItemsByBiddingCode(Long companyId, String uid, String biddingPackageCode,
                                                              String vendorId, String reOffer, String type, List<String> partCodes) {
        //bài toán cần giải quyết
        //lấy dữ liệu báo giá theo lần thứ k
        //nếu không có dữ liệu thì so sánh k với 0
        //nếu k khác 0 nghĩa là báo giá lại thì lấy báo giá lần đầu (lần thứ 0)
        //dựa theo xử lý tình huống sau đánh giá, lấy được thông tin nhà thầu nào được mời chào lại giá
        //sau đó, mapping để hiển thị tương ứng
        //nếu k == 0 thì lấy thông tin hàng hóa dịch vụ để thực hiện báo giá lần 0
        //nếu có dữ liệu trả về báo giá lần thứ k thì lấy dữ liệu ra hiển thị
        //bài toán lấy dữ liệu theo loại type
        //FE truyền lên tham số type
        //lấy dữ liệu theo type
        //nếu không có dữ liệu theo type thì lấy mức thấp hơn để trả về
        //cấu trúc bậc level
        //        trường hợp báo giá lần 0
        //báo giá trên web-portal < báo giá tại hồ sơ nhà thầu < hiệu chỉnh báo giá <  biên bản đàm phán
        //        trường hợp chào lại giá
        //báo giá trên web-portal <  báo giá tại hồ sơ nhà thầu <  báo giá lại < hiệu chỉnh báo giá  < biên bản đàm phán
        //kết hợp 2 bài toán trên để ra kết quả đúng
        BiddingPackage biddingPackage = biddingPackageRepository.findByCode(biddingPackageCode)
                .orElseThrow(()->new BusinessException("BiddingPackage not found with code: "+ biddingPackageCode));
//        if(biddingPackage.getType()!=null
//        && Constants.PURCHASE_REGULAR.equalsIgnoreCase(biddingPackage.getType())){
//            return null;
//        }else {
            if (StringUtils.isEmpty(type)) {
                type = "COMMON";
            }
            if (StringUtils.isEmpty(reOffer)) {
                reOffer = "0";
            }
            List<BiddingPackageItemQuotation> fullQuotationOfItems = biddingPackageItemQuotationRepository.findByVendorIdAndBiddingCode
                    (vendorId, biddingPackageCode);

//        lay thong tin chao lai gia cua nha thau theo phan
            if (CompareUtil.compare("RE_OFFER", type) && partCodes != null && partCodes.size() > 0) {
                fullQuotationOfItems = biddingPackageItemQuotationRepository.findByVendorIdAndBiddingCodeAndPartCodeInAndType
                        (vendorId, biddingPackageCode, partCodes.stream().collect(Collectors.toSet()), type);
            }

//        TODO resolve logic filter by part code duplicate
            if (partCodes != null && partCodes.size() > 0) {
                fullQuotationOfItems = fullQuotationOfItems.stream()
                        .filter(o -> partCodes.contains(o.getPartCode()))
                        .collect(Collectors.toList());
            }
            List<BiddingPackageItemQuotation> quotationOfItemsByType = determineQuotationByLevelType(fullQuotationOfItems, type);

            Optional<VendorSelectionPlan> vendorSelectionPlanOptional = vendorSelectionPlanRepository.findByBiddingPackageCodeAndStatus
                    (biddingPackageCode, Constants.ENTITY_ACTIVE);

            if (vendorSelectionPlanOptional.isEmpty()) {
                throw new BusinessException("vendor_selection_plan_not_found");
            }

            Long vendorSelectionPlanId = vendorSelectionPlanOptional.get().getId();

            List<VendorSelectionPlanPart> vspParts = vspPartRepository.findByVendorSelectionPlanId
                    (vendorSelectionPlanId);

            List<VspPartQuotationDto> vspPartDtos = MapperUtils.map(vspParts, VspPartQuotationDto.class);

            List<BiddingPackageItem> bpItems = biddingPackageItemRepository.findVendorSelectionPlanId
                    (vendorSelectionPlanId);

            for (VspPartQuotationDto part : vspPartDtos) {
                List<BiddingPackageItemQuotationDto> list = new ArrayList<>();

                part.setItems(new ArrayList<>());
                if (part.getReOffer() == null) {
                    part.setReOffer(false);
                }
                List<BiddingPackageItem> items = bpItems.stream()
                        .filter(item -> part.getPartCode().equals(item.getPartCode()))
                        .collect(Collectors.toList());

                list = findQuotationOfItemsInNormalCase(items, quotationOfItemsByType, reOffer, type, vendorId, part, biddingPackageCode, list);

                if (quotationOfItemsByType.size() == 0 && !CompareUtil.compare(reOffer, "0")) {
                    List<BiddingPackageItemQuotationDto> result = findQuotationOfItemsInHandleSituationLetter
                            (companyId, biddingPackageCode, reOffer, list, part);
                    part.getItems().addAll(result);
                } else {
                    part.getItems().addAll(list);
                }
            }

//        determine quote price of items by vendor is confirmed
            Boolean confirmed = Boolean.FALSE;
            if (vspPartDtos.size() > 0) {
                List<BiddingPackageItemQuotationDto> items = vspPartDtos.get(0).getItems();
                if (items.size() > 0) {
                    String stateOfItem = items.get(0).getState();
                    String typeOfItem = items.get(0).getType();
                    if (QUOTED.equals(stateOfItem) && CompareUtil.compare(typeOfItem, type)) {
                        confirmed = Boolean.TRUE;
                    }
                }
            }
            for (VspPartQuotationDto item : vspPartDtos) {
                item.setConfirmed(confirmed);
            }

            // tinh toan lai tong gia tri cac phan
            List<VspPartQuotationDto> calculatedPartQuotation = reCalculateAmount(vspPartDtos);

            Optional<BidsOpenReport> bidsOpenReportOptional = bidsOpenReportRepository.findByCompanyIdAndBiddingPackageCodeAndTypeAndStatus
                    (companyId, biddingPackageCode, "BIDS_OPEN_REPORT", com.xdp.lib.utils.Constants.ENTITY_ACTIVE);
            if (bidsOpenReportOptional.isPresent()) {
                List<BidsBaseInfoDto> bidsBaseInfoDtos = bidsBaseInfoService.filterByBidsOpenReport(companyId, bidsOpenReportOptional.get().getId() + "", null);
                for (VspPartQuotationDto item : calculatedPartQuotation) {
                    item.setBidsBaseInfoDtos(bidsBaseInfoDtos);
                }
                if (partCodes != null && partCodes.size() > 0) {
                    return calculatedPartQuotation.stream()
                            .filter(vspPartQuotationDto ->
                                    partCodes.contains(vspPartQuotationDto.getPartCode()))
                            .collect(Collectors.toList());
                }
            }

            return calculatedPartQuotation;
        }
//    }

    //@Transactional(readOnly = true)
    public Map<String, List<VspPartQuotationDto>> findQuotationOfVendor
    (Long companyId, String biddingPackageCode, List<String> type, String state, String reOffer) {
//  thực hiện tính toán báo giá của tất cả các nhà thầu của tất cả các phần ở hồ sơ nhà thầu
        List<BiddingPackageItemQuotation> itemQuotations = biddingPackageItemQuotationRepository.findByBiddingCodeAndTypeInAndStateAndReOffer
                (biddingPackageCode, type, state, reOffer);
        List<BiddingPackageItemQuotation> finalItemQuotations = itemQuotations;
//        lay du lieu bao gia de xu ly man hinh dieu chinh du toan
        if (List.of(QuotationTypeEnum.VENDOR_DOC.getValue(), QuotationTypeEnum.ADJUST.getValue()).containsAll(type)) {
            finalItemQuotations = determineQuotationByLevelType(itemQuotations, QuotationTypeEnum.VENDOR_DOC.getValue());
        }
        Map<String, Map<String, List<BiddingPackageItemQuotation>>> mapOfPart = new HashMap<>();

        for (BiddingPackageItemQuotation itemQuotation : finalItemQuotations) {
            if (!mapOfPart.containsKey(itemQuotation.getVendorId())) {
                mapOfPart.put(itemQuotation.getVendorId(), new HashMap<>());
            }
            if (!mapOfPart.get(itemQuotation.getVendorId()).containsKey(itemQuotation.getPartCode())) {
                mapOfPart.get(itemQuotation.getVendorId()).put(itemQuotation.getPartCode(), new ArrayList<>());
            }
            mapOfPart.get(itemQuotation.getVendorId()).get(itemQuotation.getPartCode()).add(itemQuotation);
        }

        Map<String, List<VspPartQuotationDto>> quotationOfVendor = new HashMap<>();

        List<VspPartQuotationDto> quotationByPart = new ArrayList<>();

        for (Map.Entry<String, Map<String, List<BiddingPackageItemQuotation>>> entry : mapOfPart.entrySet()) {
            for (Map.Entry<String, List<BiddingPackageItemQuotation>> entryOfPart : entry.getValue().entrySet()) {
                List<BiddingPackageItemQuotationDto> items = MapperUtils.map(entryOfPart.getValue(), BiddingPackageItemQuotationDto.class);
                VspPartQuotationDto partCreateDto = VspPartQuotationDto.builder()
                        .partCode(entryOfPart.getKey())
                        .vendorCode(entry.getKey())
                        .items(items)
                        .build();
                quotationByPart.add(partCreateDto);

                if (!quotationOfVendor.containsKey(entry.getKey())) {
                    quotationOfVendor.put(entry.getKey(), new ArrayList<>());
                }
                quotationOfVendor.get(entry.getKey()).add(partCreateDto);
            }
        }
        for (Map.Entry<String, List<VspPartQuotationDto>> entry : quotationOfVendor.entrySet()) {
            List<VspPartQuotationDto> calculatedVspPartQuotations = reCalculateAmount(entry.getValue());
            quotationOfVendor.put(entry.getKey(), calculatedVspPartQuotations);
        }
        return quotationOfVendor;
    }

    public List<VspPartQuotationDto> reCalculateAmount(List<VspPartQuotationDto> vspPartDtos) {
        // tinh toan lai tong gia tri cac phan
        for (VspPartQuotationDto item : vspPartDtos) {
            BigDecimal generalNetPrice = BigDecimal.ZERO;
            BigDecimal generalTotalAmount = BigDecimal.ZERO;
            BigDecimal generalPreAmount = BigDecimal.ZERO;

            BigDecimal otherCost = item.getOtherCost() == null ? BigDecimal.ZERO : item.getOtherCost();
            BigDecimal packCost = item.getPackCost() == null ? BigDecimal.ZERO : item.getPackCost();
            if (item.getItems() != null && item.getItems().size() > 0) {
                if (otherCost.compareTo(BigDecimal.ZERO) == 0) {
                    otherCost = item.getItems().get(0).getOtherCost() == null ? BigDecimal.ZERO : item.getItems().get(0).getOtherCost();
                }
                if (packCost.compareTo(BigDecimal.ZERO) == 0) {
                    packCost = item.getItems().get(0).getPackCost() == null ? BigDecimal.ZERO : item.getItems().get(0).getPackCost();
                }
            }
            BigDecimal generalTaxAmount = BigDecimal.ZERO;
            for (BiddingPackageItemQuotationDto itemQuotationDto : item.getItems()) {
                BigDecimal pricePerItem = itemQuotationDto.getPricePerItem() == null ? BigDecimal.ZERO : itemQuotationDto.getPricePerItem();
                BigDecimal newPricePerItem = itemQuotationDto.getNewPricePerItem() == null ? pricePerItem : itemQuotationDto.getNewPricePerItem();
                BigDecimal salePrice = itemQuotationDto.getSalePrice() == null ? BigDecimal.ZERO : itemQuotationDto.getSalePrice();
                BigDecimal tax = itemQuotationDto.getTax() == null ? BigDecimal.ZERO : itemQuotationDto.getTax();
                BigDecimal quantity = itemQuotationDto.getQuantity() == null ? BigDecimal.ZERO : itemQuotationDto.getQuantity();
                BigDecimal netPrice = newPricePerItem.multiply(quantity);
                BigDecimal preAmount = newPricePerItem.multiply(quantity).subtract(salePrice);
                BigDecimal tempTaxAmount = netPrice.multiply(tax).divide(BigDecimal.valueOf(100));
                BigDecimal priceQuotation = preAmount.add(tempTaxAmount);
                generalPreAmount = generalPreAmount.add(preAmount);
                generalTotalAmount = generalTotalAmount.add(priceQuotation);
                generalNetPrice = generalNetPrice.add(netPrice);
                generalTaxAmount = generalTaxAmount.add(tempTaxAmount);
            }
            item.setGeneralTotalAmount(generalTotalAmount.add(otherCost.add(packCost)));
            item.setGeneralPreAmount(generalPreAmount);
            item.setGeneralNetPrice(generalNetPrice);
            item.setGeneralTaxAmount(generalTaxAmount);
        }
        return vspPartDtos;
    }

    private List<BiddingPackageItemQuotationDto> findQuotationOfItemsInNormalCase
            (List<BiddingPackageItem> items, List<BiddingPackageItemQuotation> quotationOfItemsByType, String reOffer,
             String type, String vendorId, VspPartQuotationDto part, String biddingPackageCode, List<BiddingPackageItemQuotationDto> list) {
        for (BiddingPackageItem item : items) {
            if (quotationOfItemsByType.size() == 0) {
                //return thông tin mặc định của báo giá ban đầu
                if (!CompareUtil.compare(reOffer, "0")) {
                    List<BiddingPackageItemQuotation> checkQuotationRoot = biddingPackageItemQuotationRepository
                            .findByVendorIdAndBiddingCodeAndReOffer(vendorId, biddingPackageCode, "0");

                    List<BiddingPackageItemQuotation> rootQuotationOfItemsByLevel = determineQuotationByLevelType(checkQuotationRoot, type);

                    for (BiddingPackageItemQuotation quo : rootQuotationOfItemsByLevel) {
                        if (CompareUtil.compare(item.getId(), quo.getItemId())) {
                            BiddingPackageItemQuotationDto biddingPackageItemQuotationDto = buildItemQuotationDto(item, quo, part);
                            list.add(biddingPackageItemQuotationDto);
                        }
                    }
                    //return thông tin mặc định
                } else {
                    BiddingPackageItemQuotationDto biddingPackageItemQuotationDto = MapperUtils.map(item, BiddingPackageItemQuotationDto.class);
                    biddingPackageItemQuotationDto.setPriceQuotation(null);
                    list.add(biddingPackageItemQuotationDto);
                }

            } else {
                //return thông tin mặc định của báo giá ban đầu
                for (BiddingPackageItemQuotation quo : quotationOfItemsByType) {
                    if (CompareUtil.compare(item.getId(), quo.getItemId())) {
                        BiddingPackageItemQuotationDto biddingPackageItemQuotationDto = buildItemQuotationDto(item, quo, part);
                        list.add(biddingPackageItemQuotationDto);
                    }
                }
            }
        }
        return list;
    }

    private BiddingPackageItemQuotationDto buildItemQuotationDto(BiddingPackageItem item, BiddingPackageItemQuotation quo, VspPartQuotationDto part) {
        BiddingPackageItemQuotationDto biddingPackageItemQuotationDto = MapperUtils.map(item, BiddingPackageItemQuotationDto.class);
        if (quo.getReOffer() == null) {
            quo.setReOffer("0");
        }
        part.setPackCost(quo.getPackCost());
        part.setOtherCost(quo.getOtherCost());
        BigDecimal pricePerItem = quo.getPricePerItem() == null ? BigDecimal.ZERO : quo.getPricePerItem();
        BigDecimal newPricePerItem = quo.getNewPricePerItem() == null ? pricePerItem : quo.getNewPricePerItem();
        BigDecimal tax = quo.getTax() == null ? BigDecimal.ZERO : quo.getTax();
        BigDecimal quantity = quo.getQuantity() == null ? BigDecimal.ZERO : quo.getQuantity();
        BigDecimal salePrice = quo.getSalePrice() == null ? BigDecimal.ZERO : quo.getSalePrice();
        BigDecimal preAmount = newPricePerItem.multiply(quantity).subtract(salePrice);
        BigDecimal priceQuotation = (newPricePerItem.multiply(quantity).multiply(BigDecimal.valueOf(100).add(tax)))
                .divide(BigDecimal.valueOf(100))
                .subtract(salePrice);
        biddingPackageItemQuotationDto.setPriceQuotation(priceQuotation);
        biddingPackageItemQuotationDto.setPricePerItem(quo.getPricePerItem());
        biddingPackageItemQuotationDto.setVendorId(quo.getVendorId());
        biddingPackageItemQuotationDto.setProducer(quo.getProducer());
        biddingPackageItemQuotationDto.setState(quo.getState());
        biddingPackageItemQuotationDto.setNewPricePerItemPortal(quo.getNewPricePerItemPortal());
        biddingPackageItemQuotationDto.setQuantity(quantity);
        biddingPackageItemQuotationDto.setPartCode(quo.getPartCode());
        biddingPackageItemQuotationDto.setSalePrice(salePrice);
        biddingPackageItemQuotationDto.setNote(quo.getNote());
        biddingPackageItemQuotationDto.setCurrencyUnit(quo.getCurrencyUnit());
        biddingPackageItemQuotationDto.setTax(tax);
        biddingPackageItemQuotationDto.setReOffer(quo.getReOffer());
        biddingPackageItemQuotationDto.setPreAmount(preAmount);
        biddingPackageItemQuotationDto.setNewPricePerItem(quo.getNewPricePerItem());
        biddingPackageItemQuotationDto.setType(quo.getType());
        biddingPackageItemQuotationDto.setItemId(item.getId());
        return biddingPackageItemQuotationDto;
    }

    private List<BiddingPackageItemQuotationDto> findQuotationOfItemsInHandleSituationLetter
            (Long companyId, String biddingPackageCode, String reOffer, List<BiddingPackageItemQuotationDto> list, VspPartQuotationDto part) {
        List<EvaluationDocumentCheckDto> checkCreate = new ArrayList<>();
        List<BiddingPackageItemQuotationDto> result = new ArrayList<>();
        List<HsLetterShortDto> shortDto = handleSituationLetterService.filterVendorsByBiddingPackage
                (companyId, biddingPackageCode, "RE_OFFER", "PROPOSE", true,
                        "SENT", null, reOffer);

        for (HsLetterShortDto vendorOffer : shortDto) {
            for (HandleSituationVendorDto vendor : vendorOffer.getVendors()) {
                EvaluationDocumentCheckDto dto1 = new EvaluationDocumentCheckDto();
                dto1.setVendorName(vendor.getVendorName());
                dto1.setVendorCode(vendor.getVendorCode());
                dto1.setPartCode(vendor.getPartCode());
                checkCreate.add(dto1);
            }
        }

        for (BiddingPackageItemQuotationDto dto : list) {
            for (EvaluationDocumentCheckDto item : checkCreate) {
                if (dto.getVendorId().equals(item.getVendorCode()) && part.getPartCode().equals(item.getPartCode())) {
                    result.add(dto);
                }
            }
        }
        return result;
    }

    private List<BiddingPackageItemQuotation> determineQuotationByLevelType(List<BiddingPackageItemQuotation> quotations,
                                                                            String type) {
        List<String> level = new ArrayList<>();
        if (CompareUtil.compare(type, QuotationTypeEnum.COMMON.getValue())) {
            level.add("COMMON");
        } else if (CompareUtil.compare(type, QuotationTypeEnum.PORTAL.getValue())) {
            level.add("PORTAL");
            level.add("COMMON");
        } else if (CompareUtil.compare(type, QuotationTypeEnum.VENDOR_DOC.getValue())) {
            level.add("ADJUST");
            level.add("VENDOR_DOC");
            level.add("PORTAL");
            level.add("COMMON");
        } else if (CompareUtil.compare(type, QuotationTypeEnum.ADJUST.getValue())) {
            level.add("ADJUST");
            level.add("RE_OFFER");
            level.add("VENDOR_DOC");
            level.add("PORTAL");
            level.add("COMMON");
        } else if (CompareUtil.compare(type, QuotationTypeEnum.NEGOTIATION_PROTOCOL.getValue())) {
            level.add("NEGOTIATION_PROTOCOL");
            level.add("ADJUST");
            level.add("RE_OFFER");
            level.add("VENDOR_DOC");
            level.add("PORTAL");
            level.add("COMMON");
        } else if (CompareUtil.compare(type, QuotationTypeEnum.RE_OFFER.getValue())) {
            level.add("RE_OFFER");
            level.add("VENDOR_DOC");
            level.add("PORTAL");
            level.add("COMMON");
        }
        Map<String, List<BiddingPackageItemQuotation>> map = new LinkedHashMap<>();
        for (String item : level) {
            for (BiddingPackageItemQuotation quotationItem : quotations) {
                if (!map.containsKey(item)) {
                    map.put(item, new ArrayList<>());
                }
                if (CompareUtil.compare(quotationItem.getType(), item)) {
                    map.get(item).add(quotationItem);
                }
            }
        }

        if (CompareUtil.compare(type, "VENDOR_DOC")) {
            List<BiddingPackageItemQuotation> adjustQuotationOfItems = map.get("ADJUST");
            List<BiddingPackageItemQuotation> quotationOfItemsInVendorDoc = map.get("VENDOR_DOC");
            if (adjustQuotationOfItems != null && adjustQuotationOfItems.size() > 0) {
                return quotationOfItemsInVendorDocs(quotationOfItemsInVendorDoc, adjustQuotationOfItems);
            }
        }

        for (Map.Entry<String, List<BiddingPackageItemQuotation>> entry : map.entrySet()) {
            if (entry.getValue().size() > 0) {
                return entry.getValue();
            }
        }
        return quotations;
    }

    private List<BiddingPackageItemQuotation> quotationOfItemsInVendorDocs(List<BiddingPackageItemQuotation> quotationOfItemsInVendorDoc,
                                                                           List<BiddingPackageItemQuotation> adjustQuotationOfItems) {
        List<BiddingPackageItemQuotation> mappedQuotationOfItems = new ArrayList<>();
        if (quotationOfItemsInVendorDoc.size() == 0) {
            return adjustQuotationOfItems;
        }
        mappedQuotationOfItems.addAll(adjustQuotationOfItems);
        List<BiddingPackageItemQuotation> duplicateQuotationOfItems = new ArrayList<>();
        for (BiddingPackageItemQuotation adjustItem : adjustQuotationOfItems) {
            for (BiddingPackageItemQuotation vendorDocItem : quotationOfItemsInVendorDoc) {
                if (CompareUtil.compare(adjustItem.getVendorId(), vendorDocItem.getVendorId())
                        && CompareUtil.compare(adjustItem.getPartCode(), vendorDocItem.getPartCode())) {
                    duplicateQuotationOfItems.add(vendorDocItem);
                }
            }
        }

        if (duplicateQuotationOfItems.size() > 0) {
            List<String> itemIds = duplicateQuotationOfItems.stream().map(BiddingPackageItemQuotation::getId).collect(Collectors.toList());
            quotationOfItemsInVendorDoc = quotationOfItemsInVendorDoc.stream().filter(o -> !itemIds.contains(o.getId())).collect(Collectors.toList());
        }
        if (quotationOfItemsInVendorDoc.size() > 0) {
            mappedQuotationOfItems.addAll(quotationOfItemsInVendorDoc);
        }
        return mappedQuotationOfItems;
    }

    public List<CalculateQuotationDto> calculatePrice(Long companyId, String uid, String biddingPackageCode,
                                                      String vendorCode, String reOffer,
                                                      String type) {
        List<CalculateQuotationDto> result = new ArrayList<>();
        List<VspPartQuotationDto> listItem = filterItemsByBiddingCode(companyId, uid, biddingPackageCode, vendorCode, reOffer, type, null);

        for (VspPartQuotationDto dto : listItem) {
            CalculateQuotationDto calculateDto = new CalculateQuotationDto();
            calculateDto.setBiddingCode(biddingPackageCode);
            calculateDto.setVendorId(vendorCode);
            calculateDto.setPartCode(dto.getPartCode());
            calculateDto.setPackCost(dto.getPackCost());

            calculateDto.setOtherCost(dto.getOtherCost());

            BigDecimal totalPriceNotVAT = new BigDecimal(0);
            BigDecimal totalVAT = new BigDecimal(0);
            BigDecimal totalPriceVAT;
            BigDecimal packCost = dto.getPackCost();
            BigDecimal otherCost = dto.getOtherCost();

            for (BiddingPackageItemQuotationDto itemDto : dto.getItems()) {
                calculateDto.setSalePrice(itemDto.getSalePrice());
                if (itemDto.getNewPricePerItemPortal() != null && !reOffer.equals("0")) {
                    totalPriceNotVAT = totalPriceNotVAT.add(itemDto.getNewPricePerItemPortal()
                                    .multiply(itemDto.getQuantity() == null ? new BigDecimal(1) : itemDto.getQuantity()))
                            .subtract(itemDto.getSalePrice() == null ? new BigDecimal(0) : itemDto.getSalePrice());
                    totalVAT = totalVAT.add((itemDto.getNewPricePerItemPortal() == null ? new BigDecimal(1) : itemDto.getNewPricePerItemPortal())
                            .multiply(itemDto.getQuantity() == null ? new BigDecimal(1) : itemDto.getQuantity())
                            .multiply(itemDto.getTax() == null ? new BigDecimal(0) : itemDto.getTax())
                            .divide(new BigDecimal(100)));
                } else {
                    totalPriceNotVAT = totalPriceNotVAT.add((itemDto.getPricePerItem() == null ? new BigDecimal(1) : itemDto.getPricePerItem())
                                    .multiply(itemDto.getQuantity() == null ? new BigDecimal(1) : itemDto.getQuantity()))
                            .subtract(itemDto.getSalePrice() == null ? new BigDecimal(0) : itemDto.getSalePrice());
                    totalVAT = totalVAT.add((itemDto.getPricePerItem() == null ? new BigDecimal(1) : itemDto.getPricePerItem())
                            .multiply(itemDto.getQuantity() == null ? new BigDecimal(1) : itemDto.getQuantity())
                            .multiply(itemDto.getTax() == null ? new BigDecimal(0) : itemDto.getTax())
                            .divide(new BigDecimal(100)));
                }
            }
            totalPriceVAT = totalPriceNotVAT.add(totalVAT)
                    .add(packCost == null ? new BigDecimal(0) : packCost)
                    .add(otherCost == null ? new BigDecimal(0) : otherCost);

            calculateDto.setTotalPriceNotVAT(totalPriceNotVAT);
            calculateDto.setTotalVAT(totalVAT);
            calculateDto.setTotalPriceVAT(totalPriceVAT);
            result.add(calculateDto);
        }
        return result;
    }

    //@Transactional(readOnly = true)
    public VspQuotationDto findQuotationInfo(Long companyId, String biddingPackageCode, String reOffer) {
        Optional<VendorSelectionPlan> vendorSelectionPlanOptional = vendorSelectionPlanRepository
                .findByBiddingPackageCodeAndStatus(biddingPackageCode, Constants.ENTITY_ACTIVE);
        BiddingPackage biddingPackage = biddingPackageRepository.findByCode(biddingPackageCode)
                .orElseThrow(() -> new BusinessException("BiddingPackage not found with code: " + biddingPackageCode));
            if (vendorSelectionPlanOptional.isEmpty()) {
                throw new BusinessException("vsp_not_found");
            }

            VendorSelectionPlan vsp = vendorSelectionPlanOptional.get();
            Long vendorSelectionPlanId = vsp.getId();

            List<VspPartDto> vspPartDto = filterItemsByParts(companyId, vendorSelectionPlanId, null, null);

            VspQuotationDto vspQuotationDto = VspQuotationDto.builder()
                    .prNumbers(vsp.getPrNumbers())
                    .biddingPackageCode(biddingPackageCode)
                    .vspParts(vspPartDto)
                    .build();

            List<VspQuotationDto.VspPartQuotation> vspPartQuotations = new ArrayList<>();

            List<BiddingPackageItemQuotation> quotationItems = biddingPackageItemQuotationRepository
                    .findByStateAndBiddingCode(QUOTED, biddingPackageCode);

            for (VspPartDto part : vspPartDto) {
                Map<String, BigDecimal> totalPrice = new HashMap<>();
                Map<String, BigDecimal> adjustedEstimatePrice = new HashMap<>();
                Map<String, String> vendorName = new HashMap<>();

                for (BiddingPackageItem item : part.getItems()) {
                    BiddingPackageItemQuotationDto biddingPackageItemQuotationDto = MapperUtils.map(item, BiddingPackageItemQuotationDto.class);
                    if (quotationItems.size() == 0) {
                        biddingPackageItemQuotationDto.setPriceQuotation(null);
                    } else {
                        for (BiddingPackageItemQuotation quo : quotationItems) {
                            if (CompareUtil.compare(item.getId(), quo.getItemId())) {
                                vendorName.put(quo.getVendorId(), quo.getVendorName());
                                BigDecimal tax = quo.getTax() == null ? BigDecimal.ZERO : quo.getTax();
                                if (!totalPrice.containsKey(quo.getVendorId())) {
                                    totalPrice.put(quo.getVendorId(), quo.getPriceQuotation());
                                } else {
                                    BigDecimal price = totalPrice.get(quo.getVendorId());
                                    BigDecimal tempTotalPrice = price.add(quo.getPriceQuotation()
                                            .multiply((BigDecimal.valueOf(100L).add(tax))
                                                    .divide(BigDecimal.valueOf(100L))));
                                    totalPrice.put(quo.getVendorId(), tempTotalPrice);
                                }

//                            calculate adjust price of item by vendor
                                if (!adjustedEstimatePrice.containsKey(quo.getVendorId())) {
                                    BigDecimal newPriceQuotation = quo.getNewPriceQuotation() == null ?
                                            BigDecimal.ZERO :
                                            quo.getNewPriceQuotation();
                                    adjustedEstimatePrice.put(quo.getVendorId(), newPriceQuotation);
                                } else {
                                    BigDecimal adjustPrice = adjustedEstimatePrice.get(quo.getVendorId()) == null ?
                                            BigDecimal.ZERO
                                            : adjustedEstimatePrice.get(quo.getVendorId());
                                    BigDecimal newPriceQuotation = quo.getNewPriceQuotation() == null ?
                                            BigDecimal.ZERO :
                                            quo.getNewPriceQuotation();
                                    BigDecimal grantAdjustPrice = adjustPrice.add(newPriceQuotation
                                            .add(BigDecimal.valueOf(100L).add(tax))
                                            .divide(BigDecimal.valueOf(100L)));
                                    adjustedEstimatePrice.put(quo.getVendorId(), grantAdjustPrice);
                                }
                            }
                        }
                    }
                }

                for (String vendorId : totalPrice.keySet()) {
                    BigDecimal adjustEstimatePrice = adjustedEstimatePrice.get(vendorId) == null ?
                            BigDecimal.ZERO : adjustedEstimatePrice.get(vendorId);
                    BigDecimal tempTotalPrice = totalPrice.get(vendorId) == null ? BigDecimal.ZERO
                            : totalPrice.get(vendorId);

                    BigDecimal overestimatedPrice = adjustEstimatePrice.subtract(tempTotalPrice);
                    VspQuotationDto.VspPartQuotation vspPartQuotation = VspQuotationDto.VspPartQuotation.builder()
                            .partCode(part.getPartCode())
                            .vendorCode(vendorId)
                            .vendorName(vendorName.get(vendorId))
                            .totalPrice(tempTotalPrice)
                            .adjustedEstimatePrice(adjustEstimatePrice)
                            .overestimatedPrice(overestimatedPrice)
                            .build();
                    vspPartQuotations.add(vspPartQuotation);
                }
            }

            //        determine vendor is negotiating with company in each part of bidding package
            List<VendorEvaluationDto> vendorEvaluationDtos = StaticContextAccessor.getBean(EvaluationDocumentService.class)
                    .getAllResultByBiddingCode(companyId, null, biddingPackageCode, Constants.FINANCE_TYPE, Constants.FINANCE_EVALUATION, reOffer, "PASS", null, true);

            Map<String, VendorEvaluationDto> negotiatingVendor = new HashMap<>();
            for (VendorEvaluationDto item : vendorEvaluationDtos) {
                if ("YES".equalsIgnoreCase(item.getStatusNegotiation())) {
                    if (!negotiatingVendor.containsKey(item.getPartCode())) {
                        negotiatingVendor.put(item.getPartCode(), item);
                    } else {
                        if (Long.parseLong(item.getRank()) > Long.parseLong(negotiatingVendor.get(item.getPartCode()).getRank())) {
                            negotiatingVendor.put(item.getPartCode(), item);
                        }
                    }
                }
            }

            for (Map.Entry<String, VendorEvaluationDto> entry : negotiatingVendor.entrySet()) {
                for (VspQuotationDto.VspPartQuotation item : vspPartQuotations) {
                    if (entry.getKey().equals(item.getPartCode())
                            && CompareUtil.compare(entry.getValue().getVendorCode(), item.getVendorCode())) {
                        item.setIsNegotiate(true);
                    }
                }
            }
            vspQuotationDto.setVspPartQuotations(vspPartQuotations);
            return vspQuotationDto;

    }

    //@Transactional(readOnly = true)
    public List<PartQuotationDto> getPart(Long companyId, String biddingPackageCode) {
        List<PartQuotationDto> result = new ArrayList<>();
        List<BiddingPackageItemQuotation> checkQuotation = biddingPackageItemQuotationRepository.findByStateAndBiddingCode(QUOTED, biddingPackageCode);

        Optional<VendorSelectionPlan> check = vendorSelectionPlanRepository.findByBiddingPackageCodeAndStatus(biddingPackageCode, Constants.ENTITY_ACTIVE);

        if (check.isEmpty()) {
            return new ArrayList<>();
        }

        Long vendorSelectionPlanId = check.get().getId();
        List<VendorSelectionPlanPart> vspParts = vspPartRepository.findByVendorSelectionPlanId
                (vendorSelectionPlanId);

        List<BiddingPackageItem> bpItems = biddingPackageItemRepository.findVendorSelectionPlanId
                (vendorSelectionPlanId);

        for (VendorSelectionPlanPart part : vspParts) {

            Map<String, BigDecimal> totalPrice = new HashMap<>();
            Map<String, String> vendorName = new HashMap<>();
            List<BiddingPackageItem> items = bpItems.stream()
                    .filter(item -> part.getPartCode().equals(item.getPartCode()))
                    .collect(Collectors.toList());

            for (BiddingPackageItem item : items) {
                BiddingPackageItemQuotationDto biddingPackageItemQuotationDto = MapperUtils.map(item, BiddingPackageItemQuotationDto.class);
                if (checkQuotation.size() == 0) {
                    biddingPackageItemQuotationDto.setPriceQuotation(null);
                } else {
                    for (BiddingPackageItemQuotation quo : checkQuotation) {
                        if (CompareUtil.compare(item.getId(), quo.getItemId())) {
                            vendorName.put(quo.getVendorId(), quo.getVendorName());
                            BigDecimal tax = quo.getTax() == null ? BigDecimal.ZERO : quo.getTax();
                            if (!totalPrice.containsKey(quo.getVendorId())) {
                                totalPrice.put(quo.getVendorId(), quo.getPriceQuotation());
                            } else {
                                BigDecimal price = totalPrice.get(quo.getVendorId());
                                BigDecimal compute = price.add(quo.getPriceQuotation()
                                        .multiply((new BigDecimal(100).add(tax))
                                                .divide(new BigDecimal(100))));
                                totalPrice.put(quo.getVendorId(), compute);
                            }
                        }
                    }
                }
            }

            for (String vendorId : totalPrice.keySet()) {
                PartQuotationDto dto = new PartQuotationDto();
                dto.setPartCode(part.getPartCode());
                dto.setVendorCode(vendorId);
                dto.setVendorName(vendorName.get(vendorId));
                dto.setTotalPrice(totalPrice.get(vendorId));
                result.add(dto);
            }
        }
        return result;
    }

    public BigDecimal getCostEstimateByParts(Long cid, String uid, String biddingPackageCode, Set<String> partCodes) {
        Optional<VendorSelectionPlan> check = vendorSelectionPlanRepository.findByBiddingPackageCodeAndStatus(biddingPackageCode, Constants.ENTITY_ACTIVE);

        BiddingPackage biddingPackage = biddingPackageRepository.findByCode(biddingPackageCode)
                .orElseThrow(() -> new BusinessException("BiddingPackage not found with code: " + biddingPackageCode));
        if(biddingPackage.getType()!=null && Constants.PURCHASE_REGULAR.equalsIgnoreCase(biddingPackage.getType())){
            return null;
        }else {
            if (check.isEmpty()) {
                throw new BusinessException("vsp_part_not_found");
            }

            Long vendorSelectionPlanId = check.get().getId();

            List<VendorSelectionPlanPart> vspParts = vspPartRepository.findByVendorSelectionPlanId
                    (vendorSelectionPlanId);

            BigDecimal total = new BigDecimal(0);
            if (partCodes.size() == 0) {
                for (VendorSelectionPlanPart item : vspParts) {
                    total = total.add(item.getGeneralTotalAmount());
                }
            } else {
                for (String partCode : partCodes) {
                    for (VendorSelectionPlanPart item : vspParts) {
                        if (partCode.equals(item.getPartCode())) {
                            total = total.add(item.getGeneralTotalAmount());
                        }
                    }
                }
            }
            return total;
        }
    }

    @Transactional
    public void confirmQuotationOfItems(Long companyId, String actorId, String biddingPackageCode, QuotationItemConfirmCommand command) {
        List<BiddingPackageItemQuotation> itemQuotations = biddingPackageItemQuotationRepository.findByBiddingCodeAndVendorIdAndReOfferAndType
                (biddingPackageCode, command.getVendorCode(), command.getReOffer(), command.getType());
        if (itemQuotations.size() > 0) {
            Date now = Date.from(Instant.now());
            for (BiddingPackageItemQuotation item : itemQuotations) {
                item.setUpdateBy(actorId);
                item.setState(QUOTED);
                item.setModifiedDate(now);
            }
            biddingPackageItemQuotationRepository.saveAll(itemQuotations);
        }
    }

    //@Transactional(readOnly = true)
    public List<VspPartQuotationDto> findQuotationForContractorSelectionResult(Long companyId,
                                                                               String actorId,
                                                                               String biddingPackageCode,
                                                                               String reOffer) {
//        lay danh sach nha thau kien nghi trung thau o bien ban dam phan
        List<NegotiationContractReportDetailDto> successSuggestedVendors = StaticContextAccessor.getBean(NegotiationContractReportService.class)
                .getListVendorSuccessInPart
                        (companyId, actorId, biddingPackageCode, reOffer);
        List<VspPartQuotationDto> result = new ArrayList<>();
//        TODO refactor code filter quotation of vendors by list code
        for (NegotiationContractReportDetailDto item : successSuggestedVendors) {
            List<VspPartQuotationDto> vspPartQuotationDtos = filterItemsByBiddingCode
                    (companyId, actorId, biddingPackageCode, item.getVendorCode(), reOffer,
                            QuotationTypeEnum.NEGOTIATION_PROTOCOL.getValue(), null);
            result.addAll(vspPartQuotationDtos);
        }
        return result;
    }
}
