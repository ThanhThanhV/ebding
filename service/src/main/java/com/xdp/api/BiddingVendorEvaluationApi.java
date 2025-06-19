package com.xdp.api;

import com.xdp.command.SaveVendorEvaluationCommand;
import com.xdp.command.UpdateVendorCriteriaCommand;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.BiddingVendorEvaluation;
import com.xdp.service.BiddingVendorEvaluationService;
import com.xdp.utils.constant.EBidPermission;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bidding-vendor-evaluation")
public class BiddingVendorEvaluationApi extends BaseApi<BiddingVendorEvaluation, String> {

    private final BiddingVendorEvaluationService evaluationService;

    public BiddingVendorEvaluationApi(BiddingVendorEvaluationService service) {
        super(service);
        this.evaluationService = service;
    }

    /**
     * Lưu toàn bộ kết quả đánh giá của các nhà thầu
     */
    @PostMapping("/save-evaluation")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity saveVendorEvaluation(@RequestHeader("cid") Long cid,
                                               @RequestHeader("uid") String uid,
                                               @RequestBody @Valid SaveVendorEvaluationCommand command) {
        try {
            evaluationService.saveVendorEvaluation(cid, uid, command);
            return ResponseUtils.handlerSuccess("Lưu kết quả đánh giá thành công");
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    /**
     * Cập nhật kết quả đánh giá một tiêu chí của một nhà thầu
     */
    @PostMapping("/update-criteria")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateVendorCriteria(@RequestHeader("cid") Long cid,
                                               @RequestHeader("uid") String uid,
                                               @RequestBody @Valid UpdateVendorCriteriaCommand command) {
        try {
            evaluationService.updateVendorCriteria(cid, uid, command);
            return ResponseUtils.handlerSuccess("Cập nhật tiêu chí đánh giá thành công");
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    /**
     * Lấy toàn bộ dữ liệu đánh giá của một hồ sơ mời thầu
     */
    @GetMapping("/evaluation-data/{biddingDocumentId}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAllEvaluationData(@RequestHeader("cid") Long cid,
                                               @PathVariable("biddingDocumentId") Long biddingDocumentId) {
        try {
            return ResponseUtils.handlerSuccess(
                    evaluationService.findByBiddingDocumentIdAndStatus(cid, biddingDocumentId, 1)
            );
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }
}