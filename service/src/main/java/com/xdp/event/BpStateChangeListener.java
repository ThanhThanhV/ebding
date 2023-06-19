package com.xdp.event;

import com.xdp.dto.BpStateChangeDto;
import com.xdp.event.common.InternalEventListener;
import com.xdp.lib.utils.Loggable;
import com.xdp.service.BpPartService;
import com.xdp.service.TenderNoticeService;
import com.xdp.utils.enums.BiddingPackageEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class BpStateChangeListener implements InternalEventListener<BpStateChangeEvent>, Loggable {
    private final TenderNoticeService tenderNoticeService;
    private final BpPartService bpPartService;

    @Override
    @EventListener
    public void onEvent(BpStateChangeEvent event) {
        BpStateChangeDto data = event.getData();
        String nextState = data.getNextState();
        String biddingPackageCode = data.getBiddingPackageCode();
        Long companyId = event.getCompanyId();

        //        update state of part by state of bidding package
        List<String> exceptState = List.of(BiddingPackageEnum.TRANSFERRING_ASSIGNMENT.getValue()
                , BiddingPackageEnum.TRANSFERRED_ASSIGNMENT.getValue()
                , BiddingPackageEnum.HANDLE_SITUATION.getValue()
                , BiddingPackageEnum.VENDOR_SELECTION_PLAN.getValue()
        );
        if (!exceptState.contains(nextState)) {
            bpPartService.changeStateByBiddingPackage(companyId, biddingPackageCode, nextState);
        }

        //        update state of tender notice
        tenderNoticeService.changeStateByBiddingPackage(companyId, biddingPackageCode, nextState);
    }
}
