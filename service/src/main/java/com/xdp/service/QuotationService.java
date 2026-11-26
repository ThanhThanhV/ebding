package com.xdp.service;

import com.xdp.command.QuotationSearchDto;
import com.xdp.dto.QuotationDto;
import com.xdp.dto.QuotationItemDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.PriceBank;
import com.xdp.model.Quotation;
import com.xdp.model.QuotationItem;
import com.xdp.model.VendorUser;
import com.xdp.repository.QuotationItemRepository;
import com.xdp.repository.QuotationRepository;
import com.xdp.repository.SystemConfigRepository;
import com.xdp.repository.VendorUserRepository;
import com.xdp.utils.enums.QuotationEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class QuotationService {

    public final QuotationRepository quotationRepository;
    public final QuotationItemRepository quotationItemRepository;
    public final VendorUserRepository vendorUserRepository;
    public final SystemConfigRepository systemConfigRepository;
    public final SystemConfigService systemConfigService;
    public final ItemCatalogV2Service itemCatalogV2;
//    public Page<QuotationItem> itemFilterPortal(Long cid, String uid, QuotationSearchDto payload,
//                                          Pageable pageable) {
//        List<String> state = (payload.getState() == null || payload.getState().isEmpty()) ? null : payload.getState();
//        List<Long> itemId = (payload.getItemId() == null || payload.getItemId().isEmpty()) ? null : payload.getItemId();
//        List<String> currencyId = (payload.getCurrencyId() == null || payload.getCurrencyId().isEmpty()) ? null : payload.getCurrencyId();
//        Date from = payload.getFrom();
//        Date to = payload.getTo();
//
//        String sortByPrice = payload.getSortByPrice();
//        Pageable pageableSort;
//
//        if (sortByPrice != null && !sortByPrice.isEmpty()) {
//            pageableSort = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.fromString(sortByPrice), "price"));
//        } else {
//            pageableSort = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("createDate"));
//        }
//
//        VendorUser vendorUser = vendorUserRepository.findByCompanyIdAndUid(cid, uid)
//                .orElseThrow(() -> new BusinessException("VendorUser code not found with uid: " + uid));
//        String vendorCode = vendorUser.getVendorCode();
//        List<QuotationItem> quotationItems = quotationItemRepository.itemFilter(
//                state,
//                vendorCode,
//                itemId,
//                currencyId,
//                from,
//                to,
//                cid,
//                pageableSort);
//
//        if ("DESC".equalsIgnoreCase(sortByPrice)) {
//            // Sắp xếp giảm dần
//            quotationItems.sort(Comparator.comparing(QuotationItem::getPrice).reversed());
//        } else {
//            // Sắp xếp tăng dần (mặc định)
//            quotationItems.sort(Comparator.comparing(QuotationItem::getPrice));
//        }
//
//        return new PageImpl<>(quotationItems, pageableSort, quotationItems.size());
//    }

    public Page<QuotationItem> itemFilter(Long cid, String uid, QuotationSearchDto payload,
                                                Pageable pageable) {
        List<String> state = (payload.getState() == null || payload.getState().isEmpty()) ? null : payload.getState();
        List<Long> itemId = (payload.getItemId() == null || payload.getItemId().isEmpty()) ? null : payload.getItemId();
        List<String> currencyId = (payload.getCurrencyId() == null || payload.getCurrencyId().isEmpty()) ? null : payload.getCurrencyId();
        List<String> vendorCode = (payload.getVendorCode() == null || payload.getVendorCode().isEmpty()) ? null : payload.getVendorCode();
        Instant from = payload.getFrom();
        Instant to = payload.getTo();
        String query = (payload.getSearch() == null || payload.getSearch().isEmpty()) ? null : payload.getSearch();

        String sortByPrice = payload.getSortByPrice();
        Pageable pageableSort;

        if (sortByPrice != null && !sortByPrice.isEmpty()) {
            pageableSort = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.fromString(sortByPrice), "price"));
        } else {
            pageableSort = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("createDate"));
        }

//        VendorUser vendorUser = vendorUserRepository.findByCompanyIdAndUid(cid, uid)
//                .orElseThrow(() -> new BusinessException("VendorUser code not found with uid: " + uid));
//        String vendorCode = vendorUser.getVendorCode();
        List<QuotationItem> quotationItems = quotationItemRepository.itemFilter(
                state,
                vendorCode,
                itemId,
                currencyId,
                from,
                1,
                to,
                1,
                cid,
                query,
                pageableSort);

        if ("DESC".equalsIgnoreCase(sortByPrice)) {
            // Sắp xếp giảm dần
            quotationItems.sort(Comparator.comparing(QuotationItem::getPrice).reversed());
        } else {
            // Sắp xếp tăng dần (mặc định)
            quotationItems.sort(Comparator.comparing(QuotationItem::getPrice));
        }

        return new PageImpl<>(quotationItems, pageableSort, quotationItems.size());
    }

    public Page<Quotation> filter(Long cid, String uid, String query, List<String> state, Pageable pageable){
        VendorUser vendorUser = vendorUserRepository.findByCompanyIdAndUid(cid, uid)
                .orElseThrow(() -> new BusinessException("VendorUser code not found with uid: " + uid));
        String vendorCode = vendorUser.getVendorCode();
         query = (query==null || query.isEmpty() ? null :query);
        state = (state == null || state.isEmpty()) ? null : state;

        return  quotationRepository.filter(cid, query, state, vendorCode, pageable);
    }

    public QuotationDto findOne(Long cid, String uid, Long id) {
        Quotation quotation = quotationRepository.findByIdAndCompanyId(id, cid);
        if(quotation == null) {
            throw new BusinessException("Not found quotation with id: " + id);
        }

        List<QuotationItem> quotationItemList = quotationItemRepository.findAllByQuotationCodeAndCompanyId(quotation.getQuotationCode(), cid);
        List<QuotationItemDto> quotationItemDtoList = quotationItemList.stream()
                .map(q -> q.toDto(cid, uid, q))
                .toList();
        return quotation.toDto(cid,uid,quotation,quotationItemDtoList);
    }

    /**
     * Danh mục hàng (MD mới, /v2/item) cho cổng nhà cung cấp chọn khi chào hàng — của công ty bên mua mà chào hàng
     * được lưu vào ({@link SystemConfigService#getSource}, như {@link #create}). Portal không gọi thẳng MD được:
     * /v2/item yêu cầu quyền theo người dùng bên mua.
     */
    public List<Map<String, Object>> itemCatalog(Long cid, String uid) {
        Long cidSource = systemConfigService.getSource(cid, uid);
        return itemCatalogV2.simpleList(cidSource);
    }

    public QuotationDto create(Long cid, String uid, QuotationDto quotationDto) {
        List<Quotation> checkExist = quotationRepository.findByQuotationCodeAndCompanyId(quotationDto.getQuotationCode(), cid);
        if(checkExist.size()>0){
            throw new BusinessException("Duplicate code: " + quotationDto.getQuotationCode());
        }
        Long cidConfig = systemConfigService.getSource(cid,uid);
        Quotation quotation = MapperUtils.map(quotationDto, Quotation.class);
        quotation.setState(QuotationEnum.DRAFT.getValue());
        quotation.setCompanyId(cidConfig);
        quotation.setCreateBy(uid);
        quotation = quotationRepository.save(quotation);

        List<QuotationItemDto> listQuotationDto = quotationDto.getQuotationItemDtoList();
        List<QuotationItem> listQuotationItem = new ArrayList<>();
        for(QuotationItemDto quotationItemDto : listQuotationDto){
            QuotationItem quotationItem = MapperUtils.map(quotationItemDto, QuotationItem.class);
            quotationItem.setQuotationCode(quotation.getQuotationCode());
            quotationItem.setCompanyId(cidConfig);
            quotationItem.setCreateBy(uid);
            quotationItem.setVendorCode(quotation.getVendorCode());
            quotationItem.setState(QuotationEnum.DRAFT.getValue());
            // Portal chọn hàng từ danh mục MD mới (GET /public/quotation/item-catalog)
            quotationItem.setItemCatalog(PriceBank.ITEM_CATALOG_V2);
            listQuotationItem.add(quotationItem);
        }
        quotationItemRepository.saveAll(listQuotationItem);

        return quotation.toDto(cid,uid,quotation,listQuotationDto);
        }

    public QuotationDto update(Long cid, String uid, Long id, QuotationDto quotationDto) {
        Quotation quotation = quotationRepository.findByIdAndCompanyId(id, cid);
        if(quotation == null) {
            throw new BusinessException("Not found quotation with id: " + id);
        }
        quotation.setQuotationCode(quotationDto.getQuotationCode());
        quotation.setVendorCode(quotationDto.getVendorCode());
        quotation.setTitle(quotationDto.getTitle());
        quotation.setValidityPeriod(quotationDto.getValidityPeriod());
        quotation.setNotes(quotation.getNotes());
        quotation.setState(quotation.getState());

        quotation = quotationRepository.save(quotation);

        List<QuotationItem> existingItemDetails = quotationItemRepository.findAllByQuotationCodeAndCompanyId(quotation.getQuotationCode(), cid);
        List<QuotationItemDto> newItemDetails = quotationDto.getQuotationItemDtoList();

        String quotationCode = quotation.getQuotationCode();
        List<QuotationItem> updateItemDetail = new ArrayList<>();

        newItemDetails.forEach(newDetail -> {
            QuotationItem existingDetail = existingItemDetails.stream()
                    .filter(detail -> detail.getId() != null && detail.getId().equals(newDetail.getId()))
                    .findFirst()
                    .orElse(null);

            if (existingDetail != null) {
                // Đổi hàng ⇒ id mới chọn từ danh mục MD mới; giữ hàng của dòng cũ chưa chuyển thì không đánh dấu
                if (newDetail.getItemId() != null && !newDetail.getItemId().equals(existingDetail.getItemId())) {
                    existingDetail.setItemCatalog(PriceBank.ITEM_CATALOG_V2);
                }
                existingDetail.setItemId(newDetail.getItemId());
                existingDetail.setItemDedailsId(newDetail.getItemDedailsId());
                existingDetail.setUnitId(newDetail.getUnitId());
                existingDetail.setPrice(newDetail.getPrice());
                existingDetail.setCurrencyId(newDetail.getCurrencyId());
                existingDetail.setTaxPrice(newDetail.getTaxPrice());
                existingDetail.setNote(newDetail.getNote());
                existingDetail.setQuotationCode(quotationCode);
                existingDetail.setItemId(newDetail.getItemId());
                updateItemDetail.add(existingDetail);
            } else {
                QuotationItem itemDetail = MapperUtils.map(newDetail, QuotationItem.class);
                itemDetail.setQuotationCode(quotationCode);
                itemDetail.setCompanyId(cid);
                itemDetail.setItemCatalog(PriceBank.ITEM_CATALOG_V2);
                updateItemDetail.add(itemDetail);
            }
        });

        existingItemDetails.stream()
                .filter(existingDetail -> newItemDetails.stream()
                        .noneMatch(newDetail -> newDetail.getId() != null && newDetail.getId().equals(existingDetail.getId())))
                .forEach(detail -> {
                    detail.setStatus(0);
                    updateItemDetail.add(detail);
                });
        quotationItemRepository.saveAll(updateItemDetail);
        List<QuotationItemDto> quotationItemDtoList = new ArrayList<>();
        for(QuotationItem quotationItem : updateItemDetail){
            if(quotationItem.getStatus()!=0){
                quotationItemDtoList.add(MapperUtils.map(quotationItem, QuotationItemDto.class));
            }
        }
        QuotationDto quotationDtoReturn = MapperUtils.map(quotation, QuotationDto.class);
        quotationDtoReturn.setQuotationItemDtoList(quotationItemDtoList);
        return quotationDtoReturn;
    }

    public void syncActive(Long cid , String uid, Long id) {
        changeStage(cid , uid , QuotationEnum.ACTIVE.getValue() , id); // 3 phê duyệt
    }

    public void syncInactive(Long cid , String uid, Long id) {
        changeStage(cid , uid , QuotationEnum.INACTIVE.getValue() , id); // 3 phê duyệt
    }

    public void syncCancel(Long cid , String uid, Long id) {
        changeStage(cid , uid , QuotationEnum.CANCEL.getValue() , id); // 3 phê duyệt
    }

    public void changeStage(Long cid , String uid , String stage , Long id) {
        Quotation quotation = quotationRepository.findByIdAndCompanyId(id, cid);
        if(quotation == null) {
            throw new BusinessException("Not found quotation with id: " + id);
        }
        quotation.setState(stage);

        List<QuotationItem> quotationItemList = quotationItemRepository.findAllByQuotationCodeAndCompanyId(quotation.getQuotationCode(), cid);
        for(QuotationItem quotationItem : quotationItemList){
            quotationItem.setState(stage);
        }

        if(stage.equalsIgnoreCase(QuotationEnum.ACTIVE.getValue())){
            quotation.setDateValidQuotation(Instant.now());
            for(QuotationItem quotationItem : quotationItemList){
                quotationItem.setDateValidQuotation(Instant.now());
            }
        }
        quotationRepository.save(quotation);
        quotationItemRepository.saveAll(quotationItemList);
    }

}
