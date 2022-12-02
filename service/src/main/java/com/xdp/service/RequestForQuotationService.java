package com.xdp.service;

import com.xdp.dto.RequestForQuotationDto;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.RequestForQuotation;
import com.xdp.repository.RequestForQuotationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RequestForQuotationService implements Loggable {
    private final RequestForQuotationRepository requestForQuotationRepository;

    @Transactional(readOnly = true)
    public Page<RequestForQuotationDto> filterByPR(Long companyId, String userId, String query, String prNumber,
                                                   String state, Pageable pageable){
        Page<RequestForQuotation> requestForQuotationPage = requestForQuotationRepository.filter
                                                            (companyId, query, prNumber, state, pageable);
        List<RequestForQuotationDto> requestForQuotationDtos = MapperUtils.map(requestForQuotationPage.getContent(), RequestForQuotationDto.class);
        return new PageImpl(requestForQuotationDtos, pageable, requestForQuotationPage.getTotalElements());
    }
}
