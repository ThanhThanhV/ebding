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
        public void handleChangeStateExtension(AsyncBidPackageEvent event) throws Exception {
            System.out.println("handleChangeStateExtension AsyncBidPackageEvent Listener : " + event.getClass().getSimpleName());
            biddingPackageService.changeSate(event.companyId, event.getPackageId(),event.getPackageCode(),event.getState());
            try {
            } catch (Exception ex) {
                Log.error(ex.getMessage());
            }
        }
    }

