package com.xdp.service;

import com.google.gson.Gson;
import com.xdp.command.CheckListCompleteCommand;
import com.xdp.command.CheckListCreateCommand;
import com.xdp.command.ObjectAssignCommand;
import com.xdp.command.RemindJobCommand;
import com.xdp.dto.CheckListAssignedDtoInterface;
import com.xdp.dto.CheckListDto;
import com.xdp.dto.RemindJobDto;
import com.xdp.dto.ScheduleJobDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.lib.utils.StringGeneratorUtils;
import com.xdp.model.CheckList;
import com.xdp.model.ObjectAssign;
import com.xdp.repository.CheckListRepository;
import com.xdp.repository.ObjectAssignRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.CheckListStateEnum;
import com.xdp.utils.enums.ObjectAssignStateEnum;
import com.xdp.utils.enums.ScheduleActionEnum;
import com.xdp.utils.enums.ScheduleEventEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Log4j2
@Service
@RequiredArgsConstructor
public class CheckListService implements Loggable {

    private final CheckListRepository checkListRepository;
    private final ObjectAssignService objectAssignService;
    private final ObjectAssignRepository objectAssignRepository;

    public Page<CheckListDto> list(Long cid, String uid, Pageable pageable) {
        Page<CheckList> checkLists = checkListRepository.findByCompanyId(cid, pageable);

        List<CheckListDto> content = MapperUtils.map(checkLists.getContent(), CheckListDto.class);

        return new PageImpl<>(content, pageable, checkLists.getTotalElements());
    }

    @Transactional
    public CheckListDto create(Long companyId, String uid, CheckListCreateCommand payload) {
        System.out.println("create: " + payload.getType());
        if (payload.getInvolve().isEmpty()) throw new BusinessException(ValidationCode.involve_empty);

        CheckList entity = MapperUtils.map(payload, CheckList.class);

        CheckList checkList = checkListRepository.findByCompanyIdAndTypeAndRefTypeAndRefId(
                companyId, payload.getType(), payload.getRefType(), payload.getRefId()).orElse(entity);

        CheckList newCheckList;

        if (checkList.isNew()) {
            checkList.setPayload(new Gson().toJson(payload.getPayload()));
            checkList.setCreateBy(uid);
            checkList.setUpdateBy(uid);
            checkList.setCompanyId(companyId);
            checkList.setState(CheckListStateEnum.PENDING.getValue());
            checkList.setPriority(payload.getPriority());

            newCheckList = checkListRepository.save(checkList);

            payload.getInvolve().forEach(userId -> {
                ObjectAssignCommand objectAssignCommand = ObjectAssignCommand.builder()
                        .refType(CheckList.class.getSimpleName())
                        .refId(newCheckList.getId())
                        .userId(userId)
                        .state(CheckListStateEnum.PENDING.getValue())
                        .build();

                objectAssignService.create(companyId, uid, objectAssignCommand);
            });
        } else {
//            throw new BusinessException(ValidationCode.entity_exited);
            checkList.setPayload(new Gson().toJson(payload.getPayload()));
            newCheckList = checkListRepository.save(checkList);
        }

        return MapperUtils.map(newCheckList, CheckListDto.class);
    }

    public Page<CheckListDto> assigned(Long companyId, String uid, List<String> states, List<String> biddingPackageCode,
                                       List<String> prNumber, Map<String, Object> params, Pageable pageable) {
        if (states == null || states.isEmpty()) {
            states = null;
        }
        if (biddingPackageCode == null || biddingPackageCode.isEmpty()) {
            biddingPackageCode = null;
        }
        if (prNumber == null || prNumber.isEmpty()) {
            prNumber = null;
        }

        String query = String.valueOf(params.getOrDefault("query", ""));
        if (query.isEmpty()) query = null;

        Page<CheckListAssignedDtoInterface> checkLists = checkListRepository.findByCompanyIdAndAssigneePaging(
                companyId, uid, states, biddingPackageCode, prNumber, query, pageable);

        List<CheckListDto> content = MapperUtils.map(checkLists.getContent(), CheckListDto.class);

        return new PageImpl<>(content, pageable, checkLists.getTotalElements());
    }

    public HashMap assignedSum(Long companyId, String uid, List<String> states) {
        if (states == null || states.isEmpty()) {
            states = null;
        }
        HashMap res = new HashMap<>();

        res.put("Total", checkListRepository.countByCompanyIdAndAssignee(companyId, uid, null));

        if (states != null) {
            for (String state : states) {
                res.put(state, checkListRepository.countByCompanyIdAndAssignee(companyId, uid, List.of(state)));
            }
        }

        return res;
    }

    public CheckListDto checkingItem(Long companyId, String uid, CheckListCompleteCommand cmd) {
        System.out.println("complete: " + cmd.getType());
        try {

            if (ObjectAssignStateEnum.of(cmd.getState()) == null) {
                throw new BusinessException(ValidationCode.state_not_found);
            }

            CheckList checkList = checkListRepository.findByCompanyIdAndRefAndAssignee(
                            companyId, cmd.getType(), cmd.getRefType(), cmd.getRefId(), cmd.getUserId())
                    .orElseThrow(() -> new BusinessException(ValidationCode.not_found));

            if (checkList.getState().equals(CheckListStateEnum.COMPLETED.getValue())) {
                throw new BusinessException(ValidationCode.state_not_found);
            }

            List<ObjectAssign> objectAssigns = objectAssignService.filter(
                    companyId, null, CheckList.class.getSimpleName(), checkList.getId());

            int countDone = 0;
            int countInProgress = 0;

            for (ObjectAssign item : objectAssigns) {
                if (item.getUserId().equals(cmd.getUserId()) || "FORCE_UPDATE".equals(cmd.getHardComplete())) {
                    item.setState(cmd.getState()); // ObjectAssignStateEnum.COMPLETED.getValue()
                }
                if (item.getState().equals(ObjectAssignStateEnum.COMPLETED.getValue())) {
                    countDone += 1;
                }
                if (item.getState().equals(ObjectAssignStateEnum.IN_PROGRESS.getValue())) {
                    countInProgress += 1;
                }
            }

            if (checkList.getRequireDone().equals("ALL")) {
                if (countDone > 0 && countDone == objectAssigns.size()) {
                    checkList.setState(CheckListStateEnum.COMPLETED.getValue());
                } else {
                    if (countDone > 0 || countInProgress > 0) {
                        checkList.setState(CheckListStateEnum.IN_PROGRESS.getValue());
                    }
                }
            } else {
                // else ANY
                if (countDone > 0) {
                    checkList.setState(CheckListStateEnum.COMPLETED.getValue());
                } else {
                    if (countInProgress > 0) {
                        checkList.setState(CheckListStateEnum.IN_PROGRESS.getValue());
                    }
                }
            }

            checkList = checkListRepository.save(checkList);
            objectAssignRepository.saveAll(objectAssigns);

            CheckListAssignedDtoInterface refreshCheckList = checkListRepository.getDetail(companyId, checkList.getId(), cmd.getUserId());
            return MapperUtils.map(refreshCheckList, CheckListDto.class);
        } catch (Exception ex) {
            System.out.println("==> ex: " + ex);
            return new CheckListDto();
        }
    }

    public CheckListDto updateItem(Long companyId, String uid, CheckListCompleteCommand cmd) {

        if (ObjectAssignStateEnum.of(cmd.getState()) == null) {
            throw new BusinessException(ValidationCode.state_not_found);
        }

        CheckList checkList = checkListRepository.findByCompanyIdAndRefAndAssignee(
                        companyId, cmd.getType(), cmd.getRefType(), cmd.getRefId(), cmd.getUserId())
                .orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        if (checkList.getState().equals(CheckListStateEnum.COMPLETED.getValue())) {
            throw new BusinessException(ValidationCode.state_not_found);
        }

        checkList.setState(CheckListStateEnum.IN_PROGRESS.getValue());

        checkList = checkListRepository.save(checkList);

        CheckListAssignedDtoInterface refreshCheckList = checkListRepository.getDetail(companyId, checkList.getId(), cmd.getUserId());
        List<ObjectAssign> objectAssigns = objectAssignService.filter(
                companyId, null, CheckList.class.getSimpleName(), checkList.getId());

        for (ObjectAssign item : objectAssigns) {
            item.setState(CheckListStateEnum.IN_PROGRESS.getValue());
        }
        objectAssignRepository.saveAll(objectAssigns);
        return MapperUtils.map(refreshCheckList, CheckListDto.class);
    }

    public CheckListDto checkingItemAndCreateNextTask(Long companyId, String uid, CheckListCompleteCommand completeCmd,
                                                      CheckListCreateCommand createCmd) {

        this.checkingItem(companyId, uid, completeCmd);
        return this.create(companyId, uid, createCmd);
    }

    public Object createRemindJob(Long companyId, String objectId, Date executeDate, RemindJobCommand cmd) {

//        String transactionId = String.format("%s.%s", StringGeneratorUtils.getUUID(), ScheduleActionEnum.REMIND_CHECK_LIST.getValue());
        String transactionId = String.format("%s.%s", objectId, ScheduleActionEnum.REMIND_CHECK_LIST.getValue());

        ScheduleJobDto payload = ScheduleJobDto.builder()
                .companyId(companyId)
                .requesterId("system")
                .transactionId(transactionId)
                .objectId(objectId) // là id của checklist
                .action(ScheduleActionEnum.REMIND_CHECK_LIST.getValue())
                .dateSchedule(executeDate)
                .event(ScheduleEventEnum.SCHEDULE_EVENT_REMIND_CHECK_LIST.getValue())
                .cmd(Constants.CMD_UPDATE)
                .payload(new Gson().toJson(cmd))
                .build();

        StaticContextAccessor.getBean(ScheduleService.class).createReminder(payload);

        return payload;
    }

    public Object executeRemindJob(Long companyId, RemindJobDto cmd) {
        return null;
    }
}
