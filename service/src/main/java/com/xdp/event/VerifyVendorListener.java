package com.xdp.event;

import com.xdp.dto.EvaluationFormDto;
import com.xdp.dto.PurchaseRequisitionCreateDto;
import com.xdp.dto.VendorRfqUpdateDto;
import com.xdp.event.common.InternalEventListener;

import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.service.BiddingPackageLetterService;
import com.xdp.service.BiddingPackageVendorService;
import com.xdp.service.HandleSituationLetterService;
import com.xdp.service.PurchaseRequisitionItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@Log4j2
@Lazy(value = false)
@RequiredArgsConstructor
public class VerifyVendorListener implements InternalEventListener<VerifyVendorEvent> {
    private static final Logger LOGGER = LoggerFactory.getLogger(VerifyVendorListener.class);
    @Override
    @EventListener
    public void onEvent(VerifyVendorEvent event) {
        LOGGER.info("Processing event: '{}'", event.toString());
        Object data = event.getData();
        // nếu chưa có vendorCode --> check taxIdentificationNumber
        BiddingPackageVendor biddingPackageVendor = MapperUtils.map(data, BiddingPackageVendor.class);
        StaticContextAccessor.getBean(BiddingPackageVendorService.class).mappingVendor(event.getCompanyId(), biddingPackageVendor);
    }
}
