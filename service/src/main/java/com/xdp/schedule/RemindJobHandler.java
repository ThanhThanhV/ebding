package com.xdp.schedule;

import com.esotericsoftware.minlog.Log;
import com.xdp.dto.RemindJobDto;
import com.xdp.dto.ScheduleJobDto;
import com.xdp.event.AsyncRemindJobEvent;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.tenant.TenantManager;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.service.BiddingPackageService;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.enums.BiddingPackageEnum;
import com.xdp.utils.enums.BpPartStateEnum;
import com.xdp.utils.enums.ScheduleActionEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

@Service
@Log4j2
public class RemindJobHandler implements Handler {
    private final ApplicationEventPublisher applicationEventPublisher;
    private final TenantManager tenantManager;

    @Value("${nspace.tenant.default:false}")
    boolean supportTenantDefault;

    public RemindJobHandler(TenantManager tenantManager, ApplicationEventPublisher applicationEventPublisher) {
        this.tenantManager = tenantManager;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    public void process(Map<String, Object> data) {
        try {
            log.info("RemindJobHandler : " + data.toString());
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

            if (Objects.equals(scheduleJobDto.getAction(), ScheduleActionEnum.REMIND_CHECK_LIST.getValue())) {
                // REMIND_CHECK_LIST
                RemindJobDto remindJobCmd = MapperUtils.map(scheduleJobDto.getPayload(), RemindJobDto.class);
                applicationEventPublisher.publishEvent(
                        new AsyncRemindJobEvent(this, companyId, 0, "AsyncRemindJobEvent", remindJobCmd));
            }
            else {
                // nothing
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }



}
