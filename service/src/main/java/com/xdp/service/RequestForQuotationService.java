package com.xdp.service;

import com.xdp.dto.RequestForQuotationDto;
import com.xdp.lib.exceptions.BusinessException;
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
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RequestForQuotationService implements Loggable {
    private final RequestForQuotationRepository requestForQuotationRepository;
    private final PurchaseRequisitionService purchaseRequisitionService;

    @Transactional(readOnly = true)
    public Page<RequestForQuotationDto> filterByPR(Long companyId, String userId, String query, String prNumber,
                                                   String state, Pageable pageable){
        Page<RequestForQuotation> requestForQuotationPage = requestForQuotationRepository.filter
                                                            (companyId, query, prNumber, state, pageable);
        List<RequestForQuotationDto> requestForQuotationDtos = MapperUtils.map(requestForQuotationPage.getContent(), RequestForQuotationDto.class);
        return new PageImpl(requestForQuotationDtos, pageable, requestForQuotationPage.getTotalElements());
    }

    @Transactional(readOnly = true)
    public RequestForQuotationDto findOne(Long companyId, String rfqNumber){
        Optional<RequestForQuotation> rfqOptional = requestForQuotationRepository.findByCompanyIdAndRfqNumber(companyId, rfqNumber);
        if(rfqOptional.isEmpty()){
            throw new BusinessException("rfq_not_found");
        }
        RequestForQuotation rfq = rfqOptional.get();
        RequestForQuotationDto rfqDto = MapperUtils.map(rfq, RequestForQuotationDto.class);
        rfqDto.setPurchaseRequisition(purchaseRequisitionService.findByPrNumber(companyId, rfq.getPrNumber()));
        return rfqDto;
    }

    @Transactional(readOnly = true)
    public Page<RequestForQuotationDto> filterByVendor(Long companyId, String uid, String vendor,
                                                                     String state, String query, Pageable pageable) {
        Page<RequestForQuotation> rfqPage = requestForQuotationRepository.filterByVendor
                (companyId, vendor, query, state, pageable);
        List<RequestForQuotationDto> rfqDtos = MapperUtils.map(rfqPage.getContent(), RequestForQuotationDto.class);
        return new PageImpl(rfqDtos, pageable, rfqPage.getTotalElements());
    }
}
