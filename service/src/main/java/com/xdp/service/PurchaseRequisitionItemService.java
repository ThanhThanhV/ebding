package com.xdp.service;

import com.xdp.dto.PurchaseRequisitionItemDto;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.PurchaseRequisitionItem;
import com.xdp.repository.PurchaseRequisitionItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PurchaseRequisitionItemService {
    private final PurchaseRequisitionItemRepository purchaseRequisitionItemRepository;

    @Transactional(readOnly = true)
    public List<PurchaseRequisitionItemDto> findByIdOfPurchaseRequisition(Long companyId, String purchaseRequisitionId){
        List<PurchaseRequisitionItem> prItems = purchaseRequisitionItemRepository.findByCompanyIdAndPurchaseRequisitionId
                (companyId, purchaseRequisitionId);
        return MapperUtils.map(prItems, PurchaseRequisitionItemDto.class);
    }
}
