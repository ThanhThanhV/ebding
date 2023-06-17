package com.xdp.event;

import com.xdp.dto.VspPartCreateDto;
import com.xdp.event.common.InternalEventListener;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Loggable;
import com.xdp.service.BiddingPackageItemService;
import com.xdp.utils.constant.BusinessCode;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class VspPartQuotationCreateUpdateListener implements InternalEventListener<VspPartQuotationCreateUpdateEvent>, Loggable {
    private final BiddingPackageItemService biddingPackageItemService;

    @Override
    @EventListener
    public void onEvent(VspPartQuotationCreateUpdateEvent event) {
        List<VspPartCreateDto> data = event.getData();
        if (data == null || data.isEmpty()) {
            throw new BusinessException(BusinessCode.vsp_part_quotation_empty);
        }
        VspPartCreateDto fistItem = data.get(0);
        String vendorId = fistItem.getVendorId();
        String biddingPackageCode = fistItem.getBiddingPackageCode();
        String reOffer = fistItem.getReOffer();
        String type = fistItem.getType();
        biddingPackageItemService.updateQuotationByVendorSelectionPlanV2(event.getCompanyId(), vendorId,
                biddingPackageCode, data, reOffer, type);
    }
}
