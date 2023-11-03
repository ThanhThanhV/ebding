package com.xdp.api;

import com.xdp.command.StateCreateCommand;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.State;
import com.xdp.model.StateHistory;
import com.xdp.service.StateHistoryService;
import com.xdp.service.StateService;
import com.xdp.utils.constant.EBidPermission;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/state-history")
public class StateHistoryApi extends BaseApi<State, String> {

    public final StateHistoryService service;

    public StateHistoryApi(StateHistoryService service) {
        super(service);
        this.service = service;
    }


    @GetMapping("/evaluation-history")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity historyEvaluationCriteria(@RequestHeader("cid") Long companyId,
                                            @RequestParam("state") String state,
                                            @RequestParam("refId") String refId,
                                            Pageable pageable
    ) {
        try {
            return ResponseUtils.handlerSuccess(service.historyCriteria(companyId,state,refId,pageable));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

}
