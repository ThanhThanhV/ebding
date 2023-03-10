package com.xdp.api;

import com.xdp.bsrlib.command.MailTemplateCommand;
import com.xdp.bsrlib.command.SendEmailCommand;
import com.xdp.bsrlib.services.EmailService;
import com.xdp.command.EmailSendCommand;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.BiddingPackageService;
import com.xdp.service.RequestForQuotationService;
import com.xdp.service.ScheduleService;
import com.xdp.utils.enums.BiddingPackageEnum;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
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
}
