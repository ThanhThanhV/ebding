package com.xdp.service;

import com.xdp.command.BidsOpenReportCreateUpdateCommand;
import com.xdp.dto.BidsVendorDto;
import com.xdp.dto.ScheduleJobDto;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BidsVendor;
import com.xdp.repository.BidsVendorRepository;
import com.xdp.schedule.EventV2Factory;
import com.xdp.schedule.ScheduleRequest;
import com.xdp.schedule.ScheduleRequestBidding;
import com.xdp.schedule.ScheduleTaskCommand;
import com.xdp.utils.enums.ScheduleEventEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
@Log4j2
public class ScheduleService implements Loggable {
    private final EventV2Factory eventV2Factory;

    @Value("${nspace.scheduleTopic:bidding_package_schedule}")
    public String scheduleTopic; // khai báo kênh nhận

    public Boolean createNoticeSchedule(String uid, Long cid, Date dateSchedule, Long contractId) {
        ScheduleTaskCommand scheduleInvolve = new ScheduleTaskCommand();
        scheduleInvolve.setCompanyId(cid);
        scheduleInvolve.setEvent(ScheduleEventEnum.SCHEDULE_EVENT_BIDDING_PACKAGE.getValue());
        scheduleInvolve.setAction(ScheduleEventEnum.SCHEDULE_EVENT_BIDDING_PACKAGE.getValue());
        scheduleInvolve.setExecuteTime(dateSchedule);
        scheduleInvolve.setTaskId(contractId);
        scheduleInvolve.setActionId(contractId);
        scheduleInvolve.setCandidates(uid);

        ScheduleRequest taskReq = new ScheduleRequest();
        taskReq.setCmd(Constants.CMD_CREATE);
        taskReq.setExecuteTime(dateSchedule);

        taskReq.setChannel(scheduleTopic); // kenh nhận - cần giống bên handle
        taskReq.setEvent(ScheduleEventEnum.SCHEDULE_EVENT_BIDDING_PACKAGE.getValue()); // for handler
        // set ident is unique: StringGeneratorUtils.getUUID()
        taskReq.setId(scheduleInvolve.getTaskId() + "_" + scheduleInvolve.getEvent() + "_" + scheduleInvolve.getAction());

        taskReq.setPayload(scheduleInvolve);
        taskReq.setCompanyId(cid);
        eventV2Factory.publishSchedule(cid, taskReq);

        return Boolean.TRUE;
    }

    public Boolean createReminder(ScheduleJobDto payload) {
        ScheduleRequestBidding taskReq = new ScheduleRequestBidding();

//        taskReq.setCmd(Constants.CMD_UPDATE);
        taskReq.setCmd(Constants.CMD_CREATE);
        taskReq.setExecuteTime(payload.getDateSchedule());

        taskReq.setChannel(scheduleTopic); // kenh nhận - cần giống bên handle
        taskReq.setEvent(payload.getEvent()); // for handler

        // set ident is unique: StringGeneratorUtils.getUUID()
        taskReq.setId(payload.getTransactionId());

        taskReq.setPayload(payload);
        taskReq.setCompanyId(payload.getCompanyId());

        log.info(String.format("createReminder: %s : %s", payload.getTransactionId(), taskReq));

        eventV2Factory.publishSchedule(payload.getCompanyId(), taskReq);

        log.info(String.format("createReminder: %s -> OK", payload.getTransactionId()));

        return Boolean.TRUE;
    }
}
