package com.xdp.service;

import com.xdp.dto.RequestForQuotationItemDto;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.RequestForQuotationItem;
import com.xdp.repository.RequestForQuotationItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RequestForQuotationItemService {
    private final RequestForQuotationItemRepository requestForQuotationItemRepository;

    @Transactional(readOnly = true)
    public Page<RequestForQuotationItemDto> filterByRFQ(Long companyId, String rfqNumber, Pageable pageable){
        Page<RequestForQuotationItem> page = requestForQuotationItemRepository.findByCompanyIdAndRfqNumber(companyId, rfqNumber, pageable);
        List<RequestForQuotationItemDto> dtos = MapperUtils.map(page.getContent(), RequestForQuotationItemDto.class);
        return new PageImpl(dtos, pageable, page.getTotalElements());
    }
}
