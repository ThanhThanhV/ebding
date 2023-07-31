package com.xdp.event;


@SuppressWarnings("serial")
public class AddMapperToTemplateEvent extends AsyncCommonEvent {

    public AddMapperToTemplateEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
