package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum ScheduleEventEnum {
    SCHEDULE_EVENT_MAIL("schedule_event_mail"),
    SCHEDULE_EVENT_BIDDING_PACKAGE("schedule_event_bidding_package"),
    SCHEDULE_EVENT_REMIND_CHECK_LIST("schedule_event_remind_check_list");

    private final String value;
    ScheduleEventEnum(String value){
        this.value = value;
    }
}
