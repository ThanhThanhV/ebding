package com.xdp.service;

import com.xdp.dto.PurchaseRequisitionItemDto;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.PurchaseRequisitionItem;
import com.xdp.repository.PurchaseRequisitionItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PurchaseRequisitionItemService {
    private final PurchaseRequisitionItemRepository purchaseRequisitionItemRepository;

    @Transactional(readOnly = true)
    public Page<PurchaseRequisitionItemDto> findByIdOfPurchaseRequisition(Long companyId, String purchaseRequisitionId, Pageable pageable){
        Page<PurchaseRequisitionItem> page = purchaseRequisitionItemRepository.findByCompanyIdAndPurchaseRequisitionId
                (companyId, purchaseRequisitionId, pageable);
        List<PurchaseRequisitionItemDto> dtos = MapperUtils.map(page.getContent(), PurchaseRequisitionItemDto.class);
        return new PageImpl<>(dtos, pageable, page.getTotalElements());
    }
}
