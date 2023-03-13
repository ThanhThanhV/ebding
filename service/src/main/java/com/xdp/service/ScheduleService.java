package com.xdp.service;

import com.xdp.command.BidsOpenReportCreateUpdateCommand;
import com.xdp.dto.BidsVendorDto;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BidsVendor;
import com.xdp.repository.BidsVendorRepository;
import com.xdp.schedule.EventV2Factory;
import com.xdp.schedule.ScheduleRequest;
import com.xdp.schedule.ScheduleTaskCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScheduleService implements Loggable {
    private final EventV2Factory eventV2Factory;

    @Value("${nspace.schedule.handlerTopic:bidding_package_schedule}")
    public String scheduleTopic; // khai báo kênh nhận

    public Boolean createNoticeSchedule(String uid, Long cid, Date dateSchedule, Long contractId) {
        ScheduleTaskCommand scheduleInvolve = new ScheduleTaskCommand();

        scheduleInvolve.setCompanyId(cid);
        scheduleInvolve.setEvent("schedule_contract_notice");
        scheduleInvolve.setAction("schedule_contract_notice");
        scheduleInvolve.setExecuteTime(dateSchedule);
        scheduleInvolve.setTaskId(contractId);
        scheduleInvolve.setActionId(contractId);
        scheduleInvolve.setCandidates(uid);

        ScheduleRequest taskReq = new ScheduleRequest();
        taskReq.setCmd(Constants.CMD_CREATE);
        taskReq.setExecuteTime(dateSchedule);
        // @@@ topic handler = bidding_package : cần giống bên handle
        taskReq.setChannel(scheduleTopic); // kenh nhận
        taskReq.setEvent(scheduleInvolve.getAction());
        // set ident is unique
        taskReq.setId(scheduleInvolve.getTaskId() + "_" + scheduleInvolve.getEvent() + "_" + scheduleInvolve.getAction());
        taskReq.setPayload(scheduleInvolve);
        taskReq.setCompanyId(cid);
        eventV2Factory.publishSchedule(cid, taskReq);

        return Boolean.TRUE;
    }
}
