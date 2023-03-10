package com.xdp.schedule;

//import com.xdp.crm.sale.notice.ContractNoticeService;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.tenant.TenantManager;
import io.vertx.core.json.Json;
import io.vertx.core.json.JsonObject;
import lombok.extern.java.Log;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * NotificationHandler là lớp xử lý của
 * service sau khi nhận được sự kiện
 * từ schedule bắn ngược lại
 */

@Service
@Log4j2
public class NotificationHandler implements Handler {

//    private final ContractNoticeService noticeService;
    private final TenantManager tenantManager;
    @Value("${nspace.tenant.default:false}")
    boolean supportTenantDefault;

    public NotificationHandler(
//            ContractNoticeService noticeService,

            TenantManager tenantManager) {
//        this.noticeService = noticeService;
        this.tenantManager = tenantManager;
    }

    // Hàm xử lý dự dữ liệu nhận được khi lắng nghe sự kiện từ serivce schedule
    @Override
    public void process(Map<String, Object> data) {
        try {
            log.error("debug");
//            ScheduleTaskCommand scheduleDTO = Json.decodeValue(new JsonObject(data).toBuffer(), ScheduleTaskCommand.class);
//            Long companyId = scheduleDTO.getCompanyId();
//            if (!supportTenantDefault && companyId != null) {
//                try {
//                    tenantManager.setCurrentTenant(String.valueOf(companyId));
//                } catch (Exception e) {
//                    throw new BusinessException(e.getMessage());
//                }
//            }
//            String uid = "system";
//            Long contractId = scheduleDTO.getTaskId();
//            noticeService.createContractNotice(companyId, uid, contractId);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }



}
