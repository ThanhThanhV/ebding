    package com.xdp.event;

    import com.esotericsoftware.minlog.Log;
    import com.xdp.service.BiddingPackageService;
    import org.springframework.context.ApplicationEventPublisher;
    import org.springframework.context.event.EventListener;
    import org.springframework.scheduling.annotation.Async;
    import org.springframework.stereotype.Component;

    @Component
    public class BiddingStateChangeListener {
        private ApplicationEventPublisher applicationEventPublisher;
        private BiddingPackageService biddingPackageService;

        public BiddingStateChangeListener(ApplicationEventPublisher applicationEventPublisher,BiddingPackageService biddingPackageService) {
            this.applicationEventPublisher = applicationEventPublisher;
            this.biddingPackageService = biddingPackageService;
        }

        @Async
        @EventListener
        public void handleChangeStateExtension(AsyncBidPackageEvent event) {
            try {
                System.out.println("Event details - CompanyId: " + event.companyId + ", PackageId: " + event.getPackageId() + ", State: " + event.getState());
                biddingPackageService.changeSate(event.companyId, event.getPackageId(), event.getPackageCode(), event.getState());
                System.out.println("State change completed successfully");
            } catch (Exception ex) {
                Log.error("Error in handleChangeStateExtension: " + ex.getMessage(), ex);
//                throw new RuntimeException("Failed to handle state change", ex);
            }
        }
    }

