package com.xdp.schedule;

import com.esotericsoftware.minlog.Log;
import com.google.gson.JsonObject;
import com.xdp.dto.PayloadSignResponseDto;
import com.xdp.dto.RemindJobDto;
import com.xdp.dto.ScheduleJobDto;
import com.xdp.event.AsyncMoveBidsByProviderEvent;
import com.xdp.event.AsyncRemindJobEvent;
import com.xdp.kafka.service.EventPublish;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.tenant.TenantManager;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.service.BiddingPackageService;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.enums.BiddingPackageActionEnum;
import com.xdp.utils.enums.BiddingPackageEnum;
import com.xdp.utils.enums.BpPartStateEnum;
import com.xdp.utils.enums.ScheduleActionEnum;
import io.vertx.core.json.Json;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

@Service
@Log4j2
public class BiddingPackageHandler implements Handler {
    private final TenantManager tenantManager;
    @Value("${nspace.tenant.default:false}")
    boolean supportTenantDefault;

    public BiddingPackageHandler(TenantManager tenantManager) {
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
            if (Objects.equals(scheduleJobDto.getAction(), ScheduleActionEnum.CLOSE_PACKAGE.getValue())) {
                // close package
                StaticContextAccessor.getBean(BiddingPackageService.class).changeState(
                        scheduleJobDto.getCompanyId(),
                        scheduleJobDto.getRequesterId(),
                        scheduleJobDto.getObjectId(),
                        BiddingPackageEnum.CLOSE_BIDDING.getValue(),
                        "close expired"
                        );
            }
            else if (Objects.equals(scheduleJobDto.getAction(), ScheduleActionEnum.DEADLINE_RE_OFFER.name())) {
                // expired re-offer in part of package
                StaticContextAccessor.getBean(BiddingPackageService.class).expiredReOfferInPart(
                        scheduleJobDto.getCompanyId(),
                        scheduleJobDto.getRequesterId(),
                        scheduleJobDto.getObjectId(),
                        BpPartStateEnum.DEADLINE_RE_OFFER.name(),
                        "expired re-offer in part of package"
                );
            }
            else if (Objects.equals(scheduleJobDto.getAction(), ScheduleActionEnum.REMIND_CHECK_LIST.getValue())) {
                // REMIND_CHECK_LIST
                RemindJobDto remindJobCmd = MapperUtils.map(scheduleJobDto.getPayload(), RemindJobDto.class);
                StaticContextAccessor.getBean(ApplicationEventPublisher.class).publishEvent(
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
