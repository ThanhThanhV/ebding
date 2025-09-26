package com.xdp.handler;

import com.xdp.md.sdk.handler.SyncToAppHandler;
import com.xdp.service.BiddingPackageVendorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReSyncHandlerMd extends SyncToAppHandler {

    private final BiddingPackageVendorService biddingPackageVendorService;

    @Override
    public void process(Map<String, Object> mapper) {
        String entity = (String) mapper.get("entity");
        Long companyId = Long.valueOf(
                String.valueOf(mapper.getOrDefault("companyId", "0")));
        String action = (String) mapper.get("action");
        Map<String, Object> data = (Map<String, Object>) mapper.get("data");
        log.info("ReSyncHandler processing action: {} ", action);
        log.info("ReSyncHandler processing entity: {}", entity);
        if (entity != null && data != null) {
            log.info("ReSyncHandler processing data: {} ", data);
            switch (entity) {
                case "vendor":
                    handleVendorReSync(companyId, data);
                    break;
            }
        }
    }

    public void handleVendorReSync(Long companyId, Map<String, Object> data) {

    }

}
