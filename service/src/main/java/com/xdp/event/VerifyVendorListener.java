package com.xdp.event;

import com.xdp.dto.EvaluationFormDto;
import com.xdp.dto.PurchaseRequisitionCreateDto;
import com.xdp.dto.VendorRfqUpdateDto;
import com.xdp.event.common.InternalEventListener;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.service.BiddingPackageVendorService;
import com.xdp.service.PurchaseRequisitionItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@Log4j2
@Lazy(value = false)
@RequiredArgsConstructor
public class VerifyVendorListener implements InternalEventListener<VerifyVendorEvent>, Loggable {

    private final BiddingPackageVendorService biddingPackageVendorService;
    @Override
    @EventListener
    public void onEvent(VerifyVendorEvent event) {
        getLogger().info("Processing event: '{}'", event.toString());
        Object data = event.getData();
        if (data.getClass().getSimpleName().equals(BiddingPackageVendor.class.getSimpleName())) {
            // nếu chưa có vendorCode --> check taxIdentificationNumber
            BiddingPackageVendor biddingPackageVendor = MapperUtils.map(data, BiddingPackageVendor.class);
            biddingPackageVendorService.mappingVendor(event.getCompanyId(), biddingPackageVendor);
        }
    }
}
