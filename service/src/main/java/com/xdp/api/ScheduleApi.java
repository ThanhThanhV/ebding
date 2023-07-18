package com.xdp.api;

import com.xdp.dto.ScheduleJobDto;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.ScheduleService;
import com.xdp.utils.enums.ScheduleEventEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;


@RestController
@RequiredArgsConstructor
@RequestMapping("/schedule")
public class ScheduleApi {
    private final ScheduleService scheduleService;

    @PostMapping("/test")
    public ResponseEntity test(@RequestHeader("cid") Long cid,
                               @RequestHeader("uid") String uid) {
        Date now = new Date();
        Date time = new Date(now.getTime() + 60000); // = 60 seconds ~ 1 minute

        return ResponseUtils.handlerSuccess(scheduleService.createNoticeSchedule(uid , cid , time , (long)-1000));
    }

    @PostMapping("/test2")
    public ResponseEntity test2(@RequestHeader("cid") Long cid,
                               @RequestHeader("uid") String uid) {
        Date now = new Date();
        Date time = new Date(now.getTime() + 60000); // = 60 seconds ~ 1 minute

        ScheduleJobDto payload = ScheduleJobDto.builder()
                .companyId(cid)
                .requesterId(uid)
                .transactionId("123456")
                .dateSchedule(time)
                .event(ScheduleEventEnum.SCHEDULE_EVENT_BIDDING_PACKAGE.getValue())
                .cmd(Constants.CMD_CREATE)
                .payload(null)
                .build();

        return ResponseUtils.handlerSuccess(scheduleService.createReminder(payload));
    }
}
