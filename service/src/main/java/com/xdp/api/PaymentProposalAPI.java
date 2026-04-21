package com.xdp.api;

import com.xdp.dto.AppraisalDto;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.PaymentProposalModel;
import com.xdp.policy.utils.Permission;
import com.xdp.service.AppraisalService;
import com.xdp.service.PaymentProposalService;
import com.xdp.utils.constant.EBidPermission;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Calendar;
import java.util.Date;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/payment-proposal")
public class PaymentProposalAPI {
    private final PaymentProposalService paymentProposalService;

    @PostMapping("/create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @RequestBody PaymentProposalModel command) {
        try {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(command.getDue_date_base());
            calendar.add(Calendar.DAY_OF_MONTH, command.getTerm());

            command.setDue_date(calendar.getTime());
            command.setCompanyId(companyId);

            return ResponseUtils.handlerSuccess(paymentProposalService.create(companyId, actorId, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/search")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @RequestParam(required = false) String request_code,
                                 @RequestParam(required = false) String create_dt_from,
                                 @RequestParam(required = false) String create_dt_to
    ) {
        try {
            return ResponseUtils.handlerSuccess(paymentProposalService.listCondition(companyId, request_code, create_dt_from, create_dt_to));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }
}
