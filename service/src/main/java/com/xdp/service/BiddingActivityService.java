/*
package com.xdp.service;

import com.xdp.model.BiddingActivity;
import com.xdp.repository.BiddingActivityRepository;
import com.xdp.task.core.service.TaskService;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.ActivityStateEnum;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class BiddingActivityService extends TaskService<BiddingActivity, BiddingActivityRepository, BiddingActivityRequest> {
    Map<String, String> transformConfig;

    public BiddingActivityService(BiddingActivityRepository repository) {
        super(repository);
    }

    private Map<String, String> getTransformConfig() {
        if (transformConfig == null) {
            transformConfig = new ConcurrentHashMap<>();
            transformConfig.put("responsibleId", "responsible");
            transformConfig.put("checkInUid", "checkInUser");
        }
        return transformConfig;
    }

    @Override
    protected Map<String, Object> prepareData(Long cid, String uid, Map<String, Object> data, Set<String> include) {
        var result = super.prepareData(cid, uid, data, include);

        return result;
    }

    @Override
    protected List<Map<String, Object>> prepareData(Long companyId, String userId, List tasks, Set<String> include) {
        List<Map<String, Object>> responses = new ArrayList();
        return responses;
    }

    @Override
    public Map<String, Object> init(Long cid, String uid, BiddingActivityRequest taskRequest, Set<String> include) {
        BiddingActivity task = taskRequest.getTask();

        Map<String, Object> mainTask = super.init(cid, uid, taskRequest, include);
        Long parentId = Long.valueOf(task.getId());


        return mainTask;
    }

    public Map<String, Object> startTask(Long cid, Long id, String uid, BiddingActivityRequest taskRequest, Set<String> include) {
        return changeState(cid, id, uid, ActivityStateEnum.IN_PROGRESS.getValue(), taskRequest, include);
    }

    public Map<String, Object> stopTask(Long cid, Long id, String uid, BiddingActivityRequest taskRequest, Set<String> include) {
        return changeState(cid, id, uid, ActivityStateEnum.DEFERRED.getValue(), taskRequest, include);
    }

    public Map<String, Object> cancelTask(Long cid, Long id, String uid, BiddingActivityRequest taskRequest, Set<String> include) {
        return changeState(cid, id, uid, ActivityStateEnum.CANCELED.getValue(), taskRequest, include);
    }

    public Map<String, Object> finishTask(Long cid, Long id, String uid, BiddingActivityRequest taskRequest, Set<String> include) {
        return changeState(cid, id, uid, ActivityStateEnum.COMPLETED.getValue(), taskRequest, include);
    }

    public Map<String, Object> reprocessTask(Long cid, Long id, String uid, BiddingActivityRequest taskRequest, Set<String> include) {
        return changeState(cid, id, uid, ActivityStateEnum.REOPEN.getValue(), taskRequest, include);
    }

    @Override
    public Map<String, Object> update(Long cid, String uid, Long id, BiddingActivityRequest taskRequest, Set<String> include) throws Exception {
        var task = taskRequest.getTask();

        return super.update(cid, uid, id, taskRequest, include);
    }

    public Map<String, Object> reviewingTask(Long cid, Long id, String uid, BiddingActivityRequest taskRequest, Set<String> include) {
        return changeState(cid, id, uid, ActivityStateEnum.REVIEWING.getValue(), taskRequest, include);
    }

    public void modifyTask(Long cid, String uid) {
//        var taskAll = crmActivityRepo.findAllByCompanyIdAndStatus(cid, Constants.ENTITY_ACTIVE);
    }

    public Object updateRefAccount(Long cid, String uid, Object request) {
        return null;
    }

    public Object updateCheckIn(Long cid, String uid, Long id, Object request) {
        return null;
    }
    public Object updateCheckOut(Long cid, String uid, Long id, Object request) {
        return null;
    }

}
*/