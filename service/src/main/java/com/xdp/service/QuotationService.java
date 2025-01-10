package com.xdp.service;

import com.xdp.dto.QuotationDto;
import com.xdp.dto.QuotationItemDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.Quotation;
import com.xdp.model.QuotationItem;
import com.xdp.repository.QuotationItemRepository;
import com.xdp.repository.QuotationRepository;
import com.xdp.utils.enums.StateEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuotationService {

    public final QuotationRepository quotationRepository;
    public final QuotationItemRepository quotationItemRepository;

    public List<QuotationDto> findAllByVendorId(Long cid, String uid, String vendorId) {
        return quotationRepository.findAllByVendorIdAndCompanyId(vendorId, cid)
                .stream()
                .map(q -> q.toDto(cid, uid, q, null))
                .toList();
    }


    public QuotationDto findOne(Long cid, String uid, Long id) {
        Quotation quotation = quotationRepository.findByIdAndCompanyId(id, cid);
        if(quotation == null) {
            throw new BusinessException("Not found quotation with id: " + id);
        }

        List<QuotationItem> quotationItemList = quotationItemRepository.findAllByQuotationIdAndCompanyId(quotation.getId(), cid);
        List<QuotationItemDto> quotationItemDtoList = quotationItemList.stream()
                .map(q -> q.toDto(cid, uid, q))
                .toList();
        return quotation.toDto(cid,uid,quotation,quotationItemDtoList);
    }

    public QuotationDto create(Long cid, String uid, QuotationDto quotationDto) {
        Quotation quotation = MapperUtils.map(quotationDto, Quotation.class);
        quotation.setCompanyId(cid);
        quotation.setCreateBy(uid);
        quotation = quotationRepository.save(quotation);

        List<QuotationItemDto> listQuotationDto = quotationDto.getQuotationItemDtoList();
        List<QuotationItem> listQuotationItem = new ArrayList<>();
        for(QuotationItemDto quotationItemDto : listQuotationDto){
            QuotationItem quotationItem = MapperUtils.map(quotationItemDto, QuotationItem.class);
            quotationItem.setQuotationId(quotation.getId());
            quotationItem.setCompanyId(cid);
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
        quotation.setVendorId(quotationDto.getVendorId());
        quotation.setTitle(quotationDto.getTitle());
        quotation.setValidityPeriod(quotationDto.getValidityPeriod());
        quotation.setNotes(quotation.getNotes());
        quotation.setState(quotation.getState());

        quotation = quotationRepository.save(quotation);

        List<QuotationItem> existingItemDetails = quotationItemRepository.findAllByQuotationIdAndCompanyId(quotation.getId(), cid);
        List<QuotationItemDto> newItemDetails = quotationDto.getQuotationItemDtoList();

        Long quotationId = quotation.getId();
        List<QuotationItem> updateItemDetail = new ArrayList<>();

        newItemDetails.forEach(newDetail -> {
            QuotationItem existingDetail = existingItemDetails.stream()
                    .filter(detail -> detail.getId() != null && detail.getId().equals(newDetail.getId()))
                    .findFirst()
                    .orElse(null);

            if (existingDetail != null) {
                existingDetail.setItemId(newDetail.getItemId());
                existingDetail.setItemDedailsId(newDetail.getItemDedailsId());
                existingDetail.setUnitId(newDetail.getUnitId());
                existingDetail.setPrice(newDetail.getPrice());
                existingDetail.setCurrencyId(newDetail.getCurrencyId());
                existingDetail.setTaxPrice(newDetail.getTaxPrice());
                existingDetail.setNote(newDetail.getNote());
                existingDetail.setQuotationId(newDetail.getQuotationId());
                existingDetail.setItemId(quotationId);
                updateItemDetail.add(existingDetail);
            } else {
                QuotationItem itemDetail = MapperUtils.map(quotationDto, QuotationItem.class);
                itemDetail.setQuotationId(quotationId);
                itemDetail.setCompanyId(cid);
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
        return MapperUtils.map(quotation, QuotationDto.class);
    }

    public QuotationDto sendQuotation(Long cid, String uid, Long id) {
        Quotation quotation = quotationRepository.findByIdAndCompanyId(id, cid);
        if(quotation == null) {
            throw new BusinessException("Not found quotation with id: " + id);
        }
        quotation.setState(StateEnum.ACTIVE.getValue());

        quotation = quotationRepository.save(quotation);

        return MapperUtils.map(quotation, QuotationDto.class);
    }


}
