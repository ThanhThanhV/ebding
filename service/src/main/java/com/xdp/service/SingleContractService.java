package com.xdp.service;

import com.xdp.command.RfqIntegrateCommand;
import com.xdp.lib.utils.Loggable;
import com.xdp.utils.constant.Constants;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SingleContractService implements Loggable {
    private final PushToSap push;


    // push PO to SAP
    @Transactional
    public void integratePO(Long cid, String uid, RfqIntegrateCommand command) {

        JsonObject payload = JsonObject.mapFrom(command);

        push.pushData(cid, Constants.SYSTEM, "vi", payload, "/eprocure-to-sap/push-rfq");
    }
}
