package com.xdp.schedule;

import com.esotericsoftware.minlog.Log;
import com.google.gson.JsonObject;
import com.xdp.dto.PayloadSignResponseDto;
import com.xdp.dto.ScheduleJobDto;
import com.xdp.kafka.service.EventPublish;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.tenant.TenantManager;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.service.BiddingPackageService;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.enums.BiddingPackageActionEnum;
import com.xdp.utils.enums.BiddingPackageEnum;
import io.vertx.core.json.Json;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

@Service
@Log4j2
public class BiddingPackageHandler implements Handler {

    private final TenantManager tenantManager;
    @Value("${nspace.tenant.default:false}")
    boolean supportTenantDefault;

    public BiddingPackageHandler(
            TenantManager tenantManager) {
        this.tenantManager = tenantManager;
    }

    @Override
    public void process(Map<String, Object> data) {
        try {
            log.info("BiddingPackageHandler : " + data.toString());
            ScheduleJobDto scheduleJobDto = MapperUtils.map(data, ScheduleJobDto.class);
            Long companyId = scheduleJobDto.getCompanyId();
            if (!supportTenantDefault && companyId != null) {
                try {
                    tenantManager.setCurrentTenant(String.valueOf(companyId));
                } catch (Exception ex) {
                    Log.error(ex.getMessage());
                    throw new BusinessException(BusinessCode.request_error);
                }
            }
            if (Objects.equals(scheduleJobDto.getAction(), BiddingPackageActionEnum.CLOSE_PACKAGE.getValue())) {
                StaticContextAccessor.getBean(BiddingPackageService.class).changeState(
                        scheduleJobDto.getCompanyId(),
                        scheduleJobDto.getRequesterId(),
                        scheduleJobDto.getObjectId(),
                        BiddingPackageEnum.CLOSE_BIDDING.getValue(),
                        "close expired"
                        );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }



}
