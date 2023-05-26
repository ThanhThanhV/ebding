/*
package com.xdp.api;

import camundajar.impl.scala.collection.immutable.HashMap;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.BiddingActivity;
import com.xdp.service.BiddingActivityRequest;
import com.xdp.service.BiddingActivityService;
import com.xdp.task.core.api.TaskApi;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("activity")
public class BiddingActivityApi extends TaskApi<BiddingActivity, BiddingActivityService, BiddingActivityRequest> {

    private BiddingActivityService biddingActivityService;

    public BiddingActivityApi(BiddingActivityService service) {
        super(service);
        this.biddingActivityService = service;
    }

    @PutMapping("/start/{id}")
    public ResponseEntity startTask(@RequestHeader(name = "cid") long cid
            , @RequestHeader(name = "uid") String uid
            , @RequestHeader(value = "Accept-Language", defaultValue = "") String locale
            , @PathVariable long id
            , @RequestParam(value = "include", defaultValue = "") Set<String> include
            , @RequestBody BiddingActivityRequest request) {
        try {
            return ResponseUtils.handlerSuccess(biddingActivityService.startTask(cid, id, uid, request, include));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @PutMapping("/stop/{id}")
    public ResponseEntity stopTask(@RequestHeader(name = "cid") long cid
            , @RequestHeader(name = "uid") String uid
            , @RequestHeader(value = "Accept-Language", defaultValue = "") String locale
            , @PathVariable long id
            , @RequestParam(value = "include", defaultValue = "") Set<String> include
            , @RequestBody BiddingActivityRequest request) {
        try {
            request.setLocale(locale);
            return ResponseUtils.handlerSuccess(biddingActivityService.stopTask(cid, id, uid, request, include));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @PutMapping("/cancel/{id}")
    public ResponseEntity cancelTask(@RequestHeader(name = "cid") long cid
            , @RequestHeader(name = "uid") String uid
            , @RequestHeader(value = "Accept-Language", defaultValue = "") String locale
            , @PathVariable long id
            , @RequestParam(value = "include", defaultValue = "") Set<String> include
            , @RequestBody BiddingActivityRequest request) {
        try {
            request.setLocale(locale);
            return ResponseUtils.handlerSuccess(biddingActivityService.cancelTask(cid, id, uid, request, include));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @PutMapping("/finish/{id}")
    public ResponseEntity finishTask(@RequestHeader(name = "cid") long cid
            , @RequestHeader(name = "uid") String uid
            , @RequestHeader(value = "Accept-Language", defaultValue = "") String locale
            , @PathVariable long id
            , @RequestParam(value = "include", defaultValue = "") Set<String> include
            , @RequestBody BiddingActivityRequest request) {
        try {
            request.setLocale(locale);
            return ResponseUtils.handlerSuccess(biddingActivityService.finishTask(cid, id, uid, request, include));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @PutMapping("/reprocess/{id}")
    public ResponseEntity reprocessTask(@RequestHeader(name = "cid") long cid
            , @RequestHeader(name = "uid") String uid
            , @RequestHeader(value = "Accept-Language", defaultValue = "") String locale
            , @PathVariable long id
            , @RequestParam(value = "include", defaultValue = "") Set<String> include
            , @RequestBody BiddingActivityRequest request) {
        try {
            request.setLocale(locale);
            return ResponseUtils.handlerSuccess(biddingActivityService.reprocessTask(cid, id, uid, request, include));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @PutMapping("/reviewing/{id}")
    public ResponseEntity reviewingTask(@RequestHeader(name = "cid") long cid
            , @RequestHeader(name = "uid") String uid
            , @RequestHeader(value = "Accept-Language", defaultValue = "") String locale
            , @PathVariable long id
            , @RequestParam(value = "include", defaultValue = "") Set<String> include
            , @RequestBody BiddingActivityRequest request) {
        try {
            request.setLocale(locale);
            return ResponseUtils.handlerSuccess(biddingActivityService.reviewingTask(cid, id, uid, request, include));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }


    @PutMapping("/modifyTask")
    public ResponseEntity modifyTask(@RequestHeader(name = "cid") long cid
            , @RequestHeader(name = "uid") String uid) {
        try {

            biddingActivityService.modifyTask(cid, uid);
            return ResponseUtils.handlerSuccess("ok");
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @PostMapping("/update-refAccount")
    public ResponseEntity updateRefAccount(@RequestHeader(name = "cid") long cid
            , @RequestHeader(name = "uid") String uid
            , @RequestBody HashMap request) {
        try {
            return ResponseUtils.handlerSuccess(biddingActivityService.updateRefAccount(cid, uid, request));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @PutMapping("/checkin/{id}")
    public ResponseEntity updateCheckIn(@RequestHeader(name = "cid") long cid
            , @RequestHeader(name = "uid") String uid
            , @PathVariable long id
            , @RequestBody HashMap request) {
        try {
            return ResponseUtils.handlerSuccess(biddingActivityService.updateCheckIn(cid, uid, id, request));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @PutMapping("/checkout/{id}")
    public ResponseEntity updateCheckOut(@RequestHeader(name = "cid") long cid
            , @RequestHeader(name = "uid") String uid
            , @PathVariable long id
            , @RequestBody HashMap request) {
        try {
            return ResponseUtils.handlerSuccess(biddingActivityService.updateCheckOut(cid, uid, id, request));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }
}
*/