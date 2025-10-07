package com.xdp.handler;

import com.xdp.kafka.dto.EventRequest;
import com.xdp.kafka.handler.AbstractHandler;
import com.xdp.lib.tenant.TenantManager;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.md.sdk.handler.SyncToAppHandler;
import com.xdp.service.BiddingPackageVendorService;
import com.xdp.service.InvoiceService;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
public class ReSyncHandlerMd extends AbstractHandler<Map<String, Object>> {

    private static String TYPE = "sync-data";
    @Autowired
    private BiddingPackageVendorService biddingPackageVendorService;
    @Autowired
    private InvoiceService invoiceService;

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public Object process(EventRequest<Map<String, Object>> request) {
        try {
            Map<String, Object> mapper = request.getPayload();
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
                    case "invoice":
                        handleInvoiceReSync(companyId, data);
                        break;
                }
            }
        } catch (Exception ex) {
            log.error("error: ", ex);
        }
        return null;
    }

    public void handleVendorReSync(Long companyId, Map<String, Object> data) {
        String uid = data.get("updateBy") != null ? data.get("updateBy").toString() : "system";
        biddingPackageVendorService.verifyFromMD(companyId, uid, data );
    }

    public void handleInvoiceReSync(Long companyId, Map<String, Object> data) {
        invoiceService.sendApiCallQLDA(companyId, data );
    }
}
