package com.xdp.event;

@SuppressWarnings("serial")
public class AsyncSendMailDeploymentMemberEvent extends AsyncCommonEvent {

    public AsyncSendMailDeploymentMemberEvent(Object source, Long companyId, int loop, String eventKey, Object data) {
        super(source, companyId, loop, eventKey, data);
    }
}
